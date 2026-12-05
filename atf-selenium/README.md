# atf-selenium

The Selenium adapter implements Core UI contracts with WebDriver and owns Chrome session acquisition. Consumers keep neutral UIActions and select this provider before the browser lifecycle starts.

<a id="overview"></a>
<a id="at-a-glance"></a>
## At a glance

| Decision | Contract |
|---|---|
| Result | Chrome sessions behind the neutral UI contract |
| Consumer boundary | Core selects the provider; the adapter owns WebDriver resources |
| Verify | [Local suite](src/test/resources/suites/framework-local.xml): Provider, engine and network components; no browser launch |

<a id="module-technologies"></a>
<details>
<summary><strong>Technology stack — roles and Maven scopes</strong></summary>

| Technology | Role in this module | Maven scope |
|---|---|---|
| [Core](../atf-core/README.md) | Neutral contracts, configuration and lifecycle | `compile` |
| Selenium Java | WebDriver and Chrome session implementation | `compile` |
| Gson | JSON for network evidence | `compile` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Shared private verification helpers | `test` |
| Mockito | Isolated collaborator substitution in owned tests | `test` |

`compile` supplies compilation and runtime APIs; `runtime` adds the execution binding. `provided` is compiler support; `test` stays in private module verification. The [module POM](pom.xml) owns direct declarations and inherited versions; transitive dependencies are not duplicated here.

Coordinates: `com.ai:atf-selenium:1.0.0`. The [parent](../pom.xml) sets the Java 11 target.

</details>

<a id="module-boundary"></a>
### Module boundary

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Lifecycle["Core UI lifecycle"] -. discovery .-> Provider["Provider"]
    Provider -->|provides| Engine["Engine"]
    Actions["Neutral UIActions"] -->|delegates| Engine
    Engine -->|owns| Session["Chrome session"]
