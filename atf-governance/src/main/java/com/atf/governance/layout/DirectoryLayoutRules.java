package com.atf.governance.layout;

import com.atf.governance.GovernanceFiles;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Direct file budgets for authored documentation and verification directories, including their support files. */
public final class DirectoryLayoutRules {
    private DirectoryLayoutRules() { }

    public static List<String> validate(Path root) throws Exception {
        Map<String, List<String>> directories = new TreeMap<>();
        for (Path file : GovernanceFiles.files(root, "")) {
            String relative = GovernanceFiles.relative(root, file);
            int slash = relative.lastIndexOf('/');
            String directory = slash < 0 ? "." : relative.substring(0, slash);
            directories.computeIfAbsent(directory, ignored -> new ArrayList<>()).add(file.getFileName().toString());
        }
        List<String> findings = new ArrayList<>();
        directories.forEach((directory, files) -> {
            boolean tests = ("/" + directory + "/").contains("/src/test/")
                    || files.stream().anyMatch(name -> name.matches(".*\\.test\\.(?:mjs|cjs|js)"));
            boolean documentation = files.stream().anyMatch(name -> name.toLowerCase(java.util.Locale.ROOT).endsWith(".md"));
            if ((tests || documentation) && files.size() > 8) findings.add(directory
                    + ": DIRECTORY-FILE-LIMIT observed " + files.size() + " direct authored files; maximum=8; files=" + files
                    + ". Group by a real responsibility; count helpers, resources and README files, preserve references and rerun the owner.");
        });
        return findings;
    }
}
