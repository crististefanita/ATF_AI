package com.atf.governance.documentation.api;

import com.atf.governance.source.JavaSourceScanner;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Compares documented API settings with their declared owners and packaged defaults. */
public final class DocumentationApiSettingsRules {
    private DocumentationApiSettingsRules() { }

    public static List<String> validate(Path root, List<String> lines) throws Exception {
        List<String> findings = new ArrayList<>();
        String location = "atf-api/README.md:1 DOC-API-CONFIG ";
        Map<String, String> owners = new LinkedHashMap<>();
        for (String source : List.of("client/ApiConfigKeys.java", "utils/WaitUtils.java")) {
            Path file = root.resolve("atf-api/src/main/java/com/api/" + source);
            if (!Files.isRegularFile(file)) { findings.add(location + "missing settings owner " + source); continue; }
            for (String key : JavaSourceScanner.declaredStringValues(Files.readString(file))) {
                if (key.startsWith("api.") || key.equals("console.details.enabled"))
                    owners.put(key, "src/main/java/com/api/" + source);
            }
        }
        Path defaultsFile = root.resolve("atf-core/src/main/resources/framework.properties");
        Properties defaults = new Properties();
        if (Files.isRegularFile(defaultsFile)) {
            try (var reader = Files.newBufferedReader(defaultsFile)) {
                defaults.load(reader);
            } catch (java.io.IOException | IllegalArgumentException invalid) {
                findings.add(location + "invalid packaged defaults at atf-core/src/main/resources/framework.properties ("
                        + invalid.getClass().getSimpleName() + ")");
                return findings;
            }
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        String fence = null;
        boolean comment = false;
        int lineNumber = 0;
        for (String raw : lines) {
            lineNumber++;
            String line = raw.strip();
            if (comment) { if (line.contains("-->")) comment = false; continue; }
            if (line.startsWith("<!--")) { comment = !line.contains("-->"); continue; }
            Matcher marker = Pattern.compile("^(`{3,}|~{3,})(.*)$").matcher(line);
            if (fence != null) {
                if (marker.matches() && marker.group(1).charAt(0) == fence.charAt(0)
                        && marker.group(1).length() >= fence.length() && marker.group(2).isBlank()) fence = null;
                continue;
            }
            if (marker.matches()) { fence = marker.group(1); continue; }
            if (!line.startsWith("|") || !line.endsWith("|")) continue;
            String[] cells = line.substring(1, line.length() - 1).split("\\|", -1);
            String key = cells[0].replace("`", "").strip();
            if (!key.startsWith("api.") && !key.equals("console.details.enabled")) continue;
            counts.merge(key, 1, Integer::sum);
            String admission = key.equals("console.details.enabled") ? "true / false"
                    : key.equals("api.rate.limit.max.retries") ? ">= 0" : "> 0";
            if (!owners.containsKey(key) || cells.length != 4
                    || !cells[1].replace("`", "").strip().equals(defaults.getProperty(key))
                    || !cells[2].replace("`", "").strip().equals(admission)
                    || !cells[3].contains("](" + owners.get(key) + ")")) {
                findings.add("atf-api/README.md:" + lineNumber + " DOC-API-CONFIG " + key
                        + " requires its live default, admission " + admission + " and linked source owner");
            }
        }
        if (owners.isEmpty()) findings.add(location + "no declared API settings were discovered");
        for (String key : owners.keySet()) if (counts.getOrDefault(key, 0) != 1)
            findings.add(location + key + " must appear exactly once in the four-column settings table");
        return findings;
    }

}
