# Documentation contracts

Choose a form that exposes the reader’s decision. Keep claims, commands and evidence with their owners.

[Policy overview](../Code_And_Documentation_Policy.md)

<a id="documentation-and-evidence"></a>
## Documentation and evidence

| Document | Keep here | Link to |
|---|---|---|
| Owner guide | Current contract and how to verify it | Source, POM or resource |
| Feedback | Reproducible open gap, owner and closure criterion | [Active register](../../feedback/README.md) |
| Evidence | Original observations, selection and source identity | [Artifact contract](../../../artifacts/README.md) |

Package guides explain local responsibilities. Root and module READMEs orient the reader. Route each fact to its canonical owner.

Authored README files and templates remain source even inside artifacts. Only declared report and Atlas run subtrees are data. Exclusion rules keep owned source and resources visible. Maintenance CLI checks run separately from the Java suite.

<a id="reader-orientation-and-diagrams"></a>
### Reader orientation and diagrams

Start each guide with the outcome, its owner and the reader's next decision. Show how to verify the result and where to go for detail.

| Reader needs | Keep visible | Route further detail to |
|---|---|---|
| Understand the framework | Purpose, composition and API/UI execution | [Architecture](../../architecture/Architecture.md) |
| Choose a module | One responsibility and link per module | Public boundary and examples in the module README |
| Review a claim | Observable proof and its scope | [Testing strategy](../../testing/Testing.md) |
| Find another edition | The same project reading order | [Edition guide](../Readme_Editions.md) |

- **Edition routes** — Keep translated branch names and URLs in the edition guide, including routes in comments and encoded examples.