```

<details>
<summary><strong>Legend: selection and session ownership</strong></summary>

- Core lifecycle uses UIEngineFactory and the registry for ServiceLoader selection; the dotted arrow summarizes that discovery.
- The provider creates the Selenium engine; UIActions uses it through the neutral contract.
- The engine owns its session; SDK types stay in the adapter.

</details>

## Ownership and entry points

The [Selenium engine package](src/main/java/com/ui/engine/selenium)
owns WebDriver lifecycle, element actions and reads, selector translation,
screenshots, zoom and network evidence. The module registers its
UiEngineProvider through ServiceLoader.

The [provider](src/main/java/com/ui/engine/selenium/SeleniumProvider.java)
creates the [engine](src/main/java/com/ui/engine/selenium/SeleniumEngine.java);
the [browser session](src/main/java/com/ui/engine/selenium/SeleniumBrowserSession.java)
delegates ChromeDriver creation to the adapter's driver factory.


## Dependencies and configuration

Shared [Core settings](../atf-core/src/main/resources/framework.properties)
control headless execution, window size, zoom, waits and screenshots.
[SeleniumChromeDriverFactory](src/main/java/com/ui/engine/selenium/SeleniumChromeDriverFactory.java)
prefers an explicit `webdriver.chrome.driver`, then its usable cached driver
path, then Selenium Manager. Keep browser/driver acceptance evidence tied to
the actual installed versions.

## Consumer example

Install `com.ai:atf-selenium:1.0.0` in the consumer project; Core is transitive.
Add `com.ai:atf-reporting:1.0.0` when published report evidence is required.
Configure the consumer before TestNG starts:

<details>
<summary><strong>Complete configuration and consumer example</strong></summary>

```properties example
ui.engine=selenium
ui.headless=true
ui.wait.timeout.seconds=8
```

This is a complete illustrative consumer class, not a repository test selection.
It uses Core's neutral actions and a local data fixture:

```java compile
import com.ui.runtime.BaseTestUI;
import com.ui.runtime.DriverManager;
import com.ui.support.actions.UIActions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class SeleniumUiExampleTest extends BaseTestUI {
    @Test
    public void displaysTheEnteredName() {
        String html = "<!doctype html><html lang='en'><body>"
                + "<label for='name'>Name</label><input id='name'>"
                + "<button id='show' onclick=\"document.getElementById('result').textContent="
                + "document.getElementById('name').value\">Show name</button>"
                + "<p id='result' aria-live='polite'></p></body></html>";
        String page = "data:text/html;charset=UTF-8,"
                + URLEncoder.encode(html, StandardCharsets.UTF_8).replace("+", "%20");
        DriverManager.getEngine().open(page);
        UIActions.type("#name", "Name input", "Reader");
        UIActions.click("#show", "Show name");
        Assert.assertEquals(UIActions.getText("#result", "Displayed name"), "Reader");
    }
}
```

The inherited hooks create and close the thread-owned browser session. The
action/assertion code is shared with the [Playwright example](../atf-playwright/README.md#consumer-example);
the installed provider and the pre-setup `ui.engine` setting select the adapter.

</details>

## Acquisition failure and cleanup

After a driver is acquired, any timeout/window/startup-handle failure closes that
exact driver. A factory failure supplies no driver to close. Preserve the
original RuntimeException or Error and attach a distinct quit failure as
suppressed evidence; a failure cannot suppress itself.

The existing [provider test](src/test/java/com/ui/engine/selenium/SeleniumProviderTest.java)
injects the factory and driver collaborators without starting Chrome. Success
still uses and closes the same owned driver. Real browser/driver compatibility
retains its separate native acceptance boundary.

<a id="verification-packages"></a>
<details>
<summary><strong>Verification packages and private fixtures</strong></summary>

Provider, observation, network and internal-engine contracts all use com.ui.engine.selenium and its subpackages. They remain private tests; cross-provider comparisons belong to governance.

See the [verification package map](../docs/testing/Module_Test_Ownership.md#verification-package-map) for owner rules, exact exceptions and migration obligations.

</details>

## Verification

From an isolated reactor copy:

<details>
<summary><strong>Run Verification commands</strong></summary>

```powershell
mvn -B -ntp -pl atf-selenium -am test
mvn -B -ntp -pl atf-selenium -am "-Dtest=SeleniumBrowserContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

The default selection verifies the provider without starting a browser.

The owned browser class retains existing locator and real-response checks for
Selenium. The peer adapter has its own class and selection. Follow
[browser preparation](../docs/testing/execution/Testing_Commands.md#browser-preparation-and-checks).

Screenshot and publication checks remain owned by Reporting.

| Behavior | Existing executable source |
|---|---|
| Locators, actual local response method/status/body and bounded mismatches | [Locator/network parity contracts](src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java) |
| Browser screenshots and window settings | [Screenshot smoke contracts](../atf-reporting/src/test/java/com/reporting/contract/screenshot/UiEngineScreenshotSmokeTest.java) |
| Final screenshot/report attachment lifecycle | [Final screenshot contracts](../atf-reporting/src/test/java/com/reporting/contract/screenshot/FinalUiScreenshotContractTest.java) |

Source identifiers, comments, logs and assertion messages **MUST be in English**.
Canonical documentation is English; Romanian README translations follow the
[edition contract](../docs/governance/Readme_Editions.md). Follow the [code/documentation policy](../docs/governance/Code_And_Documentation_Policy.md)
and its [source scanner regression cases](../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java).

The [maintained browser/driver/CDP matrix](../docs/testing/execution/Testing_Commands.md#selenium-pinned-manager-route)
owns exact versions and portable preparation. It uses the existing Manager route
with an explicitly selected browser and a separate empty ATF fallback cache;
an explicit or cached driver can otherwise bypass Manager's browser selection.
Historical qualification remains in [review artifacts](../docs/quality/Review_Evidence.md#retained-snapshots);
current preparation and version choices belong to the matrix above.
