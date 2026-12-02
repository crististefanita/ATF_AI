# ATF artifacts

## Overview

This directory separates standalone run evidence from selected Extent readers.
The maintained runner writes each execution to ignored `runs/<unique-id>/`;
reports/current retains the earlier reader publication. Historical EN/RO reviews
and Atlases keep their existing external ownership under ATF_EVIDENCE_ROOT.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
Source["Source + profile"] -->|records| Archive["Run bundle"]
Archive -->|summarizes| Extent["Run README"]
Extent -->|links| Reader["Native evidence"]
```

<details>
<summary>Legend: preservation and selection</summary>

- Arrows show the source-bound execution record and its readable entry point.
- Each run preserves its selection, independent gate results and original native evidence.
- Selected readers in reports/current keep their earlier run identities and verdicts.

</details>

<a id="governed-test-runs"></a>
## Governed test runs

Run states are RUNNING, then COMPLETE or INCOMPLETE. Step states are PASSED,
ANALYZED, PREPARED, FAILED, INCOMPLETE or BLOCKED. Read their scope: preparation
does not execute tests, and completed analysis still needs findings review.

Evidence directories use the step kind, with a step identifier when that kind
has multiple steps. Maven evidence preserves `native/<module>/TEST-*.xml`; coverage
keeps `coverage/<module>/report/index.html`, the quality receipt remains at
quality/quality/audit/run.json, and the Extent reader is
extent/report/ATFCoreAggregateExtentReport.html. These paths are relative to the
unique run root.

README.md links the recorded artifacts; run.json retains their
identities and hashes. --plan prints JSON to standard output only.

## Ownership

| Content | Location |
|---|---|
| Standalone receipt, original logs/XML and measured outputs | `runs/<unique-id>/` |
| Native Extent report HTML from that run | `runs/<unique-id>/extent/` |
| Extent readers and required assets | [Reports](reports/README.md) and reports/current |
| Historical EN/RO reviews and audits | External history under the original run identity |
| Project understanding | [Atlas module](../atf-atlas/README.md), with external outputs |
| Completed review context | [Review evidence](../docs/quality/Review_Evidence.md) |

```text
artifacts/
  README.md
  runs/
    <unique-id>/
      README.md
      run.json
      <kind>/
      extent/
  reports/
    README.md
    current/
      index.html
      e2e/playwright/ExtentReport.html
      e2e/selenium/ExtentReport.html
      governance/atlas-construction/ExtentReport.html
```

A clean checkout contains the maintained guides; runs and selected readers are
ignored local output. Each run has README.md and run.json at its root. Step
directories retain their kind, status, original logs and native XML.

Only extent/
holds native Extent report HTML; coverage and analyzer outputs retain their own
native kind and meaning. The receipt registers captured artifacts and their hashes.

Run the [standalone command](../docs/testing/Testing_Commands.md#standalone-execution)
from a committed checkout. Its catalog binds approved profiles to trusted source
anchors and hashes; it accepts neither an LLM-generated command nor arbitrary
shell input. The plan describes the selection without establishing execution proof.

Inspect each gate and its native results before accepting a claim. A finished
orchestration can contain a failed or incomplete gate; preserve that outcome.
An absent report, skipped check or failed producer supplies no passing evidence.

## Verification

<details>
<summary>Check publication layout and negative controls</summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/publication/extent-publication.test.mjs
```

</details>

The layout checker verifies directory separation and selected-reader Extent
markup, index links and local assets. It rejects foreign files, symbolic links
and native data mixed into selected readers.

<details>
<summary>Verify the registered paths and hashes of an existing run</summary>

Replace recorded-run-id with the directory name of the captured run.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

The separate --verify gate validates indexed run targets and hashes. Its success
confirms bundle integrity; the [report contract](reports/README.md) retains the
original execution verdicts and proof limits.
