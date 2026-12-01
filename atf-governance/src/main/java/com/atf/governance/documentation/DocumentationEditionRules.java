package com.atf.governance.documentation;

import com.atf.governance.GovernanceFiles;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import static com.atf.governance.documentation.MarkdownDocumentationRules.EDITION;
import static com.atf.governance.documentation.MarkdownDocumentationRules.FENCE;
import static com.atf.governance.documentation.MarkdownDocumentationRules.HEADING;
import static com.atf.governance.documentation.MarkdownDocumentationRules.LINK;
import static com.atf.governance.documentation.MarkdownDocumentationRules.LIVING;
import static com.atf.governance.documentation.MarkdownDocumentationRules.REFERENCE_DEFINITION;
import static com.atf.governance.documentation.MarkdownDocumentationRules.TABLE_NUMBER;
import static com.atf.governance.documentation.MarkdownDocumentationRules.anchors;
import static com.atf.governance.documentation.MarkdownDocumentationRules.inlineCodeRanges;
import static com.atf.governance.documentation.MarkdownDocumentationRules.readmeEdition;
import static com.atf.governance.documentation.MarkdownDocumentationRules.withoutInlineCode;

/** Owns paired path, structure, technical fact and source identity checks; language review has a separate owner. */
final class DocumentationEditionRules {
    private DocumentationEditionRules() { }

    /** Compare materialized editions without Git, browser execution or runtime changes. */
    static List<String> validateReadmeParity(Path englishRoot, Path romanianRoot) throws Exception {
        List<String> violations = new ArrayList<>();
        if (!readmeEdition(englishRoot, violations).equals("en") || !readmeEdition(romanianRoot, violations).equals("ro")) {
            violations.add("DOC-EDITION-PAIR expected English source and Romanian destination");
        }
        Map<String, Path> english = new java.util.TreeMap<>();
        Map<String, Path> romanian = new java.util.TreeMap<>();
        for (Path file : GovernanceFiles.files(englishRoot, "")) english.put(GovernanceFiles.relative(englishRoot, file), file);
        for (Path file : GovernanceFiles.files(romanianRoot, "")) romanian.put(GovernanceFiles.relative(romanianRoot, file), file);
        Set<String> inventory = new java.util.TreeSet<>(english.keySet());
        inventory.addAll(romanian.keySet());
        for (String relative : inventory) {
            if (!english.containsKey(relative) || !romanian.containsKey(relative)) {
                violations.add(relative + ": DOC-EDITION-INVENTORY both editions need the same project paths");
                continue;
            }
            if (relative.equals(EDITION)) continue;
            Path en = english.get(relative), ro = romanian.get(relative);
            if (relative.endsWith(".md")) {
                List<String> enLines = Files.readAllLines(en), roLines = Files.readAllLines(ro);
                List<String> enContract = readmeContract(enLines), roContract = readmeContract(roLines);
                if (!enContract.equals(roContract)) {
                    int mismatch = 0;
                    while (mismatch < Math.min(enContract.size(), roContract.size())
                            && enContract.get(mismatch).equals(roContract.get(mismatch))) mismatch++;
                    violations.add(relative + ": DOC-EDITION-PARITY preserve structure, commands, links and diagram topology; contract item="
                            + (mismatch + 1) + "; EN=" + contractItem(enContract, mismatch) + "; RO=" + contractItem(roContract, mismatch));
                }
                List<String> enFacts = readmeProtectedFacts(enLines), roFacts = readmeProtectedFacts(roLines);
                if (!enFacts.equals(roFacts)) {
                    int mismatch = 0;
                    while (mismatch < Math.min(enFacts.size(), roFacts.size())
                            && enFacts.get(mismatch).equals(roFacts.get(mismatch))) mismatch++;
                    violations.add(relative + ": DOC-EDITION-FACTS preserve inline code and numeric table facts; first differing protected item="
                            + (mismatch + 1) + "; English items=" + enFacts.size() + "; Romanian items=" + roFacts.size());
                }
                Set<String> missingAnchors = new java.util.TreeSet<>(anchors(enLines));
                missingAnchors.removeAll(anchors(roLines));
                if (!missingAnchors.isEmpty()) {
                    violations.add(relative + ": DOC-EDITION-ANCHOR retain English heading anchors as compatibility aliases; missing=" + missingAnchors);
                }
            } else if (relative.equals(LIVING + ".html")) {
                violations.addAll(DocumentationTranslationRules.validateHtmlParity(en, ro));
            } else {
                byte[] enBytes = Files.readAllBytes(en), roBytes = Files.readAllBytes(ro);
                if (!java.util.Arrays.equals(enBytes, roBytes)) {
                    boolean text = relative.matches(".*\\.(?:java|xml|properties|md|html|json|ya?ml|txt|css|js|mjs|cjs|svg)$")
                            || Set.of(".gitignore", ".gitattributes").contains(relative)
                            || relative.contains("/META-INF/services/");
                    if (!text || !Files.readString(en).replace("\r\n", "\n")
                            .equals(Files.readString(ro).replace("\r\n", "\n"))) {
                        violations.add(relative + ": DOC-EDITION-CONTENT only maintained documentation translations and the edition setting may differ");
                    }
                }
            }
        }
        return violations;
    }

