# Documentation contracts and semantic translation review

Historical scope: F-011 was open in this captured review. Its later owned
component correction and current acceptance are recorded in [F-011](../atlas/Behavior_And_Negative_Cases.md#f-011);
this does not rerun or relabel the older product/Atlas evidence.

Baseline: English `fd5cf47f403bd01d00dbb1a40f17d9a37496e843` and Romanian
`b62d4e9dd3690b25f7ea9de16b84867cb88c561d`. The read-only J0 reference is
`96f50e5f277771ca9dfac3b7c959b47188afd0b0`, including its two observed local
feedback changes. No J0 source, pending work or test result is changed by this
review. Scope: existing governance/component tests, maintained documentation
and the same 21 README paths; no runtime feature or product journey.

<a id="d-009"></a>
## D-009: Protect complete documentation and faithful README editions

- Owner: existing documentation rules, failure diagnostics and README edition
  policy; each factual claim keeps its implementation/POM owner.
- Priority: 85, from impact/risk/urgency 90/80/80.
- Baseline quality: 78, from correctness/verification/clarity 85/65/80.
- Baseline observation: all 47 maintained Markdown files already have typed
  fences, valid heading progression and no prohibited presentation tags, but
  the guard enforces some structural rules only for READMEs. A compliant
  document inventory does not prove the guard rejects a future regression.
- Baseline counterexamples: changing inline `ui.engine` to `unknown.engine`,
  or changing a numeric table row from release 1.0.0 / 16 cases to 9.0.0 / 99
  cases, produces no finding from the accepted pre-review parity checker.
  Shapes and links match while the technical meaning changes.
- Semantic review: all 21 paired READMEs and their 20 ordinary code blocks are
  reviewed. The existing pairs retain their technical inline payloads, paths,
  diagrams and examples. Several Romanian feedback qualifiers nevertheless
  lose meaning: scoped catalog success, dirty source state, wildcard controls,
  optional retrieval receipts and the exact source commit need precise wording.
- Other observed defects: one emitted Node repair-owner fragment does not
  resolve; the Atlas subject example omits a required source-reference index;
  some historical observations use current tense; the living teardown diagram
  omits the known F-011 failure-path qualification.
- Expected: apply supported structure/editorial checks to every maintained
  Markdown document, protect inline code and numeric table facts, retain
  real diagnostic owners/rechecks and exact negative controls, and perform
  explicit semantic review of every Romanian README. Positive fixtures must
  accept literal examples, valid hierarchy returns and equivalent code spans.
- Selective J0 adoption: typed fences, title/hierarchy, disclosure structure,
  bounded editorial markers and claim-to-source review. Retain AI's existing
  factual checks, Java 11 examples, paired living source binding and exact
  diagnostic identity. J0-specific catalogs, style budgets, collapsed legends
  and a blanket diagram direction are not copied.
- State: VERIFIED for the documentation/governance and semantic README review
  scope below. This does not certify every possible translation or diagram.
- Delivered quality: 94, from correctness/verification/clarity 94/94/94. The
  priority and baseline assessment above retain their original scope.

## Acceptance and proof boundaries

1. Exercise meaningful negative mutations and demonstrate actual repairs for
   the new documentation and protected-fact boundaries. Preserve the original
   baseline counterexamples and any unsuccessful verification attempt.
2. Validate all maintained Markdown and the essential Living HTML/Markdown
   pair, including source digest, actual owner links and declared limitations.
3. Review all 21 README pairs for complete meaning. Preserve paths, incoming
   English anchors, inline/fenced code, numeric table facts and diagram topology;
   translate explanatory labels and readable prose completely.
4. Resolve actual emitted hint routes and execute their maintained recheck in
   component scope. A source string containing a rule name is not an oracle.
5. Render changed diagrams and inspect their visible labels, arrows and layout.
   Structural validation does not certify visual quality or semantic parity.
6. Preserve code, test inventory and non-README identity across the editions,
   except the one declared edition property. Run checks in isolated snapshots
   under the external work root and synchronize verified commits.

The external review root is
`${ATF_WORK_ROOT}/reviews/20261125-documentation-deep-review`. Its baseline
counterexamples, per-document review scope, source snapshots, selected commands
and actual native results have distinct roles. Current generated E2E/Atlas
readers retain their captured revisions and original bytes; this document
does not relabel them as executions of later documentation changes.

F-011 is verified in its linked component record; G-014 remains an external captured observation. The LD-11 application-data cleanup
obligation remains PARTIAL. The review adds no E2E flow improvement to feedback.

## Verified review and execution

The maintained source inventory now contains 48 Markdown documents, including
this feedback record, and the paired Living HTML. All 21 Romanian READMEs were
read against their English owners; 113 heading positions, all 20 ordinary code
blocks, technical inline payloads, links, quantities and Mermaid topology are
retained. Four Romanian README owners received scoped semantic/clarity repairs;
the new governance section is translated completely. Other documents retain
the same English source in both editions.

| Verification | Captured source | Actual result | External record |
|---|---|---|---|
| Complete documentation, architecture and source-language governance owners | English `f51cceaefa898f6683775d6cce26b16699e24834` | 250/250 PASS, zero errors/failures/skips | modules-documentation-review-main-governance-01 |
| Same owners with the explicit English peer | Romanian `76331087fcf4b37bdde3809ea0a889cd66abc14e` | 250/250 PASS, zero errors/failures/skips | modules-documentation-review-ro-governance-01 |
| All maintained Node component/governance tools | English `f51cceaefa898f6683775d6cce26b16699e24834` | 182/182 PASS, zero cancelled/skipped/TODO cases | node-01 |
| Focused new counterexamples, real repairs and diagnostic owners | Reviewed governance source, preserved file hashes before the checkpoint | 20 direct component invocations PASS | focused-01 |
| Native desktop rendering | Preserved EN/RO governance source and updated Living HTML | 6 records, 10 SVG observations, 12 screenshots; no page/console/request/overflow findings | docsDiagram01 |

The Java selection runs the existing DocumentationGovernanceTest,
FrameworkArchitectureGovernanceTest and JavaSourceScannerTest with the other
materialized edition explicitly supplied. Its 250 cases are governance results,
not a rerun of every framework regression or the retained product E2Es. Native
XML, source manifests, resolved arguments, logs and process exits are under
`${ATF_WORK_ROOT}/runs`; Node and visual evidence use the review root above.

The existing source guards now protect all maintained Markdown structure and
known editorial markers. Independent negative cases reject technical-literal
and numeric-table drift, then an actual correction clears the finding. Literal
examples, heading returns, prose reflow and equivalent code-span delimiters
remain valid. Failure messages retain evidence, meaning, repair hint, owner and
recheck; the new component control resolves and executes an actual emitted Node
repair command against synthetic inputs.

The visual review used native desktop widths of 1440 and 900, with locally
captured Mermaid/Markdown assets and unchanged inputs. It covers the changed
governance diagrams and Living F-011 section. It is not an all-document visual,
accessibility or universal diagram-collision certificate. Source-based and
human semantic review retain their distinct proof boundaries.

No production Java, POM, runtime resource, product test method or browser journey
was changed. Existing generated readers and their failed observations remain
at their original captured revisions. The closing documentation/edition check
and final branch identities are preserved separately after this record is
reconciled; copying or synchronizing source does not execute its tests again.

<a id="d-036"></a>
## D-036: Concise project identity and source-backed technology orientation

Status: VERIFIED within source facts, editorial rules and paired documentation scope. Owner: root documentation and documentation governance.
Priority 83 (impact 86 / exposure 82 / urgency 77).
Baseline quality 91 (correctness 93 / verification 88 / clarity 91).

- Explain what the framework does and how REST Assured, browser providers, TestNG, optional Extent and governance fit together in a concise introduction.
- Place one three-column technology table in a closed disclosure after the introduction. Keep roles and module routes readable; leave exact library versions in their actual Maven owners.
- Distinguish optional reporting, test-only mocks and provided compiler support. Verify active dependency declarations, source scopes and real documentation routes with constructive negative/repair controls.
- Preserve the two architecture diagrams, existing test inventory and EN/RO meaning/structure. Keep runtime code, E2E and Atlas generation unchanged.

Evidence: ${ATF_WORK_ROOT}/reviews/readme-technology-20261128.
Closure requires source-bound technology facts, real rejection/repair controls, paired documentation checks and clean synchronized branches.

Delivered quality 97 (correctness 98 / verification 97 / clarity 96).
The introduction explains API/UI automation and the actual execution stack in
three sentences. One closed three-column table maps twelve selected technologies
to roles, source owners and scope; exact versions remain in the POMs. Repeated
orientation prose is removed, and observation remains distinct from acceptance.

DOC-TECHNOLOGY-STACK checks real rows, source routes and active direct dependency
scopes. Controls reject an absent/fenced/commented overview, premature or open
placement, malformed separation, missing/duplicate rows, wrong owners, retired
reporting, required Extent and incorrect mock/compiler scopes. A managed-only or
inactive-profile declaration cannot satisfy an active dependency. Real repairs
clear findings and retain owned hints. Existing source diagrams stay unchanged.

The original one-case negative run fails with a no-op rule. The first repaired
selection exposes preserved Markdown cell padding; normalization fixes the parser
without relaxing the facts. The first paired 340-case runs catch a localized test
literal; deriving the label from document data repairs it without a language
exception. Both final governance selections pass 340 cases,
without failures, errors or skips. The 585-method/113-owner inventory, runtime
code, POMs and Atlas remain unchanged; all 55 document pairs retain their routes.

Structural/source checks complement human review of roles and translated meaning.
They are not an exhaustive dependency catalogue or a visual certificate for every
Markdown renderer. Final feedback/edition checks and synchronized branch identities
are captured separately in the external dossier.

<a id="d-037"></a>
## D-037: Module roles and complete direct-dependency scope

Status: VERIFIED within source-backed documentation and governance scope. Owner: module documentation and documentation governance.
Priority 81 (impact 84 / exposure 81 / urgency 74).
Baseline quality 90 (correctness 89 / verification 88 / clarity 93).

- Keep each module purpose concise, with an open responsibility diagram and a closed legend.
- Document all active direct dependencies in a closed three-column technology table; distinguish runtime, compiler and private verification scopes.
- Check declarations against the owning POM, preserve source examples and correct stale aggregate-report ownership.
- Retain EN/RO meaning, source routes and the existing test inventory; qualify both editions without new E2E or emulators.

Evidence: ${ATF_WORK_ROOT}/reviews/module-readmes-20261129.
Closure requires real negative/repair controls, native paired test results and synchronized main/main_RO.

Delivered quality 97 (correctness 98 / verification 98 / clarity 95).

The seven module guides explain purpose and all 45 direct declarations in the
default module POM configuration. Three-column tables distinguish compile,
runtime, provided and test, including the private Core classifier. Core has its
own composition diagram; legends, complete browser examples and commands stay
collapsed. Three package guides clarify Core listener ownership, step contracts
and aggregate publication.

DOC-MODULE-TECHNOLOGY rejects table and source drift through 90 negative controls
in the existing test. A disabled rule produces the expected native failure; the
repaired rule passes. An initial invocation with an incorrectly split PowerShell
argument stops before tests and is preserved separately. Both complete governance
selections pass 340 cases without failures, errors or skips.

The 585-method/113-owner inventory, execution runtime, POMs and Atlas remain
unchanged. All 55 document pairs retain code, structure and technical routes.
The final feedback/edition verification is captured separately after this closure.
These results do not rerun the entire runtime or product journeys.

<details>
<summary>Focused documentation comparison — ATF_AI / ATF-J0 / ATF-J1</summary>

Scores of 1–100 are review judgments over selected source, not coverage
percentages or whole-project runtime verdicts. J0 and J1 have recorded working
changes; the files read are retained in the external dossier. Their tests were
not run in this review.

| Axis | ATF_AI | ATF-J0 | ATF-J1 |
|---|---:|---:|---:|
| Root README orientation | 97 | 94 | 96 |
| Root technology overview | 98 | 95 | 94 |
| Module purpose and ownership | 97 | 94 | 96 |
| Module technology and scope traceability | 98 | 90 | 91 |
| Reusable consumer guidance | 96 | 95 | 94 |
| Diagram meaning and legends | 94 | 91 | 94 |
| Concision and progressive detail | 96 | 90 | 93 |
| Executable documentation governance | 97 | 95 | 96 |

Automatic controls complement human review of role and diagram meaning; they do
not certify every sentence or rendering in every Markdown reader. The diagram
score retains that explicit limit. The root README and its technology overview
were rechecked; their content remains stable.

</details>

<a id="d-038"></a>
## D-038: Compact diagrams and browser-reviewed readability

Status: VERIFIED within documentation source and rendered-review scope. Owner: module guides and presentation governance.
Priority 79 (impact 82 / exposure 79 / urgency 72).
Baseline quality 93 (correctness 96 / verification 87 / clarity 95).

- Inspect every module README in real Chromium at desktop widths 1440 and 1000, with details closed and expanded.
- Correct Core arrow meaning and show the module map before detailed explanations; retain source ownership and proof limits.
- Shorten diagrams without losing decisions or negative cases; govern map size and labels with concrete repair hints.
- Compare EN/RO and check rendered geometry, tables and existing examples. No Atlas changes, new E2E or emulators.

Evidence: ${ATF_WORK_ROOT}/reviews/module-readability-20261129.
Closure requires reviewed captures, real negative/repair controls and native results for both editions.

Delivered quality 97 (correctness 98 / verification 98 / clarity 95).

All seven modules show the open map under Overview, with 4–8 responsibilities
and short labels. Core separates contract use from lifecycle and retains the
original cause on the failed-acquisition branch. Adapter maps explain detailed
selection in the legend; API polling retains five nodes, matching, budget expiry
and capped sleep.

All 28 module/edition/width combinations are measured in real Chromium at
1000 and 1440. All nine diagrams were visually inspected in both languages.
The minimum effective label is approximately 13.6 px, versus an initial 10.6 px;
the page and expanded tables remain inside their available width.

One Core route crossed the adapter region while passing numerical measurements;
visual inspection corrected node ordering without changing relationships. Four
Core views were re-rendered; the other 24 are reused only after exact source and
HTML identity checks. Original captures remain preserved.

Governance adds 12 source controls inside the existing test and a reusable
component with 29 tests. It rejects missing views, labels inconsistent with source,
small text, clipping and invalid geometry. An initially over-strict check rejected
the legitimate -1 px delta caused by collapsed borders; the component now tests
that real measurement separately from positive overflow. Failed observations and
the repair remain distinct.

The initial extended selection passes 340 cases per edition; the repaired
component passes 29 per edition. After this feedback closure, the extended gate
is rerun against final source. All 55 pairs, 585 Java methods and 113 executable
owners remain aligned. Execution runtime, POMs and Atlas are unchanged.

<details>
<summary>Documentation reassessment — scores of 1–100</summary>

Scores are review judgments, not coverage percentages. Comparative J0/J1 scores
in D-037 remain bound to the previously captured sources; they are not new
runtime verdicts.

| Axis | Before | Now |
|---|---:|---:|
| Root README orientation | 97 | 97 |
| Root technology overview | 98 | 98 |
| Module purpose and ownership | 97 | 97 |
| Module technology and scope traceability | 98 | 98 |
| Reusable consumer guidance | 96 | 96 |
| Diagram meaning and legends | 94 | 97 |
| Concision and progressive detail | 96 | 97 |
| Executable documentation governance | 97 | 98 |

Source budgets and geometry do not certify meaning or every renderer, font,
screen or accessibility requirement. Human review remains part of acceptance.

</details>

<a id="d-039"></a>
## D-039: Capture identity and concise module guidance

Status: VERIFIED within documentation and capture-identity scope. Owner: rendering governance and module guides.
Priority 85 (impact 88 / exposure 85 / urgency 78).
Baseline quality 93 (correctness 91 / verification 93 / clarity 95).

- The reproduced negative case shows the old checker accepts unchanged measurements after a relationship changes when labels stay identical. Earlier evidence with an explicit identity ledger remains bound to its revisions; the reusable component needs stronger checks.
- Bind measurements to Markdown/HTML bytes, the source actually loaded into the DOM and the renderer used. Reject historical formats without fresh evidence.
- Include observed values and the cell/label position in diagnostics. Check CLI errors, real repairs and preservation of original observations.
- Collapse repeated verification-package explanations while preserving anchors and ownership; inspect paired rendering and clear temporary outputs.

Evidence: ${ATF_WORK_ROOT}/reviews/module-render-contract-20261129.
No Atlas/runtime changes, new E2E or emulators.

Delivered quality 97 (correctness 98 / verification 98 / clarity 95).

The six library/governance guides collapse repeated verification-package notes,
retaining stable anchors and private boundaries. The application API/UI package
map and verification decisions stay visible. Six source controls reject missing,
duplicate, exposed and example-only substitutes for the real disclosure.

The component requires schema 2 and compares manifest, renderer, Markdown/HTML
and loaded DOM source identity. The real negative case changes a relationship
while retaining its labels: the old checker accepted stale measurements; the
current checker rejects them. A historical format is refused without altering
its bytes; historical evidence is not relabelled as current acceptance.

Diagnostics name the view, diagram, label/cell and measured values. The CLI
rejects malformed JSON, changed source/assets, unsafe names, ambiguous arguments
and overwriting results. All 49 component cases pass in both editions, including
real repairs and preservation of an existing result.

Fresh Chromium captures cover 28 paired views at 1000 and 1440. Input and loaded
source identities are recorded before measurement; the minimum label remains
approximately 13.6 px, without clipping or page/table overflow. Focused governance
passes 68 cases; the extended selection passes 340 per edition. After this
closure, feedback, presentation and edition checks run against final source.

All 55 pairs, 585 Java methods and 113 executable owners remain aligned. Runtime,
POMs and Atlas are unchanged. Cleanup retains original evidence and removes only
owned temporary classes and directories; compacted history, main_mcp and other
projects remain protected.

<details>
<summary>Scores of 1–100 and evidence boundary</summary>

| Axis | Before | Now |
|---|---:|---:|
| Module purpose and ownership | 97 | 97 |
| Module technology traceability | 98 | 98 |
| Diagrams and legends | 97 | 97 |
| Concision and progressive detail | 97 | 98 |
| Reusable capture identity checks | 93 | 98 |
| Actionable rendering diagnostics | 94 | 98 |
| Paired documentation correspondence | 98 | 98 |
| Root README orientation | 97 | 97 |

Scores are review judgments over this component and documentation, not coverage
percentages. Declared identity and geometry do not authenticate a hostile producer
or certify every renderer, screen or relationship meaning. Visual/source review
remains required.

</details>

<a id="d-043"></a>
## D-043: Extent readers and evidence navigation

Status: VERIFIED within guide, visual-review and existing-publication scope.
Owner: report guide and Reporting module.
Priority 75 (impact 80 / exposure 75 / urgency 60).
Baseline quality 84 (correctness 90 / verification 85 / clarity 75).
Delivered quality 97 (correctness 98 / verification 97 / clarity 96).

The earlier guide led with archive formats and lacked a map of Extent readers.
Location, configured naming and XML/source correlation required separate searches;
collection and verification commands were exposed by default.

- The reports guide opens with an LR map and collapsed legend: run, HTML/XML, preservation and explicit selection.
- Tables distinguish ordinary output from retained Playwright/Selenium UI readers and explain steps, native result, source and audit.
- Defaults and filename rules link to live owners. Locations are relative to the producer or guide, without author-machine dependencies.
- Historical formats and commands are collapsed; the Reporting README links to the single reader guide.

Eight paired Chromium views at 1000 and 1440 retain source/HTML/DOM identity,
without page/table overflow or clipped labels. The minimum label is 16 px.
Visual review inspects both report guides at 1000. Layout validation accepts the
clean source checkouts and existing publication; all 25 retained generated files
remain byte-identical.

The guide does not present historical reports as HEAD execution. Extent remains
the active backend; XML, screenshot limits and CDN assets retain distinct meanings.
No Atlas or report is regenerated, no E2E is added and no emulator is used.
Existing Java checks run against final commits; their original results belong
to the review dossier, separately from product outcomes.

The first 112-case selection in each edition rejected two dense reading units.
The repair separates path ownership from publication scope, and evidence reading
from distribution limits. Original failures remain alongside the corrected run;
rendering success alone did not establish prose-policy acceptance.

Evidence: ${ATF_WORK_ROOT}/reviews/extent-report-guide-20261129.
Scores assess the guide and its verification, not product coverage or acceptance.

At this checkpoint, incoming edition feedback retained D-040–D-042 as active.
D-043 addresses report navigation and its changed source; local selections and
reviewed digests retain their scope. The [later paired repair](Documentation_Edition_Parity.md)
records fresh complete qualification separately.


<a id="d-044"></a>
## D-044: root orientation and source-grounded technologies

Status: VERIFIED.
Owner: root README and documentation governance.
Priority 77 (impact 80 / exposure 75 / urgency 70).
Baseline quality 87 (correctness 94 / verification 86 / clarity 79).

The atf-j0 model puts local orientation before detail. Our README already
had verified technologies, but the table preceded the sections and lacked
“At a glance”. The adaptation retains the real seven-module architecture.

- One visible map explains responsibilities before the secondary detail.
- The closed technology disclosure separates runtime, reporting and verification.
- Tests reject hidden, repeated, late or wrong-language orientation.
- Owners, active declarations and scopes retain their strict checks.
- Every negative control must be repaired and rechecked with useful hints.

Acceptance: complete edition checks with an explicit peer, negative and repaired
controls, then local Chromium inspection at 1000 and 1440.
No E2E is added, no Atlas is regenerated and no emulator is used.
Structural governance does not automatically certify every role description.

Evidence: `${ATF_WORK_ROOT}/reviews/readme-orientation-20261129`.

Verified correction: the two sections follow the atf-j0 structure without copying
its technologies or architecture. The first 344-case selection in each edition
rejects the missing English alias on the new translated feedback record. It is
repaired without weakening the rule; the other 343 cases pass.
Additional enclosing-disclosure and summary-position controls pass through
direct invocation of the existing method, separate from Maven results.
The final committed pair repeats the gate before synchronization; its original
outcome and the visual inspection limits remain in the dossier.

Four Chromium views, both languages at 1000 and 1440, preserve source identity
and closed/expanded states. Tables contain seven modules and 13 technologies,
without page or cell overflow. Inspection uses a local Markdown host and does
not claim exact equivalence to GitHub styling.

Delivered quality 97 (correctness 98 / verification 98 / clarity 95).
The score assesses this orientation and its governance, not product acceptance.

Concurrent publication integration retains the shared orientation projection,
generic-fixture controls, Node.js maintenance scope and historical feedback
clarifications. The original qualified pair passes 344 cases per edition; the
new integrated pair retains its own evidence before publication. No branch is forced.
