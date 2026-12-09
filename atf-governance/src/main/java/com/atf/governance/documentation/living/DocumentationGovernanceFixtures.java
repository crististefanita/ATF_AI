package com.atf.governance.documentation.living;

import com.atf.governance.documentation.DiagramStyleRules;
import com.atf.governance.GovernanceFiles;

import org.testng.Assert;

import java.io.ByteArrayOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/** Shared, relocatable fixtures and assertions for documentation governance tests. */
public final class DocumentationGovernanceFixtures {
    public static GovernanceFiles.Fixture documentation() throws Exception {
        GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture();
        fixture.write("docs/governance/readme-edition.properties", "language=en\n");
        for (String guide : List.of("artifacts/README.md", "artifacts/reports/README.md", "atf-atlas/intake/README.md", "docs/quality/Review_Evidence.md")) {
            fixture.write(guide, "# Artifact owner\n\n## Overview\n\nEvidence scope.\n\n## Ownership\n\nMaintain the contract.\n\n## Verification\n\nInspect the existing checks.\n");
        }
        fixture.write("atf-atlas/intake/Project_Map_Template.md", "# Project map template\n\nRecord source facts and explicit unknowns.\n");
        fixture.write("tools/collect-artifacts.mjs", "// Collection tooling fixture.\n");
        fixture.write("tools/collect-artifacts.test.mjs", "// Tooling regression fixture.\n");
        fixture.write("tools/publication/extent-publication.mjs", "// Extent publication fixture.\n");
        fixture.write("tools/publication/extent-publication.test.mjs", "// Extent publication regression fixture.\n");
        fixture.write("tools/verify-atlas.mjs", "// Atlas verification fixture.\n");
        fixture.write("tools/verify-atlas.test.mjs", "// Atlas verifier regression fixture.\n");
        for (String tool : List.of("atlas/analysis/atlas-semantics.mjs", "atlas/analysis/atlas-semantics.test.mjs", "atlas/reader/atlas-reader.mjs", "atlas/reader/atlas-reader.test.mjs", "atlas/reader/atlas-reader-graphs.mjs", "atlas/reader/atlas-reader-graphs.test.mjs", "atlas/calibration/atlas-calibration.mjs", "atlas/calibration/atlas-calibration.test.mjs", "atlas/publication/atlas-report.mjs", "atlas/publication/atlas-report.test.mjs", "atlas/analysis/atlas-knowledge.mjs",
                "atlas/analysis/atlas-knowledge.test.mjs", "atlas/publication/atlas-diagnostics.mjs", "atlas/publication/atlas-bundle.mjs", "atlas/publication/atlas-bundle.test.mjs",
                "atlas/publication/atlas-execution.mjs", "atlas/publication/atlas-execution.test.mjs", "atlas/analysis/atlas-understanding.mjs", "atlas/analysis/atlas-understanding.test.mjs",
                "atlas/analysis/atlas-behavior.mjs", "atlas/analysis/atlas-behavior.test.mjs")) {
            fixture.write("tools/" + tool, "// Atlas maintenance tooling fixture.\n");
        }
        fixture.write("atf-atlas/Report_Contract.md", "# Complete Atlas report\n\nOne source-bound document with inline assets and proof limits.\n");
        fixture.write("atf-atlas/Knowledge_Base.md", "# Atlas knowledge\n\nCited requirements support a source-grounded reviewer.\n");
        fixture.write("atf-atlas/assets/atlas.css", ":root { color-scheme: light; }\n");
        fixture.write("atf-atlas/knowledge/atlas-contracts.json", "{\"schemaVersion\":1}\n");
        String moduleTable = "| Module | Responsibility |\n|---|---|\n"
                + GovernanceFiles.MODULES.stream()
                .map(module -> "| [" + module + "](" + module + "/README.md) | Existing module owner. |\n")
                .collect(java.util.stream.Collectors.joining());
        fixture.write("README.md", "# ATF\n\ncom.ai:atf-parent:1.0.0 targets Java 11.\n\n"
                + "## At a glance\n\n" + moduleTable
                + "\n## How a check runs\n\nAPI and UI contracts select their current framework owners.\n\n" + diagram()
                + "\n## The design in one view\n\nThe architecture guide owns dependency scopes.\n"
                + "\n## How to choose a consumer route\n\n"
                + "[Playwright](atf-playwright/README.md#consumer-example)\n\n"
                + "[Selenium](atf-selenium/README.md#consumer-example)\n\n"
                + "[Architecture](docs/architecture/Architecture.md)\n\n[Testing](docs/testing/ATF_TestingStrategy.md)\n\n"
                + "<a id=\"start\"></a>\n## Build and verify\n\nRun current checks in the documented staging copy.\n\n"
                + "<a id=\"consumer-migration\"></a>\n## Configure and migrate\n\nUse the declared module coordinates.\n\n"
                + "## Read by task\n\n[Governance](docs/governance/README.md)\n\n"
                + "[Failure hints](docs/governance/guides/Failure_Diagnostics.md)\n\n"
                + "[Coverage](atf-atlas/Coverage_Map.md)\n\n[Artifacts](artifacts/README.md)\n\n"
                + "[Documentation index](docs/README.md)\n\n[Feedback](docs/feedback/README.md)\n");
        fixture.write("docs/architecture/Architecture.md", "# Architecture\n\n## Runtime\n\n" + diagram());
        fixture.write("docs/testing/ATF_TestingStrategy.md", "<a id=\"framework-testing\"></a>\n# Testing\n\nRun the maintained suites in staging.\n");
        fixture.write("docs/testing/execution/Testing_Commands.md", "# Testing commands\n\nSelect a maintained recipe.\n");
        fixture.write("docs/testing/execution/Development.md", "# Development\n\nReview and synchronize verified source commits.\n");
        fixture.write("docs/architecture/README.md", "# Owned guide\n");
        fixture.write("docs/testing/execution/README.md", "# Owned guide\n");
        fixture.write("docs/governance/guides/practices/README.md", "# Owned guide\n");
        fixture.write("docs/testing/README.md", "# Owned guide\n");
        fixture.write("docs/governance/guides/practices/Test_Design_Best_Practices.md", "# Owned guide\n");
        fixture.write("docs/governance/guides/practices/Documentation_Best_Practices.md", "# Owned guide\n");
        String modules = GovernanceFiles.MODULES.stream().map(module -> "<module>" + module + "</module>")
                .collect(java.util.stream.Collectors.joining());
        fixture.write("pom.xml", "<project><groupId>com.ai</groupId><artifactId>atf-parent</artifactId><version>1.0.0</version>"
                + "<properties><maven.compiler.release>11</maven.compiler.release></properties><modules>" + modules + "</modules></project>");
        for (String module : GovernanceFiles.MODULES) {
            String selection = module.equals("atf-tests") ? "<properties><atf.test.suite>src/test/resources/suites/framework-local.xml</atf.test.suite></properties>"
                    + "<profiles><profile><id>browser</id><properties><atf.test.suite>src/test/resources/suites/framework-browser.xml</atf.test.suite></properties></profile>"
                    + "<profile><id>aggregate</id><properties><atf.test.suite>src/test/resources/suites/framework-aggregate.xml</atf.test.suite></properties></profile></profiles>"
                    : module.equals("atf-governance") ? "<properties><atf.governance.suite>src/test/resources/suites/framework-governance.xml</atf.governance.suite></properties>"
                    : "<properties><atf." + module.substring(4) + ".suite>src/test/resources/suites/framework-local.xml</atf." + module.substring(4) + ".suite></properties>";
            fixture.write(module + "/pom.xml", "<project><artifactId>" + module + "</artifactId>" + selection + "</project>");
            if (!List.of("atf-tests", "atf-governance").contains(module)) fixture.write(module + "/src/test/resources/suites/framework-local.xml",
                    "<suite name=\"native fixture\"><test name=\"owned\"><classes><class name=\"example.NativeProbeTest\"/></classes></test></suite>");
        }
        fixture.write("atf-tests/src/test/java/example/ProbeTest.java", "package example; public class ProbeTest { @org.testng.annotations.Test public void check() {} }\n");
        fixture.write("atf-tests/src/main/java/example/Helper.java", "package example; public class Helper {}\n");
        for (String suite : List.of("local", "browser", "aggregate")) fixture.write("atf-tests/src/test/resources/suites/framework-" + suite + ".xml",
                "<suite name=\"fixture\"><test name=\"contracts\"><classes><class name=\"example.ProbeTest\"/></classes></test></suite>");
        fixture.write("atf-governance/src/test/java/example/GovernanceProbeTest.java",
                "package example; public class GovernanceProbeTest { @org.testng.annotations.Test public void check() {} }\n");
        fixture.write("atf-governance/src/test/resources/suites/framework-governance.xml",
                "<suite name=\"governance\"><test name=\"contracts\"><classes><class name=\"example.GovernanceProbeTest\"/></classes></test></suite>");
        fixture.write("atf-core/src/main/resources/framework.properties", "ui.engine=playwright\nauth.token=\nreports.dir=target/reports\n");
        fixture.write("docs/README.md", "# Documentation\n\n[Owners](../atf-core/README.md)\n");
        fixture.write("docs/feedback/README.md", "# Feedback\n\n## Active TODOs\n\n| ID | Finding | Owner | Priority (1-100) | Quality (1-100) | Status | Closure evidence |\n"
                + "|---|---|---|---|---|---|---|\n| G-001 | Improve contract | atf-tests | 75 | 60 | TODO | Execute negative cases |\n"
                + "\n## Verified corrections\n\n| ID | Delivered behavior | Verification |\n|---|---|---|\n"
                + "| G-002 | Preserved ownership | Negative fixture passed |\n");
        fixture.write("docs/governance/README.md", "# Governance\n\n[Policy](Code_And_Documentation_Policy.md)\n");
        fixture.write("docs/governance/Code_And_Documentation_Policy.md", "# Code and documentation policy\n\nAuthored identifiers, comments and messages MUST be written in English.\n");
        fixture.write("docs/governance/Readme_Editions.md", "# Documentation editions\n\nEnglish and Romanian documentation editions use the same project routes.\n");
        fixture.write("docs/governance/guides/Failure_Diagnostics.md", "# Governance failure diagnostics\n\nPreserve observed findings, owned repair hints and verification.\n");
        fixture.write("atf-atlas/Coverage_Map.md", "# Coverage map\n\n[Contracts](../atf-core/README.md)\n");
        for (String module : java.util.stream.Stream.concat(GovernanceFiles.MODULES.stream(), java.util.stream.Stream.of("atf-atlas"))
                .collect(java.util.stream.Collectors.toList())) {
            String sections = module.equals("atf-core") ? "\n## Configuration\n\nUse the declared classpath defaults.\n" : "";
            if (module.equals("atf-playwright") || module.equals("atf-selenium")) {
                sections += "\n## Consumer example\n\nUse this provider's documented configuration.\n";
            }
            fixture.write(module + "/README.md", "# " + module + "\n\n## Overview\n\nModule scope.\n\n## Ownership\n\nOwn the contracts.\n"
                    + sections + "\n## Verification\n\nRun the maintained checks.\n");
        }
        String[][] apiSettings = {
                {"api.wait.timeout.seconds", "10", "> 0", "utils/WaitUtils.java"},
                {"api.rate.limit.max.retries", "2", ">= 0", "client/ApiConfigKeys.java"},
                {"api.rate.limit.retry.default.delay.seconds", "5", "> 0", "client/ApiConfigKeys.java"},
                {"api.rate.limit.retry.max.delay.seconds", "65", "> 0", "client/ApiConfigKeys.java"},
                {"console.details.enabled", "true", "true / false", "client/ApiConfigKeys.java"}
        };
        StringBuilder apiKeys = new StringBuilder("package com.api.client; class ApiConfigKeys {\n");
        StringBuilder settingsTable = new StringBuilder("\n## API settings and wait boundaries\n\n| Setting | Default | Admission | Owner |\n|---|---|---|---|\n");
        for (int index = 0; index < apiSettings.length; index++) {
            String[] row = apiSettings[index];
            append(fixture, "atf-core/src/main/resources/framework.properties", row[0] + "=" + row[1] + "\n");
            String declaration = "static final String KEY_" + index + " = \"" + row[0] + "\";\n";
            if (index == 0) fixture.write("atf-api/src/main/java/com/api/utils/WaitUtils.java", "package com.api.utils; class WaitUtils { " + declaration + "}\n");
            else apiKeys.append(declaration);
            settingsTable.append("| `").append(row[0]).append("` | `").append(row[1]).append("` | `")
                    .append(row[2]).append("` | [Owner](src/main/java/com/api/").append(row[3]).append(") |\n");
        }
        fixture.write("atf-api/src/main/java/com/api/client/ApiConfigKeys.java", apiKeys.append("}\n").toString());
        append(fixture, "atf-api/README.md", settingsTable.toString());
        for (String readme : List.of("atf-playwright/README.md", "atf-selenium/README.md")) {
            append(fixture, readme, "\n" + diagram()
                    + "\n```java compile\npublic class ConsumerExample { public void run() { System.getProperty(\"fixture\"); } }\n```\n");
        }
        String living = "# Living architecture\n\n## Overview\n\nCurrent UI and API contracts.\n\n```properties defaults\nui.engine=playwright\n```\n";
        fixture.write("docs/Living_Architecture_UI_API_doc_v1_0.md", living);
        fixture.write("docs/Living_Architecture_UI_API_doc_v1_0.html", "<!doctype html><html lang=\"en\"><head>"
                + "<meta name=\"atf-source\" content=\"Living_Architecture_UI_API_doc_v1_0.md\">"
                + "<meta name=\"atf-source-sha256\" content=\"" + hash(living) + "\"><style>body { color: black; }</style></head><body>"
                + "<h1>Living architecture</h1><a href=\"#overview\">Overview</a><h2 id=\"overview\">Overview</h2>"
                + "<p>Current UI and API contracts.</p></body></html>");
        return fixture;
    }

