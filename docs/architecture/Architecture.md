# Framework architecture

## Module ownership

The [parent POM](../../pom.xml) coordinates seven modules with one version. Core owns shared configuration, UI contracts and neutral reporting. API, browser and reporting libraries depend on Core. The verification modules separate reusable helpers from annotated TestNG classes.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    API["atf-api"] -->|uses| Core["atf-core"]
    PW["atf-playwright"] -->|implements| Core
    SE["atf-selenium"] -->|implements| Core
    Reporting["atf-reporting"] -->|uses| Core
    Tests["atf-tests"] -->|uses| API
    Tests -->|uses| Core
    Tests -. test .-> PW
    Tests -. test .-> SE
    Tests -. test .-> Reporting
    Governance["atf-governance"] -. inspects .-> Core
```

<details>
<summary><strong>Legend: relationships and proof boundary</strong></summary>

- Solid arrows show selected compile dependencies.
- Dotted arrows marked test show verification dependencies; the governance arrow represents source inspection.
- Core exposes no REST Assured, Playwright, Selenium or Extent SDK types.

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

Packages now omit ai/core segments. Public simple names remain; fully qualified
names change. Module ownership, scopes and imports together define the boundary.

## Provider composition

A UI test calls Core through [UIActions](../../atf-core/src/main/java/com/ui/support/actions/UIActions.java). Core keeps a thread-owned [UIEngine](../../atf-core/src/main/java/com/ui/engine/UIEngine.java). The [registry](../../atf-core/src/main/java/com/ui/engine/UiEngineRegistry.java) selects the installed [provider](../../atf-core/src/main/java/com/ui/engine/UiEngineProvider.java) using `ui.engine` and Java ServiceLoader.

The example follows a single read. The browser observation travels through the selected adapter and Core before the test asserts it.

```mermaid
%%{init: {"sequence":{"width":104,"height":52,"actorMargin":26,"messageMargin":16,"diagramMarginX":8,"diagramMarginY":8,"wrap":true,"mirrorActors":false}}}%%
sequenceDiagram
    participant Test as Test
    participant Core as Core
    participant Registry as UI registry
    participant Adapter as UI adapter
    participant Browser as Browser
    Test->>Core: Set up UI
    Core->>Registry: Select engine
    Registry->>Adapter: Create engine
    Adapter->>Browser: Acquire session
    Test->>Core: Read text
    Core->>Adapter: Request text
    Adapter->>Browser: Read element
    Browser-->>Adapter: Page text
    Adapter-->>Core: Text
    Core-->>Test: Observed value
    Core->>Adapter: Quit engine
```

<details>
<summary><strong>Legend — setup, read and teardown</strong></summary>

- Solid arrows are calls. Dotted arrows return the observed text through the same boundaries.
- The adapter lane groups its provider and engine. Browser SDK types stay inside that module.
- Core's lifecycle owns engine cleanup. The consumer test owns the assertion.

</details>

<details>
<summary><strong>References — UI lifecycle owners</strong></summary>

- [UI test setup and teardown](../../atf-core/src/main/java/com/ui/runtime/BaseTestUI.java)
- [Thread-owned engine](../../atf-core/src/main/java/com/ui/runtime/DriverManager.java)
- [Text observation](../../atf-core/src/main/java/com/ui/support/actions/UiReadActions.java)

</details>

API-only checks use the [request executor](../../atf-api/src/main/java/com/api/client/ApiRequestExecutor.java) in atf-api. Browser session ownership belongs to the UI path. Both routes can use the neutral [reporting contract](#reporting-and-evidence).

## Configuration and resources

[ConfigManager](../../atf-core/src/main/java/com/support/config/ConfigManager.java)
loads the Core classpath defaults or an explicitly selected file. JVM properties
override individual settings. Consumers should resolve packaged resources from
the classpath; source locations are for development governance.

Production sources belong to each library's src/main tree. Both verification modules package helpers from src/main/java and keep annotated classes in src/test/java. Product fixture data and schemas belong to atf-tests/src/main/resources; suite XML and the governance method inventory remain test resources. Source-reading
governance resolves the reactor root and owning module rather than assuming
that the process working directory contains a single src tree.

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
