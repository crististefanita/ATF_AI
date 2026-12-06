package com.atf.governance.documentation.diagram;

import atf.governance.documentation.diagram.LegendBodyRules;
import atf.governance.documentation.diagram.WordLegendRules;
import atf.governance.documentation.links.MarkdownLinkSyntax;
import atf.governance.documentation.profiled.DiagramSupportRules;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
    private static final Pattern REFERENCE_LABEL = Pattern.compile("(?iu)^(?:References|Referin\u021be)(?=\\s|[\u2014\u2013:-]|$)");
    // The existing word-based profile retains the legend length and reading budgets.
    private static final DiagramSupportRules.SupportProfile REFERENCE_SUPPORT = new DiagramSupportRules.SupportProfile(
            Pattern.compile("(?iu)^Legend(?:\u0103)?(?=\\s|[\u2014\u2013:-]|$)"),
            REFERENCE_LABEL, MIN_BULLETS, Integer.MAX_VALUE, Integer.MAX_VALUE, true, true);

    private DiagramLegendRules() { }

    public static List<String> validateLivingHtmlLegends(String markdown, String html) {
        return findings("docs/Living_Architecture_UI_API_doc_v1_0.html", WordLegendRules.staticHtml(markdown, html, PROFILE));
    }

    public static List<String> validateMarkdown(String relative, List<String> lines, int start) {
        return findings(relative, WordLegendRules.markdown(lines, start, PROFILE));
    }

    public static List<MarkdownChecks.Check> inspectSupport(MarkdownSource source, Set<String> requiredRoutes) {
        var shared = DiagramSupportRules.support(source, REFERENCE_SUPPORT);
        if (!shared.isEmpty()) return shared;

        var panels = source.disclosures().stream().filter(item -> item.depth() == 0).toList();
        var legend = panels.getFirst();
        var references = panels.stream().filter(item -> REFERENCE_LABEL.matcher(item.label()).find()).toList();
        if (references.size() != 1 || !panels.get(1).equals(references.getFirst())) {
            return referenceFinding(legend.end() + 1, "the diagram needs one References disclosure immediately after its legend",
                    "Keep the legend and source links in separate closed disclosures beside the diagram.");
        }

        var reference = references.getFirst();
        boolean gap = source.visibleLines().subList(legend.end(), reference.start() - 1).stream()
                .anyMatch(line -> !line.isBlank())
                || source.blocks().stream().anyMatch(block -> block.start() > legend.end() && block.start() < reference.start());
        if (gap) {
            return referenceFinding(reference.start(), "the References disclosure is separated from its legend",
                    "Move the References disclosure directly after its legend, before other text or examples.");
        }

        var routes = MarkdownLinkSyntax.extract(reference.body(), MarkdownLinkSyntax.Mode.INLINE_ONLY, false, true)
                .targets().stream().map(link -> link.destination()).collect(Collectors.toSet());
        if (routes.isEmpty() || !routes.containsAll(requiredRoutes)) {
            return referenceFinding(reference.start(), "the References disclosure lacks its visible owner links",
                    requiredRoutes.isEmpty() ? "Link a source or proof owner outside comments, code and images."
                            : "Restore these owner links: " + requiredRoutes.stream().sorted().toList());
        }
        return List.of();
    }

    private static List<MarkdownChecks.Check> referenceFinding(int line, String observed, String hint) {
        return List.of(new MarkdownChecks.Check("DOC-REFERENCES", line, observed, hint));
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
