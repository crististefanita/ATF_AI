package com.atf.governance.documentation.feedback;

import atf.governance.markdown.MarkdownCodeSpans;
import com.atf.governance.GovernanceFiles;
import com.atf.governance.documentation.MarkdownDocumentationRules;
import org.w3c.dom.Element;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Keeps current project guidance, pending feedback and captured review narratives distinct. */
public final class FeedbackDocumentationRules {
    private static final String MANIFEST = "artifacts/reviews/history.xml";
    private static final String ARCHIVE = "artifacts/reviews/history.zip";
    private static final int MAX_ENTRY_BYTES = 2 * 1024 * 1024;
    private static final int MAX_TOTAL_BYTES = 16 * 1024 * 1024;
    private static final Pattern FOREIGN_PROJECT = Pattern.compile("(?i)\\batf[-_ ]j[0-9]+\\b|\\bWhist\\b|\\bJ[0148]\\b");
    private static final Pattern COMPLETED = Pattern.compile("(?im)^Status:\\s*(?:VERIFIED|CLOSED|DONE|COMPLETED)\\b");
    private static final Pattern STATUS_EMPHASIS = Pattern.compile(
            "(?<![\\p{L}\\p{N}])(\\*{1,2}|_{1,2})(?=\\S)(.+?)(?<=\\S)\\1(?![\\p{L}\\p{N}])");
    private static final Pattern SCORECARD = Pattern.compile("(?im)^#{1,6}\\s+.*(?:compar|rank|rating|score)");

    private enum DocumentRole { PROJECT_GUIDE, PENDING_FEEDBACK }
    private enum ReviewLanguage {
        EN("en"), RO("ro");
        final String value;
        ReviewLanguage(String value) { this.value = value; }
        static boolean accepts(String value) {
            for (ReviewLanguage language : values()) if (language.value.equals(value)) return true;
            return false;
        }
    }

    private FeedbackDocumentationRules() { }

    public static List<String> validate(Path root) throws Exception {
        List<String> findings = new ArrayList<>();
        for (Path file : GovernanceFiles.files(root, ".md")) {
            String relative = GovernanceFiles.relative(root, file);
            DocumentRole role = relative.startsWith("docs/feedback/") ? DocumentRole.PENDING_FEEDBACK : DocumentRole.PROJECT_GUIDE;
            List<String> visible = MarkdownDocumentationRules.withoutFences(Files.readAllLines(file), root, file,
                    new ArrayList<>(), new HashSet<>());
            String prose = String.join("\n", MarkdownCodeSpans.withoutInlineCode(visible))
                    .replaceAll("(?s)<!--.*?(?:-->|\\z)", "")
                    .replaceAll("<[^>]*>", "").replaceAll("\\[([^]]+)]\\([^)]+\\)", "$1");
            if (FOREIGN_PROJECT.matcher(prose).find() && (role == DocumentRole.PROJECT_GUIDE || SCORECARD.matcher(prose).find())) {
                findings.add(relative + ":1 DOC-GUIDE-SCOPE explain this project's current contracts; retain foreign-project comparisons and ratings in captured review artifacts");
            }
            if (role == DocumentRole.PENDING_FEEDBACK && !relative.equals("docs/feedback/README.md")
                    && COMPLETED.matcher(STATUS_EMPHASIS.matcher(prose).replaceAll("$2")).find()) {
                findings.add(relative + ":1 DOC-FEEDBACK-SCOPE pending feedback cannot retain completed review narratives; promote stable rules and preserve the original review in artifacts");
            }
        }
        findings.addAll(validateArchive(root));
        return findings;
    }

    /** Verifies captured bytes and declared identities, not the historical narrative's assertions. */
    public static List<String> validateArchive(Path root) throws Exception {
        List<String> findings = new ArrayList<>();
        Path manifest = root.resolve(MANIFEST), archive = root.resolve(ARCHIVE);
        if (!Files.exists(manifest) && !Files.exists(archive)) return findings;
        try {
            if (!Files.isRegularFile(manifest) || !Files.isRegularFile(archive)) throw new IllegalArgumentException("missing archive/manifest pair");
            if (Files.size(archive) > MAX_TOTAL_BYTES) throw new IllegalArgumentException("compressed history exceeds its review boundary");
            Element document = GovernanceFiles.pom(manifest);
            if (!document.getTagName().equals("review-history") || !document.getAttribute("version").equals("1")
                    || !document.getAttribute("archive").equals("history.zip")) throw new IllegalArgumentException("unsupported history schema");
            if (!sha256(Files.readAllBytes(archive)).equals(document.getAttribute("sha256"))) throw new IllegalArgumentException("archive digest differs");
            Map<String, String> declared = declaredRecords(document);
            Set<String> seen = new HashSet<>();
            int total = 0;
            try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(archive))) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    String name = entry.getName();
                    if (entry.isDirectory() || !declared.containsKey(name) || !seen.add(name)) throw new IllegalArgumentException("undeclared or duplicate payload: " + name);
                    byte[] bytes = zip.readNBytes(MAX_ENTRY_BYTES + 1);
                    total += bytes.length;
                    if (bytes.length > MAX_ENTRY_BYTES || total > MAX_TOTAL_BYTES) throw new IllegalArgumentException("history size exceeds its review boundary");
                    if (!sha256(bytes).equals(declared.get(name))) throw new IllegalArgumentException("payload digest differs: " + name);
                }
            }
            Set<String> missing = new HashSet<>(declared.keySet());
            missing.removeAll(seen);
            if (!missing.isEmpty()) throw new IllegalArgumentException("declared payload is missing: " + missing);
        } catch (Exception invalid) {
            findings.add(MANIFEST + ":1 DOC-REVIEW-ARCHIVE " + invalid.getMessage() + "; restore the original captured bytes and their manifest");
        }
        return findings;
    }

    private static Map<String, String> declaredRecords(Element document) {
        Map<String, String> declared = new HashMap<>();
        for (Element record : GovernanceFiles.children(document, "record")) {
            String path = record.getAttribute("path"), language = record.getAttribute("language"), source = record.getAttribute("source-path");
            if (!ReviewLanguage.accepts(language) || !path.equals(language + '/' + source)
                    || !source.startsWith("docs/feedback/") || !source.endsWith(".md")
                    || source.contains("\\") || source.contains(":") || List.of(source.split("/", -1)).stream().anyMatch(part -> part.isBlank() || part.equals(".") || part.equals(".."))
                    || !record.getAttribute("source-revision").matches("[a-f0-9]{40}")
                    || !record.getAttribute("sha256").matches("[a-f0-9]{64}")
                    || declared.putIfAbsent(path, record.getAttribute("sha256")) != null) {
                throw new IllegalArgumentException("invalid or duplicate history record: " + path);
            }
        }
        if (declared.isEmpty()) throw new IllegalArgumentException("history requires declared records");
        return declared;
    }

    private static String sha256(byte[] bytes) throws Exception {
        StringBuilder hash = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes)) hash.append(String.format("%02x", value & 0xff));
        return hash.toString();
    }
}
