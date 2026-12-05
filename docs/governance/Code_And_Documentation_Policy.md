# Code and documentation policy

## At a glance

Use the guides to find the operative rule and the check that supports it.

| Task | Start here |
|---|---|
| Decide what needs proof | Use the review flow below. Establish the owner, the observed result and the limits of the change. |
| Change code, a suite or a module | [Source and test contracts](guides/Source_And_Test_Contracts.md) |
| Write a guide or update the strategy | [Documentation contracts](guides/Documentation_Contracts.md) |
| Check scope, rendering or a governance finding | [Documentation verification](guides/Documentation_Verification.md) and [diagnostics](guides/Failure_Diagnostics.md) |
| Qualify both editions or close a finding | [Paired verification](Readme_Editions.md#paired-edition-qualification) and [feedback assessment](#feedback-assessment) |

## Ownership and change scope

- Libraries own reusable runtime code and its tests. The [module map](../architecture/Architecture.md) shows the boundaries.
- Product helpers and fixtures belong to atf-tests. Source, dependency and documentation rules belong to atf-governance.
- Keep documentation-only areas free of build files, Java providers and generated reports. Keep historical skill facades, generated-test infrastructure and MCP/Atlas Java validators outside this work.

<a id="owned-change-flow"></a>
## Review a change at its owner

Review the change at its source. Use the smallest selection that can observe
the affected behavior, then decide whether the evidence is sufficient to update
the owner guide or keep a gap open.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Owner["Owner"] -->|selects| Proof["Scoped check"]
    Proof -->|produces| Review{"Proof enough?"}
    Review -->|yes| Contract["Owner guide"]
    Review -->|no| Gap["Active gap"]
    Gap -->|revisits| Owner
```

<details>
<summary><strong>Legend — decisions and feedback</strong></summary>

- Arrows track the owner’s decision after a scoped check.
- Sufficient proof updates the owning guide. An open gap returns to the owner through feedback.

</details>

<details>
<summary><strong>References — source, verification and feedback</strong></summary>

- [Module boundaries](../architecture/Architecture.md)
- [Testing strategy](../testing/Testing.md)
- [Active feedback](../feedback/README.md)

</details>

Check the affected contract before interpreting a previous run or TODO.

- [ ] Identify ownership and the public contract.
- [ ] Use an independent expected result and a plausible failing control.
- [ ] Bound external work and restore changed state after either outcome.
- [ ] Keep regressions reachable. Record the owner and proof limit for any deliberate exclusion.
- [ ] Check coordinates, configuration, commands and arrows against live source.
- [ ] Keep the original evidence with its scope. Close feedback on demonstrated criteria.

These are review questions. The executable owners below enforce their supported
rules; a green source guard does not establish every item in this checklist.

## English source and comments

Requirement ENG-001: `authored identifiers, comments/Javadoc and framework/test messages MUST be written in English.`

See [source review and data exceptions](guides/Source_And_Test_Contracts.md#english-source-and-comments).

<a id="portable-project-review"></a>
## Portable project review

Requirement GOV-PORTABLE-001: apply shared source rules to an explicitly selected
Maven project without importing this framework's module layout or executing the
other project's code. This review complements the owned gate and native tools.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Input["Project"] -->|freezes| Snapshot["Snapshot"]
    Snapshot -->|checks| Rules["Rules"]
    Rules -->|explains| Review["Findings"]
```

<details>
<summary><strong>Legend — source review boundary</strong></summary>

- Arrows follow capture, inspection and review of frozen UTF-8 source.
- Candidates carry repair hints for owner review. Native execution and rendering provide their own evidence.

</details>

<details>
<summary><strong>References — scope and execution</strong></summary>

- [Portable review execution](guides/Portable_Review_Adoption.md#portable-review-execution)
- [Governance module](../../atf-governance/README.md)
- [Static analysis](../quality/Static_Analysis.md)

</details>

| Entry point | Scope | Outcome |
|---|---|---|
| ProjectGovernance | Java AST, comment signals and shared Markdown presentation | Source review candidates |
| Owned Maven gate | Local architecture, catalogs, editions and component contracts | Native test verdicts |
| QualityAudit | Frozen local checkout and selected native analyzers | Original producer evidence |

Use the [portable execution guide](guides/Portable_Review_Adoption.md#portable-review-execution) for inputs, invocation, exit codes and retained evidence.

- Use the eight-type trigger to inspect package cohesion and substitutions. Syntax parsing uses the executing JDK, with no symbol resolution or annotation processing.
- Use native checks for analyzer results, link truth, technology selection, translated meaning and rendered geometry.
- Adopt shared rules only where a target-owned [review](guides/Portable_Review_Adoption.md) establishes the invariant and its scope.

<a id="feedback-assessment"></a>
## Feedback lifecycle and assessment

Requirement DOC-FEEDBACK-HYGIENE-001: active feedback contains pending gaps,
owners, priority, quality and observable closure criteria. Promote stable rules
to their owner before retiring completed narratives; preserve incoming links
and original proof in Git or the external dossier. Do not repeat scores or
execution journals in the active section or the module feedback owner page.

Markdown emphasis and HTML wrappers do not change a declared completion status.
Fenced examples, inline code and HTML comments are not status declarations.
The [feedback controls](../../atf-governance/src/test/java/com/atf/governance/documentation/FeedbackGovernanceTest.java)
reject formatted completions and accept literal examples and actionable repairs.

| Measure | Calculation | Inputs |
|---|---|---|
| Priority | round(0.50 × impact + 0.30 × exposure + 0.20 × urgency) | Effect, risk and timing |
| Quality | round(0.40 × correctness + 0.30 × verification + 0.30 × clarity) | Correctness, evidence and readability |

Score each axis from 1 to 100. Round halves upward. Keep the inputs and observations with the evidence; preserve the original scores in historical reviews.

## Find a specific rule

Use the section links for the full rule and its verification.

| Rule | Owner guide |
|---|---|
| <a id="existing-test-quality"></a>Existing test quality | [Source and test contracts](guides/Source_And_Test_Contracts.md#existing-test-quality) |
| <a id="executable-code-contracts"></a>Executable code contracts | [Source and test contracts](guides/Source_And_Test_Contracts.md#executable-code-contracts) |
| <a id="explicit-imports-and-visible-dependencies"></a>Explicit imports and visible dependencies | [Source and test contracts](guides/Source_And_Test_Contracts.md#explicit-imports-and-visible-dependencies) |
| <a id="visibility-and-execution"></a>Visibility and execution | [Source and test contracts](guides/Source_And_Test_Contracts.md#visibility-and-execution) |
| <a id="reporting-scope"></a>Reporting scope | [Source and test contracts](guides/Source_And_Test_Contracts.md#reporting-scope) |
| <a id="maintainability-and-exceptions"></a>Maintainability and exceptions | [Source and test contracts](guides/Source_And_Test_Contracts.md#maintainability-and-exceptions) |
| <a id="documentation-and-evidence"></a>Documentation and evidence | [Documentation contracts](guides/Documentation_Contracts.md#documentation-and-evidence) |
| <a id="reader-orientation-and-diagrams"></a>Reader orientation and diagrams | [Documentation contracts](guides/Documentation_Contracts.md#reader-orientation-and-diagrams) |
| <a id="apply-the-documentation-review-in-practice"></a>Apply the documentation review in practice | [Documentation contracts](guides/Documentation_Contracts.md#apply-the-documentation-review-in-practice) |
| <a id="portable-paths-and-executable-facts"></a>Portable paths and executable facts | [Documentation contracts](guides/Documentation_Contracts.md#portable-paths-and-executable-facts) |
| <a id="contracts-gaps-and-execution-evidence"></a>Contracts, gaps and execution evidence | [Documentation contracts](guides/Documentation_Contracts.md#contracts-gaps-and-execution-evidence) |
| <a id="selective-adoption-from-the-archive-and-j0"></a><a id="adopting-reviewed-rules"></a>Adopting reviewed rules | [Documentation verification](guides/Documentation_Verification.md#selective-adoption-from-the-archive-and-j0) |
| <a id="reader-oriented-guides"></a>Reader-oriented guides | [Documentation contracts](guides/Documentation_Contracts.md#reader-oriented-guides) |
| <a id="compare-the-three-test-paths"></a>Compare the three test paths | [Documentation contracts](guides/Documentation_Contracts.md#compare-the-three-test-paths) |
| <a id="readability-checks-and-their-limits"></a>Readability checks and their limits | [Documentation contracts](guides/Documentation_Contracts.md#readability-checks-and-their-limits) |
| <a id="execution-recipes-and-retained-scope"></a>Execution recipes and retained scope | [Documentation contracts](guides/Documentation_Contracts.md#execution-recipes-and-retained-scope) |
| <a id="inventory-and-reader-boundaries"></a>Inventory and reader boundaries | [Documentation contracts](guides/Documentation_Contracts.md#inventory-and-reader-boundaries) |
| <a id="verification-source-ownership"></a>Verification source ownership | [Source and test contracts](guides/Source_And_Test_Contracts.md#verification-source-ownership) |
| <a id="artifact-versions-and-consumer-isolation"></a>Artifact versions and consumer isolation | [Source and test contracts](guides/Source_And_Test_Contracts.md#artifact-versions-and-consumer-isolation) |
| <a id="application-sources-and-verification-packages"></a>Application sources and verification packages | [Source and test contracts](guides/Source_And_Test_Contracts.md#application-sources-and-verification-packages) |
| <a id="module-technology-and-boundary-guides"></a>Module technology and boundary guides | [Documentation verification](guides/Documentation_Verification.md#module-technology-and-boundary-guides) |
| <a id="module-diagram-rendering"></a><a id="module-diagrams-and-rendering-review"></a>Module diagrams and rendering review | [Documentation verification](guides/Documentation_Verification.md#module-diagram-rendering) |
| <a id="verification-package-disclosures"></a><a id="collapsed-verification-package-details"></a>Collapsed verification-package details | [Source and test contracts](guides/Source_And_Test_Contracts.md#verification-package-disclosures) |
| <a id="application-validation"></a>Application validation | [Source and test contracts](guides/Source_And_Test_Contracts.md#application-validation) |
| <a id="document-roles"></a>Document roles | [Documentation contracts](guides/Documentation_Contracts.md#document-roles) |
| <a id="documentation-rule-owners"></a>Documentation rule owners | [Documentation verification](guides/Documentation_Verification.md#documentation-rule-owners) |
| <a id="root-project-story"></a>Root project story | [Documentation contracts](guides/Documentation_Contracts.md#root-project-story) |
| <a id="directory-file-budget"></a>Directory file budget | [Documentation verification](guides/Documentation_Verification.md#directory-file-budget) |
