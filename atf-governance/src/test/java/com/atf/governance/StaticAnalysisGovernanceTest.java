package com.atf.governance;

import org.testng.Assert;
import org.testng.annotations.Test;
import java.nio.file.Files;

public class StaticAnalysisGovernanceTest {
    @Test
    public void maintainedAuditProfilePinsToolsAndPreservesMainAndTestDiscovery() throws Exception {
        Assert.assertEquals(StaticAnalysisRules.validate(GovernanceFiles.root()), java.util.List.of());
        Assert.assertEquals(StaticAnalysisRules.validateCoverage(GovernanceFiles.root()), java.util.List.of());
    }

    @Test
    public void scopeVersionAndSuppressionBypassesHaveHintsAndRealRepairs() throws Exception {
        try (GovernanceFiles.Fixture fixture = new GovernanceFiles.Fixture()) {
            String original = Files.readString(GovernanceFiles.root().resolve("pom.xml"));
            String pmd = Files.readString(GovernanceFiles.root().resolve("config/quality/pmd.xml"));
            fixture.write("config/quality/pmd.xml", pmd);
            String checkstyle = Files.readString(GovernanceFiles.root().resolve("config/quality/checkstyle.xml"));
            fixture.write("config/quality/checkstyle.xml", checkstyle);
            for (String broken : java.util.List.of(
                    original.replace("<includeTests>true</includeTests>", "<includeTests>false</includeTests>"),
                    original.replace("<version>4.10.5.0</version>", "<version>LATEST</version>"),
                    original.replace("<effort>Max</effort>", "<effort>Max</effort><excludeFilterFile>everything.xml</excludeFilterFile>"),
                    original.replace("<skipPmdError>false</skipPmdError>", "<skipPmdError>true</skipPmdError>"),
                    original.replace("<version>14.5.0</version>", "<version>LATEST</version>"),
                    original.replace("<groupId>com.github.spotbugs</groupId>", "<groupId>unexpected.owner</groupId>"),
                    original.replace("<effort>Max</effort>", "<effort>Max</effort><onlyAnalyze>one.Type</onlyAnalyze>"),
                    original.replace("<skipEmptyReport>false</skipEmptyReport>", "<skipEmptyReport>true</skipEmptyReport>"),
                    original.replace("<renderSuppressedViolations>true</renderSuppressedViolations>", "<renderSuppressedViolations>false</renderSuppressedViolations>"),
                    original.replace("<id>quality-audit</id>", "<id>quality-audit</id><activation><activeByDefault>true</activeByDefault></activation>"),
                    original.replace("</profiles>", "<profile><id>quality-audit</id></profile></profiles>"),
                    original.replace("${maven.multiModuleProjectDirectory}/config/quality/pmd.xml", "another-ruleset.xml"))) {
                fixture.write("pom.xml", broken);
                java.util.List<String> findings = StaticAnalysisRules.validate(fixture.root);
                Assert.assertFalse(findings.isEmpty());
                Assert.assertTrue(findings.stream().allMatch(finding -> finding.contains("Repair hint:") && finding.contains("docs/quality/Static_Analysis.md")));
                fixture.write("pom.xml", original);
                Assert.assertEquals(StaticAnalysisRules.validate(fixture.root), java.util.List.of());
            }
            fixture.write("config/quality/pmd.xml", "<ruleset/>");
            Assert.assertTrue(StaticAnalysisRules.validate(fixture.root).stream().anyMatch(finding -> finding.contains("QUALITY-RULESET")));
            fixture.write("config/quality/pmd.xml", pmd);
            Assert.assertEquals(StaticAnalysisRules.validate(fixture.root), java.util.List.of());
            fixture.write("config/quality/checkstyle.xml", "<module name=\"Checker\"/>");
            Assert.assertTrue(StaticAnalysisRules.validate(fixture.root).stream().anyMatch(finding -> finding.contains("QUALITY-RULESET")));
            fixture.write("config/quality/checkstyle.xml", checkstyle);
            Assert.assertEquals(StaticAnalysisRules.validate(fixture.root), java.util.List.of());
            assertCoverageControls(fixture, original);
        }
    }

    private static void assertCoverageControls(GovernanceFiles.Fixture fixture, String original) throws Exception {
        String signature = "<id>coverage-audit</id>";
        int begin = original.lastIndexOf("<profile>", original.indexOf(signature)), end = original.indexOf("</profile>", begin) + "</profile>".length();
        String profile = original.substring(begin, end);
        java.util.List<String> mutations = java.util.List.of(
                profile.replace("0.8.16", "LATEST"), profile.replace("org.jacoco", "unreviewed.owner"),
                profile.replace(signature, signature + "<activation><activeByDefault>true</activeByDefault></activation>"),
                profile.replace("<goal>prepare-agent</goal>", "<goal>help</goal>"),
                profile.replace("<phase>verify</phase>", "<phase>test</phase>"),
                profile.replace("<append>false</append>", "<append>true</append>"),
                profile.replace("@{atf.coverage.argLine}", "${atf.coverage.argLine}"),
                profile.replace(" ${argLine}", ""), profile.replace("<forkCount>1</forkCount>", "<forkCount>0</forkCount>"),
                profile.replace("<reuseForks>true</reuseForks>", "<reuseForks>false</reuseForks>"),
                profile.replace("<format>XML</format>", ""),
                profile.replace("<append>false</append>", "<append>false</append><excludes><exclude>**</exclude></excludes>"),
                profile.replace("<append>false</append>", "<append>false</append><skip>true</skip>"),
                profile.replace("${project.build.directory}/coverage/report", "reports/current"));
        for (String mutation : mutations) {
            Assert.assertNotEquals(mutation, profile, "A coverage control must change a real source setting.");
            fixture.write("pom.xml", original.replace(profile, mutation));
            java.util.List<String> findings = StaticAnalysisRules.validateCoverage(fixture.root);
            Assert.assertFalse(findings.isEmpty());
            Assert.assertTrue(findings.stream().allMatch(finding -> finding.contains("Repair hint:") && finding.contains("docs/quality/Test_Coverage.md")));
            fixture.write("pom.xml", original);
            Assert.assertEquals(StaticAnalysisRules.validateCoverage(fixture.root), java.util.List.of());
        }
        for (String changed : java.util.List.of(original.replace(profile, ""), original.replace(profile, profile + profile))) {
            fixture.write("pom.xml", changed);
            Assert.assertTrue(StaticAnalysisRules.validateCoverage(fixture.root).stream().anyMatch(x -> x.contains("COVERAGE-PROFILE")));
        }
        fixture.write("pom.xml", original);
        Assert.assertEquals(StaticAnalysisRules.validateCoverage(fixture.root), java.util.List.of());
    }
}
