# Extent reports and evidence

## Overview

Open the [local Extent index](local/index.html) for the published reporting selection. Use the original run bundle for native results, logs and the full test scope.

The publication tool checks the registered run before copying the original Extent reader and its local assets.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Source["Recorded all run"] -->|supplies| Gate{"Eligible?"}
    Gate -->|yes| Publish["Publish Extent"]
    Publish -->|updates| Index["Local index"]
    Gate -->|no| Evidence["Original proof"]
```

<details>
<summary><strong>Legend — evidence and publication</strong></summary>

- Eligibility requires a complete all run from the exact committed revision, verified hashes and its passing native Extent step.
- Publication copies the original reader and writes the local index and receipt. The report covers the dedicated Extent selection.
- An ineligible run remains evidence at its recorded scope. Reading or verifying it adds no execution.

</details>

<details>
<summary><strong>References — publication owners</strong></summary>

- [Registered run evidence](../README.md#governed-test-runs)
- [Reporting module](../../atf-reporting/README.md)
- [Local Extent publisher](../../tools/publication/local-extent.mjs)
- [Published receipt](local/receipt.json)

</details>

<a id="standalone-reporting-receipt"></a>
## Standalone reporting receipt

The `extent` profile executes the existing reporting aggregate from
an isolated copy, invoked at the root of a committed checkout. It writes the
native reader to `artifacts/runs/<unique-id>/extent/report/ATFCoreAggregateExtentReport.html`.

The `all` profile includes this same selection. Open the run's `README.md` for
`run.json`, the gate results, original XML and logs, and the artifact hashes.

<details>
<summary><strong>Plan and execute the existing Extent reporting selection</strong></summary>

```powershell
node tools/testing/run.mjs extent --plan
node tools/testing/run.mjs extent
```

</details>

The plan prints JSON only. Reporting covers its owned selection, and external/live
acceptance uses its explicitly configured workflow. A failed or incomplete
native result retains that status.

The [run contract](../README.md#governed-test-runs) owns the full evidence bundle.

<a id="publish-local-extent"></a>
## Publish the local Extent reader

Use a verified `COMPLETE` run of `all` from the exact committed source revision.
The publisher checks the run receipt and copies the original Extent reader and
required assets into `local/report/`. Git tracks the local publication.

<details>
<summary><strong>Verify the run and publish the reporting selection</strong></summary>

Replace `recorded-run-id` with the run directory name under `artifacts/runs/`.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
node tools/publication/local-extent.mjs 'recorded-run-id'
node tools/collect-artifacts.mjs --check-layout artifacts
```

</details>

- Open the [local index](local/index.html) for the report and `local/receipt.json` for its provenance.
- The Extent HTML covers the dedicated reporting selection executed by the Extent step.
- The full run bundle retains the native unit, component, governance, coverage and quality evidence.

## Where to read Extent reports

| Selection | Path relative to this guide | Scope |
|---|---|---|
| Local reporting | `local/index.html` | Dedicated Extent reporting selection from a verified `all` run |
| Playwright UI | current/e2e/playwright/ExtentReport.html | Existing scenarios executed through Playwright |
| Selenium UI | current/e2e/selenium/ExtentReport.html | The selection executed through Selenium |
| Retained governance | current/governance/atlas-construction/ExtentReport.html | Historical construction and component evidence |

Historical routes apply to retained selections. When present, `current/index.html` gives the original revision, selection and proof limits.

## How to read the evidence

| Question | Required evidence | Limit |
|---|---|---|
| What ran? | External revision, command, subjects and native XML | Compilation or copying does not execute tests |
| Why did it pass? | Expected/actual comparison and retained cause | Technical PASS does not replace a business oracle |
| Does the reader agree? | Reconciled statuses, counts and attachments | HTML structure does not certify every assertion |

- Preserve original FAIL and SKIP outcomes; a skipped check supplies no execution proof.
- Keep framework, component and real-application results distinct.
- Reporting aggregation describes its own module selection, not the complete reactor.
- A file location or copy timestamp does not change run identity.

## Ownership

Reporting owns emission; each module owns its assertions.
The [testing strategy](../../docs/testing/Testing.md) selects the proof boundary;
the [artifact contract](../README.md) defines project publication scope.

## Collection

For earlier raw captures, the collector preserves a complete run in a unique external destination with
manifest and hashes. It does not overwrite an existing run or infer test verdicts.
Standalone executions already register their selected evidence in a unique run
bundle and preserve that receipt with its original native files.

<details>
<summary><strong>Collect original evidence into external history</strong></summary>

```powershell
$sourceRoot = (Get-Location).Path
$evidenceRoot = $env:ATF_EVIDENCE_ROOT
if (-not $evidenceRoot) { throw 'Set ATF_EVIDENCE_ROOT outside the checkout' }
node tools/collect-artifacts.mjs --source "$sourceRoot" --output "$evidenceRoot" --run-id review-run
```

</details>

## Current selection and history

Use this route for the earlier readers in `current/` and their original external evidence.

1. Verify native results and preserve the complete run, including failures.
2. Select only original Extent HTML and its required local assets.
3. Group readers by subject and provider, linking each from the index.
4. Verify identical hashes before replacing the previous selection.
5. Retain XML, JSON, TAP, EN/RO analysis and Atlases in external history.

## Retained UI report publication

Each engine retains its own reader with original subjects and verdict.
The external audit bundle retains the reader, Surefire XML, source manifest and
audit JSON in their original layout; project selection preserves the HTML bytes.

- Run the UI verifier on the complete external bundle before selecting its reader.
- Do not turn unavailability or SKIP into success or merge engine histories.
- The retained governance reader is not a new MCP run or product acceptance.

## Verification

<details>
<summary><strong>Check collection and publication without E2E execution</strong></summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/collect-artifacts.test.mjs tools/publication/extent-publication.test.mjs tools/verify-ui-e2e-audit.test.mjs tools/publication/linguist-governance.test.mjs
node --test tools/publication/local-extent.test.mjs
```

</details>

The layout check verifies directory separation, the local receipt, and Extent
readers with valid assets. The run bundle or original archive retains XML, JSON,
TAP and other native evidence. The `current/` readers retain their earlier scope.

<details>
<summary><strong>Verify a captured standalone run's indexed files</strong></summary>

Replace recorded-run-id with the captured directory name under artifacts/runs.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

The separate run verifier checks registered targets and hashes. Native verdicts
and original analyzer/coverage data keep their scope. Integrity verification
preserves the original test outcomes.

<details>
<summary><strong>Earlier reporting routes</strong></summary>

<a id="report-archives"></a>
<a id="extent-readers"></a>
<a id="reading-evidence"></a>

Use the current contracts above for selection, history and verification.

</details>

Each reader owns its local resources: an image or script from another reader's
folder cannot attest this execution. Verification also follows script/style
resources without interpreting literal text inside script bodies.
[JaCoCo reports](../../docs/quality/Test_Coverage.md), execution data and measurement
inputs stay with their native outcomes in the run bundle or original archive.

GitHub language statistics exclude the release tree and HTML generated in the
Extent publication, runtime and aggregate output directories. Repository source
and authored HTML keep their normal attributes.

The Git fixture checks the
actual path matching and detects overly broad exclusions.
[Path rules](../../.gitattributes) · [Linguist governance](../../tools/publication/linguist-governance.test.mjs)
