# atf-reporting

Reporting publishes Extent evidence for TestNG invocations and collected suite results. Core supplies the neutral reporting contract. Tests own acceptance.

<a id="overview"></a>
<a id="at-a-glance"></a>
## At a glance

| Decision | Contract |
|---|---|
| Result | Extent HTML, attachments and aggregate publication |
| Consumer boundary | Tests own acceptance. The backend publishes the supplied evidence. |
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
    Events["TestNG events"] -->|drive| Listener["Listener"]
    Listener -->|writes| Runtime["Runtime HTML"]
    Cases["Suite cases"] -->|feed| Aggregate["Aggregate"]
    Aggregate -->|writes| Reader["Aggregate HTML"]
```

<details>
<summary><strong>Legend — two Extent readers</strong></summary>

- The listener captures steps, outcomes and attachments during a run.
- The aggregate writer receives executed cases from its caller. Both readers retain the assertions’ original outcomes.

</details>

<a id="ownership-and-entry-points"></a>
## Ownership and entry points

| Need | Owner | Output |
|---|---|---|
| Follow steps, outcomes and attachments | [Runtime listener](src/main/java/com/reporting/listener/README.md) | Extent HTML under `reports.dir` |
| Inspect the reporting suite’s executed cases | [Aggregate guide](src/main/java/com/reporting/aggregate/README.md) | Aggregate HTML and its native manifest |
| Trace the Extent binding | [Adapters](src/main/java/com/reporting/adapters/README.md) | Vendor translation of neutral reporting calls |
| Locate a published reader | [Extent report index](../artifacts/reports/README.md#extent-readers) | Reader and source receipt |

[DefaultReportingBackend](src/main/java/com/reporting/DefaultReportingBackend.java) implements the Core reporting SPI and is discovered through `ServiceLoader`. The Core facade forwards lifecycle events to the concrete listener.

Core defines neutral `ReportLogger`, `TestStatus` and step contracts. Test assertions own acceptance.

<a id="dependencies-and-configuration"></a>
## Dependencies and configuration

- **Runtime** · [Core defaults](../atf-core/src/main/resources/framework.properties) set `reporting.engine=extent` and `reports.dir=target/reports`. Timestamp settings control the filename.
- **Aggregate** · The [module POM](pom.xml) enables aggregation and selects `framework-aggregate.xml` in the `aggregate` profile. Use the reporting module’s native results for execution scope.
- **Publication** · The [artifact guide](../artifacts/reports/README.md#publish-local-extent) owns the gate and retained readers. An ordinary report uses the current run’s evidence.

<a id="evidence-ownership-and-limits"></a>
## Evidence ownership and limits

Each invocation owns its report steps. Local checks exercise bounded overlap,
cleanup of stale state and one eligible capture per UI context.

Use the
[screenshot contracts](src/test/java/com/reporting/contract/screenshot/FinalUiScreenshotContractTest.java)
for capture eligibility and ownership. Capture in a real browser and individual
scheduling or callback failures require their own evidence.

The [Core attachment registries](../atf-core/src/main/java/com/reporting/attachment)
dispatch the hooks. On failure, attachment hooks diagnose callback errors
and continue to healthy handlers. Success hooks call registered handlers
directly.

Inspect the emitted report alongside the native result.

<a id="verification-packages"></a>
<details>
<summary><strong>Verification packages and private fixtures</strong></summary>

Report components and helpers use com.reporting.contract. The native backend test stays collocated in com.reporting. One metadata-only UI subject represents UI lifecycle in report fixtures. That exact exception excludes executable tests.

See the [verification package map](../docs/testing/Module_Test_Ownership.md#verification-package-map) for owner rules, exact exceptions and migration obligations.

</details>

<a id="verification"></a>
## Verification

Run from an isolated reactor copy. Choose the command for the evidence
you need.

- Use the default [local suite](src/test/resources/suites/framework-local.xml)
  for backend discovery, listener and HTML contracts.
- Select the reporting suite for the reporting contracts alone.
- Use the aggregate profile to write Extent for the local reporting selection.

<details>
<summary><strong>Run the reporting and aggregate checks</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am test
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" test
mvn -B -ntp -Paggregate test
```

</details>

Match the report to the selected suite and its native outcomes. Other modules
retain their own execution results. See the [testing strategy](../docs/testing/Testing.md)
for aggregate or real-browser evidence and [test ownership](../docs/testing/Module_Test_Ownership.md)
for module boundaries.
