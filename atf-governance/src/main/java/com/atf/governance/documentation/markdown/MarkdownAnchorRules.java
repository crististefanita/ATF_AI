package com.atf.governance.documentation.markdown;

import java.util.List;
import java.util.Set;

/** Compatibility API; navigation targets are indexed by the shared Markdown implementation. */
public final class MarkdownAnchorRules {
    private MarkdownAnchorRules() { }

    public static Set<String> anchors(List<String> lines) {
        return atf.governance.documentation.links.MarkdownAnchorIndex.anchors(lines);
    }
}
