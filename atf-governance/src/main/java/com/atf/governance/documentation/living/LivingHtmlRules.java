package com.atf.governance.documentation.living;

import com.atf.governance.documentation.DocumentationLinkDiagnostics;
import com.atf.governance.documentation.DocumentationPresentationRules;
import atf.governance.documentation.links.MarkdownLinkSyntax;
import atf.governance.markdown.MarkdownSource;
import atf.governance.publication.PublishedLibrary;
import com.atf.governance.documentation.living.LivingPrincipleRules.LivingColumn;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;

import static com.atf.governance.documentation.living.LivingPrincipleRules.LIVING;
import static com.atf.governance.documentation.living.LivingPrincipleRules.LIVING_PRINCIPLE_COUNT;
import static com.atf.governance.documentation.living.LivingPrincipleRules.RETAINED_PRINCIPLES_ANCHOR;

/** Owns the HTML companion’s source binding, navigation and retained-principle projection. */
public final class LivingHtmlRules {
    private LivingHtmlRules() { }

    public static void validatePair(Path root, String edition, List<String> violations) throws Exception {
        Path markdown = root.resolve(LIVING + ".md");
        Path htmlFile = root.resolve(LIVING + ".html");
        if (!Files.isRegularFile(markdown) || !Files.isRegularFile(htmlFile)) return;
        String canonical = Files.readString(markdown).replace("\r\n", "\n");
        String html = Files.readString(htmlFile);
        violations.addAll(DocumentationPresentationRules.validateLivingHtmlLegends(canonical, html));
        if (!html.matches("(?is).*<html\\b[^>]*\\blang=[\"']" + edition + "[\"'].*")) {
            violations.add(LIVING + ".html:1 DOC-PAIR HTML language must match the declared documentation edition");
        }
        if (!meta(html, "atf-source").equals(markdown.getFileName().toString())
                || !meta(html, "atf-source-sha256").equals(PublishedLibrary.sha256(canonical.getBytes(StandardCharsets.UTF_8)))) {
            violations.add(LIVING + ".html:1 DOC-PAIR source metadata/hash is missing or stale");
        }
        List<String> mdHeadings = new ArrayList<>();
        List<String> visible = MarkdownSource.parse(canonical).visibleLines();
        for (String line : visible) {
            Matcher heading = DocumentationPresentationRules.HEADING.matcher(line);
            if (heading.matches()) mdHeadings.add(normalizeHeading(heading.group(1)));
        }
        List<String> htmlHeadings = new ArrayList<>();
        Matcher heading = Pattern.compile("(?is)<h[1-6]\\b[^>]*>(.*?)</h[1-6]\\s*>").matcher(html);
        while (heading.find()) htmlHeadings.add(normalizeHeading(heading.group(1)));
        if (!mdHeadings.equals(htmlHeadings)) violations.add(LIVING + ".html:1 DOC-PAIR keep the ordered section map synchronized with Markdown");
        Set<String> htmlAnchors = new HashSet<>();
        Matcher anchor = Pattern.compile("(?is)\\bid=[\"']([^\"']+)[\"']").matcher(html);
        while (anchor.find()) {
            if (!htmlAnchors.add(anchor.group(1))) violations.add(LIVING + ".html:1 DOC-PAIR duplicate HTML anchor " + anchor.group(1));
        }
        Matcher link = Pattern.compile("(?is)\\b(?:href|src)\\s*=\\s*[\"']([^\"']+)[\"']").matcher(html);
        while (link.find()) {
            String target = link.group(1);
            if (target.startsWith("#")) {
                if (!htmlAnchors.contains(target.substring(1))) violations.add(LIVING + ".html:1 DOC-PAIR missing HTML anchor " + target);
            } else DocumentationLinkDiagnostics.validateTarget(root, htmlFile, 0, target, violations);
        }
    }

