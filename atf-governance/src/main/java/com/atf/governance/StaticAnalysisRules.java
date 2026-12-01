package com.atf.governance;

import org.w3c.dom.Element;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Protects the reviewed discovery scope; native reports establish actual execution. */
final class StaticAnalysisRules {
    private StaticAnalysisRules() { }

    static List<String> validate(Path root) throws Exception {
        List<String> findings = new ArrayList<>();
        Element pom = GovernanceFiles.pom(root.resolve("pom.xml"));
        Element profile = GovernanceFiles.children(GovernanceFiles.child(pom, "profiles"), "profile").stream()
                .filter(item -> "quality-audit".equals(GovernanceFiles.text(item, "id", ""))).findFirst().orElse(null);
        if (profile == null) {
            findings.add(problem("QUALITY-PROFILE", "restore the explicit quality-audit profile"));
            return findings;
        }
        if (GovernanceFiles.child(profile, "activation") != null)
            findings.add(problem("QUALITY-ACTIVATION", "keep discovery explicitly selected"));
        List<Element> plugins = GovernanceFiles.children(GovernanceFiles.child(GovernanceFiles.child(profile, "build"), "plugins"), "plugin");
        Map<String, Map<String, String>> expected = Map.of(
                "spotbugs-maven-plugin", Map.of("includeTests", "true", "failOnError", "true", "skip", "false", "threshold", "Low", "xmlOutput", "true"),
                "maven-pmd-plugin", Map.of("includeTests", "true", "skip", "false", "skipPmdError", "false", "minimumTokens", "100", "ignoreIdentifiers", "false", "ignoreLiterals", "false"),
                "maven-checkstyle-plugin", Map.of("includeTestSourceDirectory", "true", "skip", "false", "failsOnError", "false"));
        for (Map.Entry<String, Map<String, String>> tool : expected.entrySet()) {
            List<Element> selected = plugins.stream().filter(item -> tool.getKey().equals(GovernanceFiles.text(item, "artifactId", ""))).collect(java.util.stream.Collectors.toList());
            if (selected.size() != 1) {
                findings.add(problem("QUALITY-TOOL", "declare exactly one " + tool.getKey()));
                continue;
            }
            Element plugin = selected.get(0), config = GovernanceFiles.child(plugin, "configuration");
            if (!GovernanceFiles.text(plugin, "version", "").matches("[0-9]+(?:\\.[0-9]+)+"))
                findings.add(problem("QUALITY-VERSION", "pin a released numeric version for " + tool.getKey()));
            if (GovernanceFiles.child(plugin, "executions") != null)
                findings.add(problem("QUALITY-MODE", "keep report generation explicit until validated findings have reviewed gates"));
            for (Map.Entry<String, String> option : tool.getValue().entrySet())
                if (!option.getValue().equals(GovernanceFiles.text(config, option.getKey(), "")))
                    findings.add(problem("QUALITY-SCOPE", tool.getKey() + " requires " + option.getKey() + '=' + option.getValue()));
            for (String bypass : Set.of("excludes", "excludeRoots", "excludeFilterFile", "excludeBugsFile", "excludeFromFailureFile", "suppressionsLocation"))
                if (GovernanceFiles.child(config, bypass) != null)
                    findings.add(problem("QUALITY-EXCLUSION", "review each exclusion explicitly; remove blanket " + bypass));
        }
        for (String file : List.of("config/quality/pmd.xml", "config/quality/checkstyle.xml"))
            if (!Files.isRegularFile(root.resolve(file))) findings.add(problem("QUALITY-RULESET", "restore " + file));
        Path pmd = root.resolve("config/quality/pmd.xml");
        if (Files.isRegularFile(pmd)) {
            Set<String> reviewed = Set.of("category/java/bestpractices.xml", "category/java/design.xml",
                    "category/java/errorprone.xml", "category/java/multithreading.xml", "category/java/performance.xml");
            List<Element> rules = GovernanceFiles.children(GovernanceFiles.pom(pmd), "rule");
            Set<String> actual = rules.stream().map(rule -> rule.getAttribute("ref")).collect(java.util.stream.Collectors.toSet());
            if (rules.size() != reviewed.size() || !actual.equals(reviewed)
                    || rules.stream().anyMatch(rule -> rule.getElementsByTagName("exclude").getLength() > 0))
                findings.add(problem("QUALITY-RULESET", "restore the five reviewed PMD discovery categories without hidden exclusions"));
        }
        return findings;
    }

    private static String problem(String code, String repair) {
        return "pom.xml: " + code + ": Repair hint: " + repair + "; see docs/Static_Analysis.md. Preserve original reports, source identity and main/test scope before rechecking.";
    }
}
