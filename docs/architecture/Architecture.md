# Framework architecture

Find the module that owns the change, then follow either the API or UI execution path. The parent POM builds seven modules at a shared version.

<a id="module-ownership"></a>
## Module ownership

Compile dependencies point from the consumer to the library named in its POM. Core owns shared configuration, the UI contract and reporting interfaces.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    API["atf-api"] -->|uses| Core["atf-core"]
    PW["atf-playwright"] -->|uses UI SPI| Core
    SE["atf-selenium"] -->|uses UI SPI| Core
    Reporting["atf-reporting"] -->|uses| Core
    Tests["atf-tests"] -->|uses| API
    Tests -->|uses| Core
```

<details>
<summary><strong>Legend — compile dependencies</strong></summary>

- Each arrow names a direct compile dependency inside the reactor.
- The test table covers private verification wiring. Governance uses the shared kit outside this reactor.

</details>

| Module | Source ownership |
|---|---|
| [atf-core](../../atf-core/README.md) | com.support, neutral com.reporting, neutral com.ui and UIActions |
| [atf-api](../../atf-api/README.md) | com.api: REST Assured execution, API lifecycle and response contracts |
| [atf-playwright](../../atf-playwright/README.md) | com.ui.engine.playwright |
| [atf-selenium](../../atf-selenium/README.md) | com.ui.engine.selenium |
| [atf-reporting](../../atf-reporting/README.md) | Reporting providers, adapters, listeners, attachment publication, runtime audit and aggregate writers |
| [atf-governance](../../atf-governance/README.md) | Rules/helpers in main; annotated governance tests and reviewed method inventory in test |
| [atf-tests](../../atf-tests/README.md) | Main: product helpers; test: application and cross-provider checks |

<details>
<summary><strong>Test-only dependencies</strong></summary>

| Owner | Reactor dependencies for verification |
|---|---|
| atf-tests | Playwright, Selenium and Reporting |
| atf-governance | Core, API, Playwright, Selenium and Reporting |
| atf-reporting | Playwright and Selenium |
| Core fixture JAR | API, Playwright, Selenium, Reporting, Governance and Tests |

The table shows direct test dependencies. Core fixtures use classifier `tests` and type `test-jar`.

</details>

See [module test ownership](../testing/Module_Test_Ownership.md) for private fixtures and package migration.

<a id="provider-composition"></a>
## Provider composition

TestNG setup delegates from BaseTestUI to DriverManager. The registry selects one provider through Java ServiceLoader using `ui.engine`. A read goes through UIActions to that thread’s engine.

```mermaid
%%{init: {"sequence":{"width":104,"height":46,"actorMargin":22,"messageMargin":15,"diagramMarginX":8,"diagramMarginY":8,"wrap":true,"mirrorActors":false}}}%%
sequenceDiagram
    participant Test as TestNG / test
    participant Core as Core
    participant Registry as UI registry
    participant Adapter as UI adapter
    participant Browser as Browser
    Test->>Core: Start UI setup
    Core->>Registry: Select engine
    Registry->>Adapter: Create session
    Adapter->>Browser: Open browser
    Test->>Core: Read text
    Core->>Adapter: Read element
    Adapter->>Browser: Read page
    Browser-->>Adapter: Page text
    Adapter-->>Core: Observed value
    Core-->>Test: Return value
    Core->>Adapter: Release session
    Adapter->>Browser: Close browser
```

<details>
<summary><strong>Legend — browser session and observation</strong></summary>

- Solid arrows are calls. Dotted arrows carry the observed text back to the test.
- Core owns setup and cleanup. The selected adapter owns browser resources; the test owns its assertion.

</details>

<details>
<summary><strong>References — UI lifecycle owners</strong></summary>

- [UI test setup and teardown](../../atf-core/src/main/java/com/ui/runtime/BaseTestUI.java)
- [Thread-owned engine](../../atf-core/src/main/java/com/ui/runtime/DriverManager.java)
- [Text observation](../../atf-core/src/main/java/com/ui/support/actions/UiReadActions.java)

- [Provider selection](../../atf-core/src/main/java/com/ui/engine/UiEngineRegistry.java)

</details>

API-only checks use the [request executor](../../atf-api/src/main/java/com/api/client/execution/ApiRequestExecutor.java) in atf-api. Browser session ownership belongs to the UI path. Both routes can use the neutral [reporting contract](#reporting-and-evidence).

<a id="configuration-and-resources"></a>
## Configuration and source ownership

| Area | Owner | Rule |
|---|---|---|
| Runtime configuration | [ConfigManager](../../atf-core/src/main/java/com/support/config/ConfigManager.java) | Classpath defaults or an explicit file; JVM overrides win per setting |
| Product fixtures and schemas | atf-tests | Packaged under `src/main/resources` |
| Native test inputs | Owning verification module | Suite XML and method inventory remain test resources |
| Source governance | Reactor root and owning module | Resolve paths from that source tree |

## Observable product evidence

[Invoice evidence checks](../../atf-tests/src/test/java/com/ui/tests/component/InvoiceEvidenceContractTest.java)
protect the exact customer row observed in the invoice list. Opening details
with a creation-response ID still requires observing that matching row.
Admin status evidence records the persisted selection after reopening the edit
page and the matching order row. A persisted value and its visible label remain
separate observations.

[Registration submission checks](../../atf-tests/src/test/java/com/ui/tests/component/RegistrationSubmissionContractTest.java)
protect one submission of one identity. Callers validate the observed result;
a form error does not trigger an implicit replacement customer.

## Reporting and evidence

[atf-reporting](../../atf-reporting/README.md) owns Extent. Core owns the neutral reporting types and the TestNG bridge.

| Input | Route | What is retained |
|---|---|---|
| ReportLogger and StepLogger operations | [ReportingBackend SPI](../../atf-core/src/main/java/com/reporting/spi/ReportingBackend.java) → [DefaultReportingBackend](../../atf-reporting/src/main/java/com/reporting/DefaultReportingBackend.java) via ServiceLoader | Steps and status for the current test |
| TestNG lifecycle | [Core TestListener](../../atf-core/src/main/java/com/reporting/listener/TestListener.java) → [ReportingTestListener](../../atf-reporting/src/main/java/com/reporting/listener/ReportingTestListener.java) | Verdict and owned attachments |

Runtime registries associate screenshots and final-state attachments with the test. Aggregate writers retain outcomes, counts, timing and evidence with a caller-owned descriptor.

Ordinary execution requires no historical report or calibration file.
[Testing](../testing/Testing.md) distinguishes native results, application acceptance and
artifact inspection. [Feedback](../feedback/README.md) records incomplete checks
and evidence-backed corrections.

See [test ownership and package migration](../testing/Module_Test_Ownership.md) for each module suite, shared fixtures and dependency boundaries.
