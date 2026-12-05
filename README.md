# ATF — UI and API test automation

ATF is a modular Java framework for REST API and browser test automation. The consumer owns test intent, application data and expected outcomes; reusable libraries supply execution, lifecycle and optional Extent reporting.

Playwright and Selenium implement the same UI contract. REST Assured has a separate API path. Module tests and executable governance protect these boundaries and keep documentation aligned.

<a id="at-a-glance"></a>
## At a glance

Seven modules separate reusable contracts, execution, reporting and verification. Application tests compose these libraries; governance protects their boundaries.

| Module | Responsibility |
|---|---|
| [atf-core](atf-core/README.md) | Configuration, UI contracts, lifecycle and reporting SPI |
| [atf-api](atf-api/README.md) | Reusable REST Assured execution, retries and response assertions |
| [atf-playwright](atf-playwright/README.md) | Playwright implementation of the UI contract |
| [atf-selenium](atf-selenium/README.md) | Selenium implementation of the UI contract |
| [atf-reporting](atf-reporting/README.md) | TestNG reporting adapters and aggregate publication |
| [atf-governance](atf-governance/README.md) | Source, dependency and documentation rules with independent contracts |
| [atf-tests](atf-tests/README.md) | Application helpers, product components and existing journeys |

<a id="technology-stack"></a>
<details>
<summary><strong>Technology stack — runtime, reporting and verification</strong></summary>

| Technology | Role in ATF | Owner / scope |
|---|---|---|
| Java + Maven | JDK 21 build; application jars target Java 11 | [Parent build](pom.xml) |
| Governance Kit | Shared source, documentation and evidence mechanisms | [Library contract](lib/README.md) · `compile` |
| TestNG | Suites, lifecycle hooks, groups and assertions | [atf-core](atf-core/README.md) |
| REST Assured | HTTP execution and JSON Schema response contracts | [atf-api](atf-api/README.md) |
| Playwright | Browser automation through the shared UI contract | [atf-playwright](atf-playwright/README.md) |
| Selenium WebDriver | Alternative browser implementation of the UI contract | [atf-selenium](atf-selenium/README.md) |
| ExtentReports | HTML reports and execution evidence | [atf-reporting](atf-reporting/README.md) · optional |
| Mockito | Mocks for isolated component checks | [Module checks](docs/testing/Module_Test_Ownership.md) · `test` |
| ArchUnit | Compiled dependency boundaries | [Governance](atf-governance/README.md) · `test` |
| SpotBugs + PMD/CPD + Checkstyle | Optional auditable code-quality discovery | [Static analysis](docs/quality/Static_Analysis.md) · build |
| JaCoCo | Optional line and branch coverage of selected tests | [Coverage](docs/quality/Test_Coverage.md) · [Profile](pom.xml) · build |
| Gson | API JSON payloads and Selenium log parsing | [API](atf-api/README.md) · [Selenium](atf-selenium/README.md) |
| SnakeYAML Engine | Framework YAML contract metadata | [Core support](atf-core/src/main/java/com/support/README.md) |
| Lombok | Compile-time code generation | [Compiler configuration](pom.xml) · `provided` |
| SLF4J | Library diagnostics and a runtime logging binding | [atf-core](atf-core/README.md) |
| Markdown + Mermaid | Project guides and architecture diagrams | [Documentation](docs/README.md) |
| Node.js | Documentation rendering checks and Atlas maintenance | [Rendering checks](atf-governance/tools/readme-rendering.mjs) · [Atlas tools](tools/verify-atlas.mjs) · maintenance |

Build identity: `com.ai:atf-parent:1.0.0`. Dependency and plugin versions belong
to the [parent](pom.xml) and module POMs. Node.js runs standalone maintenance tools.

</details>

## The design in one view

Core supplies configuration, UI contracts and neutral reporting interfaces. API execution, browser implementations and HTML publication have separate owners; governance checks protect those boundaries.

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
- [Atlas](atf-atlas/README.md) remains documentation-only, outside the reactor.

</details>

## How a check runs

A test supplies inputs and an expected outcome. The API client or selected browser provider records the observation; validators decide acceptance. An optional reporting backend preserves lifecycle and diagnostic evidence.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Runner["TestNG"] -->|selects| Test["Consumer test"]
    Test -->|chooses| Route["API or UI"]
    Route -->|executes| Api["API runtime"]
    Route -->|delegates| Ui["UI provider"]
    Runner -. lifecycle .-> Reporting["Report backend"]
