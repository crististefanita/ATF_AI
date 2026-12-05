# Atlas diagram governance

## Overview

This area adapts useful main_mcp diagram contracts into current, independent
maintenance components. It owns bounded layout and measured presentation rules;
the [report contract](../Report_Contract.md) owns the complete reader. It adds no
Maven module or Java runtime feature.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Source["Actual source"] -->|grounds| Meaning["Owned meaning"]
    Archive["Pinned reference rules"] -->|calibrates| Rules["Current component gates"]
    Meaning -->|guides| Rules
    Rules -->|qualifies| Render["Native rendered review"]
    Render -->|informs| Feedback["Observed repair and evidence"]
```

<details>
<summary><strong>Legend: relationships and proof boundary</strong></summary>

- Arrows show review inputs and acceptance gates.
- An archived style rule informs the current contract; it does not certify today's source or replace inspection of the generated document.
- A failed observation stays visible during repair.

</details>

<details>
<summary><strong>References and review scope</strong></summary>

The [knowledge records](../knowledge/atlas-contracts.json) preserve pinned Git
digests and excerpts. The [component cases](diagrams/diagram-layout.test.mjs)
exercise layout, semantic references, source boundaries and measured refusals.
The external native review supplies actual screenshots and transformed pixels.

</details>

## Ownership

| Historical rule | Current responsibility |
|---|---|
| Visual scale and rich-map bands | [Bounded layout and measured rules](diagrams/diagram-layout.mjs); canonical [CSS](../assets/atlas.css) |
| Useful bulleted legend | [Source-specific projection](../../tools/atlas/reader/atlas-reader-graphs.mjs): purpose, contribution to the main map and limit |
| Local node proof and maturity | [Reference contract](../../tools/atlas/calibration/atlas-reference.mjs): actual facets, independent checks and least-established maturity |
| Collapsed supporting subgraphs | [Reader](../../tools/atlas/reader/atlas-reader.mjs): primary open, support closed, two closed disclosures below each graph |
| Negative candidate fixtures | [Component tests](diagrams/diagram-layout.test.mjs) and [native calibration](../../tools/atlas/calibration/atlas-calibration.mjs) |
| Concise source orientation | [Reading component](evidence/reading.mjs) and [independent cases](evidence/reading.test.mjs): short answers, exact shared boundaries and measured width/disclosure |
| Repeated narrative and early review detail | [Reading component](evidence/reading.mjs): exact sentence checks, one closed review group and distinct failure-scope labels |
| Diagram breathing room | [Native rectangle review](diagrams/diagram-layout.mjs): complete source identities and at least six CSS pixels between distinct boxes and labels |
| Independent main-map band and quiet surface | [Reading component](evidence/reading.mjs): actual full-width panel/canvas geometry, brief above, no generic footer or unowned narrative |

The source anchor is `main_mcp` revision
`70a7279c2a9560d39e6bd2554cd2f96a88626692`. The archived visual-scale,
legend-quality and node-maturity rules guide adaptation. Retired skill execution,
MCP services and Allure are outside this module.

## Repair decisions

- No horizontal scrolling: fit actual objects at readable scale. Split a wide
  story into meaningful source-bound subviews or use a substantive prose view.
- Keep all original relationships and cases in the adjacent audit; never invent
  nodes or omit a negative outcome to make the drawing fit.
- Every diagram has two initially closed disclosures: its legend and references
  with original proof and remaining limits. Empty shells do not qualify.
- Measure actual text after SVG transforms, including multiline labels. Small
  font hidden inside a tall text box does not become readable evidence.
- Compare visible reference rows with source-owned cases and original verdicts.
  A passing count does not promote a partial application boundary.

## Verification

`HORIZONTAL_SCROLL`, `DIAGRAM_SCALE` and `DIAGRAM_DISCLOSURES` identify measured
failures. Source projection, graph geometry and original proof have independent
checks. Their diagnostics identify the report owner and a concrete recheck;
passing markup alone never certifies semantic truth.

`DIAGRAM_SPACING` reports the graph, crowded pair and measured clearance. Move
or shorten its source-bound label; keep the relationship and readable type.

`NEGATIVE_SCOPE` preserves the distinction between unknown and partial failure
review. These checks complement visual inspection and source comparison.

`PRIMARY_BAND` identifies a sidebar, a narrowed panel/canvas or displaced brief.
Measure the actual rendered bounds; a wide outer page does not prove a wide map.
`READER_NOISE` removes floating boilerplate and routes limits to owned sections.

`DIAGRAM_WIDTH` checks every supporting canvas against its available panel
width; stretching the surrounding page does not repair a capped diagram.

<details>
<summary><strong>Focused component command</strong></summary>

```powershell
node --test tools/atlas/reader/atlas-reading.test.mjs tools/atlas/calibration/atlas-fit.test.mjs tools/atlas/reader/atlas-reader-graphs.test.mjs tools/atlas/calibration/atlas-calibration.test.mjs tools/atlas/calibration/atlas-trace.test.mjs
```

</details>

`READER_FRAME` checks actual side gutters and the solid background.
`CONFIDENCE_REVIEW` compares source-owned answers and provenance, requiring one
closed review-basis disclosure. Inspect all six sections and every diagram separately.

<a id="verify-the-source-trace"></a>
### Verify the source trace

`BUSINESS_SOURCE_TRACE` compares the decision, concrete declarations, case kinds,
original verdict and remaining limit with source. The [trace component](evidence/trace.mjs)
and [independent cases](evidence/trace.test.mjs) refuse invented methods, comment/string
lookalikes and evidence borrowed from unrelated flows.

<a id="check-labels-and-arrowheads"></a>
### Check labels and arrowheads

`DIAGRAM_LABEL_SURFACE` requires native measurements of the opaque label halo;
retain all relationships and readable type. `CONSTRUCTION_LINK` preserves the
relative link and scope of the separate report derived from original evidence.

`DIAGRAM_LABEL_ROUTE` refuses connectors crossing another relationship label.
Branches use separate ports; a readable halo alone does not establish label
ownership. Preserve all original endpoints and text.

`DIAGRAM_STYLE` inspects each actual shape, neutral fill, line center and painted
arrowhead. [Native style checks](diagrams/diagram-style.mjs) adapt archived principles to
current primitives; a wrapper class is not a visual observation.

<a id="keep-questions-and-construction-proof"></a>
### Keep questions and construction proof

[Source-question checks](evidence/questions.mjs) retain every open question and its
original evidence requirement. A bounded source answer must cite the same
facet's implementation and independent oracle; it cannot promote acceptance.

[Construction rendering checks](evidence/extent.mjs) inspect the derived Extent reader,
complete refusal details and visible original source/reader attribution.
[Component counterexamples](../../tools/atlas/calibration/atlas-question-style.test.mjs) exercise
missing proof, hidden arrows, displaced labels and clipped hints independently.

Question detail headings are derived from actual dispositions. Native facet comparison includes the heading as well as every original question and answer; changing a source limit into an acceptance claim fails the existing scope guards.

<a id="verify-routing-and-diagram-density"></a>
### Verify routing and diagram density

[Connector routing](diagrams/diagram-routing.mjs) rounds actual orthogonal vertices with bounded corners. [Independent cases](diagrams/diagram-routing.test.mjs) cover short and reversed routes, repeated vertices, translation, preserved ports and invalid coordinates. Native spacing and arrow checks remain necessary.

[Compactness checks](diagrams/diagram-density.mjs) inspect actual native canvas/content height, visible node geometry, type and strokes. [Independent components](diagrams/diagram-density.test.mjs) reject blank vertical space, inflated nodes, thick connectors, missing measurements and tiny type. DIAGRAM_DENSITY names the graph and a bounded repair; existing source and clearance guards remain active.
