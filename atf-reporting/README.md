# atf-reporting

Reporting implements Core’s neutral ReportingBackend contract and translates TestNG lifecycle and step events into Extent HTML. It owns report sessions, attachments and publication; test code owns acceptance.

<a id="overview"></a>
<a id="at-a-glance"></a>
## At a glance

| Decision | Contract |
|---|---|
| Result | Extent HTML, attachments and aggregate publication |
| Consumer boundary | Tests own acceptance; the backend publishes their supplied evidence |
| Verify | [Local suite](src/test/resources/suites/framework-local.xml): Backend, listener, aggregate and HTML contracts |

<a id="module-technologies"></a>
<details>
<summary><strong>Technology stack — roles and Maven scopes</strong></summary>

| Technology | Role in this module | Maven scope |
|---|---|---|
| Lombok | Compile-time generated accessors and logging | `provided` |
| [Core](../atf-core/README.md) | Neutral contracts, configuration and lifecycle | `compile` |
| ExtentReports | HTML publication, steps and attachments | `compile` |
| [Playwright adapter](../atf-playwright/README.md) | Provider composition and browser verification | `test` |
| [Selenium adapter](../atf-selenium/README.md) | Provider composition and browser verification | `test` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Shared private verification helpers | `test` |
| Mockito | Isolated collaborator substitution in owned tests | `test` |

`compile` supplies compilation and runtime APIs; `runtime` adds the execution binding. `provided` is compiler support; `test` stays in private module verification. The [module POM](pom.xml) owns direct declarations and inherited versions; transitive dependencies are not duplicated here.

Coordinates: `com.ai:atf-reporting:1.0.0`. The [parent](../pom.xml) sets the Java 11 target.

</details>

<a id="module-boundary"></a>
### Module boundary

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Events["TestNG events"] -->|records| Backend["Reporting backend"]
    Steps["Core steps"] -->|records| Backend
    Backend -->|publishes| Extent["Extent HTML"]
```

<details>
<summary><strong>Legend: selection, ownership and outcomes</strong></summary>

- Arrows show TestNG lifecycle and neutral Core step events reaching the Extent backend.
- This module owns publication, sessions, attachments and finalization.
- Aggregate acceptance produces a separate Extent reader from executed case records.

</details>

See [Extent reports and evidence](../artifacts/reports/README.md#extent-readers) for the publication map, reader locations and how XML, source and audit establish context.

## Ownership and entry points

| Area | Owner |
|---|---|
| Vendor translation | [Adapters](src/main/java/com/reporting/adapters/README.md) |
| TestNG events and runtime outcomes | [Listener](src/main/java/com/reporting/listener/README.md) |
| Combined executed-case publication | [Aggregate reporting](src/main/java/com/reporting/aggregate/README.md) |
| Runtime artifacts | Attachment registries, screenshots, audit and report HTML |

[DefaultReportingBackend](src/main/java/com/reporting/DefaultReportingBackend.java) implements the Core ReportingBackend SPI and is discovered through ServiceLoader.

- [ReportingTestListener](src/main/java/com/reporting/listener/ReportingTestListener.java) is the concrete lifecycle listener, reached through Core's compatibility facade.
- Core owns the neutral ReportLogger/TestStatus/step contracts and carries no vendor listener annotation.

## Dependencies and configuration

[Core defaults](../atf-core/src/main/resources/framework.properties) select `reporting.engine=extent` and `reports.dir=target/reports`.

- Timestamp keys control Extent output naming.
- The aggregate profile selects its maintained suite and publishes Extent HTML with the aggregate configuration.

Ordinary reporting does not depend on historical evidence or calibration files.

## Evidence ownership and limits

Each invocation owns its step context and screenshot eligibility. Existing local
components compare separate observers under bounded overlap, clear stale step
state before another invocation, and allow one eligible capture per UI context.
They do not establish arbitrary scheduling, real browser pixels or safe sharing.

Failure attachment hooks diagnose their errors and continue dispatching to the
healthy handlers in the selected fixture. Success-state hooks dispatch directly;
the healthy-handler tests do not establish recovery from every hook or logger
failure. See the [Core attachment registries](../atf-core/src/main/java/com/reporting/attachment)
and [existing screenshot contracts](src/test/java/com/reporting/contract/screenshot/FinalUiScreenshotContractTest.java).

<a id="verification-packages"></a>
<details>
<summary><strong>Verification packages and private fixtures</strong></summary>

Report components and helpers use com.reporting.contract; the native backend test stays collocated in com.reporting. One metadata-only UI subject represents UI lifecycle in report fixtures. That exact exception cannot contain executable tests.

See the [verification package map](../docs/testing/Module_Test_Ownership.md#verification-package-map) for owner rules, exact exceptions and migration obligations.

</details>

## Verification

From an isolated reactor copy:

<details>
<summary><strong>Run Verification commands</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am test
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" test
mvn -B -ntp -Paggregate test
```

</details>

Native checks protect module integration; cross-module regressions protect
lifecycle and presentation behavior. [Testing](../docs/testing/Testing.md) also defines
aggregate and real-browser artifact acceptance. Inspect the emitted
reports and attachments as well as the test result.

Backend checks and private report fixtures belong to this module. The aggregate Extent reader represents the reporting local selection; other modules retain separate native results. See [test ownership](../docs/testing/Module_Test_Ownership.md).
