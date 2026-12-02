package com.atf.governance.documentation.diagram;

import com.atf.governance.documentation.DocumentationReadabilityRules;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Shared Markdown/HTML legend policy; source meaning and rendering retain independent review. */
public final class DiagramLegendRules {
    public static final int MIN_BULLETS = 2;
    public static final int MIN_WORDS_PER_BULLET = 3;
    public static final int MAX_WORDS_PER_BULLET = 45;
    private static final int MIN_SUMMARY_CHARACTERS = 10;
    private static final Pattern FENCE = Pattern.compile("^ {0,3}(`{3,}|~{3,})(.*)$");
    private static final Pattern DETAILS = Pattern.compile("(?i)^<details(?:\\s[^>]*)?>\\s*$");
    private static final Pattern SUMMARY = Pattern.compile("(?is)<summary\\b[^>]*>(.*?)</summary\\s*>");
    private static final Pattern HTML_FIGURE = Pattern.compile("(?is)<figure\\b[^>]*>.*?</figure\\s*>");
    private static final Pattern HTML_LEGEND = Pattern.compile("(?is)^\\s*<details([^>]*)>\\s*<summary\\b[^>]*>([^<]+)</summary>\\s*<ul>\\s*(.*?)</ul>\\s*</details>");
    private static final Pattern HTML_ITEM = Pattern.compile("(?is)<li>(.*?)</li>");

    private DiagramLegendRules() { }

    /** Checks the maintained static Living HTML shape; it does not infer SVG meaning or geometry. */
    public static List<String> validateLivingHtmlLegends(String markdown, String html) {
        int expected = 0;
        String fence = null;
        for (String line : markdown.replaceAll("(?s)<!--.*?-->", "").split("\\R", -1)) {
            Matcher marker = FENCE.matcher(line);
            if (!marker.matches()) continue;
            if (fence == null) {
                fence = marker.group(1);
                if (marker.group(2).strip().equals("mermaid")) expected++;
            } else if (marker.group(1).charAt(0) == fence.charAt(0)
                    && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) fence = null;
        }
        String visible = html.replaceAll("(?s)<!--.*?-->", "")
                .replaceAll("(?is)<pre\\b[^>]*>.*?</pre\\s*>", "");
        Matcher figure = HTML_FIGURE.matcher(visible);
        int observed = 0;
        boolean valid = true;
        while (figure.find()) {
            observed++;
            Matcher next = HTML_LEGEND.matcher(visible.substring(figure.end()));
            if (!figure.group().contains("<svg") || !next.find()
                    || !descriptiveSummary(next.group(2))
                    || DocumentationReadabilityRules.hasOpenAttribute(next.group(1))) { valid = false; continue; }
            String body = next.group(3);
            Matcher item = HTML_ITEM.matcher(body);
            StringBuilder bullets = new StringBuilder();
            while (item.find()) bullets.append("- ").append(item.group(1).replaceAll("\\s+", " ")).append('\n');
            if (!HTML_ITEM.matcher(body).replaceAll("").isBlank() || !schematicLegend(bullets.toString())) valid = false;
        }
        return valid && observed == expected ? List.of() : List.of(
                "docs/Living_Architecture_UI_API_doc_v1_0.html:1 DOC-LIVING-LEGENDS retain one static figure per Markdown diagram and its immediately adjacent closed, descriptive legend with concise unordered bullets; expected=" + expected + ", observed=" + observed);
    }

    public static List<String> validateMarkdown(String relative, List<String> lines, int start) {
        List<String> findings = new ArrayList<>();
        int next = start;
        while (next < lines.size() && lines.get(next).isBlank()) next++;
        boolean valid = next < lines.size() && DETAILS.matcher(lines.get(next).strip()).matches()
                && !DocumentationReadabilityRules.hasOpenAttribute(lines.get(next).strip().substring("<details".length()));
        StringBuilder content = new StringBuilder();
        int depth = 0;
        boolean closed = false;
        if (valid) {
            for (int index = next; index < lines.size(); index++) {
                String value = lines.get(index).strip();
                if (value.matches("(?i)<details(?:\\s[^>]*)?>")) depth++;
                if (value.matches("(?i)</details\\s*>")) {
                    if (--depth == 0) { closed = true; break; }
                }
                content.append(lines.get(index)).append('\n');
            }
        }
        Matcher summary = SUMMARY.matcher(content);
        if (valid && closed && summary.find()) {
            String explanation = content.substring(summary.end()).replaceAll("<[^>]*>", "").strip();
            valid = descriptiveSummary(summary.group(1))
                    && !explanation.isBlank();
        } else valid = false;
        if (!valid) findings.add(relative + ":" + (start + 1)
                + " DOC-DIAGRAM-DISCLOSURE the next block must be one closed legend with a descriptive summary and explanation; put arrows, responsibilities and omitted detail immediately below the diagram, before another paragraph or table");
        else if (!schematicLegend(content.substring(summary.end()))) findings.add(relative + ":" + (start + 1)
                + " DOC-DIAGRAM-LEGEND-BULLETS explain the diagram with at least two concise unordered bullets inside its closed legend; use 3–45 visible words per item, covering relationships and ownership or limits, without prose paragraphs or literal substitutes");
        return findings;
    }

    private static boolean schematicLegend(String body) {
        String visible = body.replaceAll("(?s)<!--.*?-->", "");
        List<String> bullets = new ArrayList<>();
        StringBuilder item = null;
        for (String line : visible.split("\\R", -1)) {
            if (line.isBlank()) continue;
            if (line.matches("^[-*+]\\s+\\S.*")) {
                if (item != null) bullets.add(item.toString());
                item = new StringBuilder(line.substring(2));
            } else if (item != null && line.matches("^ {2,}\\S.*")
                    && !line.strip().matches("^(?:[-*+]|[0-9]+[.)])\\s+.*")) item.append(' ').append(line.strip());
            else return false;
        }
        if (item != null) bullets.add(item.toString());
        return bullets.size() >= MIN_BULLETS && bullets.stream().allMatch(value -> {
            String text = value.replaceAll("\\[([^]]+)]\\([^)]*\\)", "$1").replaceAll("<[^>]*>", "")
                    .replaceAll("[*_`]+", "").strip();
            int words = text.isEmpty() ? 0 : text.split("\\s+").length;
            return words >= MIN_WORDS_PER_BULLET && words <= MAX_WORDS_PER_BULLET;
        });
    }

    private static boolean descriptiveSummary(String source) {
        String label = source.replaceAll("<[^>]*>", "").strip();
        return label.toLowerCase(Locale.ROOT).startsWith("legend") && label.length() >= MIN_SUMMARY_CHARACTERS;
    }
}
