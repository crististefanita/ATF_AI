# ATF artifacts

<a id="overview"></a>
## Overview

Start with the bundle to verify what ran. Open the [local Extent index](reports/local/index.html) to read the published reporting selection. Use the [report guide](reports/README.md) to choose a reader.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Run["Run"] -->|registers| Bundle["Bundle"]
    Bundle -->|keeps| Native["Native files"]
    Bundle -->|supplies| Gate{"Eligible?"}
    Gate -->|publishes| Reader["Extent"]
```

<details>
<summary><strong>Legend — run evidence and report selection</strong></summary>

- The bundle preserves native results for the selected run and revision.
- The publication gate admits the Extent reader from an eligible `all` run.

</details>

<a id="governed-test-runs"></a>
## Governed test runs

Start at `artifacts/runs/<unique-id>/README.md`. Its companion `run.json` records the selection, source revision, gate results and artifact hashes. Paths in the table are relative to that run folder.

| Evidence | Path inside the run |
|---|---|
| Original Maven results | `<step>/native/<module>/TEST-*.xml` |
| Java coverage and cohort counts | `coverage/<module>/report/index.html` and `coverage/cohorts.json` |
| Static analysis receipt | `quality/quality/audit/run.json` |
| Native Extent reader | [Reader path](reports/README.md#standalone-reporting-receipt) |

The [standalone command](../docs/testing/execution/Testing_Commands.md#standalone-execution) binds the approved profile to source anchors, hashes and fixed arguments. Use a committed checkout. The plan prints JSON only.

- **Run state** starts at `RUNNING` and ends at `COMPLETE` or `INCOMPLETE`.
- **Step state** can be `PASSED`, `ANALYZED`, `PREPARED`, `FAILED`, `INCOMPLETE` or `BLOCKED`.
- **Proof** comes from each step’s native files. Review findings after `ANALYZED`. `PREPARED` records setup. Preserve failed, incomplete and skipped results with their original status.

The `all` profile runs coverage, Node controls, quality preparation, quality analysis and Extent. Its Java counts reconcile native invocations against the owned unit and component inventories. Java governance has a separate cohort.

<a id="ownership"></a>
## Ownership

| Destination | What it holds | Git |
|---|---|---|
| `runs/<unique-id>/` | Individual run, native evidence and hashes | Ignored |
| [`reports/local/`](reports/README.md#publish-local-extent) | Selected Extent HTML, required assets, index and receipt | Tracked |
| [`reports/current/`](reports/README.md#current-selection-and-history) | Earlier Extent readers, when retained | Ignored |
| `ATF_EVIDENCE_ROOT` | Historical audits, EN/RO reviews and [Atlas outputs](../atf-atlas/README.md) | External |

Keep the run folder with its original files. Use the [review evidence guide](../docs/quality/Review_Evidence.md) when citing a completed review.

<a id="verification"></a>
## Verification

| Claim | Check |
|---|---|
| The published reader and its assets match their receipt | Publication layout |
| The bundle’s registered paths and hashes match | Standalone run verification |
| The selection passed at its stated scope | Original verdicts and native results |

<details>
<summary><strong>Check publication layout and negative controls</strong></summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/publication/extent-publication.test.mjs
```

</details>

<details>
<summary><strong>Verify the registered paths and hashes of a run</strong></summary>

Replace `recorded-run-id` with the captured run folder name.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

Read the original verdicts and proof limits in the [report contract](reports/README.md).

The [shared report storage check](../.github/workflows/report-artifacts.yml) verifies the destinations in the [project profile](../config/atf-report-artifacts.json).
