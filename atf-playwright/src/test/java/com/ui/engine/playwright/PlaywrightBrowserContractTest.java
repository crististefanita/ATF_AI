package com.ui.engine.playwright;

import com.reporting.listener.TestListener;
import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.config.UiEngineType;
import com.ui.contract.support.UiProviderBrowserContractSupport;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.UI_ENGINE_ACTION_PARITY)
@AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_CLASS)
@Listeners(TestListener.class)
public class PlaywrightBrowserContractTest extends UiProviderBrowserContractSupport {
    @AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_ADAPTER_BOUNDARY)
    @Test
    public void playwrightPrefersVisibleControlsWhenDuplicateCheckoutFieldsExist() {
        assertVisibleLocatorBehavior(UiEngineType.PLAYWRIGHT.configValue());
    }

    @DataProvider(name = "networkEngines")
    public Object[][] networkEngines() {
        return new Object[][] {{UiEngineType.PLAYWRIGHT.configValue()}};
    }

    @Test(dataProvider = "networkEngines", timeOut = 60_000)
    public void networkWaitReturnsTheActualLocalRequestAndResponse(String engineName) throws Exception {
        super.assertNetworkResponse(engineName);
    }

    @DataProvider(name = "networkMismatches")
    public Object[][] networkMismatches() {
        return new Object[][] {
                {UiEngineType.PLAYWRIGHT.configValue(), "/contract/never-observed", "POST"},
                {UiEngineType.PLAYWRIGHT.configValue(), "/contract/reply", "PATCH"}
        };
    }

    @Test(dataProvider = "networkMismatches", timeOut = 60_000)
    public void networkWaitRejectsAnObservedResponseWithTheWrongUrlOrMethod(
            String engineName, String expectedUrl, String expectedMethod) throws Exception {
        super.assertNetworkMismatch(engineName, expectedUrl, expectedMethod);
    }


}
