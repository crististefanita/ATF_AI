<a id="report-archives"></a>
# Extent reports and evidence

## Overview

Extent presents outcomes, steps and attachments from runs that use the
[Reporting module](../../atf-reporting/README.md). Native XML retains the
execution result; the source manifest identifies the code that ran.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Run["Reporting-enabled run"] -->|publishes| Extent["Extent HTML"]
    Run -->|records| Native["Native XML"]
    Extent -->|preserves| History["External history"]
    Native -->|preserves| History
    History -->|selects| Current["Current selection"]
```

<details>
<summary>Legend: production, preservation and selection</summary>

- Arrows follow outputs from the same completed run.
- Extent explains steps;
- XML and executed source retain the result and identity.
- Collection copies original bytes; publication selects explicitly bound readers and proof.
- Neither operation executes tests or changes a FAIL into PASS.

</details>

<a id="extent-readers"></a>
## Where to read Extent reports

| Reader | Relative location | Meaning |
|---|---|---|
| Ordinary run | `target/reports/ExtentReport_<timestamp>.html` | Steps and results from the reporting-enabled run |
| Retained Playwright UI | `current/e2e/playwright/ExtentReport.html` | The existing UI selection, with adjacent proof |
| Retained Selenium UI | `current/e2e/selenium/ExtentReport.html` | The same UI selection, executed through Selenium |

The first location is relative to the producer's working directory; `current`
locations are relative to this guide. Open `current/index.html` for navigation
and `current/README.md` for selections, outcomes, revisions and limits.

These generated readers exist only in a populated publication, not in a clean
source checkout. “Current” means selected for readers, not executed against HEAD.

<details>
<summary>File naming and other Extent reader roles</summary>

[Core defaults](../../atf-core/src/main/resources/framework.properties) select
`reporting.engine=extent`, `reports.dir=target/reports` and
`reports.timestamp.enabled=true`. `reports.timestamp.format` controls the
timestamp. Without timestamps, the name is `ExtentReport.html`;
`reports.file.name` can explicitly select a safe HTML filename.
[Reporting settings](../../atf-reporting/src/main/java/com/reporting/adapters/extent/config/ExtentReportSettings.java)
and [filename rules](../../atf-reporting/src/main/java/com/reporting/adapters/extent/config/ExtentReportFiles.java)
own this behavior. Relative paths resolve in the producing process.

- [Aggregate reporting](../../atf-reporting/src/main/java/com/reporting/aggregate/README.md) produces a separate reader from executed-case records; it stays in complete history unless explicitly selected.
- `current/atlas-construction/ExtentReport.html` is a retained derived maintenance reader. It binds component, rendering and publisher proof; it is not product acceptance or a new MCP run.
- Extent is the active reporting backend. Historical collector formats, including Allure, do not activate additional backends.

</details>

<a id="reading-evidence"></a>
## How to read the evidence

The maintained QualityAudit command also retains source.json, run.json, toolchain.json and per-phase original reports; COMPLETE permits advisory findings and does not mean zero warnings.

Static code-quality reports preserve analyzer observations and reviewed decisions.
Their source/configuration identities and processing diagnostics follow the
[static analysis guide](../../docs/quality/Static_Analysis.md); test execution outcomes
remain bound to their original native XML.

| Question | Read | Boundary |
|---|---|---|
| What happened? | The Extent case, steps and attachments | An action step PASS does not replace business validation |
| What was executed? | Native XML and source manifest | Revision and selection may predate current source |
| Does the proof agree? | Audit and publication inventory | Consistency and hashes do not exhaustively certify pixels or assertions |

Keep PASS, FAIL and SKIP distinct. Embedded screenshots and relative assets stay
with their report.

Some retained Extent readers use CDN assets; one HTML file
does not guarantee offline operation. Read the limits and sharing observations
in `current/README.md` before distributing a report.

<details>
<summary>Technical archive classification</summary>

The [collector](../../tools/collect-artifacts.mjs) uses Node 20+ built-ins. Run it
only after producers finish. Categories describe file location and format,
without deciding test outcomes.

| Category | Observed producer/output | Interpretation |
|---|---|---|
| test-results | Module target/surefire-reports or target/failsafe-reports | Original test XML, TestNG pages and their assets |
| extent | Normal target/reports trees | Existing report pages and data; no reconstruction |
| allure | Native/module allure-results, target/allure-results or an existing allure-report | Raw results or an already generated site |
| aggregate | target/atf-core-aggregate-report | The complete existing aggregate site and assets |
| browser | Screenshot, trace, video and attachment outputs | Preserved evidence, not proof that a real browser produced every fixture |
| build | JAR/ZIP and Maven build metadata | Existing build artifacts; not an implied release |
| execution | Explicit logs/provenance and process diagnostics | Original execution context and declared source revision |
| unclassified | Other retained output | Visible evidence that needs owner review, never silently discarded |

Evidence paths use ordinal UTF-16 ordering, independent of host collation.
Path/digest pairs remain comparable across collations; this order does not make
timestamps or execution outcomes identical.

The collector visits the supplied root and immediate POM-bearing modules.

- It copies target output except declared compiled/temporary directories and generated Java/class files outside report trees.
- Source attachments inside reports remain evidence.
- Module-level allure-results and .codex-artifacts are included.
- This classification does not change producer configuration or add an E2E selection.
- Aggregate/Allure trees retain their producer category; other media is indexed as browser evidence.
- Classification describes location and format, not a verdict.

</details>

## Ownership

The caller supplies the completed validation root, a distinct archive root and a unique portable run ID.

- Output must be outside every collected input root.
- Do not collect while writers are active.
- Paths are resolved at execution time; no author drive, cache directory or fixed account path is embedded in the tool.

Complete collections and failed attempts belong in an external history root.

- The live checkout publishes selected original proof in reports/current, following the [bounded publication contract](../README.md).
- Compilation, caches, other complete report sites and temporary investigations stay outside live.
- Preserve historical bundles intact, including their relative assets and source identity.

```text
external-history/artifacts/reports/runs/<run-id>/
  collection-status.json
  manifest.json
  index.html
  catalog/<category>.json
  files/<original source-relative path>
  evidence/<input-number>/<original filename>
