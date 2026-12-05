# Framework governance

<a id="purpose-and-scope"></a>
## At a glance

This area owns the review policies for code, existing tests and maintained
documentation. It translates useful historical practices into framework
contracts without restoring a skill registry, agent runtime or generation stack.

The seven-module reactor gives [API](../../atf-api/README.md) and [governance](../../atf-governance/README.md) explicit owners. The separate [Atlas](../../atf-atlas/README.md) stays outside Maven.

## Choose a review owner

| Question | Canonical owner |
|---|---|
| How should code, existing tests and documentation be reviewed? | [Code and documentation policy](Code_And_Documentation_Policy.md) |
| How do I understand a failure and verify its correction? | [Failure diagnostics and exact negative controls](guides/Failure_Diagnostics.md) |
| How are English and Romanian documents kept equivalent? | [Documentation editions](Readme_Editions.md) |
| Which module owns the changed contract? | [Architecture](../architecture/Architecture.md) and its linked module guide |
| Which existing tests protect it? | [Atlas coverage map](../../atf-atlas/Coverage_Map.md) and [Testing](../testing/Testing.md) |
| What remains unresolved, and what would close it? | [Feedback](../feedback/README.md) |
| Where do validation and synchronization happen? | [Development](../testing/execution/Development.md) |
| Which rules come from the library and which checks stay local? | [Shared governance](shared/README.md) and [test-change register](ATF_Test_Changes_Baseline.md) |
| How are generated reports separated from maintained sources? | [Artifacts](../../artifacts/README.md) and [report archive](../../artifacts/reports/README.md) |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Source["Source"] -->|identifies| Owner["Owner"]
    Owner -->|selects| Check["Check"]
    Check -->|produces| Evidence["Evidence"]
    Check -. repair .-> Source
```

<details>
<summary><strong>Legend: relationships and proof boundary</strong></summary>

- The flow connects a factual claim to its owner and proof.
- A failed check returns to the responsible source or document; it does not authorize weakening the check.
- Stable rules stay in their owner guide, while feedback records remaining gaps and scoped closure evidence.

</details>

## Existing executable surface

| Owner | Current guard surface | What its result establishes |
|---|---|---|
| Architecture | [Architecture rules](../../atf-governance/src/main/java/com/atf/governance/FrameworkArchitectureRules.java) and [existing fixtures](../../atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java) | Module/provider boundaries, source visibility and supported execution-ownership rules |
| Documentation | [Markdown rules](../../atf-governance/src/main/java/com/atf/governance/documentation/MarkdownDocumentationRules.java) and [root tests](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java) | README, editions, Living, structure, feedback and publication have separate owners; both suites register each |
| Readability | [Reader-oriented rules and component cases](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java) | Strategy paragraph decisions, bounded reference prose and closed Maven recipes |
| Presentation | [Diagram rules](../../atf-governance/src/main/java/com/atf/governance/documentation/DocumentationPresentationRules.java) | Horizontal flows, adjacent closed legends and desktop geometry review |
| Edition review | [Translation controls](../../atf-governance/src/main/java/com/atf/governance/documentation/DocumentationTranslationRules.java) | Supported Romanian signals, unchanged English blocks and complete review-digest freshness |
| Source inspection | [Java scanner fixtures](../../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java) | Supported lexical regions, English known-marker policy and exact data exceptions |
| Behavior | Tests linked by the [coverage map](../../atf-atlas/Coverage_Map.md) | Their explicit observed outcomes and fixture scope |

A written policy is not evidence of an automated guard. Keep manual review
criteria identifiable; record a missing check as a gap rather than claiming
that a green suite proves the whole policy.

## Best practices for a documentation review

| Review layer | Concrete question | Completion evidence |
|---|---|---|
| Source facts | Does this option, default, command or dependency exist at its stated owner? | POM/resource/API inspection and the owned factual check |
| Document structure | Can the reader follow one title, logical headings, typed examples and balanced disclosures? | Existing documentation guard with deliberate failing controls |
| Translation | Does each Romanian paragraph retain conditions, negations, technical literals and proof limits? | Complete paired human review plus protected-fact, link, example and topology checks |
| Diagrams | What do arrows mean, and does their visible rendering match the source? | Adjacent legend, source/POM comparison and inspection of each changed rendering |
| Closure | Which exact observation changed, and what still remains unknown? | Source commits, actual selected results and scoped feedback |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Claim["Claim"] -->|checks| Guard["Source check"]
    Claim -->|reviews| Review["Meaning + layout"]
    Guard -->|supports| Evidence["Evidence"]
    Review -->|supports| Evidence
```

<details>
<summary><strong>Legend: relationships and proof boundary</strong></summary>

- Arrows separate automated checks from semantic and visual review.
- Both paths contribute evidence; neither path alone certifies a translation or complete runtime behavior.
- Follow the [review procedure](Code_And_Documentation_Policy.md#apply-the-documentation-review-in-practice) and [edition contract](Readme_Editions.md) before synchronization.

</details>

The supported style checks apply to all maintained Markdown.

- README-only rules keep the root focused on module/runtime orientation, require separate dependency and execution diagrams, and route detailed consumer examples to their Playwright/Selenium owners.
- Module and package READMEs own their specific contracts and local verification.
- Table-cell limits flag dense prose for restructuring; they do not replace review at the rendered width.
- Literal code stays English in both editions, and historical observations retain their captured source and selection.
- The [failure guide](guides/Failure_Diagnostics.md) explains the emitted location, rule, repair hint, owner and recheck command.

See [test ownership and package migration](../testing/Module_Test_Ownership.md) for each module suite, shared fixtures and dependency boundaries.

The [documentation standard](guides/practices/Documentation_Best_Practices.md) specifies the root story, diagram labels and directory budget.

[Portable review adoption](guides/Portable_Review_Adoption.md) owns candidate triage
and the evidence required before reusing a rule in another project.

[Shared governance](shared/README.md) distinguishes reusable mechanisms, local acceptance and evidence authority.

[Test change register](ATF_Test_Changes_Baseline.md) · [Governance guides](guides/README.md).

ATF verifies the loaded publication, local boundaries and repair diagnostics. Parser batching, immutable snapshots and invalid source selection are exercised by the qualified producer suite recorded in [library provenance](../../lib/library-provenance.json).
