<a id="reporting-implementation-packages"></a>
# Reporting implementation packages

<a id="overview"></a>
## Overview

Core defines the neutral logging, outcome and lifecycle contracts. The [reporting module](../../../../../README.md) supplies their implementation through `ServiceLoader`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Core["Core SPI"] -->|loads| Backend["Backend"]
    Backend -->|supplies| Adapter["Extent adapter"]
    Backend -->|supplies| Listener["Listener"]
```

<details>
<summary><strong>Legend — implementation ownership</strong></summary>

- The backend binds Core’s logger and listener contracts to this module.
- The adapter owns Extent nodes and the listener owns invocation events.

</details>

<a id="entry-points"></a>
## Entry points

| Need | Start here | Owner in code |
|---|---|---|
| Translate steps and attachments | [Adapters](adapters/README.md) | [ExtentAdapter](adapters/ExtentAdapter.java) |
| Track an invocation’s outcome | [Listener](listener/README.md) | [ReportingTestListener](listener/ReportingTestListener.java) |
| Publish collected test cases | [Aggregate reporting](aggregate/README.md) | [AggregateExtentReportWriter](aggregate/AggregateExtentReportWriter.java) |

[DefaultReportingBackend](DefaultReportingBackend.java) supplies the runtime adapter and listener. Aggregate publication starts with case records from a caller. Keep the report’s original test identity and status with its evidence.

<a id="verification"></a>
## Verification

Start with the [local contract suite](../../../../test/resources/suites/framework-local.xml) for lifecycle and presentation. The [testing strategy](../../../../../../docs/testing/Testing.md) identifies the separate selections for aggregation and real-browser artifacts. Open the [Extent report index](../../../../../../artifacts/reports/README.md#extent-readers) to find the reader for a retained run.
