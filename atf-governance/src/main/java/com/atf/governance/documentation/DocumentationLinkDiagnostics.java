package com.atf.governance.documentation;

import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import atf.governance.documentation.links.DocumentationLocalLinks;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Maps shared link findings to this reactor’s stable diagnostics. */
public final class DocumentationLinkDiagnostics {
    private DocumentationLinkDiagnostics() { }

    static void validateMarkdown(Path root, Path file, List<String> lines, List<String> violations) {
        var shared = new ArrayList<Violation>();
        DocumentationLocalLinks.validate(file, root, lines,
                DocumentationLocalLinks.Profile.references(), shared);
        addLinkFindings(shared, violations);
    }

    public static void validateTarget(Path root, Path file, int index, String target, List<String> violations) {
        var shared = new ArrayList<Violation>();
        DocumentationLocalLinks.validateTarget(file, root, index + 1, target,
                DocumentationLocalLinks.Profile.references(), shared);
        addLinkFindings(shared, violations);
    }

    private static void addLinkFindings(List<Violation> findings, List<String> violations) {
        for (var finding : findings) {
            String code = finding.code().equals("DOC-README-ANCHOR") ? "DOC-ANCHOR" : "DOC-LINK";
            String observed = finding.finding().replace("local link points to missing HTML fragment:", "missing HTML fragment:")
                    .replace("local link points to missing target:", "missing target:");
            violations.add(finding.file().toString().replace('\\', '/') + ":" + finding.line() + ' ' + code + ' ' + observed);
        }
    }

}
