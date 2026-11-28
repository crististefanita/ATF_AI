package com.atf.ui.component.config;

import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.AtfContractRef;
import com.support.contract.ids.AtfContractSteps;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.yaml.AtfCoreYamlContractCatalog;
import com.support.contract.yaml.model.AtfCoreYamlUiEngineSpec;
import com.support.config.ConfigManager;
import com.reporting.listener.TestListener;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.FRAMEWORK_RUNTIME_UI_DEFAULTS)
@AtfContractRef(AtfContractNarrativeIds.Contract.FRAMEWORK_RUNTIME_UI_DEFAULTS_CLASS)
@Listeners(TestListener.class)
public class FrameworkRuntimeUiDefaultsContractTest {

    private static final Path FRAMEWORK_PROPERTIES = com.support.contract.ids.AtfSourcePaths.MAIN_RESOURCES_ROOT.resolve("framework.properties");

    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.FRAMEWORK_RUNTIME_UI_DEFAULTS_PROPERTIES)
    public void frameworkPropertiesPublishesCanonicalUiRuntimeDefaults() throws IOException {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "frameworkPropertiesPublishesCanonicalUiRuntimeDefaults"
        );
        AtfContractSteps.expected(contract);

        Properties properties = loadFrameworkProperties();
        StringBuilder observed = new StringBuilder();

        for (Map.Entry<String, String> entry : expectedUiDefaults().entrySet()) {
            String key = entry.getKey();
            String expectedValue = entry.getValue();
            String actualValue = properties.getProperty(key, "").trim();
            observed.append(key).append("=").append(actualValue).append(" | ");

            Assert.assertEquals(
                    actualValue,
                    expectedValue,
                    key + " must remain aligned with the canonical UI runtime defaults"
            );
        }

        AtfContractSteps.observed("source=" + FRAMEWORK_PROPERTIES + " | " + observed);
        AtfContractSteps.verdict(
                "framework.properties keeps the canonical UI runtime defaults explicit and auditable.",
                contract.repairHint()
        );
    }

    private static Properties loadFrameworkProperties() throws IOException {
        Assert.assertTrue(
                Files.exists(FRAMEWORK_PROPERTIES),
                "framework.properties must exist at " + FRAMEWORK_PROPERTIES
        );

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FRAMEWORK_PROPERTIES)) {
            properties.load(input);
        }
        return properties;
    }

    private static Map<String, String> expectedUiDefaults() {
        return AtfCoreYamlContractCatalog.uiEngineContracts().stream()
                .filter(spec -> "ui-default".equals(spec.kind()))
                .collect(Collectors.toUnmodifiableMap(
                        AtfCoreYamlUiEngineSpec::key,
                        AtfCoreYamlUiEngineSpec::value
                ));
    }
}
