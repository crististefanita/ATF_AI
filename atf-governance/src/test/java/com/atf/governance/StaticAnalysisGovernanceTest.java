package com.atf.governance;

import org.testng.Assert;
import org.testng.annotations.Test;
import java.nio.file.Files;

public class StaticAnalysisGovernanceTest {
    @Test
    public void maintainedAuditProfilePinsToolsAndPreservesMainAndTestDiscovery() throws Exception {
        Assert.assertEquals(StaticAnalysisRules.validate(GovernanceFiles.root()), java.util.List.of());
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
        }
    }
}
