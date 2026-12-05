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
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Module identities, labels and suite routes are local policy over common presentation facts. */
public final class DocumentationPresentationRules {
    static final Pattern HEADING = Pattern.compile("^ {0,3}#{1,6}\\s+(.+?)\\s*#*\\s*$");

    static final String POLICY = "docs/governance/Code_And_Documentation_Policy.md";
    static final String EDITION_GUIDE = "docs/governance/Readme_Editions.md";
    private static final Set<String> REVIEW_EDGES = Set.of(
            "Owner->Proof", "Proof->Review", "Review->Contract", "Review->Gap", "Gap->Owner");
    private static final Set<String> PORTABLE_EDGES = Set.of("Input->Snapshot", "Snapshot->Rules", "Rules->Review");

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
        if (projectContracts && relative.equals(EDITION_GUIDE)) inspectEditionSectionVisibility(source, findings);
        for (var block : source.blocks()) if (block.closed() && block.language().equals("mermaid")) {
            findings.addAll(DiagramStyleRules.validate(relative, block.start(), List.of(block.body().split("\\R", -1))));
            if (readerReadme) findings.addAll(DiagramLegendRules.readmeBudget(relative, source, nextText(source, block.end())));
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

    private static void inspectEditionSectionVisibility(MarkdownSource source, List<String> findings) {
        for (var line : source.lines()) {
            String heading = line.text().strip();
            if (line.depth() > 0 && heading.startsWith("## ")) {
                findings.add(EDITION_GUIDE + ':' + line.number() + " DOC-EDITION-DISCLOSURE main section hidden in details: "
                        + heading.substring(3) + "; expose the section and collapse its commands or legend individually");
            }
        }
    }

    private static List<String> validatePolicyFlow(MarkdownSource source) {
        List<String> findings = new ArrayList<>();
        inspectSection(source, "owned-change-flow",
                REVIEW_EDGES, Set.of("../architecture/Architecture.md", "../testing/Testing.md", "../feedback/README.md"), findings);
        inspectSection(source, "portable-project-review",
                PORTABLE_EDGES, Set.of("guides/Portable_Review_Adoption.md#portable-review-execution",
                        "../../atf-governance/README.md", "../quality/Static_Analysis.md"), findings);
        return findings;
    }

    private static void inspectSection(MarkdownSource source, String sectionAnchor, Set<String> requiredEdges,
                                       Set<String> requiredRoutes, List<String> findings) {
        String anchor = "<a id=\"" + sectionAnchor + "\"></a>";
        int marker = source.lines().stream().filter(line -> line.depth() == 0 && line.text().strip().equals(anchor))
                .mapToInt(MarkdownSource.Line::number).findFirst().orElse(-1);
        int start = marker < 0 ? -1 : nextText(source, marker);
        if (start < 0 || !source.lines().get(start - 1).text().strip().startsWith("## ")) {
            findings.add(POLICY + ":1 DOC-POLICY-FLOW restore the visible owning section at #" + sectionAnchor);
            return;
        }
        int end = source.lines().stream().filter(line -> line.depth() == 0 && line.number() > start
                && line.text().strip().startsWith("## ")).mapToInt(MarkdownSource.Line::number)
                .findFirst().orElse(source.lines().size() + 1);
        var diagrams = source.blocks().stream().filter(block -> block.start() > start && block.end() < end
                && block.closed() && block.language().equals("mermaid")
                && source.lines().get(block.start() - 1).depth() == 0).toList();
        if (diagrams.size() != 1) {
            findings.add(POLICY + ":" + start + " DOC-POLICY-FLOW keep exactly one visible Mermaid diagram in this section");
            return;
        }
        var diagram = diagrams.get(0);
        var graph = MermaidGraph.parse(diagram.body());
        var edges = graph.edges().stream().map(edge -> edge.from() + "->" + edge.to()).collect(Collectors.toSet());
        if (!"LR".equals(graph.direction()) || !edges.equals(requiredEdges) || graph.edges().size() != requiredEdges.size()) {
            findings.add(POLICY + ":" + diagram.start() + " DOC-POLICY-FLOW restore the required review relationships: "
                    + requiredEdges.stream().sorted().toList());
        }
        if (!hasLocalReferences(source, diagram.end(), end, requiredRoutes)) {
            findings.add(POLICY + ":" + diagram.end() + " DOC-POLICY-FLOW place a separate closed References disclosure"
                    + " directly after the legend with owner links: " + requiredRoutes.stream().sorted().toList());
        }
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
