package com.atf.governance;

import org.w3c.dom.Element;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Protects the reviewed discovery scope; native reports establish actual execution. */
public final class StaticAnalysisRules {
    private StaticAnalysisRules() { }

    static List<String> validate(Path root) throws Exception {
        List<String> findings = new ArrayList<>();
        Element pom = GovernanceFiles.pom(root.resolve("pom.xml"));
        List<Element> profiles = GovernanceFiles.children(GovernanceFiles.child(pom, "profiles"), "profile").stream()
                .filter(item -> "quality-audit".equals(GovernanceFiles.text(item, "id", ""))).collect(java.util.stream.Collectors.toList());
        if (profiles.size() != 1) {
            findings.add(problem("QUALITY-PROFILE", "restore exactly one explicit quality-audit profile"));
            return findings;
        }
        Element profile = profiles.get(0);
        if (GovernanceFiles.child(profile, "activation") != null) {
            findings.add(problem("QUALITY-ACTIVATION", "keep discovery explicitly selected"));
        }
        validatePlugins(profile, findings);
        for (String file : List.of("config/quality/pmd.xml", "config/quality/checkstyle.xml")) {
            if (!Files.isRegularFile(root.resolve(file))) {
                findings.add(problem("QUALITY-RULESET", "restore " + file));
            }
        }
        Path pmd = root.resolve("config/quality/pmd.xml");
        if (Files.isRegularFile(pmd)) {
            validatePmd(pmd, findings);
        }
        Path checkstyle = root.resolve("config/quality/checkstyle.xml");
        if (Files.isRegularFile(checkstyle)) {
            validateCheckstyle(checkstyle, findings);
        }
        return findings;
    }

    public static void validatePlugins(Element profile, List<String> findings) {
        List<Element> plugins = GovernanceFiles.children(GovernanceFiles.child(GovernanceFiles.child(profile, "build"), "plugins"), "plugin");
        Map<String, Map<String, String>> expected = Map.of(
                "spotbugs-maven-plugin", Map.of("includeTests", "true", "failOnError", "true", "skip", "false", "threshold", "Low", "effort", "Max", "xmlOutput", "true", "htmlOutput", "true", "sarifOutput", "true", "skipEmptyReport", "false"),
                "maven-pmd-plugin", Map.of("includeTests", "true", "skip", "false", "skipPmdError", "false", "minimumTokens", "100", "ignoreIdentifiers", "false", "ignoreLiterals", "false", "skipEmptyReport", "false", "renderSuppressedViolations", "true"),
                "maven-checkstyle-plugin", Map.of("includeTestSourceDirectory", "true", "skip", "false", "failsOnError", "false"));
        for (Map.Entry<String, Map<String, String>> tool : expected.entrySet()) {
            List<Element> selected = plugins.stream().filter(item -> tool.getKey().equals(GovernanceFiles.text(item, "artifactId", ""))).collect(java.util.stream.Collectors.toList());
            if (selected.size() != 1) {
                findings.add(problem("QUALITY-TOOL", "declare exactly one " + tool.getKey()));
                continue;
            }
            Element plugin = selected.get(0), config = GovernanceFiles.child(plugin, "configuration");
            String group = "spotbugs-maven-plugin".equals(tool.getKey()) ? "com.github.spotbugs" : "org.apache.maven.plugins";
            if (!group.equals(GovernanceFiles.text(plugin, "groupId", ""))) {
                findings.add(problem("QUALITY-TOOL", "restore the reviewed Maven plugin owner for " + tool.getKey()));
            }
            if (!GovernanceFiles.text(plugin, "version", "").matches("[0-9]+(?:\\.[0-9]+)+")) {
                findings.add(problem("QUALITY-VERSION", "pin a released numeric version for " + tool.getKey()));
            }
            if (GovernanceFiles.child(plugin, "executions") != null) {
                findings.add(problem("QUALITY-MODE", "keep report generation explicit until validated findings have reviewed gates"));
            }
            for (Map.Entry<String, String> option : tool.getValue().entrySet()) {
                if (!option.getValue().equals(GovernanceFiles.text(config, option.getKey(), ""))) {
                    findings.add(problem("QUALITY-SCOPE", tool.getKey() + " requires " + option.getKey() + '=' + option.getValue()));
                }
            }
            for (String bypass : Set.of("excludes", "excludeRoots", "excludeFilterFile", "excludeBugsFile", "excludeFromFailureFile", "suppressionsLocation", "onlyAnalyze", "visitors", "omitVisitors", "includes")) {
                if (GovernanceFiles.child(config, bypass) != null) {
                    findings.add(problem("QUALITY-EXCLUSION", "review each exclusion explicitly; remove blanket " + bypass));
                }
            }
            if ("maven-pmd-plugin".equals(tool.getKey())) {
                List<Element> locations = GovernanceFiles.children(GovernanceFiles.child(config, "rulesets"), "ruleset");
                if (locations.size() != 1 || !"${maven.multiModuleProjectDirectory}/config/quality/pmd.xml".equals(locations.get(0).getTextContent().strip())) {
                    findings.add(problem("QUALITY-RULESET", "use the maintained project-relative PMD ruleset"));
                }
            }
            if ("maven-checkstyle-plugin".equals(tool.getKey())) {
                List<Element> engines = GovernanceFiles.children(GovernanceFiles.child(plugin, "dependencies"), "dependency");
                if (engines.size() != 1 || !"com.puppycrawl.tools".equals(GovernanceFiles.text(engines.get(0), "groupId", ""))
                        || !"checkstyle".equals(GovernanceFiles.text(engines.get(0), "artifactId", ""))
                        || !GovernanceFiles.text(engines.get(0), "version", "").matches("[0-9]+(?:\\.[0-9]+)+")
                        || !"${maven.multiModuleProjectDirectory}/config/quality/checkstyle.xml".equals(GovernanceFiles.text(config, "configLocation", ""))) {
                    findings.add(problem("QUALITY-ENGINE", "pin the Checkstyle engine and its project-relative configuration"));
                }
            }
        }
    }

