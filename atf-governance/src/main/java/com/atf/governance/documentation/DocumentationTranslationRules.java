package com.atf.governance.documentation;

import atf.governance.documentation.html.EditionFiles;
import atf.governance.documentation.html.HtmlEditionRules;
import atf.governance.documentation.html.TranslationProjection;
import atf.governance.documentation.html.TranslationReviewRules;
import com.atf.governance.GovernanceFiles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Local language/schema ownership; projection, comparison and source binding use shared mechanisms. */
final class DocumentationTranslationRules {
    static final String REVIEW = "docs/governance/translation-review.xml";
    private static final int MEANINGFUL_WORDS = 12;
    private static final HtmlEditionRules.Profile LIVING_PROFILE = new HtmlEditionRules.Profile(true, true, true, true, true);
    private DocumentationTranslationRules() { }

    static List<String> validateLanguage(Path root) throws Exception {
        var failures = new ArrayList<String>();
        if (!MarkdownDocumentationRules.readmeEdition(root, failures).equals("ro")) return failures;
        for (var finding : TranslationProjection.inspectLanguage(documents(root),
                MarkdownDocumentationRules.languageMarkers(), MEANINGFUL_WORDS)) failures.add(render(finding, ""));
        return failures;
    }

    static List<String> validatePair(Path englishRoot, Path romanianRoot) throws Exception {
        var failures = new ArrayList<String>();
        for (var finding : TranslationProjection.inspectPair(documents(englishRoot), documents(romanianRoot), MEANINGFUL_WORDS))
            failures.add(render(finding, ""));
        failures.addAll(validateReview(englishRoot));
        failures.addAll(validateReview(romanianRoot));
        return failures;
    }

    static List<String> validateReview(Path root) throws Exception {
        var failures = new ArrayList<String>();
        String edition = MarkdownDocumentationRules.readmeEdition(root, failures);
        Path review = root.resolve(REVIEW);
        if (!Files.isRegularFile(review)) return List.of(REVIEW + ":1 DOC-TRANSLATION-REVIEW missing complete source-bound bilingual review declaration");
        var documents = documents(root);
        String living = MarkdownDocumentationRules.LIVING + ".html";
        if (Files.isRegularFile(root.resolve(living))) documents.put(living, Files.readString(root.resolve(living)));
        try {
            var digests = new LinkedHashMap<String, String>();
            for (var document : documents.entrySet()) digests.put(document.getKey(), digest(document.getValue()));
            var profile = new TranslationReviewRules.Profile("translation-review",
                    Map.of("version", "1", "method", "source-grounded-full-text"), Set.of("reviewer"), Set.of("retrieval-sha256"),
                    "document", "path", Map.of("status", "REVIEWED", "checks", "language meaning conditions facts links diagrams disclosures"),
                    Map.of("en", "en-sha256", "ro", "ro-sha256"), edition);
            for (var finding : TranslationReviewRules.inspect(GovernanceFiles.pom(review), digests, profile)) failures.add(render(finding, REVIEW));
        } catch (Exception invalid) {
            failures.add(REVIEW + ":1 DOC-TRANSLATION-REVIEW unreadable review XML; preserve the original diagnostic and repair its schema");
        }
        return failures;
    }

    static List<String> validateHtmlParity(Path english, Path romanian) throws Exception {
        var failures = new ArrayList<String>();
        for (var check : HtmlEditionRules.inspect(Files.readString(english), Files.readString(romanian), LIVING_PROFILE))
            failures.add(MarkdownDocumentationRules.LIVING + ".html:" + check.line() + ' ' + check.code() + ' ' + check.observed() + "; " + check.hint());
        return failures;
    }

    static List<String> proseBlocks(String source) { return TranslationProjection.proseBlocks(source); }

    static String digest(String source) throws Exception { return TranslationProjection.digest(source); }

    private static Map<String, String> documents(Path root) throws Exception {
        var documents = new LinkedHashMap<String, String>();
        for (Path file : GovernanceFiles.files(root, ".md")) documents.put(GovernanceFiles.relative(root, file), Files.readString(file));
        return documents;
    }

    private static String render(EditionFiles.Finding finding, String fallback) {
        var check = finding.check();
        return (finding.path().isBlank() ? fallback : finding.path()) + ':' + check.line() + ' ' + check.code()
                + ' ' + check.observed() + "; " + check.hint();
    }
}
