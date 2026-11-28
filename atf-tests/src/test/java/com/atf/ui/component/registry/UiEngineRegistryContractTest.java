package com.atf.ui.component.registry;

import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.AtfContractRef;
import com.support.contract.ids.AtfSourcePaths;
import com.support.config.UiEngineType;
import com.reporting.listener.TestListener;
import com.ui.engine.UIEngineFactory;
import com.ui.engine.UiEngineRegistry;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.util.Set;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.UI_ENGINE_REGISTRY_CONTRACT_TEST_SUITE)
@AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_REGISTRY_CONTRACT_TEST_CLASS)
@Listeners(TestListener.class)
public class UiEngineRegistryContractTest {

    @Test
    public void registryPublishesSupportedEngineTypes() {
        Assert.assertEquals(
                UiEngineRegistry.defaults().supportedTypes(),
                Set.of(UiEngineType.PLAYWRIGHT, UiEngineType.SELENIUM)
        );
        Assert.assertTrue(UiEngineRegistry.defaults().supportedValues().contains(UiEngineType.PLAYWRIGHT.configValue()));
        Assert.assertTrue(UiEngineRegistry.defaults().supportedValues().contains(UiEngineType.SELENIUM.configValue()));
    }

    @Test
    public void factoryDelegatesToRegistryInsteadOfConcreteSwitch() throws Exception {
        String source = Files.readString(AtfSourcePaths.mainJava(UIEngineFactory.class));

        Assert.assertTrue(source.contains("UiEngineRegistry.defaults()"));
        Assert.assertTrue(source.contains("REGISTRY.create"));
        Assert.assertFalse(source.contains("new PlaywrightEngine"));
        Assert.assertFalse(source.contains("new SeleniumEngine"));
        Assert.assertFalse(source.contains("switch ("));
    }
}