    private static void validatePmd(Path pmd, List<String> findings) throws Exception {
            Set<String> reviewed = Set.of("category/java/bestpractices.xml", "category/java/design.xml", "category/java/design.xml/LoosePackageCoupling",
                    "category/java/errorprone.xml", "category/java/multithreading.xml", "category/java/performance.xml");
            List<Element> rules = GovernanceFiles.children(GovernanceFiles.pom(pmd), "rule");
            Set<String> actual = rules.stream().map(rule -> rule.getAttribute("ref")).collect(java.util.stream.Collectors.toSet());
            boolean invalidExclusion = rules.stream().anyMatch(rule -> {
                List<Element> exclusions = GovernanceFiles.children(rule, "exclude");
                return "category/java/design.xml".equals(rule.getAttribute("ref"))
                        ? exclusions.size() != 1 || !"LoosePackageCoupling".equals(exclusions.get(0).getAttribute("name"))
                        : !exclusions.isEmpty();
            });
            Element coupling = rules.stream().filter(rule -> rule.getAttribute("ref").endsWith("/LoosePackageCoupling")).findFirst().orElse(null);
            List<Element> properties = GovernanceFiles.children(GovernanceFiles.child(coupling, "properties"), "property");
            boolean configured = properties.size() == 1 && "packages".equals(properties.get(0).getAttribute("name"))
                    && "com.atf.governance".equals(properties.get(0).getAttribute("value"));
            if (rules.size() != reviewed.size() || !actual.equals(reviewed) || invalidExclusion || !configured) {
                findings.add(problem("QUALITY-RULESET", "restore five PMD categories and the explicitly configured LoosePackageCoupling replacement; do not remove its effective check"));
            }
    }

    private static void validateCheckstyle(Path file, List<String> findings) throws Exception {
        javax.xml.parsers.DocumentBuilderFactory parser = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        parser.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
        parser.setFeature("http://xml.org/sax/features/external-general-entities", false);
        parser.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        parser.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        parser.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD, "");
        parser.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        Element checker = parser.newDocumentBuilder().parse(file.toFile()).getDocumentElement();
        List<Element> walkers = GovernanceFiles.children(checker, "module");
        List<Element> checks = walkers.size() == 1 ? GovernanceFiles.children(walkers.get(0), "module") : List.of();
        Set<String> reviewed = Set.of("AvoidStarImport", "RedundantImport", "UnusedImports", "OneStatementPerLine",
                "NeedBraces", "EmptyStatement", "FallThrough", "EqualsHashCode");
        Set<String> actual = checks.stream().map(check -> check.getAttribute("name")).collect(java.util.stream.Collectors.toSet());
        if (!"Checker".equals(checker.getAttribute("name")) || walkers.size() != 1
                || !"TreeWalker".equals(walkers.get(0).getAttribute("name")) || checks.size() != reviewed.size() || !actual.equals(reviewed)) {
            findings.add(problem("QUALITY-RULESET", "restore the eight reviewed Checkstyle checks without filters"));
        }
    }

    private static String problem(String code, String repair) {
        return "pom.xml: " + code + ": Repair hint: " + repair + "; see docs/quality/Static_Analysis.md. Preserve original reports, source identity and main/test scope before rechecking.";
    }
}
