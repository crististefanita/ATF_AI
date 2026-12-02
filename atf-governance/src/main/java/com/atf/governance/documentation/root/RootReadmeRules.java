package com.atf.governance.documentation.root;

import com.atf.governance.GovernanceFiles;
import com.atf.governance.documentation.MarkdownDocumentationRules;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.atf.governance.documentation.MarkdownDocumentationRules.FENCE;
import static com.atf.governance.documentation.MarkdownDocumentationRules.LINK;
import static com.atf.governance.documentation.MarkdownDocumentationRules.anchors;
import static com.atf.governance.documentation.MarkdownDocumentationRules.canonicalRootHeading;
import static com.atf.governance.documentation.MarkdownDocumentationRules.isTableRow;
import static com.atf.governance.documentation.MarkdownDocumentationRules.isTableSeparator;
import static com.atf.governance.documentation.MarkdownDocumentationRules.readmeEdition;
import static com.atf.governance.documentation.MarkdownDocumentationRules.tableCells;
import static com.atf.governance.documentation.MarkdownDocumentationRules.withoutFences;
import static com.atf.governance.documentation.MarkdownDocumentationRules.withoutInlineCode;

/** Owns root README orientation and navigation; shared Markdown parsing remains in its facade. */
public final class RootReadmeRules {
    private RootReadmeRules() { }

    public static List<String> visibleRootReadme(Path root, Path file, List<String> findings) throws Exception {
        return withoutFences(List.of(maskRootComments(Files.readString(file)).split("\\R", -1)),
                root, file, findings, new HashSet<>());
    }

