package com.atf.governance.documentation;

import com.atf.governance.documentation.living.DocumentationGovernanceFixtures;
import atf.governance.markdown.MarkdownSource;
import com.atf.governance.GovernanceFiles;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Component checks of guide readability; no browser or application journey is selected. */
public class DocumentationReadabilityRulesTest {
    private static final Path SAMPLE_ROOT = Path.of("readability-example").toAbsolutePath();

    @Test
    public void maintainedGuidesKeepOrientationReadableAndMavenCommandsCollapsed() throws Exception {
        Path root = GovernanceFiles.root();
        List<String> findings = new ArrayList<>();
        for (Path file : GovernanceFiles.files(root, ".md")) {
            findings.addAll(DocumentationReadabilityRules.validate(root, file, Files.readAllLines(file)));
            findings.addAll(DocumentationPresentationRules.validate(GovernanceFiles.relative(root, file), Files.readAllLines(file)));
        }
        findings.addAll(DocumentationReadabilityRules.validateTestingStrategy(Files.readAllLines(root.resolve("docs/testing/ATF_TestingStrategy.md"))));
        Assert.assertTrue(findings.isEmpty(), GovernanceFiles.problems(findings));
        assertModuleDiagramControls();
        assertUnbrokenProseControls();
        assertEditionGuideDisclosures();
        assertReadmeLegendBudget();
        assertReaderGuideControls(root);
        assertCheckFlowControls(root);
        assertExecutionGuideControls(root);
        assertMaintainerGuideControls(root);
        assertQualityGuideControls(root);
        assertArtifactAndSourceGuideControls(root);
        assertReportingGuideControls(root);
        assertReportingAdapterAndContractGuides(root);
    }

    private static void assertCheckFlowControls(Path root) throws Exception {
        assertGuideMapRepair(root, "README.md", "#how-a-check-runs",
                "(?m)^(    Comparison -->\\|[^|]+\\| )Report", "$1Verdict");
        assertGuideMapRepair(root, GovernanceFiles.TESTING_STRATEGY, "#choose-the-proof-boundary",
                "(?m)^    Comparison( -->\\|[^|]+\\| Verdict)", "    Check$1");

        String rootReadme = Files.readString(root.resolve("README.md"));
        String missingListener = rootReadme.replace(
                "atf-reporting/src/main/java/com/reporting/listener/ReportingTestListener.java", "atf-reporting/README.md");
        Assert.assertNotEquals(missingListener, rootReadme, "Replace the actual source reference.");
        assertFinding(DocumentationPresentationRules.validate("README.md", missingListener.lines().toList()),
                "DOC-DIAGRAM-REFERENCES", "#how-a-check-runs");
    }

    private static void assertReportingAdapterAndContractGuides(Path root) throws Exception {
        assertGuideMapRepair(root, DocumentationPresentationRules.REPORTING_IMPLEMENTATION, "#overview",
                "(?m)^(    Backend -->\\|[^|]+\\| )Listener", "$1Adapter");
        assertGuideMapRepair(root, DocumentationPresentationRules.ADAPTERS_GUIDE, "#overview",
                "(?m)^    Adapter( -->\\|[^|]+\\| Spark)", "    Calls$1");
        String path = DocumentationPresentationRules.REPORTING_CONTRACTS;
        assertGuideMapRepair(root, path, "#overview", "(?m)^(    Native -->\\|[^|]+\\| )Review", "$1Reader");

        String original = Files.readString(root.resolve(path));
        String conflated = original.replace("resources/suites/framework-browser.xml", "resources/suites/framework-local.xml");
        Assert.assertFalse(conflated.equals(original), "Replace the actual browser suite link with the local selection.");
        assertFinding(DocumentationPresentationRules.validate(path, conflated.lines().toList()),
                "DOC-GUIDE-FLOW", "four distinct suite links");
        String browserCode = original.replaceFirst("(\\[[^\\]\\n]+\\]\\([^\\n)]*framework-browser\\.xml\\))",
                "\u0060$1\u0060");
        Assert.assertNotEquals(browserCode, original, "Turn the actual browser route into literal inline code.");
        assertFinding(DocumentationPresentationRules.validate(path, browserCode.lines().toList()),
                "DOC-GUIDE-FLOW", "four distinct suite links");
        assertDisplacedTable(original, path, "execution", "DOC-GUIDE-FLOW", "four distinct suite links");

        String portablePath = DocumentationPresentationRules.PORTABLE_ADOPTION;
        String portable = Files.readString(root.resolve(portablePath));
        assertDisplacedTable(portable, portablePath, "portable-review-execution", "DOC-GUIDE-PORTABLE-EXITS",
                "one visible table");
        Assert.assertTrue(DocumentationPresentationRules.validate(path, original.lines().toList()).isEmpty());
        Assert.assertTrue(DocumentationPresentationRules.validate(portablePath, portable.lines().toList()).isEmpty());
    }

    private static void assertDisplacedTable(String document, String path, String anchor, String code, String hint) {
        String markdown = document.replace("\r\n", "\n");
        var matcher = Pattern.compile("(?m)(?:^\\|[^\\n]*\\|[ \\t]*\\n){3,}").matcher(markdown);
        int start = markdown.indexOf("<a id=\"" + anchor + "\"></a>");
        Assert.assertTrue(start >= 0 && matcher.find(start), "Select the real table at #" + anchor);
        String table = matcher.group();
        String otherSection = markdown.replace(table, "") + "\n\n## Independent section\n\n" + table;
        String inDetails = markdown.replace(table, "<details>\n<summary>Example table</summary>\n\n" + table
                + "\n</details>\n");
        for (String invalid : List.of(otherSection, inDetails)) {
            assertFinding(DocumentationPresentationRules.validate(path, invalid.lines().toList()), code, hint);
        }
    }

    private static void assertReportingGuideControls(Path root) throws Exception {
        assertGuideMapRepair(root, DocumentationPresentationRules.REPORTING_MODULE, "#module-boundary",
                "(?m)^(    Listener -->\\|[^|]+\\| )Runtime", "$1Reader");
        assertGuideMapRepair(root, DocumentationPresentationRules.AGGREGATE_GUIDE, "#overview",
                "(?m)^(    Cases -->\\|[^|]+\\| )Writer", "$1Reader");
        assertGuideMapRepair(root, DocumentationPresentationRules.LISTENER_GUIDE, "#overview",
                "(?m)^(    Listener -->\\|[^|]+\\| )Session", "$1Runtime");

        String path = DocumentationPresentationRules.AGGREGATE_GUIDE;
        String guide = Files.readString(root.resolve(path));
        int command = guide.indexOf("mvn -B -ntp -pl atf-reporting -am -Paggregate test");
        int disclosure = guide.lastIndexOf("<details>", command);
        Assert.assertTrue(command >= 0 && disclosure >= 0, "Select the actual aggregate command disclosure.");
        String exposed = guide.substring(0, disclosure) + "<details open>" + guide.substring(disclosure + "<details>".length());
        assertFinding(DocumentationPresentationRules.validate(path, exposed.lines().toList()),
                "DOC-GUIDE-RECIPE", "shell recipe");
    }

