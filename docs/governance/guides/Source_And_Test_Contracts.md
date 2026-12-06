# Source and test contracts

Review executable code, test ownership and consumer isolation before interpreting the result.

[Policy overview](../Code_And_Documentation_Policy.md)

| Decision | Start here |
|---|---|
| Review the existing test | [Oracle and cleanup](#oracle-and-cleanup) |
| Change selection or test identity | [TestNG and inventory](#testng-and-inventory) |
| Change code, a package or a dependency | [Executable contracts](#executable-code-contracts) and [ownership](#verification-source-ownership) |

<a id="existing-test-quality"></a>
## Existing test quality

Requirement GOV-DIAG-001: supported governance findings MUST preserve observed
evidence and provide failure meaning, repair hint, canonical owner and a maintained
recheck selection. Follow [failure diagnostics](Failure_Diagnostics.md) and keep
raw evidence separate from suggested causes. Negative fixtures match the emitted
rule token and requested detail; a related prefix or code mentioned in payload
does not establish the expected failure. Unknown findings remain unclassified.

### Oracle and cleanup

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
- **Concurrency** — Coordinate the observed event with a bounded rendezvous. Record ordered identities and failure results, and guarantee cleanup. Keep the timeout oracle when diagnosing a scheduling assumption.

<a id="testng-and-inventory"></a>
### TestNG and inventory

Review declaration, selection and outcome as separate facts.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Suite["Suite XML"] -->|selects| Method["TestNG method"]
    Method -->|appears in| Inventory["AST inventory"]
    Method -->|yields| Native["Surefire XML"]
```

<details>
<summary><strong>Legend — declared identity and native result</strong></summary>

- The AST guard compares declared method identities. Suite XML selects execution.
- Surefire supplies native invocation outcomes. Read the assertions and the run to evaluate behavior.

</details>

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
  [test-method-inventory.txt](../../../atf-governance/src/test/resources/governance/test-method-inventory.txt).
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

<a id="executable-code-contracts"></a>
## Executable code contracts

<a id="explicit-imports-and-visible-dependencies"></a>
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

<a id="english-source-and-comments"></a>
### English source and comments

[English source requirement](../Code_And_Documentation_Policy.md#english-source-and-comments).

- **Edition contract** — English documentation is canonical on main. The main_RO documentation edition
translates all maintained documentation prose and explanatory diagram labels, as declared by the
[README edition contract](../Readme_Editions.md). That explicit exception does not
change the English source/comment requirement.

- **External data** — Preserve external payloads, proper names and
deliberate localization/negative fixtures as data; do not silently translate an
external contract to satisfy a language check.

- **Scanner scope** — Existing source governance inspects lexical code, comment and literal regions
separately, after Java Unicode translation. It rejects known Romanian markers
in authored names/comments/messages. This deterministic policy complements human
English review; a finite vocabulary is not a universal language detector.
The exact language-policy fixture files have documented literal-data
ownership for their literal regions, while their identifiers and comments
remain governed. This is reviewed policy/fixture data, not permission to add
non-English authored diagnostics in those files. Unused data
exceptions fail, and a production file cannot receive a blanket test-data
exemption. New external-language cases need explicit owner review.

- **Run the owned checks** — The executable owner is
[JavaSourceScannerTest](../../../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java),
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

<a id="visibility-and-execution"></a>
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

<a id="reporting-scope"></a>
### Reporting scope

Extent is the maintained reporting backend. Runtime reporting.engine accepts extent; aggregate publication accepts extent or an explicit disabled setting. Retired Allure
dependencies, providers, active suites and execution recipes must not return through an implicit default.

The dependency/source guards and existing command contracts reject retired integration and unsupported engine values. Generic artifact collectors may preserve historical or
external producer formats; that does not reactivate a framework backend. Historical receipts retain their original source, counts and verdicts.

<a id="maintainability-and-exceptions"></a>
## Maintainability and exceptions

Inspect large methods, classes and resource growth at their owner. Treat each measurement as a review signal.

| Decision | What to retain |
|---|---|
| Review cohesion or growth | The source location, metric and impact on the owning contract |
| Allow a scoped exception | Exact inventory, owner, issue, repair criterion and expiry or review trigger |
| Close an exception | Source removal, observed acceptance or expiry |
| Reject an exception | Stale record or widened scope |

Keep the threshold when growth alone is the justification.

Java compatibility follows the compiler contract in the [parent POM](../../../pom.xml).
Keep dependency and source checks aligned with declared module ownership and
actual compiler behavior; do not infer Java support from a method-name search.

<a id="verification-source-ownership"></a>
## Verification source ownership

The seven-module reactor isolates REST Assured and JSON Schema validation in atf-api.
Core and browser/reporting adapters remain independent of that API implementation.
Libraries keep verification and private fixtures in src/test/java. atf-tests
packages product helpers from main; governance packages reusable rules from main.

Requirement GOV-MODULE-001: all TestNG @Test classes stay in test under their
reviewed owner. The [method inventory](../../../atf-governance/src/test/resources/governance/test-method-inventory.txt)
and [class owners](../../../atf-governance/src/test/resources/governance/test-class-owners.txt) define the current scope. Deliberate moves require review of source, suite, inventory
and digest together; relocation does not retire proof.

Requirement GOV-PACKAGE-001: owned Java packages omit exact ai/core segments,
and source paths match declarations. Update imports, reflection, services and
selections together, then recompile consumers.

Shared Core fixtures require classifier tests, type test-jar and test scope.
Mockito remains test-scoped and cannot enter production source. Product data
and schemas belong to atf-tests/src/main/resources.
See [test ownership](../../testing/Module_Test_Ownership.md) for the complete boundaries.

<a id="artifact-versions-and-consumer-isolation"></a>
### Artifact versions and consumer isolation

Requirement GOV-MODULE-002: module parents, explicit module versions and internal
artifact versions must align with the declared reactor checkpoint. Inspect direct
and managed dependencies in all profiles, including shared test classifiers;
duplicate Core test dependencies require correction. See [artifact coherence](../../testing/Module_Test_Ownership.md#coherent-artifact-versions).

Requirement API-REUSE-001: request construction must preserve the consumer's
global REST Assured base URI and bind the current configured target to each
request. Existing component controls exercise changed/blank configuration and
retained specifications; readiness diagnostics remain product-neutral.
Other shared defaults retain the [documented consumer boundary](../../../atf-api/README.md#request-target-isolation).

<a id="application-sources-and-verification-packages"></a>
### Application sources and verification packages

Requirement GOV-APP-PACKAGES-001: atf-tests Java sources use only com.api or com.ui.
Product components and opt-in journeys stay distinct from retained provider
integration. Runtime dependency review includes ServiceLoader providers, not
only imports. Exact namespace changes require bijective method/owner migration
and coherent historical audit identities. See the [package map](../../../atf-tests/README.md#package-map).

Requirement DOC-API-CONFIG-001: the API guide lists every declared canonical
setting exactly once with its source default, admitted relation and source
owner. Fenced/comment examples cannot satisfy the table. Runtime component
controls protect admission semantics; source governance checks the published
facts and repair hints. See [API settings](../../../atf-api/README.md#api-settings-and-wait-boundaries).

Requirement GOV-VERIFICATION-PACKAGES-001: private library tests and fixtures use
their owned package families, with exact segment boundaries. Provider internals
stay collocated when package access is intentional. Reporting's sole UI exception
is the exact metadata-only UiReportSubject; an annotated method or another class
is rejected. See [verification packages](../../testing/Module_Test_Ownership.md#verification-package-map).

<a id="verification-package-disclosures"></a>
<a id="collapsed-verification-package-details"></a>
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
contract body. Use the [test design guide](practices/Test_Design_Best_Practices.md) and
[application-subject rule](../../testing/Module_Test_Ownership.md#application-test-subjects).

<a id="application-validation"></a>
## Application validation

Requirement TEST-DESIGN-002 keeps low-level assertion, HTTP and schema oracles in application validation helpers. Annotated scenarios call named validations; retain real
counterexamples and original failure identity. The [validation design contract](practices/Test_Design_Best_Practices.md#application-validation-layer) owns source
placement, temporary audit bindings and the future reporting seam. APPLICATION-VALIDATION-LAYER supplies repair guidance without granting a blanket exception.
