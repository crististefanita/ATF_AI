# ATF — UI and API test automation

ATF is a modular Java framework for REST API and browser test automation. REST Assured powers API checks; Playwright or Selenium supplies the browser engine. TestNG lifecycle hooks, optional Extent HTML reports and executable governance keep execution evidence, code and documentation aligned.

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
| Java + Maven | Reusable libraries and a seven-module build | [Parent build](pom.xml) |
| TestNG | Suites, lifecycle hooks, groups and assertions | [atf-core](atf-core/README.md) |
| REST Assured | HTTP execution and JSON Schema response contracts | [atf-api](atf-api/README.md) |
| Playwright | Browser automation through the shared UI contract | [atf-playwright](atf-playwright/README.md) |
| Selenium WebDriver | Alternative browser implementation of the UI contract | [atf-selenium](atf-selenium/README.md) |
| ExtentReports | HTML reports and execution evidence | [atf-reporting](atf-reporting/README.md) · optional |
| Mockito | Mocks for isolated component checks | [Module checks](docs/Module_Test_Ownership.md) · `test` |
| ArchUnit | Compiled dependency boundaries | [Governance](atf-governance/README.md) · `test` |
| SpotBugs + PMD/CPD + Checkstyle | Optional auditable code-quality discovery | [Static analysis](docs/Static_Analysis.md) · build |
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
flowchart LR
    API["atf-api"] --> Core["atf-core"]
    PW["atf-playwright"] --> Core
    SE["atf-selenium"] --> Core
    Reporting["atf-reporting"] --> Core
    Tests["atf-tests"] --> API
    Tests --> Core
    Tests -. test .-> PW
    Tests -. test .-> SE
    Tests -. test .-> Reporting
    Governance["atf-governance"] -. inspects .-> Core
```

<details>
<summary>Legend: relationships and proof boundary</summary>

Solid arrows show selected compile dependencies. Dotted arrows marked test show verification dependencies; the governance arrow represents source inspection.

Core exposes no REST Assured, Playwright, Selenium or Extent SDK types. [Atlas](atf-atlas/README.md) remains documentation-only, outside the reactor.

</details>

## How a check runs

A test supplies inputs and an expected outcome. The API client or selected browser provider records the observation; validators decide acceptance. An optional reporting backend preserves lifecycle and diagnostic evidence.

```mermaid
flowchart LR
    Runner["TestNG"] --> Test["Consumer test"]
    Test --> Route["API or UI"]
    Route --> Api["API runtime"]
    Route --> Ui["UI provider"]
    Runner -. lifecycle .-> Reporting["Report backend"]
```

<details>
<summary>Legend: relationships and proof boundary</summary>

Solid arrows show the active contract path. Dotted arrows show optional TestNG lifecycle reporting. The API path has no browser session; the UI provider is selected before setup. Product pages and assertions stay with the consumer. [Architecture](docs/Architecture.md) explains the contracts in depth.

</details>

## How to choose a consumer route

- **REST API:** add `atf-api`; the API base and client do not require a browser provider.
- **Browser UI:** add one adapter and set `ui.engine` before TestNG setup. Use the concrete [Playwright](atf-playwright/README.md#consumer-example) or [Selenium](atf-selenium/README.md#consumer-example) example.
- **Extent reports:** add `atf-reporting` when the consumer needs HTML reporting.

<a id="start"></a>
## Build and verify

Use JDK 17+ and Maven; output targets Java 11. Prepare an isolated validation copy with [Development](docs/Development.md), then run from its reactor root.

<details>
<summary>Run the default, browser and aggregate selections</summary>

```powershell
mvn -B -ntp test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -Paggregate test
```

</details>

Default runs native module checks and existing framework/governance regressions.

- Browser selects local fixtures and requires prepared binaries; aggregate also publishes Extent.
- [Testing](docs/Testing.md) lists prerequisites, selective commands and evidence limits.
- Existing product journeys remain opt-in; this guide adds none.

<a id="configuration"></a>
<a id="consumer-migration"></a>
## Configure and migrate

[framework.properties](atf-core/src/main/resources/framework.properties) supplies classpath defaults; individual JVM properties override them. The JVM property `framework.properties` can point to an existing consumer-owned file. Set `ui.engine` and `reporting.engine`; [Core configuration](atf-core/README.md#configuration) lists the options.

Replace historical `com.ai:test-framework` with `com.ai:atf-core:1.0.0`, `com.ai:atf-api:1.0.0` for REST, any required browser adapter and optional `com.ai:atf-reporting:1.0.0`. API flows need no browser or reporting module. `atf-tests` holds repository checks and product fixtures; it is not a consumer runtime API.


Java packages now use com.api, com.ui, com.reporting, com.support and com.atf. See [migration and test ownership](docs/Module_Test_Ownership.md) for imports, owners and JAR boundaries.

## Read by task

| Need | Continue with |
|---|---|
| Understand module and provider boundaries | [Architecture](docs/Architecture.md) |
| Select checks and interpret their proof | [Testing](docs/Testing.md) |
| Configure a consumer browser | [Playwright](atf-playwright/README.md) · [Selenium](atf-selenium/README.md) |
| Review a code, test or documentation change | [Governance](docs/governance/README.md) · [Failure hints](docs/governance/Failure_Diagnostics.md) |
| Understand detailed UI/API lifecycle contracts | Living architecture in [Markdown](docs/Living_Architecture_UI_API_doc_v1_0.md) · [HTML](docs/Living_Architecture_UI_API_doc_v1_0.html) |
| Trace capabilities or preserve reports | [Atlas coverage map](atf-atlas/Coverage_Map.md) · [Artifacts](artifacts/README.md) |
| Browse the complete documentation map | [Documentation index](docs/README.md) |
