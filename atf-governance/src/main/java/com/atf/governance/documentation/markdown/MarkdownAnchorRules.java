package com.atf.governance.documentation.markdown;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Indexes supported heading/HTML targets without treating literal examples as navigation. */
public final class MarkdownAnchorRules {
    private static final Pattern FENCE = Pattern.compile("^ {0,3}(`{3,}|~{3,})(.*)$");
    private static final Pattern HEADING = Pattern.compile("^ {0,3}#{1,6}\\s+(.+?)\\s*#*\\s*$");
    private static final Pattern EXPLICIT = Pattern.compile("<(?:a|h[1-6])\\b[^>]*(?:id|name)=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

    private MarkdownAnchorRules() { }

    public static Set<String> anchors(List<String> lines) {
        Projection visible = project(lines);
        Set<String> anchors = new HashSet<>();
        Set<String> headingAnchors = new HashSet<>();
        Map<String, Integer> duplicates = new HashMap<>();
        for (int index = 0; index < visible.headings.size(); index++) {
            String explicitLine = visible.explicit.get(index);
            Matcher explicit = EXPLICIT.matcher(explicitLine);
            while (explicit.find()) {
                if (!MarkdownCodeSpans.escaped(explicitLine, explicit.start())) anchors.add(explicit.group(1));
            }
            Matcher heading = HEADING.matcher(visible.headings.get(index));
            if (!heading.matches()) continue;
            String slug = heading.group(1).toLowerCase(Locale.ROOT)
                    .replaceAll("\\[([^]]+)]\\([^)]+\\)", "$1")
                    .replaceAll("<[^>]+>", "").replaceAll("[^\\p{L}\\p{N} _-]", "")
                    .strip().replace(' ', '-');
            int duplicate = duplicates.getOrDefault(slug, 0);
            String unique = duplicate == 0 ? slug : slug + '-' + duplicate;
            while (headingAnchors.contains(unique)) unique = slug + '-' + (++duplicate);
            duplicates.put(slug, duplicate + 1);
            headingAnchors.add(unique);
            anchors.add(unique);
        }
        return anchors;
    }

    private static Projection project(List<String> lines) {
        String source = String.join("\n", lines);
        char[] headings = source.toCharArray();
        char[] explicit = source.toCharArray();
        String fence = null;
        int cursor = 0;
        while (cursor < source.length()) {
            int lineStart = source.lastIndexOf('\n', cursor - 1) + 1;
            int newline = source.indexOf('\n', cursor);
            int lineEnd = newline < 0 ? source.length() : newline;
            if (cursor == lineStart) {
                Matcher marker = FENCE.matcher(source.substring(cursor, lineEnd));
                if (fence != null || marker.matches()) {
                    if (fence == null) fence = marker.group(1);
                    else if (marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                            && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) fence = null;
                    mask(headings, cursor, lineEnd);
                    mask(explicit, cursor, lineEnd);
                    cursor = newline < 0 ? lineEnd : lineEnd + 1;
                    continue;
                }
            }
            if (source.startsWith("<!--", cursor) && !MarkdownCodeSpans.escaped(source, cursor)) {
                int close = source.indexOf("-->", cursor + 4);
                int end = close < 0 ? source.length() : close + 3;
                mask(headings, cursor, end);
                mask(explicit, cursor, end);
                cursor = end;
                continue;
            }
            if (source.charAt(cursor) == '`' && !MarkdownCodeSpans.escaped(source, cursor)) {
                List<int[]> spans = MarkdownCodeSpans.inlineCodeRanges(source.substring(cursor));
                if (!spans.isEmpty() && spans.get(0)[0] == 0) {
                    int end = cursor + spans.get(0)[3];
                    mask(explicit, cursor, end);
                    if (!HEADING.matcher(source.substring(lineStart, lineEnd)).matches()) mask(headings, cursor, end);
                    else if (newline >= 0 && newline < end) mask(headings, newline + 1, end);
                    cursor = end;
                    continue;
                }
            }
            cursor++;
        }
        return new Projection(new String(headings), new String(explicit));
    }

    private static void mask(char[] text, int start, int end) {
        for (int index = start; index < end; index++) if (text[index] != '\n') text[index] = ' ';
    }

    private static final class Projection {
        private final List<String> headings;
        private final List<String> explicit;

        private Projection(String headings, String explicit) {
            this.headings = Arrays.asList(headings.split("\n", -1));
            this.explicit = Arrays.asList(explicit.split("\n", -1));
        }
    }
}
