package com.atf.governance.documentation.markdown;

import java.util.ArrayList;
import java.util.List;

/** Shared code-span boundaries preserve source offsets across lines. */
public final class MarkdownCodeSpans {
    private MarkdownCodeSpans() { }

    /** Code spans may use any matching backtick run and may cross a line boundary. */
    public static List<String> withoutInlineCode(List<String> lines) {
        String source = String.join("\n", lines);
        StringBuilder visible = new StringBuilder(source);
        for (int[] span : inlineCodeRanges(source)) {
            for (int index = span[0]; index < span[3]; index++) {
                if (source.charAt(index) != '\n') visible.setCharAt(index, ' ');
            }
        }
        return List.of(visible.toString().split("\n", -1));
    }

    public static List<int[]> inlineCodeRanges(String source) {
        List<int[]> spans = new ArrayList<>();
        for (int cursor = 0; cursor < source.length();) {
            if (source.charAt(cursor) != '`' || escaped(source, cursor)) { cursor++; continue; }
            int opening = cursor;
            while (cursor < source.length() && source.charAt(cursor) == '`') cursor++;
            int length = cursor - opening;
            int search = cursor;
            int end = -1, contentEnd = -1;
            while (search < source.length()) {
                if (source.charAt(search) != '`') { search++; continue; }
                int run = search;
                while (search < source.length() && source.charAt(search) == '`') search++;
                if (search - run == length) { end = search; contentEnd = run; break; }
            }
            if (end < 0) continue;
            spans.add(new int[] {opening, cursor, contentEnd, end});
            cursor = end;
        }
        return spans;
    }

    public static boolean escaped(String source, int index) {
        int backslashes = 0;
        while (index > 0 && source.charAt(--index) == '\\') backslashes++;
        return backslashes % 2 != 0;
    }

}