    public static List<String> validateAtAGlance(Path root) throws Exception {
        List<String> findings = new ArrayList<>();
        Path file = root.resolve("README.md");
        String rule = "README.md:1 DOC-README-AT-A-GLANCE ";
        if (!Files.isRegularFile(file)) return List.of(rule + "missing root orientation");
        List<String> lines = visibleRootReadme(root, file, findings);
        String heading = MarkdownDocumentationRules.moduleOrientationLabels(readmeEdition(root, findings).equals("ro")).heading();
        List<Integer> sections = new ArrayList<>(), orientations = new ArrayList<>(), aliases = new ArrayList<>();
        int depth = 0;
        int[] depths = new int[lines.size()];
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).strip();
            depths[index] = depth;
            if (line.matches("##\\s+.*")) sections.add(index);
            if (line.equals(heading)) orientations.add(index);
            if (line.equals("<a id=\"at-a-glance\"></a>")) aliases.add(index);
            Matcher tags = Pattern.compile("</?details\\b[^>]*>", Pattern.CASE_INSENSITIVE).matcher(withoutInlineCode(List.of(line)).get(0));
            while (tags.find()) depth += tags.group().startsWith("</") ? -1 : 1;
        }
        if (orientations.size() != 1 || sections.isEmpty() || !orientations.get(0).equals(sections.get(0))
                || depths[orientations.get(0)] != 0 || aliases.size() != 1
                || aliases.get(0) >= orientations.get(0) || depths[aliases.get(0)] != 0
                || lines.subList(0, sections.get(0)).stream().anyMatch(line -> line.contains("<details"))) {
            findings.add(rule + "use one open first " + heading + " with its stable at-a-glance target, before disclosures");
            return findings;
        }
        int start = orientations.get(0) + 1, end = sections.size() > 1 ? sections.get(1) : lines.size();
        Overview overview = rootOverview(lines);
        int map = -1;
        for (int index = start; index + 1 < end; index++) {
            if (tableCells(lines.get(index)).stream().map(MarkdownDocumentationRules::canonicalModuleHeader)
                    .collect(Collectors.toList()).equals(List.of("Module", "Responsibility"))
                    && isTableSeparator(lines.get(index + 1))) { map = index; break; }
        }
        if (!overview.orientation || !overview.moduleMap || !overview.technologySection || map < 0
                || lines.subList(start, map).stream().anyMatch(line -> line.contains("<details"))) {
            findings.add(rule + "keep the single open two-column module map before technology detail inside orientation");
            return findings;
        }
        String prose = lines.subList(start, map).stream().map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("<")).collect(Collectors.joining(" "));
        int words = prose.isBlank() ? 0 : prose.split("\\s+").length;
        if (words < 8 || words > 60) findings.add(rule + "introduce purpose and ownership in 8–60 words before the module map");
        return findings;
    }

    private static String maskRootComments(String source) {
        Matcher comments = Pattern.compile("(?s)<!--.*?(?:-->|\\z)").matcher(source);
        StringBuffer visible = new StringBuffer();
        while (comments.find()) comments.appendReplacement(visible,
                Matcher.quoteReplacement(comments.group().replaceAll("[^\\r\\n]", " ")));
        comments.appendTail(visible);
        return visible.toString();
    }

    /** Projects visible orientation once for the root-map and technology guards. */
    public static Overview rootOverview(List<String> lines) {
        List<String> expected = GovernanceFiles.MODULES.stream()
                .map(module -> "[" + module + "](" + module + "/README.md)").collect(Collectors.toList());
        int technology = lines.size();
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).strip().equals("<a id=\"technology-stack\"></a>")) { technology = index; break; }
        }
        String section = "", firstSection = "";
        int depth = 0, maps = 0;
        boolean moduleMap = false, technologySection = false;
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).strip();
            Matcher details = Pattern.compile("(?i)<(/?)details\\b[^>]*>")
                    .matcher(withoutInlineCode(List.of(line)).get(0));
            while (details.find()) depth = details.group(1).isEmpty() ? depth + 1 : Math.max(0, depth - 1);
            if (index == technology) technologySection = depth == 0 && section.equals("## At a glance");
            if (depth == 0 && line.matches("^##\\s+.*")) {
                section = canonicalRootHeading(line.replaceFirst("^##\\s+", "## "));
                if (firstSection.isEmpty()) firstSection = section;
            }
            if (index + 1 >= lines.size() || !tableCells(line).stream()
                    .map(MarkdownDocumentationRules::canonicalModuleHeader).collect(Collectors.toList())
                    .equals(List.of("Module", "Responsibility")) || !isTableSeparator(lines.get(index + 1))) continue;
            maps++;
            List<String> modules = new ArrayList<>();
            int row = index + 2;
            while (row < lines.size() && isTableRow(lines.get(row))) {
                List<String> cells = tableCells(lines.get(row));
                modules.add(cells.size() == 2 && !cells.get(1).isBlank() ? cells.get(0).strip() : "");
                row++;
            }
            if (depth == 0 && section.equals("## At a glance") && index < technology && row <= technology)
                moduleMap = modules.equals(expected);
        }
        return new Overview(firstSection.equals("## At a glance"), moduleMap && maps == 1, technologySection);
    }

    public static final class Overview {
        public final boolean orientation;
        public final boolean moduleMap;
        public final boolean technologySection;
        private Overview(boolean orientation, boolean moduleMap, boolean technologySection) {
            this.orientation = orientation;
            this.moduleMap = moduleMap;
            this.technologySection = technologySection;
        }
    }

    /** Receives the shared parser's example-presence fact; placement is a root-reader contract. */
    public static List<String> validate(Path root, List<String> visible, List<String> source, boolean hasCompilableExamples) {
        Path file = root.resolve("README.md");
        List<String> violations = new ArrayList<>();
        Pattern editionBranch = Pattern.compile("(?i)(?<![a-z0-9])main[_-]\\s*ro(?![a-z0-9])");
        Pattern encodedAscii = Pattern.compile("%[0-9a-fA-F]{2}");
        for (int index = 0; index < source.size(); index++) {
            String line = source.get(index);
            // Normalize ASCII branch identifiers even beside a literal percent sign.
            line += " " + encodedAscii.matcher(line).replaceAll(match -> Matcher.quoteReplacement(
                    String.valueOf((char) Integer.parseInt(match.group().substring(1), 16))));
            if (editionBranch.matcher(line).find()) {
                violations.add(location(root, file, index) + "DOC-README-EDITION keep translated-branch references in the edition guide, not the root orientation page");
            }
        }
        Set<String> requiredSections = Set.of("the-design-in-one-view", "how-a-check-runs",
                "how-to-choose-a-consumer-route", "build-and-verify", "read-by-task");
        Set<String> foundSections = anchors(visible);
        for (String section : requiredSections) {
            if (!foundSections.contains(section)) {
                violations.add(location(root, file, 0) + "DOC-README-ROUTE keep the root guide's orientation, execution, consumer-choice, verification and reading-map sections");
                break;
            }
        }

        String document = String.join("\n", visible).replace('\\', '/');
        if (!visibleFeedbackRoute(source)) {
            violations.add(location(root, file, 0) + "DOC-README-FEEDBACK keep a visible direct link to docs/feedback/README.md in the project maintenance story; comments, examples and collapsed details are not the entry route");
        }
        for (String route : List.of("atf-playwright/README.md#consumer-example",
                "atf-selenium/README.md#consumer-example", "docs/Architecture.md", "docs/testing/Testing.md")) {
            if (!document.contains(route)) {
                violations.add(location(root, file, 0) + "DOC-README-ROUTE route detailed provider examples and verification to their owner guides; missing " + route);
            }
        }
        if (hasCompilableExamples) {
            violations.add(location(root, file, 0) + "DOC-README-EXAMPLE-PLACEMENT keep compilable provider examples in their adapter READMEs; use the root guide for orientation and routes");
        }

        Overview overview = rootOverview(List.of(maskRootComments(String.join("\n", visible)).split("\n", -1)));
        if (!overview.orientation) {
            violations.add(location(root, file, 0) + "DOC-README-ORIENTATION start with a visible At a glance section before secondary details");
        }
        if (!overview.moduleMap) {
            violations.add(location(root, file, 0) + "DOC-README-MODULE-TABLE keep one visible two-column seven-module map in At a glance before the technology disclosure");
        }

        Set<String> diagramSections = rootDiagramSections(source);
        for (String required : List.of("the-design-in-one-view", "how-a-check-runs")) {
            if (!diagramSections.contains(required)) {
                violations.add(location(root, file, 0) + "DOC-README-DIAGRAM keep the module dependency map under the design section and the API/UI execution flow under the check-run section");
            }
        }
        return violations;
    }

    private static boolean visibleFeedbackRoute(List<String> source) {
        String fence = null;
        int details = 0;
        for (String line : maskRootComments(String.join("\n", source)).split("\n", -1)) {
            Matcher marker = FENCE.matcher(line);
            if (fence != null) {
                if (marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                        && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) fence = null;
                continue;
            }
            if (marker.matches()) { fence = marker.group(1); continue; }
            String text = line.strip();
            if (text.matches("(?i)<details(?:\\s[^>]*)?>.*")) details++;
            if (details == 0) {
                Matcher link = LINK.matcher(withoutInlineCode(List.of(text)).get(0));
                while (link.find()) {
                    String target = link.group(1).replace("<", "").replace(">", "").split("#", 2)[0];
                    while (target.startsWith("./")) target = target.substring(2);
                    if (target.equals("docs/feedback/README.md")) return true;
                }
            }
            if (text.matches("(?i).*</details\\s*>.*")) details = Math.max(0, details - 1);
        }
        return false;
    }

    private static Set<String> rootDiagramSections(List<String> source) {
        Set<String> found = new HashSet<>();
        String section = "";
        String fence = null;
        Pattern levelTwo = Pattern.compile("^ {0,3}##\\s+(.+?)\\s*#*\\s*$");
        for (String line : source) {
            Matcher marker = FENCE.matcher(line);
            if (fence == null) {
                Matcher heading = levelTwo.matcher(canonicalRootHeading(line));
                if (heading.matches()) section = headingSlug(heading.group(1));
                if (marker.matches()) {
                    if (marker.group(2).strip().equals("mermaid")
                            && Set.of("the-design-in-one-view", "how-a-check-runs").contains(section)) {
                        found.add(section);
                    }
                    fence = marker.group(1);
                }
            } else if (marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                    && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) {
                fence = null;
            }
        }
        return found;
    }

    private static String headingSlug(String heading) {
        return heading.toLowerCase(Locale.ROOT)
                .replaceAll("\\[([^]]+)]\\([^)]+\\)", "$1")
                .replaceAll("<[^>]+>", "").replaceAll("[^\\p{L}\\p{N} _-]", "")
                .strip().replace(' ', '-');
    }

    private static String location(Path root, Path file, int zeroBasedLine) {
        return GovernanceFiles.relative(root, file) + ':' + (zeroBasedLine + 1) + ' ';
    }
}
