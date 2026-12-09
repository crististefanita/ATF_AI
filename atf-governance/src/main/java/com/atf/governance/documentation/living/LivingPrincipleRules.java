package com.atf.governance.documentation.living;

import atf.governance.documentation.links.MarkdownLinkSyntax;
import atf.governance.markdown.MarkdownSource;
import com.atf.governance.GovernanceFiles;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;

/** Owns the canonical principle rows and their implementation and verification routes. */
public final class LivingPrincipleRules {
    public static final String LIVING = "docs/Living_Architecture_UI_API_doc_v1_0";

    private LivingPrincipleRules() { }

    public static final int LIVING_PRINCIPLE_COUNT = 12;
    public static final String RETAINED_PRINCIPLES_ANCHOR = "<a id=\"retained-principles\"></a>";
    private static final String CLEANUP_PRINCIPLE = "LD-11";
    private static final String CLEANUP_PROOF_GAP = "ACCOUNT_DELETION_NOT_IMPLEMENTED";

    private enum LivingState {
        MAINTAINED, PARTIAL;

        static LivingState parse(String value) {
            return Arrays.stream(values()).filter(state -> state.name().equals(value)).findFirst().orElse(null);
        }
    }

    /** Explicit positions preserve the published table schema independently of enum order. */
    enum LivingColumn {
        ID(0, "ID"), INTENT(1, "intent"), IMPLEMENTATION(2, "implementation"),
        CHECK(3, "check"), STATE(4, "state"), PROOF_BOUNDARY(5, "proof boundary");

        final int htmlIndex;
        final String description;

        LivingColumn(int htmlIndex, String description) {
            this.htmlIndex = htmlIndex;
            this.description = description;
        }

        String markdown(String[] cells) { return cells[htmlIndex + 1]; }
    }

    /** A bounded source/check map; MAINTAINED is not an inferred execution or coverage verdict. */
    public static List<String> validate(Path root, String markdown) throws Exception {
        List<String> findings = new ArrayList<>();
        Path file = root.resolve(LIVING + ".md");
        List<String> lines = MarkdownSource.parse(markdown.replace("\r\n", "\n")).visibleLines();
        List<Integer> markers = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).strip().equals(RETAINED_PRINCIPLES_ANCHOR)) markers.add(index);
        }
        if (markers.size() != 1) {
            findings.add(LIVING + ".md:1 DOC-LIVING-PRINCIPLES require one retained-principles anchor, found " + markers.size());
            return findings;
        }
        Set<String> required = new LinkedHashSet<>();
        for (int index = 1; index <= LIVING_PRINCIPLE_COUNT; index++) required.add(String.format(Locale.ROOT, "LD-%02d", index));
        Set<String> seen = new HashSet<>();
        boolean headingSeen = false;
        for (int index = markers.get(0) + 1; index < lines.size(); index++) {
            String line = lines.get(index).strip();
            if (line.matches("^#{1,3}\\s+.*")) {
                if (headingSeen) break;
                headingSeen = true;
            }
            if (!line.matches("^\\|\\s*LD-[^|]*\\|.*")) continue;
            String[] cells = line.split("\\|", -1);
            String id = LivingColumn.ID.markdown(cells).strip();
            String prefix = location(root, file, index) + "DOC-LIVING-PRINCIPLES " + id + " ";
            if (!required.contains(id)) findings.add(prefix + "unknown principle " + id);
            if (!seen.add(id)) findings.add(prefix + "duplicate " + id);
            if (cells.length != LivingColumn.values().length + 2) {
                findings.add(prefix + "requires six declared table columns");
                continue;
            }
            if (LivingColumn.INTENT.markdown(cells).isBlank() || LivingColumn.PROOF_BOUNDARY.markdown(cells).isBlank()) findings.add(prefix + "requires an intent and explicit proof boundary");
            if (id.equals("LD-02") && !LivingColumn.INTENT.markdown(cells).contains("UIActions")) {
                findings.add(prefix + "preserve the UIActions interaction owner");
            }
            if (id.equals("LD-03") && (!LivingColumn.INTENT.markdown(cells).contains("Selenium") || !LivingColumn.INTENT.markdown(cells).contains("Playwright"))) {
                findings.add(prefix + "preserve the Selenium/Playwright wait distinction");
            }
            if (id.equals("LD-04") && (!LivingColumn.INTENT.markdown(cells).contains("WaitUtils")
                    || !LivingColumn.PROOF_BOUNDARY.markdown(cells).contains("WaitUtils") || !LivingColumn.PROOF_BOUNDARY.markdown(cells).contains("FAIL"))) {
                findings.add(prefix + "preserve WaitUtils observation and enclosing verdict ownership");
            }
            String declaredState = LivingColumn.STATE.markdown(cells).strip();
            LivingState state = LivingState.parse(declaredState);
            if (state == null) {
                findings.add(prefix + "unsupported state " + declaredState + "; source/check routes cannot infer execution or complete coverage");
            }
            if (id.equals(CLEANUP_PRINCIPLE) && (state != LivingState.PARTIAL
                    || !LivingColumn.PROOF_BOUNDARY.markdown(cells).contains(CLEANUP_PROOF_GAP))) {
                findings.add(prefix + "LD-11 cleanup remains PARTIAL with ACCOUNT_DELETION_NOT_IMPLEMENTED until its owner supplies independent deletion proof");
            }
            validatePrincipleRoutes(root, file, LivingColumn.IMPLEMENTATION.markdown(cells), false, prefix, findings);
            validatePrincipleRoutes(root, file, LivingColumn.CHECK.markdown(cells), true, prefix, findings);
        }
        for (String id : required) if (!seen.contains(id)) {
            findings.add(LIVING + ".md:1 DOC-LIVING-PRINCIPLES missing " + id + "; restore its source/check owners and proof boundary");
        }
        return findings;
    }

    private static void validatePrincipleRoutes(Path root, Path file, String cell,
                                                boolean check, String prefix, List<String> findings) throws Exception {
        Matcher links = MarkdownLinkSyntax.INLINE.matcher(cell);
        int count = 0;
        while (links.find()) {
            count++;
            String target = links.group(1).strip();
            boolean valid = target.endsWith(".java") && !target.contains("\\")
                    && !target.matches("^[A-Za-z][A-Za-z0-9+.-]*:.*") && !target.startsWith("/");
            Path destination = null;
            if (valid) {
                try {
                    destination = file.getParent().resolve(decode(target)).normalize();
                    valid = destination.toAbsolutePath().startsWith(root.toAbsolutePath().normalize())
                            && Files.isRegularFile(destination)
                            && destination.toRealPath().startsWith(root.toRealPath());
                } catch (IllegalArgumentException invalid) {
                    valid = false;
                }
            }
            if (valid) {
                String relative = GovernanceFiles.relative(root, destination);
                valid = relative.contains("/src/main/java/") || relative.contains("/src/test/java/");
                if (check) valid = relative.contains("/src/test/java/")
                        && destination.getFileName().toString().matches(".*Tests?\\.java")
                        && Files.readString(destination).contains("@Test");
            }
            if (!valid) findings.add(prefix + (check ? "check route must name an existing Java test source: "
                    : "implementation route is not an owned existing Java source: ") + target);
        }
        if (count == 0) findings.add(prefix + (check ? "check route must name an existing Java test source"
                : "implementation route is not an owned existing Java source"));
    }

    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    private static String location(Path root, Path file, int zeroBasedLine) {
        return GovernanceFiles.relative(root, file) + ':' + (zeroBasedLine + 1) + ' ';
    }
}
