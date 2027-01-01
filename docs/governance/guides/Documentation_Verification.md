# Documentation verification

Check the source first, inspect the rendered result, then qualify both editions against the same facts.

[Policy overview](../Code_And_Documentation_Policy.md)

<a id="documentation-review-flow"></a>
## Review a documentation change

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Claim["Claim"] -->|compare| Source
    Source["Source"] -->|render| Render
    Render["Preview"] -->|qualify| Pair["Paired review"]
```

<details>
<summary><strong>Legend — source, rendering and editions</strong></summary>

- Review the claim against its source. Use the actual browser view to verify geometry.
- Check both editions for meaning, links and working disclosures. The render supplies visual evidence.

</details>

Use the table to choose what to inspect. The source checks, browser observations and edition review each supply their own evidence.

| Review | Compare | Retain |
|---|---|---|
| Source | Claim against code, POM or resource | Selected contract and native result |
| Rendering | Both edition views with details closed and expanded | Source-bound captures and geometry |
| EN/RO | Meaning, conditions, links and diagram relations | Paired review record and native results |

<a id="selective-adoption-from-the-archive-and-j0"></a>
<a id="adopting-reviewed-rules"></a>
## Adopting reviewed rules

Retain rules justified by ATF_AI contracts and independent controls. Historical
provenance and comparisons belong to [review artifacts](../../quality/Review_Evidence.md).
An imported rule does not automatically become this project's contract.

<a id="module-technology-and-boundary-guides"></a>
## Module technology and boundary guides

Requirement DOC-MODULE-ORIENTATION-001 defines the reading order of each Maven module README.

1. Open with a concise purpose and consumer relationship. Use At a glance as the first visible H2 (Pe scurt in Romanian). Preserve the overview and at-a-glance targets.
2. Before the closed technology catalog, use a compact two-column Decision/Contract table. State the module's result and consumer boundary, and link its local verification selection.
3. Keep the first responsibility map visible with a closed legend. Use arrows to distinguish using a contract from implementing it.

Requirement DOC-MODULE-TECHNOLOGY-001 defines the closed catalog after the overview. Give it three columns for the technology, its concise role and its exact Maven scope.

- Include every active direct POM dependency, including private Core fixtures. Keep transitive, managed-only and inactive-profile dependencies outside the direct catalog.
- Name the actual owner in each small table. Keep exact versions in the POMs.
- Keep provider choice, prerequisites and proof boundaries visible. Collapse full examples and execution commands by default.
- Source guards check actual rows, scopes, classifiers and owner routes. A failing control and its repair exercise those checks. Review the real roles and rendered diagrams with the source in view.

See the [API guide](../../../atf-api/README.md#module-technologies),
[test owners](../../testing/Module_Test_Ownership.md) and
[diagnostic hints](Failure_Diagnostics.md).

<a id="module-diagram-rendering"></a>
<a id="module-diagrams-and-rendering-review"></a>
## Module diagrams and rendering review

Requirement DOC-MODULE-DIAGRAM-001 keeps the first map open under the overview, before detailed ownership and configuration.

- **Source.** Show 4–8 explicitly labelled responsibilities. Use at most two nonempty lines of up to 24 characters each per label. Draw the real relationships horizontally, explain them in the adjacent closed legend and put the class inventory in the owner table.
- **Browser.** Inspect both editions in real desktop Chromium at widths of 1000 and 1440, with details closed and expanded. Require unclipped labels of at least 13 px. Check the page and tables for clipping and horizontal overflow.
- **Evidence.** Keep the exact source, renderer versions, captures and measured geometry. Independently verify that a controlled defect is rejected and a real repair passes.

Measure the source and rendered view, then review their meaning. The recorded result applies to the views, renderer, fonts and screen sizes inspected.

See the [Core map](../../../atf-core/README.md#module-boundary) and
[verification strategy](../../testing/Testing.md).

Keep the root dependency map and execution flow visible in their own sections. Keep legends collapsed as individual disclosures.

**DOC-README-LEGEND-BRIEF** requires two to four direct bullets per legend in the root and module READMEs. Use 3–25 visible words per bullet to explain arrow meaning, ownership and proof limits. Link implementation details from the owner guide.

Requirement DOC-RENDER-IDENTITY-002 requires schema 2 for the input manifest and the capture.

- **Bind each view.** Record the Markdown/HTML SHA-256, the source actually loaded into the DOM and the pinned renderer identity.
- **Bind the capture.** Link it to the exact input manifest. Compare arrow relationships and routing even when the labels match. Preserve historical capture metadata and record new proof in a fresh capture.
- **Interpret a rejection.** Diagnostics identify the view, diagram, label or cell, actual values and repair owner. The CLI rejects malformed JSON, changed source or assets, ambiguous arguments and an attempt to overwrite existing results.

Use the measurements alongside visual inspection and comparison with the source.

<a id="documentation-rule-owners"></a>
## Documentation rule owners

Requirement DOC-OWNERS-001: technology catalogs, readability and edition parity
have separate evaluators. Keep the existing Markdown facade and its diagnostics;
move an invariant with its negative and repaired controls, not by file length.

| Evaluator | Owns | Evidence |
|---|---|---|
| DocumentationTechnologyRules | Active POM declarations, scopes and owner routes | Root and module catalog controls |
| DocumentationReadabilityRules | Visible prose and command disclosure | Dense/concise and open/closed controls |
| [DocumentationPresentationRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/DocumentationPresentationRules.java) | Visible guide maps, legends and shell disclosures | Missing, hidden or redirected relationships and repairs |
| DocumentationEditionRules | Paired paths, topology and protected facts | Missing, changed and repaired pairs |
| DocumentationTranslationRules | Language signals and whole-document review | Source-bound review and translation controls |
| [DocumentationExecutionRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/execution/DocumentationExecutionRules.java) | Maven selections and defaults | Wrong inputs and repaired selections |
| [RootReadmeRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/root/RootReadmeRules.java) | Root orientation and navigation | Hidden or literal substitutes and repair |
| [DocumentationApiSettingsRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/api/DocumentationApiSettingsRules.java) | API defaults and source | Invalid values and repair |
| [Shared Markdown checks](../shared/README.md#reuse-and-local-responsibility) | Anchors, code spans, table cells and disclosure structure | Hidden text, unmatched summaries and closed repairs |
| [DiagramLegendRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/diagram/DiagramLegendRules.java) | Shared Markdown/HTML legend limits and summaries | Independent boundaries and repaired disclosure controls |
| [FeedbackDocumentationRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/feedback/FeedbackDocumentationRules.java) | Feedback roles and review bytes | Closed items and corrupt proof |
| [Framework architecture rules](../../../atf-governance/src/main/java/com/atf/governance/FrameworkArchitectureRules.java) | Module and layer boundaries, native suite selection and shared governance adoption | [Framework architecture tests](../../../atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java) |
| [Living principle rules](../../../atf-governance/src/main/java/com/atf/governance/documentation/living/LivingPrincipleRules.java) | Retained Markdown principles and their implementation and test routes | [Living principle tests](../../../atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java) |
| [Living HTML rules](../../../atf-governance/src/main/java/com/atf/governance/documentation/living/LivingHtmlRules.java) | Source digest, edition language, section order, navigation and projected principle rows | [Publication tests](../../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java) |

Shared Markdown parsing belongs to the pinned Governance Kit. The facade retains
localized heading data, document routes and native diagnostics.

The Markdown entry point composes independent Living checks. The pinned Governance Kit supplies Markdown facts and link target validation. Local evaluators retain the framework’s source binding, vocabulary and diagnostic codes.

- The root evaluator preserves the existing projection type and ordered findings.
- Shared parsing supplies the example-presence fact; the root owner evaluates placement.
- Existing caller contracts and diagnostic tokens remain stable.
- Execution facts belong to one reactor root; directory names and Maven artifact identities remain distinct.

The [improvement loop](../../quality/Static_Analysis.md#governed-improvement-loop)
requires independent evidence before promoting a reviewed observation into a rule.
Package cohesion is reviewed independently of file length. In particular, keep
API client and validation contracts separate; test helpers stay with their proof
owner. A package-size trigger is advisory until its scope, exact exceptions and
growth/substitution controls justify a local gate.

<a id="directory-file-budget"></a>
## Directory file budget

GOV-DIR-001 limits each project or module documentation group to eight immediate entries, including its README.md and child groups. Every authored group has an index.

Other maintained Markdown folders, module test trees and script-test directories retain the eight-file budget. Helpers, resources and README files count. Generated output remains outside the authored inventory.

Split by ownership and qualify packages, suites, links and EN/RO together.

DOC-GRAPH-001 additionally requires a semantic label on every flowchart edge
and the documented compact baseline. Retain independent
negative and repaired controls, then inspect the actual rendering and live owner.