- **DOC-ROOT-OVERVIEW-001** — After an 8–60-word purpose and ownership lead, keep At a glance (Pe scurt in Romanian) as the first visible H2. Retain the `at-a-glance` anchor and one visible two-column map linking all seven Maven module owners and roles. Comments, examples and collapsed copies cannot supply this map.
- **DOC-TECHNOLOGY-001** — Follow the map in the same section with one closed three-column technology table. Use the bold summary “Technology stack — runtime, reporting and verification” or its Romanian equivalent. Name each technology's real role and owner. Mark optional reporting, test-only mocks and `provided` compiler support.
- **Source of the catalog** — Check active direct Maven declarations. Keep exact versions in their build owners. Node.js verifies documentation rendering and runs Atlas maintenance tools outside the Java runtime.
- **Next in the root story** — Put the dependency map under [The design in one view](../../../README.md#the-design-in-one-view) and the API/UI map under [How a check runs](../../../README.md#how-a-check-runs). Explain contracts, providers, reporting and verification once. Put compilable Playwright and Selenium consumer examples in the respective adapter guides beside their configuration.

| Rule | What to keep | Review against |
|---|---|---|
| `DOC-PRESENT-001` | One question per map. Name real roles and label relationships. | Source, POM or call path |
| `DOC-PRESENT-002` | One descriptive, closed legend directly below each Mermaid block. | The arrows and owners shown |
| `DOC-PRESENT-003` | At least two direct legend bullets of 3–45 visible words each. | Arrow meaning, responsibility and limits |
| `DOC-POLICY-FLOW` | Visible policy maps in their own sections, each with a separate closed source-reference block. | Decision and return to owner, or the portable review boundary |
| `DOC-DIAGRAM-REFERENCES` | One closed reference panel directly after the legend in each declared section. | Live source and proof links |
| `DOC-GUIDE-LEGEND-BRIEF` | Use 2–4 direct bullets of 3–25 visible words in strategy, architecture and policy guides. | Arrow meaning, owner and proof limit |
| `DOC-GUIDE-DISCLOSURE` | Keep main sections visible. Collapse each legend and recipe separately. | Default reading order |
| `DOC-GUIDE-RECIPE` | Close shell recipes in the execution and topical guides. Keep prerequisites and proof outside. | Maven, Node and PowerShell setup |
| `DOC-TABLE-001` | Normative prose cells stay within 140 visible characters and 22 words. | Column balance and wrapping at 900 and 1440 CSS px |
| `DOC-TABLE-FIT` | Limit each unbroken visible run to 42 characters in maintained tables. | Use short link labels and check the rendered columns |
| `DOC-REVIEW-001` | Exactly one H1, no skipped heading levels downward, and a language on each fence. | Heading hierarchy and runnable examples |

- **Flow direction** — Keep maintained flowcharts and explicit subgraph directions compact and `LR`. Sequence, state and class diagrams keep their semantic direction. Any proposed vertical flow requires a reviewed requirement with an owner, rationale and acceptance criterion.
- **Live examples** — See the [root overview](../../../README.md#at-a-glance) and [technology catalog](../../../README.md#technology-stack).
- **Visible context** — State the diagram's purpose and prerequisites before it. Shorten labels or split the question when the figure needs more space.
- **Legends** — Indent wrapped lines only. Nested lists, token lists, prose paragraphs and bullets hidden in comments or fences do not count. Keep the Living HTML companion's legends closed and bulleted too.
- **Reference panels** — `DiagramSupportRules` verifies the paired legend and references. Keep the two blocks adjacent and link actual owners outside code examples.
- **Tables** — Compare parallel facts. Separate different questions and move longer explanations to prose or an owner guide. Preserve distinct fields such as Priority and Quality. Keep legitimately wide reference tables locally scrollable. Historical feedback tables preserve their captured form.
- **Markup** — Use semantic Markdown and one bold summary at the start of each disclosure. Fonts and CSS belong to the renderer. Use `text` for literal output. Preserve the executable meanings of `java compile` and `properties defaults`. Comments and fenced examples are data. Drafting tokens in prose and diagram labels are findings.
- **Render and read** — At both widths inspect clipping, wrapping, proportion and legend placement. Review arrow meaning against live source in both languages. Short package guides can use a list or table. Preserve a correct flow's geometry when its direction explains the relationship.
- **Living controls** — Review LD-02/LD-03/LD-04 against UIActions interaction ownership, provider-specific waits and WaitUtils verdict limits. Counterexamples swap those roles. Confirm conditions and negations as well as owner names.

<details>
<summary><strong>Canonical wording for the edition route</strong></summary>

`DOC-ROOT-FOCUS-001: The root README routes project decisions to owner guides; keep translated branch names and URLs in the edition guide, including references in comments and encoded examples.`

</details>

Use a short policy landing page with direct links to the source, writing and verification guides. Preserve published section anchors.

<a id="apply-the-documentation-review-in-practice"></a>
### Apply the documentation review in practice

| Changed claim | Inspect its real source | Required review and evidence |
|---|---|---|
| A browser or reporting option | Typed option owner and `framework.properties` | Separate source defaults from caller overrides; recheck the documented command |
| A dependency arrow | Owning POMs and public boundary | Explain whether the arrow means dependency, invocation or evidence; render the changed graph |
| A failed validation | Existing assertion and original XML/HTML | Preserve expected/actual, actual outcome, owner and repair hint; a hint is not the observed cause |
| A translated README | Canonical English paragraph, table, code and diagram | Preserve technical literals and quantities; review negations, conditions, scope and proof limits in Romanian |
| A historical success or score | Original source checkpoint and receipt | Retain its date and selection; link current usage to its canonical owner |

Use the actual `ui.engine` option as an example: its name remains identical in
both README editions, while its explanatory sentence is translated. A changed
default must be reconciled with the typed/source owner; a JVM override does not
prove that the packaged default changed. An `EXECUTED` Atlas oracle must cite
its actual source fragments and executed subjects; a matching label is not an
independent assertion witness.

Review from the source outward: claim, implementation/POM, owner guide, protected
counterexample, actual verification, then feedback closure. Run the smallest
relevant owned selection first. Preserve a failed fixture, fix the identified
defect and recheck; do not loosen a rule simply to obtain a green report.

<a id="portable-paths-and-executable-facts"></a>
### Portable paths and executable facts

- **Portable paths** — Tracked project paths and links are relative to their owning document or the
reactor root. External locations use an explicit caller-supplied override or a
declared placeholder such as `${ATF_WORK_ROOT}/runs/...`, as defined in
[Development](../../testing/execution/Development.md#working-roles). Do not publish a workstation drive,
network share, local-file URI or fixed named account root in source, configuration
or documentation. Dynamic home-directory inputs and explicit runtime inputs may
resolve to absolute paths on the caller's machine; derive those values from the
current reactor root or a named override before passing them to forked processes.

- **Claims with a live source** — Documented coordinates, paths, commands, profiles, defaults and public entry
points must agree with the POM, resources and sources they describe. Maintain
English prose and diagrams whose arrows explain actual responsibilities.
Literal examples are examples, not evidence that a behavior exists.

- **Runnable example types** — Executable Maven examples use selections that resolve against their actual
POM/reactor. Configuration blocks explicitly marked `properties defaults`
describe checked source defaults; override examples do not claim to be defaults.
Complete public consumer examples marked `java compile` in the browser adapter
READMEs compile against the current public API with Java 11 and annotation
processing disabled. The root README routes readers to those provider examples;
ordinary partial/literal examples are not executed as tests.

<a id="contracts-gaps-and-execution-evidence"></a>
### Contracts, gaps and execution evidence

Use the original capture when it supports the claim at the current review scope. Retain the source checkpoint and exact run selection.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Checkpoint["Revision"] -->|binds| Capture["Run evidence"]
    Capture -->|supports| Scope{"Same scope?"}
    Scope -->|yes| Retain["Retain proof"]
    Scope -->|no| Gap["Active gap"]
```

<details>
<summary><strong>Legend — when evidence applies</strong></summary>

- Match the source revision, exact selection and original outcome to the claim.
- A matching observation keeps its scope. An unmet criterion stays in active feedback.

</details>

<details>
<summary><strong>References — evidence owners</strong></summary>

- [Review evidence](../../quality/Review_Evidence.md)
- [Testing strategy](../../testing/Testing.md)
- [Feedback lifecycle](../../feedback/README.md#recording-and-closing-feedback)

</details>

| Decision | Keep with the owner |
|---|---|
| Close feedback | Reproducer, responsible owner, expected result and observable proof |
| Publish an enduring rule | Reusable behavior in its guide, linked to the closure record |
| Preserve a run | Actual scope and checkpoint, including failures that explain a later limit |
| Assess quality | Criterion, affected scope and source. Apply priority and quality separately using the [rubric](../../feedback/README.md). |

A source move, successful copy, compilation or local suite establishes only its own scope. Controlled application acceptance needs its own observation. A passing count alone establishes neither coverage nor area quality. Keep review scores and dated receipts with evidence.

<a id="reader-oriented-guides"></a>
## Reader-oriented guides

Requirement DOC-READ-001: keep the reader's decision visible before implementation
or execution detail. The canonical strategy lives at docs/testing/Testing.md; it MUST remain
the only strategy owner, without a duplicate at docs/Testing.md. The testing directory
groups strategy, recipes and test design. Testing.md owns proof selection and evidence limits; the linked
[command cookbook](../../testing/execution/Testing_Commands.md) owns reproducible recipes.

Requirement DOC-STRATEGY-001: Testing.md uses compact `flowchart LR` diagrams
for its execution paths and review sequence. Keep one question per diagram and
an adjacent legend explaining branches, arrow meaning and omitted responsibilities.
This explicit strategy requirement does not change approved diagrams in other
owners; a grouped architecture map can have a different semantic direction.

<a id="compare-the-three-test-paths"></a>
### Compare the three test paths

Requirement DOC-STRATEGY-002: under the stable test-design-contracts anchor,
compare API, Playwright and Selenium exactly once in a four-column table: lane,
linked design owner, observable oracle and proof limit. Lane identifiers remain
identical in both editions. Keep this comparison outside details. The guard checks this supported table shape and
presence of ownership/observation/limit fields; it cannot certify their meaning.
Review every claim against the executor, providers, selected suites and assertions.

Keep version matrices, cache resolution and configuration precedence in the
command cookbook. The strategy explains why a selection supplies a particular
proof and links to those operations. The readability component cases reject
vertical flows, missing or duplicate lanes and incomplete comparison rows,
then exercise the actual repair with owned diagnostics.

Requirement DOC-STRATEGY-003: executable Maven recipes belong in Testing_Commands.md,
including recipes inside closed details. Strategy scope checks ignore literal
examples and comments; negative cases reject the recipe and verify its removal.

| Reader task | Preferred structure | What must remain explicit |
|---|---|---|
| Choose between selections or options | Comparison table | Preconditions and the proof each choice supplies |
| Follow ordered work or lifecycle | Numbered steps or a diagram | Direction, actors, branches and an adjacent legend |
| Inspect parallel checks or constraints | Bullets | Independent conditions without hiding exceptions |
| Copy execution commands | Closed details with a descriptive summary | Purpose, prerequisites and expected evidence |
| Understand one reason or consequence | Short connected prose | Conditions, negations and limits |

Canonical retrieval excerpts remain quoted English policy literals in both editions;
translate their surrounding explanation. These are choices based on content,
not diagram/table/bullet quotas. A diagram
explains real relationships; its legend states arrow meaning, ownership and
omissions. Do not hide a prerequisite in a disclosure merely to shorten a page.

<a id="readability-checks-and-their-limits"></a>
### Readability checks and their limits

The source guard measures logical prose blocks across physical wraps. README
orientation and Testing.md permit at most 3 sentences and 100 visible words per
paragraph. Detailed operational references use the 100-word paragraph bound;
all inspected prose uses a 45-word sentence bound. These are review triggers,
not readability scores or proof that shorter text is correct.

**DOC-PROSE-RUN** — Keep visible prose runs within 180 words. Blank lines and invisible anchors do not break a run. Make the next decision findable with a purposeful subheading, list, comparison table or labelled diagram. Use closed details for secondary rationale and keep prerequisites and proof limits visible.

Lists, tables, literal code and disclosure content have distinct reading roles.
Historical issue prose retains its evidence form; feedback/README remains an
operational guide. Their source facts, links, code and translation remain
subject to the other guards. Review prose inside disclosures manually as part
of the complete document review.

<a id="execution-recipes-and-retained-scope"></a>
### Execution recipes and retained scope

Requirement DOC-RUN-001: runnable Maven shell fences in maintained documentation
MUST sit inside balanced details without any open attribute. Give the summary
the actual selection or purpose. Keep strategy and proof limits visible; inline
diagnostic rechecks remain directly readable. Literal text/code fixtures are
not runnable shell recipes. The guard inspects real tags outside fences/comments
and recognizes Maven/wrapper invocations, not a keyword in prose.

Feedback reconciliation follows the [lifecycle owner](../../feedback/README.md#recording-and-closing-feedback): an empty active register needs an explicit declaration, while
closed, external and withdrawn scope retain their actual proof boundaries. A fenced example cannot declare the backlog empty.

<a id="inventory-and-reader-boundaries"></a>
### Inventory and reader boundaries

Source inventories prune excluded generated directories before inspecting descendants. The same ownership policy must retain output-like names under owned source/resource
roots. Resolve the canonical root once per scan, preserve its escape boundary and qualify relative, spaced and Unicode roots. Directory observations test traversal scope
without scheduler-dependent timing thresholds.

The current Atlas reader follows the [audience boundary](../../../atf-atlas/Report_Contract.md#reader-and-audit-responsibilities):
numbered business explanations, cases and limits in HTML; technical construction
inputs in the adjacent audit. [Reader controls](../../../tools/atlas/reader/atlas-reader.test.mjs)
complement source verification without automatically certifying prose meaning.

<a id="document-roles"></a>
## Document roles

- Guides explain only ATF_AI's current purpose, architecture and contracts.
- Feedback retains reproducible gaps, owners and closure criteria.
- Artifacts preserve comparisons, scores and completed reviews with their original identity.
- Edition-maintenance rules are maintainer detail; they do not dominate the project story.

DOC-ROLE-001 rejects foreign-framework comparisons in current guides and completed
reviews in pending issue files. DOC-REVIEW-ARCHIVE verifies the manifest and
captured bytes; it does not certify historical assertions.

<a id="root-project-story"></a>
## Root project story

Requirement DOC-ROOT-001: the root README MUST connect purpose, module roles,
execution, configuration, verification and evidence, with a visible direct
[feedback route](../../feedback/README.md). Detailed commands remain collapsed;
the [documentation standard](practices/Documentation_Best_Practices.md) owns presentation.
