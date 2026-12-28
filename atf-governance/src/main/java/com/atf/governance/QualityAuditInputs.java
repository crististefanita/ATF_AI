package com.atf.governance;

import atf.governance.ProjectScope;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.evidence.OwnedProcesses;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/** Captures immutable audit inputs and writes dependency-free evidence. */
final class QualityAuditInputs {
    private static final Duration GIT_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration GIT_CLEANUP_TIMEOUT = Duration.ofSeconds(5);
    private static final long GIT_DELETE_POLL_NANOS = TimeUnit.MILLISECONDS.toNanos(50);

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
            require(CanonicalFiles.digest(destination).equals(source.getValue()), "QUALITY-SOURCE", "Recapture source changed during collection.");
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
        try { return locations(module).resolve(nativePath, className); }
        catch (atf.governance.reports.NativeXmlReports.InvalidReport invalid) {
            throw QualityAuditReports.localFailure(invalid);
        }
    }

    atf.governance.reports.NativeSourceLocations locations(String module) throws IOException {
        List<String> paths = files.keySet().stream().filter(file -> file.startsWith(module + "/src/") && file.endsWith(".java"))
                .collect(Collectors.toList());
        require(!paths.isEmpty(), "QUALITY-SOURCE-LOCATION", "Supply the frozen Java sources for " + module);
        return new atf.governance.reports.NativeSourceLocations(root, paths);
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

    static Path checkedSource(Path root, String relative) throws IOException {
        final ProjectScope scope;
        try {
            scope = ProjectScope.required(root, List.of(relative));
        } catch (IOException | InvalidPathException invalid) {
            throw failure("QUALITY-SOURCE-PATH", "Use a canonical relative audit input inside the checkout: " + relative, invalid);
        }
        Path file = scope.files().getFirst();
        for (Path current = file; !current.equals(scope.root()); current = current.getParent()) {
            require(!Files.isSymbolicLink(current), "QUALITY-SOURCE-PATH", "Replace linked audit inputs with ordinary source files.");
        }
        return file;
    }

    private static Map<String, String> hashes(Path root) throws Exception {
        Map<String, String> hashes = new LinkedHashMap<>();
        for (String file : git(root, "ls-files", "-z").split("\u0000")) {
            if (!file.isEmpty()) {
                hashes.put(file, CanonicalFiles.digest(checkedSource(root, file)));
            }
        }
        return hashes;
    }

    static String git(Path root, String... arguments) throws Exception {
        List<String> command = new ArrayList<>(List.of("git"));
        command.addAll(List.of(arguments));
        return git(new ProcessBuilder(command).directory(root.toFile()), GIT_TIMEOUT);
    }

    static String git(ProcessBuilder launcher, Duration timeout) throws Exception {
        Path outputDirectory = launcher.directory().toPath().resolve("target");
        Files.createDirectories(outputDirectory);
        try (GitOutput output = new GitOutput(Files.createTempFile(outputDirectory, "quality-git-", ".txt"))) {
            Process process = launcher.redirectErrorStream(true).redirectOutput(output.file.toFile()).start();
            output.await(process, timeout);
            int exit = process.exitValue();
            require(exit == 0, "QUALITY-GIT", "Use a valid local Git checkout. Git exited with code " + exit + ".");
            return Files.readString(output.file, StandardCharsets.UTF_8);
        }
    }

    private static final class GitOutput implements Closeable {
        private final Path file;
        private boolean timedOut;
        private long cleanupDeadline;

        private GitOutput(Path file) {
            this.file = file;
        }

        private void await(Process process, Duration timeout) throws IOException, InterruptedException {
            // Both process termination and output release spend the time after the same Git deadline.
            cleanupDeadline = System.nanoTime() + timeout.toNanos() + GIT_CLEANUP_TIMEOUT.toNanos();
            IOException cleanupFailure = null;
            try {
                if (OwnedProcesses.waitFor(process, timeout, GIT_CLEANUP_TIMEOUT)) {
                    return;
                }
            } catch (IOException failed) {
                cleanupFailure = failed;
            }
            timedOut = true;
            IOException expired = failure("QUALITY-GIT", "Restore responsive local Git access before auditing.", null);
            if (cleanupFailure != null) {
                expired.addSuppressed(cleanupFailure);
            }
            throw expired;
        }

        @Override
        public void close() throws IOException {
            if (timedOut && cleanupDeadline - System.nanoTime() <= 0) {
                throw new IOException("Git cleanup deadline expired before deleting " + file);
            }
            try {
                Files.deleteIfExists(file);
            } catch (FileSystemException failed) {
                // Windows NIO exposes sharing violations as a generic FileSystemException.
                if (!timedOut || File.separatorChar != '\\' || failed.getClass() != FileSystemException.class) {
                    throw failed;
                }
                retryDeletion(failed);
            }
        }

        private void retryDeletion(FileSystemException first) throws IOException {
            for (long remaining = cleanupDeadline - System.nanoTime(); remaining > 0;
                    remaining = cleanupDeadline - System.nanoTime()) {
                try {
                    TimeUnit.NANOSECONDS.sleep(Math.min(remaining, GIT_DELETE_POLL_NANOS));
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    first.addSuppressed(interrupted);
                    break;
                }
                if (cleanupDeadline - System.nanoTime() <= 0) {
                    break;
                }
                try {
                    Files.deleteIfExists(file);
                    return;
                } catch (IOException failed) {
                    if (!(failed instanceof FileSystemException next) || next.getClass() != FileSystemException.class
                            || !Objects.equals(first.getReason(), next.getReason())) {
                        first.addSuppressed(failed);
                        break;
                    }
                }
            }
            throw first;
        }
    }

    static Map<String, Object> row(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int index = 0; index < pairs.length; index += 2) {
            result.put((String) pairs[index], pairs[index + 1]);
        }
        return result;
    }

    static void require(boolean valid, String code, String repair) throws IOException {
        if (!valid) {
            throw failure(code, repair, null);
        }
    }

    private static IOException failure(String code, String repair, Throwable cause) {
        return new IOException(code + ": Repair hint: " + repair + " Owner: docs/quality/Static_Analysis.md."
                + " Preserve earlier evidence; recheck with QualityAudit in a clean isolated checkout.", cause);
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
