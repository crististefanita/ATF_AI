# atf-playwright

The Playwright adapter implements Core UI contracts with Playwright. Consumers keep neutral UIActions and select this provider before the browser lifecycle starts.

<a id="overview"></a>
<a id="at-a-glance"></a>
## At a glance

| Decision | Contract |
|---|---|
| Result | Playwright sessions behind the neutral UI contract |
| Consumer boundary | Select the provider before Core starts the class-scoped session |
| Verify | [Local suite](src/test/resources/suites/framework-local.xml): Provider acquisition, cleanup and observations; no browser launch |

<a id="module-technologies"></a>
<details>
<summary><strong>Technology stack — roles and Maven scopes</strong></summary>

| Technology | Role in this module | Maven scope |
|---|---|---|
| [Core](../atf-core/README.md) | Neutral contracts, configuration and lifecycle | `compile` |
| Playwright | Browser sessions, actions and observations | `compile` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Shared private verification helpers | `test` |
| Mockito | Isolated collaborator substitution in owned tests | `test` |

`compile` supplies compilation and runtime APIs; `runtime` adds the execution binding. `provided` is compiler support; `test` stays in private module verification. The [module POM](pom.xml) owns direct declarations and inherited versions; transitive dependencies are not duplicated here.

Coordinates: `com.ai:atf-playwright:1.0.0`. The [parent](../pom.xml) sets the Java 11 target.

</details>

<a id="module-boundary"></a>
### Module boundary

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Lifecycle["Core UI lifecycle"] -. discovery .-> Provider["Provider"]
    Provider -->|provides| Engine["Engine"]
    Actions["Neutral UIActions"] -->|delegates| Engine
    Engine -->|owns| Session["Browser session"]
```

<details>
<summary><strong>Legend: selection and session ownership</strong></summary>

- Core lifecycle uses UIEngineFactory and the registry for ServiceLoader selection; the dotted arrow summarizes that discovery.
- The provider creates the Playwright engine; UIActions uses it through the neutral contract.
- The engine owns its session; SDK types stay in the adapter.

</details>

## Ownership and entry points

The [Playwright engine package](src/main/java/com/ui/engine/playwright)
owns browser/context/page lifecycle, element actions and reads, locator
translation, screenshots, zoom and network evidence. The module registers its
UiEngineProvider through ServiceLoader.

The [provider](src/main/java/com/ui/engine/playwright/PlaywrightProvider.java)
creates the [engine](src/main/java/com/ui/engine/playwright/PlaywrightEngine.java);
the [browser session](src/main/java/com/ui/engine/playwright/PlaywrightBrowserSession.java)
owns Playwright browser/context/page creation and cleanup.


## Dependencies and configuration

[Core defaults](../atf-core/src/main/resources/framework.properties) select Playwright with headless execution.

- Shared UI keys control window size, zoom, waits and screenshots.
- PLAYWRIGHT_BROWSERS_PATH can select an external browser cache.
- Use the SDK's bundled Node runtime for the maintained setup.

## Consumer example

Install `com.ai:atf-playwright:1.0.0` in the consumer project; it brings Core
transitively. Reporting is optional and comes from `com.ai:atf-reporting:1.0.0`.
Configure the consumer before TestNG starts, using its configuration file or
equivalent JVM properties:

<details>
<summary><strong>Complete configuration and consumer example</strong></summary>

```properties example
ui.engine=playwright
ui.headless=true
ui.wait.timeout.seconds=8
```

This complete illustrative class belongs in the consumer project. It is not a
repository test selection. It uses the neutral API and a local data page, with
no public application dependency:

```java compile
import com.ui.runtime.BaseTestUI;
import com.ui.runtime.DriverManager;
import com.ui.support.actions.UIActions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class PlaywrightUiExampleTest extends BaseTestUI {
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

BaseTestUI owns the class-scoped session hooks. Set the engine before setup,
rather than changing it after a test method has started. The same consumer
action/assertion code also works with the [Selenium configuration](../atf-selenium/README.md#consumer-example).

</details>

## Acquisition failure and cleanup

If launch, context/page creation or window setup fails, release only acquired
resources in reverse order. A persistent context owns its browser; close the
context and Playwright, then remove the temporary profile. Preserve the original
failure and retain distinct cleanup causes as suppressed exceptions.

The existing [provider test](src/test/java/com/ui/engine/playwright/PlaywrightProviderTest.java)
uses a package-local acquisition seam to exercise success, RuntimeException,
Error and cleanup failures without browser launch. Normal close preserves its
first failure while still closing later resources. Real process termination
retains its separate native-browser proof boundary.

<a id="verification-packages"></a>
<details>
<summary><strong>Verification packages and private fixtures</strong></summary>

Provider contracts stay under com.ui.engine.playwright beside their implementation namespace. Their current package access is deliberate; test fixtures do not widen the public runtime API.

See the [verification package map](../docs/testing/Module_Test_Ownership.md#verification-package-map) for owner rules, exact exceptions and migration obligations.

</details>

## Verification

From an isolated reactor copy:

<details>
<summary><strong>Run Verification commands</strong></summary>

```powershell
mvn -B -ntp -pl atf-playwright -am test
mvn -B -ntp -pl atf-playwright -am "-Dtest=PlaywrightBrowserContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

The default selection verifies the provider without starting a browser.

The owned browser class retains existing locator and real-response checks for
Playwright. The peer adapter has its own class and selection. Follow
[browser preparation](../docs/testing/execution/Testing_Commands.md#browser-preparation-and-checks).

Screenshot and publication checks remain owned by Reporting.

| Behavior | Existing executable source |
|---|---|
| Locators, observed local request/response and negative response matching | [Locator/network parity contracts](src/test/java/com/ui/engine/playwright/PlaywrightBrowserContractTest.java) |
| Browser screenshots and configured window behavior | [Screenshot smoke contracts](../atf-reporting/src/test/java/com/reporting/contract/screenshot/UiEngineScreenshotSmokeTest.java) |
| Screenshot/report attachment lifecycle | [Final screenshot contracts](../atf-reporting/src/test/java/com/reporting/contract/screenshot/FinalUiScreenshotContractTest.java) |

Identifiers, comments, logs and assertion messages **MUST be in English**.
Canonical documentation is English; Romanian README translations follow the
[edition contract](../docs/governance/Readme_Editions.md). Apply the [code/documentation policy](../docs/governance/Code_And_Documentation_Policy.md)
and retain meaningful [scanner fixtures](../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java).
