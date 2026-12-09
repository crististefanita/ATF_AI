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

Requirement DOC-MODULE-ORIENTATION-001: each Maven module guide starts with a
concise purpose and consumer relationship, then At a glance as its first open
H2 (Pe scurt in Romanian). Preserve overview and at-a-glance targets. A compact
two-column Decision/Contract table names the result, consumer boundary and
linked local verification selection before the closed technology table. Keep
the first responsibility map visible and explain arrows in its closed legend.
Source and rendering controls complement review of actual contracts.

Requirement DOC-MODULE-TECHNOLOGY-001: every module README starts with its purpose
and consumer relationship. One closed three-column technology table follows the
overview: technology, concise role and exact Maven scope. Include every active
direct POM dependency, including private Core fixtures; do not confuse transitive,
managed or inactive-profile dependencies with direct declarations.

- Keep the responsibility diagram open, with a closed legend and arrows that
  distinguish use from implementation of a contract.
- Small tables name the actual owner; precise versions remain in POMs.
- Complete examples and execution commands stay collapsed by default; provider
  choice, prerequisites and proof boundaries remain visible.
- Governance checks real rows, scopes, classifiers and owner routes. Controls
  reject drift and verify a real repair. Role meaning and diagram readability
  still require human review.

See the [API guide](../../../atf-api/README.md#module-technologies),
[test owners](../../testing/Module_Test_Ownership.md) and
[diagnostic hints](Failure_Diagnostics.md).

<a id="module-diagram-rendering"></a>
<a id="module-diagrams-and-rendering-review"></a>
## Module diagrams and rendering review

Requirement DOC-MODULE-DIAGRAM-001: keep the first map open under the overview,
before detailed ownership and configuration. Each module diagram uses 4–8
explicitly labelled responsibilities; a label has at most two nonempty lines,
each no longer than 24 characters. Live contracts and relationships determine
arrow meaning; a size budget cannot justify invented relationships.

- Use horizontal flow and an adjacent closed legend. Move the class inventory
  to the owner table instead of duplicating the map.
- Review both editions in real desktop Chromium at 1000 and 1440, with details
  closed and expanded. At these sizes, require effective labels of at least 13 px,
  without clipping or horizontal overflow of the page and tables.
- Retain exact source, renderer versions, captures and measured geometry.
  Independently verify that a controlled defect is rejected and a real repair passes.
- Source budgets and browser measurements complement human review; they do not
  certify every sentence or every renderer, font and screen.

See the [Core map](../../../atf-core/README.md#module-boundary) and
[verification strategy](../../testing/Testing.md).

Keep the root dependency map and execution flow visible in their own sections. Keep legends collapsed as individual disclosures.

**DOC-README-LEGEND-BRIEF** — In the root and module READMEs, write two to four direct bullets per legend. Each has 3–25 visible words. Use the space for arrow meaning, ownership and proof limits. Link implementation details from the owner guide.

Requirement DOC-RENDER-IDENTITY-002: current acceptance requires schema 2 for inputs
and capture. Bind each view to Markdown/HTML SHA-256, the source actually loaded
into the DOM and pinned renderer identity; bind the capture to the exact inputs.
Identical labels do not prove identical relationships or routing. Do not rewrite
a historical result's metadata to present it as a fresh capture.

Diagnostics identify the view, diagram, label or cell, with actual values and
the repair owner. The CLI rejects malformed JSON, changed source/assets, ambiguous
arguments and overwriting existing results. Numerical checks complement visual
inspection and comparison of meaning with source.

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
