package com.atf.governance.documentation;

import atf.governance.documentation.diagram.DiagramPresentationRules;
import atf.governance.documentation.links.MarkdownLinkSyntax;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import com.atf.governance.GovernanceFiles;
import com.atf.governance.documentation.diagram.DiagramLegendRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Module identities, labels and suite routes are local policy over common presentation facts. */
public final class DocumentationPresentationRules {
    static final Pattern HEADING = Pattern.compile("^ {0,3}#{1,6}\\s+(.+?)\\s*#*\\s*$");

    static final String POLICY = "docs/governance/Code_And_Documentation_Policy.md";
    static final String EDITION_GUIDE = "docs/governance/Readme_Editions.md";
    static final String ARCHITECTURE = "docs/architecture/Architecture.md";
    private static final String STRATEGY = "docs/testing/Testing.md";
    static final String COOKBOOK = "docs/testing/execution/Testing_Commands.md";
    static final String DEVELOPMENT = "docs/testing/execution/Development.md";
    static final String WRITING_GUIDE = "docs/governance/guides/Documentation_Contracts.md";
    static final String VERIFICATION_GUIDE = "docs/governance/guides/Documentation_Verification.md";
    static final String DIAGNOSTICS = "docs/governance/guides/Failure_Diagnostics.md";
    static final String PORTABLE_ADOPTION = "docs/governance/guides/Portable_Review_Adoption.md";
    static final String DOCUMENTATION_PRACTICES = "docs/governance/guides/practices/Documentation_Best_Practices.md";
    static final String TEST_PRACTICES = "docs/governance/guides/practices/Test_Design_Best_Practices.md";
    static final String STATIC_ANALYSIS = "docs/quality/Static_Analysis.md";
    static final String TEST_COVERAGE = "docs/quality/Test_Coverage.md";
    static final String REVIEW_EVIDENCE = "docs/quality/Review_Evidence.md";
    static final String SOURCE_CONTRACTS = "docs/governance/guides/Source_And_Test_Contracts.md";
    static final String ARTIFACTS = "artifacts/README.md";
    static final String EXTENT_REPORTS = "artifacts/reports/README.md";
    static final String REPORTING_MODULE = "atf-reporting/README.md";
    private static final String REPORTING_SOURCE_GUIDES = "atf-reporting/src/main/java/com/reporting/";
    static final String AGGREGATE_GUIDE = REPORTING_SOURCE_GUIDES + "aggregate/README.md";
    static final String LISTENER_GUIDE = REPORTING_SOURCE_GUIDES + "listener/README.md";
    static final String REPORTING_IMPLEMENTATION = REPORTING_SOURCE_GUIDES + "README.md";
    static final String ADAPTERS_GUIDE = REPORTING_SOURCE_GUIDES + "adapters/README.md";
    static final String REPORTING_CONTRACTS = "atf-reporting/src/test/java/com/reporting/contract/README.md";
    private static final String REPORTING_SUITE_ROUTE = "../../../../resources/suites/";
    private static final String EXTENT_PUBLICATION = "publish-local-extent";
    private static final Set<String> RECIPE_GUIDES = Set.of(
            COOKBOOK, DEVELOPMENT, DIAGNOSTICS, PORTABLE_ADOPTION, DOCUMENTATION_PRACTICES, TEST_PRACTICES,
            STATIC_ANALYSIS, TEST_COVERAGE, REVIEW_EVIDENCE, ARTIFACTS, EXTENT_REPORTS,
            REPORTING_MODULE, AGGREGATE_GUIDE, LISTENER_GUIDE, REPORTING_CONTRACTS);
    private static final String PORTABLE_EXECUTION = "<a id=\"portable-review-execution\"></a>";
    private static final List<String> PORTABLE_STATUSES = List.of("NO_CANDIDATES", "REVIEW_REQUIRED", "INCOMPLETE");
    private static final Set<String> COOKBOOK_EDGES = Set.of(
            "Profile->Plan", "Profile->Run", "Run->Bundle", "Bundle->Integrity");
    private static final Set<String> DEVELOPMENT_EDGES = Set.of(
            "Edit->Stage", "Stage->Verify", "Verify->Sync", "Verify->Edit", "Sync->Stage");
    private static final Set<String> EVIDENCE_EDGES = Set.of(
            "Checkpoint->Capture", "Capture->Scope", "Scope->Retain", "Scope->Gap");
    private static final Set<String> VERIFICATION_EDGES = Set.of("Claim->Source", "Source->Render", "Render->Pair");
    private static final String POLICY_GUIDES = "docs/governance/guides/";
    private static final Set<String> POLICY_ROUTE_NAMES = Set.of(
            "Source_And_Test_Contracts.md", "Documentation_Contracts.md", "Documentation_Verification.md");
    private static final Set<String> PROOF_EDGES = Set.of("Change->Owner", "Owner->Check", "Check->Result", "Result->Proof");
    private static final Set<String> LANE_EDGES = Set.of(
            "Test->Request", "Test->Actions", "Actions->Port", "PW->Port", "SE->Port");
    private static final Set<String> COMPILE_EDGES = Set.of(
            "API->Core", "PW->Core", "SE->Core", "Reporting->Core", "Tests->API", "Tests->Core");
    private static final Set<String> REVIEW_EDGES = Set.of(
            "Owner->Proof", "Proof->Review", "Review->Contract", "Review->Gap", "Gap->Owner");
    private static final Set<String> PORTABLE_EDGES = Set.of("Input->Snapshot", "Snapshot->Rules", "Rules->Review");

