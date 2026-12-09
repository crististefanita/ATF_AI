package com.atf.governance.documentation;

import atf.core.json.JsonDocuments;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.evidence.OwnedProcesses;
import com.atf.governance.GovernanceFiles;
import com.atf.governance.documentation.api.DocumentationApiSettingsRules;
import com.atf.governance.documentation.root.RootReadmeRules;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.FileSystemException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.atf.governance.documentation.living.DocumentationGovernanceFixtures.append;
import static com.atf.governance.documentation.living.DocumentationGovernanceFixtures.assertFinding;
import static com.atf.governance.documentation.living.DocumentationGovernanceFixtures.assertValid;
import static com.atf.governance.documentation.living.DocumentationGovernanceFixtures.diagram;
import static com.atf.governance.documentation.living.DocumentationGovernanceFixtures.documentation;
import static com.atf.governance.documentation.living.DocumentationGovernanceFixtures.hash;

/**
 * Protects the project README as a concise orientation map and keeps owner routes and tables readable.
 */
public class DocumentationRootGovernanceTest {
    private static final String TOOLKIT_DESCRIPTOR = "config/atf-documentation-tools.json";

    @Test
    public void activeReferencesRequireVerifiedLocalProvenance() throws Exception {
        assertDescriptorLoaderSelection();
        checkDocumentationTool("project-documents", "atf_ai", "crististefanita");
    }

    @Test
    public void testLevelMatrixMatchesNativeWitnesses() throws Exception {
        checkDocumentationTool("test-matrix");
    }