    private static void assertArtifactAndSourceGuideControls(Path root) throws Exception {
        assertGuideMapRepair(root, DocumentationPresentationRules.ARTIFACTS, "#overview",
                "(?m)^(    Bundle -->\\|[^|]+\\| )Native", "$1Reader");
        String reportPath = DocumentationPresentationRules.EXTENT_REPORTS;
        assertGuideMapRepair(root, reportPath, "#publish-local-extent",
                "(?m)^    Check( -->\\|[^|]+\\| Publish)", "    Run$1");
        assertGuideMapRepair(root, DocumentationPresentationRules.SOURCE_CONTRACTS, "#application-validation",
                "(?m)^(    Observation -->\\|[^|]+\\| )Validation", "$1Verdict");

        String report = Files.readString(root.resolve(reportPath));
        String wrongProfile = report.replaceAll("(?m)^(\\| [^|]+ \\| )`all`", "$1`extent`");
        Assert.assertNotEquals(wrongProfile, report, "Replace the actual source profile in the publication table.");
        assertFinding(DocumentationPresentationRules.validate(reportPath, wrongProfile.lines().toList()),
                "DOC-EXTENT-PUBLICATION", "a COMPLETE all run");

        int command = report.indexOf("node tools/publication/local-extent.mjs");
        int disclosure = report.lastIndexOf("<details>", command);
        Assert.assertTrue(command >= 0 && disclosure >= 0, "Select the actual publishing recipe.");
        String exposed = report.substring(0, disclosure) + "<details open>" + report.substring(disclosure + "<details>".length());
        assertFinding(DocumentationPresentationRules.validate(reportPath, exposed.lines().toList()),
                "DOC-GUIDE-RECIPE", "shell recipe");
    }

    private static void assertGuideMapRepair(Path root, String path, String anchor, String edge, String redirect) throws Exception {
        String original = Files.readString(root.resolve(path));
        String changed = original.replaceFirst(edge, redirect);
        Assert.assertFalse(changed.equals(original), "Redirect the maintained relationship at " + anchor);
        assertFinding(DocumentationPresentationRules.validate(path, changed.lines().toList()), "DOC-GUIDE-FLOW", anchor);
        Assert.assertTrue(DocumentationPresentationRules.validate(path, original.lines().toList()).isEmpty());
    }

    private static void assertQualityGuideControls(Path root) throws Exception {
        String coveragePath = DocumentationPresentationRules.TEST_COVERAGE;
        String coverage = Files.readString(root.resolve(coveragePath));
        String conflated = coverage.replaceFirst("(?m)^(    Native -->\\|[^|]+\\|) Review\\r?$", "$1 Counts");
        Assert.assertNotEquals(conflated, coverage, "Change the documented Surefire-to-review relationship.");
        assertFinding(DocumentationPresentationRules.validate(coveragePath, conflated.lines().toList()),
                "DOC-GUIDE-FLOW", "#from-selection-to-evidence");
        Assert.assertTrue(DocumentationPresentationRules.validate(coveragePath, coverage.lines().toList()).isEmpty());

        String reviewPath = DocumentationPresentationRules.REVIEW_EVIDENCE;
        String review = Files.readString(root.resolve(reviewPath)).replace("\r\n", "\n");
        int begin = review.indexOf("<a id=\"retained-snapshots\"></a>");
        int end = review.indexOf("<a id=\"verification\"></a>", begin);
        if (end < 0) end = review.indexOf("\n## Verification", begin);
        Assert.assertTrue(begin >= 0 && end > begin, "Select the actual evidence ownership section.");
        String collapsed = review.substring(0, begin) + "<details>\n<summary>Capture ownership</summary>\n\n"
                + review.substring(begin, end) + "\n</details>\n\n" + review.substring(end);
        var hidden = DocumentationPresentationRules.validate(reviewPath, collapsed.lines().toList());
        assertFinding(hidden, "DOC-GUIDE-DISCLOSURE", "main section hidden");
        assertFinding(hidden, "DOC-GUIDE-FLOW", "#retained-snapshots");
        Assert.assertTrue(DocumentationPresentationRules.validate(reviewPath, review.lines().toList()).isEmpty());

        String auditPath = DocumentationPresentationRules.STATIC_ANALYSIS;
        String audit = Files.readString(root.resolve(auditPath));
        int command = audit.indexOf("node tools/testing/run.mjs quality --plan");
        int disclosure = audit.lastIndexOf("<details>", command);
        Assert.assertTrue(command >= 0 && disclosure >= 0, "Select the actual quality plan disclosure.");
        String exposed = audit.substring(0, disclosure) + "<details open>" + audit.substring(disclosure + "<details>".length());
        assertFinding(DocumentationPresentationRules.validate(auditPath, exposed.lines().toList()),
                "DOC-GUIDE-RECIPE", "shell recipe");
        Assert.assertTrue(DocumentationPresentationRules.validate(auditPath, audit.lines().toList()).isEmpty());
    }

    private static void assertMaintainerGuideControls(Path root) throws Exception {
        String path = DocumentationPresentationRules.PORTABLE_ADOPTION;
        String guide = Files.readString(root.resolve(path)).replace("\r\n", "\n");
        String shortcut = guide.replaceFirst("(?m)^(    Review\\[[^\\n]+? -->\\|[^|]+\\|) Decision$", "$1 Gate");
        Assert.assertNotEquals(shortcut, guide, "Change the actual candidate-to-owner relationship.");
        assertFinding(DocumentationPresentationRules.validate(path, shortcut.lines().toList()),
                "DOC-GUIDE-FLOW", "#from-observation-to-an-owned-rule");

        int first = guide.indexOf("\n| 0 | NO_CANDIDATES |");
        int separator = guide.lastIndexOf('\n', first - 1);
        int start = guide.lastIndexOf('\n', separator - 1) + 1;
        int end = guide.indexOf("\n\n", first);
        Assert.assertTrue(first >= 0 && separator > start && end > first, "Select the actual three-row exit table.");
        String table = guide.substring(start, end);
        String hidden = guide.replace(table, "<details>\n<summary>Exit code reference</summary>\n\n" + table + "\n\n</details>");
        assertFinding(DocumentationPresentationRules.validate(path, hidden.lines().toList()),
                "DOC-GUIDE-PORTABLE-EXITS", "one visible table");
        for (String invalidStatus : List.of("INCOMPLETE", "REVIEW_REQUIRED_LATER")) {
            String mislabeled = guide.replace("| 1 | REVIEW_REQUIRED |", "| 1 | " + invalidStatus + " |");
            Assert.assertNotEquals(mislabeled, guide, "Replace the actual CLI status.");
            assertFinding(DocumentationPresentationRules.validate(path, mislabeled.lines().toList()),
                    "DOC-GUIDE-PORTABLE-EXITS", "reported statuses");
        }
        Assert.assertTrue(DocumentationPresentationRules.validate(path, guide.lines().toList()).isEmpty());

        String practices = DocumentationPresentationRules.DOCUMENTATION_PRACTICES;
        String document = Files.readString(root.resolve(practices));
        String bypass = document.replaceFirst("(?m)^(    Observed\\[[^\\r\\n]+? -->\\|[^|]+\\|) Validate\\r?$", "$1 Verdict");
        Assert.assertNotEquals(bypass, document, "Remove the relation from observation to the validator.");
        assertFinding(DocumentationPresentationRules.validate(practices, bypass.lines().toList()),
                "DOC-GUIDE-FLOW", "#diagrams-describe-real-relationships");
        Assert.assertTrue(DocumentationPresentationRules.validate(practices, document.lines().toList()).isEmpty());
    }

