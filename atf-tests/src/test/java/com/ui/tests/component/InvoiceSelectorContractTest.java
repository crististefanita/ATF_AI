package com.ui.tests.component;

import com.reporting.listener.TestListener;
import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.ids.AtfRuntimeConfigSandbox;
import com.support.config.UiEngineType;
import com.support.config.UiRuntimeOptions;
import com.ui.engine.UIEngine;
import com.ui.engine.UIEngineFactory;
import com.ui.support.pages.AccountPage;
import com.ui.support.pages.AdminOrderPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.UI_ENGINE_ACTION_PARITY)
@AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_CLASS)
@Listeners(TestListener.class)
public class InvoiceSelectorContractTest {
    private AtfRuntimeConfigSandbox config;

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        AtfRuntimeConfigSandbox ownedConfig = config;
        config = null;
        if (ownedConfig != null) ownedConfig.close();
    }

    @Test
    public void seleniumInvoiceSelectorsKeepAdjacentInvoiceNumbersSeparate() {
        assertExactInvoiceSelectors(UiEngineType.SELENIUM.configValue());
    }

    @Test
    public void playwrightInvoiceSelectorsKeepAdjacentInvoiceNumbersSeparate() {
        assertExactInvoiceSelectors(UiEngineType.PLAYWRIGHT.configValue());
    }

    private void assertExactInvoiceSelectors(String engineName) {
        config = AtfRuntimeConfigSandbox.open()
                .setConfig(UiRuntimeOptions.UI_ENGINE_KEY, engineName)
                .setConfig(UiRuntimeOptions.UI_HEADLESS_KEY, Boolean.TRUE.toString())
                .setConfig(UiRuntimeOptions.UI_WAIT_TIMEOUT_SECONDS_KEY, "8");
        String html = "<html><body><table><tbody>"
                + "<tr><td>INV-424</td><td>Wrong product</td><td><button>Details</button><a>Edit</a></td></tr>"
                + "<tr><td>INV-42</td><td>Correct product</td><td>"
                + "<button onclick=\"document.querySelector('#result').textContent='details 42'\">Details</button>"
                + "<a onclick=\"document.querySelector('#result').textContent='edit 42'\">Edit</a>"
                + "</td></tr></tbody></table><div id='result'></div></body></html>";
        UIEngine engine = UIEngineFactory.create();
        try {
            engine.open("data:text/html;charset=utf-8,"
                    + URLEncoder.encode(html, StandardCharsets.UTF_8).replace("+", "%20"));
            Assert.assertTrue(engine.getText(AccountPage.invoiceRow("INV-42")).contains("Correct product"));
            Assert.assertFalse(engine.getText(AccountPage.invoiceRow("INV-42")).contains("Wrong product"));
            engine.click(AccountPage.invoiceDetailsLink("INV-42"));
            Assert.assertEquals(engine.getText("#result"), "details 42");
            engine.click(AdminOrderPage.editLink("INV-42"));
            Assert.assertEquals(engine.getText("#result"), "edit 42");
        } finally {
            engine.quit();
        }
    }
}