    private static String contractItem(List<String> contract, int index) {
        if (index >= contract.size()) return "<end>";
        String item = contract.get(index);
        return '"' + item.substring(0, Math.min(item.length(), 160)) + '"';
    }

    private static List<String> readmeContract(List<String> lines) {
        List<String> result = new ArrayList<>();
        String fence = null, language = "";
        boolean paragraph = false;
        for (String line : lines) {
            Matcher candidate = FENCE.matcher(line);
            if (candidate.matches() && (fence == null || (candidate.group(1).charAt(0) == fence.charAt(0)
                    && candidate.group(1).length() >= fence.length() && candidate.group(2).isBlank()))) {
                if (fence == null) { fence = candidate.group(1); language = candidate.group(2).strip(); result.add("fence:" + language); }
                else { fence = null; result.add("end-fence"); }
                paragraph = false;
            } else if (fence != null) {
                String content = line;
                if (language.equals("mermaid") && !line.strip().startsWith("%%")) {
                    content = content.replaceAll("(\\w+)\\[(?:\"(?:\\\\.|[^\"\\\\])*\"|[^\\[\\](){}/\\\\\"]+)]", "$1[label]")
                            .replaceAll("(\\w+)\\{[^{}\\r\\n]*}", "$1{label}").replaceAll("\\|[^|]+\\|", "|label|")
                            .replaceAll("-\\. [^.]+ \\.->", "-. label .->")
                            .replaceAll("(participant \\w+ as ).+", "$1label").replaceAll("(->>|-->>)(\\w+):.*", "$1$2:label");
                }
                result.add("code:" + content);
            } else if (line.strip().matches("<a\\s+(?:id|name)=.*</a>")) {
                // Compatibility aliases preserve incoming links without adding another prose section.
            } else {
                Matcher heading = HEADING.matcher(line);
                String shape = heading.matches() ? "heading:" + line.strip().indexOf(' ')
                        : line.strip().startsWith("|") ? "table:" + line.chars().filter(value -> value == '|').count()
                        : line.strip().matches("(?:[-+*]|\\d+[.)])\\s+.*") ? "list:" + line.replaceAll("\\S.*", "")
                                + line.strip().split("\\s+", 2)[0].replaceAll("\\d+", "n")
                        : line.strip().matches("(?i)</?(?:details|summary)\\b.*") ? line.replaceAll(">.*<", "><")
                        : line.isBlank() ? "" : "paragraph";
                if (!shape.equals("paragraph") || !paragraph) result.add(shape);
                paragraph = shape.equals("paragraph");
                Matcher link = LINK.matcher(line);
                while (link.find()) result.add("link:" + link.group(1));
                Matcher reference = REFERENCE_DEFINITION.matcher(line);
                if (reference.matches()) result.add("reference:" + (reference.group(2) == null ? reference.group(3) : reference.group(2)));
            }
        }
        return result;
    }

    /** Translation changes prose, not technical code spans or quantities in corresponding table rows. */
    private static List<String> readmeProtectedFacts(List<String> lines) {
        List<String> visible = new ArrayList<>();
        String fence = null;
        for (String line : lines) {
            Matcher marker = FENCE.matcher(line);
            if (fence == null && marker.matches()) { fence = marker.group(1); visible.add(""); }
            else if (fence != null && marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                    && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) { fence = null; visible.add(""); }
            else visible.add(fence == null ? line : "");
        }
        String source = String.join("\n", visible);
        List<String> facts = new ArrayList<>();
        for (int[] span : inlineCodeRanges(source)) {
            String payload = source.substring(span[1], span[2]).replace('\n', ' ');
            if (payload.startsWith(" ") && payload.endsWith(" ") && !payload.isBlank()) {
                payload = payload.substring(1, payload.length() - 1);
            }
            facts.add("inline:" + payload);
        }
        int row = 0;
        for (String line : withoutInlineCode(visible)) {
            if (!line.stripLeading().startsWith("|")) continue;
            row++;
            Matcher number = TABLE_NUMBER.matcher(line);
            while (number.find()) facts.add("table-row:" + row + ":number:" + number.group());
        }
        return facts;
    }

}
