package com.atf.governance.documentation;

import atf.governance.documentation.diagram.DiagramPresentationRules;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.markdown.MarkdownSource;
import com.atf.governance.GovernanceFiles;
import com.atf.governance.documentation.diagram.DiagramLegendRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Module identities, labels and suite routes are local policy over common presentation facts. */
public final class DocumentationPresentationRules {
    static final Pattern HEADING = Pattern.compile("^ {0,3}#{1,6}\\s+(.+?)\\s*#*\\s*$");

    private DocumentationPresentationRules() { }

    static List<String> validate(String relative, List<String> lines) { return validate(relative, lines, true); }

    public static List<String> validatePortable(String relative, List<String> lines) { return validate(relative, lines, false); }

    public static List<String> validateLivingHtmlLegends(String markdown, String html) {
        return DiagramLegendRules.validateLivingHtmlLegends(markdown, html);
    }

    private static List<String> validate(String relative, List<String> lines, boolean localModuleContracts) {
        boolean module = localModuleContracts && GovernanceFiles.MODULES.stream().anyMatch(owner -> relative.equals(owner + "/README.md"));
        String anchor = module && !relative.equals("atf-tests/README.md") ? "<a id=\"verification-packages\"></a>" : null;
        var profile = new DiagramPresentationRules.Profile(Set.of("LR"), module, anchor, 4, 8, 2, 24, DiagramLegendRules.PROFILE);
        var findings = new ArrayList<>(DiagramLegendRules.findings(relative, DiagramPresentationRules.inspect(lines, profile)));
        var source = MarkdownSource.parse(String.join("\n", lines));
        for (var block : source.blocks()) if (block.closed() && block.language().equals("mermaid"))
            findings.addAll(DiagramStyleRules.validate(relative, block.start(), List.of(block.body().split("\\R", -1))));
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
}
