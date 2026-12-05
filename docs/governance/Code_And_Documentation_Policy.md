# Code and documentation policy

## At a glance

Find the rule, the evidence it requires and the person who owns the decision.
Use the owner guides for examples and complete commands.

| Review task | Start here |
|---|---|
| Change code or a test | [Owner checklist](#review-a-change-at-its-owner) and [test quality](#existing-test-quality) |
| Write or revise a guide | [Documentation and evidence](#documentation-and-evidence) and [reader-oriented guides](#reader-oriented-guides) |
| Verify a policy finding | [Rule owners](#documentation-rule-owners) and [failure diagnostics](guides/Failure_Diagnostics.md) |
| Qualify both editions or close feedback | [Paired edition verification](Readme_Editions.md#paired-edition-qualification) and [feedback assessment](#feedback-assessment) |

## Ownership and change scope

Use the existing [module boundaries](../architecture/Architecture.md). Core contracts remain
independent of browser and reporting implementations. Product fixtures remain in atf-tests. Each library owns its runtime contract
checks; cross-module source and documentation policy belongs to atf-governance.
Documentation-only areas have no POM,
Java source, generated report or runtime provider.

Strengthen existing tests and their useful fixtures before adding another
execution surface. Do not restore historical skill facades, routing catalogs,
MCP/Atlas Java validators or generated-test infrastructure through policy work.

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

- Labelled arrows show review handoffs. The owner selects the check and interprets its evidence.
- Sufficient evidence updates the owner guide. An unmet criterion becomes active feedback and returns to the owner.
- Source checks protect structure. The reviewer confirms behavior, translated meaning and readability within the inspected scope.

</details>

<details>
<summary><strong>References — source, verification and feedback</strong></summary>

- [Module boundaries](../architecture/Architecture.md)
- [Testing strategy](../testing/Testing.md)
- [Active feedback](../feedback/README.md)

</details>

Check the affected contract before interpreting a previous run or TODO.

- [ ] The change has one clear module/document owner and preserves the dependency
  direction; vendor conversions remain in their adapter.
- [ ] The public behavior, input and failure are named clearly, with an independent
  expected result that would reject a plausible wrong implementation.
- [ ] Waits and external operations are bounded, failures retain diagnostics, and
  changed state is restored after success or failure.
- [ ] Existing regressions remain reachable through maintained selections; any
  deliberate exclusion has an owner and a stated proof boundary.
- [ ] Coordinates, configuration, commands, examples and diagram arrows agree
  with the current source, and links route to one canonical contract owner.
- [ ] Relevant checks and artifacts were inspected at their actual scope; feedback
  preserves failures and closes only the demonstrated acceptance criteria.

These are review questions. The executable owners below enforce their supported
rules; a green source guard does not establish every item in this checklist.

## Existing test quality

Requirement GOV-DIAG-001: supported governance findings MUST preserve observed
evidence and provide failure meaning, repair hint, canonical owner and a maintained
recheck selection. Follow [failure diagnostics](guides/Failure_Diagnostics.md) and keep
raw evidence separate from suggested causes. Negative fixtures match the emitted
rule token and requested detail; a related prefix or code mentioned in payload
does not establish the expected failure. Unknown findings remain unclassified.

- State the protected behavior, its observable result and a useful failure case.
  Assertions must distinguish the intended result from a plausible wrong result.
- Prefer observed state and an independent expected value. Matching a copied
  string, counting assertion words or calling the implementation twice does
  not establish behavioral correctness.
- Bound external processes, network waits and browser waits. A timeout must
  identify the failed operation and preserve useful diagnostics.
- Polling controls inspect requested pauses and observation counts. An exhausted
  budget must not request another pause; avoid using host scheduling latency as
  the expected result. Distinguish the polling budget from callback cancellation.
- Restore changed properties, engine state and listeners in cleanup that also
  runs after failure. Do not convert an unexpected exception into a passing test.
- Maintained TestNG source annotations must omit `enabled` or use literal `true`
  (parentheses are allowed). Disabled or indirect flags fail source governance;
  reviewed nested/manual fixtures retain their explicit boundary.
- Omit `invocationCount` or use a positive integer literal (parentheses are allowed).
  Zero, negative values and indirect expressions/constants fail with
  `SUITE-INVOCATIONS`; parse-only inspection does not certify constant values.
  Repair the annotation while preserving the method and assertions.
- Keep meaningful existing test classes reachable through the maintained suite
  selections. Distinguish deliberate opt-in application tests, fixtures and
  environment probes from accidentally omitted regressions.
- Preserve the sorted executable TestNG method identities in
  [test-method-inventory.txt](../../atf-governance/src/test/resources/governance/test-method-inventory.txt).
  The AST guard records each declaring type, method name and parameter types,
  independently of the suite's class selection.
- `TEST-METHOD-REMOVED` identifies a pinned method missing from source;
  `TEST-METHOD-UNREGISTERED` identifies a source method missing from the reviewed
  inventory. Both findings route to the existing framework governance test and
  include a repair hint.
- For an intentional method addition, rename or retirement, review the signature
  delta and affected proof, then update the sorted inventory and its SHA-256 pin
  in `TestMethodInventoryRules`. This is a source-level identity baseline, not
  proof that the method ran or that a Git change was approved. Review the paired
  inventory and digest changes with the owning test.
- The executable-method seal uses UTF-8 with CRLF normalized to LF. Git checkout
  conversion must preserve the digest; metadata, whitespace and method-content
  changes remain protected. Review the canonical seal with its existing owner.
- A source guard checks architecture or policy. Label that scope separately
  from runtime execution and controlled application acceptance.

## Executable code contracts

### Explicit imports and visible dependencies

Name every imported Java type and static member explicitly. Normal and static
wildcard imports hide dependency ownership and are rejected by the existing
architecture guard. Literal examples and comments are not import declarations.
Keep same-package references local and remove redundant imports when changing
the affected file. Compiler attribution and implementation-tree comparison are
useful for import-only cleanup; a passing text scan alone is not compilation.

Use named static imports when they make ownership clear. Do not move business
logic into a test or renderer to shorten a call site. The module boundary and
vendor-SDK ownership checks continue to apply independently of import style.

### English source and comments

Requirement ENG-001: `authored identifiers, comments/Javadoc and framework/test messages MUST be written in English.`

English documentation is canonical on main. The main_RO documentation edition
translates all maintained documentation prose and explanatory diagram labels, as declared by the
[README edition contract](Readme_Editions.md). That explicit exception does not
change the English source/comment requirement.

Preserve external payloads, proper names and
deliberate localization/negative fixtures as data; do not silently translate an
external contract to satisfy a language check.

Existing source governance inspects lexical code, comment and literal regions
separately, after Java Unicode translation. It rejects known Romanian markers
in authored names/comments/messages. This deterministic policy complements human
English review; a finite vocabulary is not a universal language detector.
The exact language-policy fixture files have documented literal-data
ownership for their literal regions, while their identifiers and comments
remain governed. This is reviewed policy/fixture data, not permission to add
non-English authored diagnostics in those files. Unused data
exceptions fail, and a production file cannot receive a blanket test-data
exemption. New external-language cases need explicit owner review.

The executable owner is
[JavaSourceScannerTest](../../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java),
including repository inspection and deliberate failing comment/name/message cases.
The documentation-test owners protect this mandatory requirement, README diagrams
and compilable consumer examples. The owners are listed explicitly in the local
and aggregate TestNG suites. From an isolated reactor copy:

<details>
<summary><strong>Run English source and comments commands</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am "-Dtest=JavaSourceScannerTest,DocumentationGovernanceTest,DocumentationRootGovernanceTest,DocumentationEditionGovernanceTest,LivingPrinciplesGovernanceTest,DocumentationStructureGovernanceTest,FeedbackGovernanceTest,DocumentationPublicationGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

### Visibility and execution

Inventories must retain legal source-package segments such as `target` and
`artifacts`; directory names only identify build output outside owned source
trees. A guard that silently ignores source is not an ownership check.

Direct fixed pauses belong to ApiSleeper, UiSleeper and AtfTestWaiter; direct
console publication belongs to ConsoleLogger. Other code uses the owning
facade. InterruptedException handling restores the current thread's flag.
Structural inspection of those call shapes complements real interruption
tests; it does not prove every possible control-flow path. An API's intentional
executor/future contract is not an excuse for a blanket text ban or a new
unreviewed exception.

### Reporting scope

Extent is the maintained reporting backend. Runtime reporting.engine accepts extent; aggregate publication accepts extent or an explicit disabled setting. Retired Allure
dependencies, providers, active suites and execution recipes must not return through an implicit default.

The dependency/source guards and existing command contracts reject retired integration and unsupported engine values. Generic artifact collectors may preserve historical or
external producer formats; that does not reactivate a framework backend. Historical receipts retain their original source, counts and verdicts.

## Maintainability and exceptions

Review package cohesion, large methods/classes and resource growth where the
change occurs. Measurements are signals for an owner to inspect, not quality
scores or inherited universal limits.

When existing debt needs an exception, name the exact source or inventory,
owner, observed issue, repair criterion and expiry/review trigger in feedback.
Do not increase a threshold merely to accept growth. Remove an exception when
its source disappears or its closure/expiry condition is met; stale or broader
exceptions must be rejected during review.

Java compatibility follows the compiler contract in the [parent POM](../../pom.xml).
Keep dependency and source checks aligned with declared module ownership and
actual compiler behavior; do not infer Java support from a method-name search.

## Documentation and evidence

For concurrency regressions, synchronize the observed event with a bounded
rendezvous rather than using a fixed pause to make overlap likely. Keep failure
results, ordered identities and finally-owned cleanup observable. Deadline tests
retain their own timeout oracles; increasing a budget is not a substitute for
diagnosing a scheduling assumption.

The [artifact area](../../artifacts/README.md) owns evidence preservation and the
reusable project Atlas protocol. Maintained guides/templates remain source even
inside an artifacts directory. Only declared report/Atlas run subtrees are data;
their exclusion must never hide an owned source/resource package with that name.
Maintenance CLI checks run separately from the Java suite and do not introduce
a runtime dependency on their tooling language.

Keep one canonical owner for each contract. Root/module READMEs orient the
reader; package guides explain their local responsibilities; feedback holds
active gaps. Cross-link an existing owner instead of maintaining parallel rules.

### Reader orientation and diagrams

`DOC-ROOT-FOCUS-001: The root README routes project decisions to owner guides; keep translated branch names and URLs in the edition guide, including references in comments and encoded examples.`

The root README explains project purpose, composition and reader decisions.
Keep translated-branch names and routes in the [edition guide](Readme_Editions.md),
including references otherwise placed in comments, examples or encoded links.
The same root-page structure applies to both maintained editions.

The first screen should answer what the area does, who owns it, what result it
produces, how it is verified and where the reader should continue. Use a short
question-to-owner table when several entry points are useful. The root explains
composition; module and package guides explain their own contracts.

The root README is the framework's route map: explain the separation between
contracts, providers, reporting and verification; summarize the seven Maven
modules; show how API and UI checks enter the framework; then route the reader
to the owner guide. Keep its module summary to two columns. Put compilable
Playwright/Selenium consumer examples in their adapter READMEs, where provider
configuration and setup are visible beside the example.
Place the dependency map under the design section and the API/UI execution map
under the check-run section; governance verifies both diagram locations.

Requirement DOC-ROOT-OVERVIEW-001: after the concise project introduction, the
first visible H2 is At a glance (Pe scurt in Romanian). Keep one visible
two-column map of the seven linked module owners and responsibilities in that
section. Follow it with the closed technology disclosure, then the existing
design and execution maps. Comments, examples and collapsed copies cannot replace
the overview; keep detailed module contracts at their own guides.

Keep the purpose and ownership introduction within 8–60 words before the map,
with the stable `at-a-glance` target.

Requirement DOC-TECHNOLOGY-001: after the map, in the same section, keep one
three-column technology table in a disclosure closed by default. The bold summary
is “Technology stack — runtime, reporting and verification”; RO uses the
equivalent translated summary. Each row names its real role and owner. Optional
reporting, test-only mocks and provided compiler support remain explicit.

Check active direct Maven declarations, not managed or inactive examples;
Node.js verifies documentation rendering and owns standalone Atlas maintenance tools, with no Java runtime role. Exact
versions remain in the build owners. The architecture diagram follows in its
own section; do not repeat the module inventory. Repair hints identify the rule,
owner and recheck. Meaning and rendering review complement structural governance
in both languages. See [orientation](../../README.md#at-a-glance) and the
[technology stack](../../README.md#technology-stack).

Requirement DOC-PRESENT-001: use one diagram for one question: dependency,
runtime flow or lifecycle order. Maintained flowcharts, including explicit subgraph directions, use compact `LR` reading;
sequence, state and class diagrams retain their semantic direction. Simplify
labels or split a question before widening a diagram. A proposed vertical map
needs an owned requirement, rationale and revised acceptance criterion.

Requirement DOC-PRESENT-002: immediately after every Mermaid fence, place one
balanced `<details>` without an open attribute. Its descriptive Legend summary
introduces an explanation of arrows, responsibilities, branches and omissions.
Keep essential purpose and preconditions visible before the diagram. Literal
examples and commented diagrams are data; a mere nonempty legend is not proof
that its explanation matches the source. Inspect the actual rendering.
Diagrams explain the POM or implementation; they do not replace either source.

Requirement DOC-POLICY-FLOW: keep each policy diagram visible in its owning
section, with a closed legend and separate closed source references. The change
review graph must show the evidence decision and the return to the owner.

Requirement DOC-PRESENT-003: write every maintained diagram legend as at least
two unordered bullets, each with 3–45 visible words. Explain arrow meaning and
actual ownership or limits; wrap continuation lines with indentation. Prose
paragraphs, token lists, nested lists and bullets hidden in comments or literal
fences do not satisfy the rule. Keep the descriptive disclosure closed. The
component guard checks this bounded shape; source and visual review check meaning.
The static Living companion retains the same collapsed bullet presentation.

Use semantic Markdown headings, minimal tables, typed code fences and concise
labels. Place secondary detail in its owner guide or a named `<details>` block.
Keep renderer styling out of Markdown rather than embedding local fonts or CSS.

Requirement DOC-TABLE-001: each prose cell in a maintained normative Markdown table MUST
stay within 140 visible characters and 22 words. Keep tables for short mappings
and comparisons; move explanations to nearby prose or a linked owner, and split
a table when its rows answer different questions. The bound is a deterministic
review prompt, not a rendering or readability guarantee. Inspect each changed
table at its actual rendered width. Preserve distinct fields such as Priority
and Quality even when a compact layout requires more deliberate wording.

Historical feedback tables retain their captured proof shape; the active feedback
index remains governed. Short package guides can use bullets or tables without
an artificial diagram quota. Table limits cannot establish column balance:
inspect wrapping, clipping and proportion at 1440 and 900 CSS px on a desktop
browser; keep legitimate wide reference tables in a locally scrollable area.

Requirement DOC-REVIEW-001: every maintained Markdown document MUST have one H1,
begin its heading hierarchy at H1 and descend by at most one level at a time.
Returning to an earlier level is valid. Every opening code fence declares its
language or `text` for literal output; `java compile` and `properties defaults`
retain their executable meanings. Fenced examples may illustrate invalid
Markdown without becoming document structure.

Shared checks inspect presentation markup and disclosures in all maintained Markdown.
Optional details start collapsed with one visible summary before the body.
Use a bold title inside each summary.
Literal examples in comments, inline code and fences remain data.
The local editorial rule catches unresolved drafting tokens in prose and diagram labels.

Every diagram has an adjacent explanation of arrows, responsibilities and
omissions. Human review compares that explanation with code/POM ownership and
actual rendering. Preserve a correct, approved diagram rather than changing
its geometry merely to satisfy a preferred visual style.

The living LD-02/LD-03/LD-04 controls retain UIActions interaction ownership, the Selenium/Playwright wait distinction and WaitUtils verdict limits. Counterexamples swap those
roles between rows. Owner names are bounded consistency signals; review the conditions and negations against source.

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

### Portable paths and executable facts

Tracked project paths and links are relative to their owning document or the
reactor root. External locations use an explicit caller-supplied override or a
declared placeholder such as `${ATF_WORK_ROOT}/runs/...`, as defined in
[Development](../testing/execution/Development.md#working-roles). Do not publish a workstation drive,
network share, local-file URI or fixed named account root in source, configuration
or documentation. Dynamic home-directory inputs and explicit runtime inputs may
resolve to absolute paths on the caller's machine; derive those values from the
current reactor root or a named override before passing them to forked processes.

Documented coordinates, paths, commands, profiles, defaults and public entry
points must agree with the POM, resources and sources they describe. Maintain
English prose and diagrams whose arrows explain actual responsibilities.
Literal examples are examples, not evidence that a behavior exists.

Executable Maven examples use selections that resolve against their actual
POM/reactor. Configuration blocks explicitly marked `properties defaults`
describe checked source defaults; override examples do not claim to be defaults.
Complete public consumer examples marked `java compile` in the browser adapter
READMEs compile against the current public API with Java 11 and annotation
processing disabled. The root README routes readers to those provider examples;
ordinary partial/literal examples are not executed as tests.

### Contracts, gaps and execution evidence

Keep review scores and execution receipts outside stable owner documentation.
Feedback closure must identify the reproducer, owner, expected outcome and
observable proof. Preserve the source checkpoint and exact run scope. A source
move, successful copy, compile or green local suite does not prove a controlled
application journey. Historical results must retain their original scope.
Promote reusable behavior into its owner guide and link the closure record rather
than copying a dated delivery summary into the README. Preserve failed runs when
they explain the reproducer or limit of a later success.

Feedback assessments declare their criterion, affected scope and supporting
source/evidence reference. Priority and quality assess different questions and
follow the [feedback rubric](../feedback/README.md); a count of passing tests does
not by itself establish coverage or area quality.

<a id="selective-adoption-from-the-archive-and-j0"></a>
## Adopting reviewed rules

Retain rules justified by ATF_AI contracts and independent controls. Historical
provenance and comparisons belong to [review artifacts](../quality/Review_Evidence.md).
An imported rule does not automatically become this project's contract.

## Reader-oriented guides

Requirement DOC-READ-001: keep the reader's decision visible before implementation
or execution detail. The canonical strategy lives at docs/testing/Testing.md; it MUST remain
the only strategy owner, without a duplicate at docs/Testing.md. The testing directory
groups strategy, recipes and test design. Testing.md owns proof selection and evidence limits; the linked
[command cookbook](../testing/execution/Testing_Commands.md) owns reproducible recipes.

Requirement DOC-STRATEGY-001: Testing.md uses compact `flowchart LR` diagrams
for its execution paths and review sequence. Keep one question per diagram and
an adjacent legend explaining branches, arrow meaning and omitted responsibilities.
This explicit strategy requirement does not change approved diagrams in other
owners; a grouped architecture map can have a different semantic direction.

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

The source guard measures logical prose blocks across physical wraps. README
orientation and Testing.md permit at most 3 sentences and 100 visible words per
paragraph. Detailed operational references use the 100-word paragraph bound;
all inspected prose uses a 45-word sentence bound. These are review triggers,
not readability scores or proof that shorter text is correct.

Lists, tables, literal code and disclosure content have distinct reading roles.
Historical issue prose retains its evidence form; feedback/README remains an
operational guide. Their source facts, links, code and translation remain
subject to the other guards. Review prose inside disclosures manually as part
of the complete document review.

Requirement DOC-RUN-001: runnable Maven shell fences in maintained documentation
MUST sit inside balanced details without any open attribute. Give the summary
the actual selection or purpose. Keep strategy and proof limits visible; inline
diagnostic rechecks remain directly readable. Literal text/code fixtures are
not runnable shell recipes. The guard inspects real tags outside fences/comments
and recognizes Maven/wrapper invocations, not a keyword in prose.

Feedback reconciliation follows the [lifecycle owner](../feedback/README.md#recording-and-closing-feedback): an empty active register needs an explicit declaration, while
closed, external and withdrawn scope retain their actual proof boundaries. A fenced example cannot declare the backlog empty.

Source inventories prune excluded generated directories before inspecting descendants. The same ownership policy must retain output-like names under owned source/resource
roots. Resolve the canonical root once per scan, preserve its escape boundary and qualify relative, spaced and Unicode roots. Directory observations test traversal scope
without scheduler-dependent timing thresholds.

The current Atlas reader follows the [audience boundary](../../atf-atlas/Report_Contract.md#reader-and-audit-responsibilities):
numbered business explanations, cases and limits in HTML; technical construction
inputs in the adjacent audit. [Reader controls](../../tools/atlas/reader/atlas-reader.test.mjs)
complement source verification without automatically certifying prose meaning.

## Verification source ownership

The seven-module reactor isolates REST Assured and JSON Schema validation in atf-api.
Core and browser/reporting adapters remain independent of that API implementation.
Libraries keep verification and private fixtures in src/test/java. atf-tests
packages product helpers from main; governance packages reusable rules from main.

Requirement GOV-MODULE-001: all TestNG @Test classes stay in test under their
reviewed owner. The [method inventory](../../atf-governance/src/test/resources/governance/test-method-inventory.txt)
and [class owners](../../atf-governance/src/test/resources/governance/test-class-owners.txt) define the current scope. Deliberate moves require review of source, suite, inventory
and digest together; relocation does not retire proof.

Requirement GOV-PACKAGE-001: owned Java packages omit exact ai/core segments,
and source paths match declarations. Update imports, reflection, services and
selections together, then recompile consumers.

Shared Core fixtures require classifier tests, type test-jar and test scope.
Mockito remains test-scoped and cannot enter production source. Product data
and schemas belong to atf-tests/src/main/resources.
See [test ownership](../testing/Module_Test_Ownership.md) for the complete boundaries.

Requirement GOV-MODULE-002: module parents, explicit module versions and internal
artifact versions must align with the declared reactor checkpoint. Inspect direct
and managed dependencies in all profiles, including shared test classifiers;
duplicate Core test dependencies require correction. See [artifact coherence](../testing/Module_Test_Ownership.md#coherent-artifact-versions).

Requirement API-REUSE-001: request construction must preserve the consumer's
global REST Assured base URI and bind the current configured target to each
request. Existing component controls exercise changed/blank configuration and
retained specifications; readiness diagnostics remain product-neutral.
Other shared defaults retain the [documented consumer boundary](../../atf-api/README.md#request-target-isolation).

Requirement GOV-APP-PACKAGES-001: atf-tests Java sources use only com.api or com.ui.
Product components and opt-in journeys stay distinct from retained provider
integration. Runtime dependency review includes ServiceLoader providers, not
only imports. Exact namespace changes require bijective method/owner migration
and coherent historical audit identities. See the [package map](../../atf-tests/README.md#package-map).

Requirement DOC-API-CONFIG-001: the API guide lists every declared canonical
setting exactly once with its source default, admitted relation and source
owner. Fenced/comment examples cannot satisfy the table. Runtime component
controls protect admission semantics; source governance checks the published
facts and repair hints. See [API settings](../../atf-api/README.md#api-settings-and-wait-boundaries).

Requirement GOV-VERIFICATION-PACKAGES-001: private library tests and fixtures use
their owned package families, with exact segment boundaries. Provider internals
stay collocated when package access is intentional. Reporting's sole UI exception
is the exact metadata-only UiReportSubject; an annotated method or another class
is rejected. See [verification packages](../testing/Module_Test_Ownership.md#verification-package-map).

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

See the [API guide](../../atf-api/README.md#module-technologies),
[test owners](../testing/Module_Test_Ownership.md) and
[diagnostic hints](guides/Failure_Diagnostics.md).

<a id="module-diagram-rendering"></a>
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

See the [Core map](../../atf-core/README.md#module-boundary) and
[verification strategy](../testing/Testing.md).

Requirement DOC-RENDER-IDENTITY-002: current acceptance requires schema 2 for inputs
and capture. Bind each view to Markdown/HTML SHA-256, the source actually loaded
into the DOM and pinned renderer identity; bind the capture to the exact inputs.
Identical labels do not prove identical relationships or routing. Do not rewrite
a historical result's metadata to present it as a fresh capture.

Diagnostics identify the view, diagram, label or cell, with actual values and
the repair owner. The CLI rejects malformed JSON, changed source/assets, ambiguous
arguments and overwriting existing results. Numerical checks complement visual
inspection and comparison of meaning with source.

<a id="verification-package-disclosures"></a>
## Collapsed verification-package details

Requirement DOC-PACKAGE-DISCLOSURE-001: the six library/governance guides retain
the verification-packages anchor immediately before a default-closed disclosure.
Preserve its owner route and private-fixture boundary. Verification decisions
and the application API/UI package map remain visible; disclosure does not hide
prerequisites needed to choose a selection.

Requirement TEST-DESIGN-001: tests describe input, action and verdict. Fixtures
own invocation resources; validations own the oracle. The action contract uses
BeforeMethod and AfterMethod(alwaysRun=true), with an actual close call.
Governance rejects AfterTest for this role and duplicated cleanup in this
contract body. Use the [test design guide](guides/practices/Test_Design_Best_Practices.md) and
[application-subject rule](../testing/Module_Test_Ownership.md#application-test-subjects).


<a id="application-validation"></a>
## Application validation

Requirement TEST-DESIGN-002 keeps low-level assertion, HTTP and schema oracles in application validation helpers. Annotated scenarios call named validations; retain real
counterexamples and original failure identity. The [validation design contract](guides/practices/Test_Design_Best_Practices.md#application-validation-layer) owns source
placement, temporary audit bindings and the future reporting seam. APPLICATION-VALIDATION-LAYER supplies repair guidance without granting a blanket exception.

<a id="document-roles"></a>
## Document roles

- Guides explain only ATF_AI's current purpose, architecture and contracts.
- Feedback retains reproducible gaps, owners and closure criteria.
- Artifacts preserve comparisons, scores and completed reviews with their original identity.
- Edition-maintenance rules are maintainer detail; they do not dominate the project story.

DOC-ROLE-001 rejects foreign-framework comparisons in current guides and completed
reviews in pending issue files. DOC-REVIEW-ARCHIVE verifies the manifest and
captured bytes; it does not certify historical assertions.

<a id="documentation-rule-owners"></a>
## Documentation rule owners

Requirement DOC-OWNERS-001: technology catalogs, readability and edition parity
have separate evaluators. Keep the existing Markdown facade and its diagnostics;
move an invariant with its negative and repaired controls, not by file length.

| Evaluator | Owns | Evidence |
|---|---|---|
| DocumentationTechnologyRules | Active POM declarations, scopes and owner routes | Root and module catalog controls |
| DocumentationReadabilityRules | Visible prose and command disclosure | Dense/concise and open/closed controls |
| DocumentationEditionRules | Paired paths, topology and protected facts | Missing, changed and repaired pairs |
| DocumentationTranslationRules | Language signals and whole-document review | Source-bound review and translation controls |
| [DocumentationExecutionRules](../../atf-governance/src/main/java/com/atf/governance/documentation/execution/DocumentationExecutionRules.java) | Maven selections and defaults | Wrong inputs and repaired selections |
| [RootReadmeRules](../../atf-governance/src/main/java/com/atf/governance/documentation/root/RootReadmeRules.java) | Root orientation and navigation | Hidden or literal substitutes and repair |
| [DocumentationApiSettingsRules](../../atf-governance/src/main/java/com/atf/governance/documentation/api/DocumentationApiSettingsRules.java) | API defaults and source | Invalid values and repair |
| [Shared Markdown checks](shared/README.md#reuse-and-local-responsibility) | Anchors, code spans, table cells and disclosure structure | Hidden text, unmatched summaries and closed repairs |
| [DiagramLegendRules](../../atf-governance/src/main/java/com/atf/governance/documentation/diagram/DiagramLegendRules.java) | Shared Markdown/HTML legend limits and summaries | Independent boundaries and repaired disclosure controls |
| [FeedbackDocumentationRules](../../atf-governance/src/main/java/com/atf/governance/documentation/feedback/FeedbackDocumentationRules.java) | Feedback roles and review bytes | Closed items and corrupt proof |
| [Framework architecture rules](../../atf-governance/src/main/java/com/atf/governance/FrameworkArchitectureRules.java) | Module and layer boundaries, native suite selection and shared governance adoption | [Framework architecture tests](../../atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java) |
| [Living principle rules](../../atf-governance/src/main/java/com/atf/governance/documentation/LivingPrincipleRules.java) | Retained Markdown principles and their implementation and test routes | [Living principle tests](../../atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java) |
| [Living HTML rules](../../atf-governance/src/main/java/com/atf/governance/documentation/LivingHtmlRules.java) | Source digest, edition language, section order, navigation and projected principle rows | [Publication tests](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java) |

Shared Markdown parsing belongs to the pinned Governance Kit. The facade retains
localized heading data, document routes and native diagnostics.

The Markdown entry point composes independent Living checks. The pinned Governance Kit supplies Markdown facts and link target validation. Local evaluators retain the framework’s source binding, vocabulary and diagnostic codes.

- The root evaluator preserves the existing projection type and ordered findings.
- Shared parsing supplies the example-presence fact; the root owner evaluates placement.
- Existing caller contracts and diagnostic tokens remain stable.
- Execution facts belong to one reactor root; directory names and Maven artifact identities remain distinct.

The [improvement loop](../quality/Static_Analysis.md#governed-improvement-loop)
requires independent evidence before promoting a reviewed observation into a rule.
Package cohesion is reviewed independently of file length. In particular, keep
API client and validation contracts separate; test helpers stay with their proof
owner. A package-size trigger is advisory until its scope, exact exceptions and
growth/substitution controls justify a local gate.

<a id="portable-project-review"></a>
## Portable project review

Requirement GOV-PORTABLE-001: apply shared source rules to an explicitly selected
Maven project without importing this framework's module layout or executing the
other project's code. This review complements the owned gate and native tools.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Input["Declared project"] -->|freezes| Snapshot["Frozen source"]
    Snapshot -->|inspects| Rules["Shared rules"]
    Rules -->|explains| Review["Candidates and hints"]
```

<details>
<summary><strong>Legend — source review boundary</strong></summary>

- Arrows show source capture and inspection.
- The snapshot retains original UTF-8 bytes.
- A candidate asks for review against the project's approved baseline; it does not establish a defect, application acceptance or observed rendering.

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

The eight-type directory/source-set threshold is a review
trigger, not a defect count or automatic quality score. Type identities expose
growth and substitution; a numeric limit cannot prove semantic cohesion.
Language markers are bounded. Syntax parsing uses the executing JDK without
symbol resolution or annotation processing. Native analyzers, link truth,
technology selection, translated meaning and rendered geometry need their own
qualified checks. Do not copy a foreign project's exact conventions blindly.

The [adoption contract](guides/Portable_Review_Adoption.md) separates invariants,
editorial preferences and owner decisions bound to exact source.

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

Priority and quality use separate integer scales from 1 to 100. Priority is
round(0.50 × impact + 0.30 × exposure/risk + 0.20 × urgency). Quality is
round(0.40 × correctness + 0.30 × verification + 0.30 × clarity), with halves
rounded upward. These are scoped review judgments, not coverage percentages.
Record the inputs and observations with the evidence; do not rescore old history.

<a id="root-project-story"></a>
## Root project story

Requirement DOC-ROOT-001: the root README MUST connect purpose, module roles,
execution, configuration, verification and evidence, with a visible direct
[feedback route](../feedback/README.md). Detailed commands remain collapsed;
the [documentation standard](guides/practices/Documentation_Best_Practices.md) owns presentation.

<a id="directory-file-budget"></a>
## Directory file budget

GOV-DIR-001 limits each project or module documentation group to eight immediate entries, including its README.md and child groups. Every authored group has an index.

Other maintained Markdown folders, module test trees and script-test directories retain the eight-file budget. Helpers, resources and README files count. Generated output remains outside the authored inventory.

Split by ownership and qualify packages, suites, links and EN/RO together.

DOC-GRAPH-001 additionally requires a semantic label on every flowchart edge
and the documented compact baseline. Retain independent
negative and repaired controls, then inspect the actual rendering and live owner.