    /** Compare declared table projection only; matching text/hrefs cannot establish application acceptance. */
    public static List<String> validateProjection(String markdown, String html) throws Exception {
        List<String> findings = new ArrayList<>();
        String prefix = LIVING + ".html:1 DOC-LIVING-PRINCIPLES HTML ";
        List<String> visible = MarkdownSource.parse(markdown.replace("\r\n", "\n")).visibleLines();
        Map<String, String[]> expected = new LinkedHashMap<>();
        boolean section = false;
        boolean headingSeen = false;
        for (String sourceLine : visible) {
            String line = sourceLine.strip();
            if (line.equals(RETAINED_PRINCIPLES_ANCHOR)) { section = true; continue; }
            if (!section) continue;
            if (line.matches("^#{1,3}\\s+.*")) { if (headingSeen) break; headingSeen = true; }
            if (!line.matches("^\\|\\s*LD-[^|]*\\|.*")) continue;
            String[] cells = line.split("\\|", -1);
            if (cells.length != LivingColumn.values().length + 2 || expected.put(LivingColumn.ID.markdown(cells).strip(), cells) != null) {
                findings.add(prefix + "projection requires a unique six-column Markdown principle map");
                return findings;
            }
        }
        if (expected.size() != LIVING_PRINCIPLE_COUNT) {
            findings.add(prefix + "projection requires the complete twelve-row Markdown principle map");
            return findings;
        }
        LivingHtmlProjection projection = new LivingHtmlProjection();
        new ParserDelegator().parse(new StringReader(html), projection, true);
        if (projection.headings != 1) {
            findings.add(prefix + "require one retained-principles heading outside literal examples");
            return findings;
        }
        Set<String> seen = new HashSet<>();
        for (List<LivingHtmlCell> cells : projection.rows) {
                String id = cells.get(0).text.toString().strip();
                if (!expected.containsKey(id)) { findings.add(prefix + "unknown principle " + id); continue; }
                if (!seen.add(id)) findings.add(prefix + "duplicate " + id);
                if (cells.size() != LivingColumn.values().length) { findings.add(prefix + id + " requires six projected columns"); continue; }
                String[] sourceCells = expected.get(id);
                for (LivingColumn column : LivingColumn.values()) {
                    String sourceText = normalizeHeading(column.markdown(sourceCells)
                            .replaceAll("\\[([^\\]]+)]\\([^)]+\\)", "$1"));
                    String actualText = cells.get(column.htmlIndex).text.toString().replaceAll("\\s+", " ").strip();
                    if (!sourceText.equals(actualText)) {
                        findings.add(prefix + id + " " + column.description + " differs from Markdown; expected="
                                + sourceText + "; observed=" + actualText);
                    }
                    if (column == LivingColumn.IMPLEMENTATION || column == LivingColumn.CHECK) {
                        List<String> sourceLinks = new ArrayList<>();
                        Matcher links = MarkdownLinkSyntax.INLINE.matcher(column.markdown(sourceCells));
                        while (links.find()) sourceLinks.add(links.group(1).strip());
                        List<String> actualLinks = cells.get(column.htmlIndex).links;
                        if (!sourceLinks.equals(actualLinks)) findings.add(prefix + id + " " + column.description
                                + " hrefs differ from Markdown; expected=" + sourceLinks + "; observed=" + actualLinks);
                    }
                }
        }
        for (String id : expected.keySet()) if (!seen.contains(id)) findings.add(prefix + "missing " + id);
        return findings;
    }

    private static final class LivingHtmlCell {
        private final StringBuilder text = new StringBuilder();
        private final List<String> links = new ArrayList<>();
    }

    /** Narrow JDK HTML callbacks for the rendered six-column table, not a general HTML5 validator. */
    private static final class LivingHtmlProjection extends HTMLEditorKit.ParserCallback {
        private static final Set<String> LITERAL = Set.of("pre", "code", "script", "style", "textarea");
        private final List<List<LivingHtmlCell>> rows = new ArrayList<>();
        private List<LivingHtmlCell> row;
        private LivingHtmlCell cell;
        private int headings;
        private int literalDepth;
        private boolean section;

        @Override
        public void handleStartTag(HTML.Tag tag, MutableAttributeSet attributes, int position) {
            String name = tag.toString();
            if (LITERAL.contains(name) && !(name.equals("code") && cell != null && literalDepth == 0)) {
                literalDepth++;
                return;
            }
            if (literalDepth > 0) return;
            if (name.matches("h[1-3]")) {
                boolean selected = name.equals("h3") && "retained-principles".equals(attributes.getAttribute(HTML.Attribute.ID));
                if (selected) headings++;
                section = selected;
            }
            if (!section) return;
            if (name.equals("tr")) { row = new ArrayList<>(); cell = null; }
            else if (name.equals("td") && row != null) { cell = new LivingHtmlCell(); row.add(cell); }
            else if (name.equals("a") && cell != null) {
                Object href = attributes.getAttribute(HTML.Attribute.HREF);
                if (href != null) cell.links.add(href.toString());
            }
        }

        @Override
        public void handleEndTag(HTML.Tag tag, int position) {
            String name = tag.toString();
            if (LITERAL.contains(name) && literalDepth > 0) { literalDepth--; return; }
            if (literalDepth > 0 || !section) return;
            if (name.equals("td")) cell = null;
            else if (name.equals("tr")) {
                if (row != null && !row.isEmpty()) rows.add(row);
                row = null;
                cell = null;
            }
        }

        @Override
        public void handleText(char[] data, int position) {
            if (section && literalDepth == 0 && cell != null) cell.text.append(data);
        }
    }

    private static String meta(String html, String name) {
        Matcher meta = Pattern.compile("(?is)<meta\\b[^>]*\\bname=[\"']" + Pattern.quote(name)
                + "[\"'][^>]*\\bcontent=[\"']([^\"']*)[\"'][^>]*>").matcher(html);
        return meta.find() ? meta.group(1) : "";
    }

    private static String normalizeHeading(String value) {
        return value.replaceAll("<[^>]+>", "").replace("`", "")
                .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'").replaceAll("\\s+", " ").strip();
    }

}
