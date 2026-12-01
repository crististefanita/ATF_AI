package com.atf.governance.review;

import com.atf.governance.documentation.DocumentationPresentationRules;
import com.atf.governance.documentation.DocumentationReadabilityRules;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reuses reader contracts while keeping foreign project schemas outside the local ATF gate. */
final class ProjectDocumentationRules {
    private ProjectDocumentationRules() { }

    static List<String> inspect(Path root, String relative, String text) {
        List<String> lines = List.of(text.split("\\R", -1));
        List<String> findings = new ArrayList<>(DocumentationReadabilityRules.validate(root, root.resolve(relative), lines));
        findings.addAll(DocumentationPresentationRules.validatePortable(relative, lines));
        return findings;
    }
}