```

The original source-relative tree preserves cross-report links and assets.

- The index and catalogs provide views by report purpose without flattening files.
- The manifest records byte counts, SHA-256, original locations, categories and ignored build paths. collectionStatus describes copying; executionVerdict stays NOT_INFERRED.
- Read the preserved XML/logs for actual test outcomes.
- A missing producer is NOT_FOUND; the collector does not fabricate an Extent/Allure report.

Existing run IDs are rejected without overwriting.

- A copy/link/hash failure leaves collection-status.json marked FAILED, with no complete manifest.
- Preserve that partial evidence and use a new ID for a corrected collection.
- The collector does not delete source files, follow linked report trees or rewrite old evidence.

## Collection

Resolve the work root as described in [Development](../../docs/Development.md).
The inputs below refer to an existing completed run, its log and source manifest:

<details>
<summary>Collect a completed run and retain provenance</summary>

```powershell
$snapshotRoot = (Resolve-Path -LiteralPath $env:ATF_ARTIFACT_SOURCE -ErrorAction Stop).Path
$runLog = (Resolve-Path -LiteralPath $env:ATF_ARTIFACT_LOG -ErrorAction Stop).Path
$sourceManifest = (Resolve-Path -LiteralPath $env:ATF_ARTIFACT_MANIFEST -ErrorAction Stop).Path
$provenance = Get-Content -LiteralPath $sourceManifest -Raw | ConvertFrom-Json
$historyRoot = (Resolve-Path -LiteralPath $env:ATF_ARTIFACT_HISTORY_ROOT -ErrorAction Stop).Path
$archiveRoot = Join-Path $historyRoot 'artifacts/reports/runs'
$runId = $env:ATF_ARTIFACT_RUN_ID
node tools/collect-artifacts.mjs --source "$snapshotRoot" --output "$archiveRoot" --run-id "$runId" --revision "$($provenance.sourceCommit)" --evidence "$runLog" --evidence "$sourceManifest"
```

</details>

The revision is caller-declared and the source manifest is retained; collection alone cannot prove which source produced an old report.

- For a configured custom reports.dir, external Surefire output or other report destination, repeat --include with category=existing-path.
- Include the common parent of a custom HTML site and its assets.
- Files from explicit inputs retain their subtree below files/_included.
- Extra roots and execution-evidence files must already exist.

Open index.html for category navigation. Some producer sites need a local HTTP
server; serve the whole bundle when required by that format. The collector does
not install a server, regenerate reports or reinterpret failures as successes.

## Current selection and history

Select only the native XML/TAP, executed-source manifests and final verification receipts needed for the current summary.

- Bind them in publication.json.
- The generated reports/current/index.html and README.md state captured revisions, actual selections, verdicts and limits.
- A layout check does not execute tests.
- An older report stays historical and a failed selection stays failed.

Keep full Allure, aggregate, browser and corruption-fixture trees in external history.

- Do not duplicate every original collection in live.
- Identify history by snapshot ID and inventory digest; the caller resolves its external root through ATF_ARTIFACT_HISTORY_ROOT.
- Maintained instructions contain no fixed author-machine path.
- Original resolved paths remain provenance, not checkout requirements.

Relocate a complete history snapshot together.

- Atlas inputs may reference several report runs; moving isolated runs breaks those dependencies.
- Preserve source context and original indexes.
- A source copy without Git metadata is reading context, not a substitute for canonical Git verification.
- Retire an old current selection only after its intact external archive is verified.

## Retained UI report publication

The explicit retained-product selection may publish one original reports/current/e2e/playwright/ExtentReport.html and one original reports/current/e2e/selenium/ExtentReport.html.

- Screenshots remain embedded in their native report.
- Select three additional proof files per engine: original Surefire XML, the original executed-source manifest, and the governed audit JSON.
- Complete runs, logs, prior attempts and other report sites remain in history.

Each selected file declares uiEngine, runId and sourceRevision in publication.json.

- The Extent entry has kind extent and references nativeResultsPath, executedSourcePath and auditPath.
- References must select distinct declared test-results/execution/execution files in the same engine directory, with the same run/source identity.
- The reader also states executionScope.
- No orphan proof, second reader, generic execution HTML or cross-engine reference is valid.

The [audit checker](../../tools/verify-ui-e2e-audit.mjs) reconciles original XML subjects and outcomes with the native Extent method/step nodes, expected/actual validation evidence, screenshot metadata and source/engine identity.

- Its result is bounded audit consistency.
- A native application FAIL or SKIP stays visible; copying a report or passing a layout/audit check cannot turn it into PASS.
- An action PASS cannot substitute for the separate business validation.

The [execution guide](../../docs/Testing.md#retained-product-ui-audit) owns the
same retained methods and the two browser commands. The
[living principles](../../docs/Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
own responsibilities and proof limits, including the demo-data cleanup gap.

## Verification

From the reactor root, with Node 20+ available:

<details>
<summary>Run collector, publication and audit checks</summary>

```powershell
$artifactRoot = Join-Path (Get-Location).Path 'artifacts'
node --test tools/collect-artifacts.test.mjs
node --test tools/verify-ui-e2e-audit.test.mjs
node tools/collect-artifacts.mjs --check-layout "$artifactRoot"
```

</details>

These filesystem/CLI regressions cover byte/asset fidelity, real failed reports,
empty categories, overwrite refusal, invalid IDs, recursive destinations, linked
trees, mutation during copying, custom roots and space-containing paths. They
are maintenance-tool checks, not product E2E tests. The Java local suite governs
the maintained guides, source visibility and edition parity; it does not replace
this explicit tooling selection.

Publication fixtures also cover malformed inventories, duplicate projects, undeclared HTMLs, orphan files, changed/missing proof, unsafe paths, links and legacy history/build/temp folders.

- Rejected checks preserve the files and their timestamps.
- These controls add no product E2E scenario or runtime feature.
- Retained-UI controls additionally reject mismatched engines, runs, revisions and proof references while preserving original failure/skip verdicts.

<details>
<summary>Extent evidence for Atlas construction</summary>

The selection may include `reports/current/atlas-construction/ExtentReport.html`,
with `id` equal to `atlas-construction-extent` and `kind` equal to `extent`. This
derived report binds the exact reader and three original proof families: Node
components, native rendering and publisher controls. It is not a new MCP or E2E execution.

The `business-atlas-acceptance` receipt retains source, reader, report and proof
identities. The archived MCP report is calibration only; other HTML report sites
remain in the external archive. The new governance case refuses mismatched
links or verdicts and verifies repair against declared bytes.

</details>

The standalone construction Extent report is derived evidence. Its dashboard
must show the original source and reader identity; open every expected refusal
to inspect the visible observation, hint, owner and runnable recheck. SDK report
creation timestamps and counters do not replace original XML/TAP execution proof.
