package com.atf.governance.review;

import com.atf.governance.JavaSourceScanner;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.JavacTask;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;

/** AST syntax and bounded review candidates; metrics do not establish semantic cohesion or a language oracle. */
final class ProjectJavaRules {
    private static final Pattern ROMANIAN = Pattern.compile("(?iu)\\b(?:pentru|păstrează|pastreaza|verificare|rularea|configurația|configuratia|adaugă|adauga|șterge|sterge|jucătorul|jucatorul|fără|fara)\\b|[ășțĂȘȚ]");
    private ProjectJavaRules() { }

    static List<Map<String, Object>> inspect(Path snapshot, Map<String, String> source) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IllegalStateException("PORT-JDK: use a complete JDK with the compiler module.");
        List<Path> paths = new ArrayList<>();
        List<Map<String, Object>> findings = new ArrayList<>();
        Map<String, List<Declaration>> packages = new LinkedHashMap<>();
        for (var entry : source.entrySet()) if (entry.getKey().endsWith(".java")) {
            paths.add(snapshot.resolve(entry.getKey()));
            String lexicalComments = JavaSourceScanner.commentsOnly(entry.getValue());
            Matcher comments = ROMANIAN.matcher(lexicalComments);
            while (comments.find()) {
                long line = 1 + lexicalComments.substring(0, comments.start()).chars().filter(value -> value == '\n').count();
                findings.add(finding("PORT-JAVA-LANGUAGE", entry.getKey(), line, "Known Romanian comment marker: " + comments.group(),
                        "Review the authored comment in English; localized strings remain test data. Line numbers use Java's Unicode-translated lexical source."));
            }
        }
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager manager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            manager.setLocationFromPaths(StandardLocation.CLASS_PATH, List.of());
            manager.setLocationFromPaths(StandardLocation.SOURCE_PATH, List.of());
            manager.setLocationFromPaths(StandardLocation.ANNOTATION_PROCESSOR_PATH, List.of());
            JavacTask task = (JavacTask) compiler.getTask(null, manager, diagnostics, List.of("-proc:none"), null, manager.getJavaFileObjectsFromPaths(paths));
            for (CompilationUnitTree unit : task.parse()) {
                String relative = ProjectReviewInputs.relative(snapshot, Path.of(unit.getSourceFile().toUri()));
                String packageName = unit.getPackageName() == null ? "<default>" : unit.getPackageName().toString();
                String scope = relative.substring(0, relative.lastIndexOf('/') + 1);
                for (Tree declaration : unit.getTypeDecls()) if (declaration instanceof ClassTree)
                    packages.computeIfAbsent(scope + " :: " + packageName, key -> new ArrayList<>())
                            .add(new Declaration(relative, ((ClassTree) declaration).getSimpleName().toString()));
            }
        }
        for (var diagnostic : diagnostics.getDiagnostics()) if (diagnostic.getKind() == Diagnostic.Kind.ERROR)
            throw new IllegalStateException("PORT-SYNTAX: cannot complete AST review: " + diagnostic.getCode()
                    + " at " + (diagnostic.getSource() == null ? "<source>" : ProjectReviewInputs.relative(snapshot, Path.of(diagnostic.getSource().toUri())))
                    + ':' + diagnostic.getLineNumber() + "; repair the source or select a compatible JDK.");
        packages.forEach((name, types) -> {
            if (types.size() > 8) {
                int sourceFiles = (int) types.stream().map(type -> type.path).distinct().count();
                Map<String, Object> candidate = finding("PORT-JAVA-PACKAGE-REVIEW", types.get(0).path, 1,
                        name + ": " + types.size() + " top-level declarations in " + sourceFiles + " source files; identities=" + types,
                        "Review semantic ownership and the target's metric. Eight declarations is an advisory trigger, distinct from a file budget; preserve exact identity exceptions and test growth/substitution before adopting a gate.");
                candidate.put("evidence", ProjectReviewInputs.row("metric", "TOP_LEVEL_DECLARATIONS", "value", types.size(),
                        "sourceFileCount", sourceFiles, "declarations", types.stream().map(type ->
                                ProjectReviewInputs.row("path", type.path, "type", type.name)).collect(java.util.stream.Collectors.toList())));
                findings.add(candidate);
            }
        });
        return findings;
    }

    private static final class Declaration {
        private final String path;
        private final String name;

        private Declaration(String path, String name) { this.path = path; this.name = name; }

        @Override public String toString() { return path + '#' + name; }
    }

    static Map<String, Object> finding(String rule, String path, long line, String observed, String repair) {
        return ProjectReviewInputs.row("rule", rule, "path", path, "line", line, "severity", "REVIEW", "observed", observed,
                "meaning", "A portable source rule requests review against the project's accepted contract; this is not a confirmed defect.",
                "repairHint", repair, "owner", "docs/governance/Code_And_Documentation_Policy.md#portable-project-review",
                "recheck", "Rerun ProjectGovernance against the same declared root into a fresh output; retain the earlier evidence.");
    }
}
