# Documentation best practices

Explain each arrow as a relationship between its source and target. Observed
data enters validation; the validator owns the comparison and verdict. Check
meaning against the code before styling and rendering.

## The root tells the project story

Explain the purpose, consumer boundary, module roles and execution path before
implementation detail. Keep the technology catalog collapsed. Make verification,
configuration, evidence and the [feedback register](../../../feedback/README.md) easy to find.

| Reader question | Preferred form |
|---|---|
| What does this deliver, and who owns it? | Short purpose and responsibility table |
| How do responsibilities interact? | One compact diagram and immediate closed legend |
| How is the claim verified? | Test selection, observable result and proof limit |
| What changes next? | Visible feedback route and observable closure criteria |

Write each collapsible title as a bold HTML summary and keep the first decision visible.

Use [the visible prose rule](../../Code_And_Documentation_Policy.md#readability-checks-and-their-limits) to find long passages. Choose the form by what the reader needs to do. A heading names a new decision, a list shows independent checks and a table compares equivalent facts.

<a id="diagrams-describe-real-relationships"></a>
## Diagrams describe real relationships

Requirement DOC-GRAPH-001: every flowchart relationship MUST have a meaningful
label. Use a short verb or relation; explain actors, arrow meaning and omitted
detail in the immediately adjacent closed legend. Node position alone is not a contract.

- Start with one question. Keep node names short; move class inventories to an owner table.
- Explain arrows and ownership or limits in at least two concise legend bullets; keep the legend collapsed.
- Use the compact baseline below consistently. Preserve sequence and state semantics.
- Check the actual owner, POM or call path before describing a relationship.
- Inspect the rendered diagram at the declared desktop widths. Source syntax cannot prove readability or business truth.

The action audit illustrates where the observation becomes a verdict.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Action["Action"] -->|returns| Observed
    Observed["Observed"] -->|feeds| Validate
    Validate["Validation"] -->|decides| Verdict["Verdict"]
```

<details>
<summary><strong>Legend — action and verdict</strong></summary>

- The action supplies observed data. Validation compares it with an independent expectation.
- The verdict covers the selected action contract. Product acceptance has its own execution evidence.

</details>

Use the compact baseline shown here: 15 px node labels, 14 px edge labels, linear routes and 24 px node spacing. Verify the effective size, clipping and contrast in the rendered view.

Use the [strategy](../../../testing/Testing.md) for proof boundaries, the [cookbook](../../../testing/execution/Testing_Commands.md) for commands and [test design](Test_Design_Best_Practices.md) for layers and oracles. Review Living Markdown and HTML together against the current implementation, including its twelve principles and cleanup limit.

<a id="eight-direct-files-per-documentation-or-test-directory"></a>
## Directory budgets for documentation and tests

GOV-DIR-001 limits each group under project or module docs/ to eight immediate authored entries. Count the README.md index and each immediate child group once. Every authored group needs its own index.

Other maintained Markdown or test directories retain the eight-file limit, including helpers, fixtures, resources and script tests.

| Boundary | Qualification |
|---|---|
| All directories containing maintained Markdown | Includes root/module/package READMEs and feedback |
| Every module's src/test tree | Includes Java packages, helpers, suites and resources |
| Directories containing Node component tests | Includes structurally relocated Atlas tools |
| Generated output and retained current reports | Excluded by the existing authored-source inventory |

Group by responsibility. Update packages, imports, suites, links and the reviewed method inventory together.
A local fixture can retire through explicit review when the published producer test covers the same oracle and local acceptance covers the integration.

The portable Java type-count review remains a separate advisory analysis.

## Enforcement and review

| Contract | Executable control | Still reviewed by a person |
|---|---|---|
| Visible feedback entry | DocumentationRootGovernanceTest | Complete, concise project story |
| File budget | DirectoryLayoutGovernanceTest | Responsibility of each group |
| Edge labels and compact baseline | DiagramStyleRulesTest | Truth, geometry and visual balance |
| Legends, prose, tables and commands | DocumentationReadabilityRulesTest | Information value and translation meaning |

Controls retain independent negative inputs and real repairs. Hints name the
owner and recheck. ATF_AI owns its TestNG and module contracts.

Edge text stays above the measured 13px floor. The 18px upward offset separates
text from the arrow; rendering still verifies fit and clipping.

<a id="fragment-truth"></a>
## Fragment truth

A local fragment must identify a real supported target, rather than a matching
word inside a comment or literal example. The anchor evaluator supports ATX
headings and explicit anchor/heading IDs; it is a bounded repository parser.

| Context | Target behavior | Existing proof |
|---|---|---|
| Real heading or explicit target | Retain the target and heading suffix | Duplicate and encoded-path controls |
| HTML comment or fenced example | Create no target | Comment/fence interaction controls |
| Inline code or escaped tag | Create no explicit HTML target | Literal rejection and real-target repair |

The [source contract](../../../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationStructureGovernanceTest.java)
checks the exact anchor set, unresolved route and actual repair. Comments cannot
consume heading suffixes or change the next call's parser state.
Code-span offsets and the public Markdown facade retain their existing contract.

Review rendered meaning separately when introducing another Markdown construct.
Do not copy a foreign parser or enlarge its accepted syntax without a local
counterexample and a supported-target decision.
