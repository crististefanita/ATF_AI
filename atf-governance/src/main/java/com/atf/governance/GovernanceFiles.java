package com.atf.governance;

import com.atf.governance.source.JavaSourceScanner;
import com.atf.governance.source.JavaTypeReferences;
import org.w3c.dom.Element;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.FileVisitResult;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.function.Consumer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Filesystem and secure POM primitives shared by the governance validators. */
public final class GovernanceFiles {
    public static final String TESTING_STRATEGY = "docs/testing/ATF_TestingStrategy.md";
    public static final List<String> MODULES = List.of(
            "atf-core", "atf-api", "atf-playwright", "atf-selenium", "atf-reporting", "atf-governance", "atf-tests");
    private static final Set<String> EXCLUDED = Set.of(
            ".git", ".idea", ".tmp", "target", "allure-results", ".codex-artifacts");
    private static final Set<String> PORTABLE_TEXT_SUFFIXES = Set.of(
            ".java", ".md", ".html", ".xml", ".properties", ".yml", ".yaml", ".json", ".txt", ".csv",
            ".svg", ".js", ".cjs", ".mjs", ".css", ".sh", ".cmd", ".bat", ".ps1", ".config", ".toml", ".ini");
    private static final Pattern EXTERNAL_URL = Pattern.compile("(?i)https?://[^\\s<>\"'`]+");
    // Bounded filesystem forms: API routes and dynamically resolved runtime roots are not local author paths.
    private static final Pattern MACHINE_PATH = Pattern.compile(
            "(?i)(?<![a-z0-9])[a-z]:[\\\\/]"
                    + "|\\bfile:[/]"
                    + "|(?<![\\\\/])\\\\\\\\[a-z0-9_.-]+\\\\[a-z0-9_$.-]+"
                    + "|(?<!xpath=)(?<![:/])//[a-z0-9_.-]+/[a-z0-9_$.-]+"
                    + "|(?<![a-z0-9_:/])/(?:home|Users)/[^\\s/<>\"'`]+"
                    + "|(?<![a-z0-9_:/])/root(?:[/]|(?=[\\s<>\"'`]|$))");

    private GovernanceFiles() { }

