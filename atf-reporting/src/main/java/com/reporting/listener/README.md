<a id="reporting-listener"></a>
# Reporting listener

<a id="overview"></a>
## Overview

The listener turns TestNG lifecycle events and Core steps into runtime Extent evidence. Follow one invocation from its test identity to its outcome and attachments.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Facade["Core"] -->|calls| Listener["Listener"]
    Listener -->|binds| Session["Invocation"]
    Session -->|yields| Runtime["Extent HTML"]
```

<details>
<summary><strong>Legend — identity and evidence</strong></summary>

- The listener binds steps and eligible attachments to the owning invocation.
- The runtime reader presents recorded outcomes. The native TestNG result remains the execution record.

</details>

<a id="entry-points"></a>
## Entry points

Core’s [TestListener facade](../../../../../../../atf-core/src/main/java/com/reporting/listener/TestListener.java) forwards through the reporting SPI. [ReportingTestListener](ReportingTestListener.java) owns runtime coordination.

Suite or test composition owns listener registration. Core base classes expose neutral contracts.

| When | Listener responsibility |
|---|---|
| Suite starts | Opens reporting and resets step, invocation and audit state |
| Test starts | Binds the active logger and retains the test identity in its own context |
| Result arrives | Records PASS, FAIL or SKIP and associates eligible evidence |
| Suite finishes | Ends the test lifecycle, publishes the runtime audit and closes reporting |

- **Failure** · Preserve the original throwable and invocation. The [outcome handler](internal/lifecycle/TestResultOutcomeHandler.java) dispatches failure attachments and closes the step groups.
- **Final state** · The success hook runs after a successful test method. Capture depends on eligible UI context and the registered policy.
- **Cleanup** · [Invocation sessions](internal/lifecycle/TestInvocationSession.java) keep per-thread state. Setup, body and teardown retain the owning identity. Keep reporting diagnostics tied to the original TestNG result.

<a id="verification"></a>
## Verification

| Check | Existing contract |
|---|---|
| Failure, skip and step evidence | [Failure lifecycle](../../../../../test/java/com/reporting/contract/lifecycle/TestListenerFailureContractTest.java) |
| State and logger isolation | [Reporting session](../../../../../test/java/com/reporting/contract/regression/ReportingManagerSessionContractTest.java) |

These checks run in the [local suite](../../../../../test/resources/suites/framework-local.xml). Real-browser attachment checks use the explicit browser profile. See the [testing strategy](../../../../../../../docs/testing/Testing.md).

Use [Extent report locations](../../../../../../../artifacts/reports/README.md#extent-readers) to find a retained reader. Match the report’s invocation, outcome and attachments with its original execution.