    public static String hash(String source) throws Exception {
        StringBuilder result = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8))) {
            result.append(String.format("%02x", value & 0xff));
        }
        return result.toString();
    }

    public static String diagram() {
        return "```mermaid\n" + DiagramStyleRules.COMPACT_STYLE + "\nflowchart LR\nCore[Core] -->|provides| Runtime[Runtime]\n```\n\nThe arrow shows the provided runtime contract.\n";
    }

    public static void append(GovernanceFiles.Fixture fixture, String path, String content) throws Exception {
        fixture.write(path, Files.readString(fixture.root.resolve(path)) + content);
    }

    public static void assertValid(List<String> failures) {
        Assert.assertTrue(failures.isEmpty(), GovernanceFiles.problems(failures));
    }

    public static void assertFinding(List<String> failures, String code) {
        Assert.assertTrue(failures.stream().anyMatch(failure -> GovernanceFiles.matchesFinding(failure, code)), "Expected " + code + "; " + GovernanceFiles.problems(failures));
        Assert.assertTrue(failures.stream().allMatch(GovernanceFiles::hasDiagnosticHelp),
                "Existing negative fixtures must exercise owned diagnostic guidance. " + GovernanceFiles.problems(failures));
    }

    /** Builds a declared review archive for independent container/payload controls. */
    public static void writeReviewArchive(GovernanceFiles.Fixture fixture, byte[] payload, byte[] declared) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        String entry = "en/docs/feedback/Review.md";
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            zip.putNextEntry(new ZipEntry(entry));
            zip.write(payload);
            zip.closeEntry();
        }
        byte[] bytes = output.toByteArray();
        Path archive = fixture.root.resolve("artifacts/reviews/history.zip");
        Files.createDirectories(archive.getParent());
        Files.write(archive, bytes);
        fixture.write("artifacts/reviews/history.xml", "<review-history version=\"1\" archive=\"history.zip\" sha256=\"" + historyDigest(bytes)
                + "\"><record path=\"" + entry + "\" language=\"en\" source-revision=\"" + "0".repeat(40)
                + "\" source-path=\"docs/feedback/Review.md\" sha256=\"" + historyDigest(declared) + "\"/></review-history>");
    }

    private static String historyDigest(byte[] bytes) throws Exception {
        StringBuilder hash = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes)) hash.append(String.format("%02x", value & 0xff));
        return hash.toString();
    }

}