    private static final Map<String, List<GuideMap>> GUIDE_MAPS = Map.ofEntries(
            Map.entry(STRATEGY, List.of(new GuideMap("choose-the-proof-boundary", PROOF_EDGES),
                    new GuideMap("test-design-contracts", LANE_EDGES))),
            Map.entry(ARCHITECTURE, List.of(new GuideMap("module-ownership", COMPILE_EDGES),
                    new GuideMap("provider-composition", Set.of()))),
            Map.entry(COOKBOOK, List.of(new GuideMap("standalone-execution", COOKBOOK_EDGES))),
            Map.entry(DEVELOPMENT, List.of(new GuideMap("checkpoint-workflow", DEVELOPMENT_EDGES))),
            Map.entry(WRITING_GUIDE, List.of(new GuideMap("contracts-gaps-and-execution-evidence", EVIDENCE_EDGES))),
            Map.entry(VERIFICATION_GUIDE, List.of(new GuideMap("documentation-review-flow", VERIFICATION_EDGES))),
            Map.entry(DIAGNOSTICS, List.of(new GuideMap("read-the-evidence-before-changing-the-rule",
                    Set.of("Finding->Inspect", "Inspect->Repair", "Repair->Recheck", "Recheck->Inspect")))),
            Map.entry(PORTABLE_ADOPTION, List.of(new GuideMap("from-observation-to-an-owned-rule",
                    Set.of("Source->Review", "Review->Decision", "Decision->Gate")))),
            Map.entry(DOCUMENTATION_PRACTICES, List.of(new GuideMap("diagrams-describe-real-relationships",
                    Set.of("Action->Observed", "Observed->Validate", "Validate->Verdict")))),
            Map.entry(TEST_PRACTICES, List.of(new GuideMap("purpose-before-mechanics",
                    Set.of("Test->Act", "Act->Observed", "Observed->Validate", "Validate->Verdict")))),
            Map.entry(STATIC_ANALYSIS, List.of(new GuideMap("audit-process",
                    Set.of("Source->Tools", "Tools->Evidence", "Evidence->Review", "Review->Decision")))),
            Map.entry(TEST_COVERAGE, List.of(new GuideMap("from-selection-to-evidence",
                    Set.of("Run->Code", "Code->Counts", "Run->Native", "Counts->Review", "Native->Review")))),
            Map.entry(REVIEW_EVIDENCE, List.of(new GuideMap("retained-snapshots",
                    Set.of("Capture->Manifest", "Manifest->Archive", "Archive->Review")))),
            Map.entry(ARTIFACTS, List.of(new GuideMap("overview",
                    Set.of("Run->Bundle", "Bundle->Native", "Bundle->Gate", "Gate->Reader")))),
            Map.entry(EXTENT_REPORTS, List.of(new GuideMap(EXTENT_PUBLICATION,
                    Set.of("Run->Check", "Check->Publish", "Publish->Index", "Check->Retain")))),
            Map.entry(REPORTING_MODULE, List.of(new GuideMap("module-boundary",
                    Set.of("Events->Listener", "Listener->Runtime", "Cases->Aggregate", "Aggregate->Reader")))),
            Map.entry(AGGREGATE_GUIDE, List.of(new GuideMap("overview",
                    Set.of("Results->Cases", "Cases->Writer", "Descriptor->Writer", "Writer->Reader")))),
            Map.entry(LISTENER_GUIDE, List.of(new GuideMap("overview",
                    Set.of("Facade->Listener", "Listener->Session", "Session->Runtime")))),
            Map.entry(REPORTING_IMPLEMENTATION, List.of(new GuideMap("overview",
                    Set.of("Core->Backend", "Backend->Adapter", "Backend->Listener")))),
            Map.entry(ADAPTERS_GUIDE, List.of(new GuideMap("overview",
                    Set.of("Calls->Adapter", "Adapter->Context", "Adapter->Spark")))),
            Map.entry(REPORTING_CONTRACTS, List.of(new GuideMap("overview",
                    Set.of("Case->Native", "Case->Reader", "Native->Review", "Reader->Review")))),
            Map.entry(SOURCE_CONTRACTS, List.of(new GuideMap("testng-and-inventory",
                    Set.of("Suite->Method", "Method->Inventory", "Method->Native")),
                    new GuideMap("application-validation",
                            Set.of("Scenario->Action", "Action->Observation", "Observation->Validation", "Validation->Verdict")))));

