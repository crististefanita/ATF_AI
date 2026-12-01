package com.atf.governance;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** Bytecode guards complement source ownership checks without starting providers. */
public class ArchitectureBytecodeGovernanceTest {
    @Test
    public void compiledRuntimeModulesRespectTheirSdkAndDependencyBoundaries() {
        Map<String, String[]> forbidden = new LinkedHashMap<>();
        forbidden.put("atf-core", new String[]{"com.api..", "com.ui.engine.selenium..", "com.ui.engine.playwright..",
                "org.openqa.selenium..", "com.microsoft.playwright..", "com.aventstack.."});
        forbidden.put("atf-api", new String[]{"com.ui..", "org.openqa.selenium..", "com.microsoft.playwright..", "com.aventstack.."});
        forbidden.put("atf-playwright", new String[]{"com.api..", "org.openqa.selenium..", "com.aventstack.."});
        forbidden.put("atf-selenium", new String[]{"com.api..", "com.microsoft.playwright..", "com.aventstack.."});
        forbidden.put("atf-reporting", new String[]{"com.api..", "org.openqa.selenium..", "com.microsoft.playwright.."});
        Path root = GovernanceFiles.root();
        for (Map.Entry<String, String[]> boundary : forbidden.entrySet()) {
            Path output = root.resolve(boundary.getKey()).resolve("target/classes");
            Assert.assertTrue(Files.isDirectory(output), "BYTECODE-INPUT: compile the owned reactor before auditing " + boundary.getKey());
            JavaClasses classes = new ClassFileImporter().importPath(output);
            Assert.assertFalse(classes.isEmpty(), "BYTECODE-INPUT: an empty import cannot prove " + boundary.getKey());
            boundary(boundary.getKey(), boundary.getValue()).check(classes);
        }
    }

    @Test
    public void aConcreteSdkLeakFailsWithAnOwnedHintAndTheRepairedContractPasses() {
        ArchRule rule = boundary("fixture", new String[]{"org.openqa.selenium.."});
        JavaClasses invalid = new ClassFileImporter().importClasses(SdkLeak.class);
        AssertionError failure = Assert.expectThrows(AssertionError.class, () -> rule.check(invalid));
        Assert.assertTrue(failure.getMessage().contains("SdkLeak"));
        Assert.assertTrue(failure.getMessage().contains("Repair hint:"));
        rule.check(new ClassFileImporter().importClasses(NeutralContract.class));
    }

    private static ArchRule boundary(String module, String[] forbidden) {
        return noClasses().should().dependOnClassesThat().resideInAnyPackage(forbidden)
                .because("BYTECODE-BOUNDARY " + module + ": Repair hint: keep concrete SDKs and cross-module dependencies in their maintained owners; see docs/quality/Static_Analysis.md");
    }

    private interface SdkLeak {
        org.openqa.selenium.WebDriver driver();
    }

    private interface NeutralContract {
        String observation();
    }
}