    private static void assertExecutionGuideControls(Path root) throws Exception {
        String cookbookPath = DocumentationPresentationRules.COOKBOOK;
        String cookbook = Files.readString(root.resolve(cookbookPath)).replace("\r\n", "\n");
        String shortcut = cookbook.replaceFirst("(?m)^    Profile -->\\|([^|]+)\\| Run", "    Plan -->|$1| Run");
        Assert.assertNotEquals(shortcut, cookbook, "Redirect the documented execution edge.");
        assertFinding(DocumentationPresentationRules.validate(cookbookPath, shortcut.lines().toList()),
                "DOC-GUIDE-FLOW", "#standalone-execution");
        String plan = "node tools/testing/run.mjs local --plan";
        int command = cookbook.indexOf(plan);
        int disclosure = cookbook.lastIndexOf("<details>", command);
        Assert.assertTrue(command >= 0 && disclosure >= 0, "Select the disclosure of an actual standalone command.");
        String exposed = cookbook.substring(0, disclosure) + "<details open>"
                + cookbook.substring(disclosure + "<details>".length());
        var openFindings = DocumentationPresentationRules.validate(cookbookPath, exposed.lines().toList());
        assertFinding(openFindings, "DOC-GUIDE-RECIPE", "shell recipe");
        Assert.assertTrue(GovernanceFiles.problems(openFindings).contains("#execution-recipes-and-retained-scope"));
        Assert.assertTrue(DocumentationPresentationRules.validate(cookbookPath, cookbook.lines().toList()).isEmpty());

        String developmentPath = DocumentationPresentationRules.DEVELOPMENT;
        String development = Files.readString(root.resolve(developmentPath));
        String exposedSetup = development.replaceFirst("<details>", "<details open=\"false\">");
        assertFinding(DocumentationPresentationRules.validate(developmentPath, exposedSetup.lines().toList()),
                "DOC-GUIDE-RECIPE", "shell recipe");
        String literal = "\n\n````text\n```powershell\nnode tools/testing/run.mjs all\n```\n````\n";
        Assert.assertTrue(DocumentationPresentationRules.validate(developmentPath, (development + literal).lines().toList()).isEmpty());

        String verificationPath = DocumentationPresentationRules.VERIFICATION_GUIDE;
        String verification = Files.readString(root.resolve(verificationPath));
        String bypass = verification.replaceFirst("(?m)^    Render\\[([^\\]]+)] -->\\|([^|]+)\\| Pair",
                "    Render[$1] -->|$2| Source");
        Assert.assertNotEquals(bypass, verification, "Redirect a live verification relationship.");
        assertFinding(DocumentationPresentationRules.validate(verificationPath, bypass.lines().toList()),
                "DOC-GUIDE-FLOW", "#documentation-review-flow");
        Assert.assertTrue(DocumentationPresentationRules.validate(verificationPath, verification.lines().toList()).isEmpty());
    }

    private static void assertReaderGuideControls(Path root) throws Exception {
        String architecturePath = DocumentationPresentationRules.ARCHITECTURE;
        String architecture = Files.readString(root.resolve(architecturePath)).replace("\r\n", "\n");
        String reversed = architecture.replaceFirst("(?m)^    Tests -->\\|([^|]+)\\| Core$", "    Core -->|$1| Tests");
        Assert.assertNotEquals(reversed, architecture, "Change a real reactor relationship.");
        assertFinding(DocumentationPresentationRules.validate(architecturePath, reversed.lines().toList()),
                "DOC-GUIDE-FLOW", "#module-ownership");
        Assert.assertTrue(DocumentationPresentationRules.validate(architecturePath, architecture.lines().toList()).isEmpty());

        String strategyPath = GovernanceFiles.TESTING_STRATEGY;
        String strategy = Files.readString(root.resolve(strategyPath)).replace("\r\n", "\n");
        String anchor = "<a id=\"test-design-contracts\"></a>";
        String collapsed = strategy.replace(anchor, "<details>\n<summary>Execution details</summary>\n\n" + anchor)
                .replace("<a id=\"standalone-selection\"></a>", "</details>\n\n<a id=\"standalone-selection\"></a>");
        Assert.assertNotEquals(collapsed, strategy, "Hide the actual section when testing visibility.");
        var hiddenFindings = DocumentationPresentationRules.validate(strategyPath, collapsed.lines().toList());
        assertFinding(hiddenFindings, "DOC-GUIDE-DISCLOSURE", "main section hidden");
        assertFinding(hiddenFindings, "DOC-GUIDE-FLOW", "test-design-contracts");
        String verbose = strategy.replaceFirst("(?m)^- [^\\n]+$", "- " + "word ".repeat(26).strip());
        assertFinding(DocumentationPresentationRules.validate(strategyPath, verbose.lines().toList()),
                "DOC-GUIDE-LEGEND-BRIEF", "26 words");
        Assert.assertTrue(DocumentationPresentationRules.validate(strategyPath, strategy.lines().toList()).isEmpty());

        String policyPath = DocumentationPresentationRules.POLICY;
        String policy = Files.readString(root.resolve(policyPath));
        String orphaned = policy.replace("](guides/Source_And_Test_Contracts.md)", "](guides/README.md)");
        Assert.assertNotEquals(orphaned, policy, "Remove the live entry route, leaving historical anchor routes.");
        assertFinding(DocumentationPresentationRules.validate(policyPath, orphaned.lines().toList()),
                "DOC-POLICY-ROUTES", "opening section");
        Assert.assertTrue(DocumentationPresentationRules.validate(policyPath, policy.lines().toList()).isEmpty());
    }

    private static void assertReadmeLegendBudget() {
        String graph = "# Framework\n\n```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart LR\n"
                + "A[\"Consumer\"] -->|uses| B[\"Provider\"]\n```\n\n";
        String start = "<details>\n<summary><strong>Legend — ownership</strong></summary>\n\n";
        String first = "- " + "word ".repeat(20) + "\n  " + "word ".repeat(4) + "word\n";
        String rest = "- The consumer owns assertions.\n- The provider owns its session.\n- Results retain their scope.\n";
        String end = "\n</details>\n";
        String repaired = graph + start + first + rest + end;
        assertRootDiagramFragment(repaired);

        for (String invalid : List.of(
                graph + start + first + rest + "- Another visible point.\n" + end,
                repaired.replace("\n  word", "\n  word word"))) {
            Assert.assertNotEquals(invalid, repaired, "Each change must exceed a real README legend limit.");
            var findings = DocumentationPresentationRules.validate("README.md", invalid.lines().toList());
            assertFinding(findings, "DOC-README-LEGEND-BRIEF", "observed");
            Assert.assertTrue(GovernanceFiles.problems(findings).contains("#module-diagram-rendering"));
            Assert.assertTrue(DocumentationPresentationRules.validate("docs/Guide.md", invalid.lines().toList()).isEmpty());
        }
    }

    private static void assertRootDiagramFragment(String fragment) {
        var findings = DocumentationPresentationRules.validate("README.md", fragment.lines().toList()).stream()
                .filter(finding -> !finding.endsWith("DOC-GUIDE-FLOW restore the visible owning section at #how-a-check-runs"))
                .toList();
        Assert.assertTrue(findings.isEmpty(), GovernanceFiles.problems(findings));
    }

    private static void assertEditionGuideDisclosures() {
        String title = "# Documentation editions\n\n";
        String section = "## Qualify both editions\n\nKeep selection and proof visible.\n\n";
        String recipe = "<details>\n<summary><strong>Run qualification</strong></summary>\n\n"
                + "```powershell\nnode tools/testing/run.mjs qualify-editions\n```\n\n</details>\n";
        String wrapped = title + "<details>\n<summary><strong>Edition contract</strong></summary>\n\n"
                + section + recipe + "\n</details>\n";
        String path = DocumentationPresentationRules.EDITION_GUIDE;
        List<String> findings = DocumentationPresentationRules.validate(path, wrapped.lines().toList());
        assertFinding(findings, "DOC-EDITION-DISCLOSURE", "Qualify both editions");
        Assert.assertTrue(GovernanceFiles.problems(findings).contains("#ownership-and-scope"));
        Assert.assertTrue(DocumentationPresentationRules.validate(path, (title + section + recipe).lines().toList()).isEmpty());
    }

