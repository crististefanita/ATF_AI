# ATF artifacts

## Overview

This directory publishes only selected Extent readers and their required assets.
Complete evidence, including XML, JSON, TAP, EN/RO reviews and Atlases, stays
under the configured external ATF_EVIDENCE_ROOT.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
Source["Original run"] -->|preserves| Archive["External evidence"]
Archive -->|selects| Extent["Extent reader"]
Extent -->|exposes| Reader["Project index"]
```

<details>
<summary>Legend: preservation and selection</summary>

- Arrows show original-run preservation and explicit reader selection.
- A reader retains its original verdict; copying does not execute tests or update the captured revision.
- Native proof and analysis remain external; the project index exposes only available readers.

</details>

## Ownership

| Content | Location |
|---|---|
| Extent readers and required assets | [Reports](reports/README.md) and reports/current |
| Native XML, JSON, TAP and EN/RO audit | External history under the run identity |
| Project understanding | [Atlas module](../atf-atlas/README.md), with external outputs |
| Completed review context | [Review evidence](../docs/quality/Review_Evidence.md) |

```text
artifacts/
  README.md
  reports/
    README.md
    current/
      index.html
      e2e/playwright/ExtentReport.html
      e2e/selenium/ExtentReport.html
      governance/atlas-construction/ExtentReport.html
```

A clean checkout contains only the two README guides. Readers are selected output
ignored by Git; their absence must not be replaced with fabricated reports.

## Verification

<details>
<summary>Check publication layout and negative controls</summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/publication/extent-publication.test.mjs
```

</details>

The checker verifies publication scope, Extent markup, index links and local assets.
It rejects foreign files, symbolic links and native data left here;
the [report contract](reports/README.md) separately requires reconciliation with external evidence.
