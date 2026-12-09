package com.atf.governance.layout;

import com.atf.governance.GovernanceFiles;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Files;

public class DirectoryLayoutGovernanceTest {
    @Test
    public void maintainedDocumentationAndVerificationDirectoriesRespectEightDirectFiles() throws Exception {
        var findings = DirectoryLayoutRules.validate(GovernanceFiles.root());
        Assert.assertTrue(findings.isEmpty(), GovernanceFiles.problems(findings));
    }

    @Test
    public void ninthFileFailsIncludingHelpersReadmesResourcesAndToolTestsThenARealMoveRepairsIt() throws Exception {
        for (String directory : new String[] {"atf-core/src/main/java/com/product", "atf-core/src/test/java/com/checks", "atf-core/src/test/resources/cases", "tools/checks"}) {
            try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
                String sentinel = directory.startsWith("tools") ? "rule.test.mjs" : "helper.txt";
                fixture.write(directory + "/" + sentinel, "Owned source.\n");
                for (int index = 1; index < 8; index++) fixture.write(directory + "/file" + index + ".txt", "Owned source.\n");
                Assert.assertTrue(DirectoryLayoutRules.validate(fixture.root).isEmpty(), "Eight files must pass.");
                fixture.write(directory + "/README-extra.md", "# Ninth file\n");
                var findings = DirectoryLayoutRules.validate(fixture.root);
                Assert.assertEquals(findings.size(), 1);
                Assert.assertTrue(findings.get(0).contains("maximum=8") && findings.get(0).contains("README-extra.md"));
                Assert.assertTrue(GovernanceFiles.hasDiagnosticHelp(findings.get(0)));
                Files.createDirectories(fixture.root.resolve(directory + "/details"));
                Files.move(fixture.root.resolve(directory + "/README-extra.md"), fixture.root.resolve(directory + "/details/README.md"));
                Assert.assertTrue(DirectoryLayoutRules.validate(fixture.root).isEmpty(), "A child directory has its own direct-file budget.");
                fixture.write("atf-core/target/ignored/README.md", "# Generated output\n");
                for (int index = 0; index < 10; index++) fixture.write("atf-core/target/ignored/out" + index + ".txt", "Generated\n");
                Assert.assertTrue(DirectoryLayoutRules.validate(fixture.root).isEmpty(), "Disposable target output is not authored source.");
            }
        }
        try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
            for (int index = 0; index < 9; index++) fixture.write("atf-core/src/test/resources/target/case" + index + ".json", "{}\n");
            Assert.assertEquals(DirectoryLayoutRules.validate(fixture.root).size(), 1,
                    "A generated-output name inside the maintained test source tree must not bypass the budget.");
            Files.delete(fixture.root.resolve("atf-core/src/test/resources/target/case8.json"));
            Assert.assertTrue(DirectoryLayoutRules.validate(fixture.root).isEmpty());
        }
    }

    @Test
    public void documentationGroupsCountIndexesDocumentsAndChildGroups() throws Exception {
        for (String docs : new String[] {"docs", "atf-api/docs"}) {
            try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
                fixture.write(docs + "/README.md", "# Documentation\n");
                for (int index = 1; index <= 6; index++) fixture.write(docs + "/Guide" + index + ".md", "# Guide\n");
                fixture.write(docs + "/api/README.md", "# API\n");
                Assert.assertTrue(DirectoryLayoutRules.validate(fixture.root).isEmpty(), "Index, six guides, and one child form eight entries.");

                fixture.write(docs + "/evidence/Contract.md", "# Evidence\n");
                var findings = DirectoryLayoutRules.validate(fixture.root);
                Assert.assertEquals(findings.size(), 2);
                for (String code : new String[] {"DOC-DIRECTORY-SIZE", "DOC-DIRECTORY-INDEX"}) {
                    Assert.assertTrue(findings.stream().anyMatch(finding -> finding.contains(code) && finding.contains("evidence")
                            && GovernanceFiles.hasDiagnosticHelp(finding)), GovernanceFiles.problems(findings));
                }

                fixture.write(docs + "/evidence/README.md", "# Evidence\n");
                Files.move(fixture.root.resolve(docs + "/Guide6.md"), fixture.root.resolve(docs + "/api/Guide6.md"));
                fixture.write(docs + "/target/generated/report.md", "# Generated output\n");
                Assert.assertTrue(DirectoryLayoutRules.validate(fixture.root).isEmpty(), "A real owner split and its index repair the same tree.");
            }
        }
    }
}