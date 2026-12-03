package com.atf.governance;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Pins executable TestNG method identities independently of the selected class list. */
final class TestMethodInventoryRules {
    static final String INVENTORY = "atf-governance/src/test/resources/governance/test-method-inventory.txt";
    private static final String INVENTORY_SHA256 = "53d7a196acf423479418dfa448711fab98219bc9b7a260d91b50c280ea7093ae";

    static final String OWNER_INVENTORY = "atf-governance/src/test/resources/governance/test-class-owners.txt";
    private static final String OWNER_SHA256 = "542dab13aac7fd6b028fadf6dabced51adf7afe2d3d140942a8084ce8a5827eb";

    private TestMethodInventoryRules() { }

    static List<String> validate(Path root) throws Exception {
        Path inventory = root.resolve(INVENTORY);
        if (!Files.isRegularFile(inventory)) {
            return List.of(INVENTORY + ": TEST-METHOD-INVENTORY missing the reviewed executable-method baseline");
        }
        if (!INVENTORY_SHA256.equals(sha256(inventory))) {
            return List.of(INVENTORY + ": TEST-METHOD-INVENTORY baseline digest changed; review the method inventory and its owner update together");
        }
        List<String> expected = Files.readAllLines(inventory, StandardCharsets.UTF_8).stream()
                .filter(line -> !line.isBlank() && !line.startsWith("#"))
                .collect(Collectors.toList());
        List<String> violations = validateEntries(expected);
        Set<String> current = new TreeSet<>();
        List<Path> testSources = new ArrayList<>();
        for (String module : GovernanceFiles.MODULES)
            testSources.addAll(GovernanceFiles.files(root.resolve(module).resolve("src/test/java"), ".java"));
        current.addAll(inventory(root, testSources, violations));
        violations.addAll(compare(expected, current));
        violations.addAll(validateOwners(root, current));
        return violations.stream().distinct().collect(Collectors.toList());
    }

    /** A correct method signature must also remain in its explicitly reviewed test owner. */
    private static List<String> validateOwners(Path root, Set<String> methods) throws Exception {
        Path file = root.resolve(OWNER_INVENTORY);
        if (!Files.isRegularFile(file) || !OWNER_SHA256.equals(sha256(file)))
            return List.of(OWNER_INVENTORY + ": TEST-CLASS-OWNER review the owner inventory and its digest together");
        Map<String, String> expected = new LinkedHashMap<>();
        List<String> violations = new ArrayList<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] fields = line.split("\\|", -1);
            if (fields.length != 2 || !GovernanceFiles.MODULES.contains(fields[0])
                    || !fields[1].matches("[\\w$]+(?:\\.[\\w$]+)+") || expected.putIfAbsent(fields[1], fields[0]) != null)
                violations.add(OWNER_INVENTORY + ": TEST-CLASS-OWNER malformed or duplicate declaration: " + line);
        }
        Map<String, String> observed = new LinkedHashMap<>();
        for (String identity : methods) {
            String type = identity.substring(0, identity.indexOf('#'));
            for (String module : GovernanceFiles.MODULES) {
                if (Files.isRegularFile(root.resolve(module).resolve("src/test/java").resolve(type.replace('.', '/') + ".java"))) {
                    String previous = observed.putIfAbsent(type, module);
                    if (previous != null && !previous.equals(module))
                        violations.add("TEST-CLASS-OWNER duplicate source owner for " + type + ": " + previous + " and " + module);
                }
            }
        }
        violations.addAll(compareOwners(expected, observed));
        return violations;
    }

    static List<String> compareOwners(Map<String, String> expected, Map<String, String> observed) {
        List<String> findings = new ArrayList<>();
        for (Map.Entry<String, String> row : expected.entrySet()) {
            if (!row.getValue().equals(observed.get(row.getKey()))) findings.add("TEST-CLASS-OWNER " + row.getKey()
                    + " expected " + row.getValue() + ", observed " + observed.getOrDefault(row.getKey(), "missing"));
        }
        for (String type : observed.keySet()) if (!expected.containsKey(type))
            findings.add("TEST-CLASS-OWNER unregistered " + type + " in " + observed.get(type));
        return findings;
    }

    static List<String> validateEntries(List<String> expected) {
        List<String> violations = new ArrayList<>();
        String previous = null;
        for (String entry : expected) {
            if (!entry.matches("[A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*)*#[A-Za-z_$][\\w$]*\\([^\\r\\n]*\\)")) {
                violations.add("TEST-METHOD-INVENTORY malformed executable-method identity: " + entry);
            }
            if (previous != null && previous.compareTo(entry) >= 0) {
                violations.add("TEST-METHOD-INVENTORY entries must be unique and sorted: " + entry);
            }
            previous = entry;
        }
        if (expected.isEmpty()) violations.add("TEST-METHOD-INVENTORY baseline must not be empty");
        return violations;
    }

    static List<String> compare(List<String> expected, Set<String> current) {
        var difference = atf.governance.jvm.tests.ReviewedTestMethods.compare(expected, current);
        List<String> findings = new ArrayList<>();
        for (String method : difference.removed()) findings.add("TEST-METHOD-REMOVED " + method
                + " is absent from executable test source; confirm an intentional proof retirement and update the reviewed inventory");
        for (String method : difference.unregistered()) findings.add("TEST-METHOD-UNREGISTERED " + method
                + " needs an explicit baseline review; update the inventory only after reviewing the changed test contract");
        return findings;
    }

    static Set<String> inventory(Path sourceRoot, List<String> violations) throws IOException {
        List<Path> sources = GovernanceFiles.files(sourceRoot, ".java");
        if (sources.isEmpty()) {
            violations.add("TEST-METHOD-SOURCE source inventory must not be empty");
            return Set.of();
        }
        return inventory(sourceRoot, sources, violations);
    }

    private static Set<String> inventory(Path root, List<Path> sources, List<String> violations) throws IOException {
        if (sources.isEmpty()) {
            violations.add("TEST-METHOD-SOURCE source inventory must not be empty");
            return Set.of();
        }
        Set<String> methods = new TreeSet<>();
        try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, sources)) {
            var selection = new atf.governance.jvm.tests.ReviewedTestMethods.Selection("org.testng.annotations.Test", true);
            for (var selected : context.sources()) {
                methods.addAll(atf.governance.jvm.tests.ReviewedTestMethods.declared(selected.facts().tree(), selection));
            }
        } catch (atf.governance.jvm.JavaSourceContext.AnalysisException invalid) {
            for (var problem : invalid.problems()) violations.add("TEST-METHOD-SOURCE " + problem.file() + ':' + problem.line() + ": " + problem.message());
        }
        return methods;
    }

    /** Seals UTF-8 content with Git CRLF/LF equivalence; all other content remains protected. */
    static String sha256(Path path) throws Exception {
        byte[] canonical = Files.readString(path, StandardCharsets.UTF_8).replace("\r\n", "\n")
                .getBytes(StandardCharsets.UTF_8);
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(canonical);
        StringBuilder result = new StringBuilder();
        for (byte value : digest) result.append(String.format("%02x", value & 0xff));
        return result.toString();
    }
}
