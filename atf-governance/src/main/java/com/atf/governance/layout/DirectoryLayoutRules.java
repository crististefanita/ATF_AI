package com.atf.governance.layout;

import atf.governance.packages.PackageCohesionRules;
import com.atf.governance.GovernanceFiles;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** ATF_AI selects authored production, verification and documentation directories for the shared budget check. */
public final class DirectoryLayoutRules {
    private static final int DIRECT_ENTRY_LIMIT = 8;

    private DirectoryLayoutRules() { }

    public static List<String> validate(Path root) throws Exception {
        Map<String, Set<String>> directories = new TreeMap<>();
        Set<String> documentationGroups = new TreeSet<>();
        for (Path file : GovernanceFiles.files(root, "")) {
            String relative = GovernanceFiles.relative(root, file);
            int slash = relative.lastIndexOf('/');
            String directory = slash < 0 ? "." : relative.substring(0, slash);
            String name = file.getFileName().toString();
            directories.computeIfAbsent(directory, ignored -> new TreeSet<>()).add(name);
            if (isMarkdown(name)) addDocumentationGroups(relative, directories, documentationGroups);
        }

        directories.entrySet().removeIf(entry -> !documentationGroups.contains(entry.getKey()) && !governed(entry.getKey(), entry.getValue()));
        var findings = new ArrayList<String>();
        PackageCohesionRules.check(directories, DIRECT_ENTRY_LIMIT, Map.of()).forEach(finding -> {
            boolean documentation = documentationGroups.contains(finding.scope());
            String code = documentation ? "DOC-DIRECTORY-SIZE" : "DIRECTORY-FILE-LIMIT";
            String count = documentation ? " direct authored entries; entries=" : " direct authored files; files=";
            findings.add(finding.scope() + ": " + code + " observed " + finding.files().size() + count + finding.files()
                    + "; maximum=" + DIRECT_ENTRY_LIMIT + ". Group by responsibility and retain the authored links.");
        });
        for (String group : documentationGroups) {
            if (!directories.get(group).contains("README.md")) {
                findings.add(group + ": DOC-DIRECTORY-INDEX add one README.md with routes to the guides and child groups.");
            }
        }
        return List.copyOf(findings);
    }

    private static void addDocumentationGroups(String relative, Map<String, Set<String>> directories, Set<String> groups) {
        String[] segments = relative.split("/");
        int docs = segments[0].equals("docs") ? 0
                : segments.length > 2 && segments[1].equals("docs") && GovernanceFiles.MODULES.contains(segments[0]) ? 1 : -1;
        if (docs < 0 || docs >= segments.length - 1) return;
        String group = String.join("/", java.util.Arrays.copyOfRange(segments, 0, docs + 1));
        for (int i = docs + 1; i < segments.length - 1; i++) {
            groups.add(group);
            directories.computeIfAbsent(group, ignored -> new TreeSet<>()).add(segments[i] + "/");
            group += "/" + segments[i];
        }
        groups.add(group);
    }

    private static boolean isMarkdown(String name) {
        return name.toLowerCase(Locale.ROOT).endsWith(".md");
    }

    private static boolean governed(String directory, Collection<String> files) {
        String qualified = "/" + directory + "/";
        return qualified.contains("/src/main/java/") || qualified.contains("/src/test/")
                || files.stream().anyMatch(name -> name.matches(".*\\.test\\.(?:mjs|cjs|js)")
                        || isMarkdown(name));
    }
}