    private record GuideMap(String anchor, Set<String> edges) { }

    private DocumentationPresentationRules() { }

    static List<String> validate(String relative, List<String> lines) { return validate(relative, lines, true); }

    public static List<String> validatePortable(String relative, List<String> lines) { return validate(relative, lines, false); }

    public static List<String> validateLivingHtmlLegends(String markdown, String html) {
        return DiagramLegendRules.validateLivingHtmlLegends(markdown, html);
    }

    private static List<String> validate(String relative, List<String> lines, boolean projectContracts) {
        boolean module = projectContracts && GovernanceFiles.MODULES.stream().anyMatch(owner -> relative.equals(owner + "/README.md"));
        boolean readerReadme = module || projectContracts && relative.equals("README.md");
        String anchor = module && !relative.equals("atf-tests/README.md") ? "<a id=\"verification-packages\"></a>" : null;
        var profile = new DiagramPresentationRules.Profile(Set.of("LR"), module, anchor, 4, 8, 2, 24, DiagramLegendRules.PROFILE);
        var findings = new ArrayList<>(DiagramLegendRules.findings(relative, DiagramPresentationRules.inspect(lines, profile)));
        var source = MarkdownSource.parse(String.join("\n", lines));
        if (projectContracts && relative.equals(POLICY)) findings.addAll(validatePolicyFlow(source));
        if (projectContracts && relative.equals(EDITION_GUIDE))
            inspectSectionVisibility(relative, source, "DOC-EDITION-DISCLOSURE", findings);
        boolean recipeGuide = RECIPE_GUIDES.contains(relative);
        boolean topicalGuide = POLICY_ROUTE_NAMES.stream().anyMatch(name -> relative.equals(POLICY_GUIDES + name));
        boolean readerGuide = projectContracts && (relative.equals(POLICY) || GUIDE_MAPS.containsKey(relative) || topicalGuide);
        if (readerGuide) {
            inspectSectionVisibility(relative, source, "DOC-GUIDE-DISCLOSURE", findings);
            inspectGuideMaps(relative, source, findings);
            if (recipeGuide || topicalGuide) inspectGuideRecipes(relative, source, findings);
            if (relative.equals(PORTABLE_ADOPTION)) inspectPortableExits(source, findings);
        }
        for (var block : source.blocks()) if (block.closed() && block.language().equals("mermaid")) {
            findings.addAll(DiagramStyleRules.validate(relative, block.start(), List.of(block.body().split("\\R", -1))));
            if (readerReadme || readerGuide) findings.addAll(DiagramLegendRules.conciseBudget(relative, source,
                    nextText(source, block.end()), readerReadme ? "DOC-README-LEGEND-BRIEF" : "DOC-GUIDE-LEGEND-BRIEF"));
        }
        if (module) {
            String first = "";
            for (var line : source.lines()) if (line.depth() == 0 && line.text().strip().startsWith("## ")) { first = line.text().strip(); break; }
            var labels = MarkdownDocumentationRules.moduleOrientationLabels(first.equals(MarkdownDocumentationRules.moduleOrientationLabels(true).heading));
            String suite = relative.equals("atf-governance/README.md") ? "framework-governance.xml" : "framework-local.xml";
            var orientation = new TechnologyOverviewRules.ModuleOrientation(labels.heading, "<a id=\"at-a-glance\"></a>",
                    "<a id=\"overview\"></a>", "<a id=\"module-technologies\"></a>", labels.header, labels.keys, 2,
                    "src/test/resources/suites/" + suite);
            findings.addAll(DiagramLegendRules.findings(relative, TechnologyOverviewRules.moduleOrientation(source, orientation)));
        }
        return findings;
    }

