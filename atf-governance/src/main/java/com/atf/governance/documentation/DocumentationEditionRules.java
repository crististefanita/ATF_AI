package com.atf.governance.documentation;

import atf.core.json.JsonDocuments;
import atf.governance.documentation.html.EditionFiles;
import atf.governance.documentation.html.HtmlEditionRules;
import com.atf.governance.GovernanceFiles;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import static com.atf.governance.documentation.MarkdownDocumentationRules.EDITION;
import static com.atf.governance.documentation.MarkdownDocumentationRules.LIVING;
import static com.atf.governance.documentation.MarkdownDocumentationRules.readmeEdition;

/** Local edition settings and path classification; complete comparison is shared. */
final class DocumentationEditionRules {
    private static final String MATRIX_PROFILE = "config/atf-native-test-matrix.json";

    private DocumentationEditionRules() { }

    static List<String> validateReadmeParity(Path englishRoot, Path romanianRoot) throws Exception {
        var violations = new ArrayList<String>();
        if (!readmeEdition(englishRoot, violations).equals("en") || !readmeEdition(romanianRoot, violations).equals("ro"))
            violations.add("DOC-EDITION-PAIR expected English source and Romanian destination");
        var english = inventory(englishRoot);
        var romanian = inventory(romanianRoot);
        var markdown = english.keySet().stream().filter(name -> name.endsWith(".md")).collect(Collectors.toSet());
        validateMatrixPresentation(english.get(MATRIX_PROFILE), romanian.get(MATRIX_PROFILE), violations);
        var profile = new EditionFiles.Profile(Set.of(EDITION, MATRIX_PROFILE), markdown,
                Map.of(LIVING + ".html", new HtmlEditionRules.Profile(true, true, true, true, true)),
                DocumentationEditionRules::textFile);
        for (var finding : EditionFiles.inspect(english, romanian, profile)) violations.add(render(finding));
        return violations;
    }

    private static void validateMatrixPresentation(Path english, Path romanian, List<String> violations) {
        if (english == null || romanian == null) return; // The shared inventory rejects a profile present in only one edition.
        try {
            if (nativeSelections(english, "en").equals(nativeSelections(romanian, "ro"))) return;
        } catch (IOException invalidProfile) {
            violations.add(MATRIX_PROFILE + ":1 DOC-EDITION-CONTENT " + invalidProfile.getMessage());
            return;
        }
        violations.add(MATRIX_PROFILE + ":1 DOC-EDITION-CONTENT Native matrix selections differ between editions");
    }

    private static ObjectNode nativeSelections(Path path, String language) throws IOException {
        if (!(JsonDocuments.read(Files.readString(path)) instanceof ObjectNode profile)
                || !profile.path("language").asText().equals(language))
            throw new IOException("Declare the matrix presentation language " + language);
        profile.remove("language");
        return profile;
    }

    private static Map<String, Path> inventory(Path root) throws Exception {
        var files = new TreeMap<String, Path>();
        for (Path file : GovernanceFiles.files(root, "")) files.put(GovernanceFiles.relative(root, file), file);
        return files;
    }

    private static boolean textFile(String relative) {
        return relative.matches(".*\\.(?:java|xml|properties|md|html|json|ya?ml|txt|css|js|mjs|cjs|svg)$")
                || Set.of(".gitignore", ".gitattributes").contains(relative)
                || relative.contains("/META-INF/services/");
    }

    private static String render(EditionFiles.Finding finding) {
        var check = finding.check();
        return finding.path() + ':' + check.line() + ' ' + check.code() + ' ' + check.observed()
                + "; " + check.hint();
    }
}