    private static void assertUnbrokenProseControls() {
        String guide = "docs/governance/Policy.md";
        String introduction = "# Policy\n\n";
        String firstDecision = sentence(30) + " " + sentence(30);
        String exactBound = String.join("\n\n", firstDecision, firstDecision, firstDecision);
        Assert.assertTrue(validate(guide, introduction + exactBound).isEmpty());

        String extraDecision = sentence(1);
        String dense = introduction + exactBound + "\n\n" + extraDecision;
        List<String> findings = validate(guide, dense);
        assertFinding(findings, "DOC-PROSE-RUN", "observed 181 visible words");
        assertFinding(validate(guide, dense.replace("\n\n" + extraDecision, "\n\n| decorated |\n\n" + extraDecision)),
                "DOC-PROSE-RUN", "182 visible words");
        assertFinding(findings, "DOC-PROSE-RUN", ":3 ");
        String report = GovernanceFiles.problems(findings);
        Assert.assertTrue(report.contains("Repair hint: Group the reported passage by purpose"));
        Assert.assertTrue(report.contains("#reader-oriented-guides"));
        Assert.assertTrue(report.contains("DocumentationReadabilityRulesTest"));

        for (String decoy : List.of("\n\n\n", "\n\n<!-- ## False break -->\n\n", "\n\n<a id=\"invisible\"></a>\n\n")) {
            assertFinding(validate(guide, dense.replace("\n\n" + extraDecision, decoy + extraDecision)),
                    "DOC-PROSE-RUN", "181 visible words");
        }

        for (String breakPoint : List.of("## Expected result", "- Check the result.",
                "| Choice | Result |\n|---|---|\n| Local | Scoped evidence |",
                "~~~text\nRetained evidence\n~~~")) {
            Assert.assertTrue(validate(guide, dense.replace("\n\n" + extraDecision,
                    "\n\n" + breakPoint + "\n\n" + extraDecision)).isEmpty(), breakPoint);
        }
        String disclosed = introduction + "<details open>\n<summary>Review context</summary>\n\n"
                + exactBound + "\n\n" + extraDecision + "\n\n</details>";
        assertFinding(validate(guide, disclosed), "DOC-PROSE-RUN", "181 visible words");
        Assert.assertTrue(validate(guide, disclosed.replace("<details open>", "<details>")).isEmpty());
        Assert.assertTrue(validate("docs/feedback/Historical_Record.md", dense).isEmpty());
    }

    private static void assertModuleDiagramControls() {
        String diagram = "```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart LR\nA[\"Consumer\"] -->|uses| B[\"Provider\"]\n"
                + "B -->|uses| C[\"Engine\"]\nC -->|uses| D[\"Session\"]\n```\n";
        String legend = "\n<details>\n<summary>Legend: resource ownership</summary>\n\n"
                + "- Arrows show creation and calls.\n- The engine closes its owned session.\n</details>\n";
        String prefix = "# Module\n\nThe module supplies one reusable adapter.\n\n"
                + "<a id=\"overview\"></a>\n<a id=\"at-a-glance\"></a>\n## At a glance\n\n"
                + "| Decision | Contract |\n|---|---|\n| Result | Neutral browser execution. |\n"
                + "| Consumer boundary | The consumer owns business assertions. |\n"
                + "| Verify | [Local suite](src/test/resources/suites/framework-local.xml) with local fixtures. |\n\n"
                + "<a id=\"module-technologies\"></a>\n<details>\n<summary>Technologies</summary>\n\nPrivate declarations.\n</details>\n\n";
        String notes = "\n<a id=\"verification-packages\"></a>\n<details>\n<summary>Verification packages and private fixtures</summary>\n\nOwned test packages.\n</details>\n";
        String original = prefix + diagram + legend + notes;
        String location = "atf-playwright/README.md";
        assertModuleOrientationControls(location, original);
        Assert.assertTrue(DocumentationPresentationRules.validate(location, List.of(original.split("\\n", -1))).isEmpty());
        List<String> sparse = List.of("A[\"Consumer\"]", "A[\"Consumer\"] -->|uses| B[\"Provider\"]",
                "A[\"Consumer\"] -->|uses| B[\"Provider\"]\nB -->|uses| C[\"Engine\"]");
        for (String body : sparse) {
            String broken = prefix + "```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart LR\n" + body + "\n```\n" + legend;
            assertFinding(DocumentationPresentationRules.validate(location, List.of(broken.split("\\n", -1))),
                    "DOC-MODULE-DIAGRAM", "explicitly labelled nodes");
        }
        for (String broken : List.of(original.replace("Engine", "An excessively long implementation label"),
                original.replace("Engine", "First<br/>Second<br/>Third"),
                original.replace("Engine", "First<br/><br/>Second"),
                original.replace("B -->|uses| C", "A[\"Different meaning\"]\nB -->|uses| C"),
                original.replace("C -->|uses| D", "E[\"One\"] -->|uses| F[\"Two\"]\nF -->|uses| G[\"Three\"]\nG -->|uses| H[\"Four\"]\nH -->|uses| I[\"Five\"]\nC -->|uses| D"))) {
            Assert.assertNotEquals(broken, original, "The diagram control must change a real source fact.");
            List<String> findings = DocumentationPresentationRules.validate(location, List.of(broken.split("\\n", -1)));
            assertFinding(findings, "DOC-MODULE-DIAGRAM", "DOC-MODULE-DIAGRAM");
            String report = GovernanceFiles.problems(findings);
            Assert.assertTrue(report.contains("Repair hint: Show the first map openly"));
            Assert.assertTrue(report.contains("DocumentationReadabilityRulesTest"));
            Assert.assertTrue(report.contains("Owner: docs/governance/Code_And_Documentation_Policy.md#module-diagram-rendering"));
        }
        for (String broken : List.of(prefix + "<details>\n<summary>Hidden map</summary>\n\n" + diagram + legend + "\n</details>\n",
                prefix + "## Detailed implementation\n\n" + diagram + legend,
                prefix + "```text\n" + diagram + "\n```\n",
                prefix + "<!--\n" + diagram + legend + "\n-->\n")) {
            assertFinding(DocumentationPresentationRules.validate(location, List.of(broken.split("\\n", -1))),
                    "DOC-MODULE-OVERVIEW", "DOC-MODULE-OVERVIEW");
        }
        String wrapped = original.replace("Engine", "Neutral<br/>engine");
        Assert.assertTrue(DocumentationPresentationRules.validate(location, List.of(wrapped.split("\\n", -1))).isEmpty());
        Assert.assertTrue(DocumentationPresentationRules.validate(location,
                List.of((original + "\n<!--\n" + diagram + "\n-->\n").split("\\n", -1))).isEmpty());
        Assert.assertTrue(DocumentationPresentationRules.validate(location, List.of(original.split("\\n", -1))).isEmpty(),
                "A real source repair must clear the module findings.");
        for (String broken : List.of(original.replace(notes, ""), original + notes,
                original.replace(notes, notes.replace("<details>", "<details open>")),
                original.replace(notes, "<!--\n" + notes + "\n-->|uses|"),
                original.replace(notes, "```text\n" + notes + "\n```\n"),
                original.replace(notes, notes.replace("<details>", "An unrelated paragraph.\n\n<details>")))) {
            Assert.assertNotEquals(broken, original);
            List<String> findings = DocumentationPresentationRules.validate(location, List.of(broken.split("\\n", -1)));
            assertFinding(findings, "DOC-PACKAGE-DISCLOSURE", "DOC-PACKAGE-DISCLOSURE");
            Assert.assertTrue(GovernanceFiles.problems(findings).contains("#verification-package-disclosures"));
            Assert.assertTrue(GovernanceFiles.problems(findings).contains("DocumentationReadabilityRulesTest"));
        }
        Assert.assertTrue(DocumentationPresentationRules.validate(location, List.of(original.split("\\n", -1))).isEmpty());
    }

