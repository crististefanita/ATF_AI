package com.atf.governance;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/** Captures immutable audit inputs and writes dependency-free evidence. */
final class QualityAuditInputs {
    final Path root;
    final String commit;
    final List<String> modules;
    final Map<String, String> files;

    QualityAuditInputs(Path root, String commit, List<String> modules, Map<String, String> files) {
        this.root = root;
        this.commit = commit;
        this.modules = List.copyOf(modules);
        this.files = java.util.Collections.unmodifiableMap(new LinkedHashMap<>(files));
    }

    static QualityAuditInputs capture(Path root, Path output) throws Exception {
        require(root.equals(Path.of(git(root, "rev-parse", "--show-toplevel").strip()).toRealPath()),
                "QUALITY-ROOT", "Use the complete Git reactor root.");
        require(git(root, "status", "--porcelain=v1", "--untracked-files=all").isBlank(),
                "QUALITY-SOURCE", "Commit the intended source and use a clean isolated checkout.");
        String commit = git(root, "rev-parse", "HEAD").strip();
        require(commit.matches("[a-f0-9]{40}"), "QUALITY-SOURCE", "Capture a committed Git source identity.");
        List<String> modules = GovernanceFiles.children(GovernanceFiles.child(GovernanceFiles.pom(root.resolve("pom.xml")), "modules"), "module")
                .stream().map(node -> node.getTextContent().strip()).collect(Collectors.toList());
        require(!modules.isEmpty() && modules.stream().distinct().count() == modules.size(),
                "QUALITY-MODULES", "Declare a nonempty, unique reactor module list.");
        for (String module : modules) {
            require(module.matches("[a-zA-Z0-9_-]+") && Files.isRegularFile(root.resolve(module).resolve("pom.xml")),
                    "QUALITY-MODULES", "Keep audit modules as direct project children with a POM.");
        }
        Map<String, String> files = hashes(root);
        for (Map.Entry<String, String> source : files.entrySet()) {
            Path file = checkedSource(root, source.getKey()), destination = output.resolve("source").resolve(source.getKey());
            Files.createDirectories(destination.getParent());
            Files.copy(file, destination);
            require(sha(Files.readAllBytes(destination)).equals(source.getValue()), "QUALITY-SOURCE", "Recapture source changed during collection.");
        }
        QualityAuditInputs snapshot = new QualityAuditInputs(root, commit, modules, files);
        snapshot.assertUnchanged();
        write(output.resolve("source.json"), row("commit", commit, "root", root.toString(), "modules", modules,
                "files", files, "mainJavaFiles", snapshot.javaFiles("/src/main/java/").size(),
                "testJavaFiles", snapshot.javaFiles("/src/test/java/").size()));
        return snapshot;
    }

    void assertUnchanged() throws Exception {
        require(commit.equals(git(root, "rev-parse", "HEAD").strip())
                && git(root, "status", "--porcelain=v1", "--untracked-files=all").isBlank()
                && files.equals(hashes(root)), "QUALITY-SOURCE-DRIFT", "Restore the frozen source and rerun into a new evidence directory.");
    }

    List<String> javaFiles(String scope) {
        return files.keySet().stream().filter(file -> file.endsWith(".java") && file.contains(scope)).collect(Collectors.toList());
    }

    String source(String module, String nativePath, String className) throws Exception {
        String normalized = nativePath.replace('\\', '/');
        String prefix = root.toString().replace('\\', '/') + '/';
        if (normalized.startsWith(prefix)) {
            normalized = normalized.substring(prefix.length());
        }
        final String suffix = normalized;
        List<String> candidates = files.keySet().stream().filter(file -> file.startsWith(module + "/src/")
                && file.endsWith(".java") && !suffix.isBlank() && (file.equals(suffix) || file.endsWith('/' + suffix)))
                .collect(Collectors.toList());
        if (candidates.size() != 1 && !className.isBlank()) {
            String type = className.split("\\$")[0].replace('.', '/') + ".java";
            candidates = files.keySet().stream().filter(file -> file.startsWith(module + "/src/") && file.endsWith('/' + type)).collect(Collectors.toList());
        }
        require(candidates.size() == 1, "QUALITY-SOURCE-LOCATION", "Resolve the native location to exactly one frozen main/test source: " + module + '/' + nativePath);
        return candidates.get(0);
    }

