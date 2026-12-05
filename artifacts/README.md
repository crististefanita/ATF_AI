# ATF artifacts

## Overview

Each standalone execution writes its evidence to `runs/<unique-id>/`. Git tracks
the selected local Extent report under `reports/local/`.

The `reports/current/` directory retains earlier readers. Historical EN/RO
reviews and Atlases remain under `ATF_EVIDENCE_ROOT`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
Source["Source + profile"] -->|records| Bundle["Run bundle"]
Bundle -->|retains| Evidence["Native evidence"]
Bundle -->|publishes selected Extent| Reader["Local report index"]
```

<details>
<summary><strong>Legend: preservation and selection</strong></summary>

- The run bundle ties the approved selection and native results to a source revision.
- The local index links the selected Extent reader and its publication receipt.
- Readers in `reports/current/` retain their earlier run identities and verdicts.

</details>

<a id="governed-test-runs"></a>
## Governed test runs

Run states are RUNNING, then COMPLETE or INCOMPLETE. Step states are PASSED,
ANALYZED, PREPARED, FAILED, INCOMPLETE or BLOCKED. Read their scope: preparation
does not execute tests, and completed analysis still needs findings review.

The `all` plan includes coverage, Node controls, quality preparation, quality
analysis and Extent. The native coverage test results provide one count per case.
The gate reconciles the reported classes against the owned unit and component
inventories and records Java governance separately.

Evidence directories use the step kind, with a step identifier when that kind
has multiple steps. Maven evidence preserves `native/<module>/TEST-*.xml`, and coverage
keeps `coverage/<module>/report/index.html`, the quality receipt remains at
quality/quality/audit/run.json, and the Extent reader is
extent/report/ATFCoreAggregateExtentReport.html. These paths are relative to the
unique run root.

README.md links the recorded artifacts, and run.json retains their
identities and hashes. --plan prints JSON to standard output only.

## Ownership

| Content | Location |
|---|---|
| Standalone receipt, original logs/XML and measured outputs | `runs/<unique-id>/` |
| Native Extent report HTML from that run | `runs/<unique-id>/extent/` |
| Tracked local Extent reader, receipt and required assets | [Publication guide](reports/README.md#publish-local-extent) · `reports/local/` |
| Earlier Extent readers and required assets | [Report guide](reports/README.md#current-selection-and-history) · `reports/current/` |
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
    local/
      index.html
      receipt.json
      report/ATFCoreAggregateExtentReport.html
    current/
      index.html
      e2e/playwright/ExtentReport.html
      e2e/selenium/ExtentReport.html
      governance/atlas-construction/ExtentReport.html
```

Git tracks the guides and the local publication. The run bundles and earlier
reader selection are ignored output.

Each run has `README.md` and `run.json` at its root. Step directories preserve
their kind, status, original logs and native XML.

Native Extent report HTML belongs to extent/. Coverage and analyzer outputs
retain their native kind and meaning. The receipt registers captured artifacts and their hashes.

Run the [standalone command](../docs/testing/execution/Testing_Commands.md#standalone-execution)
from a committed checkout. Its catalog binds approved profiles to trusted source
anchors, hashes and fixed command arguments. The plan describes the approved selection.

Inspect each gate and its native results before accepting a claim. Preserve
original failed or incomplete gate outcomes with the terminal receipt.
An absent report, skipped check or failed producer supplies no passing evidence.

## Verification

<details>
<summary><strong>Check publication layout and negative controls</strong></summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/publication/extent-publication.test.mjs
```

</details>

The layout checker verifies the publication receipt, Extent markup, index links
and required local assets. Native data stays in its own run bundle.

<details>
<summary><strong>Verify the registered paths and hashes of an existing run</strong></summary>

Replace recorded-run-id with the directory name of the captured run.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

The separate --verify gate validates indexed run targets and hashes. Its success
confirms bundle integrity. The [report contract](reports/README.md) retains the
original execution verdicts and proof limits.
