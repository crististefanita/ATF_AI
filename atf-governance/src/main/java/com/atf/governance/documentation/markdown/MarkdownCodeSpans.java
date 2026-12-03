package com.atf.governance.documentation.markdown;

import java.util.List;

/** Legacy vocabulary over shared code-span facts; the common library owns lexical matching. */
public final class MarkdownCodeSpans {
    private MarkdownCodeSpans() { }

    public static List<String> withoutInlineCode(List<String> lines) {
        return atf.governance.markdown.MarkdownCodeSpans.withoutInlineCode(lines);
    }

    public static List<int[]> inlineCodeRanges(String source) {
        return atf.governance.markdown.MarkdownCodeSpans.ranges(source).stream()
                .map(span -> new int[] {span.opening(), span.contentStart(), span.contentEnd(), span.end()}).toList();
    }

    public static boolean escaped(String source, int index) {
        return atf.governance.markdown.MarkdownCodeSpans.escaped(source, index);
    }
}