    private static void inspectSectionVisibility(String relative, MarkdownSource source, String diagnostic, List<String> findings) {
        for (var line : source.lines()) {
            String heading = line.text().strip();
            if (line.depth() > 0 && heading.startsWith("## ")) {
                findings.add(relative + ':' + line.number() + ' ' + diagnostic + " main section hidden in details: "
                        + heading.substring(3) + "; expose the section and collapse its commands or legend individually");
            }
        }
    }

    private static void inspectGuideRecipes(String relative, MarkdownSource source, List<String> findings) {
        for (var block : source.blocks()) {
            String language = block.language().strip().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
            if (!DocumentationReadabilityRules.SHELL_LANGUAGES.contains(language) || block.body().isBlank()) continue;
            boolean collapsed = source.disclosures().stream()
                    .anyMatch(details -> details.closed() && !details.open() && !details.label().isBlank()
                            && details.start() < block.start() && details.end() > block.end());
            if (!block.closed() || !collapsed) {
                findings.add(relative + ':' + block.start() + " DOC-GUIDE-RECIPE place the shell recipe inside "
                        + "a closed details block with a summary naming its purpose");
            }
        }
    }

    private static void inspectGuideMaps(String relative, MarkdownSource source, List<String> findings) {
        for (GuideMap map : GUIDE_MAPS.getOrDefault(relative, List.of()))
            inspectSection(relative, source, map.anchor(), map.edges(), Set.of(), findings);
        if (relative.equals(POLICY)) inspectPolicyRoutes(source, findings);
        if (relative.equals(REPORTING_CONTRACTS)) inspectReportingSelections(source, findings);
    }

    private static void inspectReportingSelections(MarkdownSource source, List<String> findings) {
        int start = source.lines().stream()
                .filter(line -> line.depth() == 0 && line.text().strip().equals("<a id=\"execution\"></a>"))
                .mapToInt(MarkdownSource.Line::number).findFirst().orElse(-1);
        var suites = Set.of(REPORTING_SUITE_ROUTE + "framework-local.xml", REPORTING_SUITE_ROUTE + "framework-reporting.xml",
                REPORTING_SUITE_ROUTE + "framework-aggregate.xml", REPORTING_SUITE_ROUTE + "framework-browser.xml");
        boolean distinct = start > 0 && source.tables().stream()
                .filter(table -> table.start() > start && source.lines().get(table.start() - 1).depth() == 0)
                .filter(table -> table.rows().size() == suites.size() + 2)
                .anyMatch(table -> table.rows().stream().skip(2).map(row -> row.get(0))
                        .flatMap(cell -> MarkdownLinkSyntax.INLINE.matcher(cell).results())
                        .map(link -> link.group(1).strip()).collect(Collectors.toSet()).equals(suites));
        if (!distinct) findings.add(REPORTING_CONTRACTS + ":" + Math.max(start, 1)
                + " DOC-GUIDE-FLOW show four distinct suite links in the visible #execution table: local, reporting,"
                + " aggregate and browser. Link each selection to its own suite XML.");
    }

