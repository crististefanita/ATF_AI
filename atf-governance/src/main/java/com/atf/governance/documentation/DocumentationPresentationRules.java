package com.atf.governance.documentation;

import com.atf.governance.GovernanceFiles;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Checks diagram presentation in maintained Markdown; semantic truth and rendered geometry require review. */
public final class DocumentationPresentationRules {
    private static final Pattern FENCE = Pattern.compile("^ {0,3}(`{3,}|~{3,})(.*)$");
    private static final Pattern FLOW = Pattern.compile("^(?:flowchart|graph)\\s+(LR|RL|TB|TD|BT)\\b");
    private static final Pattern NESTED_DIRECTION = Pattern.compile("^direction\\s+(LR|RL|TB|TD|BT)\\b");
    private static final Pattern DETAILS = Pattern.compile("(?i)^<details(?:\\s[^>]*)?>\\s*$");
    private static final Pattern SUMMARY = Pattern.compile("(?is)<summary\\b[^>]*>(.*?)</summary\\s*>");
    private static final Pattern NODE = Pattern.compile("\\b([A-Za-z_]\\w*)\\s*(?:\\[|\\{)\\s*\"([^\"\\r\\n]+)\"\\s*(?:]|})");

    private DocumentationPresentationRules() { }

    static List<String> validate(String relative, List<String> lines) {
        return validate(relative, lines, true);
    }

    /** Shared presentation checks without ATF_AI's module names or overview schema. */
    public static List<String> validatePortable(String relative, List<String> lines) {
        return validate(relative, lines, false);
    }

