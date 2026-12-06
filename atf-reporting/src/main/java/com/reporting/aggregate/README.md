<a id="aggregate-reporting"></a>
# Aggregate reporting

<a id="overview"></a>
## Overview

The [aggregate suite](../../../../../test/resources/suites/framework-aggregate.xml) supplies the recorded outcomes for reporting cases, including skips. Start from the native outcomes to verify what ran. Use the Extent reader to inspect those cases, their timing and their evidence.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Results["TestNG"] -->|yields| Cases["Cases"]
    Cases -->|feed| Writer["Writer"]
    Descriptor["Descriptor"] -->|configures| Writer
    Writer -->|writes| Reader["Extent HTML"]
```

<details>
<summary><strong>Legend — observed records and report identity</strong></summary>

- The caller collects case outcomes and supplies the report identity.
- The writer reconciles and presents the supplied outcomes, timings and evidence.

</details>

<a id="entry-points"></a>
## Entry points

| Source | Role |
|---|---|
| [Aggregate suite listener](../../../../../test/java/com/reporting/contract/aggregate/AtfCoreAggregateReportListener.java) | Collects TestNG cases for the maintained reporting selection |
| [AggregateReportDescriptor](AggregateReportDescriptor.java) | Carries the caller’s report identity and metadata |
| [AggregateExtentReportWriter](AggregateExtentReportWriter.java) | Writes the Extent overview and case nodes |
| [Publication pipeline](AggregateExtentPublicationPipeline.java) | Appends required audit data, standardizes the reader and reconciles timing |

The collector uses TestNG suite results and falls back to listener records when none are available.

The aggregate writer publishes those records. Other modules keep their native results. Historic receipts retain the scope of their original run.

<a id="verification"></a>
## Verification

The [module POM](../../../../../../pom.xml) enables the writer under `aggregate`. The [aggregate configuration](../../../../../test/java/com/reporting/contract/config/AtfCoreAggregateConfig.java) places the manifest and the reader beneath `atf-reporting/target/atf-core-aggregate-report/`. The [artifact paths](artifact/AggregateReportFiles.java) define the native reader as `extent/ATFCoreAggregateExtentReport.html`.

- **Cases** · Check the selected subjects and original statuses against the native TestNG results.
- **Reader** · Compare counts, timing and attachments with the supplied case records.
- **Publication** · Follow the [local Extent gate](../../../../../../../artifacts/reports/README.md#publish-local-extent) to select a tracked reader from a verified run.

<details>
<summary><strong>Run the aggregate reporting suite</strong></summary>

Run from the root of an isolated reactor copy.

```powershell
mvn -B -ntp -pl atf-reporting -am -Paggregate test
```

</details>

See the [testing strategy](../../../../../../../docs/testing/Testing.md) for proof boundaries and the [module guide](../../../../../../README.md#module-boundary) for the runtime reader.
