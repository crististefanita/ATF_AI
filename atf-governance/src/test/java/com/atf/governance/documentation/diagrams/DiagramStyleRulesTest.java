package com.atf.governance.documentation.diagrams;

import com.atf.governance.documentation.DiagramStyleRules;
import com.atf.governance.documentation.DocumentationPresentationRules;
import com.atf.governance.GovernanceFiles;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.ArrayList;
import java.nio.file.Files;

public class DiagramStyleRulesTest {
    private static final String STYLE = "%%{init: {\"themeVariables\":{\"fontSize\":\"15px\"},\"themeCSS\":\".edgeLabel { font-size: 14px; } .edgeLabel foreignObject { transform: translateY(-18px); }\",\"flowchart\":{\"curve\":\"linear\",\"nodeSpacing\":24}}}%%";

    @Test
    public void maintainedDiagramSourcesKeepExplicitRelationshipsAndTheCompactBaseline() throws Exception {
        var root = GovernanceFiles.root();
        var findings = new ArrayList<String>();
        for (var file : GovernanceFiles.files(root, ".md")) {
            findings.addAll(DocumentationPresentationRules.validatePortable(GovernanceFiles.relative(root, file), Files.readAllLines(file)));
        }
        Assert.assertTrue(findings.isEmpty(), GovernanceFiles.problems(findings));
    }

    @Test
    public void missingAndEmptyEdgeLabelsFailIncludingChainsDottedEdgesAndARealRepair() {
        for (String edge : List.of("A --> B", "A -.-> B", "A -->| | B", "A -->|uses| B --> C")) {
            Assert.assertTrue(DiagramStyleRules.validate("docs/Review.md", 3, List.of(STYLE, "flowchart LR", edge))
                    .stream().anyMatch(value -> value.contains("DOC-DIAGRAM-EDGE")), edge);
        }
        for (String edge : List.of("A -->|uses| B", "A -. inspects .-> B", "A -.->|inspects| B", "A[\"literal --> value\"] -->|uses| B")) {
            Assert.assertTrue(DiagramStyleRules.validate("README.md", 3, List.of(STYLE, "flowchart LR", edge)).isEmpty(), edge);
        }
    }

    @Test
    public void compactStyleHasASeparateFailureAndDoesNotRewriteSequenceSemantics() {
        var plain = List.of("flowchart LR", "A -->|provides| B");
        Assert.assertTrue(DiagramStyleRules.validate("README.md", 1, plain).stream().anyMatch(value -> value.contains("DOC-DIAGRAM-STYLE")));
        Assert.assertTrue(DiagramStyleRules.validate("README.md", 1, List.of(STYLE, plain.get(0), plain.get(1))).isEmpty());
        Assert.assertTrue(DiagramStyleRules.validate("README.md", 1, List.of(STYLE.replace(":", ": "), plain.get(0), plain.get(1))).isEmpty(),
                "Whitespace in the directive does not change its style.");
        Assert.assertTrue(DiagramStyleRules.validate("README.md", 1, List.of(STYLE.replace("font-size: 14px", "font-size: 16px"), plain.get(0), plain.get(1)))
                .stream().anyMatch(value -> value.contains("DOC-DIAGRAM-STYLE")));
        Assert.assertTrue(DiagramStyleRules.validate("README.md", 1, List.of(STYLE.replace("translateY(-18px)", "translateY(0px)"), plain.get(0), plain.get(1)))
                .stream().anyMatch(value -> value.contains("DOC-DIAGRAM-STYLE")));
        Assert.assertTrue(DiagramStyleRules.validate("docs/Sequence.md", 1, List.of("sequenceDiagram", "A->>B: requests")).isEmpty());
    }
}
