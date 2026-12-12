<a id="framework-documentation"></a>
# Framework documentation

Choose a guide by the decision you need to make. The parent POM owns module and library declarations. The guides explain the contracts those modules implement.

<a id="find-the-owner"></a>
## At a glance

| Need | Start here |
|---|---|
| Understand modules, providers and UI/API contracts | [Architecture](architecture/README.md) |
| Choose the smallest test and interpret its evidence | [Testing](testing/README.md) |
| Run a supported selection or synchronize a verified change | [Execution](testing/execution/README.md#overview) |
| Qualify both editions or verify a downloaded verdict | [Paired qualification](governance/Readme_Editions.md#paired-edition-qualification) · [Audit](governance/Readme_Editions.md#audit-downloaded-evidence) |
| Design a readable test or review a document | [Engineering practices](governance/guides/practices/README.md) |
| Review a rule, edition or protected test change | [Governance](governance/README.md) |
| Inspect quality evidence and retained Extent reports | [Quality](quality/README.md) · [Artifacts](../artifacts/README.md) |
| Find unresolved work and its closure criterion | [Feedback](feedback/README.md) |

<a id="documentation-groups"></a>
## Documentation groups

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Pom["Parent POM"] -->|declares| Module["Module"]
    Module -->|owns| Check["Selected test"]
    Check -->|records| Evidence["Evidence"]
    Governance["Governance"] -. inspects .-> Module
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- Follow the parent POM to the module and its selected test. The test records the evidence.
- Governance checks source ownership and declarations. The executed selection bounds the verdict.

</details>

<details>
<summary><strong>References — source of truth</strong></summary>

[Parent POM](../pom.xml) · [Module ownership](architecture/Architecture.md#module-ownership) · [Test ownership](testing/Module_Test_Ownership.md).

</details>

<a id="module-owners"></a>
## Module owners

The [framework overview](../README.md) maps the reactor. [Architecture](architecture/Architecture.md#module-ownership) explains its dependencies. The [test ownership guide](testing/Module_Test_Ownership.md) identifies each native suite and its proof boundary.

<a id="documentation-boundaries"></a>
## Documentation boundaries

- Owner READMEs describe module usage and verification.
- Living architecture preserves shared UI/API contracts in [Markdown](Living_Architecture_UI_API_doc_v1_0.md) and [HTML](Living_Architecture_UI_API_doc_v1_0.html).
- The [Atlas](../atf-atlas/README.md) connects capabilities to source, tests and proof limits.