    private static void inspectPortableExits(MarkdownSource source, List<String> findings) {
        int position = source.lines().stream()
                .filter(line -> line.depth() == 0 && line.text().strip().equals(PORTABLE_EXECUTION))
                .mapToInt(MarkdownSource.Line::number).findFirst().orElse(-1);
        boolean visible = position > 0 && source.tables().stream()
                .filter(table -> table.start() > position && source.lines().get(table.start() - 1).depth() == 0)
                .anyMatch(DocumentationPresentationRules::hasPortableStatuses);
        if (!visible) findings.add(PORTABLE_ADOPTION + ':' + Math.max(position, 1)
                + " DOC-GUIDE-PORTABLE-EXITS show exit codes 0, 1 and 2 with their reported statuses and next decisions"
                + " in one visible table under #portable-review-execution");
    }

    private static boolean hasPortableStatuses(MarkdownSource.Table table) {
        var rows = table.rows();
        if (rows.size() != PORTABLE_STATUSES.size() + 2) return false;
        for (int code = 0; code < PORTABLE_STATUSES.size(); code++) {
            var row = rows.get(code + 2);
            if (row.size() != 3 || !row.get(0).strip().equals(Integer.toString(code))
                    || row.get(2).isBlank()) return false;
            String status = row.get(1).strip().split("\\s+", 2)[0];
            if (!status.equals(PORTABLE_STATUSES.get(code))) return false;
        }
        return true;
    }

    private static void inspectPolicyRoutes(MarkdownSource source, List<String> findings) {
        var visibleHeadings = source.lines().stream()
                .filter(line -> line.depth() == 0 && line.text().strip().startsWith("## ")).toList();
        if (visibleHeadings.size() >= 2) {
            var routes = source.lines().subList(visibleHeadings.get(0).number(), visibleHeadings.get(1).number() - 1).stream()
                    .filter(line -> line.depth() == 0)
                    .map(MarkdownSource.Line::text).map(MarkdownSource::maskInlineCode)
                    .flatMap(line -> MarkdownLinkSyntax.INLINE.matcher(line).results())
                    .map(link -> link.group(1).strip()).collect(Collectors.toSet());
            if (POLICY_ROUTE_NAMES.stream().allMatch(name -> routes.contains("guides/" + name))) return;
        }
        findings.add(POLICY + ":1 DOC-POLICY-ROUTES keep visible links to the source, writing and verification guides in the opening section");
    }

    private static List<String> validatePolicyFlow(MarkdownSource source) {
        List<String> findings = new ArrayList<>();
        inspectSection(POLICY, source, "owned-change-flow",
                REVIEW_EDGES, Set.of("../architecture/Architecture.md", "../testing/Testing.md", "../feedback/README.md"), findings);
        inspectSection(POLICY, source, "portable-project-review",
                PORTABLE_EDGES, Set.of("guides/Portable_Review_Adoption.md#portable-review-execution",
                        "../../atf-governance/README.md", "../quality/Static_Analysis.md"), findings);
        return findings;
    }

