package com.atf.governance.documentation.diagram;

import atf.governance.documentation.diagram.LegendBodyRules;
import atf.governance.documentation.diagram.WordLegendRules;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Local legend budgets and native diagnostics; the canonical projection and checks are shared. */
public final class DiagramLegendRules {
    public static final int MIN_BULLETS = 2;
    public static final int MIN_WORDS_PER_BULLET = 3;
    public static final int MAX_WORDS_PER_BULLET = 45;
    private static final int CONCISE_MAX_BULLETS = 4;
    private static final int CONCISE_MAX_WORDS = 25;
    public static final WordLegendRules.Profile PROFILE = new WordLegendRules.Profile(Pattern.compile("(?iu)^legend"),
            10, MIN_BULLETS, MIN_WORDS_PER_BULLET, MAX_WORDS_PER_BULLET,
            new LegendBodyRules.Profile(true, false, true, true));
    private DiagramLegendRules() { }

    public static List<String> validateLivingHtmlLegends(String markdown, String html) {
        return findings("docs/Living_Architecture_UI_API_doc_v1_0.html", WordLegendRules.staticHtml(markdown, html, PROFILE));
    }

    public static List<String> validateMarkdown(String relative, List<String> lines, int start) {
        return findings(relative, WordLegendRules.markdown(lines, start, PROFILE));
    }

    public static List<String> conciseBudget(String relative, MarkdownSource source, int firstLine, String diagnostic) {
        var legend = source.disclosures().stream()
                .filter(item -> item.start() == firstLine && item.closed() && !item.open())
                .findFirst().orElse(null);
        if (legend == null) return List.of();

        var body = LegendBodyRules.parse(String.join("\n", legend.body()), PROFILE.bullets());
        if (body.prose()) return List.of();

        int bullets = body.items().size();
        int longest = body.items().stream().mapToInt(DiagramLegendRules::visibleWords).max().orElse(0);
        if (bullets <= CONCISE_MAX_BULLETS && longest <= CONCISE_MAX_WORDS) return List.of();

        return List.of(relative + ':' + firstLine + ' ' + diagnostic + " observed " + bullets
                + " bullets and " + longest + " words in the longest item; keep 2–" + CONCISE_MAX_BULLETS
                + " direct bullets of 3–" + CONCISE_MAX_WORDS
                + " visible words. Explain arrow meaning, ownership and limits; link implementation detail from the owner guide.");
    }

    private static int visibleWords(String item) {
        String text = item.replaceAll("\\[([^]]+)]\\([^)]*\\)", "$1")
                .replaceAll("<[^>]*>", "").replaceAll("[*_`]+", "").strip();
        return text.isEmpty() ? 0 : text.split("\\s+").length;
    }

    public static List<String> findings(String relative, List<MarkdownChecks.Check> checks) {
        var result = new ArrayList<String>();
        for (var check : checks) {
            String observed = check.observed();
            if (check.code().equals("DOC-DIAGRAM-LEGEND-BULLETS"))
                observed = "explain the diagram with at least two concise unordered bullets inside its closed legend; use 3–45 visible words per item, covering relationships and ownership or limits, without prose paragraphs or literal substitutes";
            result.add(relative + ":" + check.line() + " " + check.code() + " " + observed);
        }
        return result;
    }
}
