# Project tool wrappers

## At a glance

Reusable Node algorithms come from the pinned Governance Kit tools ZIP. This directory owns stable project entry points, native component fixtures and explicit policy. The Java JAR contains no Node sources.

| Owner | Responsibility |
|---|---|
| [Profile](governance/governance-profile.mjs) | Existing subjects, validation owners, module names and desktop widths |
| [Bridge](governance/common-tools.mjs) | Verify the loader pin before importing the common toolchain |
| [Paired qualification](../docs/governance/Readme_Editions.md#paired-edition-qualification) | TestNG reactor preparation, peer selection and source-bound evidence |
| [Native test readers](evidence/native-test-reports.mjs) | Validate TAP and Surefire through the pinned toolkit |
| [Node tools publication](../config/atf-documentation-tools.json) | Pinned loader, archive and manifest identities |
| Native component tests | Preserve original negative inputs, repaired controls and CLI contracts |

## Execution and authority

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Pin["Pinned distribution"] -->|verifies| Loader["Common loader"]
    Loader -->|admits| Engine["Shared algorithms"]
    Profile["Project policy"] -->|configures| Engine
    Engine -->|returns| Finding["Finding and repair hint"]
    Native["Existing component fixtures"] -->|challenges| Engine
```

<details>
<summary><strong>Legend — implementation, policy and limits</strong></summary>

- The loader validates every archived and extracted file before importing an approved entry point.
- The project retains source subjects and evidence authority; shared mechanisms cannot invent acceptance.
- Component fixtures test declared contracts. They do not execute the application or certify a browser capture.

</details>

<details>
<summary><strong>References — maintained owners</strong></summary>

[Governance](../atf-governance/README.md), [testing strategy](../docs/testing/Testing.md), [profile](governance/governance-profile.mjs) and [loader bridge](governance/common-tools.mjs).

</details>

## Portability and evidence

The standalone loader needs Node within the declared range; actual qualification records its exact runtime. Paths resolve from this project, including a checkout with spaces. The ignored target/govtools cache is keyed by version and archive digest.

The shared bundle supplies its own canonical styles and knowledge assets. This project's wrapper explicitly selects its maintained local knowledge contract. The target project reviewed by an engine remains a separate input.

An altered loader, missing archive, escaping member, extra cache file or empty required profile is refused with GOV-TOOLS guidance. Restore the published bytes and rerun the original failing fixture. Existing evidence is retained; updating a hash does not reexecute its source.

The optional tools revision is pinned separately from the unchanged Java library. Native adoption checks compare every maintained facade's actual exported bindings with the loaded shared module, including a copied-function refusal and repaired control. They cover declared exports; arbitrary JavaScript equivalence and unrelated CLI effects remain outside that check.

<details>
<summary><strong>Commands — existing component checks</strong></summary>

```powershell
node --test tools/governance/common-tools.test.mjs tools/testing/catalog.test.mjs tools/testing/run.test.mjs
node --test tools/verify-ui-e2e-audit.test.mjs atf-governance/tools/readme-rendering.test.mjs
```

The first command checks the published bindings, execution plan and run receipts.
The second uses synthetic component inputs and retained evidence shapes.
The testing guide owns application E2E selection.

</details>