    private static void assertModuleOrientationControls(String location, String original) {
        String result = "| Result | Neutral browser execution. |";
        for (String broken : List.of(original.replace("## At a glance", "## Overview"),
                original.replace("## At a glance", MarkdownDocumentationRules.moduleOrientationLabels(true).heading),
                original.replace("## At a glance", "## Details\n\n## At a glance"),
                original.replace("<a id=\"at-a-glance\"></a>", ""),
                original.replace("<a id=\"overview\"></a>", ""),
                original.replace("The module supplies one reusable adapter.", ""),
                original.replace("The module supplies one reusable adapter.", "<!-- The module supplies one reusable adapter. -->|uses|"),
                original.replace("The module supplies one reusable adapter.", "```text\nThe module supplies one reusable adapter.\n```"),
                original.replace(result, ""), original.replace(result, result + '\n' + result),
                original.replace(result, result + "\n\n"),
                original.replace(result, "| Decision | Contract |\n|---|---|\n" + result),
                original.replace(result, "| Result | |"),
                original.replace(result, "<details>\n<summary>Result</summary>\n" + result + "\n</details>"),
                original.replace(result, "<!--\n" + result + "\n-->|uses|"),
                original.replace(result, "```text\n" + result + "\n```"),
                original.replace("framework-local.xml", "framework-browser.xml"),
                original.replace("| Consumer boundary |", "| Detail |"),
                original.replace("## At a glance", "<details>\n<summary>Hidden</summary>\n\n## At a glance") + "\n</details>\n")) {
            Assert.assertNotEquals(broken, original, "The orientation control must mutate real input.");
            List<String> findings = DocumentationPresentationRules.validate(location, List.of(broken.split("\\n", -1)));
            assertFinding(findings, "DOC-MODULE-ORIENTATION", "DOC-MODULE-ORIENTATION");
            Assert.assertTrue(GovernanceFiles.problems(findings).contains("Restore the concise introduction"));
            Assert.assertTrue(GovernanceFiles.problems(findings).contains("DocumentationReadabilityRulesTest"));
            Assert.assertTrue(DocumentationPresentationRules.validate(location, List.of(original.split("\\n", -1))).isEmpty(),
                    "Restoring real source must clear the finding.");
        }
        MarkdownDocumentationRules.ModuleOrientationLabels labels = MarkdownDocumentationRules.moduleOrientationLabels(true);
        String romanian = original.replace("## At a glance", labels.heading)
                .replace("| Decision | Contract |", labels.header).replace("| Result |", "| " + labels.keys.get(0) + " |")
                .replace("| Consumer boundary |", "| " + labels.keys.get(1) + " |")
                .replace("| Verify |", "| " + labels.keys.get(2) + " |");
        Assert.assertTrue(DocumentationPresentationRules.validate(location, List.of(romanian.split("\\n", -1))).isEmpty());
        String decoys = "<!--\n## Details\n-->\n\n```text\n## Details\n```\n\n";
        Assert.assertTrue(DocumentationPresentationRules.validate(location, List.of((decoys + original).split("\\n", -1))).isEmpty());
    }

    @Test
    public void diagramsRequireAnAdjacentClosedExplainedLegendWithOwnedRepairHints() throws Exception {
        assertPolicyReviewGraphControls();
        assertGuideReferenceControls();
        String graph = "# Guide\n\n```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart LR\nA -->|uses| B\n```\n\n";
        String legend = "<details>\n<summary>Legend: ownership</summary>\n\n- Arrows show delegation.\n- Vendor details stay with the provider.\n\n</details>\n";
        for (String broken : List.of("", "Unrelated text.\n\n" + legend,
                legend.replace("<details>", "<details open>"), legend.replace("Legend: ownership", "More"),
                legend.replace("- Arrows show delegation.\n- Vendor details stay with the provider.", ""),
                legend.replace("- Arrows show delegation.\n- Vendor details stay with the provider.",
                        "<!--\n- Arrows show delegation.\n- Vendor details stay with the provider.\n-->"),
                legend.replace("</details>", ""))) {
            List<String> findings = DocumentationPresentationRules.validate("docs/Guide.md", List.of((graph + broken).split("\\n", -1)));
            assertFinding(findings, "DOC-DIAGRAM-DISCLOSURE", "next block");
            String report = GovernanceFiles.problems(findings);
            Assert.assertTrue(report.contains("Repair hint:"));
            Assert.assertTrue(report.contains("Owner: docs/governance/Code_And_Documentation_Policy.md#reader-orientation-and-diagrams"));
        }
        assertSchematicLegendControls(graph, legend);
        Assert.assertTrue(DocumentationPresentationRules.validate("docs/Guide.md", List.of((graph + legend).split("\\n", -1))).isEmpty());
        Assert.assertTrue(DocumentationPresentationRules.validate("docs/Guide.md",
                List.of((graph + legend.replace("<details>", "<details data-note=\"the word open is data\">")).split("\\n", -1))).isEmpty());
    }

    private static void assertPolicyReviewGraphControls() throws Exception {
        String policy = Files.readString(GovernanceFiles.root().resolve(DocumentationPresentationRules.POLICY)).replace("\r\n", "\n");
        List<String> lines = policy.lines().toList();
        var graph = MarkdownSource.parse(policy).blocks().stream()
                .filter(block -> block.language().equals("mermaid")).findFirst().orElseThrow();
        String mermaid = String.join("\n", lines.subList(graph.start() - 1, graph.end()));
        String hidden = "<details>\n<summary><strong>Secondary material</strong></summary>\n\n"
                + mermaid + "\n\n</details>";
        String missingLoop = mermaid.lines().filter(line -> !line.strip().startsWith("Gap -->"))
                .collect(java.util.stream.Collectors.joining("\n"));
        var references = MarkdownSource.parse(policy).disclosures().stream()
                .filter(block -> block.start() > graph.end()).skip(1).findFirst().orElseThrow();
        String referenceBlock = String.join("\n", lines.subList(references.start() - 1, references.end()));
        String openReferences = referenceBlock.replaceFirst("<details>", "<details open>");
        String twoNodes = mermaid.lines().limit(4).collect(java.util.stream.Collectors.joining("\n")) + "\n```";
        Assert.assertEquals(DocumentationPresentationRules.validate(DocumentationPresentationRules.POLICY, lines), List.of());
        for (String invalid : List.of(policy.replace(mermaid, hidden), policy.replace(mermaid, missingLoop),
                policy.replace(mermaid, twoNodes), policy.replace(mermaid, "<!--\n" + mermaid + "\n-->"),
                policy.replaceFirst("(?m)^- \\[.*]\\(\\.\\./architecture/Architecture\\.md\\)$", "<!-- $0 -->"),
                policy.replace(referenceBlock, openReferences))) {
            Assert.assertNotEquals(invalid, policy, "Each control must mutate the maintained policy.");
            var findings = DocumentationPresentationRules.validate(DocumentationPresentationRules.POLICY, invalid.lines().toList());
            assertFinding(findings, "DOC-POLICY-FLOW", "DOC-POLICY-FLOW");
            Assert.assertTrue(GovernanceFiles.problems(findings).contains("separate closed disclosures"));
        }
        Assert.assertEquals(DocumentationPresentationRules.validate(DocumentationPresentationRules.POLICY, lines), List.of());
    }

    private static void assertGuideReferenceControls() throws Exception {
        Path root = GovernanceFiles.root();
        for (String path : List.of("docs/README.md", "docs/governance/shared/README.md",
                DocumentationPresentationRules.ARCHITECTURE, DocumentationPresentationRules.WRITING_GUIDE)) {
            String guide = Files.readString(root.resolve(path)).replace("\r\n", "\n");
            var source = MarkdownSource.parse(guide);
            var reference = source.disclosures().stream()
                    .filter(item -> item.label().matches("(?iu)^(References|Referin\u021be)\\b.*")).findFirst().orElseThrow();
            var lines = guide.lines().toList();
            String panel = String.join("\n", lines.subList(reference.start() - 1, reference.end()));
            String sample = "<details>\n<summary>" + reference.label() + "</summary>\n\n```markdown\n"
                    + "[Example](owner.md)\n```\n\n</details>";
            String renamed = panel.replaceFirst("(?iu)(References|Referin\u021be)", "Details");
            String separated = "```text\nExample between disclosures\n```\n\n" + panel;
            for (String invalid : List.of("", panel.replaceFirst("<details>", "<details open>"), renamed,
                    panel + "\n\n" + panel, sample, separated)) {
                Assert.assertNotEquals(invalid, panel, "Mutate the actual panel in " + path);
                assertFinding(DocumentationPresentationRules.validate(path, guide.replace(panel, invalid).lines().toList()),
                        "DOC-DIAGRAM-REFERENCES", "References");
            }
            Assert.assertTrue(DocumentationPresentationRules.validate(path, lines).isEmpty(), path);
        }
        assertEvidenceOwnerSummaries(root);
    }

