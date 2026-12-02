package com.atf.governance.documentation.execution;

import com.atf.governance.GovernanceFiles;
import com.atf.governance.FrameworkArchitectureRules;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.atf.governance.documentation.MarkdownDocumentationRules.FENCE;
import static com.atf.governance.documentation.MarkdownDocumentationRules.LIVING;

/** Validates declared Maven selections and source-backed defaults; never executes a documented command. */
public final class DocumentationExecutionRules {
    private static final String MODULES = "modules";
    private static final String ALIAS_PREFIX = "alias:";
    private static final String PROFILES_PREFIX = "profiles:";
    private static final String SUITE_PREFIX = "suite:";
    private static final String TEST_CLASSES = "testClasses";

    private DocumentationExecutionRules() { }

    /** Opaque per-reactor facts; executable test discovery remains lazy and owned by this invocation. */
    public static final class Inventory {
        private final Path root;
        private final Map<String, Set<String>> facts;
        private Inventory(Path root, Map<String, Set<String>> facts) {
            this.root = root.toAbsolutePath().normalize();
            this.facts = facts;
        }
    }

    public static Inventory inventory(Path root) throws Exception {
        return new Inventory(root, executionInventory(root));
    }

    public static List<String> validate(Path root, Path file, List<String> lines, Inventory inventory) throws Exception {
        if (!inventory.root.equals(root.toAbsolutePath().normalize())) {
            throw new IllegalArgumentException("Execution inventory belongs to another reactor root");
        }
        List<String> findings = new ArrayList<>();
        validateDocumentedFences(root, file, lines, inventory.facts, findings);
        return findings;
    }

    private static Map<String, Set<String>> executionInventory(Path root) throws Exception {
        Map<String, Set<String>> inventory = new HashMap<>();
        inventory.put(MODULES, new LinkedHashSet<>());
        if (!Files.isRegularFile(root.resolve("pom.xml"))) return inventory;
        org.w3c.dom.Element parent = GovernanceFiles.pom(root.resolve("pom.xml"));
        addPomFacts(inventory, "", parent);
        for (org.w3c.dom.Element entry : GovernanceFiles.children(GovernanceFiles.child(parent, MODULES), "module")) {
            String module = entry.getTextContent().strip();
            Path pom = root.resolve(module).resolve("pom.xml").normalize();
            if (!pom.startsWith(root.normalize()) || !Files.isRegularFile(pom)) continue;
            inventory.get(MODULES).add(module);
            org.w3c.dom.Element project = GovernanceFiles.pom(pom);
            addPomFacts(inventory, module, project);
            String artifact = GovernanceFiles.text(project, "artifactId", module);
            String group = GovernanceFiles.text(project, "groupId", GovernanceFiles.text(parent, "groupId", ""));
            for (String alias : List.of(module, artifact, ':' + artifact, group + ':' + artifact)) {
                inventory.computeIfAbsent(ALIAS_PREFIX + alias, ignored -> new LinkedHashSet<>()).add(module);
            }
        }
        return inventory;
    }

    private static String suiteProperty(String module) {
        return module.equals("atf-tests") || !module.startsWith("atf-") ? "atf.test.suite" : "atf." + module.substring(4) + ".suite";
    }

    private static void addPomFacts(Map<String, Set<String>> inventory, String owner, org.w3c.dom.Element pom) {
        Set<String> profiles = inventory.computeIfAbsent(PROFILES_PREFIX + owner, ignored -> new LinkedHashSet<>());
        String suite = GovernanceFiles.text(GovernanceFiles.child(pom, "properties"),
                suiteProperty(owner), "");
        if (!suite.isEmpty()) inventory.put(SUITE_PREFIX + owner, Set.of(suite));
        for (org.w3c.dom.Element profile : GovernanceFiles.children(GovernanceFiles.child(pom, "profiles"), "profile")) {
            String id = GovernanceFiles.text(profile, "id", "");
            profiles.add(id);
            String profileSuite = GovernanceFiles.text(GovernanceFiles.child(profile, "properties"), suiteProperty(owner), "");
            if (!profileSuite.isEmpty()) inventory.put(SUITE_PREFIX + owner + ':' + id, Set.of(profileSuite));
        }
    }

