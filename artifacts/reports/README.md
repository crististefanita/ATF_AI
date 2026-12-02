# Extent reports and evidence

## Overview

Extent presents outcomes, steps and attachments from the selection executed through
[Reporting](../../atf-reporting/README.md). Native XML, captured source and audits
remain together in that run's external history.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
Source["Original run"] -->|preserves| Archive["External evidence"]
Archive -->|selects| Extent["Extent reader"]
Extent -->|exposes| Reader["Project index"]
```

<details>
<summary>Legend: readers and original evidence</summary>

- Arrows show evidence preservation before reader selection.
- Extent makes results readable; native XML retains the execution verdict.
- A copied reader or layout check supplies no new execution proof.

</details>

## Where to read Extent reports

| Selection | Reader relative to this guide | Scope |
|---|---|---|
| Playwright UI | current/e2e/playwright/ExtentReport.html | Existing scenarios executed through Playwright |
| Selenium UI | current/e2e/selenium/ExtentReport.html | The selection executed through Selenium |
| Retained governance | current/governance/atlas-construction/ExtentReport.html | Historical construction and component evidence |

Open current/index.html only in a populated publication. Its index states the
original selection and limits; a historical reader does not establish current HEAD behavior.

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

The collector preserves a complete run in a unique external destination with
manifest and hashes. It does not overwrite an existing run or infer test verdicts.

<details>
<summary>Collect original evidence into external history</summary>

```powershell
$sourceRoot = (Get-Location).Path
$evidenceRoot = $env:ATF_EVIDENCE_ROOT
if (-not $evidenceRoot) { throw 'Set ATF_EVIDENCE_ROOT outside the checkout' }
node tools/collect-artifacts.mjs --source "$sourceRoot" --output "$evidenceRoot" --run-id review-run
```

</details>

## Current selection and history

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
<summary>Check collection and publication without E2E execution</summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/collect-artifacts.test.mjs tools/publication/extent-publication.test.mjs tools/verify-ui-e2e-audit.test.mjs tools/publication/linguist-governance.test.mjs
```

</details>

The publication check accepts a clean checkout or indexed Extent readers with
valid assets. It rejects XML/JSON/TAP, Atlases, archives, foreign files, symbolic
links and missing readers; verdict auditing remains separate in external evidence.

<details>
<summary>Earlier reporting routes</summary>

<a id="report-archives"></a>
<a id="extent-readers"></a>
<a id="reading-evidence"></a>

Use the current contracts above for selection, history and verification.

</details>

Each reader owns its local resources: an image or script from another reader's
folder cannot attest this execution. Verification also follows script/style
resources without interpreting literal text inside script bodies.
[JaCoCo reports](../../docs/quality/Test_Coverage.md), execution data and measurement
inputs remain in external history alongside native outcomes.

GitHub language statistics exclude the release tree and HTML generated in the
Extent publication, runtime and aggregate output directories. Repository source
and authored HTML keep their normal attributes.

The Git fixture checks the
actual path matching and detects overly broad exclusions.
[Path rules](../../.gitattributes) · [Linguist governance](../../tools/publication/linguist-governance.test.mjs)