    private static void assertDescriptorLoaderSelection() throws Exception {
        try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
            String relative = "lib/atf-governance-kit-next-tools-loader.mjs";
            String source = "export {};\n";
            fixture.write(relative, source);
            Path loader = fixture.root.toRealPath().resolve(relative);
            String seal = CanonicalFiles.digest(loader);
            String descriptor = """
                    {"api":1,"loader":"%s","loaderSha256":"%s"}
                    """.formatted(relative, seal);
            fixture.write(TOOLKIT_DESCRIPTOR, descriptor);
            Assert.assertEquals(verifiedDocumentationLoader(fixture.root), loader);

            fixture.write(relative, "export const changed = true;\n");
            IOException mismatch = Assert.expectThrows(IOException.class, () -> verifiedDocumentationLoader(fixture.root));
            Assert.assertTrue(mismatch.getMessage().contains("loader identity differs"));
            fixture.write(relative, source);
            Assert.assertEquals(verifiedDocumentationLoader(fixture.root), loader);

            fixture.write(TOOLKIT_DESCRIPTOR, descriptor.replace(relative, "lib/../" + relative));
            IOException escape = Assert.expectThrows(IOException.class, () -> verifiedDocumentationLoader(fixture.root));
            Assert.assertTrue(escape.getMessage().contains("pinned loader descriptor"));
        }
    }

    private static Path verifiedDocumentationLoader(Path root) throws IOException {
        Path descriptor = CanonicalFiles.resolve(root, TOOLKIT_DESCRIPTOR);
        if (!descriptor.toRealPath().equals(descriptor)) throw new IOException("GOV-TOOLS: restore the ordinary loader descriptor");
        var config = JsonDocuments.read(Files.readString(descriptor));
        var api = config.path("api");
        var loaderEntry = config.path("loader");
        var hashEntry = config.path("loaderSha256");
        if (!api.isInt() || api.intValue() != 1 || !loaderEntry.isTextual() || !loaderEntry.textValue().matches("lib/[^/]+-tools-loader\\.mjs")
                || !hashEntry.isTextual() || !hashEntry.textValue().matches("[a-f0-9]{64}")) {
            throw new IOException("GOV-TOOLS: explicit pinned loader descriptor required");
        }
        Path loader = CanonicalFiles.resolve(root, loaderEntry.textValue());
        if (!loader.toRealPath().equals(loader) || !CanonicalFiles.digest(loader).equals(hashEntry.textValue())) {
            throw new IOException("GOV-TOOLS: pinned loader identity differs; restore the actual published artifact");
        }
        return loader;
    }

    private void checkDocumentationTool(String command, String... options) throws Exception {
        Path root = GovernanceFiles.root();
        Path loader = verifiedDocumentationLoader(root);
        var arguments = new ArrayList<>(List.of("node", loader.toString(), command, root.toString()));
        arguments.addAll(List.of(options));
        runDocumentationTool(root, command, arguments, Duration.ofSeconds(60));
    }

    private static void runDocumentationTool(Path root, String command, List<String> arguments, Duration timeout)
            throws Exception {
        var receipt = Files.createTempFile("atf-documentation-", ".json");
        try (AutoCloseable releaseReceipt = () -> releaseDocumentationReceipt(receipt)) {
            var process = new ProcessBuilder(arguments)
                    .directory(root.toFile()).redirectErrorStream(true).redirectOutput(receipt.toFile()).start();
            boolean completed;
            try {
                completed = OwnedProcesses.waitFor(process, timeout, Duration.ofSeconds(5));
            } catch (IOException cleanup) {
                throw new AssertionError("Native documentation rule cleanup failed: " + command + "\n"
                        + Files.readString(receipt), cleanup);
            }
            if (!completed) {
                throw new AssertionError("Native documentation rule timed out: " + command + "\n" + Files.readString(receipt));
            }
            if (process.exitValue() != 0) throw new AssertionError(Files.readString(receipt));
        }
    }

    private static void releaseDocumentationReceipt(Path receipt) throws IOException, InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(2).toNanos();
        while (true) {
            try {
                Files.deleteIfExists(receipt);
                return;
            } catch (FileSystemException pending) {
                // Windows can briefly retain an inherited output handle after process exit.
                if (System.nanoTime() - deadline >= 0) throw pending;
                Thread.sleep(100);
            }
        }
    }

    @Test
    public void aNativeDocumentationTimeoutStopsItsChildAndKeepsStdout() throws Exception {
        try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
            String probe = """
                    import { spawn } from "node:child_process";
                    const child = spawn(process.execPath, ["-e", "setInterval(() => {}, 1000)"],
                        { stdio: "ignore" });
                    child.once("spawn", () => {
                        console.log("documentation-progress");
                        console.log("documentation-child=" + child.pid);
                    });
                    setInterval(() => {}, 1000);
                    """;
            fixture.write("hanging-probe.mjs", probe);
            var timeout = Assert.expectThrows(AssertionError.class, () -> runDocumentationTool(GovernanceFiles.root(),
                    "hanging-probe", List.of("node", fixture.root.resolve("hanging-probe.mjs").toString()), Duration.ofSeconds(15)));
            String diagnostic = timeout.getMessage();
            Matcher child = Pattern.compile("(?m)^documentation-child=([0-9]+)$").matcher(diagnostic);
            Assert.assertTrue(child.find(), "The real child must publish its identity before timeout: " + diagnostic);
            var handle = ProcessHandle.of(Long.parseLong(child.group(1)));
            try {
                Assert.assertTrue(diagnostic.startsWith("Native documentation rule timed out: hanging-probe"));
                Assert.assertTrue(diagnostic.contains("documentation-progress"),
                        "Include the stdout already written by the timed-out documentation command.");
                Assert.assertFalse(handle.filter(ProcessHandle::isAlive).isPresent(),
                        "Wait for the owned child to exit before returning the timeout.");
            } finally {
                if (handle.isPresent() && handle.get().isAlive()) {
                    handle.get().destroyForcibly();
                    handle.get().onExit().get(5, java.util.concurrent.TimeUnit.SECONDS);
                }
            }
        }
    }

    @Test
    public void projectStoryRequiresVisibleFeedbackNavigationAndRejectsHiddenOrLiteralSubstitutes() throws Exception {
        try (GovernanceFiles.Fixture fixture = documentation()) {
            String original = Files.readString(fixture.root.resolve("README.md"));
            String link = "[Feedback](docs/feedback/README.md)";
            fixture.write("README.md", original + "\n" + link + "\n");
            assertValid(MarkdownDocumentationRules.validate(fixture.root));
            assertRootProjectionControls(fixture);
            fixture.write("README.md", original.replace("](docs/feedback/README.md)", "](./docs/feedback/README.md#active-todos)"));
            assertValid(MarkdownDocumentationRules.validate(fixture.root));
            for (String hidden : List.of("<!-- " + link + " -->", "`" + link + "`",
                    "```markdown\n" + link + "\n```", "<details>\n<summary>Secondary context</summary>\n\n" + link + "\n</details>")) {
                fixture.write("README.md", original.replace(link, "") + "\n" + hidden + "\n");
                assertFinding(MarkdownDocumentationRules.validate(fixture.root), "DOC-README-FEEDBACK");
            }
            fixture.write("README.md", original + "\n" + link + "\n");
            assertValid(MarkdownDocumentationRules.validate(fixture.root));
        }
    }

    private enum RootFact { ORIENTATION, MODULE_MAP, TECHNOLOGY }

    private static void assertRootProjectionControls(GovernanceFiles.Fixture fixture) throws Exception {
        List<String> visible = new ArrayList<>(MarkdownDocumentationRules.visibleRootReadme(fixture.root,
                fixture.root.resolve("README.md"), new ArrayList<>()));
        String technology = "<a id=\"technology-stack\"></a>";
        Assert.assertFalse(visible.contains(technology), "The general fixture intentionally omits technology detail");
        assertRootProjection(visible, Set.of(RootFact.ORIENTATION, RootFact.MODULE_MAP));
        int orientation = visible.indexOf("## At a glance");
        Assert.assertTrue(orientation >= 0, "The fixture has a real orientation section");
        int nextSection = java.util.stream.IntStream.range(orientation + 1, visible.size())
                .filter(index -> visible.get(index).startsWith("## "))
                .findFirst().orElse(-1);
        Assert.assertTrue(nextSection >= 0, "Place the technology target inside the real orientation section");
        visible.add(nextSection, technology);
        assertRootProjection(visible, Set.of(RootFact.values()));
        List<String> missingModule = visible.stream().filter(line -> !line.startsWith("| [atf-api]"))
                .collect(Collectors.toList());
        Assert.assertNotEquals(missingModule, visible, "Remove the actual API module row");
        assertRootProjection(missingModule, Set.of(RootFact.ORIENTATION, RootFact.TECHNOLOGY));
        List<String> missingOrientation = visible.stream().map(line ->
                line.equals("## At a glance") || line.equals("## Pe scurt") ? "## Details" : line)
                .collect(Collectors.toList());
        Assert.assertNotEquals(missingOrientation, visible, "Replace the actual first orientation heading");
        assertRootProjection(missingOrientation, Set.of());
    }

    private static void assertRootProjection(List<String> visible, Set<RootFact> expected) {
        RootReadmeRules.Overview owner = RootReadmeRules.rootOverview(visible);
        MarkdownDocumentationRules.RootOverview facade = MarkdownDocumentationRules.rootOverview(visible);
        Assert.assertEquals(owner.orientation, expected.contains(RootFact.ORIENTATION), "Owned orientation");
        Assert.assertEquals(owner.moduleMap, expected.contains(RootFact.MODULE_MAP), "Owned module map");
        Assert.assertEquals(owner.technologySection, expected.contains(RootFact.TECHNOLOGY), "Owned technology section");
        Assert.assertEquals(facade.orientation, expected.contains(RootFact.ORIENTATION), "Facade orientation");
        Assert.assertEquals(facade.moduleMap, expected.contains(RootFact.MODULE_MAP), "Facade module map");
        Assert.assertEquals(facade.technologySection, expected.contains(RootFact.TECHNOLOGY), "Facade technology section");
    }

    @Test
    public void aMissingLinkHasOwnedGuidanceAndARealRepairClearsTheFinding() throws Exception {
        try (GovernanceFiles.Fixture fixture = documentation()) {
            append(fixture, "README.md", "\n[Missing owner](docs/Unavailable.md)\n");
            List<String> findings = MarkdownDocumentationRules.validate(fixture.root);
            assertFinding(findings, "DOC-LINK");
            String report = GovernanceFiles.problems(findings);
            Assert.assertTrue(report.contains("Observed: README.md:"));
            Assert.assertTrue(report.contains("Failure meaning: A documented local route or fragment has no observed target."));
            Assert.assertTrue(report.contains("Repair hint: Correct the source-relative destination"));
            Assert.assertTrue(report.contains("Owner: docs/governance/Code_And_Documentation_Policy.md#portable-paths-and-executable-facts"));
            fixture.write("README.md", Files.readString(fixture.root.resolve("README.md"))
                    .replace("docs/Unavailable.md", "docs/architecture/Architecture.md"));
            assertValid(MarkdownDocumentationRules.validate(fixture.root));
            assertApiSettingsControls(fixture);
        }
    }

    private static void assertApiSettingsControls(GovernanceFiles.Fixture fixture) throws Exception {
        String api = Files.readString(fixture.root.resolve("atf-api/README.md"));
        String row = api.lines().filter(line -> line.contains("`api.wait.timeout.seconds`")).findFirst().orElseThrow();
        for (String broken : List.of(api.replace("`10`", "`11`"), api.replace(row, ""), api + row + "\n",
                api.replace(row, row.replace("`> 0`", "`>= 0`")), api.replace("utils/WaitUtils.java)", "client/ApiConfigKeys.java)"))) {
            fixture.write("atf-api/README.md", broken);
            List<String> rejected = MarkdownDocumentationRules.validate(fixture.root);
            assertFinding(rejected, "DOC-API-CONFIG");
            Assert.assertTrue(GovernanceFiles.problems(rejected).contains("Repair hint: Inspect ApiConfigKeys"));
            assertApiOwnerDelegation(fixture.root, broken);
        }
        fixture.write("atf-api/README.md", api + "\n<!--\n" + row + "\n-->\n\n```text\n" + row + "\n```\n");
        append(fixture, "atf-api/src/main/java/com/api/client/ApiConfigKeys.java",
                "// static final String FAKE = \"api.fake\";\n");
        assertValid(MarkdownDocumentationRules.validate(fixture.root));
        fixture.write("atf-api/README.md", api);
        String defaults = Files.readString(fixture.root.resolve("atf-core/src/main/resources/framework.properties"));
        fixture.write("atf-core/src/main/resources/framework.properties", defaults.replace("api.wait.timeout.seconds=10", "api.wait.timeout.seconds=11"));
        assertFinding(MarkdownDocumentationRules.validate(fixture.root), "DOC-API-CONFIG");
        fixture.write("atf-core/src/main/resources/framework.properties", defaults);
        assertValid(MarkdownDocumentationRules.validate(fixture.root));
        fixture.write("atf-core/src/main/resources/framework.properties",
                "api.wait.timeout.seconds=" + (char) 92 + "u0G12\n");
        List<String> malformed = DocumentationApiSettingsRules.validate(fixture.root, api.lines().collect(Collectors.toList()));
        assertFinding(malformed, "DOC-API-CONFIG");
        Assert.assertTrue(GovernanceFiles.problems(malformed).contains("framework.properties (IllegalArgumentException)"),
                "Malformed defaults must retain their observed source and failure kind");
        assertApiOwnerDelegation(fixture.root, api);
        fixture.write("atf-core/src/main/resources/framework.properties", defaults);
        Assert.assertTrue(DocumentationApiSettingsRules.validate(fixture.root, api.lines().collect(Collectors.toList())).isEmpty(),
                "A repaired defaults file must clear the owned finding");
        assertValid(MarkdownDocumentationRules.validate(fixture.root));
    }

    private static void assertApiOwnerDelegation(Path root, String markdown) throws Exception {
        List<String> lines = markdown.lines().collect(Collectors.toList());
        Assert.assertEquals(MarkdownDocumentationRules.validateApiSettings(root, lines),
                DocumentationApiSettingsRules.validate(root, lines), "The facade must preserve the owner's diagnostic list");
    }

    @Test
    public void aPrefixCollisionStillFailsTheDocumentationNegativeControl() {
        List<String> findings = List.of("README.md:10 DOC-DIAGRAM-LEGEND missing explanation");
        AssertionError failure = Assert.expectThrows(AssertionError.class, () -> assertFinding(findings, "DOC-DIAGRAM"));
        Assert.assertTrue(failure.getMessage().contains("Expected DOC-DIAGRAM;"));
        Assert.assertTrue(failure.getMessage().contains("Observed: " + findings.get(0)));
    }

    @Test
    public void artifactOwnersAndIntakeTemplateAreRequiredAndAtlasStaysDocumentationOnly() throws Exception {
        try (GovernanceFiles.Fixture fixture = documentation()) {
            for (String path : List.of("artifacts/README.md", "artifacts/reports/README.md", "atf-atlas/intake/README.md",
                    "atf-atlas/intake/Project_Map_Template.md", "tools/collect-artifacts.mjs", "tools/collect-artifacts.test.mjs", "tools/publication/extent-publication.mjs", "tools/publication/extent-publication.test.mjs",
                    "tools/verify-atlas.mjs", "tools/verify-atlas.test.mjs",
                    "atf-atlas/Report_Contract.md", "atf-atlas/Knowledge_Base.md", "atf-atlas/assets/atlas.css",
                    "atf-atlas/knowledge/atlas-contracts.json", "tools/atlas/analysis/atlas-semantics.mjs", "tools/atlas/analysis/atlas-semantics.test.mjs", "tools/atlas/reader/atlas-reader.mjs", "tools/atlas/reader/atlas-reader.test.mjs", "tools/atlas/reader/atlas-reader-graphs.mjs", "tools/atlas/reader/atlas-reader-graphs.test.mjs", "tools/atlas/calibration/atlas-calibration.mjs", "tools/atlas/calibration/atlas-calibration.test.mjs", "tools/atlas/publication/atlas-report.mjs", "tools/atlas/publication/atlas-report.test.mjs",
                    "tools/atlas/analysis/atlas-knowledge.mjs", "tools/atlas/analysis/atlas-knowledge.test.mjs", "tools/atlas/publication/atlas-diagnostics.mjs",
                    "tools/atlas/publication/atlas-bundle.mjs", "tools/atlas/publication/atlas-bundle.test.mjs",
                    "tools/atlas/publication/atlas-execution.mjs", "tools/atlas/publication/atlas-execution.test.mjs",
                    "tools/atlas/analysis/atlas-understanding.mjs", "tools/atlas/analysis/atlas-understanding.test.mjs",
                    "tools/atlas/analysis/atlas-behavior.mjs", "tools/atlas/analysis/atlas-behavior.test.mjs")) {
                String original = Files.readString(fixture.root.resolve(path));
                Files.delete(fixture.root.resolve(path));
                assertFinding(MarkdownDocumentationRules.validate(fixture.root), path + ":1 DOC-MISSING");
                fixture.write(path, original);
            }
            fixture.write("atf-atlas/intake/Analyzer.java", "class Analyzer {}\n");
            assertFinding(MarkdownDocumentationRules.validate(fixture.root), "atf-atlas:1 DOC-ATLAS-BOUNDARY");
        }
    }

    @Test
    public void maintainedDocumentationRespectsLinksDiagramsAndTheLanguagePolicy() throws Exception {
        Path root = GovernanceFiles.root();
        assertValid(MarkdownDocumentationRules.validate(root));
        assertValid(MarkdownDocumentationRules.validateCompilableExamples(root));
        String peer = System.getProperty("atf.docs.peer.root", "");
        if (!peer.isBlank()) {
            boolean english = MarkdownDocumentationRules.readmeEdition(root, new java.util.ArrayList<>()).equals("en");
            assertValid(MarkdownDocumentationRules.validateReadmeParity(
                    english ? root : Path.of(peer), english ? Path.of(peer) : root));
        }
    }

    @Test
    public void rootReadmeStaysAnOrientationMapAndRoutesConsumerExamplesToTheirOwners() throws Exception {
        Path source = GovernanceFiles.root();
        assertValid(MarkdownDocumentationRules.validate(source));
        assertValid(MarkdownDocumentationRules.validateAtAGlance(source));
        assertValid(MarkdownDocumentationRules.validateTechnologyStack(source));
        assertTechnologyStackControls(source);
        assertValid(MarkdownDocumentationRules.validateModuleTechnologies(source));
        assertModuleTechnologyControls(source);
        try (GovernanceFiles.Fixture fixture = documentation()) {
            String original = Files.readString(fixture.root.resolve("README.md"));
            assertRootOverviewControls(fixture, original);
            fixture.write("README.md", original.replace("atf-playwright/README.md#consumer-example",
                    "atf-playwright/README.md#missing-example"));
            List<String> findings = MarkdownDocumentationRules.validate(fixture.root);
            assertFinding(findings, "DOC-README-ROUTE");
            String report = GovernanceFiles.problems(findings);
            Assert.assertTrue(report.contains("Owner: README.md#the-design-in-one-view"));
            Assert.assertTrue(report.contains("Repair hint: Restore the two-column seven-module map and the visible test-to-verdict flow"));

            fixture.write("README.md", original.replaceFirst(Pattern.quote(diagram()), ""));
            assertFinding(MarkdownDocumentationRules.validate(fixture.root), "DOC-README-DIAGRAM");

            String collapsedDiagram = "<details>\n<summary><strong>Check flow</strong></summary>\n\n"
                    + diagram() + "\n</details>\n";
            fixture.write("README.md", original.replaceFirst(Pattern.quote(diagram()),
                    java.util.regex.Matcher.quoteReplacement(collapsedDiagram)));
            assertFinding(MarkdownDocumentationRules.validate(fixture.root), "DOC-README-DIAGRAM");

            fixture.write("README.md", original + "\n```java compile\npublic class RootExample {}\n```\n");
            assertFinding(MarkdownDocumentationRules.validate(fixture.root), "DOC-README-EXAMPLE-PLACEMENT");

            fixture.write("README.md", original.replace("| Module | Responsibility |", "| Module | Responsibility | Detail |"));
            findings = MarkdownDocumentationRules.validate(fixture.root);
            assertFinding(findings, "DOC-README-MODULE-TABLE");
            assertFinding(findings, "DOC-TABLE-SHAPE");
            for (String route : List.of("See main_RO.", "See main_ro.",
                    "[Translated branch](https://example.invalid/tree/main%5FRO/README.md)",
                    "100% [Translated branch](https://example.invalid/tree/%6dain%5FRO/README.md)",
                    "```text\nmain_RO\n```", "<!-- main_RO -->")) {
                fixture.write("README.md", original + "\n" + route + "\n");
                findings = MarkdownDocumentationRules.validate(fixture.root);
                assertFinding(findings, "DOC-README-EDITION");
                report = GovernanceFiles.problems(findings);
                Assert.assertTrue(report.contains("Move translated-branch names and routes"));
                Assert.assertTrue(report.contains("Owner: docs/governance/Code_And_Documentation_Policy.md#reader-orientation-and-diagrams"));
            }
            fixture.write("README.md", original);
            assertValid(MarkdownDocumentationRules.validate(fixture.root));
        }
    }

    private static void assertRootOverviewControls(GovernanceFiles.Fixture fixture, String original) throws Exception {
        int start = original.indexOf("## At a glance");
        int end = original.indexOf("\n## ", start + 3);
        Assert.assertTrue(start >= 0 && end > start, "Select the real overview before mutation.");
        String overview = original.substring(start, end);
        int tableStart = overview.indexOf("| Module | Responsibility |");
        String table = overview.substring(tableStart).stripTrailing();
        for (String broken : List.of(original.replace("## At a glance", "## Overview"),
                original.replace(overview, "<details>\n<summary>Overview</summary>\n" + overview + "\n</details>\n"),
                original.replace(overview, "<!--\n" + overview + "\n-->\n"),
                original.replace(overview, "```markdown\n" + overview + "```\n"))) {
            Assert.assertNotEquals(broken, original);
            fixture.write("README.md", broken);
            List<String> findings = MarkdownDocumentationRules.validate(fixture.root);
            assertFinding(findings, "DOC-README-ORIENTATION");
            Assert.assertTrue(GovernanceFiles.problems(findings).contains("Owner: README.md#at-a-glance"));
        }
        String core = original.lines().filter(line -> line.startsWith("| [atf-core]")).findFirst().orElseThrow();
        for (String broken : List.of(original.replace(table, ""), original.replace(table, "") + "\n" + table,
                original.replace(table, table + "\n\n" + table),
                original.replace(table, "<details>\n<summary>Modules</summary>\n\n" + table + "\n</details>"),
                original.replace(core, core.replaceFirst("\\|[^|]+\\|$", "| |")))) {
            Assert.assertNotEquals(broken, original);
            fixture.write("README.md", broken);
            assertFinding(MarkdownDocumentationRules.validate(fixture.root), "DOC-README-MODULE-TABLE");
        }
        String livingPath = "docs/Living_Architecture_UI_API_doc_v1_0.html";
        String living = Files.readString(fixture.root.resolve(livingPath));
        fixture.write(livingPath, living.replace("lang=\"en\"", "lang=\"ro\""));
        fixture.write("docs/governance/readme-edition.properties", "language=ro\n");
        fixture.write("README.md", original.replace("## At a glance", "## Pe scurt"));
        assertValid(MarkdownDocumentationRules.validate(fixture.root));
        fixture.write("docs/governance/readme-edition.properties", "language=en\n");
        fixture.write(livingPath, living);
        fixture.write("README.md", original + "\n<!--\n" + overview + "\n-->\n\n```markdown\n" + overview + "```\n");
        assertValid(MarkdownDocumentationRules.validate(fixture.root));
        fixture.write("README.md", original);
        assertValid(MarkdownDocumentationRules.validate(fixture.root));
    }

    private static void assertTechnologyStackControls(Path source) throws Exception {
        try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
            fixture.write("docs/governance/readme-edition.properties",
                    Files.readString(source.resolve("docs/governance/readme-edition.properties")));
            for (String module : GovernanceFiles.MODULES) {
                fixture.write(module + "/pom.xml", Files.readString(source.resolve(module + "/pom.xml")));
            }
            fixture.write("pom.xml", Files.readString(source.resolve("pom.xml")));
            String original = Files.readString(source.resolve("README.md")).replace("\r\n", "\n");
            fixture.write("README.md", original);
            assertAtAGlanceControls(fixture, original);
            assertValid(MarkdownDocumentationRules.validateTechnologyStack(fixture.root));
            int begin = original.indexOf("<a id=\"technology-stack\"></a>");
            int end = original.indexOf("</details>", begin) + "</details>".length();
            Assert.assertTrue(begin >= 0 && end > begin, "The technology fixture needs a real disclosure.");
            String block = original.substring(begin, end);
            String api = technologyRow(original, "REST Assured");
            String mocks = technologyRow(original, "Mockito");
            String bytecode = technologyRow(original, "ArchUnit");
            String analyzers = technologyRow(original, "SpotBugs + PMD/CPD + Checkstyle");
            String extent = technologyRow(original, "ExtentReports");
            String extentScope = extent.substring(extent.lastIndexOf(" · ") + " · ".length(), extent.lastIndexOf('|')).strip();
            Assert.assertFalse(extentScope.isBlank(), "The real optional scope must be selected before mutation.");
            String processor = technologyRow(original, "Lombok");
            String maintenance = technologyRow(original, "Node.js");
            String moduleHeader = original.contains("| Module | Responsibility |")
                    ? "| Module | Responsibility |" : "| Modul | Responsabilitate |";
            String overviewHeading = original.contains("## At a glance") ? "## At a glance" : "## Pe scurt";
            String maintenanceScope = maintenance.substring(maintenance.lastIndexOf(" · ") + 3, maintenance.lastIndexOf('|')).strip();
            Assert.assertFalse(maintenanceScope.isBlank());
            int mapStart = original.indexOf(moduleHeader);
            int mapEnd = original.indexOf("\n\n", mapStart);
            Assert.assertTrue(mapStart >= 0 && mapEnd > mapStart);
            String moduleMap = original.substring(mapStart, mapEnd);
            for (String broken : List.of(original.replace(block, ""),
                    block + '\n' + original.replace(block, ""),
                    original.replace(block, "") + '\n' + block,
                    original.replace(block, "<details>\n<summary>Outer</summary>\n\n" + block + "\n</details>"),
                    original.replace(block, block.replaceAll("<summary>.*?</summary>", "<summary>Dependencies</summary>")),
                    original.replace(block, block.replaceAll("(<summary>.*?</summary>)", "\n")
                            .replace("</details>", block.lines().filter(line -> line.startsWith("<summary>")).findFirst().orElseThrow() + "\n</details>")),
                    original.replace(block, block.replace("<strong>", "").replace("</strong>", "")),
                    original.replace(block, block.replace("<details>", "<details open>")),
                    original.replace(block, block.replace("|---|---|---|", "")),
                    original.replace(api, ""), original.replace(maintenance, ""),
                    original.replace(bytecode, ""), original.replace(analyzers, ""),
                    original.replace(bytecode, bytecode.replace("`test`", "`compile`")),
                    original.replace(analyzers, analyzers.replace(" · build", " · runtime").replace(" · compilare", " · runtime")),
                    original.replace(maintenance, maintenance.replace(" · " + maintenanceScope + " |", " · runtime |")),
                    original.replace(maintenance, maintenance.replace("atf-governance/tools/readme-rendering.mjs", "pom.xml")),
                    original.replace(block, "") + "\n" + block,
                    original.replace(block, "").replace(overviewHeading, overviewHeading + "\n\n" + block),
                    original.replace(moduleMap, ""),
                    original.replace(mocks, mocks + '\n' + mocks),
                    original.replace(api, api.replace("atf-api/README.md", "atf-core/README.md")),
                    original.replace(mocks, mocks.replace("`test`", "`compile`")),
                    original.replace(processor, processor.replace("`provided`", "`runtime`")),
                    original.replace(extent, extent.replace("ExtentReports", "Allure")),
                    original.replace(extent, extent.replace(extentScope, "required")),
                    original.replace(block, "```markdown\n" + block + "\n```"),
                    original.replace(block, "<!--\n" + block + "\n-->"))) {
                Assert.assertNotEquals(broken, original, "A negative technology control must actually change its subject.");
                fixture.write("README.md", broken);
                List<String> findings = MarkdownDocumentationRules.validateTechnologyStack(fixture.root);
                assertFinding(findings, "DOC-TECHNOLOGY-STACK");
                String report = GovernanceFiles.problems(findings);
                Assert.assertTrue(report.contains("Repair hint: Keep one closed three-column technology disclosure"));
                Assert.assertTrue(report.contains("Owner: README.md#technology-stack"));
                fixture.write("README.md", original);
                assertValid(MarkdownDocumentationRules.validateTechnologyStack(fixture.root));
            }
            fixture.write("README.md", original + "\n<!--\n" + mocks + "\n-->\n\n```markdown\n" + api + "\n```\n");
            assertValid(MarkdownDocumentationRules.validateTechnologyStack(fixture.root));
            fixture.write("README.md", original);
            String core = Files.readString(source.resolve("atf-core/pom.xml"));
            for (String broken : List.of(core.replace("<scope>test</scope>", "<scope>compile</scope>"),
                    core.replace("<scope>provided</scope>", "<scope>runtime</scope>"))) {
                Assert.assertNotEquals(broken, core);
                fixture.write("atf-core/pom.xml", broken);
                assertFinding(MarkdownDocumentationRules.validateTechnologyStack(fixture.root), "DOC-TECHNOLOGY-STACK");
                fixture.write("atf-core/pom.xml", core);
                assertValid(MarkdownDocumentationRules.validateTechnologyStack(fixture.root));
            }
            String apiPom = Files.readString(source.resolve("atf-api/pom.xml"));
            Matcher active = Pattern.compile("(?s)<dependency>\\s*<groupId>io\\.rest-assured</groupId>\\s*"
                    + "<artifactId>rest-assured</artifactId>\\s*</dependency>").matcher(apiPom);
            Assert.assertTrue(active.find(), "The active dependency must be selected before simulating inactive declarations.");
            for (String container : List.of("<dependencyManagement><dependencies>%s</dependencies></dependencyManagement>",
                    "<profiles><profile><id>inactive-fixture</id><dependencies>%s</dependencies></profile></profiles>")) {
                String broken = apiPom.replace(active.group(), "").replace("</project>", String.format(container, active.group()) + "</project>");
                fixture.write("atf-api/pom.xml", broken);
                assertFinding(MarkdownDocumentationRules.validateTechnologyStack(fixture.root), "DOC-TECHNOLOGY-STACK");
            }
            fixture.write("atf-api/pom.xml", apiPom);
            assertValid(MarkdownDocumentationRules.validateTechnologyStack(fixture.root));
        }
    }

    private static void assertAtAGlanceControls(GovernanceFiles.Fixture fixture, String original) throws Exception {
        assertValid(MarkdownDocumentationRules.validateAtAGlance(fixture.root));
        String heading = original.contains("## At a glance") ? "## At a glance" : "## Pe scurt";
        String otherHeading = heading.equals("## At a glance") ? "## Pe scurt" : "## At a glance";
        int begin = original.indexOf("<a id=\"at-a-glance\"></a>"), end = original.indexOf("<a id=\"technology-stack\"></a>");
        Assert.assertTrue(begin >= 0 && end > begin, "Select the real open orientation before mutation.");
        String block = original.substring(begin, end);
        int table = block.indexOf("| ");
        String purpose = block.substring(block.indexOf(heading) + heading.length(), table).strip();
        String module = block.lines().filter(line -> line.startsWith("| [atf-api]")).findFirst().orElseThrow();
        for (String broken : List.of(original.replace(heading, "## Project details"),
                original.replace(heading, otherHeading), original.replace(heading, "## Details\n\n" + heading),
                original.replace("<a id=\"at-a-glance\"></a>", ""), original.replace(purpose, ""),
                original.replace(purpose, "<details>\n<summary>Purpose</summary>\n\n" + purpose + "\n</details>"),
                original.replace(block, "<details>\n<summary>Modules</summary>\n\n" + block + "\n</details>\n"),
                original.replace(block, "```markdown\n" + block + "\n```\n"),
                original.replace(block, "<!--\n" + block + "\n-->\n"),
                original.replace(block, block + block), original.replace(module, ""),
                original.replace(module, module.replace("atf-api/README.md", "atf-core/README.md")),
                original.replace(module, "| [atf-api](atf-api/README.md) | |"),
                original.replace(block, block.substring(0, table)) + '\n' + block.substring(table))) {
            Assert.assertNotEquals(broken, original, "An orientation control must change the real source.");
            fixture.write("README.md", broken);
            List<String> findings = MarkdownDocumentationRules.validateAtAGlance(fixture.root);
            Assert.assertEquals(findings, RootReadmeRules.validateAtAGlance(fixture.root),
                    "Facade delegation must preserve the owner's ordered diagnostics");
            assertFinding(findings, "DOC-README-AT-A-GLANCE");
            String report = GovernanceFiles.problems(findings);
            Assert.assertTrue(report.contains("Repair hint: Keep At a glance / Pe scurt"));
            Assert.assertTrue(report.contains("Owner: README.md#at-a-glance"));
            fixture.write("README.md", original);
            assertValid(MarkdownDocumentationRules.validateAtAGlance(fixture.root));
        }
        fixture.write("README.md", original + "\n<!--\n" + block + "\n-->\n\n```markdown\n" + block + "\n```\n");
        assertValid(MarkdownDocumentationRules.validateAtAGlance(fixture.root));
        fixture.write("README.md", original);
    }

    private static void assertModuleTechnologyControls(Path source) throws Exception {
        try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
            fixture.write("docs/governance/readme-edition.properties",
                    Files.readString(source.resolve("docs/governance/readme-edition.properties")));
            for (String module : GovernanceFiles.MODULES) {
                fixture.write(module + "/pom.xml", Files.readString(source.resolve(module + "/pom.xml")));
                fixture.write(module + "/README.md", Files.readString(source.resolve(module + "/README.md")));
            }
            assertValid(MarkdownDocumentationRules.validateModuleTechnologies(fixture.root));
            for (String module : GovernanceFiles.MODULES) {
                String path = module + "/README.md", original = Files.readString(fixture.root.resolve(path));
                int begin = original.indexOf("<a id=\"module-technologies\"></a>"), end = original.indexOf("</details>", begin) + 10;
                Assert.assertTrue(begin >= 0 && end > begin, "Select a real module technology disclosure before mutation.");
                String block = original.substring(begin, end);
                String row = block.lines().filter(line -> line.startsWith("| ") && line.contains("| `")).findFirst().orElseThrow();
                String scope = row.substring(row.lastIndexOf("| `") + 3, row.lastIndexOf("` |"));
                String changedScope = scope.equals("test") ? "compile" : "test";
                for (String broken : List.of(original.replace(block, ""),
                        block + '\n' + original.replace(block, ""),
                        original.replace(block, block.replace("<details>", "<details open>")),
                        original.replace(block, block.replace("|---|---|---|", "")),
                        original.replace(block, block.replace("](pom.xml)", "](../pom.xml)")),
                        original.replace(row, ""), original.replace(row, row + '\n' + row),
                        original.replace(row, row.replace('`' + scope + '`', '`' + changedScope + '`')),
                        original.replace(row, row.replaceAll("\\| [^|]+ \\| `", "| | `")),
                        original.replace(row, row + "\n| Unowned SDK | Invented execution | `compile` |"),
                        original.replace(block, "```markdown\n" + block + "\n```"),
                        original.replace(block, "<!--\n" + block + "\n-->"))) {
                    Assert.assertNotEquals(broken, original, "A module negative control must change its real subject.");
                    fixture.write(path, broken);
                    List<String> findings = MarkdownDocumentationRules.validateModuleTechnologies(fixture.root);
                    assertFinding(findings, "DOC-MODULE-TECHNOLOGY");
                    String report = GovernanceFiles.problems(findings);
                    Assert.assertTrue(report.contains("Observed: " + path + ":"));
                    Assert.assertTrue(report.contains("Repair hint: Restore one closed three-column disclosure"));
                    Assert.assertTrue(report.contains("#module-technology-and-boundary-guides"));
                    fixture.write(path, original);
                    assertValid(MarkdownDocumentationRules.validateModuleTechnologies(fixture.root));
                }
                fixture.write(path, original + "\n<!--\n" + row + "\n-->\n\n```markdown\n" + row + "\n```\n");
                assertValid(MarkdownDocumentationRules.validateModuleTechnologies(fixture.root));
                fixture.write(path, original);
            }
            String apiPath = "atf-api/pom.xml", api = Files.readString(fixture.root.resolve(apiPath));
            Matcher active = Pattern.compile("(?s)<dependency>\\s*<groupId>io\\.rest-assured</groupId>\\s*"
                    + "<artifactId>rest-assured</artifactId>\\s*</dependency>").matcher(api);
            Assert.assertTrue(active.find(), "Select the actual direct declaration before mutating its source.");
            for (String container : List.of("<dependencyManagement><dependencies>%s</dependencies></dependencyManagement>",
                    "<profiles><profile><id>inactive-module-fixture</id><dependencies>%s</dependencies></profile></profiles>")) {
                fixture.write(apiPath, api.replace(active.group(), "").replace("</project>", String.format(container, active.group()) + "</project>"));
                assertFinding(MarkdownDocumentationRules.validateModuleTechnologies(fixture.root), "DOC-MODULE-TECHNOLOGY");
            }
            for (String declaration : List.of(active.group().replace("</dependency>", "<scope>test</scope></dependency>"),
                    active.group().replace("io.rest-assured", "unowned.fixture"),
                    active.group().replace("</dependency>", "<classifier>private</classifier></dependency>"))) {
                fixture.write(apiPath, api.replace(active.group(), declaration));
                assertFinding(MarkdownDocumentationRules.validateModuleTechnologies(fixture.root), "DOC-MODULE-TECHNOLOGY");
            }
            fixture.write(apiPath, api);
            String guidePath = "atf-api/README.md", guide = Files.readString(fixture.root.resolve(guidePath));
            fixture.write(guidePath, guide.replace("](../atf-core/README.md)", "](../atf-reporting/README.md)"));
            assertFinding(MarkdownDocumentationRules.validateModuleTechnologies(fixture.root), "DOC-MODULE-TECHNOLOGY");
            fixture.write(guidePath, guide);
            assertValid(MarkdownDocumentationRules.validateModuleTechnologies(fixture.root));
        }
    }

    private static String technologyRow(String source, String technology) {
        return source.lines().filter(line -> line.startsWith("| " + technology + " |"))
                .findFirst().orElseThrow(() -> new AssertionError("Missing real technology row: " + technology));
    }

    @Test
    public void readmeTableCellsRejectDenseProseAndAcceptAConciseRepair() throws Exception {
        try (GovernanceFiles.Fixture fixture = documentation()) {
            String original = Files.readString(fixture.root.resolve("README.md"));
            String longCell = "explanatory detail ".repeat(12).strip();
            String table = "\n| Field | Explanation |\n|---|---|\n| boundary | " + longCell + " |\n";
            fixture.write("README.md", original + table);
            List<String> findings = MarkdownDocumentationRules.validate(fixture.root);
            assertFinding(findings, "DOC-TABLE-LONG-CELL");
            String report = GovernanceFiles.problems(findings);
            Assert.assertTrue(report.contains("Observed: README.md:"));
            Assert.assertTrue(report.contains("Repair hint: Keep explanatory cells within 140 visible characters and 22 words"));
            Assert.assertTrue(report.contains("Owner: docs/governance/Code_And_Documentation_Policy.md#reader-orientation-and-diagrams"));

            fixture.write("README.md", original + "\n| Field | Explanation |\n|---|---|\n| boundary | The input is checked before use. |\n"
                    + "| literal | `#left|right` |\n");
            assertValid(MarkdownDocumentationRules.validate(fixture.root));
        }
    }

}
