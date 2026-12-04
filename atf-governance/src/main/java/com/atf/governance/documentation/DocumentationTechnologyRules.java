package com.atf.governance.documentation;

import com.atf.governance.StaticAnalysisRules;

import com.atf.governance.GovernanceFiles;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import com.atf.governance.documentation.MarkdownDocumentationRules.RootOverview;
import static com.atf.governance.documentation.MarkdownDocumentationRules.isTableRow;
import static com.atf.governance.documentation.MarkdownDocumentationRules.isTableSeparator;
import static com.atf.governance.documentation.MarkdownDocumentationRules.readmeEdition;
import static com.atf.governance.documentation.MarkdownDocumentationRules.rootOverview;
import static com.atf.governance.documentation.MarkdownDocumentationRules.tableCells;
import static com.atf.governance.documentation.MarkdownDocumentationRules.visibleRootReadme;
import static com.atf.governance.documentation.MarkdownDocumentationRules.withoutFences;

/** Owns source-backed root and module technology catalogs; diagnostics retain their existing contract. */
final class DocumentationTechnologyRules {
    private DocumentationTechnologyRules() { }

    static List<String> validateTechnologyStack(Path root) throws Exception {
        List<String> findings = new ArrayList<>();
        Path file = root.resolve("README.md");
        if (!Files.isRegularFile(file)) return List.of("README.md:1 DOC-TECHNOLOGY-STACK missing root guide");
        List<String> lines = visibleRootReadme(root, file, findings);
        List<Integer> anchors = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).strip().equals("<a id=\"technology-stack\"></a>")) anchors.add(index);
        }
        if (anchors.size() != 1) {
            findings.add("README.md:1 DOC-TECHNOLOGY-STACK retain exactly one real technology-stack disclosure");
            return findings;
        }
        int anchor = anchors.get(0), opening = anchor + 1;
        while (opening < lines.size() && lines.get(opening).isBlank()) opening++;
        int closing = opening + 1;
        while (closing < lines.size() && !lines.get(closing).strip().equals("</details>")) closing++;
        String location = "README.md:" + (anchor + 1) + " DOC-TECHNOLOGY-STACK ";
        RootOverview overview = rootOverview(lines);
        boolean romanian = readmeEdition(root, findings).equals("ro");
        List<String> sections = lines.subList(0, anchor).stream().map(String::strip)
                .filter(line -> line.startsWith("## ")).collect(Collectors.toList());
        boolean inOrientation = sections.equals(List.of(romanian ? "## Pe scurt" : "## At a glance"));
        int enclosingDisclosures = 0;
        for (String line : lines.subList(0, anchor)) {
            Matcher tags = Pattern.compile("</?details\\b[^>]*>", Pattern.CASE_INSENSITIVE).matcher(line);
            while (tags.find()) enclosingDisclosures += tags.group().startsWith("</") ? -1 : 1;
        }
        if (opening >= lines.size() || !lines.get(opening).strip().equals("<details>")
                || closing >= lines.size() || !inOrientation || enclosingDisclosures != 0
                || !overview.orientation || !overview.moduleMap || !overview.technologySection
                || lines.subList(opening, Math.min(closing, lines.size())).stream().anyMatch(line -> line.strip().startsWith("## "))) {
            findings.add(location + "place the closed technology disclosure inside the first orientation section");
            return findings;
        }
        String summary = romanian ? "<summary><strong>Tehnologii — execuție, raportare și verificare</strong></summary>"
                : "<summary><strong>Technology stack — runtime, reporting and verification</strong></summary>";
        if (!lines.subList(opening + 1, closing).stream().filter(line -> !line.isBlank()).findFirst().orElse("").strip().equals(summary)
                || lines.subList(opening + 1, closing).stream().filter(line -> line.contains("<summary")).count() != 1)
            findings.add(location + "use one bold localized summary naming runtime, reporting and verification");
        var technologies = new ArrayList<String[]>(List.of(new String[][] {
                {"Java + Maven", "pom.xml", "", ""},
                {"TestNG", "atf-core/README.md", "", ""},
                {"REST Assured", "atf-api/README.md", "", ""},
                {"Playwright", "atf-playwright/README.md", "", ""},
                {"Selenium WebDriver", "atf-selenium/README.md", "", ""},
                {"ExtentReports", "atf-reporting/README.md", "", "optional"},
                {"Mockito", "docs/testing/Module_Test_Ownership.md", "", "test"},
                {"ArchUnit", "atf-governance/README.md", "", "test"},
                {"SpotBugs + PMD/CPD + Checkstyle", "docs/quality/Static_Analysis.md", "", "discovery"},
                {"JaCoCo", "docs/quality/Test_Coverage.md", "pom.xml", "discovery"},
                {"Gson", "atf-api/README.md", "atf-selenium/README.md", ""},
                {"SnakeYAML Engine", "atf-core/src/main/java/com/support/README.md", "", ""},
                {"Lombok", "pom.xml", "", "provided"},
                {"SLF4J", "atf-core/README.md", "", ""},
                {"Markdown + Mermaid", "docs/README.md", "", ""},
                {"Node.js", "atf-governance/tools/readme-rendering.mjs", "tools/verify-atlas.mjs", "maintenance"}
        }));
        if (usesSharedGovernance(root)) technologies.add(new String[] {"Governance Kit", "lib/README.md", "", "compile"});
        java.util.Map<String, List<String>> rows = new java.util.LinkedHashMap<>();
        int headers = 0;
        for (int index = opening + 1; index < closing; index++) {
            String line = lines.get(index);
            if (line.strip().startsWith("<details")) findings.add(location + "keep the technology disclosure unnested");
            if (!isTableRow(line) || isTableSeparator(line)) continue;
            List<String> cells = tableCells(line).stream().map(String::strip).collect(Collectors.toList());
            if (cells.size() != 3 || cells.stream().anyMatch(String::isBlank)) {
                findings.add("README.md:" + (index + 1) + " DOC-TECHNOLOGY-STACK use three nonempty technology, role and owner/scope cells");
                continue;
            }
            if (Set.of("Technology", "Tehnologie").contains(cells.get(0))) {
                headers++;
                if (index + 1 >= closing || !isTableSeparator(lines.get(index + 1))
                        || tableCells(lines.get(index + 1)).size() != 3)
                    findings.add(location + "retain the three-column Markdown table separator");
                continue;
            }
            if (rows.putIfAbsent(cells.get(0), cells) != null) findings.add(location + "duplicate technology " + cells.get(0));
        }
        if (headers != 1) findings.add(location + "retain one three-column technology table header");
        Set<String> expected = technologies.stream().map(row -> row[0]).collect(Collectors.toSet());
        for (String name : rows.keySet()) if (!expected.contains(name)) findings.add(location + "review unowned technology " + name);
        for (String[] technology : technologies) {
            List<String> row = rows.get(technology[0]);
            if (row == null) { findings.add(location + "missing technology " + technology[0]); continue; }
            if (!row.get(2).contains("](" + technology[1] + ")")
                    || !technology[2].isEmpty() && !row.get(2).contains("](" + technology[2] + ")"))
                findings.add(location + technology[0] + " needs its actual owner route " + technology[1]);
            if (technology[3].equals("optional")) {
                if (!row.get(2).matches(".* · (?:optional|opțional)")) findings.add(location + "ExtentReports must retain its optional backend scope");
            } else if (technology[3].equals("maintenance")) {
                if (!row.get(2).matches(".* · (?:maintenance|mentenanță)"))
                    findings.add(location + "Node.js must retain its standalone maintenance scope");
            } else if (technology[3].equals("discovery")) {
                if (!row.get(2).matches(".* · (?:build|compilare)"))
                    findings.add(location + technology[0] + " must retain its explicit build-tool scope");
            } else if (!technology[3].isEmpty() && !row.get(2).endsWith('`' + technology[3] + '`')) {
                findings.add(location + technology[0] + " must retain scope " + technology[3]);
            }
        }
        var declarations = new ArrayList<String[]>(List.of(new String[][] {
                {"atf-core", "org.testng", "testng", "compile"},
                {"atf-api", "io.rest-assured", "rest-assured", "compile"},
                {"atf-api", "io.rest-assured", "json-schema-validator", "compile"},
                {"atf-playwright", "com.microsoft.playwright", "playwright", "compile"},
                {"atf-selenium", "org.seleniumhq.selenium", "selenium-java", "compile"},
                {"atf-reporting", "com.aventstack", "extentreports", "compile"},
                {"atf-api", "com.google.code.gson", "gson", "compile"},
                {"atf-selenium", "com.google.code.gson", "gson", "compile"},
                {"atf-core", "org.snakeyaml", "snakeyaml-engine", "compile"},
                {"atf-core", "org.slf4j", "slf4j-api", "compile"},
                {"atf-core", "org.slf4j", "slf4j-simple", "runtime"},
                {"atf-core", "org.mockito", "mockito-core", "test"},
                {"atf-governance", "com.tngtech.archunit", "archunit", "test"},
                {"atf-core", "org.projectlombok", "lombok", "provided"}
        }));
        if (usesSharedGovernance(root)) declarations.add(new String[] {"atf-governance", "atf.api", "atf-governance-kit", "compile"});
        java.util.Map<String, String> active = new java.util.LinkedHashMap<>();
        for (String module : GovernanceFiles.MODULES) {
            Path pom = root.resolve(module + "/pom.xml");
            if (!Files.isRegularFile(pom)) { findings.add(location + "missing declaration owner " + module + "/pom.xml"); continue; }
            for (org.w3c.dom.Element dependency : GovernanceFiles.children(
                    GovernanceFiles.child(GovernanceFiles.pom(pom), "dependencies"), "dependency")) {
                String group = GovernanceFiles.text(dependency, "groupId", "");
                String artifact = GovernanceFiles.text(dependency, "artifactId", "");
                String scope = GovernanceFiles.text(dependency, "scope", "compile");
                active.put(module + ':' + group + ':' + artifact, scope);
                if ((group.equals("org.mockito") && artifact.equals("mockito-core") && !scope.equals("test"))
                        || (group.equals("org.projectlombok") && artifact.equals("lombok") && !scope.equals("provided")))
                    findings.add(location + module + "/pom.xml contradicts the documented " + artifact + " scope: " + scope);
            }
        }
        for (String[] declaration : declarations) {
            String key = declaration[0] + ':' + declaration[1] + ':' + declaration[2];
            if (!declaration[3].equals(active.get(key))) findings.add(location + "expected active " + key + " with scope " + declaration[3]
                    + "; observed " + active.getOrDefault(key, "absent; managed or inactive declarations do not qualify"));
        }
        org.w3c.dom.Element qualityProfile = GovernanceFiles.children(GovernanceFiles.child(GovernanceFiles.pom(root.resolve("pom.xml")), "profiles"), "profile")
                .stream().filter(profile -> "quality-audit".equals(GovernanceFiles.text(profile, "id", ""))).findFirst().orElse(null);
        List<String> toolFindings = new ArrayList<>();
        StaticAnalysisRules.validatePlugins(qualityProfile, toolFindings);
        toolFindings.addAll(StaticAnalysisRules.validateCoverage(root));
        for (String finding : toolFindings) findings.add(location + "optional analyzer declaration: " + finding);
        return findings;
    }

    private static boolean usesSharedGovernance(Path root) throws Exception {
        Path file = root.resolve("atf-governance/pom.xml");
        if (!Files.isRegularFile(file)) return false;
        return GovernanceFiles.children(GovernanceFiles.child(GovernanceFiles.pom(file), "dependencies"), "dependency").stream()
                .anyMatch(item -> "atf.api".equals(GovernanceFiles.text(item, "groupId", ""))
                        && "atf-governance-kit".equals(GovernanceFiles.text(item, "artifactId", "")));
    }

    static List<String> validateModuleTechnologies(Path root) throws Exception {
        List<String> findings = new ArrayList<>();
        Map<String, String> labels = Map.ofEntries(
                Map.entry("com.ai:atf-core", "Core"), Map.entry("com.ai:atf-api", "API"),
                Map.entry("com.ai:atf-playwright", "Playwright adapter"),
                Map.entry("com.ai:atf-selenium", "Selenium adapter"),
                Map.entry("com.ai:atf-reporting", "Reporting backend"),
                Map.entry("org.testng:testng", "TestNG"), Map.entry("org.snakeyaml:snakeyaml-engine", "SnakeYAML Engine"),
                Map.entry("org.projectlombok:lombok", "Lombok"), Map.entry("org.slf4j:slf4j-api", "SLF4J API"),
                Map.entry("org.slf4j:slf4j-simple", "SLF4J Simple"),
                Map.entry("org.apache.commons:commons-lang3", "Apache Commons Lang"),
                Map.entry("org.mockito:mockito-core", "Mockito"), Map.entry("io.rest-assured:rest-assured", "REST Assured"),
                Map.entry("com.tngtech.archunit:archunit", "ArchUnit"),
                Map.entry("atf.api:atf-governance-kit", "Governance Kit"),
                Map.entry("io.rest-assured:json-schema-validator", "JSON Schema validator"),
                Map.entry("com.google.code.gson:gson", "Gson"), Map.entry("com.microsoft.playwright:playwright", "Playwright"),
                Map.entry("org.seleniumhq.selenium:selenium-java", "Selenium Java"),
                Map.entry("com.aventstack:extentreports", "ExtentReports"));
        for (String module : GovernanceFiles.MODULES) {
            Path file = root.resolve(module + "/README.md"), pom = root.resolve(module + "/pom.xml");
            String location = module + "/README.md:1 DOC-MODULE-TECHNOLOGY ";
            if (!Files.isRegularFile(file) || !Files.isRegularFile(pom)) {
                findings.add(location + "retain the module guide and its direct declaration owner");
                continue;
            }
            Map<String, String> expected = new LinkedHashMap<>();
            for (org.w3c.dom.Element dependency : GovernanceFiles.children(
                    GovernanceFiles.child(GovernanceFiles.pom(pom), "dependencies"), "dependency")) {
                String key = GovernanceFiles.text(dependency, "groupId", "") + ':'
                        + GovernanceFiles.text(dependency, "artifactId", "");
                String classifier = GovernanceFiles.text(dependency, "classifier", "");
                String type = GovernanceFiles.text(dependency, "type", "jar");
                String label = labels.get(key);
                if (key.equals("com.ai:atf-core") && classifier.equals("tests") && type.equals("test-jar")) {
                    label = "Core fixtures";
                } else if (!classifier.isEmpty() || !type.equals("jar")) {
                    label = null;
                }
                if (label == null) {
                    findings.add(location + "review the technology catalogue for active declaration " + key
                            + " classifier=" + classifier + " type=" + type);
                } else if (expected.putIfAbsent(label, GovernanceFiles.text(dependency, "scope", "compile")) != null) {
                    findings.add(location + "duplicate active declaration for " + label);
                }
            }
            String raw = Files.readString(file);
            Matcher comments = Pattern.compile("(?s)<!--.*?(?:-->|\\z)").matcher(raw);
            StringBuffer masked = new StringBuffer();
            while (comments.find()) comments.appendReplacement(masked,
                    Matcher.quoteReplacement(comments.group().replaceAll("[^\\r\\n]", " ")));
            comments.appendTail(masked);
            List<String> lines = withoutFences(List.of(masked.toString().split("\\R", -1)), root, file,
                    new ArrayList<>(), new HashSet<>());
            List<Integer> anchors = new ArrayList<>();
            for (int index = 0; index < lines.size(); index++) {
                if (lines.get(index).strip().equals("<a id=\"module-technologies\"></a>")) anchors.add(index);
            }
            if (anchors.size() != 1) {
                findings.add(location + "retain exactly one real module-technologies disclosure");
                continue;
            }
            int anchor = anchors.get(0), opening = anchor + 1, closing = opening + 1;
            while (opening < lines.size() && lines.get(opening).isBlank()) opening++;
            closing = opening + 1;
            while (closing < lines.size() && !lines.get(closing).strip().equals("</details>")) closing++;
            long headings = lines.subList(0, anchor).stream().filter(line -> line.startsWith("## ")).count();
            if (opening >= lines.size() || !lines.get(opening).strip().equals("<details>") || closing >= lines.size()
                    || headings != 1 || !lines.subList(0, anchor).stream()
                    .anyMatch(line -> !line.isBlank() && !line.startsWith("#") && !line.startsWith("<"))) {
                findings.add(location + "place one closed technology disclosure after the module overview and before detailed sections");
                continue;
            }
            Map<String, String> observed = new LinkedHashMap<>();
            int headers = 0;
            boolean owner = false;
            for (int index = opening + 1; index < closing; index++) {
                String line = lines.get(index).strip();
                owner |= line.contains("](pom.xml)");
                if (line.startsWith("<details")) findings.add(location + "keep the technology disclosure unnested");
                if (!isTableRow(line) || isTableSeparator(line)) continue;
                List<String> cells = tableCells(line).stream().map(String::strip).collect(Collectors.toList());
                if (cells.size() != 3 || cells.stream().anyMatch(String::isBlank)) {
                    findings.add(location + "use three nonempty technology, role and Maven scope cells");
                    continue;
                }
                String label = cells.get(0).replaceAll("\\[([^]]+)]\\([^)]+\\)", "$1");
                if (Set.of("Technology", "Tehnologie").contains(label)) {
                    headers++;
                    if (index + 1 >= closing || !isTableSeparator(lines.get(index + 1))
                            || tableCells(lines.get(index + 1)).size() != 3)
                        findings.add(location + "retain the three-column Markdown table separator");
                    continue;
                }
                if (!cells.get(2).matches("`(?:compile|runtime|provided|test)`"))
                    findings.add(location + label + " needs one explicit Maven scope");
                if (observed.putIfAbsent(label, cells.get(2).replace("`", "")) != null)
                    findings.add(location + "duplicate technology " + label);
                if (Set.of("Core", "API", "Playwright adapter", "Selenium adapter", "Reporting backend").contains(label)) {
                    String artifact = labels.entrySet().stream().filter(entry -> entry.getValue().equals(label))
                            .map(Map.Entry::getKey).findFirst().orElseThrow().substring("com.ai:".length());
                    if (!cells.get(0).contains("](../" + artifact + "/README.md)"))
                        findings.add(location + label + " needs its actual module owner route");
                } else if (label.equals("Core fixtures")
                        && !cells.get(0).contains("](../docs/testing/Module_Test_Ownership.md)")) {
                    findings.add(location + "Core fixtures need the private verification owner route");
                }
            }
            if (headers != 1 || !owner) findings.add(location + "retain one table header and the owning pom.xml route");
            for (Map.Entry<String, String> dependency : expected.entrySet()) {
                if (!dependency.getValue().equals(observed.get(dependency.getKey())))
                    findings.add(location + dependency.getKey() + " expects active direct scope " + dependency.getValue()
                            + "; observed " + observed.getOrDefault(dependency.getKey(), "absent"));
            }
            for (String technology : observed.keySet()) {
                if (!expected.containsKey(technology)) findings.add(location + "unowned or transitive-only technology " + technology);
            }
        }
        return findings;
    }

}