    private static void assertEvidenceOwnerSummaries(Path root) throws Exception {
        String path = DocumentationPresentationRules.WRITING_GUIDE;
        String guide = Files.readString(root.resolve(path)).replace("\r\n", "\n");
        String anchor = "contracts-gaps-and-execution-evidence";
        int start = guide.indexOf("<a id=\"" + anchor + "\"></a>");
        int end = guide.indexOf("\n<a id=", start + 1);
        String section = guide.substring(start, end);
        String plain = section.replace("<summary><strong>", "<summary>").replace("</strong></summary>", "</summary>");
        String emphasized = plain.replace("<summary>", "<summary><strong>").replace("</summary>", "</strong></summary>");
        Assert.assertNotEquals(plain, emphasized, "Compare the two real diagram summaries.");

        for (String summaryStyle : List.of(plain, emphasized)) {
            Assert.assertTrue(DocumentationPresentationRules.validate(path,
                    guide.replace(section, summaryStyle).lines().toList()).isEmpty(), path);
            for (String destination : List.of("../../quality/Review_Evidence.md", "../../testing/Testing.md",
                    "../../feedback/README.md#recording-and-closing-feedback")) {
                String link = summaryStyle.lines().filter(line -> line.endsWith("](" + destination + ")")).findFirst().orElseThrow();
                for (String decoy : List.of("<!-- " + link + " -->", "```text\n" + link + "\n```",
                        link.replace(destination, "../../README.md"))) {
                    String mutated = summaryStyle.replace(link, decoy);
                    assertFinding(DocumentationPresentationRules.validate(path, guide.replace(section, mutated).lines().toList()),
                            "DOC-DIAGRAM-REFERENCES", destination);
                }
            }
        }
    }

    private static void assertSchematicLegendControls(String graph, String legend) {
        String bullets = "- Arrows show delegation.\n- Vendor details stay with the provider.";
        for (String body : List.of("Arrows show delegation; vendor details stay with the provider.",
                "- Arrows show delegation.", "- Arrows\n- Provider", "The diagram delegates calls.\n<!--\n" + bullets + "\n-->",
                "```text\n" + bullets + "\n```", "- " + "detail ".repeat(46) + "\n- Arrows show delegation.",
                bullets + "\n\nAn unrelated prose paragraph.", bullets + "\n  - A nested list item.")) {
            String broken = legend.replace(bullets, body);
            List<String> findings = DocumentationPresentationRules.validatePortable("guide.md", List.of((graph + broken).split("\\n", -1)));
            assertFinding(findings, "DOC-DIAGRAM-LEGEND-BULLETS", "at least two");
            String report = GovernanceFiles.problems(findings);
            Assert.assertTrue(report.contains("Repair hint:"));
            Assert.assertTrue(report.contains("DocumentationReadabilityRulesTest"));
            Assert.assertTrue(report.contains("#reader-orientation-and-diagrams"));
        }
        String wrapped = legend.replace("Vendor details stay", "Vendor details\n  stay");
        Assert.assertTrue(DocumentationPresentationRules.validatePortable("guide.md", List.of((graph + wrapped).split("\\n", -1))).isEmpty());
        String maximum = "- " + "detail ".repeat(45).strip() + "\n- Arrows show delegation.";
        Assert.assertTrue(DocumentationPresentationRules.validatePortable("guide.md",
                List.of((graph + legend.replace(bullets, maximum)).split("\\n", -1))).isEmpty());
    }

    @Test
    public void normativeTablesUseTheSameConciseProseBoundaryAsReadmes() throws Exception {
        try (GovernanceFiles.Fixture fixture = DocumentationGovernanceFixtures.documentation()) {
            String dense = "explanatory detail ".repeat(12).strip();
            String original = "# Owner contract\n\n| Boundary | Meaning |\n|---|---|\n| ownership | " + dense + " |\n";
            fixture.write("docs/Owner_Contract.md", original);
            List<String> findings = MarkdownDocumentationRules.validate(fixture.root);
            assertFinding(findings, "DOC-TABLE-LONG-CELL", "column 2");
            String report = GovernanceFiles.problems(findings);
            Assert.assertTrue(report.contains("Repair hint:"));
            String atLimit = "a".repeat(42);
            String unbroken = atLimit + "b";
            fixture.write("docs/Owner_Contract.md", original.replace(dense, "`" + unbroken + "`"));
            findings = MarkdownDocumentationRules.validate(fixture.root);
            assertFinding(findings, "DOC-TABLE-FIT", "docs/Owner_Contract.md:5 DOC-TABLE-FIT column 2"
                    + " contains a visible run of 43 characters (limit 42)");
            Assert.assertTrue(findings.stream().noneMatch(finding -> finding.contains("DOC-TABLE-LONG-CELL")), findings.toString());
            Assert.assertTrue(GovernanceFiles.problems(findings).contains("Repair hint: Link a short label"));

            fixture.write("docs/Owner_Contract.md", original.replace(dense,
                    "`" + atLimit + "` and [owner](https://example.invalid/" + unbroken + ")"));
            DocumentationGovernanceFixtures.assertValid(MarkdownDocumentationRules.validate(fixture.root));
        }
    }

    @Test
    public void sharedPresentationRulesPreserveLiteralExamplesCommentsAndSequenceMeaning() {
        String legend = "\n<details>\n<summary>Legend: call sequence</summary>\n\n- Arrows show calls.\n- The sequence preserves caller order.\n</details>\n";
        for (String direction : List.of("TB", "TD", "BT", "RL")) {
            String invalid = "```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart " + direction + "\nA -->|uses| B\n```\n" + legend;
            List<String> findings = DocumentationPresentationRules.validate("README.md", List.of(invalid.split("\\n", -1)));
            assertFinding(findings, "DOC-DIAGRAM-ORIENTATION", "observed " + direction);
            String nested = invalid.replace("flowchart " + direction,
                    "flowchart LR\nsubgraph Group\ndirection " + direction + "\nend");
            assertFinding(DocumentationPresentationRules.validate("README.md", List.of(nested.split("\\n", -1))),
                    "DOC-DIAGRAM-ORIENTATION", "nested direction");
            assertRootDiagramFragment(nested.replace("direction " + direction, "direction LR"));
            assertRootDiagramFragment(invalid.replace("flowchart " + direction, "flowchart LR"));
        }
        String example = "````text\n```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart TB\nA -->|uses| B\n```\n````\n<!--\n```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart TB\nA -->|uses| B\n```\n-->\n";
        Assert.assertTrue(DocumentationPresentationRules.validate("docs/Guide.md", List.of(example.split("\\n", -1))).isEmpty());
        String commented = "\n```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart LR\n%% direction TB is documentation\nA -->|uses| B\n```\n" + legend;
        assertRootDiagramFragment(commented);
        String sequence = "```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nsequenceDiagram\nA->>B: Invoke\n```\n" + legend;
        Assert.assertTrue(DocumentationPresentationRules.validate("docs/Guide.md", List.of(sequence.split("\\n", -1))).isEmpty());
    }