    private static void validateDocumentedFences(Path root, Path file, List<String> lines,
                                                Map<String, Set<String>> execution, List<String> violations) throws Exception {
        String fence = null;
        String language = "";
        Set<String> keys = new HashSet<>();
        int defaults = 0;
        int declared = 0;
        Properties actual = new Properties();
        Path properties = root.resolve("atf-core/src/main/resources/framework.properties");
        if (Files.isRegularFile(properties)) {
            try (java.io.InputStream input = Files.newInputStream(properties)) { actual.load(input); }
        }
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            Matcher delimiter = FENCE.matcher(line);
            if (fence == null && delimiter.matches()) {
                fence = delimiter.group(1);
                language = delimiter.group(2).strip();
                keys.clear();
                if (language.equals("properties defaults")) defaults++;
            } else if (fence != null && delimiter.matches()
                    && delimiter.group(1).charAt(0) == fence.charAt(0)
                    && delimiter.group(1).length() >= fence.length() && delimiter.group(2).isBlank()) {
                if (language.equals("properties defaults") && keys.isEmpty()) {
                    violations.add(location(root, file, index) + "DOC-DEFAULT declare at least one source-backed default");
                }
                fence = null;
            } else if (fence != null && language.equals("properties defaults")) {
                String property = line.strip();
                if (property.isEmpty() || property.startsWith("#") || property.startsWith("!")) continue;
                Properties entry = new Properties();
                try { entry.load(new StringReader(property)); }
                catch (IllegalArgumentException invalid) {
                    violations.add(location(root, file, index) + "DOC-DEFAULT invalid literal property declaration");
                    continue;
                }
                for (String key : entry.stringPropertyNames()) {
                    declared++;
                    if (!keys.add(key)) violations.add(location(root, file, index) + "DOC-DEFAULT duplicate default key " + key);
                    if (!actual.containsKey(key) || !actual.getProperty(key).equals(entry.getProperty(key))) {
                        violations.add(location(root, file, index) + "DOC-DEFAULT " + key
                                + " differs from atf-core/src/main/resources/framework.properties");
                    }
                }
            } else if (fence != null && Set.of("powershell", "bash", "sh", "shell").contains(language)
                    && line.stripLeading().startsWith("mvn ")) {
                validateMavenSelection(root, file, index, line.strip(), execution, violations);
            }
        }
        if (GovernanceFiles.relative(root, file).equals(LIVING + ".md") && (defaults == 0 || declared == 0)) {
            violations.add(LIVING + ".md:1 DOC-DEFAULT retain explicitly declared configuration defaults");
        }
    }

    /** Single-line, quote-aware Maven arguments; this is not a general shell interpreter. */
    private static List<String> commandArguments(String command) {
        List<String> arguments = new ArrayList<>();
        StringBuilder argument = new StringBuilder();
        char quote = 0;
        for (int index = 0; index < command.length(); index++) {
            char value = command.charAt(index);
            if (quote != 0) {
                if (value == quote) quote = 0; else argument.append(value);
            } else if (value == '\'' || value == '"') quote = value;
            else if (value == '#' && argument.length() == 0) break;
            else if (value == ';' || value == '|' || value == '&' || value == '`') return List.of();
            else if (Character.isWhitespace(value)) {
                if (argument.length() != 0) { arguments.add(argument.toString()); argument.setLength(0); }
            } else argument.append(value);
        }
        if (quote != 0) return List.of();
        if (argument.length() != 0) arguments.add(argument.toString());
        return arguments;
    }

    private static void validateMavenSelection(Path root, Path file, int line, String command,
                                              Map<String, Set<String>> execution, List<String> violations) throws Exception {
        List<String> arguments = commandArguments(command);
        String location = location(root, file, line) + "DOC-COMMAND ";
        if (arguments.isEmpty()) {
            violations.add(location + "use a complete single-line command without shell chaining");
            return;
        }
        String owner = "";
        List<String> projects = new ArrayList<>();
        List<String> profiles = new ArrayList<>();
        Map<String, String> properties = new HashMap<>();
        for (int index = 1; index < arguments.size(); index++) {
            String argument = arguments.get(index);
            if (argument.startsWith("-f") && argument.length() > 2
                    && !Set.of("-fae", "-ff", "-fn").contains(argument)) argument = "-f=" + argument.substring(2).replaceFirst("^=", "");
            if (Set.of("-f", "--file", "-pl", "--projects", "-P", "--activate-profiles").contains(argument)) {
                if (++index == arguments.size()) { violations.add(location + "missing value after " + argument); return; }
                argument += '=' + arguments.get(index);
            }
            if (argument.startsWith("-f=") || argument.startsWith("--file=")) {
                try {
                    Path pom = root.resolve(argument.substring(argument.indexOf('=') + 1)).normalize();
                    if (Files.isDirectory(pom)) pom = pom.resolve("pom.xml");
                    String relative = pom.startsWith(root.normalize()) ? GovernanceFiles.relative(root, pom) : "";
                    String module = relative.endsWith("/pom.xml") ? relative.substring(0, relative.length() - 8) : "";
                    if (!Files.isRegularFile(pom) || !(relative.equals("pom.xml") || execution.get(MODULES).contains(module))) {
                        violations.add(location + "selected POM is not a current reactor owner");
                        return;
                    }
                    owner = module;
                } catch (IllegalArgumentException invalid) {
                    violations.add(location + "invalid selected POM path");
                    return;
                }
            } else if (argument.startsWith("-pl") || argument.startsWith("--projects=")) {
                String value = argument.startsWith("-pl") ? argument.substring(3).replaceFirst("^=", "")
                        : argument.substring(argument.indexOf('=') + 1);
                projects.addAll(List.of(value.split(",", -1)));
            } else if (argument.startsWith("-P") || argument.startsWith("--activate-profiles=")) {
                String value = argument.startsWith("-P") ? argument.substring(2).replaceFirst("^=", "")
                        : argument.substring(argument.indexOf('=') + 1);
                profiles.addAll(List.of(value.split(",", -1)));
            } else if (argument.startsWith("-D")) {
                int equals = argument.indexOf('=');
                properties.put(equals < 0 ? argument.substring(2) : argument.substring(2, equals),
                        equals < 0 ? "true" : argument.substring(equals + 1));
            }
        }
        Set<String> selected = owner.isEmpty() ? new LinkedHashSet<>(execution.get(MODULES)) : new LinkedHashSet<>(Set.of(owner));
        if (!projects.isEmpty()) {
            boolean hasIncludes = projects.stream().anyMatch(value -> !value.startsWith("!"));
            if (hasIncludes) selected.clear();
            for (String project : projects) {
                boolean exclude = project.startsWith("!");
                String alias = exclude ? project.substring(1) : project;
                Set<String> matches = execution.getOrDefault(ALIAS_PREFIX + alias, Set.of());
                if (matches.size() != 1 || !owner.isEmpty() && !matches.contains(owner)) {
                    violations.add(location + "selected project is not in this POM's reactor: " + project);
                } else if (exclude) selected.removeAll(matches); else selected.addAll(matches);
            }
        }
        Set<String> availableProfiles = new HashSet<>(execution.getOrDefault(PROFILES_PREFIX, Set.of()));
        for (String module : selected) availableProfiles.addAll(execution.getOrDefault(PROFILES_PREFIX + module, Set.of()));
        for (String profile : profiles) {
            String id = profile.replaceFirst("^[!-]", "");
            if (!availableProfiles.contains(id)) violations.add(location + "profile is not declared for the selected reactor: " + profile);
        }
        if (arguments.contains("-am") || arguments.contains("--also-make")) {
            List<String> pending = new ArrayList<>(selected);
            for (int index = 0; index < pending.size(); index++) {
                Path pom = root.resolve(pending.get(index)).resolve("pom.xml");
                if (!Files.isRegularFile(pom)) continue;
                for (org.w3c.dom.Element dependency : GovernanceFiles.children(
                        GovernanceFiles.child(GovernanceFiles.pom(pom), "dependencies"), "dependency")) {
                    String group = GovernanceFiles.text(dependency, "groupId", "");
                    String artifact = GovernanceFiles.text(dependency, "artifactId", "");
                    Set<String> owners = execution.getOrDefault(ALIAS_PREFIX + group + ':' + artifact, Set.of());
                    if (owners.size() == 1) {
                        String module = owners.iterator().next();
                        if (selected.add(module)) pending.add(module);
                    }
                }
            }
        }
        if (properties.containsKey("test")) {
            validateTestSelection(root, properties.get("test"), selected, execution, location, violations);
        }
        for (String verificationModule : GovernanceFiles.MODULES) {
            if (!selected.contains(verificationModule) || arguments.stream().noneMatch(Set.of("test", "verify", "package", "install")::contains)
                    || properties.containsKey("test") || Boolean.parseBoolean(properties.getOrDefault("skipTests", "false"))
                    || Boolean.parseBoolean(properties.getOrDefault("maven.test.skip", "false"))) continue;
            String property = suiteProperty(verificationModule);
            String suite = properties.getOrDefault(property, "");
            if (verificationModule.equals("atf-tests")) suite = properties.getOrDefault("surefire.suiteXmlFiles", suite);
            if (suite.isEmpty() && (properties.containsKey(property)
                    || verificationModule.equals("atf-tests") && properties.containsKey("surefire.suiteXmlFiles"))) {
                violations.add(location + "explicit suite selection must not be empty");
                continue;
            }
            if (suite.isEmpty()) {
                Set<String> candidates = new LinkedHashSet<>();
                for (String profile : profiles) if (!profile.startsWith("!") && !profile.startsWith("-")) {
                    candidates.addAll(execution.getOrDefault(SUITE_PREFIX + verificationModule + ":" + profile, Set.of()));
                }
                if (candidates.isEmpty()) candidates.addAll(execution.getOrDefault(SUITE_PREFIX + verificationModule, Set.of()));
                if (candidates.size() != 1) violations.add(location + "suite selection is missing or ambiguous; declare the intended suite for " + verificationModule);
                else suite = candidates.iterator().next();
            }
            for (String configured : suite.split(",", -1)) validateSuiteSelection(root, verificationModule, configured, location, violations);
        }
    }

    private static void validateTestSelection(Path root, String selection, Set<String> projects,
                                             Map<String, Set<String>> execution, String location, List<String> violations) throws Exception {
        if (projects.isEmpty()) {
            violations.add(location + "documented class filters must select their verified module owner");
            return;
        }
        if (!execution.containsKey(TEST_CLASSES)) execution.put(TEST_CLASSES, FrameworkArchitectureRules.executableTests(root, violations));
        for (String requested : selection.split(",", -1)) {
            String selector = requested.replaceFirst("^!", "");
            if (selector.isEmpty() || !selector.matches("[\\w$.*?]+")) {
                violations.add(location + "unsupported class selector; document a class name/glob rather than a method or regex expression: " + requested);
                continue;
            }
            String regex = Pattern.quote(selector).replace("*", "\\E.*\\Q").replace("?", "\\E.\\Q");
            List<String> matches = execution.get(TEST_CLASSES).stream().filter(name -> name.matches(regex)
                    || name.substring(name.lastIndexOf('.') + 1).matches(regex)).collect(Collectors.toList());
            if (matches.isEmpty()) violations.add(location + "class selector matches no executable TestNG class: " + requested);
            else if (matches.stream().noneMatch(name -> projects.stream().anyMatch(owner ->
                    Files.isRegularFile(root.resolve(owner).resolve("src/test/java").resolve(name.replace('.', '/') + ".java")))))
                violations.add(location + "class selector must include its annotated source owner: " + requested);
        }
    }

    private static void validateSuiteSelection(Path root, String module, String configured, String location, List<String> violations) throws Exception {
        try {
            Path owner = root.resolve(module).normalize();
            Path suite = owner.resolve(configured).normalize();
            if (!configured.isEmpty() && suite.startsWith(owner) && configured.endsWith(".xml") && Files.isRegularFile(suite)
                    && suite.toRealPath().startsWith(owner.toRealPath())) return;
        } catch (IllegalArgumentException invalid) {
            violations.add(location + "invalid suite selection path: " + configured);
            return;
        }
        violations.add(location + "suite is not an existing " + module + " XML selection: " + configured);
    }

    private static String location(Path root, Path file, int zeroBasedLine) {
        return GovernanceFiles.relative(root, file) + ':' + (zeroBasedLine + 1) + ' ';
    }
}
