package com.atf.governance.ui;

import com.reporting.listener.TestListener;
import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.ids.AtfContractSteps;
import com.ui.engine.UIEngine;
import com.ui.engine.playwright.PlaywrightEngine;
import com.ui.engine.selenium.SeleniumEngine;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.UI_ENGINE_ACTION_PARITY)
@AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_CLASS)
@Listeners(TestListener.class)
public class UiEngineAdapterActionContractTest {
    @Test
    @AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_ADAPTER_BOUNDARY)
    public void concreteEnginesStayBehindUiEngineContract() {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "concreteEnginesStayBehindUiEngineContract"
        );
        AtfContractSteps.expected(contract);

        Assert.assertTrue(UIEngine.class.isAssignableFrom(SeleniumEngine.class));
        Assert.assertTrue(UIEngine.class.isAssignableFrom(PlaywrightEngine.class));

        AtfContractSteps.observed("selenium.assignable=true | playwright.assignable=true");
        AtfContractSteps.verdict(
                "Concrete engines remain interchangeable at test-layer boundaries.",
                contract.repairHint()
        );
    }
}
