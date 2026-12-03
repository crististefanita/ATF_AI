package com.atf.governance.documentation;

import com.atf.governance.GovernanceFiles;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Checks visible guide prose and command disclosure; historical issue prose retains its evidence form. */
public final class DocumentationReadabilityRules {
    private static final int MAX_ORIENTATION_SENTENCES = 3;
    private static final int MAX_PARAGRAPH_WORDS = 100;
    private static final int MAX_SENTENCE_WORDS = 45;
    private static final Pattern MAVEN = Pattern.compile(
            "^\\s*(?:(?:PS[^>]*>|\\$|>)\\s*)?(?:&\\s*)?(?:\\.?(?:/|\\\\))?mvnw?(?:\\.cmd|\\.bat)?(?:\\s|$)",
            Pattern.CASE_INSENSITIVE);
    private static final Set<String> SHELL_LANGUAGES = Set.of(
            "powershell", "pwsh", "bash", "sh", "shell", "console", "cmd", "bat", "zsh");

    private DocumentationReadabilityRules() { }

    /** Strategy-specific presentation checks; source truth and semantic review remain separate obligations. */
    static List<String> validateTestingStrategy(List<String> lines) {
        List<String> findings = new ArrayList<>();
        String relative = GovernanceFiles.TESTING_STRATEGY;
        boolean matrix = false;
        boolean matrixHeadingSeen = false;
        int flowcharts = 0;
        Map<String, Integer> lanes = new LinkedHashMap<>();
        for (String lane : List.of("API", "Playwright", "Selenium")) lanes.put(lane, 0);
        var source = atf.governance.markdown.MarkdownSource.parse(String.join("\n", lines));
        for (var block : source.blocks()) {
            String language = block.language().strip().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
            List<String> body = List.of(block.body().split("\n", -1));
            if (SHELL_LANGUAGES.contains(language)) for (int line = 0; line < body.size(); line++) {
                if (MAVEN.matcher(body.get(line)).find()) findings.add(relative + ":" + (block.start() + line + 1)
                        + " DOC-STRATEGY-SCOPE move executable Maven recipes to Testing_Commands.md; keep proof selection and evidence limits in the strategy");
            }
            if (!language.equals("mermaid") || source.lines().get(block.start() - 1).depth() != 0) continue;
            var graph = atf.governance.markdown.MermaidGraph.parse(block.body());
            if (Set.of("flowchart", "graph").contains(graph.type())) {
                flowcharts++;
                if (!graph.direction().equals("LR")) findings.add(relative + ":" + (block.start() + 1)
                        + " DOC-STRATEGY-FLOW observed " + graph.direction()
                        + "; use flowchart LR for the strategy's sequential or provider map; shorten labels and explain arrows in the adjacent legend");
            }
            if (graph.directions().stream().anyMatch(direction -> !direction.equals("LR")))
                findings.add(relative + ":" + (block.start() + 1)
                        + " DOC-STRATEGY-FLOW a nested direction reverses the horizontal strategy map; keep its flow LR");
        }
        for (var visible : source.lines()) {
            int index = visible.number() - 1;
            String line = visible.text().strip();
            if (visible.depth() > 0) continue;
            if (line.equals("<a id=\"test-design-contracts\"></a>")) {
                matrix = true;
                matrixHeadingSeen = false;
            } else if (line.startsWith("## ") && matrix) {
                if (matrixHeadingSeen) matrix = false;
                else matrixHeadingSeen = true;
            } else if (matrix && line.startsWith("|")) {
                List<String> cells = atf.governance.markdown.MarkdownSource.tableCells(line);
                String lane = cells.isEmpty() ? "" : cells.get(0).strip();
                if (!lanes.containsKey(lane)) continue;
                lanes.put(lane, lanes.get(lane) + 1);
                // Four corresponding columns keep source ownership, observable oracle and proof limit together.
                if (cells.size() != 4 || !cells.get(1).matches(".*\\[[^]]+][(][^)]+[)].*")
                        || cells.get(2).isBlank() || cells.get(3).isBlank()) {
                    findings.add(relative + ":" + (index + 1) + " DOC-STRATEGY-LANES " + lane
                            + " needs four columns: lane, linked design owner, observable oracle, proof limit; names in unrelated prose do not supply this comparison");
                }
            }
        }
        if (flowcharts == 0) findings.add(relative + ":1 DOC-STRATEGY-FLOW include a horizontal Mermaid strategy flow with an adjacent legend");
        for (Map.Entry<String, Integer> lane : lanes.entrySet()) {
            if (lane.getValue() != 1) findings.add(relative + ":1 DOC-STRATEGY-LANES observed " + lane.getValue()
                    + " rows for " + lane.getKey() + "; under test-design-contracts compare API, Playwright and Selenium exactly once with linked design owner, observable oracle and proof limit");
        }
        return findings;
    }

    /** Prose covers maintained operational guides except historical issue records; command checks cover both. */
    private static final atf.governance.documentation.readability.ReadabilityRules.Profile PROFILE =
            new atf.governance.documentation.readability.ReadabilityRules.Profile(MAX_ORIENTATION_SENTENCES,
                    MAX_PARAGRAPH_WORDS, MAX_SENTENCE_WORDS, SHELL_LANGUAGES, MAVEN, 2,
                    Pattern.compile("(?i)(?:more\\s+details|more\\s+commands)"), "README orientation and the testing strategy");

    public static List<String> validate(Path root, Path file, List<String> originalLines) {
        String relative = GovernanceFiles.relative(root, file);
        boolean inspectProse = !relative.startsWith("docs/feedback/") || relative.equals("docs/feedback/README.md");
        boolean orientation = relative.equals(GovernanceFiles.TESTING_STRATEGY) || file.getFileName().toString().equalsIgnoreCase("README.md");
        return atf.governance.documentation.readability.ReadabilityRules.inspect(originalLines, PROFILE, inspectProse, orientation).stream()
                .map(check -> relative + ':' + check.line() + ' ' + check.code() + ' ' + check.observed() + "; " + check.hint())
                .collect(Collectors.toList());
    }

    public static boolean hasOpenAttribute(String attributes) {
        return atf.governance.documentation.readability.ReadabilityRules.hasOpenAttribute(attributes);
    }

}