    private static void inspectSection(String relative, MarkdownSource source, String sectionAnchor, Set<String> requiredEdges,
                                       Set<String> requiredRoutes, List<String> findings) {
        String diagnostic = relative.equals(POLICY) ? "DOC-POLICY-FLOW" : "DOC-GUIDE-FLOW";
        String prefix = relative + ':';
        String rule = " " + diagnostic + " ";
        String anchor = "<a id=\"" + sectionAnchor + "\"></a>";
        int marker = source.lines().stream().filter(line -> line.depth() == 0 && line.text().strip().equals(anchor))
                .mapToInt(MarkdownSource.Line::number).findFirst().orElse(-1);
        int start = source.lines().stream().filter(line -> marker >= 0 && line.number() > marker
                && !line.text().isBlank() && !line.text().strip().matches("<a id=\"[^\"]+\"></a>"))
                .mapToInt(MarkdownSource.Line::number).findFirst().orElse(-1);
        String heading = start < 0 ? "" : source.lines().get(start - 1).text().strip();
        boolean subsection = heading.startsWith("### ");
        if (!heading.startsWith("## ") && !subsection) {
            findings.add(prefix + "1" + rule + "restore the visible owning section at #" + sectionAnchor);
            return;
        }
        int end = source.lines().stream().filter(line -> line.depth() == 0 && line.number() > start
                && (line.text().strip().startsWith("## ") || subsection && line.text().strip().startsWith("### ")))
                .mapToInt(MarkdownSource.Line::number)
                .findFirst().orElse(source.lines().size() + 1);
        if (relative.equals(EXTENT_REPORTS) && sectionAnchor.equals(EXTENT_PUBLICATION)) {
            inspectExtentPublicationPrerequisites(source, start, end, findings);
        }
        var diagrams = source.blocks().stream().filter(block -> block.start() > start && block.end() < end
                && block.closed() && block.language().equals("mermaid")
                && source.lines().get(block.start() - 1).depth() == 0).toList();
        if (diagrams.size() != 1) {
            findings.add(prefix + start + rule + "keep exactly one visible Mermaid diagram at #" + sectionAnchor);
            return;
        }
        var diagram = diagrams.get(0);
        if (requiredEdges.isEmpty()) {
            if (!Pattern.compile("(?m)^\\s*sequenceDiagram\\s*$").matcher(diagram.body()).find()) {
                findings.add(prefix + diagram.start() + rule + "use the UI lifecycle sequence at #" + sectionAnchor);
            }
            return;
        }
        var graph = MermaidGraph.parse(diagram.body());
        var edges = graph.edges().stream().map(edge -> edge.from() + "->" + edge.to()).collect(Collectors.toSet());
        if (!"LR".equals(graph.direction()) || !edges.equals(requiredEdges) || graph.edges().size() != requiredEdges.size()) {
            findings.add(prefix + diagram.start() + rule + "restore the required relationships at #" + sectionAnchor + ": "
                    + requiredEdges.stream().sorted().toList());
        }
        if (!requiredRoutes.isEmpty() && !hasLocalReferences(source, diagram.end(), end, requiredRoutes)) {
            findings.add(prefix + diagram.end() + rule + "place a separate closed References disclosure"
                    + " directly after the legend with owner links: " + requiredRoutes.stream().sorted().toList());
        }
    }

    private static void inspectExtentPublicationPrerequisites(MarkdownSource source, int start, int end,
                                                              List<String> findings) {
        boolean visible = source.tables().stream()
                .filter(table -> table.start() > start && table.start() < end
                        && source.lines().get(table.start() - 1).depth() == 0)
                .map(table -> table.rows().stream().skip(2).map(row -> String.join(" ", row)).toList())
                .anyMatch(rows -> rows.stream().anyMatch(row -> row.contains("`all`") && row.contains("`COMPLETE`"))
                        && rows.stream().anyMatch(row -> row.contains("`PASSED`")));
        if (!visible) findings.add(EXTENT_REPORTS + ":" + start + " DOC-EXTENT-PUBLICATION show the publishing prerequisites"
                + " in a visible table at #" + EXTENT_PUBLICATION + ": a COMPLETE all run and its PASSED Extent step");
    }

    private static boolean hasLocalReferences(MarkdownSource source, int diagramEnd, int sectionEnd, Set<String> requiredRoutes) {
        var adjacent = source.disclosures().stream()
                .filter(block -> block.start() > diagramEnd && block.end() < sectionEnd && block.depth() == 0)
                .limit(2).toList();
        if (adjacent.size() != 2) return false;
        var legend = adjacent.get(0);
        var references = adjacent.get(1);
        if (!legend.closed() || legend.open() || !references.closed() || references.open() || references.nested()
                || references.label().isBlank()
                || nextText(source, diagramEnd) != legend.start()
                || nextText(source, legend.end()) != references.start()) return false;
        var routes = source.lines().subList(references.start(), references.end() - 1).stream()
                .map(MarkdownSource.Line::text).map(MarkdownSource::maskInlineCode)
                .flatMap(line -> MarkdownLinkSyntax.INLINE.matcher(line).results())
                .map(link -> link.group(1).strip()).collect(Collectors.toSet());
        return routes.containsAll(requiredRoutes);
    }

    private static int nextText(MarkdownSource source, int after) {
        return source.lines().stream().filter(line -> line.number() > after && !line.text().isBlank())
                .mapToInt(MarkdownSource.Line::number).findFirst().orElse(-1);
    }
}
