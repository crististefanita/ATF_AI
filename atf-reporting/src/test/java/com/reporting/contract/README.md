<a id="reporting-contract-tests"></a>
# Reporting contract tests

<a id="overview"></a>
## Overview

These checks protect [reporting behavior](../../../../../../README.md) at the session, adapter, attachment and aggregate boundaries. Open the native result and the emitted reader together when a contract needs both.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Case["Contract"] -->|yields| Native["TestNG XML"]
    Case -->|emits| Reader["Extent HTML"]
    Native -->|scopes| Review["Review"]
    Reader -->|supports| Review
```

<details>
<summary><strong>Legend — verdict and reader evidence</strong></summary>

- Native XML records execution and verdict. Reader checks inspect the report’s own observations.
- A reporting contract may inspect HTML with controlled inputs. Real-browser capture uses its explicit selection.

</details>

<a id="test-ownership"></a>
## Test ownership

| Contract | Existing proof |
|---|---|
| Session isolation | [ReportingManagerSessionContractTest](regression/ReportingManagerSessionContractTest.java) |
| Preserve the original failure | [TestListenerFailureContractTest](lifecycle/TestListenerFailureContractTest.java) |
| Translate and normalize the reader | [Extent adapter contracts](adapters/ExtentAdapterTest.java) and [patch pipeline](adapters/ExtentHtmlPatchPipelineContractTest.java) |
| Reconcile aggregate cases and timings | [Aggregate Extent contract](aggregate/AtfCoreAggregateExtentContractTest.java) |
| Capture eligible attachments | [Screenshot contracts](screenshot) with separate browser selection |

Neutral step contracts stay in [Core](../../../../../../../atf-core/src/test/java/com/reporting/step/StepLoggerContractTest.java). Keep expected failures explicit and preserve the original outcome when a reporting diagnostic fails. Assert the observed behavior and its independent expectation.

<a id="execution"></a>
## Execution

| Selection | Use it to verify |
|---|---|
| [Local](../../../../resources/suites/framework-local.xml) | Baseline reporting behavior and owned component contracts |
| [Reporting](../../../../resources/suites/framework-reporting.xml) | Focused listener, Extent and audit contracts |
| [Aggregate](../../../../resources/suites/framework-aggregate.xml) | Aggregate evidence and its native selection |
| [Browser](../../../../resources/suites/framework-browser.xml) | Browser rendering and screenshot behavior after preparation |

<details>
<summary><strong>Run the reporting and aggregate selections</strong></summary>

Run from an isolated reactor copy.

```powershell
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" test
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" "-Dreporting.engine=extent" test
mvn -B -ntp -Paggregate test
```

</details>

The [testing strategy](../../../../../../../docs/testing/Testing.md) owns browser preparation and artifact acceptance. Preserve each run separately with its original native verdicts and reports.
