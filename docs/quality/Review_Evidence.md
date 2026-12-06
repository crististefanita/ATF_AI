# Review evidence

## Overview

Completed reviews, comparisons and execution records belong to external history
configured through ATF_EVIDENCE_ROOT. Project guidance retains current contracts;
[feedback](../feedback/README.md) retains acceptance criteria that remain open.

<a id="retained-snapshots"></a>
## Ownership

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Capture["Capture"] -->|identifies| Manifest
    Manifest["Manifest"] -->|binds| Archive
    Archive["Archive"] -->|supports| Review["Review"]
```

<details>
<summary><strong>Legend — integrity and proof scope</strong></summary>

- The manifest links original bytes to the source revision, selection and hash.
- Archive checks establish integrity. Review the original proof scope before citing the capture again.

</details>

| Record | What to keep |
|---|---|
| Source and selection | Original revision, executed selection and limits of its verdict |
| Native results | Original bytes and relative links |
| EN/RO and governance reviews | Original language and evidence hashes |
| External history | Location under ATF_EVIDENCE_ROOT and digests verified before moving |

Cite archived evidence for its original revision and selection. Qualify a later revision with its own capture.

<a id="native-test-evidence"></a>
## Read native test results

- **Node TAP** · Match individual test points to the plan and all outcome counters.
- **Surefire** · Match suite totals to individual outcomes. Count each repeated TestNG invocation, including repeated class and method names.
- **Incomplete evidence** · The standalone runner marks the affected step `INCOMPLETE` and retains the original TAP or XML.

For the run entry point and the location of native results, follow the [artifact contract](../../artifacts/README.md#governed-test-runs).

## Verification

[FeedbackGovernanceTest](../../atf-governance/src/test/java/com/atf/governance/documentation/FeedbackGovernanceTest.java) qualifies the history.xml/history.zip pair. It rejects changed bytes, undeclared or missing entries and unsupported languages. The clean checkout can run the checks with its local fixtures.

The [documentation policy](../governance/Code_And_Documentation_Policy.md#document-roles)
separates guides, feedback and evidence; [reports](../../artifacts/reports/README.md)
owns Extent reader selection.
