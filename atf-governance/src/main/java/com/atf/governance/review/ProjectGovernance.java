package com.atf.governance.review;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.atf.governance.review.ProjectReviewInputs.row;

/** JDK-only, read-only source review for an explicit foreign Maven project; does not execute its tests or plugins. */
public final class ProjectGovernance {
    private ProjectGovernance() { }

    public static void main(String[] args) {
        try {
            if (args.length == 2 && args[0].equals("--config")) {
                Map<String, String> options = ProjectReviewInputs.options(Path.of(args[1]));
                System.exit(run(Path.of(options.get("root")), Path.of(options.get("out"))));
                return;
            }
            if (args.length != 4 || !args[0].equals("--root") || !args[2].equals("--out"))
                throw new IllegalArgumentException("Use ProjectGovernance --root <project> --out <new-external-directory>, or --config <UTF-8-properties>; preserve earlier evidence.");
            System.exit(run(Path.of(args[1]), Path.of(args[3])));
        } catch (Exception invalid) {
            System.err.println("INCOMPLETE: " + invalid.getMessage() + " Repair hint: restore admitted inputs and select a fresh external output.");
            System.exit(2);
        }
    }

    /** Returns 0 for no candidates, 1 for review candidates, 2 for incomplete inspection. */
    public static int run(Path project, Path destination) throws Exception {
        Path root = ProjectReviewInputs.root(project), output = ProjectReviewInputs.output(root, destination);
        Map<String, String> source = new TreeMap<>();
        List<Map<String, Object>> findings = new ArrayList<>();
        List<Map<String, Object>> inventory = new ArrayList<>();
        String started = Instant.now().toString(), error = null;
        int exit = 2;
        try {
            source = ProjectReviewInputs.capture(root);
            Path snapshot = Files.createDirectory(output.resolve("source"));
            for (var entry : source.entrySet()) {
                Path file = snapshot.resolve(entry.getKey());
                Files.createDirectories(file.getParent());
                Files.writeString(file, entry.getValue(), StandardCharsets.UTF_8);
                inventory.add(row("path", entry.getKey(), "sha256", ProjectReviewInputs.sha(entry.getValue()),
                        "bytes", entry.getValue().getBytes(StandardCharsets.UTF_8).length));
            }
            // Parsing is independent of the selected project's dependencies, compiler plugins and annotation processors.
            findings.addAll(ProjectJavaRules.inspect(snapshot, source));
            for (var entry : source.entrySet()) if (entry.getKey().endsWith(".md")) {
                for (String diagnostic : ProjectDocumentationRules.inspect(snapshot, entry.getKey(), entry.getValue())) {
                    Matcher location = Pattern.compile("^(.+?):(\\d+)\\s+(DOC-[A-Z-]+)\\s+(.*)$", Pattern.DOTALL).matcher(diagnostic);
                    if (!location.matches()) throw new IllegalStateException("PORT-DIAGNOSTIC: unexpected shared rule output; preserve " + diagnostic);
                    findings.add(ProjectJavaRules.finding(location.group(3), location.group(1), Long.parseLong(location.group(2)),
                            location.group(4), "Review this document against its accepted baseline; " + location.group(4)));
                }
            }
            if (!source.equals(ProjectReviewInputs.capture(root))) throw new IllegalStateException("PORT-SOURCE-DRIFT: restore stable inputs and rerun into a new directory.");
            exit = findings.isEmpty() ? 0 : 1;
        } catch (Exception incomplete) {
            error = incomplete.getClass().getSimpleName() + ": " + incomplete.getMessage();
        }
        Map<String, Object> counts = new TreeMap<>();
        for (var finding : findings) counts.merge((String) finding.get("rule"), 1, (a, b) -> (Integer) a + (Integer) b);
        ProjectReviewInputs.write(output.resolve("source.json"), row("schema", 1, "root", root.toString(), "files", inventory,
                "generatedDirectoryNames", ProjectReviewInputs.GENERATED.stream().sorted().collect(java.util.stream.Collectors.toList()),
                "generatedDirectoryPolicy", "Prune generated names before an authored src boundary; keep output-named packages and resources below src. Git metadata is always excluded.",
                "excludedRootDirectories", ProjectReviewInputs.EXTERNAL.stream().sorted().collect(java.util.stream.Collectors.toList()),
                "scope", "UTF-8 Markdown and Java under a src segment, plus root pom.xml. Includes authored untracked files. No Git revision, dependency resolution, rendering, application or native-analyzer acceptance is inferred."));
        ProjectReviewInputs.write(output.resolve("review.json"), row("schema", 1, "status", exit == 2 ? "INCOMPLETE" : exit == 1 ? "REVIEW_REQUIRED" : "NO_CANDIDATES",
                "started", started, "finished", Instant.now().toString(), "exit", exit, "error", error, "ruleSet", "portable-project-review-v1",
                "environment", row("javaVersion", System.getProperty("java.version"), "javaVendor", System.getProperty("java.vendor"),
                        "os", System.getProperty("os.name"), "producerEntry", ProjectGovernance.class.getName()),
                "javaFiles", source.keySet().stream().filter(name -> name.endsWith(".java")).count(), "markdownFiles", source.keySet().stream().filter(name -> name.endsWith(".md")).count(),
                "findingsByRule", counts, "findings", findings, "limits", List.of("Advisory source review only; ATF_AI-specific schemas remain in its owned gate.",
                        "AST syntax uses the executing JDK; no symbol resolution or annotation processing.", "Language signals are bounded, not full translation or identifier-language proof.",
                        "No rendering, native detector execution, foreign test execution or universal quality score.")));
        return exit;
    }
}