    @Test
    public void strategyFlowRejectsVerticalDirectionsAndLiteralDecoysWithActionableRepairs() {
        String valid = strategy();
        Assert.assertTrue(strategyFindings(valid).isEmpty());
        for (String direction : List.of("TB", "TD", "BT", "RL")) {
            String invalid = valid.replace("flowchart LR", "flowchart " + direction);
            List<String> findings = strategyFindings(invalid);
            assertFinding(findings, "DOC-STRATEGY-FLOW", "observed " + direction);
            String report = GovernanceFiles.problems(findings);
            Assert.assertTrue(report.contains("Repair hint:"));
            Assert.assertTrue(report.contains("Owner: docs/governance/Code_And_Documentation_Policy.md#reader-oriented-guides"));
            Assert.assertTrue(strategyFindings(invalid.replace("flowchart " + direction, "flowchart LR")).isEmpty());
        }
        assertFinding(strategyFindings(valid.replace("flowchart LR", "graph TB")), "DOC-STRATEGY-FLOW", "observed TB");
        assertFinding(strategyFindings(valid.replace("flowchart LR", "flowchart LR\nsubgraph Group\ndirection TB\nend")),
                "DOC-STRATEGY-FLOW", "nested direction");
        String literal = valid.replace("```mermaid", "````text\n```mermaid").replace("```\n\nArrows", "```\n````\n\nArrows");
        assertFinding(strategyFindings(literal), "DOC-STRATEGY-FLOW", "include a horizontal");
        String commented = valid.replace("```mermaid", "<!--\n```mermaid").replace("```\n\nArrows", "```\n-->\n\nArrows");
        assertFinding(strategyFindings(commented), "DOC-STRATEGY-FLOW", "include a horizontal");
        Assert.assertTrue(strategyFindings(valid.replace("flowchart LR", "%% initialization and direction TB are comments\nflowchart LR")).isEmpty());
        Assert.assertTrue(strategyFindings("```text\n<!-- literal data\n```\n\n" + valid).isEmpty(),
                "Comment-like payload inside a literal fence cannot hide the real following strategy.");
        assertStrategyRecipeControls(valid);
    }

    private static void assertStrategyRecipeControls(String valid) {
        String recipe = "<details>\n<summary>Run local checks</summary>\n\n```powershell\nmvn -B -ntp test\n```\n</details>\n";
        List<String> findings = strategyFindings(valid + '\n' + recipe);
        assertFinding(findings, "DOC-STRATEGY-SCOPE", "Testing_Commands.md");
        String report = GovernanceFiles.problems(findings);
        Assert.assertTrue(report.contains("Repair hint: Move executable Maven recipes to Testing_Commands.md"));
        Assert.assertTrue(report.contains("DocumentationReadabilityRulesTest"));
        Assert.assertTrue(strategyFindings(valid + "\n````text\n" + recipe + "\n````\n").isEmpty());
        Assert.assertTrue(strategyFindings(valid + "\n<!--\n" + recipe + "\n-->\n").isEmpty());
        Assert.assertTrue(strategyFindings(valid).isEmpty(), "Removing the executable recipe clears the scope finding.");
    }

    @Test
    public void strategyComparesEachTransportOwnerOracleAndLimitInsteadOfCountingNames() {
        String valid = strategy();
        String row = "| Playwright | [Provider](provider.java) | Observe page response | Local page only |\n";
        String absent = valid.replace(row, "") + "\nPlaywright is mentioned in unrelated prose.\n";
        assertFinding(strategyFindings(absent), "DOC-STRATEGY-LANES", "0 rows for Playwright");
        assertFinding(strategyFindings(valid.replace(row, row + row)), "DOC-STRATEGY-LANES", "2 rows for Playwright");
        for (String invalid : List.of(valid.replace("[Provider](provider.java)", "Provider"),
                valid.replace("Observe page response", ""), valid.replace("Local page only", ""),
                valid.replace("Observe page response |", "Observe page response | Extra |"))) {
            assertFinding(strategyFindings(invalid), "DOC-STRATEGY-LANES", "four columns");
        }
        String wrongSection = valid.replace("<a id=\"test-design-contracts\"></a>", "")
                + "\n<a id=\"test-design-contracts\"></a>\n## Design\n";
        assertFinding(strategyFindings(wrongSection), "DOC-STRATEGY-LANES", "0 rows for API");
        String hidden = valid.replace("<a id=\"test-design-contracts\"></a>",
                "<details><summary>Secondary reference</summary>\n<a id=\"test-design-contracts\"></a>") + "\n</details>";
        assertFinding(strategyFindings(hidden), "DOC-STRATEGY-LANES", "0 rows for API");
        Assert.assertTrue(strategyFindings(valid).isEmpty(), "Restoring the complete comparison clears the findings.");
    }

    private static List<String> strategyFindings(String document) {
        return DocumentationReadabilityRules.validateTestingStrategy(List.of(document.split("\\n", -1)));
    }

    private static String strategy() {
        return "# Testing\n\n```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart LR\nA[Contract] -->|uses| B[Oracle]\n```\n\nArrows show the review sequence.\n\n"
                + "<a id=\"test-design-contracts\"></a>\n## Design contracts\n\n"
                + "| Lane | Design owner | Observable oracle | Proof limit |\n|---|---|---|---|\n"
                + "| API | [Executor](executor.java) | Observe request ordering | Local fixture only |\n"
                + "| Playwright | [Provider](provider.java) | Observe page response | Local page only |\n"
                + "| Selenium | [Driver](driver.java) | Observe driver response | Selected driver only |\n";
    }

