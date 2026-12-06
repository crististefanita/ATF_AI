<a id="extent-reports-and-evidence"></a>
# Extent reports and evidence

<a id="overview"></a>
## Overview

Open the [local index](local/index.html) for the published reader and its source revision. Use the [run bundle](../README.md#governed-test-runs) for the full selection, original XML and logs.

<a id="where-to-read-extent-reports"></a>
<a id="extent-readers"></a>
## Where to read Extent reports

| Reader | Route | Evidence scope |
|---|---|---|
| Local reporting | [Index](local/index.html) and [receipt](local/receipt.json) | Dedicated aggregate Extent step |
| Retained Playwright | `current/e2e/playwright/` | Original Playwright selection |
| Retained Selenium | `current/e2e/selenium/` | Original Selenium selection |
| Retained governance | `current/governance/atlas-construction/` | Historical construction and component evidence |

Each retained directory contains its own `ExtentReport.html`. When present, the earlier `current/index.html` provides the original revision, selection and proof limits. Start with the index for the reader you intend to cite.

<a id="standalone-reporting-receipt"></a>
## Standalone reporting receipt

The `extent` profile runs the [reporting aggregate suite](../../atf-reporting/src/test/resources/suites/framework-aggregate.xml) from an isolated copy. The `all` profile runs the same Extent step alongside its other checks. Invoke either profile from a committed checkout.

- **Reader** · `extent/report/ATFCoreAggregateExtentReport.html` inside the run folder.
- **Native manifest** · `extent/native-aggregate/README.md` records aggregate counts.
- **Run index** · `README.md` and `run.json` link the gate results, native XML, logs and hashes.

<details>
<summary><strong>Plan and execute the existing Extent reporting selection</strong></summary>

```powershell
node tools/testing/run.mjs extent --plan
node tools/testing/run.mjs extent
```

</details>

The plan prints JSON only. External or live acceptance uses its own configured workflow.

<a id="publish-local-extent"></a>
<a id="publish-the-local-extent-reader"></a>
## Publish the local Extent reader

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Run["All run"] -->|supplies| Check{"Eligible?"}
    Check -->|yes| Publish["Copy HTML"]
    Publish -->|writes| Index["Index + receipt"]
    Check -->|no| Retain["Original run"]
```

<details>
<summary><strong>Legend — original evidence and local publication</strong></summary>

- The publisher verifies the run before copying the original Extent HTML and its required local assets.
- An ineligible run keeps its own evidence. A valid publication preserves the Extent step’s scope and verdicts.

</details>

| Check | What must agree |
|---|---|
| Run identity | `all`, `COMPLETE` and the current committed source revision |
| Gate results | Expected step order and statuses, reconciled cohort receipt and Extent `PASSED` |
| Original files | Registered hashes, one Extent reader, its native manifest and owned local assets |

<details>
<summary><strong>Verify the run and publish the reporting selection</strong></summary>

Replace `recorded-run-id` with the original directory name under `artifacts/runs/`.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
node tools/publication/local-extent.mjs 'recorded-run-id'
node tools/collect-artifacts.mjs --check-layout artifacts
```

</details>

Git tracks `local/index.html`, `local/receipt.json` and the selected files under `local/report/`. Native unit, component, governance, coverage and quality evidence stays in the source run.

<a id="how-to-read-the-evidence"></a>
<a id="reading-evidence"></a>
## How to read the evidence

| Question | Open | What to verify |
|---|---|---|
| What ran? | Run receipt and native XML | Source revision, command, subjects and original statuses |
| What did the test prove? | Test assertion and observed result | Independent expectation, actual result and retained cause |
| Does the reader agree? | Extent HTML, receipt and attachments | Counts, statuses and resources from that same run |

Keep original FAIL and SKIP outcomes. Distinguish framework, component and real-application evidence. Copying a file preserves its original scope and run identity.

<a id="ownership"></a>
## Ownership

- [Reporting](../../atf-reporting/README.md) emits the reader. Each test owner owns the assertion.
- The [publisher](../../tools/publication/local-extent.mjs) admits and registers the local copy. The [artifact contract](../README.md) owns run storage.
- The [testing strategy](../../docs/testing/Testing.md) defines proof boundaries. [JaCoCo](../../docs/quality/Test_Coverage.md) retains its own measurement proof.

<a id="collection"></a>
## Collection

For earlier raw captures, the collector writes the complete run, manifest and hashes to a new external location. Standalone runs already register their native files in the original bundle.

<details>
<summary><strong>Collect original evidence into external history</strong></summary>

```powershell
$sourceRoot = (Get-Location).Path
$evidenceRoot = $env:ATF_EVIDENCE_ROOT
if (-not $evidenceRoot) { throw 'Set ATF_EVIDENCE_ROOT outside the checkout' }
node tools/collect-artifacts.mjs --source "$sourceRoot" --output "$evidenceRoot" --run-id review-run
```

</details>

<a id="current-selection-and-history"></a>
<a id="report-archives"></a>
## Current selection and history

1. Preserve the complete original capture, including native failures, XML, JSON, TAP, EN/RO analysis and Atlas outputs.
2. Select original Extent HTML with its own local assets. Group retained readers by subject and provider.
3. Verify identical hashes before changing the retained selection. Link each reader from its index.

<a id="retained-ui-report-publication"></a>
### Retained UI report publication

Keep each engine’s reader, original subjects and verdict. Before selecting a retained reader, verify the complete external bundle with the UI verifier. Preserve the HTML bytes, Surefire XML, source manifest and audit JSON in their original layout.

Retained governance readers describe their historical construction checks. Keep engine histories and unavailable results under their original identities.

<a id="verification"></a>
## Verification

| Check | Evidence |
|---|---|
| Publication layout | Reader and asset ownership, local receipt and index |
| Run integrity | Registered targets and hashes |
| Language statistics | Generated Extent paths and `release/**` excluded from Linguist |

<details>
<summary><strong>Check collection, publication and path matching locally</strong></summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/collect-artifacts.test.mjs tools/publication/extent-publication.test.mjs tools/verify-ui-e2e-audit.test.mjs tools/publication/linguist-governance.test.mjs
node --test tools/publication/local-extent.test.mjs
```

</details>

<details>
<summary><strong>Verify a captured standalone run’s indexed files</strong></summary>

Replace `recorded-run-id` with the captured directory name under `artifacts/runs/`.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

Verify script and style links as resources owned by the reader. Preserve native verdicts during integrity checks. See the [path attributes](../../.gitattributes) and [Linguist controls](../../tools/publication/linguist-governance.test.mjs) for the exact generated-file boundaries.
