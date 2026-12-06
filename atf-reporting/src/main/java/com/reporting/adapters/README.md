<a id="reporting-adapters"></a>
# Reporting adapters

<a id="overview"></a>
## Overview

The [reporting module](../../../../../../README.md) binds Core’s `ReportLogger` to Extent. Follow an invocation’s steps and attachments from the neutral calls to the Spark reader.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Calls["ReportLogger"] -->|calls| Adapter["Extent adapter"]
    Adapter -->|uses| Context["Test context"]
    Adapter -->|flushes| Spark["Spark HTML"]
```

<details>
<summary><strong>Legend — invocation and emitted HTML</strong></summary>

- The test context anchors the step stack and test attachments to their owning invocation.
- Flushing writes the raw Spark HTML before normalization. Publication checks the overview for the selected report mode.

</details>

<a id="entry-points"></a>
## Entry points

| Responsibility | Owner |
|---|---|
| Translate status and manage step nesting | [ExtentAdapter](ExtentAdapter.java) |
| Hold the active test and class grouping | [ExtentTestContext](extent/ExtentTestContext.java) |
| Bind file settings and flush Extent | [ExtentReportSession](extent/ExtentReportSession.java) |
| Normalize and inspect the published overview | [Spark finalizer](extent/spark/ExtentSparkReportFinalizer.java) |

<a id="what-the-adapter-preserves"></a>
### What the adapter preserves

- **Outcome** · Keep failure and skip status at the test node. Test assertions provide the original verdict.
- **Steps** · Attach details to the active node. Escape plain text and finish open steps at the invocation boundary.
- **Evidence** · Attach eligible screenshot data to its owning test node. The [listener](../listener/README.md) and Core attachment contracts determine when evidence is supplied.

<a id="output-location"></a>
### Output location

[Core defaults](../../../../../../../atf-core/src/main/resources/framework.properties) select `extent` and `target/reports`. The [filename policy](extent/config/ExtentReportFiles.java) resolves the stable, timestamped or explicitly configured filename.

The runtime session preserves the raw report if best-effort normalization fails. The finalizer also checks the overview against the publication policy when a publisher validates the reader.

Use the [aggregate guide](../aggregate/README.md) for the separate case-record route.

<a id="verification"></a>
## Verification

| Claim | Existing check |
|---|---|
| Preserve the report path and HTML content | [Adapter contracts](../../../../../test/java/com/reporting/contract/adapters/ExtentAdapterTest.java) |
| Create a nested output directory | [Directory contract](../../../../../test/java/com/reporting/contract/adapters/ExtentAdapterDirectoryContractTest.java) |
| Reapply normalization without drifting the reader | [Patch pipeline](../../../../../test/java/com/reporting/contract/adapters/ExtentHtmlPatchPipelineContractTest.java) |
| Apply the correct component or runtime overview | [Report mode](../../../../../test/java/com/reporting/contract/adapters/spark/ExtentSparkReportModeContractTest.java) |

Use the [reporting test guide](../../../../../test/java/com/reporting/contract/README.md#execution) to choose the suite and [Extent evidence](../../../../../../../artifacts/reports/README.md#how-to-read-the-evidence) to inspect the reader.
