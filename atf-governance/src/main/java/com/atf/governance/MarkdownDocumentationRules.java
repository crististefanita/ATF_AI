package com.atf.governance;

import java.net.URLDecoder;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;

/** Narrow, executable documentation contracts, without J0 workspace or style catalogs. */
final class MarkdownDocumentationRules {
    private static final Pattern FENCE = Pattern.compile("^ {0,3}(`{3,}|~{3,})(.*)$");
    private static final Pattern LINK = Pattern.compile("\\[[^]\\r\\n]+]\\((<[^>]+>|(?:[^()\\r\\n]|\\([^()\\r\\n]*\\))+)\\)");
    private static final Pattern REFERENCE_DEFINITION = Pattern.compile("^ {0,3}\\[([^]\\r\\n]+)]:\\s*(?:<([^>]+)>|(\\S+))(?:\\s+.*)?$");
    private static final Pattern REFERENCE = Pattern.compile("!?\\[([^]\\r\\n]+)](?:\\[([^]\\r\\n]*)])?");
    private static final Pattern HEADING = Pattern.compile("^ {0,3}#{1,6}\\s+(.+?)\\s*#*\\s*$");
    private static final Pattern EDITORIAL_ARTIFACT = Pattern.compile("@@CODE_\\d+@@|ZXQ\\d+ZQ|\\u2581");
    private static final Pattern TABLE_NUMBER = Pattern.compile("(?<![\\p{L}\\p{N}_])\\d+(?:[.,/-]\\d+)*(?:%)?");
    private static final Pattern EXPLICIT_ANCHOR = Pattern.compile("<(?:a|h[1-6])\\b[^>]*(?:id|name)=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
    // A deterministic guard for known Romanian remnants, not a general language detector.
    private static final Pattern ROMANIAN_PROSE = Pattern.compile(
            "\\b(?:pentru|păstrează|pastreaza|fișiere|fisiere|rularea|rulare|verificările|verificarile|"
                    + "documentație|documentatie|schimbările|schimbarile|configurația|configuratia|"
                    + "proprietarul|responsabilități|responsabilitati|testele|raportului|următoarele|urmatoarele|"
                    + "ghid|pornire|acest|aceste|această|aceasta|pornește|porneste|validează|valideaza|facturile|"
                    + "utilizator|utilizatori|factura|raspuns|răspuns|eroare|incercari|încercări|rezultat|asteapta|așteaptă|reincearca|reîncearcă|validare|"
                    + "browserul|fiecare|după|dupa|fără|fara|înainte|inainte|între|verificare|configurare|"
                    + "configurație|configuratie|sunt|este|și|sau)\\b|[ășțĂȘȚ]",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern DIAGRAM_TYPE = Pattern.compile(
            "^(?:flowchart\\b|graph\\b|sequenceDiagram\\b|classDiagram\\b|stateDiagram(?:-v2)?\\b|"
                    + "erDiagram\\b|gantt\\b|journey\\b|mindmap\\b|timeline\\b|quadrantChart\\b|pie\\b).*");
    private static final String LIVING = "docs/Living_Architecture_UI_API_doc_v1_0";
    private static final List<String> EXAMPLE_READMES = List.of("atf-playwright/README.md", "atf-selenium/README.md");
    private static final Pattern FEEDBACK_ID = Pattern.compile("[A-Z]+-\\d{3}");
    private static final String EDITION = "docs/governance/readme-edition.properties";
    private static final List<String> ARTIFACT_GUIDES = List.of(
            "artifacts/README.md", "artifacts/reports/README.md", "artifacts/atlas/README.md");

    private MarkdownDocumentationRules() { }

    static Pattern languageMarkers() { return ROMANIAN_PROSE; }

    /** Localized schema values are data, shared by presentation rules and their controls. */
    static ModuleOrientationLabels moduleOrientationLabels(boolean romanian) {
        return romanian
                ? new ModuleOrientationLabels("## Pe scurt", "| Decizie | Contract |", List.of("Rezultat", "Limita integrării", "Verificare"))
                : new ModuleOrientationLabels("## At a glance", "| Decision | Contract |", List.of("Result", "Consumer boundary", "Verify"));
    }

    static final class ModuleOrientationLabels {
        final String heading;
        final String header;
        final List<String> keys;
        private ModuleOrientationLabels(String heading, String header, List<String> keys) {
            this.heading = heading;
            this.header = header;
            this.keys = keys;
        }
    }

    static List<String> validate(Path root) throws Exception {
        List<String> violations = new ArrayList<>();
        String edition = readmeEdition(root, violations);
        Map<String, Set<String>> execution = executionInventory(root);
        Set<Path> diagramDocuments = new HashSet<>();
        List<String> required = new ArrayList<>(List.of("README.md", "docs/README.md", "docs/Architecture.md",
                "docs/Testing.md", "docs/Testing_Commands.md", "docs/Development.md", "docs/feedback/README.md",
                "docs/governance/README.md", "docs/governance/Code_And_Documentation_Policy.md", "docs/governance/Failure_Diagnostics.md",
                "atf-atlas/README.md", "atf-atlas/Coverage_Map.md", LIVING + ".md", LIVING + ".html"));
        for (String module : GovernanceFiles.MODULES) required.add(module + "/README.md");
        required.addAll(ARTIFACT_GUIDES);
        required.addAll(List.of("artifacts/atlas/Project_Map_Template.md", "tools/collect-artifacts.mjs", "tools/collect-artifacts.test.mjs",
                "tools/verify-atlas.mjs", "tools/verify-atlas.test.mjs",
                "atf-atlas/Report_Contract.md", "atf-atlas/Knowledge_Base.md", "atf-atlas/assets/atlas.css",
                "atf-atlas/knowledge/atlas-contracts.json", "tools/atlas-semantics.mjs", "tools/atlas-semantics.test.mjs", "tools/atlas-reader.mjs", "tools/atlas-reader.test.mjs", "tools/atlas-reader-graphs.mjs", "tools/atlas-reader-graphs.test.mjs", "tools/atlas-calibration.mjs", "tools/atlas-calibration.test.mjs", "tools/atlas-report.mjs", "tools/atlas-report.test.mjs",
                "tools/atlas-knowledge.mjs", "tools/atlas-knowledge.test.mjs", "tools/atlas-diagnostics.mjs",
                "tools/atlas-bundle.mjs", "tools/atlas-bundle.test.mjs",
                "tools/atlas-execution.mjs", "tools/atlas-execution.test.mjs",
                "tools/atlas-understanding.mjs", "tools/atlas-understanding.test.mjs",
                "tools/atlas-behavior.mjs", "tools/atlas-behavior.test.mjs"));
        for (String file : required) {
            if (!Files.isRegularFile(root.resolve(file))) violations.add(file + ":1 DOC-MISSING maintain the owning documentation");
        }
        for (Path file : GovernanceFiles.files(root, ".md")) {
            if (file.getFileName().toString().equalsIgnoreCase("AGENTS.md")) {
                violations.add(GovernanceFiles.relative(root, file) + ":1 DOC-AGENT-CONTROL keep project rules in owner documentation, not agent instruction files");
            }
            List<String> lines = Files.readAllLines(file);
            boolean english = !edition.equals("ro");
            List<String> visible = withoutFences(lines, root, file, violations, diagramDocuments, english);
            List<String> proseLines = withoutInlineCode(visible);
            validateLinks(root, file, proseLines, violations);
            if (!GovernanceFiles.relative(root, file).startsWith("docs/feedback/")) {
                validateDocumentedFences(root, file, lines, execution, violations);
                validateStableLifecycle(root, file, proseLines, violations);
            }
            for (int index = 0; index < proseLines.size(); index++) {
                if (REFERENCE_DEFINITION.matcher(proseLines.get(index)).matches()) continue;
                String prose = visibleProse(proseLines.get(index));
                if (english && ROMANIAN_PROSE.matcher(prose).find()) {
                    violations.add(location(root, file, index) + "DOC-LANGUAGE known Romanian prose marker; maintain English documentation");
                }
            }
            validateReadmeStyle(root, file, proseLines, violations);
            validateTableReadability(root, file, visible, violations);
            validateMarkdownHeadings(root, file, proseLines, violations);
            String relative = GovernanceFiles.relative(root, file);
            if (relative.equals("atf-api/README.md")) violations.addAll(validateApiSettings(root, lines));
            if (relative.equals("README.md")) validateRootReadme(root, file, visible, lines, violations);
            if (EXAMPLE_READMES.contains(relative)) {
                if (compilationExamples(lines).stream().noneMatch(example -> !example.isBlank())) {
                    violations.add(relative + ":1 DOC-README-EXAMPLE include a complete public consumer example marked java compile");
                }
                if (!diagramDocuments.contains(file)) {
                    violations.add(relative + ":1 DOC-README-ARCHITECTURE include the actual provider/lifecycle diagram");
                }
            }
            if (GovernanceFiles.MODULES.stream().anyMatch(module -> relative.equals(module + "/README.md"))
                    || relative.equals("atf-atlas/README.md") || ARTIFACT_GUIDES.contains(relative)) {
                String orientation = GovernanceFiles.MODULES.stream().anyMatch(module -> relative.equals(module + "/README.md"))
                        ? "Overview|At a glance" : "Overview";
                for (String section : List.of(orientation, "Ownership", "Verification|Execution")) {
                    if (visible.stream().map(MarkdownDocumentationRules::canonicalReadmeLine)
                            .noneMatch(line -> line.matches("^## (?:" + section + ")(?:\\s.*)?$"))) {
                        violations.add(relative + ":1 DOC-OWNER missing owner section: " + section);
                    }
                }
            }
            if ((relative.equals("README.md") || relative.equals("docs/Architecture.md"))
                    && !diagramDocuments.contains(file)) {
                violations.add(relative + ":1 DOC-DIAGRAM include a maintained module or runtime diagram");
            }
            if (relative.equals("README.md")) {
                String document = String.join("\n", visible);
                for (String module : GovernanceFiles.MODULES) {
                    if (!document.contains(module)) violations.add(relative + ":1 DOC-MODULE missing " + module);
                }
            }
        }
        validateBuildFacts(root, violations);
        validateFeedback(root, violations);
        validateAtlasBoundary(root, violations);
        validateLivingPair(root, violations);
        Path englishPolicy = root.resolve("docs/governance/Code_And_Documentation_Policy.md");
        if (Files.isRegularFile(englishPolicy)
                && !Files.readString(englishPolicy).replaceAll("\\s+", " ").contains("MUST be written in English")) {
            violations.add("docs/governance/Code_And_Documentation_Policy.md:1 DOC-ENGLISH-REQUIREMENT retain the explicit mandatory English source/comment contract");
        }
        return violations;
    }

    private static List<String> visibleRootReadme(Path root, Path file, List<String> findings) throws Exception {
        return withoutFences(List.of(maskRootComments(Files.readString(file)).split("\\R", -1)),
                root, file, findings, new HashSet<>());
    }

    static List<String> validateAtAGlance(Path root) throws Exception {
        List<String> findings = new ArrayList<>();
        Path file = root.resolve("README.md");
        String rule = "README.md:1 DOC-README-AT-A-GLANCE ";
        if (!Files.isRegularFile(file)) return List.of(rule + "missing root orientation");
        List<String> lines = visibleRootReadme(root, file, findings);
        String heading = readmeEdition(root, findings).equals("ro") ? "## Pe scurt" : "## At a glance";
        List<Integer> sections = new ArrayList<>(), orientations = new ArrayList<>(), aliases = new ArrayList<>();
        int depth = 0;
        int[] depths = new int[lines.size()];
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).strip();
            depths[index] = depth;
            if (line.matches("##\\s+.*")) sections.add(index);
            if (line.equals(heading)) orientations.add(index);
            if (line.equals("<a id=\"at-a-glance\"></a>")) aliases.add(index);
            Matcher tags = Pattern.compile("</?details\\b[^>]*>", Pattern.CASE_INSENSITIVE).matcher(withoutInlineCode(List.of(line)).get(0));
            while (tags.find()) depth += tags.group().startsWith("</") ? -1 : 1;
        }
        if (orientations.size() != 1 || sections.isEmpty() || !orientations.get(0).equals(sections.get(0))
                || depths[orientations.get(0)] != 0 || aliases.size() != 1
                || aliases.get(0) >= orientations.get(0) || depths[aliases.get(0)] != 0
                || lines.subList(0, sections.get(0)).stream().anyMatch(line -> line.contains("<details"))) {
            findings.add(rule + "use one open first " + heading + " with its stable at-a-glance target, before disclosures");
            return findings;
        }
        int start = orientations.get(0) + 1, end = sections.size() > 1 ? sections.get(1) : lines.size();
        RootOverview overview = rootOverview(lines);
        int map = -1;
        for (int index = start; index + 1 < end; index++) {
            if (tableCells(lines.get(index)).stream().map(MarkdownDocumentationRules::canonicalModuleHeader)
                    .collect(Collectors.toList()).equals(List.of("Module", "Responsibility"))
                    && isTableSeparator(lines.get(index + 1))) { map = index; break; }
        }
        if (!overview.orientation || !overview.moduleMap || !overview.technologySection || map < 0
                || lines.subList(start, map).stream().anyMatch(line -> line.contains("<details"))) {
            findings.add(rule + "keep the single open two-column module map before technology detail inside orientation");
            return findings;
        }
        String prose = lines.subList(start, map).stream().map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("<")).collect(Collectors.joining(" "));
        int words = prose.isBlank() ? 0 : prose.split("\\s+").length;
        if (words < 8 || words > 60) findings.add(rule + "introduce purpose and ownership in 8–60 words before the module map");
        return findings;
    }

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
        String[][] technologies = {
                {"Java + Maven", "pom.xml", "", ""},
                {"TestNG", "atf-core/README.md", "", ""},
                {"REST Assured", "atf-api/README.md", "", ""},
                {"Playwright", "atf-playwright/README.md", "", ""},
                {"Selenium WebDriver", "atf-selenium/README.md", "", ""},
                {"ExtentReports", "atf-reporting/README.md", "", "optional"},
                {"Mockito", "docs/Module_Test_Ownership.md", "", "test"},
                {"ArchUnit", "atf-governance/README.md", "", "test"},
                {"SpotBugs + PMD/CPD + Checkstyle", "docs/Static_Analysis.md", "", "discovery"},
                {"Gson", "atf-api/README.md", "atf-selenium/README.md", ""},
                {"SnakeYAML Engine", "atf-core/src/main/java/com/support/README.md", "", ""},
                {"Lombok", "pom.xml", "", "provided"},
                {"SLF4J", "atf-core/README.md", "", ""},
                {"Markdown + Mermaid", "docs/README.md", "", ""},
                {"Node.js", "atf-governance/tools/readme-rendering.mjs", "tools/verify-atlas.mjs", "maintenance"}
        };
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
        Set<String> expected = Arrays.stream(technologies).map(row -> row[0]).collect(Collectors.toSet());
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
                    findings.add(location + "static analysis must retain its explicit build-tool discovery scope");
            } else if (!technology[3].isEmpty() && !row.get(2).endsWith('`' + technology[3] + '`')) {
                findings.add(location + technology[0] + " must retain scope " + technology[3]);
            }
        }
        String[][] declarations = {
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
        };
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
        for (String finding : toolFindings) findings.add(location + "optional analyzer declaration: " + finding);
        return findings;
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
                        && !cells.get(0).contains("](../docs/Module_Test_Ownership.md)")) {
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

    static List<String> validateApiSettings(Path root, List<String> lines) throws Exception {
        List<String> findings = new ArrayList<>();
        String location = "atf-api/README.md:1 DOC-API-CONFIG ";
        java.util.Map<String, String> owners = new java.util.LinkedHashMap<>();
        for (String source : List.of("client/ApiConfigKeys.java", "utils/WaitUtils.java")) {
            Path file = root.resolve("atf-api/src/main/java/com/api/" + source);
            if (!Files.isRegularFile(file)) { findings.add(location + "missing settings owner " + source); continue; }
            for (String key : JavaSourceScanner.declaredStringValues(Files.readString(file))) {
                if (key.startsWith("api.") || key.equals("console.details.enabled"))
                    owners.put(key, "src/main/java/com/api/" + source);
            }
        }
        Path defaultsFile = root.resolve("atf-core/src/main/resources/framework.properties");
        java.util.Properties defaults = new java.util.Properties();
        if (Files.isRegularFile(defaultsFile)) try (var reader = Files.newBufferedReader(defaultsFile)) { defaults.load(reader); }
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        String fence = null;
        boolean comment = false;
        int lineNumber = 0;
        for (String raw : lines) {
            lineNumber++;
            String line = raw.strip();
            if (comment) { if (line.contains("-->")) comment = false; continue; }
            if (line.startsWith("<!--")) { comment = !line.contains("-->"); continue; }
            Matcher marker = Pattern.compile("^(`{3,}|~{3,})(.*)$").matcher(line);
            if (fence != null) {
                if (marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                        && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) fence = null;
                continue;
            }
            if (marker.matches()) { fence = marker.group(1); continue; }
            if (!line.startsWith("|") || !line.endsWith("|")) continue;
            String[] cells = line.substring(1, line.length() - 1).split("\\|", -1);
            String key = cells[0].replace("`", "").strip();
            if (!key.startsWith("api.") && !key.equals("console.details.enabled")) continue;
            counts.merge(key, 1, Integer::sum);
            String admission = key.equals("console.details.enabled") ? "true / false"
                    : key.equals("api.rate.limit.max.retries") ? ">= 0" : "> 0";
            if (!owners.containsKey(key) || cells.length != 4
                    || !cells[1].replace("`", "").strip().equals(defaults.getProperty(key))
                    || !cells[2].replace("`", "").strip().equals(admission)
                    || !cells[3].contains("](" + owners.get(key) + ")")) {
                findings.add("atf-api/README.md:" + lineNumber + " DOC-API-CONFIG " + key
                        + " requires its live default, admission " + admission + " and linked source owner");
            }
        }
        if (owners.isEmpty()) findings.add(location + "no declared API settings were discovered");
        for (String key : owners.keySet()) if (counts.getOrDefault(key, 0) != 1)
            findings.add(location + key + " must appear exactly once in the four-column settings table");
        return findings;
    }

    static String readmeEdition(Path root, List<String> violations) {
        Properties policy = new Properties();
        try (java.io.Reader input = Files.newBufferedReader(root.resolve(EDITION))) {
            policy.load(input);
            String language = policy.getProperty("language", "");
            long settings = Files.readAllLines(root.resolve(EDITION)).stream().map(String::strip)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#") && !line.startsWith("!")).count();
            if (settings == 1 && policy.size() == 1 && Set.of("en", "ro").contains(language)) return language;
        } catch (java.io.IOException | IllegalArgumentException invalid) {
            // A missing or malformed policy fails closed; it never grants a language exception.
        }
        violations.add(EDITION + ":1 DOC-EDITION declare exactly language=en or language=ro");
        return "en";
    }

    private static String maskRootComments(String source) {
        Matcher comments = Pattern.compile("(?s)<!--.*?(?:-->|\\z)").matcher(source);
        StringBuffer visible = new StringBuffer();
        while (comments.find()) comments.appendReplacement(visible,
                Matcher.quoteReplacement(comments.group().replaceAll("[^\\r\\n]", " ")));
        comments.appendTail(visible);
        return visible.toString();
    }

    /** Projects visible orientation once for the root-map and technology guards. */
    private static RootOverview rootOverview(List<String> lines) {
        List<String> expected = GovernanceFiles.MODULES.stream()
                .map(module -> "[" + module + "](" + module + "/README.md)").collect(Collectors.toList());
        int technology = lines.size();
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).strip().equals("<a id=\"technology-stack\"></a>")) { technology = index; break; }
        }
        String section = "", firstSection = "";
        int depth = 0, maps = 0;
        boolean moduleMap = false, technologySection = false;
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).strip();
            Matcher details = Pattern.compile("(?i)<(/?)details\\b[^>]*>")
                    .matcher(withoutInlineCode(List.of(line)).get(0));
            while (details.find()) depth = details.group(1).isEmpty() ? depth + 1 : Math.max(0, depth - 1);
            if (index == technology) technologySection = depth == 0 && section.equals("## At a glance");
            if (depth == 0 && line.matches("^##\\s+.*")) {
                section = canonicalReadmeLine(line.replaceFirst("^##\\s+", "## "));
                if (firstSection.isEmpty()) firstSection = section;
            }
            if (index + 1 >= lines.size() || !tableCells(line).stream()
                    .map(MarkdownDocumentationRules::canonicalModuleHeader).collect(Collectors.toList())
                    .equals(List.of("Module", "Responsibility")) || !isTableSeparator(lines.get(index + 1))) continue;
            maps++;
            List<String> modules = new ArrayList<>();
            int row = index + 2;
            while (row < lines.size() && isTableRow(lines.get(row))) {
                List<String> cells = tableCells(lines.get(row));
                modules.add(cells.size() == 2 && !cells.get(1).isBlank() ? cells.get(0).strip() : "");
                row++;
            }
            if (depth == 0 && section.equals("## At a glance") && index < technology && row <= technology)
                moduleMap = modules.equals(expected);
        }
        return new RootOverview(firstSection.equals("## At a glance"), moduleMap && maps == 1, technologySection);
    }

    private static final class RootOverview {
        private final boolean orientation;
        private final boolean moduleMap;
        private final boolean technologySection;
        private RootOverview(boolean orientation, boolean moduleMap, boolean technologySection) {
            this.orientation = orientation;
            this.moduleMap = moduleMap;
            this.technologySection = technologySection;
        }
    }

    private static String canonicalReadmeLine(String line) {
        return line.replace("## Pe scurt", "## At a glance").replace("## Designul într-o singură imagine", "## The design in one view")
                .replace("## Cum rulează o verificare", "## How a check runs")
                .replace("## Cum alegi calea consumatorului", "## How to choose a consumer route")
                .replace("## Construiește și verifică", "## Build and verify")
                .replace("## Citește în funcție de sarcină", "## Read by task")
                .replace("## Prezentare generală", "## Overview")
                .replace("## Responsabilități", "## Ownership").replace("## Verificare", "## Verification")
                .replace("## Execuție", "## Execution").replace("## TODO-uri active", "## Active TODOs")
                .replace("## Corecții verificate", "## Verified corrections")
                .replace("Constatare", "Finding").replace("Responsabil", "Owner")
                .replace("Prioritate (1-100)", "Priority (1-100)").replace("Calitate (1-100)", "Quality (1-100)")
                .replace("Stare", "Status").replace("Dovada închiderii", "Closure evidence")
                .replace("Impact / risc / urgență", "Impact / risk / urgency")
                .replace("Corectitudine / verificare / claritate", "Correctness / verification / clarity")
                .replace("Limitele dovezilor", "Evidence scope");
    }

    private static void validateRootReadme(Path root, Path file, List<String> visible, List<String> source,
                                           List<String> violations) {
        Pattern editionBranch = Pattern.compile("(?i)(?<![a-z0-9])main[_-]\\s*ro(?![a-z0-9])");
        Pattern encodedAscii = Pattern.compile("%[0-9a-fA-F]{2}");
        for (int index = 0; index < source.size(); index++) {
            String line = source.get(index);
            // Normalize ASCII branch identifiers even beside a literal percent sign.
            line += " " + encodedAscii.matcher(line).replaceAll(match -> Matcher.quoteReplacement(
                    String.valueOf((char) Integer.parseInt(match.group().substring(1), 16))));
            if (editionBranch.matcher(line).find()) {
                violations.add(location(root, file, index) + "DOC-README-EDITION keep translated-branch references in the edition guide, not the root orientation page");
            }
        }
        Set<String> requiredSections = Set.of("the-design-in-one-view", "how-a-check-runs",
                "how-to-choose-a-consumer-route", "build-and-verify", "read-by-task");
        Set<String> foundSections = anchors(visible);
        for (String section : requiredSections) {
            if (!foundSections.contains(section)) {
                violations.add(location(root, file, 0) + "DOC-README-ROUTE keep the root guide's orientation, execution, consumer-choice, verification and reading-map sections");
                break;
            }
        }

        String document = String.join("\n", visible).replace('\\', '/');
        for (String route : List.of("atf-playwright/README.md#consumer-example",
                "atf-selenium/README.md#consumer-example", "docs/Architecture.md", "docs/Testing.md")) {
            if (!document.contains(route)) {
                violations.add(location(root, file, 0) + "DOC-README-ROUTE route detailed provider examples and verification to their owner guides; missing " + route);
            }
        }
        if (!compilationExamples(source).isEmpty()) {
            violations.add(location(root, file, 0) + "DOC-README-EXAMPLE-PLACEMENT keep compilable provider examples in their adapter READMEs; use the root guide for orientation and routes");
        }

        RootOverview overview = rootOverview(List.of(maskRootComments(String.join("\n", visible)).split("\n", -1)));
        if (!overview.orientation) {
            violations.add(location(root, file, 0) + "DOC-README-ORIENTATION start with a visible At a glance section before secondary details");
        }
        if (!overview.moduleMap) {
            violations.add(location(root, file, 0) + "DOC-README-MODULE-TABLE keep one visible two-column seven-module map in At a glance before the technology disclosure");
        }

        Set<String> diagramSections = rootDiagramSections(source);
        for (String required : List.of("the-design-in-one-view", "how-a-check-runs")) {
            if (!diagramSections.contains(required)) {
                violations.add(location(root, file, 0) + "DOC-README-DIAGRAM keep the module dependency map under the design section and the API/UI execution flow under the check-run section");
            }
        }
    }

    private static Set<String> rootDiagramSections(List<String> source) {
        Set<String> found = new HashSet<>();
        String section = "";
        String fence = null;
        Pattern levelTwo = Pattern.compile("^ {0,3}##\\s+(.+?)\\s*#*\\s*$");
        for (String line : source) {
            Matcher marker = FENCE.matcher(line);
            if (fence == null) {
                Matcher heading = levelTwo.matcher(canonicalReadmeLine(line));
                if (heading.matches()) section = headingSlug(heading.group(1));
                if (marker.matches()) {
                    if (marker.group(2).strip().equals("mermaid")
                            && Set.of("the-design-in-one-view", "how-a-check-runs").contains(section)) {
                        found.add(section);
                    }
                    fence = marker.group(1);
                }
            } else if (marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                    && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) {
                fence = null;
            }
        }
        return found;
    }

    private static String headingSlug(String heading) {
        return heading.toLowerCase(Locale.ROOT)
                .replaceAll("\\[([^]]+)]\\([^)]+\\)", "$1")
                .replaceAll("<[^>]+>", "").replaceAll("[^\\p{L}\\p{N} _-]", "")
                .strip().replace(' ', '-');
    }

    private static String canonicalModuleHeader(String value) {
        String header = value.strip();
        if (header.equalsIgnoreCase("Modul")) return "Module";
        if (header.equalsIgnoreCase("Responsabilitate")) return "Responsibility";
        return header;
    }

    /** Short prose cells keep Markdown tables scannable; the bound is a review signal, not a renderer guarantee. */
    private static void validateTableReadability(Path root, Path file, List<String> lines,
                                                       List<String> violations) {
        if (GovernanceFiles.relative(root, file).startsWith("docs/feedback/")
                && !file.getFileName().toString().equalsIgnoreCase("README.md")) return;
        for (int index = 0; index + 1 < lines.size(); index++) {
            if (!isTableRow(lines.get(index)) || !isTableSeparator(lines.get(index + 1))) continue;
            int columns = tableCells(lines.get(index)).size();
            for (int row = index + 2; row < lines.size() && isTableRow(lines.get(row)); row++) {
                List<String> cells = tableCells(lines.get(row));
                if (cells.size() != columns) {
                    violations.add(location(root, file, row) + "DOC-TABLE-SHAPE keep each Markdown row aligned with its declared columns");
                    continue;
                }
                for (int column = 0; column < cells.size(); column++) {
                    String prose = visibleProse(cells.get(column)).replaceAll("\\[([^]]+)]", "$1")
                            .replaceAll("\\s+", " ").strip();
                    int words = prose.isEmpty() ? 0 : prose.split("\\s+").length;
                    if (prose.length() > 140 || words > 22) {
                        violations.add(location(root, file, row) + "DOC-TABLE-LONG-CELL column " + (column + 1)
                                + " has " + prose.length() + " visible characters and " + words
                                + " words; move explanation to nearby prose or split the table");
                    }
                }
            }
        }
    }

    private static boolean isTableRow(String line) {
        return line.strip().startsWith("|") && tableCells(line).size() >= 2;
    }

    private static boolean isTableSeparator(String line) {
        if (!line.strip().startsWith("|")) return false;
        List<String> cells = tableCells(line);
        return cells.size() >= 2 && cells.stream().allMatch(cell -> cell.strip().matches(":?-{3,}:?"));
    }

    private static List<String> tableCells(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        int codeDelimiter = 0;
        for (int index = 0; index < line.length(); index++) {
            char value = line.charAt(index);
            if (value == '\\' && index + 1 < line.length() && line.charAt(index + 1) == '|') {
                cell.append('|');
                index++;
                continue;
            }
            if (value == '`') {
                int end = index + 1;
                while (end < line.length() && line.charAt(end) == '`') end++;
                int run = end - index;
                if (codeDelimiter == 0) codeDelimiter = run;
                else if (run == codeDelimiter) codeDelimiter = 0;
                cell.append(line, index, end);
                index = end - 1;
                continue;
            }
            if (value == '|' && codeDelimiter == 0) {
                cells.add(cell.toString());
                cell.setLength(0);
            } else cell.append(value);
        }
        cells.add(cell.toString());
        if (!cells.isEmpty() && cells.get(0).isBlank() && line.stripLeading().startsWith("|")) cells.remove(0);
        if (!cells.isEmpty() && cells.get(cells.size() - 1).isBlank() && line.stripTrailing().endsWith("|")) {
            cells.remove(cells.size() - 1);
        }
        return cells;
    }

    private static void validateReadmeStyle(Path root, Path file, List<String> lines, List<String> violations) {
        java.util.Deque<Boolean> details = new java.util.ArrayDeque<>();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (EDITORIAL_ARTIFACT.matcher(line).find()) {
                violations.add(location(root, file, index) + "DOC-EDITORIAL remove unresolved translation or drafting markers from visible prose");
            }
            if (Pattern.compile("(?i)<(?:font|center|script|style)\\b|\\bstyle\\s*=").matcher(line).find()) {
                violations.add(location(root, file, index) + "DOC-README-STYLE use semantic Markdown rather than presentation markup");
            }
            Matcher tags = Pattern.compile("(?i)<(/?)(details|summary)\\b[^>]*>").matcher(line);
            while (tags.find()) {
                boolean closing = tags.group(1).equals("/");
                if (tags.group(2).equalsIgnoreCase("details")) {
                    if (!closing) details.push(false);
                    else if (details.isEmpty() || !details.pop()) {
                        violations.add(location(root, file, index) + "DOC-README-DETAILS balance details and provide a summary");
                    }
                } else if (!closing) {
                    if (details.isEmpty() || details.peek()) {
                        violations.add(location(root, file, index) + "DOC-README-DETAILS summary belongs to one open details block");
                    } else { details.pop(); details.push(true); }
                }
            }
        }
        if (!details.isEmpty()) violations.add(GovernanceFiles.relative(root, file) + ":1 DOC-README-DETAILS close every details block");
    }

    private static void validateMarkdownHeadings(Path root, Path file, List<String> lines, List<String> violations) {
        int titles = 0, previous = 0;
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (!HEADING.matcher(line).matches()) continue;
            String heading = line.stripLeading();
            int level = 0;
            while (level < heading.length() && heading.charAt(level) == '#') level++;
            if (level == 1) titles++;
            if ((previous == 0 && level != 1) || level > previous + 1) {
                violations.add(location(root, file, index) + "DOC-HEADING begin with H1 and descend one heading level at a time");
            }
            previous = level;
        }
        if (titles != 1) violations.add(GovernanceFiles.relative(root, file) + ":1 DOC-TITLE expected one H1, found " + titles);
    }

    /** Compare materialized editions without Git, browser execution or runtime changes. */
    static List<String> validateReadmeParity(Path englishRoot, Path romanianRoot) throws Exception {
        List<String> violations = new ArrayList<>();
        if (!readmeEdition(englishRoot, violations).equals("en") || !readmeEdition(romanianRoot, violations).equals("ro")) {
            violations.add("DOC-EDITION-PAIR expected English source and Romanian destination");
        }
        Map<String, Path> english = new java.util.TreeMap<>();
        Map<String, Path> romanian = new java.util.TreeMap<>();
        for (Path file : GovernanceFiles.files(englishRoot, "")) english.put(GovernanceFiles.relative(englishRoot, file), file);
        for (Path file : GovernanceFiles.files(romanianRoot, "")) romanian.put(GovernanceFiles.relative(romanianRoot, file), file);
        Set<String> inventory = new java.util.TreeSet<>(english.keySet());
        inventory.addAll(romanian.keySet());
        for (String relative : inventory) {
            if (!english.containsKey(relative) || !romanian.containsKey(relative)) {
                violations.add(relative + ": DOC-EDITION-INVENTORY both editions need the same project paths");
                continue;
            }
            if (relative.equals(EDITION)) continue;
            Path en = english.get(relative), ro = romanian.get(relative);
            if (relative.endsWith(".md")) {
                List<String> enLines = Files.readAllLines(en), roLines = Files.readAllLines(ro);
                List<String> enContract = readmeContract(enLines), roContract = readmeContract(roLines);
                if (!enContract.equals(roContract)) {
                    int mismatch = 0;
                    while (mismatch < Math.min(enContract.size(), roContract.size())
                            && enContract.get(mismatch).equals(roContract.get(mismatch))) mismatch++;
                    violations.add(relative + ": DOC-EDITION-PARITY preserve structure, commands, links and diagram topology; contract item="
                            + (mismatch + 1) + "; EN=" + contractItem(enContract, mismatch) + "; RO=" + contractItem(roContract, mismatch));
                }
                List<String> enFacts = readmeProtectedFacts(enLines), roFacts = readmeProtectedFacts(roLines);
                if (!enFacts.equals(roFacts)) {
                    int mismatch = 0;
                    while (mismatch < Math.min(enFacts.size(), roFacts.size())
                            && enFacts.get(mismatch).equals(roFacts.get(mismatch))) mismatch++;
                    violations.add(relative + ": DOC-EDITION-FACTS preserve inline code and numeric table facts; first differing protected item="
                            + (mismatch + 1) + "; English items=" + enFacts.size() + "; Romanian items=" + roFacts.size());
                }
                Set<String> missingAnchors = new java.util.TreeSet<>(anchors(enLines));
                missingAnchors.removeAll(anchors(roLines));
                if (!missingAnchors.isEmpty()) {
                    violations.add(relative + ": DOC-EDITION-ANCHOR retain English heading anchors as compatibility aliases; missing=" + missingAnchors);
                }
            } else if (relative.equals(LIVING + ".html")) {
                violations.addAll(DocumentationTranslationRules.validateHtmlParity(en, ro));
            } else {
                byte[] enBytes = Files.readAllBytes(en), roBytes = Files.readAllBytes(ro);
                if (!java.util.Arrays.equals(enBytes, roBytes)) {
                    boolean text = relative.matches(".*\\.(?:java|xml|properties|md|html|json|ya?ml|txt|css|js|mjs|cjs|svg)$")
                            || Set.of(".gitignore", ".gitattributes").contains(relative)
                            || relative.contains("/META-INF/services/");
                    if (!text || !Files.readString(en).replace("\r\n", "\n")
                            .equals(Files.readString(ro).replace("\r\n", "\n"))) {
                        violations.add(relative + ": DOC-EDITION-CONTENT only maintained documentation translations and the edition setting may differ");
                    }
                }
            }
        }
        return violations;
    }

    private static String contractItem(List<String> contract, int index) {
        if (index >= contract.size()) return "<end>";
        String item = contract.get(index);
        return '"' + item.substring(0, Math.min(item.length(), 160)) + '"';
    }

    private static List<String> readmeContract(List<String> lines) {
        List<String> result = new ArrayList<>();
        String fence = null, language = "";
        boolean paragraph = false;
        for (String line : lines) {
            Matcher candidate = FENCE.matcher(line);
            if (candidate.matches() && (fence == null || (candidate.group(1).charAt(0) == fence.charAt(0)
                    && candidate.group(1).length() >= fence.length() && candidate.group(2).isBlank()))) {
                if (fence == null) { fence = candidate.group(1); language = candidate.group(2).strip(); result.add("fence:" + language); }
                else { fence = null; result.add("end-fence"); }
                paragraph = false;
            } else if (fence != null) {
                String content = line;
                if (language.equals("mermaid") && !line.strip().startsWith("%%")) {
                    content = content.replaceAll("(\\w+)\\[(?:\"(?:\\\\.|[^\"\\\\])*\"|[^\\[\\](){}/\\\\\"]+)]", "$1[label]")
                            .replaceAll("(\\w+)\\{[^{}\\r\\n]*}", "$1{label}").replaceAll("\\|[^|]+\\|", "|label|")
                            .replaceAll("-\\. [^.]+ \\.->", "-. label .->")
                            .replaceAll("(participant \\w+ as ).+", "$1label").replaceAll("(->>|-->>)(\\w+):.*", "$1$2:label");
                }
                result.add("code:" + content);
            } else if (line.strip().matches("<a\\s+(?:id|name)=.*</a>")) {
                // Compatibility aliases preserve incoming links without adding another prose section.
            } else {
                Matcher heading = HEADING.matcher(line);
                String shape = heading.matches() ? "heading:" + line.strip().indexOf(' ')
                        : line.strip().startsWith("|") ? "table:" + line.chars().filter(value -> value == '|').count()
                        : line.strip().matches("(?:[-+*]|\\d+[.)])\\s+.*") ? "list:" + line.replaceAll("\\S.*", "")
                                + line.strip().split("\\s+", 2)[0].replaceAll("\\d+", "n")
                        : line.strip().matches("(?i)</?(?:details|summary)\\b.*") ? line.replaceAll(">.*<", "><")
                        : line.isBlank() ? "" : "paragraph";
                if (!shape.equals("paragraph") || !paragraph) result.add(shape);
                paragraph = shape.equals("paragraph");
                Matcher link = LINK.matcher(line);
                while (link.find()) result.add("link:" + link.group(1));
                Matcher reference = REFERENCE_DEFINITION.matcher(line);
                if (reference.matches()) result.add("reference:" + (reference.group(2) == null ? reference.group(3) : reference.group(2)));
            }
        }
        return result;
    }

    /** Translation changes prose, not technical code spans or quantities in corresponding table rows. */
    private static List<String> readmeProtectedFacts(List<String> lines) {
        List<String> visible = new ArrayList<>();
        String fence = null;
        for (String line : lines) {
            Matcher marker = FENCE.matcher(line);
            if (fence == null && marker.matches()) { fence = marker.group(1); visible.add(""); }
            else if (fence != null && marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                    && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) { fence = null; visible.add(""); }
            else visible.add(fence == null ? line : "");
        }
        String source = String.join("\n", visible);
        List<String> facts = new ArrayList<>();
        for (int[] span : inlineCodeRanges(source)) {
            String payload = source.substring(span[1], span[2]).replace('\n', ' ');
            if (payload.startsWith(" ") && payload.endsWith(" ") && !payload.isBlank()) {
                payload = payload.substring(1, payload.length() - 1);
            }
            facts.add("inline:" + payload);
        }
        int row = 0;
        for (String line : withoutInlineCode(visible)) {
            if (!line.stripLeading().startsWith("|")) continue;
            row++;
            Matcher number = TABLE_NUMBER.matcher(line);
            while (number.find()) facts.add("table-row:" + row + ":number:" + number.group());
        }
        return facts;
    }

    /** Compile declared consumer examples once, separately from ordinary link/factual fixtures. */
    static List<String> validateCompilableExamples(Path root) throws Exception {
        List<String> failures = new ArrayList<>();
        javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IllegalStateException("Documentation examples require a JDK compiler");
        for (String relative : EXAMPLE_READMES) {
            Path file = root.resolve(relative);
            if (!Files.isRegularFile(file)) continue;
            for (String source : compilationExamples(Files.readAllLines(file))) {
                String identifiers = JavaSourceScanner.codeOnly(source)
                        .replaceAll("([a-z])([A-Z])", "$1 $2").replace('_', ' ');
                if (ROMANIAN_PROSE.matcher(identifiers).find()) {
                    failures.add(relative + ": DOC-CODE-LANGUAGE maintain English authored identifiers in examples");
                }
                if (ROMANIAN_PROSE.matcher(JavaSourceScanner.commentsOnly(source)).find()) {
                    failures.add(relative + ": DOC-CODE-LANGUAGE maintain English comments in authored examples");
                }
                if (ROMANIAN_PROSE.matcher(JavaSourceScanner.literalsOnly(source)).find()) {
                    failures.add(relative + ": DOC-CODE-LANGUAGE maintain English authored messages in canonical examples; review external-language data explicitly");
                }
                Matcher name = Pattern.compile("\\bpublic\\s+(?:(?:final|abstract)\\s+)?class\\s+([\\p{javaJavaIdentifierStart}][\\p{javaJavaIdentifierPart}]*)")
                        .matcher(JavaSourceScanner.codeOnly(source));
                if (!name.find()) {
                    failures.add(relative + ": DOC-JAVA-COMPILE declare one complete public example class");
                    continue;
                }
                try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture();
                     javax.tools.StandardJavaFileManager manager = compiler.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8)) {
                    String className = name.group(1);
                    fixture.write(className + ".java", source);
                    Path classes = Files.createDirectory(fixture.root.resolve("classes"));
                    javax.tools.DiagnosticCollector<javax.tools.JavaFileObject> diagnostics = new javax.tools.DiagnosticCollector<>();
                    String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
                    boolean compiled = Boolean.TRUE.equals(compiler.getTask(null, manager, diagnostics,
                            List.of("--release", "11", "-proc:none", "-classpath", classpath, "-d", classes.toString()), null,
                            manager.getJavaFileObjects(fixture.root.resolve(className + ".java").toFile())).call());
                    if (!compiled) {
                        String details = diagnostics.getDiagnostics().stream()
                                .filter(item -> item.getKind() == javax.tools.Diagnostic.Kind.ERROR)
                                .map(item -> item.getMessage(Locale.ROOT)).collect(Collectors.joining("; "));
                        failures.add(relative + ": DOC-JAVA-COMPILE example does not compile against current APIs: " + details);
                    }
                }
            }
        }
        return failures;
    }

    private static List<String> compilationExamples(List<String> lines) {
        List<String> examples = new ArrayList<>();
        String fence = null;
        boolean compile = false;
        StringBuilder body = new StringBuilder();
        for (String line : lines) {
            Matcher candidate = FENCE.matcher(line);
            if (fence == null && candidate.matches()) {
                fence = candidate.group(1);
                compile = candidate.group(2).strip().equals("java compile");
                body.setLength(0);
            } else if (fence != null && candidate.matches()
                    && candidate.group(1).charAt(0) == fence.charAt(0)
                    && candidate.group(1).length() >= fence.length() && candidate.group(2).isBlank()) {
                if (compile) examples.add(body.toString());
                fence = null;
            } else if (fence != null && compile) body.append(line).append('\n');
        }
        return examples;
    }

    /** Resolves only this reactor's documented selection facts, never executes a command. */
    private static Map<String, Set<String>> executionInventory(Path root) throws Exception {
        Map<String, Set<String>> inventory = new HashMap<>();
        inventory.put("modules", new LinkedHashSet<>());
        if (!Files.isRegularFile(root.resolve("pom.xml"))) return inventory;
        org.w3c.dom.Element parent = GovernanceFiles.pom(root.resolve("pom.xml"));
        addPomFacts(inventory, "", parent);
        for (org.w3c.dom.Element entry : GovernanceFiles.children(GovernanceFiles.child(parent, "modules"), "module")) {
            String module = entry.getTextContent().strip();
            Path pom = root.resolve(module).resolve("pom.xml").normalize();
            if (!pom.startsWith(root.normalize()) || !Files.isRegularFile(pom)) continue;
            inventory.get("modules").add(module);
            org.w3c.dom.Element project = GovernanceFiles.pom(pom);
            addPomFacts(inventory, module, project);
            String artifact = GovernanceFiles.text(project, "artifactId", module);
            String group = GovernanceFiles.text(project, "groupId", GovernanceFiles.text(parent, "groupId", ""));
            for (String alias : List.of(module, artifact, ':' + artifact, group + ':' + artifact)) {
                inventory.computeIfAbsent("alias:" + alias, ignored -> new LinkedHashSet<>()).add(module);
            }
        }
        return inventory;
    }

    private static String suiteProperty(String module) {
        return module.equals("atf-tests") || !module.startsWith("atf-") ? "atf.test.suite" : "atf." + module.substring(4) + ".suite";
    }

    private static void addPomFacts(Map<String, Set<String>> inventory, String owner, org.w3c.dom.Element pom) {
        Set<String> profiles = inventory.computeIfAbsent("profiles:" + owner, ignored -> new LinkedHashSet<>());
        String suite = GovernanceFiles.text(GovernanceFiles.child(pom, "properties"),
                suiteProperty(owner), "");
        if (!suite.isEmpty()) inventory.put("suite:" + owner, Set.of(suite));
        for (org.w3c.dom.Element profile : GovernanceFiles.children(GovernanceFiles.child(pom, "profiles"), "profile")) {
            String id = GovernanceFiles.text(profile, "id", "");
            profiles.add(id);
            String profileSuite = GovernanceFiles.text(GovernanceFiles.child(profile, "properties"), suiteProperty(owner), "");
            if (!profileSuite.isEmpty()) inventory.put("suite:" + owner + ':' + id, Set.of(profileSuite));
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
                    if (!Files.isRegularFile(pom) || !(relative.equals("pom.xml") || execution.get("modules").contains(module))) {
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
        Set<String> selected = owner.isEmpty() ? new LinkedHashSet<>(execution.get("modules")) : new LinkedHashSet<>(Set.of(owner));
        if (!projects.isEmpty()) {
            boolean hasIncludes = projects.stream().anyMatch(value -> !value.startsWith("!"));
            if (hasIncludes) selected.clear();
            for (String project : projects) {
                boolean exclude = project.startsWith("!");
                String alias = exclude ? project.substring(1) : project;
                Set<String> matches = execution.getOrDefault("alias:" + alias, Set.of());
                if (matches.size() != 1 || !owner.isEmpty() && !matches.contains(owner)) {
                    violations.add(location + "selected project is not in this POM's reactor: " + project);
                } else if (exclude) selected.removeAll(matches); else selected.addAll(matches);
            }
        }
        Set<String> availableProfiles = new HashSet<>(execution.getOrDefault("profiles:", Set.of()));
        for (String module : selected) availableProfiles.addAll(execution.getOrDefault("profiles:" + module, Set.of()));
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
                    String module = GovernanceFiles.text(dependency, "artifactId", "");
                    if (execution.get("modules").contains(module) && selected.add(module)) pending.add(module);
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
                    candidates.addAll(execution.getOrDefault("suite:" + verificationModule + ":" + profile, Set.of()));
                }
                if (candidates.isEmpty()) candidates.addAll(execution.getOrDefault("suite:" + verificationModule, Set.of()));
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
        if (!execution.containsKey("testClasses")) execution.put("testClasses", FrameworkArchitectureRules.executableTests(root, violations));
        for (String requested : selection.split(",", -1)) {
            String selector = requested.replaceFirst("^!", "");
            if (selector.isEmpty() || !selector.matches("[\\w$.*?]+")) {
                violations.add(location + "unsupported class selector; document a class name/glob rather than a method or regex expression: " + requested);
                continue;
            }
            String regex = Pattern.quote(selector).replace("*", "\\E.*\\Q").replace("?", "\\E.\\Q");
            List<String> matches = execution.get("testClasses").stream().filter(name -> name.matches(regex)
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

    /** Known delivery/scorecard markers belong to feedback or external reviews, not stable contracts. */
    private static void validateStableLifecycle(Path root, Path file, List<String> lines, List<String> violations) {
        StringBuilder paragraph = new StringBuilder();
        int start = 0;
        for (int index = 0; index <= lines.size(); index++) {
            String line = index == lines.size() ? "" : visibleProse(lines.get(index));
            boolean structural = line.matches("^\\s*(?:#{1,6}\\s|\\||<|[-+*]\\s|\\d+[.)]\\s).*");
            if (line.isBlank() || structural) {
                inspectStableParagraph(root, file, start, paragraph.toString(), violations);
                paragraph.setLength(0);
                if (structural) inspectStableParagraph(root, file, index, line, violations);
            } else {
                if (paragraph.length() == 0) start = index;
                else paragraph.append(' ');
                paragraph.append(line);
            }
        }
    }

    private static void inspectStableParagraph(Path root, Path file, int line, String text, List<String> violations) {
        String prose = text.replace("**", "");
        boolean datedResult = Pattern.compile("\\b20\\d{2}[-/]\\d{2}[-/]\\d{2}\\b").matcher(prose).find()
                && Pattern.compile("(?i)\\b(?:PASS(?:ED)?|verified|delivered|accepted)\\b").matcher(prose).find();
        boolean counts = Pattern.compile("(?i)\\b(?:\\d+\\s*/\\s*\\d+\\s+(?:tests?|checks?|cases?)|"
                + "\\d+\\s+(?:tests?|checks?|cases?)\\s+(?:passed|failed|skipped)|(?:passed|failed|skipped)\\s*[:=]\\s*\\d+)\\b").matcher(prose).find();
        boolean score = Pattern.compile("(?i)\\b(?:ATF[_ -]?(?:AI|J\\d+)|(?:review\\s+)?(?:score|rating|assessment))\\b"
                + ".{0,60}?\\b\\d{1,3}\\s*/\\s*100\\b").matcher(prose).find();
        if (datedResult || counts || score) {
            violations.add(location(root, file, line) + "DOC-LIFECYCLE keep execution receipts and review scores in feedback or external review");
        }
    }

    private static void validateBuildFacts(Path root, List<String> violations) throws Exception {
        if (!Files.isRegularFile(root.resolve("README.md")) || !Files.isRegularFile(root.resolve("pom.xml"))) return;
        org.w3c.dom.Element pom = GovernanceFiles.pom(root.resolve("pom.xml"));
        String coordinate = GovernanceFiles.text(pom, "groupId", "") + ':'
                + GovernanceFiles.text(pom, "artifactId", "") + ':' + GovernanceFiles.text(pom, "version", "");
        String release = GovernanceFiles.text(GovernanceFiles.child(pom, "properties"), "maven.compiler.release", "");
        List<String> visible = withoutFences(Files.readAllLines(root.resolve("README.md")), root,
                root.resolve("README.md"), new ArrayList<>(), new HashSet<>());
        String overview = String.join("\n", visible);
        if (coordinate.contains("::") || !overview.contains(coordinate)) {
            violations.add("README.md:1 DOC-BUILD-FACT document the current parent coordinate " + coordinate);
        }
        if (release.isEmpty() || !Pattern.compile("\\bJava\\s+" + Pattern.quote(release) + "\\b").matcher(overview).find()) {
            violations.add("README.md:1 DOC-BUILD-FACT document the compiler target Java " + release);
        }
    }

    /** The register is the lifecycle authority; historical receipts are kept at their original scope. */
    private static void validateFeedback(Path root, List<String> violations) throws Exception {
        Path register = root.resolve("docs/feedback/README.md");
        if (!Files.isRegularFile(register)) return;
        List<String> lines = withoutFences(Files.readAllLines(register), root, register,
                new ArrayList<>(), new HashSet<>());
        Set<String> seen = new HashSet<>();
        boolean active = false;
        boolean verified = false;
        boolean hasActive = false;
        boolean hasVerified = false;
        boolean hasActiveHeader = false;
        boolean baseline = false;
        int activeRows = 0;
        int emptyDeclarations = 0;
        Set<String> baselineIds = new HashSet<>();
        for (int index = 0; index < lines.size(); index++) {
            String line = canonicalReadmeLine(lines.get(index).strip());
            if (line.startsWith("|")) {
                String[] baselineCells = line.split("\\|", -1);
                if (baselineCells.length >= 3 && baselineCells[1].strip().equals("ID")
                        && baselineCells[2].strip().equals("Impact / risk / urgency")) {
                    baseline = true;
                    if (baselineCells.length != 6
                            || !baselineCells[3].strip().equals("Correctness / verification / clarity")
                            || !baselineCells[4].strip().equals("Evidence scope")) {
                        violations.add(location(root, register, index) + "DOC-FEEDBACK-SCHEMA baseline component table requires four declared columns");
                    }
                    continue;
                }
                if (baseline) {
                    if (baselineCells.length > 1 && baselineCells[1].strip().matches("[-:]+")) continue;
                    String component = "(?:[1-9][0-9]?|100)";
                    String triple = component + "\\s*/\\s*" + component + "\\s*/\\s*" + component;
                    if (baselineCells.length != 6 || !FEEDBACK_ID.matcher(baselineCells[1].strip()).matches()
                            || !baselineCells[2].strip().matches(triple)
                            || !baselineCells[3].strip().matches(triple) || baselineCells[4].isBlank()) {
                        violations.add(location(root, register, index) + "DOC-FEEDBACK-SCHEMA baseline component row requires an ID, two bounded numeric triples and evidence scope; keep verified summaries in their own table");
                    } else if (!baselineIds.add(baselineCells[1].strip())) {
                        violations.add(location(root, register, index) + "DOC-FEEDBACK duplicate baseline component ID " + baselineCells[1].strip());
                    }
                    continue;
                }
            } else baseline = false;
            if (line.startsWith("## ")) {
                active = line.equals("## Active TODOs");
                verified = line.equals("## Verified corrections");
                hasActive |= active;
                hasVerified |= verified;
            }
            if (active && line.equals("<!-- feedback:empty -->")) emptyDeclarations++;
            if (!line.startsWith("|") || (!active && !verified)) continue;
            String[] cells = line.split("\\|", -1);
            if (cells.length < 3) continue;
            if (!FEEDBACK_ID.matcher(cells[1].strip()).matches()) {
                if (active && cells[1].strip().equals("ID")) {
                    hasActiveHeader = true;
                    List<String> headings = java.util.Arrays.stream(cells).map(String::strip)
                            .map(MarkdownDocumentationRules::canonicalReadmeLine).collect(Collectors.toList());
                    if (!headings.equals(List.of("", "ID", "Finding", "Owner", "Priority (1-100)", "Quality (1-100)", "Status", "Closure evidence", ""))) {
                        violations.add(location(root, register, index) + "DOC-FEEDBACK-SCHEMA active register requires separate Priority (1-100) and Quality (1-100) columns");
                    }
                }
                if (!cells[1].strip().equals("ID") && !cells[1].strip().matches("[-:]+")) {
                    violations.add(location(root, register, index) + "DOC-FEEDBACK invalid item ID: " + cells[1].strip());
                }
                continue;
            }
            if (active) activeRows++;
            String id = cells[1].strip();
            if (!seen.add(id)) violations.add(location(root, register, index) + "DOC-FEEDBACK duplicate ID " + id);
            int expected = active ? 9 : 5;
            if (cells.length != expected) {
                violations.add(location(root, register, index) + "DOC-FEEDBACK invalid register columns for " + id);
                continue;
            }
            for (int cell = 2; cell < cells.length - 1; cell++) {
                if (active && (cell == 4 || cell == 5)) continue;
                if (cells[cell].isBlank() || cells[cell].strip().matches("(?i)(?:tbd|todo|pending|done|passed|verified)")) {
                    if (!(active && cell == 6 && cells[cell].strip().equals("TODO"))) {
                        violations.add(location(root, register, index) + "DOC-FEEDBACK provide actionable owner/evidence fields for " + id);
                    }
                }
            }
            if (active) {
                if (!cells[4].strip().matches("(?:[1-9][0-9]?|100)")) {
                    violations.add(location(root, register, index) + "DOC-FEEDBACK-PRIORITY provide an integer from 1 to 100 for " + id);
                }
                if (!cells[5].strip().matches("(?:[1-9][0-9]?|100)")) {
                    violations.add(location(root, register, index) + "DOC-FEEDBACK-QUALITY provide an integer from 1 to 100 for " + id);
                }
            }
            if (active && !Set.of("TODO", "IN PROGRESS", "BLOCKED").contains(cells[6].strip())) {
                violations.add(location(root, register, index) + "DOC-FEEDBACK active item has invalid status: " + id);
            }
            if (verified && Pattern.compile("(?i)\\b(?:TODO|pending|unexecuted)\\b").matcher(cells[3]).find()) {
                violations.add(location(root, register, index) + "DOC-FEEDBACK verified item has pending closure evidence: " + id);
            }
        }
        if (hasActive && ((activeRows == 0 && emptyDeclarations != 1) || (activeRows > 0 && emptyDeclarations != 0))) {
            violations.add("docs/feedback/README.md:1 DOC-FEEDBACK-EMPTY an empty active register needs exactly one standalone <!-- feedback:empty --> outside fences; a populated register cannot declare itself empty");
        }
        if (!hasActive || !hasVerified) violations.add("docs/feedback/README.md:1 DOC-FEEDBACK retain active and verified lifecycle sections");
        if (hasActive && !hasActiveHeader) violations.add("docs/feedback/README.md:1 DOC-FEEDBACK-SCHEMA retain the active register header with separate Priority and Quality columns");
    }

    private static void validateAtlasBoundary(Path root, List<String> violations) throws Exception {
        for (String area : List.of("atf-atlas", "artifacts/atlas")) {
            Path atlas = root.resolve(area);
            if (Files.exists(atlas.resolve("pom.xml")) || !GovernanceFiles.files(atlas, ".java").isEmpty()
                    || !GovernanceFiles.files(atlas, ".class").isEmpty() || !GovernanceFiles.files(atlas, ".jar").isEmpty()) {
                violations.add(area + ":1 DOC-ATLAS-BOUNDARY Atlas is documentation and traceability, not a runtime or Maven module");
            }
        }
    }

    private static void validateLivingPair(Path root, List<String> violations) throws Exception {
        Path markdown = root.resolve(LIVING + ".md");
        Path htmlFile = root.resolve(LIVING + ".html");
        if (!Files.isRegularFile(markdown) || !Files.isRegularFile(htmlFile)) return;
        String canonical = Files.readString(markdown).replace("\r\n", "\n");
        String html = Files.readString(htmlFile);
        String edition = readmeEdition(root, new ArrayList<>());
        if (!html.matches("(?is).*<html\\b[^>]*\\blang=[\"']" + edition + "[\"'].*")) {
            violations.add(LIVING + ".html:1 DOC-PAIR HTML language must match the declared documentation edition");
        }
        if (!meta(html, "atf-source").equals(markdown.getFileName().toString())
                || !meta(html, "atf-source-sha256").equals(sha256(canonical))) {
            violations.add(LIVING + ".html:1 DOC-PAIR source metadata/hash is missing or stale");
        }
        List<String> mdHeadings = new ArrayList<>();
        List<String> visible = withoutFences(Files.readAllLines(markdown), root, markdown, new ArrayList<>(), new HashSet<>());
        for (String line : visible) {
            Matcher heading = HEADING.matcher(line);
            if (heading.matches()) mdHeadings.add(normalizeHeading(heading.group(1)));
        }
        List<String> htmlHeadings = new ArrayList<>();
        Matcher heading = Pattern.compile("(?is)<h[1-6]\\b[^>]*>(.*?)</h[1-6]\\s*>").matcher(html);
        while (heading.find()) htmlHeadings.add(normalizeHeading(heading.group(1)));
        if (!mdHeadings.equals(htmlHeadings)) violations.add(LIVING + ".html:1 DOC-PAIR keep the ordered section map synchronized with Markdown");
        Set<String> htmlAnchors = new HashSet<>();
        Matcher anchor = Pattern.compile("(?is)\\bid=[\"']([^\"']+)[\"']").matcher(html);
        while (anchor.find()) {
            if (!htmlAnchors.add(anchor.group(1))) violations.add(LIVING + ".html:1 DOC-PAIR duplicate HTML anchor " + anchor.group(1));
        }
        Matcher link = Pattern.compile("(?is)\\b(?:href|src)\\s*=\\s*[\"']([^\"']+)[\"']").matcher(html);
        while (link.find()) {
            String target = link.group(1);
            if (target.startsWith("#")) {
                if (!htmlAnchors.contains(target.substring(1))) violations.add(LIVING + ".html:1 DOC-PAIR missing HTML anchor " + target);
            } else validateTarget(root, htmlFile, 0, target, violations);
        }
    }

    static List<String> validateRetainedLivingPrinciples(Path root) throws Exception {
        String markdown = Files.readString(root.resolve(LIVING + ".md"));
        List<String> findings = validateRetainedLivingPrinciples(root, markdown);
        findings.addAll(validateRetainedLivingProjection(root, markdown, Files.readString(root.resolve(LIVING + ".html"))));
        return findings;
    }

    /** A bounded source/check map; MAINTAINED is not an inferred execution or coverage verdict. */
    static List<String> validateRetainedLivingPrinciples(Path root, String markdown) throws Exception {
        List<String> findings = new ArrayList<>();
        Path file = root.resolve(LIVING + ".md");
        List<String> lines = withoutFences(List.of(markdown.replace("\r\n", "\n").split("\n", -1)),
                root, file, new ArrayList<>(), new HashSet<>());
        List<Integer> markers = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).strip().equals("<a id=\"retained-principles\"></a>")) markers.add(index);
        }
        if (markers.size() != 1) {
            findings.add(LIVING + ".md:1 DOC-LIVING-PRINCIPLES require one retained-principles anchor, found " + markers.size());
            return findings;
        }
        Set<String> required = new LinkedHashSet<>();
        for (int index = 1; index <= 12; index++) required.add(String.format(Locale.ROOT, "LD-%02d", index));
        Set<String> seen = new HashSet<>();
        boolean headingSeen = false;
        for (int index = markers.get(0) + 1; index < lines.size(); index++) {
            String line = lines.get(index).strip();
            if (line.matches("^#{1,3}\\s+.*")) {
                if (headingSeen) break;
                headingSeen = true;
            }
            if (!line.matches("^\\|\\s*LD-[^|]*\\|.*")) continue;
            String[] cells = line.split("\\|", -1);
            String id = cells[1].strip();
            String prefix = location(root, file, index) + "DOC-LIVING-PRINCIPLES " + id + " ";
            if (!required.contains(id)) findings.add(prefix + "unknown principle " + id);
            if (!seen.add(id)) findings.add(prefix + "duplicate " + id);
            if (cells.length != 8) {
                findings.add(prefix + "requires six declared table columns");
                continue;
            }
            if (cells[2].isBlank() || cells[6].isBlank()) findings.add(prefix + "requires an intent and explicit proof boundary");
            if (id.equals("LD-02") && !cells[2].contains("UIActions")) {
                findings.add(prefix + "preserve the UIActions interaction owner");
            }
            if (id.equals("LD-03") && (!cells[2].contains("Selenium") || !cells[2].contains("Playwright"))) {
                findings.add(prefix + "preserve the Selenium/Playwright wait distinction");
            }
            if (id.equals("LD-04") && (!cells[2].contains("WaitUtils")
                    || !cells[6].contains("WaitUtils") || !cells[6].contains("FAIL"))) {
                findings.add(prefix + "preserve WaitUtils observation and enclosing verdict ownership");
            }
            String state = cells[5].strip();
            if (!Set.of("MAINTAINED", "PARTIAL").contains(state)) {
                findings.add(prefix + "unsupported state " + state + "; source/check routes cannot infer execution or complete coverage");
            }
            if (id.equals("LD-11") && (!state.equals("PARTIAL")
                    || !cells[6].contains("ACCOUNT_DELETION_NOT_IMPLEMENTED"))) {
                findings.add(prefix + "LD-11 cleanup remains PARTIAL with ACCOUNT_DELETION_NOT_IMPLEMENTED until its owner supplies independent deletion proof");
            }
            validatePrincipleRoutes(root, file, cells[3], false, prefix, findings);
            validatePrincipleRoutes(root, file, cells[4], true, prefix, findings);
        }
        for (String id : required) if (!seen.contains(id)) {
            findings.add(LIVING + ".md:1 DOC-LIVING-PRINCIPLES missing " + id + "; restore its source/check owners and proof boundary");
        }
        return findings;
    }

    private static void validatePrincipleRoutes(Path root, Path file, String cell,
                                                boolean check, String prefix, List<String> findings) throws Exception {
        Matcher links = LINK.matcher(cell);
        int count = 0;
        while (links.find()) {
            count++;
            String target = links.group(1).strip();
            boolean valid = target.endsWith(".java") && !target.contains("\\")
                    && !target.matches("^[A-Za-z][A-Za-z0-9+.-]*:.*") && !target.startsWith("/");
            Path destination = null;
            if (valid) {
                try {
                    destination = file.getParent().resolve(decode(target)).normalize();
                    valid = destination.toAbsolutePath().startsWith(root.toAbsolutePath().normalize())
                            && Files.isRegularFile(destination)
                            && destination.toRealPath().startsWith(root.toRealPath());
                } catch (IllegalArgumentException invalid) {
                    valid = false;
                }
            }
            if (valid) {
                String relative = GovernanceFiles.relative(root, destination);
                valid = relative.contains("/src/main/java/") || relative.contains("/src/test/java/");
                if (check) valid = relative.contains("/src/test/java/")
                        && destination.getFileName().toString().matches(".*Tests?\\.java")
                        && Files.readString(destination).contains("@Test");
            }
            if (!valid) findings.add(prefix + (check ? "check route must name an existing Java test source: "
                    : "implementation route is not an owned existing Java source: ") + target);
        }
        if (count == 0) findings.add(prefix + (check ? "check route must name an existing Java test source"
                : "implementation route is not an owned existing Java source"));
    }

    /** Compare declared table projection only; matching text/hrefs cannot establish application acceptance. */
    static List<String> validateRetainedLivingProjection(Path root, String markdown, String html) throws Exception {
        List<String> findings = new ArrayList<>();
        String prefix = LIVING + ".html:1 DOC-LIVING-PRINCIPLES HTML ";
        List<String> visible = withoutFences(List.of(markdown.replace("\r\n", "\n").split("\n", -1)),
                root, root.resolve(LIVING + ".md"), new ArrayList<>(), new HashSet<>());
        Map<String, String[]> expected = new LinkedHashMap<>();
        boolean section = false;
        boolean headingSeen = false;
        for (String sourceLine : visible) {
            String line = sourceLine.strip();
            if (line.equals("<a id=\"retained-principles\"></a>")) { section = true; continue; }
            if (!section) continue;
            if (line.matches("^#{1,3}\\s+.*")) { if (headingSeen) break; headingSeen = true; }
            if (!line.matches("^\\|\\s*LD-[^|]*\\|.*")) continue;
            String[] cells = line.split("\\|", -1);
            if (cells.length != 8 || expected.put(cells[1].strip(), cells) != null) {
                findings.add(prefix + "projection requires a unique six-column Markdown principle map");
                return findings;
            }
        }
        if (expected.size() != 12) {
            findings.add(prefix + "projection requires the complete twelve-row Markdown principle map");
            return findings;
        }
        LivingHtmlProjection projection = new LivingHtmlProjection();
        new ParserDelegator().parse(new StringReader(html), projection, true);
        if (projection.headings != 1) {
            findings.add(prefix + "require one retained-principles heading outside literal examples");
            return findings;
        }
        Set<String> seen = new HashSet<>();
        String[] fields = {"ID", "intent", "implementation", "check", "state", "proof boundary"};
        for (List<LivingHtmlCell> cells : projection.rows) {
                String id = cells.get(0).text.toString().strip();
                if (!expected.containsKey(id)) { findings.add(prefix + "unknown principle " + id); continue; }
                if (!seen.add(id)) findings.add(prefix + "duplicate " + id);
                if (cells.size() != 6) { findings.add(prefix + id + " requires six projected columns"); continue; }
                String[] sourceCells = expected.get(id);
                for (int column = 0; column < cells.size(); column++) {
                    String sourceText = normalizeHeading(sourceCells[column + 1]
                            .replaceAll("\\[([^\\]]+)]\\([^)]+\\)", "$1"));
                    String actualText = cells.get(column).text.toString().replaceAll("\\s+", " ").strip();
                    if (!sourceText.equals(actualText)) {
                        findings.add(prefix + id + " " + fields[column] + " differs from Markdown; expected="
                                + sourceText + "; observed=" + actualText);
                    }
                    if (column == 2 || column == 3) {
                        List<String> sourceLinks = new ArrayList<>();
                        Matcher links = LINK.matcher(sourceCells[column + 1]);
                        while (links.find()) sourceLinks.add(links.group(1).strip());
                        List<String> actualLinks = cells.get(column).links;
                        if (!sourceLinks.equals(actualLinks)) findings.add(prefix + id + " " + fields[column]
                                + " hrefs differ from Markdown; expected=" + sourceLinks + "; observed=" + actualLinks);
                    }
                }
        }
        for (String id : expected.keySet()) if (!seen.contains(id)) findings.add(prefix + "missing " + id);
        return findings;
    }

    private static final class LivingHtmlCell {
        private final StringBuilder text = new StringBuilder();
        private final List<String> links = new ArrayList<>();
    }

    /** Narrow JDK HTML callbacks for the rendered six-column table, not a general HTML5 validator. */
    private static final class LivingHtmlProjection extends HTMLEditorKit.ParserCallback {
        private static final Set<String> LITERAL = Set.of("pre", "code", "script", "style", "textarea");
        private final List<List<LivingHtmlCell>> rows = new ArrayList<>();
        private List<LivingHtmlCell> row;
        private LivingHtmlCell cell;
        private int headings;
        private int literalDepth;
        private boolean section;

        @Override
        public void handleStartTag(HTML.Tag tag, MutableAttributeSet attributes, int position) {
            String name = tag.toString();
            if (LITERAL.contains(name) && !(name.equals("code") && cell != null && literalDepth == 0)) {
                literalDepth++;
                return;
            }
            if (literalDepth > 0) return;
            if (name.matches("h[1-3]")) {
                boolean selected = name.equals("h3") && "retained-principles".equals(attributes.getAttribute(HTML.Attribute.ID));
                if (selected) headings++;
                section = selected;
            }
            if (!section) return;
            if (name.equals("tr")) { row = new ArrayList<>(); cell = null; }
            else if (name.equals("td") && row != null) { cell = new LivingHtmlCell(); row.add(cell); }
            else if (name.equals("a") && cell != null) {
                Object href = attributes.getAttribute(HTML.Attribute.HREF);
                if (href != null) cell.links.add(href.toString());
            }
        }

        @Override
        public void handleEndTag(HTML.Tag tag, int position) {
            String name = tag.toString();
            if (LITERAL.contains(name) && literalDepth > 0) { literalDepth--; return; }
            if (literalDepth > 0 || !section) return;
            if (name.equals("td")) cell = null;
            else if (name.equals("tr")) {
                if (row != null && !row.isEmpty()) rows.add(row);
                row = null;
                cell = null;
            }
        }

        @Override
        public void handleText(char[] data, int position) {
            if (section && literalDepth == 0 && cell != null) cell.text.append(data);
        }
    }

    private static String meta(String html, String name) {
        Matcher meta = Pattern.compile("(?is)<meta\\b[^>]*\\bname=[\"']" + Pattern.quote(name)
                + "[\"'][^>]*\\bcontent=[\"']([^\"']*)[\"'][^>]*>").matcher(html);
        return meta.find() ? meta.group(1) : "";
    }

    private static String normalizeHeading(String value) {
        return value.replaceAll("<[^>]+>", "").replace("`", "")
                .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'").replaceAll("\\s+", " ").strip();
    }

    private static String sha256(String source) throws Exception {
        StringBuilder hash = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8))) {
            hash.append(String.format("%02x", value & 0xff));
        }
        return hash.toString();
    }

    /** Keeps line numbers stable; executable Mermaid labels remain visible for language checks. */
    private static List<String> withoutFences(List<String> lines, Path root, Path file, List<String> violations,
                                               Set<Path> diagramDocuments) {
        boolean english = !readmeEdition(root, new ArrayList<>()).equals("ro");
        return withoutFences(lines, root, file, violations, diagramDocuments, english);
    }

    private static List<String> withoutFences(List<String> lines, Path root, Path file, List<String> violations,
                                               Set<Path> diagramDocuments, boolean english) {
        List<String> visible = new ArrayList<>();
        String fence = null;
        String language = "";
        int opening = -1;
        List<String> diagram = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            Matcher candidate = FENCE.matcher(line);
            if (fence == null && candidate.matches()) {
                fence = candidate.group(1);
                language = candidate.group(2).strip();
                opening = index;
                if (language.isBlank()) violations.add(location(root, file, index)
                        + "DOC-FENCE-LANGUAGE declare a language or text for a literal output block");
                diagram.clear();
                visible.add("");
            } else if (fence != null && candidate.matches()
                    && candidate.group(1).charAt(0) == fence.charAt(0)
                    && candidate.group(1).length() >= fence.length() && candidate.group(2).isBlank()) {
                if (language.equals("mermaid")) {
                    inspectDiagram(root, file, opening, diagram, violations);
                    diagramDocuments.add(file);
                    int next = index + 1;
                    while (next < lines.size() && lines.get(next).isBlank()) next++;
                    if (next == lines.size() || lines.get(next).strip().matches("^(?:#{1,6}\\s|```|~~~|</details>).*")) {
                        violations.add(location(root, file, index) + "DOC-DIAGRAM-LEGEND explain the diagram immediately after its fence");
                    }
                }
                fence = null;
                visible.add("");
            } else if (fence != null) {
                if (language.equals("mermaid")) {
                    diagram.add(line);
                    // Link validation still ignores all fenced examples.
                    if (english && ROMANIAN_PROSE.matcher(line).find()) {
                        violations.add(location(root, file, index) + "DOC-LANGUAGE known Romanian marker in diagram labels");
                    }
                    if (!line.stripLeading().startsWith("%%") && EDITORIAL_ARTIFACT.matcher(line).find()) {
                        violations.add(location(root, file, index) + "DOC-EDITORIAL remove unresolved translation or drafting markers from diagram labels");
                    }
                }
                visible.add("");
            } else visible.add(line);
        }
        if (fence != null) violations.add(location(root, file, opening) + "DOC-FENCE close the " + fence + " block");
        return visible;
    }

    private static void inspectDiagram(Path root, Path file, int opening, List<String> lines, List<String> violations) {
        List<String> executable = lines.stream().map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("%%")).collect(Collectors.toList());
        if (executable.size() < 2 || !DIAGRAM_TYPE.matcher(executable.get(0)).matches()) {
            violations.add(location(root, file, opening) + "DOC-MERMAID provide a supported type and a nonempty diagram body");
        }
    }

    private static void validateLinks(Path root, Path file, List<String> lines, List<String> violations) throws Exception {
        Set<String> definitions = new HashSet<>();
        for (int index = 0; index < lines.size(); index++) {
            Matcher definition = REFERENCE_DEFINITION.matcher(lines.get(index));
            if (definition.matches()) {
                definitions.add(referenceId(definition.group(1)));
                validateTarget(root, file, index, definition.group(2) == null ? definition.group(3) : definition.group(2), violations);
            }
        }
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (REFERENCE_DEFINITION.matcher(line).matches()) continue;
            Matcher link = LINK.matcher(line);
            List<int[]> inlineRanges = new ArrayList<>();
            while (link.find()) {
                if (escaped(line, link.start())) continue;
                inlineRanges.add(new int[]{link.start(), link.end()});
                String target = link.group(1).strip();
                if (target.startsWith("<")) target = target.substring(1, target.indexOf('>'));
                else target = target.replaceFirst("\\s+[\"'].*$", "");
                validateTarget(root, file, index, target, violations);
            }
            Matcher reference = REFERENCE.matcher(line);
            while (reference.find()) {
                if (escaped(line, reference.start())) continue;
                int start = reference.start();
                if (inlineRanges.stream().anyMatch(range -> start >= range[0] && start < range[1])) continue;
                if (reference.group(2) != null) {
                    String id = reference.group(2).isEmpty() ? reference.group(1) : reference.group(2);
                    if (!definitions.contains(referenceId(id))) {
                        violations.add(location(root, file, index) + "DOC-LINK missing reference definition: " + id);
                    }
                }
            }
        }
    }

    private static void validateTarget(Path root, Path file, int index, String target, List<String> violations) throws Exception {
        if (target.matches("(?i)^(?:https?|mailto):.*") || target.contains("${")) return;
        try {
            int fragment = target.indexOf('#');
            String path = decode(fragment < 0 ? target : target.substring(0, fragment));
            String anchor = fragment < 0 ? "" : decode(target.substring(fragment + 1));
            Path destination = path.isEmpty() ? file : file.getParent().resolve(path).normalize();
            if (!destination.toAbsolutePath().startsWith(root.toAbsolutePath().normalize())) {
                violations.add(location(root, file, index) + "DOC-LINK keep repository links inside the checkout: " + target);
            } else if (!Files.exists(destination)) {
                violations.add(location(root, file, index) + "DOC-LINK missing target: " + target);
            } else if (!anchor.isEmpty() && destination.toString().toLowerCase(Locale.ROOT).endsWith(".md")
                    && !anchors(Files.readAllLines(destination)).contains(anchor)) {
                violations.add(location(root, file, index) + "DOC-ANCHOR missing fragment: " + target);
            } else if (!anchor.isEmpty() && destination.toString().toLowerCase(Locale.ROOT).endsWith(".html")) {
                Matcher htmlAnchor = Pattern.compile("(?is)\\bid=[\"']([^\"']+)[\"']").matcher(Files.readString(destination));
                Set<String> ids = new HashSet<>();
                while (htmlAnchor.find()) ids.add(htmlAnchor.group(1));
                if (!ids.contains(anchor)) violations.add(location(root, file, index) + "DOC-ANCHOR missing HTML fragment: " + target);
            }
        } catch (IllegalArgumentException invalid) {
            violations.add(location(root, file, index) + "DOC-LINK invalid path or percent escape: " + target);
        }
    }

    private static String referenceId(String id) {
        return id.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /** Code spans may use any matching backtick run and may cross a line boundary. */
    static List<String> withoutInlineCode(List<String> lines) {
        String source = String.join("\n", lines);
        StringBuilder visible = new StringBuilder(source);
        for (int[] span : inlineCodeRanges(source)) {
            for (int index = span[0]; index < span[3]; index++) {
                if (source.charAt(index) != '\n') visible.setCharAt(index, ' ');
            }
        }
        return List.of(visible.toString().split("\n", -1));
    }

    private static List<int[]> inlineCodeRanges(String source) {
        List<int[]> spans = new ArrayList<>();
        for (int cursor = 0; cursor < source.length();) {
            if (source.charAt(cursor) != '`' || escaped(source, cursor)) { cursor++; continue; }
            int opening = cursor;
            while (cursor < source.length() && source.charAt(cursor) == '`') cursor++;
            int length = cursor - opening;
            int search = cursor;
            int end = -1, contentEnd = -1;
            while (search < source.length()) {
                if (source.charAt(search) != '`') { search++; continue; }
                int run = search;
                while (search < source.length() && source.charAt(search) == '`') search++;
                if (search - run == length) { end = search; contentEnd = run; break; }
            }
            if (end < 0) continue;
            spans.add(new int[] {opening, cursor, contentEnd, end});
            cursor = end;
        }
        return spans;
    }

    private static boolean escaped(String source, int index) {
        int backslashes = 0;
        while (index > 0 && source.charAt(--index) == '\\') backslashes++;
        return backslashes % 2 != 0;
    }

    static Set<String> anchors(List<String> lines) {
        Set<String> anchors = new HashSet<>();
        Set<String> headingAnchors = new HashSet<>();
        Map<String, Integer> duplicates = new HashMap<>();
        String fence = null;
        for (String line : lines) {
            Matcher candidate = FENCE.matcher(line);
            if (fence == null && candidate.matches()) {
                fence = candidate.group(1);
                continue;
            }
            if (fence != null) {
                if (candidate.matches() && candidate.group(1).charAt(0) == fence.charAt(0)
                        && candidate.group(1).length() >= fence.length() && candidate.group(2).isBlank()) fence = null;
                continue;
            }
            Matcher explicit = EXPLICIT_ANCHOR.matcher(line);
            while (explicit.find()) anchors.add(explicit.group(1));
            Matcher heading = HEADING.matcher(line);
            if (heading.matches()) {
                String slug = heading.group(1).toLowerCase(Locale.ROOT)
                        .replaceAll("\\[([^]]+)]\\([^)]+\\)", "$1")
                        .replaceAll("<[^>]+>", "").replaceAll("[^\\p{L}\\p{N} _-]", "")
                        .strip().replace(' ', '-');
                int duplicate = duplicates.getOrDefault(slug, 0);
                String unique = duplicate == 0 ? slug : slug + '-' + duplicate;
                // Custom targets do not reserve GitHub's automatic heading counter.
                while (headingAnchors.contains(unique)) unique = slug + '-' + (++duplicate);
                duplicates.put(slug, duplicate + 1);
                headingAnchors.add(unique);
                anchors.add(unique);
            }
        }
        return anchors;
    }

    private static String visibleProse(String line) {
        return line.replaceAll("`+[^`]*`+", "")
                .replaceAll("\\]\\([^)]+\\)", "]").replaceAll("https?://\\S+", "")
                .replaceAll("<[^>]+>", "");
    }

    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    private static String location(Path root, Path file, int zeroBasedLine) {
        return GovernanceFiles.relative(root, file) + ':' + (zeroBasedLine + 1) + ' ';
    }
}