    @Test
    public void denseDecisionProseFailsAcrossWrapsAndARealListRepairClearsIt() {
        String prose = "Select local checks. Inspect the outcomes. Preserve the evidence. Explain the limits.";
        List<String> flat = validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + prose);
        List<String> wrapped = validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + prose.replace(". ", ".\n"));
        assertFinding(flat, "DOC-PROSE-DENSE", ":3 ");
        Assert.assertEquals(wrapped, flat, "Physical wrapping must not change the visible paragraph finding.");
        Assert.assertTrue(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n- Select local checks.\n- Inspect the outcomes.\n- Preserve the evidence.\n- Explain the limits.").isEmpty());
    }

    @Test
    public void aRunOnSentenceCannotEvadeTheBoundByDroppingPunctuationOrAddingWraps() {
        String runOn = "word ".repeat(46).strip();
        assertFinding(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + runOn), "DOC-PROSE-SENTENCE", "46 visible words");
        assertFinding(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + runOn.replace(" ", "\n")), "DOC-PROSE-SENTENCE", ":3 ");
        Assert.assertTrue(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + "word ".repeat(45).strip()).isEmpty());
    }

    @Test
    public void theParagraphWordBoundAndItsExactBoundaryAreIndependentOfSentenceCount() {
        String boundary = sentence(33) + " " + sentence(33) + " " + sentence(34);
        Assert.assertTrue(validate("docs/testing/execution/Testing_Commands.md", "# Commands\n\n" + boundary).isEmpty());
        assertFinding(validate("docs/testing/execution/Testing_Commands.md", "# Commands\n\n" + boundary + " extra"), "DOC-PROSE-DENSE", "101 visible words");
        Assert.assertTrue(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n- " + sentence(33) + "\n- " + sentence(33) + "\n- " + sentence(35)).isEmpty());
    }

    @Test
    public void theStrategyAndDetailedReferencesHaveDifferentReaderTasksButBothKeepWordBounds() {
        String conciseContract = "Select local checks. Inspect the outcomes. Preserve the evidence. Explain the limits.";
        assertFinding(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + conciseContract), "DOC-PROSE-DENSE", "testing strategy");
        assertFinding(validate("atf-core/README.md", "# Reference\n\n" + conciseContract), "DOC-PROSE-DENSE", "README orientation");
        for (String reference : List.of("docs/testing/execution/Testing_Commands.md", "docs/architecture/Architecture.md")) {
            Assert.assertTrue(validate(reference, "# Reference\n\n" + conciseContract).isEmpty());
            assertFinding(validate(reference, "# Reference\n\n" + sentence(34) + " " + sentence(34) + " " + sentence(33)), "DOC-PROSE-DENSE", "101 visible words");
        }
    }

    @Test
    public void abbreviationsVersionsLinksAndArbitraryCodeDelimitersRemainTechnicalData() {
        String prose = "Use local fixtures, e.g. the API double, with SDK 1.2.3. "
                + "Dr. Smith compares the U.S. reference, i.e. [the owner](https://example.test/a.b?q=1.2). "
                + "Inspect ``a ` literal " + "word ".repeat(65) + "`` and https://example.test/guide.v1.";
        Assert.assertTrue(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + prose).isEmpty());
        Assert.assertTrue(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + prose.replace("API double", "API\ndouble")).isEmpty());
    }

    @Test
    public void historicalIssueProseIsPreservedWhileItsRunnableCommandStillNeedsDisclosure() {
        String prose = "Observed one result. Investigated another result. Preserved the original evidence. Explained the pending scope.";
        Assert.assertTrue(validate("docs/feedback/Specific_Review.md", "# Review\n\n" + prose).isEmpty());
        String denseEvidence = sentence(34) + " " + sentence(34) + " " + sentence(33);
        Assert.assertTrue(validate("docs/feedback/Specific_Review.md", "# Review\n\n" + denseEvidence).isEmpty());
        assertFinding(validate("docs/feedback/README.md", "# Feedback\n\n" + denseEvidence), "DOC-PROSE-DENSE", ":3 ");
        assertFinding(validate("docs/feedback/Specific_Review.md", "# Review\n\n```powershell\nmvn test\n```"), "DOC-COMMAND-DISCLOSURE", ":4 ");
    }

    @DataProvider(name = "invalidCommandDisclosures")
    public Object[][] invalidCommandDisclosures() {
        return new Object[][] {
                {"", ""},
                {"<details open><summary>Run local checks</summary>\n", "\n</details>"},
                {"<details OPEN='false'><summary>Run local checks</summary>\n", "\n</details>"},
                {"<details open=\"\"><summary>Run local checks</summary>\n", "\n</details>"},
                {"<details open=true><summary>Run local checks</summary>\n", "\n</details>"},
                {"<details>\n", "\n</details>"},
                {"<details><summary></summary>\n", "\n</details>"},
                {"<details><summary>More details</summary>\n", "\n</details>"},
                {"<details>\n", "\n<summary>Run local checks</summary></details>"}
        };
    }

    @Test(dataProvider = "invalidCommandDisclosures")
    public void runnableMavenCommandsRejectOpenOrUnnamedDisclosureAndAcceptTheRealRepair(String before, String after) {
        String command = "```powershell\nmvn -B -ntp test\n```";
        List<String> findings = validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + before + command + after);
        assertFinding(findings, "DOC-COMMAND-DISCLOSURE", "descriptive summary");
        String repaired = "# Testing\n\nSelect the proof boundary first.\n\n<details>\n<summary>Run local checks</summary>\n\n" + command + "\n\n</details>";
        Assert.assertTrue(validate("docs/testing/ATF_TestingStrategy.md", repaired).isEmpty());
    }

    @DataProvider(name = "shellCommandForms")
    public Object[][] shellCommandForms() {
        return new Object[][] {
                {"powershell", "mvn test"}, {"pwsh", "& .\\mvnw.cmd test"},
                {"bash", "./mvnw test"}, {"console", "$ mvn -B test"},
                {"cmd", "mvn.cmd test"}, {"shell", "mvnw test"}
        };
    }

    @Test(dataProvider = "shellCommandForms")
    public void disclosureChecksTheActualRunnableShellCommand(String language, String command) {
        assertFinding(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n```" + language + "\n" + command + "\n```"), "DOC-COMMAND-DISCLOSURE", ":4 ");
    }

    @Test
    public void fencedOrCommentedFakeTagsCannotHideTheActualCommand() {
        assertFinding(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n```powershell\n<details><summary>Run local checks</summary>\nmvn test\n</details>\n```"), "DOC-COMMAND-DISCLOSURE", ":5 ");
        assertFinding(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n<!-- <details><summary>Run local checks</summary> -->|uses|\n```powershell\nmvn test\n```"), "DOC-COMMAND-DISCLOSURE", ":5 ");
    }

    @Test
    public void literalExamplesInlineRechecksAndNonMavenShellCommandsStayVisible() {
        String document = "# Testing\n\nRecheck with `mvn -B -ntp test`; `<!--` is a literal marker.\n\n"
                + "````text\n```powershell\nmvn test\n```\n<details open>\n````\n\n"
                + "~~~java\nString command = \"mvn test\";\n~~~\n\n"
                + "```powershell\nWrite-Output 'mvn test'\nnode --test tools/example.test.mjs\n```";
        Assert.assertTrue(validate("docs/testing/ATF_TestingStrategy.md", document).isEmpty());
    }

    @Test
    public void urlAndQuotationPunctuationStillSeparateVisibleDecisions() {
        String prose = "Inspect https://example.test/one. Compare https://example.test/two. "
                + "Record \"the observed result.\" Preserve https://example.test/three.";
        assertFinding(validate("docs/testing/ATF_TestingStrategy.md", "# Testing\n\n" + prose), "DOC-PROSE-DENSE", "4 sentences");
    }

    @Test
    public void openDetailsCannotHideVisibleDenseProseFromTheGuideGuard() {
        String paragraph = sentence(34) + " " + sentence(34) + " " + sentence(33);
        String document = "# Guide\n\n<details open><summary>Visible review context</summary>\n\n" + paragraph + "\n\n</details>";
        assertFinding(validate("docs/architecture/Architecture.md", document), "DOC-PROSE-DENSE", "101 visible words");
        Assert.assertTrue(validate("docs/architecture/Architecture.md", document.replace("<details open>", "<details>")).isEmpty());
    }

    @Test
    public void closedDisclosuresAllowMultilineSummariesAndUnrelatedAttributeValues() {
        String document = "# Testing\n\n<details data-note=\"the word open is data\">\n<summary>\nRun native API checks\n</summary>\n\n"
                + "```powershell\nmvn -B -ntp test\n```\n\n"
                + "This rationale has several independent sentences. It preserves diagnostic context. "
                + "Its details explain an exception. It remains secondary to the visible proof boundary.\n\n</details>";
        Assert.assertTrue(validate("docs/testing/ATF_TestingStrategy.md", document).isEmpty());
    }

    @Test
    public void aNestedCommandUsesItsOwnDisclosureBoundary() {
        String command = "```powershell\nmvn test\n```";
        String document = "# Testing\n\n<details open><summary>Broader review context</summary>\n"
                + "<details><summary>Run local checks</summary>\n" + command + "\n</details>\n</details>";
        Assert.assertTrue(validate("docs/testing/ATF_TestingStrategy.md", document).isEmpty());
        String unlabelledInner = document.replace("<details><summary>Run local checks</summary>", "<details>");
        assertFinding(validate("docs/testing/ATF_TestingStrategy.md", unlabelledInner), "DOC-COMMAND-DISCLOSURE", "descriptive summary");
    }

    private static String sentence(int words) { return "word ".repeat(words).strip() + "."; }

    private static List<String> validate(String relative, String document) {
        return DocumentationReadabilityRules.validate(SAMPLE_ROOT, SAMPLE_ROOT.resolve(relative), List.of(document.split("\\n", -1)));
    }

    private static void assertFinding(List<String> findings, String code, String detail) {
        Assert.assertTrue(findings.stream().anyMatch(finding -> GovernanceFiles.matchesFinding(finding, code)
                && finding.contains(detail)), "Expected " + code + " with " + detail + "; observed " + findings);
    }
}
