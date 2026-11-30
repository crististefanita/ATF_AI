package com.ui.engine.selenium;

import com.reporting.listener.TestListener;
import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.config.UiEngineType;
import com.ui.contract.support.UiProviderBrowserContractSupport;
import com.ui.engine.UIEngine;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.CdpInfo;
import org.openqa.selenium.devtools.CdpVersionFinder;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.UI_ENGINE_ACTION_PARITY)
@AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_CLASS)
@Listeners(TestListener.class)
public class SeleniumBrowserContractTest extends UiProviderBrowserContractSupport {
    @AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_ADAPTER_BOUNDARY)
    @Test
    public void seleniumSupportsPlaywrightStyleVisibleTextLocatorsUsedByUiSupport() {
        assertVisibleLocatorBehavior(UiEngineType.SELENIUM.configValue());
    }

    @AtfContractRef(AtfContractNarrativeIds.Contract.UI_ENGINE_ACTION_PARITY_ADAPTER_BOUNDARY)
    @Test
    public void seleniumSupportsTextFallbackInsideCompositeLocators() {
        assertCompositeTextLocators(UiEngineType.SELENIUM.configValue());
    }

    @DataProvider(name = "networkEngines")
    public Object[][] networkEngines() {
        return new Object[][] {{UiEngineType.SELENIUM.configValue()}};
    }

    @Test(dataProvider = "networkEngines", timeOut = 60_000)
    public void networkWaitReturnsTheActualLocalRequestAndResponse(String engineName) throws Exception {
        super.assertNetworkResponse(engineName);
    }

    @DataProvider(name = "networkMismatches")
    public Object[][] networkMismatches() {
        return new Object[][] {
                {UiEngineType.SELENIUM.configValue(), "/contract/never-observed", "POST"},
                {UiEngineType.SELENIUM.configValue(), "/contract/reply", "PATCH"}
        };
    }

    @Test(dataProvider = "networkMismatches", timeOut = 60_000)
    public void networkWaitRejectsAnObservedResponseWithTheWrongUrlOrMethod(
            String engineName, String expectedUrl, String expectedMethod) throws Exception {
        super.assertNetworkMismatch(engineName, expectedUrl, expectedMethod);
    }

    @Override
    protected void verifyNetworkRuntime(UIEngine engine) throws Exception {
        String pinnedVersion = "158.0.8127.88";
        Field driverField = engine.getClass().getDeclaredField("driver");
        driverField.setAccessible(true);
        ChromeDriver driver = (ChromeDriver) driverField.get(engine);
        Capabilities capabilities = driver.getCapabilities();
        Assert.assertEquals(capabilities.getBrowserVersion(), pinnedVersion);
        Map<?, ?> chrome = (Map<?, ?>) capabilities.getCapability("chrome");
        Assert.assertNotNull(chrome, "ChromeDriver must report its actual driver version.");
        String driverVersion = String.valueOf(chrome.get("chromedriverVersion")).split(" ", 2)[0];
        Assert.assertEquals(driverVersion, pinnedVersion);

        CdpInfo cdp = new CdpVersionFinder().match(capabilities.getBrowserVersion())
                .orElseThrow(() -> new AssertionError("The actual browser requires a typed CDP provider."));
        Assert.assertEquals(cdp.getMajorVersion(), 158);
        Assert.assertEquals(cdp.getClass().getName(), "org.openqa.selenium.devtools.v158.v158CdpInfo");
        Assert.assertEquals(driver.getDevTools().getDomains().getClass().getName(),
                "org.openqa.selenium.devtools.v158.v158Domains",
                "The actual ChromeDriver DevTools instance must use typed CDP 158.");
        Map<String, Object> browserVersion = driver.executeCdpCommand("Browser.getVersion", Map.of());
        Assert.assertTrue(String.valueOf(browserVersion.get("product")).endsWith("/" + pinnedVersion),
                "The browser's CDP product must agree with the WebDriver capability.");

        String configuredBrowser = System.getenv("SE_BROWSER_PATH");
        Assert.assertNotNull(configuredBrowser, "Set SE_BROWSER_PATH to the pinned Chrome for Testing binary.");
        Assert.assertFalse(configuredBrowser.isBlank());
        Map<String, Object> commandLine = driver.executeCdpCommand("Browser.getBrowserCommandLine", Map.of());
        List<?> arguments = (List<?>) commandLine.get("arguments");
        Assert.assertNotNull(arguments, "The actual browser command line must identify the launched binary.");
        Assert.assertFalse(arguments.isEmpty());
        Path actualBinary = Path.of(String.valueOf(arguments.get(0))).toRealPath();
        Path expectedBinary = Path.of(configuredBrowser).toRealPath();
        Assert.assertEquals(actualBinary, expectedBinary,
                "The session must use pinned Chrome for Testing rather than an installed auto-updating Chrome.");
        Reporter.log("Pinned Selenium runtime: browser=" + capabilities.getBrowserVersion()
                + ", driver=" + driverVersion + ", typedCDP=" + cdp.getMajorVersion()
                + ", binary=" + actualBinary, true);
    }
}