    static Path reserveOutput(Path root, Path requested) throws Exception {
        Path absolute = requested.toAbsolutePath().normalize(), ancestor = absolute;
        while (!Files.exists(ancestor, LinkOption.NOFOLLOW_LINKS)) {
            ancestor = ancestor.getParent();
        }
        Path resolved = ancestor.toRealPath().resolve(ancestor.relativize(absolute)).normalize();
        require(!resolved.startsWith(root) && !root.startsWith(resolved), "QUALITY-OUTPUT", "Choose a new evidence directory outside the source checkout and its ancestors.");
        require(!Files.exists(absolute, LinkOption.NOFOLLOW_LINKS), "QUALITY-OUTPUT", "Keep earlier evidence intact; choose a fresh output directory.");
        Files.createDirectories(absolute.getParent());
        Files.createDirectory(absolute);
        return absolute.toRealPath();
    }

    static Path checkedSource(Path root, String relative) throws Exception {
        Path file = root.resolve(relative).normalize();
        require(!relative.isBlank() && !Path.of(relative).isAbsolute() && file.startsWith(root)
                && Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) && file.toRealPath().startsWith(root),
                "QUALITY-SOURCE-PATH", "Keep captured files inside the checkout without symbolic links: " + relative);
        Path current = file;
        while (!current.equals(root)) {
            require(!Files.isSymbolicLink(current), "QUALITY-SOURCE-PATH", "Replace linked audit inputs with ordinary source files.");
            current = current.getParent();
        }
        return file;
    }

    private static Map<String, String> hashes(Path root) throws Exception {
        Map<String, String> hashes = new LinkedHashMap<>();
        for (String file : git(root, "ls-files", "-z").split("\u0000")) {
            if (!file.isEmpty()) {
                hashes.put(file, sha(Files.readAllBytes(checkedSource(root, file))));
            }
        }
        return hashes;
    }

    static String git(Path root, String... arguments) throws Exception {
        Files.createDirectories(root.resolve("target"));
        Path log = Files.createTempFile(root.resolve("target"), "quality-git-", ".txt");
        List<String> command = new ArrayList<>(List.of("git"));
        command.addAll(List.of(arguments));
        Process process = null;
        try {
            process = new ProcessBuilder(command).directory(root.toFile()).redirectErrorStream(true).redirectOutput(log.toFile()).start();
            require(process.waitFor(30, TimeUnit.SECONDS), "QUALITY-GIT", "Restore responsive local Git access before auditing.");
            require(process.exitValue() == 0, "QUALITY-GIT", "Use a valid local Git checkout; inspect the Git failure before retrying.");
            return Files.readString(log, StandardCharsets.UTF_8);
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
            Files.deleteIfExists(log);
        }
    }

    static Map<String, Object> row(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int index = 0; index < pairs.length; index += 2) {
            result.put((String) pairs[index], pairs[index + 1]);
        }
        return result;
    }

    static String sha(byte[] bytes) throws Exception {
        StringBuilder text = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes)) {
            text.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
        }
        return text.toString();
    }

    static void require(boolean valid, String code, String repair) throws IOException {
        if (!valid) {
            throw new IOException(code + ": Repair hint: " + repair + " Owner: docs/quality/Static_Analysis.md. Preserve earlier evidence; recheck with QualityAudit in a clean isolated checkout.");
        }
    }

    static void write(Path file, Object value) throws Exception {
        Path pending = file.resolveSibling(file.getFileName() + ".pending");
        Files.writeString(pending, json(value) + '\n', StandardCharsets.UTF_8);
        Files.move(pending, file, StandardCopyOption.REPLACE_EXISTING);
    }

    static String json(Object value) {
        if (value == null || value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof Map<?, ?>) {
            return ((Map<?, ?>) value).entrySet().stream().map(entry -> json(entry.getKey().toString()) + ':' + json(entry.getValue())).collect(Collectors.joining(",", "{", "}"));
        }
        if (value instanceof Iterable<?>) {
            List<String> items = new ArrayList<>();
            for (Object item : (Iterable<?>) value) {
                items.add(json(item));
            }
            return '[' + String.join(",", items) + ']';
        }
        StringBuilder text = new StringBuilder("\"");
        for (char character : value.toString().toCharArray()) {
            if (character == '"' || character == '\\') {
                text.append('\\').append(character);
            } else if (character < 32) {
                text.append(String.format(java.util.Locale.ROOT, "\\u%04x", (int) character));
            } else {
                text.append(character);
            }
        }
        return text.append('"').toString();
    }
}
