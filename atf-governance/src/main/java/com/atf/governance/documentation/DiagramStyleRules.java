package com.atf.governance.documentation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Bounded flowchart source checks adapted from J0; visual geometry and relationship truth require review. */
public final class DiagramStyleRules {
    public static final String COMPACT_STYLE = "%%{init: {\"themeVariables\":{\"fontSize\":\"15px\"},\"themeCSS\":\".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }\",\"flowchart\":{\"curve\":\"linear\",\"nodeSpacing\":24,\"rankSpacing\":40,\"padding\":10,\"diagramPadding\":24}}}%%";
    private DiagramStyleRules() { }

    public static List<String> validate(String relative, int opening, List<String> body) {
        List<String> findings = new ArrayList<>();
        String header = body.stream().map(String::strip).filter(line -> !line.isBlank() && !line.startsWith("%%")).findFirst().orElse("");
        if (!header.matches("(?:flowchart|graph)\\s+.*")) return findings;
        String style = body.stream().map(String::strip).filter(line -> line.startsWith("%%{init:")).findFirst().orElse("");
        boolean compact = Pattern.compile("\"fontSize\"\\s*:\\s*\"15px\"").matcher(style).find()
                && Pattern.compile("font-size\\s*:\\s*14px").matcher(style).find()
                && style.contains(".edgeLabel")
                && Pattern.compile("translateY\\(\\s*-18px\\s*\\)").matcher(style).find()
                && Pattern.compile("\"curve\"\\s*:\\s*\"linear\"").matcher(style).find()
                && Pattern.compile("\"nodeSpacing\"\\s*:\\s*24\\b").matcher(style).find();
        if (!compact) findings.add(relative + ":" + opening
                + " DOC-DIAGRAM-STYLE use the documented compact Mermaid baseline: 15px nodes, 14px edge text raised above arrows, linear routes and 24px node spacing; inspect the rendered result.");
        for (int index = 0; index < body.size(); index++) {
            String source = body.get(index).strip();
            if (source.startsWith("%%")) continue;
            for (var edge : atf.governance.markdown.MermaidGraph.parse(source).edges()) {
                if (edge.label().isBlank()) findings.add(relative + ":" + (opening + index + 1)
                        + " DOC-DIAGRAM-EDGE each relationship needs a short semantic label; explain its meaning in the adjacent legend and check it against the live owner.");
            }
        }
        return findings;
    }
}