    private static List<String> validate(String relative, List<String> lines, boolean localModuleContracts) {
        List<String> findings = new ArrayList<>();
        String fence = null;
        boolean mermaid = false;
        boolean comment = false;
        int opening = 0;
        int headings = 0;
        int detailsDepth = 0;
        int diagramCount = 0;
        boolean module = localModuleContracts && GovernanceFiles.MODULES.stream().anyMatch(owner -> relative.equals(owner + "/README.md"));
        boolean packageNotes = module && !relative.equals("atf-tests/README.md");
        int packageAnchors = 0;
        boolean awaitingPackageDisclosure = false;
        List<String> body = new ArrayList<>();
        List<String> moduleOrientation = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            Matcher marker = FENCE.matcher(line);
            if (fence != null) {
                if (marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                        && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) {
                    if (mermaid) {
                        inspectDirection(relative, opening, body, findings);
                        findings.addAll(DiagramStyleRules.validate(relative, opening, body));
                        inspectLegend(relative, lines, index + 1, findings);
                        if (module) inspectModuleMap(relative, opening, body, findings);
                    }
                    fence = null;
                } else body.add(line);
                continue;
            }
            StringBuilder visible = new StringBuilder();
            int cursor = 0;
            while (cursor < line.length()) {
                int boundary = line.indexOf(comment ? "-->" : "<!--", cursor);
                if (boundary < 0) { if (!comment) visible.append(line.substring(cursor)); break; }
                if (!comment) visible.append(line, cursor, boundary);
                cursor = boundary + (comment ? 3 : 4);
                comment = !comment;
            }
            String text = visible.toString().strip();
            if (module && detailsDepth == 0 && !FENCE.matcher(text).matches()) moduleOrientation.add(text);
            if (awaitingPackageDisclosure && !text.isBlank()) {
                if (detailsDepth != 0 || !DETAILS.matcher(text).matches()
                        || DocumentationReadabilityRules.hasOpenAttribute(text.substring("<details".length())))
                    findings.add(relative + ":" + (index + 1) + " DOC-PACKAGE-DISCLOSURE keep the stable verification-packages anchor immediately before one closed disclosure; leave essential verification decisions visible");
                awaitingPackageDisclosure = false;
            }
            if (packageNotes && text.equals("<a id=\"verification-packages\"></a>")) {
                packageAnchors++;
                awaitingPackageDisclosure = true;
            }
            if (text.startsWith("## ")) headings++;
            if (DETAILS.matcher(text).matches()) detailsDepth++;
            if (text.matches("(?i)</details\\s*>")) detailsDepth = Math.max(0, detailsDepth - 1);
            marker = FENCE.matcher(visible);
            if (marker.matches()) {
                fence = marker.group(1);
                mermaid = marker.group(2).strip().equals("mermaid");
                if (mermaid && module && diagramCount++ == 0 && (headings != 1 || detailsDepth != 0))
                    findings.add(relative + ":" + (index + 1)
                            + " DOC-MODULE-OVERVIEW show the first map outside disclosures under the overview, before detailed ownership/configuration sections");
                opening = index + 1;
                body.clear();
            }
        }
        if (module) inspectModuleOrientation(relative, moduleOrientation, findings);
        if (module && diagramCount == 0) findings.add(relative + ":1 DOC-MODULE-OVERVIEW retain an open responsibility map under the overview");
        if (packageNotes && (packageAnchors != 1 || awaitingPackageDisclosure)) findings.add(relative + ":1 DOC-PACKAGE-DISCLOSURE retain exactly one real verification-packages anchor and its closed disclosure");
        return findings;
    }

    private static void inspectModuleOrientation(String relative, List<String> lines, List<String> findings) {
        String rule = relative + ":1 DOC-MODULE-ORIENTATION ";
        int section = -1;
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).startsWith("## ")) { section = index; break; }
        }
        MarkdownDocumentationRules.ModuleOrientationLabels labels = MarkdownDocumentationRules.moduleOrientationLabels(
                section >= 0 && lines.get(section).equals(MarkdownDocumentationRules.moduleOrientationLabels(true).heading));
        String heading = labels.heading;
        String alias = "<a id=\"at-a-glance\"></a>", legacy = "<a id=\"overview\"></a>";
        int technology = lines.indexOf("<a id=\"module-technologies\"></a>");
        boolean introduced = section > 0 && lines.subList(0, section).stream()
                .anyMatch(line -> !line.isBlank() && !line.startsWith("#") && !line.startsWith("<") && !line.startsWith("|"));
        if (section < 0 || !lines.get(section).equals(heading) || !introduced || technology <= section
                || lines.stream().filter(heading::equals).count() != 1
                || lines.stream().filter(alias::equals).count() != 1 || lines.indexOf(alias) >= section
                || lines.stream().filter(legacy::equals).count() != 1 || lines.indexOf(legacy) >= section) {
            findings.add(rule + "keep the visible purpose, stable overview/at-a-glance targets and first At a glance section before technology details");
            return;
        }
        List<String> keys = labels.keys;
        String header = labels.header;
        Map<String, String> rows = new LinkedHashMap<>();
        boolean malformed = false;
        for (String line : lines.subList(section + 1, technology)) {
            if (!line.startsWith("|") || line.equals(header) || line.matches("\\|[ :|\\-]+\\|")) continue;
            String[] cells = line.split("\\|", -1);
            if (cells.length != 4 || !keys.contains(cells[1].strip()) || cells[2].isBlank()
                    || rows.putIfAbsent(cells[1].strip(), cells[2].strip()) != null) malformed = true;
        }
        String suite = relative.equals("atf-governance/README.md") ? "framework-governance.xml" : "framework-local.xml";
        int table = lines.indexOf(header);
        boolean contiguous = table > section && table + 4 < technology
                && lines.get(table + 1).matches("\\|[ :|\\-]+\\|");
        for (int index = 0; contiguous && index < keys.size(); index++) {
            String[] cells = lines.get(table + index + 2).split("\\|", -1);
            contiguous = cells.length == 4 && cells[1].strip().equals(keys.get(index));
        }
        if (malformed || !contiguous || !new ArrayList<>(rows.keySet()).equals(keys)
                || lines.subList(section + 1, technology).stream().filter(header::equals).count() != 1
                || !rows.getOrDefault(keys.get(2), "").contains("](src/test/resources/suites/" + suite + ")")) {
            findings.add(rule + "show one two-column result, consumer boundary and linked owned-suite table before the technology disclosure");
        }
    }

    private static void inspectModuleMap(String relative, int opening, List<String> body, List<String> findings) {
        Map<String, String> nodes = new LinkedHashMap<>();
        for (int index = 0; index < body.size(); index++) {
            String line = body.get(index).strip();
            if (line.startsWith("%%")) continue;
            Matcher node = NODE.matcher(line);
            while (node.find()) {
                String label = node.group(2);
                String previous = nodes.putIfAbsent(node.group(1), label);
                if (previous != null && !previous.equals(label)) findings.add(relative + ":" + (opening + index + 1)
                        + " DOC-MODULE-DIAGRAM one node must retain one meaning: " + node.group(1));
                String[] rows = label.split("(?i)<br\\s*/?\\s*>", -1);
                boolean longLine = java.util.Arrays.stream(rows).map(value -> value.replaceAll("<[^>]*>", "").strip())
                        .anyMatch(value -> value.isBlank() || value.codePointCount(0, value.length()) > 24);
                if (rows.length > 2 || longLine) findings.add(relative + ":" + (opening + index + 1)
                        + " DOC-MODULE-DIAGRAM label for " + node.group(1)
                        + " exceeds two nonempty lines of 24 characters; name the responsibility briefly and explain exact classes in the legend or owner table");
            }
        }
        if (nodes.size() < 4 || nodes.size() > 8) findings.add(relative + ":" + opening
                + " DOC-MODULE-DIAGRAM observed " + nodes.size()
                + " explicitly labelled nodes; retain 4–8 meaningful responsibilities and move the class inventory to the owner table; then inspect actual rendering");
    }

    private static void inspectDirection(String relative, int line, List<String> body, List<String> findings) {
        boolean header = true;
        for (int offset = 0; offset < body.size(); offset++) {
            String statement = body.get(offset).strip();
            if (statement.isBlank() || statement.startsWith("%%")) continue;
            Matcher direction;
            String scope;
            if (header) {
                direction = FLOW.matcher(statement);
                // Sequence, state and class diagrams preserve their own semantic direction.
                if (!direction.find()) return;
                header = false;
                scope = "flow";
            } else {
                direction = NESTED_DIRECTION.matcher(statement);
                if (!direction.find()) continue;
                scope = "nested direction";
            }
            if (!direction.group(1).equals("LR")) {
                findings.add(relative + ":" + (line + offset + 1) + " DOC-DIAGRAM-ORIENTATION observed "
                        + direction.group(1) + " in " + scope
                        + "; use a compact LR flow for ownership, delivery or evidence; simplify the question before changing geometry");
            }
        }
    }

    private static void inspectLegend(String relative, List<String> lines, int start, List<String> findings) {
        int next = start;
        while (next < lines.size() && lines.get(next).isBlank()) next++;
        boolean valid = next < lines.size() && DETAILS.matcher(lines.get(next).strip()).matches()
                && !DocumentationReadabilityRules.hasOpenAttribute(lines.get(next).strip().substring("<details".length()));
        StringBuilder content = new StringBuilder();
        int depth = 0;
        boolean closed = false;
        if (valid) {
            for (int index = next; index < lines.size(); index++) {
                String value = lines.get(index).strip();
                if (value.matches("(?i)<details(?:\\s[^>]*)?>")) depth++;
                if (value.matches("(?i)</details\\s*>")) {
                    if (--depth == 0) { closed = true; break; }
                }
                content.append(value).append('\n');
            }
        }
        Matcher summary = SUMMARY.matcher(content);
        if (valid && closed && summary.find()) {
            String label = summary.group(1).replaceAll("<[^>]*>", "").strip();
            String explanation = content.substring(summary.end()).replaceAll("<[^>]*>", "").strip();
            valid = label.toLowerCase(java.util.Locale.ROOT).startsWith("legend") && label.length() > 9
                    && !explanation.isBlank();
        } else valid = false;
        if (!valid) findings.add(relative + ":" + (start + 1)
                + " DOC-DIAGRAM-DISCLOSURE the next block must be one closed legend with a descriptive summary and explanation; put arrows, responsibilities and omitted detail immediately below the diagram, before another paragraph or table");
    }
}
