package com.atf.governance.review;

import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Admits explicit Maven project roots and freezes authored text without running project code. */
final class ProjectReviewInputs {
    static final Set<String> GENERATED = Set.of(".git", "target", "node_modules", ".idea", ".codex-artifacts");
    static final Set<String> EXTERNAL = Set.of("lib", "release", "artifacts");

    private ProjectReviewInputs() { }

    static Map<String, String> options(Path file) throws IOException {
        java.util.Properties values = new UniqueProperties();
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { values.load(reader); }
        if (!values.stringPropertyNames().equals(Set.of("root", "out"))
                || values.getProperty("root").isBlank() || values.getProperty("out").isBlank())
            throw new IOException("PORT-OPTIONS: declare exactly nonblank root and out in UTF-8 Properties.");
        return Map.of("root", values.getProperty("root"), "out", values.getProperty("out"));
    }

    private static final class UniqueProperties extends java.util.Properties {
        @Override public synchronized Object put(Object key, Object value) {
            if (containsKey(key)) throw new IllegalArgumentException("PORT-OPTIONS: duplicate option " + key);
            return super.put(key, value);
        }
    }

    static Path root(Path candidate) throws IOException {
        if (!Files.isDirectory(candidate, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(candidate))
            throw new IOException("PORT-ROOT: select an existing ordinary project directory; ancestor discovery is not used.");
        Path root = candidate.toRealPath();
        for (String marker : List.of("pom.xml", "README.md"))
            if (!Files.isRegularFile(root.resolve(marker), LinkOption.NOFOLLOW_LINKS))
                throw new IOException("PORT-ROOT: restore the explicit project marker " + marker);
        try {
            var model = atf.governance.xml.XmlDocuments.parse(root.resolve("pom.xml"),
                    atf.governance.xml.XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
            if (!"project".equals(model.getLocalName()) || model.getNamespaceURI() != null
                    && !model.getNamespaceURI().equals("http://maven.apache.org/POM/4.0.0"))
                throw new IOException("PORT-ROOT: select an ordinary Maven project model.");
        } catch (Exception malformed) {
            throw new IOException("PORT-ROOT: repair the root Maven XML without external entities.", malformed);
        }
        return root;
    }

    static Path output(Path root, Path candidate) throws IOException {
        Path requested = candidate.toAbsolutePath().normalize();
        Path parent = requested.getParent();
        if (parent == null || !Files.isDirectory(parent) || Files.exists(requested, LinkOption.NOFOLLOW_LINKS))
            throw new IOException("PORT-OUTPUT: use a new output directory with an existing parent.");
        Path resolved = parent.toRealPath().resolve(requested.getFileName());
        if (!resolved.equals(requested) || resolved.startsWith(root) || root.startsWith(resolved))
            throw new IOException("PORT-OUTPUT: retain evidence outside project source, without linked parents.");
        Files.createDirectory(resolved);
        return resolved;
    }

    static Map<String, String> capture(Path root) throws Exception {
        Set<String> modelExclusions = new HashSet<>(GENERATED);
        modelExclusions.addAll(EXTERNAL);
        var maven = SourceInventory.maven(root, modelExclusions, false);
        Set<Path> poms = Set.copyOf(maven.poms());
        List<Path> declaredRoots = maven.roots().stream().map(SourceRoot::directory)
                .filter(directory -> !excludedBeforeSources(root.relativize(directory))).toList();
        Map<String, String> files = new TreeMap<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) {
                boolean authoredSource = belowSources(root, directory, declaredRoots);
                if (!directory.equals(root) && (directory.getFileName().toString().equals(".git")
                        || (!authoredSource && GENERATED.contains(directory.getFileName().toString()))
                        || directory.getParent().equals(root) && EXTERNAL.contains(directory.getFileName().toString())))
                    return FileVisitResult.SKIP_SUBTREE;
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                if (attributes.isSymbolicLink()) throw new IOException("PORT-SOURCE: replace linked inputs with ordinary source: " + relative(root, file));
                String name = relative(root, file);
                if (poms.contains(file) || name.endsWith(".md")
                        || name.endsWith(".java") && belowSources(root, file.getParent(), declaredRoots)) {
                    if (!attributes.isRegularFile() || !file.toRealPath().equals(file))
                        throw new IOException("PORT-SOURCE: select ordinary canonical source: " + name);
                    files.put(name, Files.readString(file, StandardCharsets.UTF_8));
                }
                return FileVisitResult.CONTINUE;
            }
        });
        if (files.keySet().stream().noneMatch(name -> name.endsWith(".java"))
                || files.keySet().stream().noneMatch(name -> name.endsWith(".md")))
            throw new IOException("PORT-INVENTORY: require nonempty authored Java and Markdown inventories.");
        return files;
    }

    private static boolean belowSources(Path root, Path directory, List<Path> declaredRoots) {
        return declaredRoots.stream().anyMatch(directory::startsWith)
                || List.of(relative(root, directory).split("/")).contains("src");
    }

    private static boolean excludedBeforeSources(Path relative) {
        boolean underSrc = false;
        if (EXTERNAL.contains(relative.getName(0).toString())) return true;
        for (Path part : relative) {
            String name = part.toString();
            if (name.equals(".git") || !underSrc && GENERATED.contains(name)) return true;
            underSrc |= name.equals("src");
        }
        return false;
    }

    static String relative(Path root, Path file) { return root.relativize(file).toString().replace('\\', '/'); }

    static String sha(String text) throws Exception {
        StringBuilder digest = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)))
            digest.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
        return digest.toString();
    }

    static Map<String, Object> row(Object... pairs) {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int index = 0; index < pairs.length; index += 2) row.put((String) pairs[index], pairs[index + 1]);
        return row;
    }

    static void write(Path file, Object value) throws IOException {
        Files.writeString(file, json(value) + '\n', StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.CREATE_NEW);
    }

    static String json(Object value) {
        if (value == null || value instanceof Number || value instanceof Boolean) return String.valueOf(value);
        if (value instanceof Map<?, ?>) {
            List<String> entries = new ArrayList<>();
            ((Map<?, ?>) value).forEach((key, item) -> entries.add(json(key.toString()) + ':' + json(item)));
            return '{' + String.join(",", entries) + '}';
        }
        if (value instanceof Iterable<?>) {
            List<String> items = new ArrayList<>();
            for (Object item : (Iterable<?>) value) items.add(json(item));
            return '[' + String.join(",", items) + ']';
        }
        StringBuilder text = new StringBuilder("\"");
        for (char character : value.toString().toCharArray()) {
            if (character == '"' || character == '\\') text.append('\\').append(character);
            else if (character < 32) text.append(String.format(java.util.Locale.ROOT, "\\u%04x", (int) character));
            else text.append(character);
        }
        return text.append('"').toString();
    }
}