    public static Path root() {
        Path current = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isRegularFile(current.resolve("pom.xml"))
                    && Files.isDirectory(current.resolve("atf-core"))
                    && Files.isDirectory(current.resolve("atf-tests"))) return current;
            current = current.getParent();
        }
        throw new IllegalStateException("Cannot locate the seven-module ATF reactor from user.dir");
    }

    public static List<Path> files(Path root, String suffix) throws IOException {
        return files(root, suffix, directory -> { });
    }

    /** The observer exposes visited directory boundaries for deterministic traversal controls. */
    public static List<Path> files(Path root, String suffix, Consumer<Path> directoryObserver) throws IOException {
        if (!Files.exists(root)) return List.of();
        Path canonicalRoot = root.toRealPath();
        List<Path> selected = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) {
                directoryObserver.accept(directory);
                return included(root, directory) ? FileVisitResult.CONTINUE : FileVisitResult.SKIP_SUBTREE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                if (!included(root, file) || !file.toString().endsWith(suffix) || !Files.isRegularFile(file)) {
                    return FileVisitResult.CONTINUE;
                }
                try {
                    if (file.toRealPath().startsWith(canonicalRoot)) selected.add(file);
                } catch (IOException error) {
                    throw new IllegalStateException("Unreadable source: " + file, error);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException failure) throws IOException {
                if (included(root, file)) throw failure;
                return FileVisitResult.CONTINUE;
            }
        });
        return selected.stream().sorted().collect(Collectors.toList());
    }

    /** Project text remains relocatable, including code fences and historical feedback receipts. */
    public static List<String> validatePortablePaths(Path root) throws IOException {
        List<String> violations = new ArrayList<>();
        for (Path file : files(root, "")) {
            String relative = relative(root, file);
            String name = file.getFileName().toString();
            boolean maintainedText = PORTABLE_TEXT_SUFFIXES.stream().anyMatch(name::endsWith)
                    || Set.of(".gitignore", ".gitattributes", "Dockerfile").contains(name)
                    || relative.contains("/META-INF/services/");
            if (!maintainedText) continue;
            String source = Files.readString(file);
            boolean machinePath;
            if (name.endsWith(".java")) {
                machinePath = containsMachinePath(JavaSourceScanner.commentsOnly(source));
                // Most files need no additional compiler parse; decode only possible literal matches.
                String literals = JavaSourceScanner.literalsOnly(source);
                String collapsedEscapes = literals.replace("\\\\", "\\");
                String possibleValues = collapsedEscapes.replaceAll("\\\\[nrtfb]", " ");
                if (!machinePath && (MACHINE_PATH.matcher(literals).find()
                        || MACHINE_PATH.matcher(collapsedEscapes).find()
                        || MACHINE_PATH.matcher(possibleValues).find())) {
                    machinePath = JavaTypeReferences.stringLiterals(source).stream().anyMatch(GovernanceFiles::containsMachinePath);
                }
            } else machinePath = containsMachinePath(source);
            if (machinePath) violations.add(relative + ": PATH-PORTABILITY use a project-relative path or an explicit configurable root placeholder");
        }
        return violations;
    }

    private static boolean containsMachinePath(String source) {
        return MACHINE_PATH.matcher(EXTERNAL_URL.matcher(source).replaceAll(" ")).find();
    }

    /** Output names are not exclusions once they are part of an owned source/resource tree. */
    private static boolean included(Path root, Path file) {
        boolean ownedSource = withinStandardSourceRoot(root.toAbsolutePath().normalize());
        List<String> parts = new ArrayList<>();
        for (Path part : root.relativize(file)) parts.add(part.toString());
        if (!ownedSource && parts.equals(List.of("artifacts", "publication.json"))) return false;
        if (!ownedSource && parts.size() >= 3 && parts.subList(0, 3).equals(List.of("artifacts", "reports", "local"))) return false;
        for (int index = 0; index < parts.size(); index++) {
            String part = parts.get(index);
            if (!ownedSource && EXCLUDED.contains(part)) return false;
            if (!ownedSource && index == 1 && part.equals("runs") && parts.get(0).equals("artifacts")) return false;
            if (!ownedSource && index == 2 && Set.of("runs", "current").contains(part)
                    && parts.get(0).equals("artifacts")
                    && Set.of("reports", "atlas").contains(parts.get(1))) return false;
            if (index >= 2 && parts.get(index - 2).equals("src")
                    && Set.of("main", "test").contains(parts.get(index - 1))
                    && Set.of("java", "resources").contains(part)) ownedSource = true;
        }
        return true;
    }

    private static boolean withinStandardSourceRoot(Path root) {
        for (int index = 2; index < root.getNameCount(); index++) {
            if (root.getName(index - 2).toString().equals("src")
                    && Set.of("main", "test").contains(root.getName(index - 1).toString())
                    && Set.of("java", "resources").contains(root.getName(index).toString())) return true;
        }
        return false;
    }

    public static Element pom(Path path) throws Exception {
        return atf.governance.xml.XmlDocuments.parse(path, atf.governance.xml.XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
    }

    public static List<Element> children(Element parent, String name) {
        return atf.governance.xml.XmlDocuments.children(parent, name);
    }

    public static Element child(Element parent, String name) {
        return atf.governance.xml.XmlDocuments.child(parent, name);
    }

    public static String text(Element parent, String name, String fallback) {
        return atf.governance.xml.XmlDocuments.text(parent, name, fallback);
    }

    public static String relative(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    public static String problems(List<String> violations) {
        if (violations.isEmpty()) return "No governance findings supplied.";
        StringBuilder message = new StringBuilder("Governance failed with ")
                .append(violations.size()).append(" finding(s).\n");
        Set<String> selections = new LinkedHashSet<>();
        for (int index = 0; index < violations.size(); index++) {
            String finding = violations.get(index);
            DiagnosticHelp help = DIAGNOSTIC_HELP.get(findingCode(finding));
            message.append('\n').append(index + 1).append(") Observed: ").append(finding).append('\n');
            if (help == null) {
                message.append("   Failure meaning: Unclassified finding; no rule-specific cause is inferred.\n")
                        .append("   Repair hint: Inspect the emitting validator and preserve its evidence before choosing a correction.\n")
                        .append("   Owner: docs/governance/guides/Failure_Diagnostics.md#unknown-findings\n");
            } else {
                message.append("   Failure meaning: ").append(help.meaning).append('\n')
                        .append("   Repair hint: ").append(help.repair).append('\n')
                        .append("   Owner: ").append(help.owner).append('\n');
                selections.add(help.selection);
            }
        }
        message.append("\nRecheck from an isolated reactor root; keep the original failure evidence.\n");
        for (String selection : selections) {
            message.append("  mvn -B -ntp -pl atf-governance -am \"-Dtest=").append(selection)
                    .append("\" \"-Dsurefire.failIfNoSpecifiedTests=false\" test\n");
        }
        message.append("For paired documentation edits, repeat with the explicit peer input described in docs/governance/Readme_Editions.md.\n")
                .append("A suggested correction is not an observed root cause or a passing verification.");
        return message.toString();
    }

    private static final Pattern LEADING_FINDING_CODE = Pattern.compile("^([A-Z][A-Z0-9]*(?:-[A-Z0-9]+)*)(?=\\s|$)");
    private static final Pattern LOCATED_FINDING_CODE = Pattern.compile("^.+?:(?:\\d+:?)?\\s+([A-Z][A-Z0-9]*(?:-[A-Z0-9]+)*)(?=\\s|$)");
    private static final Map<String, DiagnosticHelp> DIAGNOSTIC_HELP = diagnosticHelp();

    public static String findingCode(String finding) {
        Matcher leading = LEADING_FINDING_CODE.matcher(finding);
        if (leading.find()) return leading.group(1);
        Matcher located = LOCATED_FINDING_CODE.matcher(finding);
        return located.find() ? located.group(1) : "";
    }

    public static boolean matchesFinding(String finding, String expected) {
        String code = findingCode(expected);
        if (code.isEmpty()) throw new IllegalArgumentException("A finding expectation must name an emitted rule code");
        return code.equals(findingCode(finding)) && finding.contains(expected);
    }

    public static boolean hasDiagnosticHelp(String finding) {
        return DIAGNOSTIC_HELP.containsKey(findingCode(finding));
    }

    public static Set<String> diagnosticCodes() {
        return DIAGNOSTIC_HELP.keySet();
    }

    private static Map<String, DiagnosticHelp> diagnosticHelp() {
        Map<String, DiagnosticHelp> result = new LinkedHashMap<>();
        String architecture = "FrameworkArchitectureGovernanceTest";
        String documentation = String.join(",", "DocumentationGovernanceTest",
                "DocumentationRootGovernanceTest", "DocumentationEditionGovernanceTest",
                "LivingPrinciplesGovernanceTest", "DocumentationStructureGovernanceTest",
                "FeedbackGovernanceTest", "DocumentationPublicationGovernanceTest");
        String modulePresentation = documentation + ",DocumentationReadabilityRulesTest";
        String policy = "docs/governance/Code_And_Documentation_Policy.md";
        help(result, "DOC-GUIDE-SCOPE DOC-FEEDBACK-SCOPE",
                "A maintained project guide contains a foreign-framework ranking, or pending feedback retains a completed review.",
                "Keep this project's current roles and contracts in guides. Keep reproducible gaps and closure criteria in feedback. Preserve completed reviews and comparisons as captured artifacts with their original source identity; update incoming owner links, then recheck the actual repair in both editions.",
                "docs/quality/Review_Evidence.md#ownership", "FeedbackGovernanceTest");
        help(result, "DOC-REVIEW-ARCHIVE",
                "The captured review archive differs from its manifest or loses a declared original payload.",
                "Restore the original ZIP and declared per-entry digests; preserve source revision, language and source path. Do not edit or translate captured review bytes to satisfy a current guide. Recheck container and payload identities independently; preserved narratives do not certify their historical test assertions.",
                "docs/quality/Review_Evidence.md#verification", "FeedbackGovernanceTest");
        String structure = "docs/architecture/Architecture.md";
        help(result, "DIRECTORY-FILE-LIMIT",
                "An authored documentation or verification directory exceeds eight direct files, including helpers and READMEs.",
                "Group by an actual responsibility, update imports, suites and relative links, and preserve the executable inventory. Count files, not nested types or descendant directories; generated output is outside the source inventory.",
                policy + "#directory-file-budget", "DirectoryLayoutGovernanceTest");
        help(result, "DOC-DIRECTORY-SIZE DOC-DIRECTORY-INDEX",
                "An owned documentation group exceeds eight entries or has no navigation index.",
                "Group documents by responsibility. Count the README and every immediate child group, and route readers through the index.",
                policy + "#directory-file-budget", "DirectoryLayoutGovernanceTest");
        help(result, "DOC-README-FEEDBACK",
                "The root project story has no visible direct feedback route.",
                "Link the maintained feedback index in the visible maintenance section. Keep its change-to-evidence loop and route details to their current owners.",
                policy + "#root-project-story", "DocumentationRootGovernanceTest");
        help(result, "SUITE-DISABLED",
                "A maintained TestNG source annotation can suppress an existing regression.",
                "Remove enabled indirection or disabling from the reported maintained annotation; omit enabled or use literal true. Preserve reviewed manual fixtures and run the selected owner.",
                policy + "#existing-test-quality", architecture);
        help(result, "TEST-METHOD-INVENTORY TEST-METHOD-SOURCE TEST-METHOD-REMOVED TEST-METHOD-UNREGISTERED",
                "The reviewed executable TestNG method inventory is missing, malformed or differs from current test source.",
                "Inspect each reported signature and source path. Confirm the deletion was intentional and preserves the required proof; then update the sorted inventory and its pinned digest with the owning test change. Additions also require an explicit inventory update so a later deletion cannot pass unnoticed.",
                policy + "#existing-test-quality", architecture);
        help(result, "DOC-PROSE-DENSE DOC-PROSE-SENTENCE",
                "Visible orientation prose combines too many decisions or observations in one reading unit.",
                "Separate decisions into short paragraphs; use bullets for parallel checks, a table for alternatives, or a diagram with an adjacent legend for a real flow. Preserve prerequisites and proof limits; changing line wrapping does not repair density.",
                policy + "#reader-oriented-guides", "DocumentationReadabilityRulesTest");
        help(result, "DOC-PROSE-RUN",
                "Consecutive visible paragraphs bury the next reader decision.",
                "Group the reported passage by purpose. Add a meaningful subheading, short comparison table, decision list or labelled diagram. Keep prerequisites and proof limits visible; extra blank lines or comments do not fix the finding.",
                policy + "#reader-oriented-guides", "DocumentationReadabilityRulesTest");
        help(result, "DOC-EDITION-DISCLOSURE",
                "A disclosure hides a main section of the documentation edition guide.",
                "Keep main section headings and their reading context visible. Put only a named recipe, legend or supporting detail in its own closed disclosure.",
                "docs/governance/Readme_Editions.md#ownership-and-scope", "DocumentationReadabilityRulesTest");
        help(result, "DOC-COMMAND-DISCLOSURE",
                "A runnable Maven example is exposed or its disclosure opens by default without useful orientation.",
                "Keep essential strategy visible and place the shell command in balanced details without an open attribute. Give its summary the actual selection or purpose; retain prerequisites and expected proof outside it.",
                policy + "#reader-oriented-guides", "DocumentationReadabilityRulesTest");
        help(result, "DOC-STRATEGY-FLOW DOC-STRATEGY-LANES",
                "The testing strategy loses horizontal flow or a comparable API, Playwright or Selenium proof boundary.",
                "Use compact flowchart LR maps with an adjacent legend. Under test-design-contracts restore one four-column row per lane: linked design owner, observable oracle and proof limit. Move setup details to Testing_Commands.md; inspect the actual suite and assertion before writing the claim.",
                policy + "#reader-oriented-guides", "DocumentationReadabilityRulesTest");
        help(result, "DOC-DIAGRAM-ORIENTATION DOC-DIAGRAM-DISCLOSURE DOC-DIAGRAM-EDGE DOC-DIAGRAM-STYLE",
                "A maintained diagram loses the agreed horizontal reading or its immediately adjacent explained legend.",
                "Reduce the diagram to one question and use a compact LR flow. Put one balanced details block immediately after the fence, without open, with a descriptive Legend summary and the arrow meaning, actors and omitted detail. Keep sequence/state/class semantics and verify rendered geometry; a short source label is not visual proof.",
                policy + "#reader-orientation-and-diagrams", "DocumentationReadabilityRulesTest");
        help(result, "DOC-DIAGRAM-REFERENCES",
                "A diagram lost its visible owner links or their adjacent disclosure.",
                "Restore one closed References panel immediately after the legend. Link the owners or evidence in ordinary Markdown.",
                policy + "#reader-orientation-and-diagrams", "DocumentationReadabilityRulesTest");
        help(result, "DOC-POLICY-FLOW",
                "A policy section lost its visible review flow, decision path or local source references.",
                "Restore the horizontal graph in its owning section, including the decision and feedback loop. Keep the adjacent legend and source links in separate closed disclosures.",
                policy + "#reader-orientation-and-diagrams", "DocumentationReadabilityRulesTest");
        help(result, "DOC-GUIDE-PORTABLE-EXITS",
                "The portable guide hides or misstates the boundary between a completed review and an incomplete inspection.",
                "Restore the visible exit table with 0 for NO_CANDIDATES, 1 for REVIEW_REQUIRED and 2 for INCOMPLETE or rejected inputs.",
                "docs/governance/guides/Portable_Review_Adoption.md#portable-review-execution",
                "DocumentationReadabilityRulesTest,ProjectGovernanceTest");
        help(result, "DOC-GUIDE-RECIPE",
                "An executable command or shell setup interrupts the default reading path.",
                "Restore a closed details block with a summary naming the action. Keep its prerequisites and expected evidence visible.",
                "docs/governance/guides/Documentation_Contracts.md#execution-recipes-and-retained-scope",
                "DocumentationReadabilityRulesTest");
        help(result, "DOC-GUIDE-DISCLOSURE DOC-GUIDE-FLOW DOC-GUIDE-LEGEND-BRIEF DOC-POLICY-ROUTES",
                "A decision, source relationship or supporting route is difficult to find in the owning guide.",
                "Restore the open section and diagram. Check arrow roles against code and POMs. Keep 2–4 short legend bullets and route detailed rules to the topical owners.",
                "docs/governance/guides/Documentation_Contracts.md#reader-orientation-and-diagrams", documentation);
        help(result, "DOC-README-LEGEND-BRIEF",
                "A root or module README legend exceeds its reading budget.",
                "Keep two to four direct bullets, each with three to twenty-five visible words. Explain relationships and proof limits; link detailed source ownership from its guide.",
                policy + "#module-diagram-rendering", "DocumentationReadabilityRulesTest");
        help(result, "DOC-DIAGRAM-LEGEND-BULLETS",
                "A diagram legend uses dense prose, a token list or literal examples instead of a scannable explanation.",
                "Keep the adjacent legend closed. Write at least two unordered bullets of 3–45 visible words each: explain arrows and the actual owner or proof limit. Preserve meaning, links and both editions; wrapped continuation lines are allowed. Review the rendered explanation against its diagram and source; item counts cannot certify meaning.",
                policy + "#reader-orientation-and-diagrams", "DocumentationReadabilityRulesTest");
        help(result, "DOC-STRATEGY-SCOPE",
                "The strategy mixes proof selection with an executable Maven recipe.",
                "Move executable Maven recipes to Testing_Commands.md and link their purpose from the strategy. Keep boundary selection, observable oracles and proof limits visible; a literal example or comment is not an executable recipe. Recheck the rejected recipe and repaired source.",
                policy + "#reader-oriented-guides", "DocumentationReadabilityRulesTest");
        help(result, "DOC-OWNER-LOCATION",
                "An execution or practices guide still uses a retired documentation path.",
                "Keep one document at its maintained owner. Move work and commands to docs/testing/execution or practices to docs/governance/guides/practices, then repair incoming links.",
                "docs/README.md", "DocumentationStructureGovernanceTest");
        help(result, "DOC-STRATEGY-LOCATION",
                "The canonical testing strategy is missing, remains only at the legacy route or has a duplicate root copy.",
                "Restore the strategy at docs/testing/ATF_TestingStrategy.md and remove the legacy docs/Testing.md copy after reconciling content and links. Keep execution recipes in Testing_Commands.md and test design in Test_Design_Best_Practices.md. Recheck missing, legacy-only and duplicate owners.",
                policy + "#reader-oriented-guides", "DocumentationStructureGovernanceTest");
        help(result, "DOC-LIVING-LEGENDS",
                "The static Living companion loses a source diagram or its schematic collapsed legend.",
                "Regenerate the HTML from reviewed Markdown. Preserve one SVG figure per diagram and the adjacent closed details/summary/ul/li structure; use concise meaningful bullets. Check source metadata, principle projection and actual rendering in both editions; structural correspondence alone cannot certify visual or semantic quality.",
                "docs/Living_Architecture_UI_API_doc_v1_0.md#living-refresh", "LivingPrinciplesGovernanceTest");
        help(result, "RETIRED-REPORTING",
                "A dependency restores a reporting backend outside the maintained Extent scope.",
                "Remove the retired SDK from direct, profile and managed dependencies. Keep reporting.engine=extent and the Extent aggregate selection; recheck dependency and executable-source ownership. Historical evidence remains historical.",
                policy + "#reporting-scope", architecture);
        help(result, "DOC-EDITION-LANGUAGE DOC-EDITION-UNTRANSLATED",
                "A Romanian documentation edition lacks a supported Romanian signal or retains meaningful unchanged English prose.",
                "Retrieve the canonical policy and read the complete EN/RO pair; translate the whole passage while preserving commands, facts, conditions and legends. Recheck with the explicit peer and record full-text review; a marker alone is not semantic proof.",
                "docs/governance/Readme_Editions.md#whole-document-review", documentation);
        help(result, "DOC-TRANSLATION-REVIEW DOC-TRANSLATION-STALE",
                "The full-document bilingual review declaration is missing, incomplete or bound to different content.",
                "Review the complete source and translation using the documented retrieval context, repair meaning and refresh only reviewed EN/RO digests. Keep every maintained document in the shared review inventory; do not stamp an unread file.",
                "docs/governance/Readme_Editions.md#whole-document-review", documentation);
        help(result, "MODULES ARTIFACT PARENT-COORDINATE PARENT-PACKAGING MODULE-COORDINATE MISSING-MODULE",
                "The declared seven-module reactor and its coordinates disagree with the maintained contract.",
                "Restore the existing parent/module declarations and compare the reported expected and observed values; do not add a module to silence the guard.",
                structure + "#module-ownership", architecture);
        help(result, "DEPENDENCY-COORDINATE DEPENDENCY-CYCLE DEPENDENCY-DIRECTION DUPLICATE-DEPENDENCY INHERITED-DEPENDENCIES",
                "Dependency declarations hide ownership, duplicate a dependency or violate the supported direction.",
                "Correct the reported POM/profile at its owning module and preserve test-only consumer dependencies; inspect the cycle before moving code.",
                structure + "#module-ownership", architecture);
        help(result, "CORE-SDK SDK-OWNERSHIP IMPORT-OWNERSHIP SIMPLE-TYPE-OWNERSHIP SHARED-GOVERNANCE",
                "A concrete SDK or source reference crosses its module boundary.",
                "Move the vendor conversion/reference to its existing adapter or use the neutral Core contract; inspect the reported type and dependency together.",
                structure + "#provider-composition", architecture);
        help(result, "IMPORT-WILDCARD DUPLICATE-IMPORT",
                "Imports obscure the concrete dependencies or repeat an existing declaration.",
                "Name the used Java types/static members explicitly and remove duplicates; compile the affected owner without changing implementation behavior.",
                policy + "#explicit-imports-and-visible-dependencies", architecture);
        help(result, "PACKAGE PACKAGE-OWNER PACKAGE-PATH DUPLICATE-TYPE SOURCE-ROOTS ROOT-SOURCES TESTS-ANNOTATION TESTS-HELPER TESTS-MAIN TEST-PRODUCT-LEAK TEST-RESOURCE-LEAK",
                "A source, resource or type is outside its declared owner or appears more than once.",
                "Reconcile the package, source root and owner. Keep library verification and private fixtures in test; keep application helpers and reusable governance rules in main. Package product data from atf-tests/src/main/resources and retain suites/inventories as test resources.",
                structure + "#module-ownership", architecture);
        help(result, "SERVICE SERVICE-OWNER SPI-OWNER",
                "A provider descriptor or implementation belongs to the wrong library or cannot satisfy its neutral SPI.",
                "Inspect the owning adapter, public provider type and matching META-INF/services descriptor together; keep Core independent of concrete providers.",
                structure + "#provider-composition", architecture);
        help(result, "RETIRED-GENERATION",
                "Retired infrastructure has re-entered the maintained framework surface.",
                "Remove the unsupported reference from the current owner; preserve historical material only on the archive branch.",
                policy + "#ownership-and-change-scope", architecture);
        help(result, "EXECUTION-CONSOLE EXECUTION-PAUSE EXECUTION-INTERRUPT EXECUTION-OWNER-STALE INTERRUPT-RESTORE",
                "Execution bypasses its diagnostic/wait owner or loses the caller's interrupt state.",
                "Use the existing ConsoleLogger or wait owner, preserve bounded waits and current-thread interruption, and reconcile stale exact ownership entries.",
                policy + "#visibility-and-execution", architecture);
        help(result, "PATH-PORTABILITY",
                "Maintained content embeds a machine-specific author path.",
                "Replace the authored path with a correct project-relative reference or a declared caller-supplied root; preserve runtime-resolved paths and exact negative fixture data.",
                policy + "#portable-paths-and-executable-facts", architecture);
        help(result, "SUITE-MISSING SUITE-EMPTY SUITE-UNDECLARED SUITE-XML SUITE-FILTER SUITE-DUPLICATE SUITE-OWNER SUITE-CLASS",
                "A maintained selection is absent, malformed, filtered or points to an invalid class.",
                "Inspect the reported suite XML and existing class; restore explicit supported wiring and retain separate opt-in application selections.",
                "docs/testing/ATF_TestingStrategy.md", architecture);
        help(result, "SUITE-INVOCATIONS",
                "A selected source test can be suppressed or its execution count is not explicit.",
                "Repair the owned test annotation: omit enabled or use true, and omit invocationCount or use a positive integer literal. Preserve the method, assertions and maintained selection; parse-only governance does not resolve constants.",
                policy + "#existing-test-quality", architecture);
        help(result, "SUITE-EXEMPTION-STALE SUITE-OPT-IN SUITE-OMISSION SUITE-GOVERNANCE SUITE-AGGREGATE SUITE-SOURCE",
                "The existing verification inventory and maintained selections disagree.",
                "Restore the affected existing regression to its owned selection or reconcile a reviewed exclusion; keep governance in the local gate and aggregate inventory aligned.",
                policy + "#existing-test-quality", architecture);
        help(result, "PACKAGE-NAMING",
                "An owned Java package still contains an ai or core segment.",
                "Rename the exact segment and move its source path together; update imports, reflective names, service descriptors and the owned suite. Preserve historical captured subjects and recompile consumers.",
                "docs/testing/Module_Test_Ownership.md#java-package-migration", architecture);
        help(result, "TEST-CLASS-OWNER",
                "An existing executable test moved away from its reviewed module or its owner declaration is missing or changed.",
                "Inspect the exact class and intended library/application boundary. Restore its reviewed owner and suite, or review the deliberate move and owner inventory/digest together; never repin to hide a missing test.",
                "docs/testing/Module_Test_Ownership.md#responsibilities", architecture);
        help(result, "TEST-INVOCATION-CLEANUP TEST-LIFECYCLE-READABILITY",
                "The scoped action contract loses per-invocation fixture release or repeats cleanup inside its test bodies.",
                "Own the audit fixture with BeforeMethod and AfterMethod(alwaysRun=true), and keep a real close call in teardown. AfterTest runs at the XML test scope and does not replace invocation cleanup. Keep test bodies focused on input, action and validation; resource mechanics and necessary try/finally remain in owned fixture helpers. Recheck the negative and repaired source plus actual fixture failure/idempotence cases.",
                "docs/governance/guides/practices/Test_Design_Best_Practices.md#invocation-lifecycle", architecture);
        help(result, "APPLICATION-TEST-SUBJECT",
                "An annotated application test uses only framework types and has no resolved application-owned subject.",
                "Move neutral behavior to Core, one-provider browser contracts to that adapter and installed-provider/source comparisons to governance. Keep real product models, pages, services and their tests in atf-tests. Unused imports, examples or a renamed package do not establish ownership; do not add a dummy product reference to silence the guard. Review the actual assertions, update owned suites and preserve the invocation mapping before rechecking the repaired case.",
                "docs/testing/Module_Test_Ownership.md#application-test-subjects", architecture);
        help(result, "APPLICATION-VALIDATION-LAYER",
                "An application test mixes scenario orchestration with low-level acceptance assertions.",
                "Move the exact expected/observed, schema, HTTP status and rejection oracles into com.api.support.user.validation or com.ui.support.validation helpers in atf-tests/main. Keep the original conditions, cause identity, budgets and negative examples; do not replace assertions with an empty wrapper or catch-and-ignore. Tests call named validations. Temporary audit bindings must return before result listeners run. Recheck the counterexample and repaired source, then rerun the affected native cases.",
                "docs/governance/guides/practices/Test_Design_Best_Practices.md#application-validation-layer", architecture);
        help(result, "TESTS-NAMESPACE",
                "The application module has a third package family or contains a misplaced framework check.",
                "Keep application sources below com.api or com.ui. Place annotated cases under tests, business helpers under support and justified provider integration under ui.tests.integration. Move library-only checks to their module; review exact identity/owner migrations and preserve historical evidence.",
                "atf-tests/README.md#package-map", architecture);
        help(result, "VERIFICATION-NAMESPACE",
                "A private check or fixture is grouped outside its owning library's package family.",
                "Use com.api for API; com.support, neutral com.ui and com.reporting for Core; the exact engine provider namespace for browser adapters; com.reporting for reporting; and com.atf.governance for governance. Keep package-private provider checks collocated. Only the exact metadata-only UiReportSubject may represent UI from reporting. Update imports, suite/reflection identities, reviewed inventories and current source links together; preserve captured history.",
                "docs/testing/Module_Test_Ownership.md#verification-package-map", architecture);
        help(result, "DOC-API-CONFIG",
                "The API settings guide disagrees with declared keys, classpath defaults, admitted values or source ownership.",
                "Inspect ApiConfigKeys, API WaitUtils and Core framework.properties together. Restore exactly one four-column row per supported key, with its live default, admission relation and linked source owner. Recheck invalid/repair component cases and both document editions.",
                "atf-api/README.md#api-settings-and-wait-boundaries", documentation);
        help(result, "TEST-DEPENDENCY-SCOPE",
                "Mockito would enter a production compilation or consumer classpath.",
                "Keep mocks and private fixtures in the owning module's test tree and declare Mockito with test scope. Recompile the module and inspect the actual consumer dependencies and production JAR.",
                "docs/testing/Module_Test_Ownership.md#source-and-artifact-boundaries", architecture);
        help(result, "MODULE-PARENT MODULE-VERSION DEPENDENCY-VERSION",
                "A module or internal artifact can resolve outside the coherent reactor checkpoint.",
                "Use the reactor's com.ai:atf-parent and inherit its version. Align internal dependencies and dependencyManagement in every profile, including the Core tests classifier; rebuild Core/API together and recheck the actual consumer packages.",
                "docs/testing/Module_Test_Ownership.md#coherent-artifact-versions", architecture);
        help(result, "API-DEPENDENCY",
                "A reusable API runtime dependency would pull browser, HTML backend or mock classes into a foreign consumer.",
                "Inspect the owning POM and every profile. Keep browser/reporting integration in its test owner, use test scope for verification-only dependencies, and recheck the actual foreign consumer classpath.",
                "atf-api/README.md#consumer-integration", architecture);
        help(result, "TEST-SUPPORT-DEPENDENCY",
                "Shared verification classes are duplicated or use an unsupported classifier, artifact type or runtime scope.",
                "Declare the Core tests classifier once per dependency context, with type test-jar and test scope. Keep the standard Core artifact as the production dependency; inspect packaged JARs and rerun the owned suites.",
                "docs/testing/Module_Test_Ownership.md#source-and-artifact-boundaries", architecture);
        help(result, "DOC-MISSING DOC-MODULE DOC-OWNER DOC-AGENT-CONTROL DOC-ATLAS-BOUNDARY",
                "A maintained documentation owner is missing or contains material outside its declared purpose.",
                "Restore the reported owner guide and required structure; keep Atlas documentation-only and project rules in the canonical owner documentation.",
                "docs/governance/README.md", documentation);
        help(result, "DOC-LINK DOC-ANCHOR",
                "A documented local route or fragment has no observed target.",
                "Correct the source-relative destination or restore the intended real anchor; verify the incoming route without adding a dummy target.",
                policy + "#portable-paths-and-executable-facts", documentation);
        help(result, "DOC-MERMAID DOC-DIAGRAM DOC-DIAGRAM-LEGEND DOC-README-ARCHITECTURE",
                "Markdown structure or a diagram no longer explains the owned contract in its supported form.",
                "Repair the reported fence/section/disclosure, diagram declaration or adjacent legend, then render the affected diagram and preserve its actual responsibilities.",
                "docs/governance/guides/Failure_Diagnostics.md#documentation-and-rendering", documentation);
        help(result, "DOC-TABLE-FIT",
                "An unbroken visible label or literal can force a Markdown column wider than its role needs.",
                "Link a short label or place the exact path, selector or command below the table. Recheck wrapping after rendering.",
                "docs/governance/guides/Documentation_Contracts.md#reader-orientation-and-diagrams", documentation);
        help(result, "DOC-TABLE-LONG-CELL DOC-TABLE-SHAPE",
                "A normative Markdown table cell is too dense for scanning or a row no longer matches its declared columns.",
                "Keep explanatory cells within 140 visible characters and 22 words, move detail into nearby prose or a linked owner, and recheck the rendered table; align every row with its header.",
                policy + "#reader-orientation-and-diagrams", documentation);
        help(result, "DOC-README-EDITION",
                "The root project guide exposes translated-branch administration instead of reader decisions.",
                "Move translated-branch names and routes to docs/governance/Readme_Editions.md; keep the root guide focused on project purpose, composition and owner routes. Repair both maintained editions without hiding branch references in comments, encoded URLs or examples.",
                policy + "#reader-orientation-and-diagrams", documentation);
        help(result, "DOC-README-ORIENTATION",
                "The root overview is absent, hidden or follows detailed sections.",
                "Place At a glance (Pe scurt in Romanian) as the first visible H2, with the linked module map before the closed technology disclosure; keep examples and comments outside the orientation contract.",
                "README.md#at-a-glance", documentation);
        help(result, "DOC-README-DIAGRAM DOC-README-MODULE-TABLE DOC-README-ROUTE DOC-README-EXAMPLE-PLACEMENT",
                "The root README no longer serves as a compact map to module owners, consumer routes and detailed guides.",
                "Restore the two-column seven-module map and the visible test-to-verdict flow. Link to the architecture guide for dependencies and keep runnable examples in the provider READMEs.",
                "README.md#the-design-in-one-view", documentation);
        help(result, "DOC-TITLE DOC-HEADING DOC-FENCE DOC-FENCE-LANGUAGE DOC-README-DETAILS DOC-README-STYLE DOC-EDITORIAL",
                "Maintained Markdown has invalid structure, presentation markup or unresolved editorial artifacts.",
                "Keep one H1, descend one heading level at a time, label fenced examples, balance details/summary and repair the actual prose or diagram label; literal code remains data. Recheck the affected document and review its rendering and translation meaning.",
                policy + "#reader-orientation-and-diagrams", documentation);
        help(result, "DOC-BUILD-FACT DOC-COMMAND DOC-DEFAULT",
                "Documented execution/configuration differs from the source-owned declaration.",
                "Compare the reported command/default with the actual POM, suite and resource; correct the stale owner instead of changing runtime defaults to fit prose.",
                policy + "#portable-paths-and-executable-facts", documentation);
        help(result, "DOC-TECHNOLOGY-STACK",
                "The root technology overview is missing, too exposed or inconsistent with its active Maven owner and scope.",
                "Keep one closed three-column technology disclosure after the open module map inside At a glance / Pe scurt. Use the bold localized runtime, reporting and verification summary. Restore named technologies and owner routes. Compare library rows with active dependencies; bind optional analyzers to the reviewed quality-audit profile. Preserve optional Extent reporting, test-only Mockito and ArchUnit, and provided Lombok. Identify Node.js as standalone maintenance at its script owners. Keep precise versions in their POM owners and verify the repaired case in both editions.",
                "README.md#technology-stack", documentation);
        help(result, "DOC-README-AT-A-GLANCE",
                "The root README hides, duplicates or misplaces its local orientation, or no longer maps the real module owners.",
                "Keep At a glance / Pe scurt as the first open H2 with the at-a-glance target. Explain purpose and ownership in 8–60 words, then show the single two-column seven-module map with real owner links and responsibilities. Place the closed technology disclosure after it, before the next H2. Comments and fenced examples do not satisfy the contract. Restore the failing case, rerun both editions and inspect the rendered meaning and layout.",
                "README.md#at-a-glance", documentation);
        help(result, "DOC-PACKAGE-DISCLOSURE",
                "Secondary library verification-package guidance is exposed, hidden in an example or no longer reachable through its stable anchor.",
                "Restore one real verification-packages anchor immediately before a closed details block in the owning library/governance README. Keep the existing package owner link and private-fixture boundary. Leave the real verification decision and application API/UI package map visible; inspect both editions after repair.",
                policy + "#verification-package-disclosures", modulePresentation);
        help(result, "DOC-MODULE-ORIENTATION",
                "A module guide lacks visible purpose, result, consumer boundary or an owned verification route.",
                "Restore the concise introduction and first open At a glance section (Pe scurt in Romanian), with stable overview/at-a-glance targets. Put one two-column Decision/Contract table with Result, Consumer boundary and Verify before the technology disclosure. Link the actual owned local suite, preserve incoming routes and inspect both editions after the real repair.",
                policy + "#module-technology-and-boundary-guides", modulePresentation);
        help(result, "DOC-MODULE-DIAGRAM DOC-MODULE-OVERVIEW",
                "A module responsibility map is hidden, too late, too sparse or too dense to orient the reader.",
                "Show the first map openly under At a glance, before detailed owner sections. Use 4–8 explicitly labelled responsibilities, each with at most two nonempty lines of 24 characters. Keep the flow horizontal and explain arrows and exact classes in the adjacent closed legend. Preserve source meaning; inspect EN/RO at 1000 and 1440 desktop widths, including expanded tables and effective label size. Source budgets do not prove rendered geometry or semantic truth.",
                policy + "#module-diagram-rendering", modulePresentation);
        help(result, "DOC-MODULE-TECHNOLOGY",
                "A module guide misstates or hides its direct technologies, verification dependencies or Maven scopes.",
                "Restore one closed three-column disclosure after the module overview. Compare every active direct POM declaration, including the Core tests classifier, with its named role and exact scope; managed, inactive and transitive declarations do not qualify. Correct the actual module/POM route, keep precise versions in Maven and rerun the real negative and repaired fixture in both editions. Review role meaning separately.",
                policy + "#module-technology-and-boundary-guides", documentation);
        help(result, "DOC-README-EXAMPLE DOC-JAVA-COMPILE",
                "A required consumer example is absent or does not compile against the current public API.",
                "Inspect the compiler evidence and repair the example at its README owner; retain a useful consumer assertion and the maintained compile fence.",
                "docs/testing/ATF_TestingStrategy.md", documentation);
        help(result, "DOC-PAIR",
                "The maintained living architecture HTML and Markdown no longer describe the same source contract.",
                "Reconcile both formats, source digest, real headings and local navigation; retain the essential document in both formats without adding executable scripts.",
                "docs/Living_Architecture_UI_API_doc_v1_0.md", documentation);
        help(result, "DOC-EDITION DOC-EDITION-ANCHOR DOC-EDITION-CONTENT DOC-EDITION-INVENTORY DOC-EDITION-PAIR DOC-EDITION-PARITY DOC-EDITION-FACTS",
                "The declared documentation edition or its source/translation identity is inconsistent.",
                "Restore the exact en/ro policy or reconcile the reported pair. Inspect the contract-item EN/RO observations, missing alias targets or protected-item ordinal; preserve node identity/shape, directed edges, rendering directives, fenced/inline code, numeric facts, commands, links and non-document source. Then run the explicit peer check and confirm its peer property in native XML. Review prose meaning separately.",
                "docs/governance/Readme_Editions.md", documentation);
        help(result, "DOC-LIVING-PRINCIPLES",
                "A retained living-architecture principle, real owner/check route or declared proof limit drifted.",
                "Restore LD-01 through LD-12 exactly once and resolve the real source/check owners. Keep LD-02 UIActions ownership, LD-03 Selenium/Playwright waits and LD-04 WaitUtils/FAIL limits in their own rows; inspect the source conditions, not just matching names. Retain MAINTAINED/PARTIAL boundaries and keep cleanup PARTIAL until independent account-deletion evidence exists; synchronize the paired HTML.",
                "docs/Living_Architecture_UI_API_doc_v1_0.md#retained-principles", documentation);
        help(result, "DOC-FEEDBACK-EMPTY",
                "The active backlog is empty without a deliberate declaration, or its declaration contradicts active work.",
                "For zero accepted ATF_AI tasks, keep the register header and one standalone <!-- feedback:empty --> in Active TODOs, outside fences. For active rows, remove that marker. Preserve closed evidence and classify foreign or withdrawn scope separately; an empty backlog is not proof of defect-free code.",
                "docs/feedback/README.md#recording-and-closing-feedback", documentation);
        help(result, "DOC-FEEDBACK DOC-FEEDBACK-PRIORITY DOC-FEEDBACK-QUALITY DOC-FEEDBACK-SCHEMA DOC-LIFECYCLE DOC-FEEDBACK-HYGIENE",
                "Feedback ownership, assessment or evidence lifecycle no longer matches its declared scope.",
                "Correct the specific row/owner/state and retain baseline scores and original failures; close only demonstrated criteria and keep stable usage at its canonical owner.",
                "docs/feedback/README.md", documentation);
        help(result, "DOC-CODE-LANGUAGE DOC-LANGUAGE DOC-ENGLISH-REQUIREMENT",
                "Maintained prose or example code violates the English requirement or its explicit README-only edition exception.",
                "Restore the mandatory English contract and translate authored prose/code at its owner; keep executable examples unchanged in the Romanian README edition.",
                policy + "#english-source-and-comments", documentation);
        help(result, "ENG-COMMENT ENG-DIAGNOSTIC ENG-EXCEPTION-SCOPE ENG-IDENTIFIER ENG-STALE-EXCEPTION",
                "Authored Java or an exact language-data exception violates the English source contract.",
                "Use English names, comments and messages; preserve external payload data only through an exact reviewed fixture owner, and remove stale exceptions.",
                policy + "#english-source-and-comments", "JavaSourceScannerTest");
        return Map.copyOf(result);
    }

    private static void help(Map<String, DiagnosticHelp> result, String codes, String meaning,
                             String repair, String owner, String selection) {
        DiagnosticHelp help = new DiagnosticHelp(meaning, repair, owner, selection);
        for (String code : codes.split(" ")) {
            if (result.put(code, help) != null) throw new IllegalArgumentException("Duplicate diagnostic help: " + code);
        }
    }

    private static final class DiagnosticHelp {
        final String meaning;
        final String repair;
        final String owner;
        final String selection;

        DiagnosticHelp(String meaning, String repair, String owner, String selection) {
            this.meaning = meaning;
            this.repair = repair;
            this.owner = owner;
            this.selection = selection;
        }
    }

    public static final class Fixture implements AutoCloseable {
        public final Path root;

        public Fixture() throws IOException {
            root = Files.createTempDirectory("atf-governance-").toAbsolutePath().normalize();
        }

        public Fixture(Path parent) throws IOException {
            root = Files.createTempDirectory(parent, "atf-governance-").toAbsolutePath().normalize();
        }

        public void write(String path, String source) throws IOException {
            Path target = root.resolve(path).normalize();
            if (!target.startsWith(root)) throw new IllegalArgumentException("Fixture path escapes root");
            Files.createDirectories(target.getParent());
            Files.writeString(target, source);
        }

        @Override
        public void close() throws IOException {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).collect(Collectors.toList())) Files.delete(path);
            }
        }
    }
}
