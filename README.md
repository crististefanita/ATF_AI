# ATF — UI and API test automation

ATF is a modular Java framework for REST API and browser tests. Tests own the case and expected result. The framework executes requests or browser actions and can publish Extent evidence.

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
| [atf-governance](atf-governance/README.md) | Source, dependency and documentation rules with independent contracts. [Missing documentation links and repair evidence](docs/governance/guides/Failure_Diagnostics.md#message-structure) · [Git audit failures](docs/quality/Static_Analysis.md#git-audit-process-failures) |
| [atf-tests](atf-tests/README.md) | Application helpers, product components and existing journeys |

[Missing analyzer report](docs/quality/Static_Analysis.md#missing-fresh-analyzer-report)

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

<a id="how-a-check-runs"></a>
## How a check runs

The case supplies an expectation. The API client or the selected browser supplies the observation. Their comparison determines the test outcome.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Test["TestNG case"] -->|runs| Action["API or UI"]
    Action -->|observes| Comparison["Comparison"]
    Comparison -->|decides| Verdict["Native verdict"]
    Comparison -->|explains in| Report["Extent HTML"]
```

<details>
<summary><strong>Legend — verdict and report</strong></summary>

- The test owns expected values. The client or provider owns the observation.
- TestNG records the verdict. The optional Extent listener presents it with captured steps and diagnostics.

</details>

<details>
<summary><strong>References — checks and reporting</strong></summary>

[Choose the proof boundary](docs/testing/ATF_TestingStrategy.md#choose-the-proof-boundary) · [Extent listener](atf-reporting/src/main/java/com/reporting/listener/ReportingTestListener.java)

</details>

<a id="the-design-in-one-view"></a>
## The design in one view

Core supplies configuration, UI contracts and reporting interfaces. The browser adapters implement the UI contract. Follow [module ownership](docs/architecture/Architecture.md#module-ownership) for dependency scopes or [Atlas](atf-atlas/README.md) for a project map.

## How to choose a consumer route

- **REST API:** add `atf-api`; the API base and client do not require a browser provider.
- **Browser UI:** add one adapter and set `ui.engine` before TestNG setup. Use the concrete [Playwright](atf-playwright/README.md#consumer-example) or [Selenium](atf-selenium/README.md#consumer-example) example.
- **Extent reports:** add `atf-reporting` when the consumer needs HTML reporting.

<a id="start"></a>
## Build and verify

Use a full JDK 21 and Maven. The application modules target Java 11 and
governance targets Java 21. Prepare an isolated validation copy with
[Development](docs/testing/execution/Development.md) and run from its reactor root.

- **Default** runs native module checks and the existing framework
  and governance regressions.
- **Browser** runs local fixtures with prepared browser binaries.
- **Aggregate** writes Extent HTML for the local reporting selection.

<details>
<summary><strong>Run the default, browser and aggregate selections</strong></summary>

```powershell
mvn -B -ntp test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -Paggregate test
```

</details>

Use [Testing](docs/testing/ATF_TestingStrategy.md) to choose the proof boundary
and find the execution recipe. [Verify the run receipt](docs/testing/execution/Testing_Commands.md#verify-run-evidence)
to confirm its integrity and exact selection. Existing product journeys require explicit selection.

<a id="configuration"></a>
<a id="consumer-migration"></a>
## Configure and migrate

[framework.properties](atf-core/src/main/resources/framework.properties)
provides the classpath defaults. Point the JVM property `framework.properties`
at an existing file to use consumer-owned defaults. Individual JVM properties
override the defaults.

Choose `ui.engine` and `reporting.engine` in
[Core configuration](atf-core/README.md#configuration).

Replace historical `com.ai:test-framework` with `com.ai:atf-core:1.0.0`.
For REST, use `com.ai:atf-api:1.0.0` with Core. Add a browser adapter for UI
and optional `com.ai:atf-reporting:1.0.0` for Extent.

API flows can run with the Core and API artifacts alone.
`atf-tests` holds repository checks and
product fixtures for internal verification.

Update imports to com.api, com.ui, com.reporting, com.support and com.atf
as appropriate. See [migration and test ownership](docs/testing/Module_Test_Ownership.md)
for imports, owners and JAR boundaries.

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
    Source -->|repair| Change["Scoped repair"]
    Change -->|verify| Evidence["Native evidence"]
    Evidence -->|update| Feedback
```

<details>
<summary><strong>Legend — the maintenance loop</strong></summary>

- Feedback names the gap. Source and POMs identify its owner.
- Match the check to the claim. Native test results and rendered reports support distinct claims.
- Retain the evidence. Put the settled contract in its owner guide and close the active item.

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
| Select checks and interpret their proof | [Testing](docs/testing/ATF_TestingStrategy.md) · [Run checks](docs/testing/ATF_TestingStrategy.md#run-the-checks) |
| Configure a consumer browser | [Playwright](atf-playwright/README.md) · [Selenium](atf-selenium/README.md) |
| Review a code, test or documentation change | [Governance](docs/governance/README.md) · [Failure hints](docs/governance/guides/Failure_Diagnostics.md) |
| Understand detailed UI/API lifecycle contracts | Living architecture in [Markdown](docs/Living_Architecture_UI_API_doc_v1_0.md) · [HTML](docs/Living_Architecture_UI_API_doc_v1_0.html) |
| Trace capabilities or preserve reports | [Atlas coverage map](atf-atlas/Coverage_Map.md) · [Artifacts](artifacts/README.md) |
| Write a README or diagram | [Documentation best practices](docs/governance/guides/practices/Documentation_Best_Practices.md) |
| Browse the complete documentation map | [Documentation index](docs/README.md) |
