package com.atf.governance;

import atf.governance.changes.TestChangeGate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Supplies this TestNG reactor's policy inputs to the published Git admission gate. */
public class TestChangeGovernanceTest {
    private static final String PROFILE = "config/test-change-paths.txt";
    private static final Path FEEDBACK = Path.of("docs/feedback");
    private static final Path BASELINE = Path.of("docs/governance/ATF_Test_Changes_Baseline.md");

    @Test
    public void protectedChangesHaveAnEligibleControl() throws Exception {
        Path root = GovernanceFiles.root();
        var roots = Files.readAllLines(root.resolve(PROFILE));
        var required = new ArrayList<>(List.of("pom.xml", PROFILE, "config/atf-native-test-matrix.json",
                "config/atf-documentation-tools.json"));
        var modules = GovernanceFiles.pom(root.resolve("pom.xml")).getElementsByTagName("module");
        for (int i = 0; i < modules.getLength(); i++) {
            String module = modules.item(i).getTextContent().strip();
            required.add(module + "/pom.xml");
            required.add(module + "/src/test/");
        }
        Assert.assertEquals(roots.stream().sorted().toList(), required.stream().sorted().toList(),
                "TEST-CHANGE-PROFILE: protect each Maven module's tests, test resources and runner configuration");

        String base = TestChangeGate.baseRef(System.getProperty(TestChangeGate.BASE_PROPERTY), System.getenv());
        String evidence = System.getProperty(TestChangeGate.EVIDENCE_DIRECTORY_PROPERTY, "");
        var result = TestChangeGate.evaluate(root, base, FEEDBACK, BASELINE, roots, LocalDate.now(Clock.systemUTC()),
                evidence.isBlank() ? null : Path.of(evidence));
        Assert.assertTrue(result.accepted(), String.join(System.lineSeparator(), result.violations()));
    }
}
