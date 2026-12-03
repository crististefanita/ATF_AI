package com.atf.governance.layout;

import atf.governance.packages.PackageCohesionRules;
import com.atf.governance.GovernanceFiles;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** ATF_AI selects authored documentation and verification directories for the shared budget check. */
public final class DirectoryLayoutRules {
    private static final int DIRECT_FILE_LIMIT = 8;

    private DirectoryLayoutRules() { }

    public static List<String> validate(Path root) throws Exception {
        Map<String, List<String>> directories = new TreeMap<>();
        for (Path file : GovernanceFiles.files(root, "")) {
            String relative = GovernanceFiles.relative(root, file);
            int slash = relative.lastIndexOf('/');
            String directory = slash < 0 ? "." : relative.substring(0, slash);
            directories.computeIfAbsent(directory, ignored -> new ArrayList<>()).add(file.getFileName().toString());
        }
        directories.entrySet().removeIf(entry -> !governed(entry.getKey(), entry.getValue()));
        return PackageCohesionRules.check(directories, DIRECT_FILE_LIMIT, Map.of()).stream()
                .map(finding -> finding.scope() + ": DIRECTORY-FILE-LIMIT observed " + finding.files().size()
                        + " direct authored files; maximum=" + DIRECT_FILE_LIMIT + "; files=" + finding.files()
                        + ". Group by a real responsibility; count helpers, resources and README files, preserve references and rerun the owner.")
                .toList();
    }

    private static boolean governed(String directory, List<String> files) {
        return ("/" + directory + "/").contains("/src/test/")
                || files.stream().anyMatch(name -> name.matches(".*\\.test\\.(?:mjs|cjs|js)")
                        || name.toLowerCase(Locale.ROOT).endsWith(".md"));
    }
}