```

<details>
<summary><strong>Legend: relationships and proof boundary</strong></summary>

- Solid arrows show the active contract path.
- Dotted arrows show optional TestNG lifecycle reporting.
- The API path has no browser session; the UI provider is selected before setup.
- Product pages and assertions stay with the consumer.
- [Architecture](docs/architecture/Architecture.md) explains the contracts in depth.

</details>

## How to choose a consumer route

- **REST API:** add `atf-api`; the API base and client do not require a browser provider.
- **Browser UI:** add one adapter and set `ui.engine` before TestNG setup. Use the concrete [Playwright](atf-playwright/README.md#consumer-example) or [Selenium](atf-selenium/README.md#consumer-example) example.
- **Extent reports:** add `atf-reporting` when the consumer needs HTML reporting.

<a id="start"></a>
## Build and verify

Use a full JDK 21 and Maven. Application modules target Java 11; governance targets Java 21. Prepare an isolated validation copy with [Development](docs/testing/execution/Development.md), then run from its reactor root.

<details>
<summary><strong>Run the default, browser and aggregate selections</strong></summary>

```powershell
mvn -B -ntp test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -Paggregate test
```

</details>

Default runs native module checks and existing framework/governance regressions.

- Browser selects local fixtures and requires prepared binaries; aggregate also publishes Extent.
- [Testing](docs/testing/Testing.md) selects proof boundaries and links to execution recipes.
- Existing product journeys remain opt-in; this guide adds none.

<a id="configuration"></a>
<a id="consumer-migration"></a>
## Configure and migrate

[framework.properties](atf-core/src/main/resources/framework.properties) supplies classpath defaults; individual JVM properties override them. The JVM property `framework.properties` can point to an existing consumer-owned file. Set `ui.engine` and `reporting.engine`; [Core configuration](atf-core/README.md#configuration) lists the options.

Replace historical `com.ai:test-framework` with `com.ai:atf-core:1.0.0`, `com.ai:atf-api:1.0.0` for REST, any required browser adapter and optional `com.ai:atf-reporting:1.0.0`. API flows need no browser or reporting module. `atf-tests` holds repository checks and product fixtures; it is not a consumer runtime API.


Java packages now use com.api, com.ui, com.reporting, com.support and com.atf. See [migration and test ownership](docs/testing/Module_Test_Ownership.md) for imports, owners and JAR boundaries.

<a id="maintenance-and-feedback"></a>
## Maintenance and feedback

Start a change in the [feedback register](docs/feedback/README.md): record the
observed gap, expected contract and owner. Inspect live code before choosing the
smallest sufficient repair. Close the item only after retaining the failed
observation, corrected result and remaining limits.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Feedback["Observed gap"] -->|inspect| Source["Live owner"]
    Source -->|repair| Change["Bounded change"]
    Change -->|verify| Evidence["Native evidence"]
    Evidence -->|update| Feedback
```

<details>
<summary><strong>Legend: the maintenance loop</strong></summary>

- The feedback item records a concrete gap; the implementation and POMs establish ownership.
- The smallest relevant component or governance check qualifies the repair.
- Native results and generated-report inspection support distinct claims; a source check cannot certify browser behavior.
- Stable decisions move into their owner guide; completed items leave the active ToDo table.

</details>

| Review question | Maintained owner |
|---|---|
| What is pending, and what closes it? | [Feedback and observable criteria](docs/feedback/README.md) |
| Which test belongs in which module? | [Test ownership](docs/testing/Module_Test_Ownership.md) · [Test design](docs/governance/guides/practices/Test_Design_Best_Practices.md) |
| What protects code and documentation? | [Governance policy](docs/governance/Code_And_Documentation_Policy.md) · [Failure hints](docs/governance/guides/Failure_Diagnostics.md) |
| How are analyzer findings reviewed? | [Auditable static analysis](docs/quality/Static_Analysis.md) |



## Read by task

| Need | Continue with |
|---|---|
| Understand module and provider boundaries | [Architecture](docs/architecture/Architecture.md) |
| Select checks and interpret their proof | [Testing](docs/testing/Testing.md) |
| Configure a consumer browser | [Playwright](atf-playwright/README.md) · [Selenium](atf-selenium/README.md) |
| Review a code, test or documentation change | [Governance](docs/governance/README.md) · [Failure hints](docs/governance/guides/Failure_Diagnostics.md) |
| Understand detailed UI/API lifecycle contracts | Living architecture in [Markdown](docs/Living_Architecture_UI_API_doc_v1_0.md) · [HTML](docs/Living_Architecture_UI_API_doc_v1_0.html) |
| Trace capabilities or preserve reports | [Atlas coverage map](atf-atlas/Coverage_Map.md) · [Artifacts](artifacts/README.md) |
| Write a README or diagram | [Documentation best practices](docs/governance/guides/practices/Documentation_Best_Practices.md) |
| Browse the complete documentation map | [Documentation index](docs/README.md) |
