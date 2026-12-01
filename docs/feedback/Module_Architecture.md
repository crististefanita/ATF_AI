# Modular architecture feedback

## M-001: Extract independent runtime artifacts

Status: VERIFIED on 2026-11-24. Owner: framework architecture.

The baseline at commit `6f0d5b7` packaged browser SDKs, reporting backends,
product support and framework contracts in one artifact. Consumers could not
select one browser adapter or run Core without those vendor dependencies.

The reactor now contains `atf-core`, `atf-playwright`, `atf-selenium`,
`atf-reporting` and the test-only `atf-tests` module. Java service providers
compose adapters and reporting at runtime. Existing public package names are
retained where practical; source-governance helpers and application scenarios
belong to test sources.

## Acceptance evidence

Final source commit: `457c4daced169a6947e5ff32e78ae690b778340b`.
Commands ran from disposable copies under ${ATF_WORK_ROOT}/validation, with Maven
and browser caches outside the development/live checkouts. Temporary files
were also isolated per run. Every acceptance row has zero failures, errors
and skips; counts across profiles overlap and must not be summed as unique tests.

| Check | Reactor command | Executed cases | Evidence under ${ATF_WORK_ROOT}/runs |
|---|---|---|---|
| Local regressions, governance and packaging | `mvn -B -ntp verify` | 361 verification cases plus 11 native library cases = 372 | modules-acceptance-02.log |
| Selenium and Playwright browser parity | `mvn -B -ntp -Pbrowser test` | 102 browser cases plus 11 native cases = 113 | modules-browser-01.log |
| Native Allure integration | `mvn -B -ntp -Datf.test.suite=src/test/resources/suites/framework-allure.xml -Dreporting.engine=allure test` | 11 integration cases plus 11 native cases = 22 | modules-allure-01.log |
| Actual aggregate publication | `mvn -B -ntp -Paggregate test` | 361 verification cases plus 11 native cases = 372 | modules-aggregate-02.log |

The final local and aggregate copies match all 645 tracked source files at
the recorded commit. Browser and Allure runs used `6723060`; their runtime,
resources, build configuration and selected test sources match the final
version. The only later changes were the root consumer-migration text and two
governance sources, covered by the final local/aggregate reruns. Full differences
and hashes are recorded in modules-source-audit-457c4da.json.

The 57 governance cases include meaningful negative fixtures for Maven profiles,
coordinates and dependency cycles; source ownership and lexical shadow scopes;
service registration; Markdown references, anchors, literal examples and real
diagram fences. The language policy detects known Romanian prose remnants;
the maintained documentation was authored and reviewed in English.

## Artifact inspection

- All five modules package successfully. The four runtime JARs contain their
  owned classes and service descriptors; atf-tests contains zero production
  classes. No retired component or product-support leakage was found. JAR hashes
  are in modules-jar-audit-6723060.json; runtime sources are unchanged afterward.
- The aggregate copy produced
  `atf-tests/target/atf-core-aggregate-report/extent/ATFCoreAggregateExtentReport.html`
  and 362 passed Allure results: 361 cases plus the aggregate summary.
- The published Extent overview inspector found zero violations. Allure result
  timings were valid. Evidence: modules-aggregate-02-artifact-audit.log and
  modules-aggregate-02-allure-audit.json.

An earlier sandbox diagnostic run, modules-local-04, was stopped after restricted
temporary-file replacement and a stalled Java helper. It is explicitly marked
aborted and is not acceptance evidence. The successful runs above used dedicated
temporary directories and normal host execution permissions.

At this historical checkpoint, the desktop browser/CDP matrix still needed
separate verification. The [current register](README.md) records the later
F-008 evidence.

<a id="m-002"></a>
## M-002: Explicit API and verification module ownership

Status: VERIFIED within source relocation, component, package and independent consumer scope. Owner: API and source governance.
Priority 93 (impact 95 / exposure 92 / urgency 91).
Baseline quality 84 (correctness 91 / verification 82 / clarity 77).

- Extract the existing reusable API implementation and REST Assured dependencies into atf-api; preserve packages and behavior.
- Give code/documentation rules their own atf-governance module and default suite.
- Package helpers from main and keep annotated TestNG classes in test in both verification modules; retain the exact reviewed method inventory.
- Package product fixture data with its helpers; keep suite XML and governance inventory in test resources.
- Retain historical audit manifests under their original source identities and reject ambiguous duplicate validation owners.
- Update EN/RO guides, diagrams, execution owners and Living Markdown/HTML. Do not regenerate Atlas or change its renderer/RAG contracts.

Evidence: ${ATF_WORK_ROOT}/reviews/module-api-governance-20261128.
Acceptance requires clean relocated paired builds, preserved method and source identities, JAR/dependency inspection and relevant existing checks. Original diagnostic failures are retained separately from final qualification.

Delivered quality 96 (correctness 97 / verification 96 / clarity 95).
The source-bound module selections pass 333 governance, 373 framework-local and 42 native library cases. The 35 focused repair cases overlap the governance selection and are not added to those totals.

Seven JARs retain Java 11 bytecode and exclude all 113 existing annotated source types. The 35 API source files retain their original canonical bytes. A separate Maven consumer loads only Core/API ATF artifacts, with REST Assured/schema present and browser/Extent/Mockito absent; no HTTP or browser invocation.

Original diagnostic refusals remain in the external dossier, including stale source owners, dense README prose, missing whole-HTML review and the historical feedback-ID collision. Source guards were adapted to the new owners, without dropping checks. Final paired reactor runs and synchronization retain their own receipts.

<a id="m-003"></a>
## M-003: Owned module tests and concise Java namespaces

Status: VERIFIED within owned local, existing browser, package and independent-consumer scope. Owner: module architecture and API reuse.
Priority 93 (impact 94 / exposure 92 / urgency 90).
Baseline quality 84 (correctness 90 / verification 82 / clarity 79).

- Remove exact ai/core package segments from owned Java sources, reflection, services and maintained selections. Keep Maven/configuration identities stable.
- Relocate existing library tests and their private fixtures to their owning modules. Keep product helpers and retained journeys in atf-tests, with explicit cross-provider integration.
- Share Core verification helpers through a test-scoped tests classifier. Keep production JARs free of fixtures and Mockito.
- Govern all module suite owners, dependency scopes, package paths, naming and all 585 existing method identities. Retain negative controls and actionable repair hints.
- Qualify a foreign Core/API consumer, paired local builds and the affected existing browser/reporting selections. Preserve original failures and compare package contents.
- Update EN/RO documentation and Living Markdown/HTML. Preserve historical source identities; do not regenerate or render Atlas or add application E2E.

Evidence: ${ATF_WORK_ROOT}/reviews/module-package-20261128.
Closure requires source/method equivalence, explicit owner selections, independent reuse and original passing evidence before synchronization.

Browser diagnostics exposed stale Core namespace tag inference after migration.
Align live and fixture tag classification with exact current namespaces, retain
the represented UI grouping and verify unrelated prefixes as negative controls.

Delivered quality 96 (correctness 97 / verification 96 / clarity 95).
The paired default reactors pass 748 cases each, including 340 governance cases;
58 evidence-tool component cases pass in each edition. The existing browser
selection passes 286 cases including upstream checks, with 92 reporting and
11 cross-provider cases. The 322-case aggregate reactor produces a reader for
exactly 173 reporting-owned cases, with an explicit module scope.

All 594 original Java sources remain; two metadata-only report subjects replace
test-binary coupling. All 585 existing method identities and 113 class owners
are governed. The 35 API implementations match their original source after
namespace substitution. Independent API reuse builds and validates local
responses with two negative oracles, without HTTP or browser calls.

| Review axis | Score (1–100) | Evidence and limit |
|---|---:|---|
| Module ownership | 97 | Explicit owners, scoped suites and test-only fixtures |
| API reuse | 94 | Independent consumer; process-wide REST/configuration state remains |
| Code/test governance | 97 | Method/class inventories, dependency scopes and repair hints |
| Documentation | 96 | 55 reviewed EN/RO pairs, Living HTML/Markdown and owned commands |
| Test stability | 95 | Paired local runs and existing browser checks; remote application acceptance excluded |
| Portability | 95 | Windows paths with spaces/Unicode and LF/CRLF; other operating systems not rerun |

These are evidence-backed review judgments, not coverage percentages.
Original failed and aborted diagnostics remain separate from passing evidence.
Final paired acceptance, package inspection and synchronization retain their
own source-bound receipts in the external dossier.

<a id="m-004"></a>
## M-004: Consumer target isolation and coherent module artifacts

Status: VERIFIED within component, paired reactor and independent-consumer scope. Owner: API reuse and module governance.
Priority 92 (impact 94 / exposure 90 / urgency 90).
Baseline quality 88 (correctness 87 / verification 88 / clarity 90).

- Preserve the consuming framework's REST Assured base URI. Each API request must read its current configured target and retain that target independently of later changes.
- Keep readiness and authentication diagnostics generic; sample-product names belong to product support.
- Reject mismatched module parents, internal artifact versions and duplicate shared test dependencies, including inactive profiles and dependency management.
- Extend existing component cases with rejection, repair and caller-state controls. Preserve the existing methods, classes and application journeys.
- Qualify a parent-free consumer against the final Core/API packages, with request/response negative oracles and no HTTP calls.
- Review the same documentation facts in EN/RO; preserve unrelated published evidence and main_mcp. No Atlas or E2E expansion.

Evidence: ${ATF_WORK_ROOT}/reviews/module-reuse-20261128.
Closure requires original failing controls, repaired owned checks, paired qualification and final-package consumer evidence before synchronization.

Delivered quality 96 (correctness 97 / verification 96 / clarity 95).
Two original failing controls demonstrate caller URI mutation and undetected
internal version drift. The repaired selection passes 34 API and 121
architecture cases; these overlap the paired default reactors, which pass
748 cases each including 340 governance cases.

The parent-free consumer builds three ATF specifications and one caller
specification, checks target retention and inherited base-path behavior, and
passes three positive response contracts and three negative oracles. It makes
no HTTP/browser call. Accepted Core/API class and resource payloads match the
actual consumer dependencies; private test types remain outside production JARs.

The 585 method identities, 113 executable class owners, 596 Java files and
55 reviewed document pairs remain unchanged in number. No Atlas, browser or
application E2E selection ran. Other REST Assured defaults and Core configuration
remain shared; target isolation does not imply thread-local configuration.

| Review axis | Score (1–100) | Evidence and limit |
|---|---:|---|
| Module ownership | 97 | Existing owners retained; coherent parents, versions and test classifiers guarded |
| API reuse | 96 | Caller target preserved; shared configuration and other defaults remain |
| Code/test governance | 97 | Original rejection, repair controls and actionable version diagnostics |
| Documentation | 96 | Exact consumer boundaries and 55 reviewed EN/RO pairs |
| Test stability | 96 | Paired existing selections and independent negative controls; no remote acceptance |
| Portability | 95 | Independent Windows Unicode/space roots and LF/CRLF; other systems not rerun |

Scores are evidence-backed review judgments, not coverage percentages.
Final feedback-only checks and synchronization retain their own receipts.
Production source equivalence binds them to the complete reactor qualification.

<a id="m-005"></a>
## M-005: Bounded API polling and source-backed configuration guidance

Status: VERIFIED within local API/component, source and consumer scope. Owner: API execution and documentation governance.
Priority 90 (impact 91 / exposure 90 / urgency 88).
Baseline quality 90 (correctness 91 / verification 86 / clarity 92).

- Read polling configuration per invocation, reject invalid inputs before callbacks and cap sleeps to the remaining monotonic budget. Keep callback execution under caller-owned timeouts.
- Reject malformed API option booleans and invalid factory durations while preserving supported zero-delay factory behavior.
- Govern the API settings table against declared keys, classpath defaults, admission contracts and source owners, with precise diagnostics and repair controls.
- Compare the inspected ATF-J4/Whist source and documentation without executing its dirty checkout or importing platform scope.
- Preserve the method inventory, EN/RO structure and public runtime entry points. No Atlas, E2E expansion or emulators.

Evidence: ${ATF_WORK_ROOT}/reviews/module-api-packages-20261128.
Closure requires original negative controls, repaired components, paired reactor and final-package consumer evidence.

Delivered quality 97 (correctness 98 / verification 97 / clarity 96).
Five original failed invocations expose cached polling configuration, invalid
option admission and the absent application namespace rule. The repaired API
selection passes 29 cases and reporting value controls pass three cases.
After stale fixture identities and source links are repaired, 127 architecture/
documentation and two installed-registry cases pass. These selections overlap
the complete paired reactors, which pass 748 cases each with zero failures,
errors or skips. All 58 audit-tool components pass with three coherent identity epochs.

The foreign consumer passes six independent negative oracles, including invalid
current polling configuration, malformed options and null factory durations.
It also checks recovery and zero-delay compatibility without HTTP/browser calls.
The accepted packages preserve Java 11 bytecode and exclude private test types.
Polling bounds its scheduling and sleep; callback execution remains caller-owned.

### Source review of ATF-J4/Whist

Whist's inspected source is at de6441618b060ea408281d0b9b083330beb7b72f, with 7 captured
working changes. No Whist suite, platform, emulator or release/RAG workflow ran.
Its strongest transferable patterns are evaluation-local state, factual build
maps checked against declarations, and physical consumer JAR provenance.
This iteration applies those principles to API admission and settings facts.
It does not copy the game engine, platform surface or schema subset.

| Inspected contract axis | ATF_AI (1–100) | ATF-J4/Whist (1–100) |
|---|---:|---:|
| Module/source ownership | 97 | 96 |
| API/validation reuse | 97 | 97 |
| Code/package governance | 97 | 97 |
| Documentation clarity | 97 | 97 |
| Documented-source fact controls | 97 | 97 |
| Negative-oracle design | 97 | 98 |
| Evidence/provenance contracts | 96 | 98 |
| Relocatable-build design | 95 | 95 |

These are source-review judgments, not coverage, performance measurements or
a current Whist acceptance verdict. The external dossier preserves selected
source hashes, dirty-state scope, observations and remaining proof limits.
ATF_AI's current execution evidence and Whist's inspected contract design must
not be combined into one pass count or an unqualified overall ranking.

<a id="m-006"></a>
## M-006: Two application package families in atf-tests

Status: VERIFIED within package migration, owned selections and historical audit scope. Owner: application package ownership.
Priority 91 (impact 93 / exposure 90 / urgency 88).
Baseline quality 89 (correctness 92 / verification 87 / clarity 87).

- Keep only com.api and com.ui package families below com in both application source sets; distinguish product components, opt-in journeys and retained provider integration.
- Keep the installed-provider registry check in application integration: ServiceLoader requires both adapters. Neutral registry contracts stay in Core. Relocate the application lifecycle helper with its tests; replace the stale framework-only package description.
- Migrate exact class identities, selections, source paths, reviewed inventories and current source links together. Preserve captured historical identities and reject mixed epochs.
- Protect the package boundary through rejection/repair controls. Retain the same methods and application journeys; do not execute or add E2E flows.

Evidence: ${ATF_WORK_ROOT}/reviews/module-api-packages-20261128.
Closure requires a bijective identity/owner migration, native owned selections, historical audit controls and paired documentation checks.

Delivered quality 97 (correctness 98 / verification 97 / clarity 96).
All 18 Java moves are retained; 17 executable/support bodies are equivalent after
identity substitution and one package description is corrected. Method/class
inventories migrate bijectively at 585 methods and 113 owners. Main has 11 API
and 30 UI Java files; test has nine API and ten UI files. The registry remains
an installed-provider integration, preserving its real ServiceLoader dependency.

The package guard rejects a third family and validates its repair. All owned
default selections pass. Audit components retain legacy ai, previous flattened
and current application subjects without rewriting captured evidence.
The 55 document pairs remain aligned, including Living Markdown/HTML. Only
maintained source links in the Atlas coverage map changed; no Atlas generation,
renderer, RAG code or published reader changed. Final feedback-only checks and
synchronization retain separate runtime-bound receipts.

<a id="m-007"></a>
## M-007: Library-owned verification packages and API reuse boundaries

Status: VERIFIED within local source, packaged consumer and Extent component scope. Owner: module architecture and reusable API verification.
Priority 90 (impact 92 / exposure 90 / urgency 85).
Baseline quality 90 (correctness 94 / verification 88 / clarity 86).

- Align private API, Core, Selenium, reporting and governance checks with their module responsibility. Keep collocated provider tests where package access matters; preserve the same methods and module owners.
- Govern verification namespaces as well as main sources. Allow only the exact metadata-only UI reporting subject outside the reporting family, not an arbitrary UI test exemption.
- Update imports, suites, reflection, source routes, current report tags and reviewed identities together. Keep historical captured subjects intact.
- Verify reusable API behavior in an independent consumer without ATF parent, browser, Extent or private test fixtures. Preserve the intentional distinction between retry fallback and positive-header cap; document supported parsing honestly.
- Correct the Core package description and align all changed owner guides in EN/RO. Keep Atlas generation, E2E expansion and emulators outside this iteration.

Evidence: ${ATF_WORK_ROOT}/reviews/module-boundaries-20261128.
Closure requires negative/repaired governance, paired reactors, packaged isolation, foreign-consumer oracles and exact source/identity binding.

Delivered quality 98 (correctness 98 / verification 98 / clarity 97).
The 135 Java relocations preserve 585 method identities and 113 module owners.
Of the 134 executable/support bodies, 125 remain equivalent after identity
mapping and nine have explicitly reviewed import, source-route, oracle or tag
changes. The remaining move corrects a package description. The private reporting
guide follows its checks; all 55 document pairs retain the same hierarchy.

The original missing namespace control fails before repair. Later compiler and
documentation failures exposed a package-private shared fixture and stale source
routes. The first full reactors each retain two real failures: a negative fixture
no longer mutated its moved subject, and API prose exceeded the reading budget.
Those controls were repaired without suppressing findings. Final clean reactors
pass 748 cases per edition, including 34 API and 340 governance cases each.

All 18 existing local Extent rendering cases pass. The independent Maven consumer
passes seven negative oracles, three exact retry sequences and a public-facade
sequence without HTTP, browser or TestNG execution. Its initial low-level call
exposed the required active report step; that failed probe is retained separately.
The repaired caller owns the step lifecycle and preserves the original callback
exception. Numeric header fallback/cap behavior stays unchanged and documented.

Actual JAR inspection keeps all 173 private verification types outside production
artifacts. Source, suite, reflection and current tag migrations remain aligned;
historical native subjects are not rewritten. Atlas generation/rendering is not
invoked; only current source/document routes are maintained.

<a id="m-008"></a>
## M-008: Remove disposable workspace output after preserving proof

Status: VERIFIED at final publication through the bounded cleanup and preservation receipts. Owner: workspace retention and maintenance evidence.
Priority 85 (impact 85 / exposure 88 / urgency 80).
Baseline quality 91 (correctness 94 / verification 90 / clarity 88).

- Inventory the workspace without following reparse points. Distinguish maintained source, active evidence, pinned references, historical sealed dossiers and reproducible build output.
- Remove only owned disposable checkouts, compiled launchers, temporary output and empty abandoned source directories after original results and accepted JARs are retained.
- Preserve main_mcp, its reference HTML/CSS hierarchy, caches in use and all sealed historical evidence. Record retained areas and measured removals rather than equating deletion with maturity.
- Keep workspace indexes current, synchronize both branches and verify the published live artifacts remain unchanged.

Evidence: ${ATF_WORK_ROOT}/reviews/module-boundaries-20261128.
Closure requires a bounded cleanup receipt, unchanged prior seals, clean paired/live sources and source-bound synchronization.

Delivered quality 97 (correctness 98 / verification 97 / clarity 96).
The workspace inventory distinguishes source, current proof, sealed history,
pinned references and in-use dependencies. Cleanup removes only this iteration's
owned validation copies, compiled/temporary output and empty abandoned Java
directories after original XML and qualified JARs are retained. An already
captured XML file is referenced by digest instead of copied a second time.

The cleanup receipt records exact removed paths, file/byte totals and any retained
storage boundary. Final integrity checks bind clean EN/RO/live sources, prior
seals, both synchronized branches and the 25 preserved published live files.
main_mcp and its reference HTML/CSS remain available. Historical evidence and
usable caches are retained deliberately; age alone does not make them disposable.


<a id="m-009"></a>
## M-009: application subjects and owned framework contracts

Status: VERIFIED.
Owner: Core, adapters, governance and testing documentation.
Priority 88 (impact 90 / exposure 90 / urgency 80).
Baseline quality 80 (correctness 88 / verification 84 / clarity 66).

Four atf-tests classes protected framework contracts. The locator class mixed
two adapters and product pages. The action contract repeated try/finally for
context, action and validation inside the same method.

- Move neutral contracts to Core and native contracts to their own adapter.
- Keep provider comparisons in governance and product selectors in atf-tests.
- Preserve the 11 browser invocations and every existing oracle; update inventories and suites together.
- Use invocation-owned context, separate assertions and AfterMethod(alwaysRun=true); do not weaken expectations or budgets.
- Reject contracts without an application subject and absent/duplicated cleanup; provide repair hints.
- Preserve EN/RO documentation and diagrams, fixture packaging and synchronized publication.

The first baseline selection executes 45 cases; one cold Playwright startup
exceeds the existing 60-second cap before observation. Its original outcome
remains FAIL; the prepared-runtime rerun has separate evidence.
No E2E is added, no emulator is used and no Atlas is regenerated.

Evidence: `${ATF_WORK_ROOT}/reviews/test-ownership-20261130`.

Delivered quality 96 (correctness 96 / verification 96 / clarity 97).
The complete qualified reactors pass 763 cases per edition. The final action
fixture selection passes 30 per edition; its actual optional Extent replay also
passes 30, with 28 expected/observed/verdict narratives and all 26 input rows.
Native relocation proof matches the original 45 method/data invocations and
retains the 11 browser cases as 5 Selenium, 4 Playwright and 2 product selectors.

The fixture returns temporary report bindings before listener narration and
retains the original validation failure. Invocation cleanup remains hook-owned.
Semantic HTML inspection exposed inherited adapter-reflection labels; neutral
actions now use the existing delegation narrative and product selectors retain
their own steps. Final source guards and a fresh semantic replay are required
before synchronized publication; their native receipts bind the published source.

All 459 runtime class files remain identical to the baseline. The eight retained
JARs exclude 230 private verification class files from production; shared fixtures
remain in the Core tests classifier. Inventories contain 591 methods and 117
owners: two provider entry-point splits and four new framework checks, with no
new application journey. The 57 document pairs and 28 module/4 guide views retain
project-relative links, collapsed commands, horizontal maps and adjacent legends.

Original failures remain original: one baseline cold-start timeout, a missing
Reporter import, four governance failures per edition, an unquoted shell property
that executed zero tests and two owned Playwright timing failures under load.
The prepared 11-case rerun passes without changing budgets or oracles. This
qualifies the owned selection; cold-start reliability remains a disclosed limit,
rated 88/100. No public product acceptance, emulator or Atlas generation is claimed.

<a id="m-010"></a>
## M-010: explicit application validation boundaries

Status: VERIFIED. Owner: application validation, contract evidence and governance.
Priority 88 (impact 90 / exposure 90 / urgency 80).
Baseline quality 81 (correctness 88 / verification 86 / clarity 66).

Registration contract cases mixed setup, observations, assertion mechanics and recording state. API cases also embedded HTTP/schema/identity oracles. Preserve every existing condition and method while moving reusable oracles to application main helpers; keep UI journeys unchanged and do not add E2E or emulators.

- Retain the original 18 local component invocations and both existing selector cases.
- Check identity, HTTP, payload and schema counterexamples locally, with no GoRest request.
- Return temporary audit delegates before result narration; preserve failure identity and immutable recorded observations.
- Reject raw assertions in scenario classes with owned repair guidance, real negative controls and repaired examples.
- Review EN/RO documentation, source inventories, packaging and actual native outcomes before synchronization.

Evidence: `${ATF_WORK_ROOT}/reviews/validation-layer-20261130`.

Delivered quality 96 (correctness 96 / verification 95 / clarity 96).
Both complete reactors pass 768 cases without failures, errors or skips.
The 22 application component invocations retain the original 18 and add four
in-memory API counterexamples. Both existing native browser selector cases pass.
The API framework's 34 contracts also pass; public API write journeys are compiled,
not executed by this qualification.

Eight reusable validation helpers are packaged in application main. Private engine
doubles stay with annotated tests; 230 private verification class files stay out
of production JARs. All 416 class files across the five runtime libraries match
the baseline. The inventories retain all 591 original methods and now declare
596 methods and 118 executable owners.

The actual Extent report agrees with all 22 component outcomes. All eight
registration contracts retain expected/observed/verdict narration after their
temporary audit is returned. Named validation methods and immutable observations
are integration seams; a new reporting adapter is not part of this change.

The 57 paired documents and 28 module/4 guide views retain relative links,
horizontal diagrams, adjacent legends and collapsed commands. Governance rejects
direct and static assertion dependencies, verifies repaired examples and leaves
literal examples outside executable checks. Final paired guards are rerun after
this closure is recorded.

Original refusals are retained: the first two reactors reject the generic-looking
product API validation package. It moves under the user domain without weakening
the package guard. An unquoted Maven property executes zero selector tests; the
corrected invocation has its own passing two-case receipt. No E2E is added, no
emulator is used and no Atlas is generated.

<a id="m-011"></a>
## M-011: free static analysis and source-grounded triage

Status: VERIFIED. Owner: code quality, governance and report evidence.
Priority 88 (impact 90 / exposure 80 / urgency 95).
Baseline quality 67 (correctness 85 / verification 50 / clarity 60), measuring the audit process rather than product behavior.

Apply SpotBugs, PMD/CPD, ArchUnit and Checkstyle to a frozen source checkpoint. Keep native diagnostics and code-area scores distinct from tool usefulness; preserve initial refusals and review candidate findings against real contracts.

- Pin tool/config identities, include main and tests, and preserve original XML/HTML/SARIF.
- Treat missing input, missing reports and processing errors as incomplete analysis.
- Exercise SDK leakage and actual repair, plus version/scope/exclusion counterexamples with hints.
- Triage useful candidates into owned feedback; do not suppress a warning just to raise a score.
- Preserve EN/RO structure, relevant native tests and synchronized main/main_RO.

The initial SpotBugs invocation fails in a Unicode path before analysis. An independent Java process-launch probe confirms Omega becomes a question mark in the child argument on this Windows/JDK setup. An ASCII staging rerun is a separate qualification; it does not certify Unicode portability.

Evidence: `${ATF_WORK_ROOT}/reviews/static-analysis-20261201`.

Delivered quality 95 (correctness 94 / verification 96 / clarity 94), for the
analysis process. The complete EN reactor passes 772 cases; the RO selection
passes 387. The existing screenshot case passes separately with windows-1252.
Four new methods verify bytecode boundaries and audit configuration; no E2E,
emulator or runtime feature is added.

All seven module reports per analyzer are complete: SpotBugs 338, PMD
3437, Checkstyle 857 observations and CPD 3 groups. These counts
are review candidates, not defect totals or quality grades. Reviewed usefulness:
ArchUnit 96, SpotBugs 90, PMD 88, CPD 87, Checkstyle 86.

The existing fixture uses explicit UTF-8 and is reused by the screenshot case,
with an independent decoding oracle. Three unused imports are removed. Useful
assertions and deliberate null counterexamples remain intact. The first PMD
configuration retains its seven processing errors; the same LoosePackageCoupling
rule then receives an explicit scope, without a blanket suppression.

Two operator-aborted invocations are retained after detecting two Maven writers
in one snapshot, before tests. Replacement runs use isolated writers. The first
complete reactors reject unsorted inventories, technology ownership, a missing
RO alias and fixture data outside the language policy. Repairs preserve all
guards and counterexamples. The Unicode launch limitation remains explicit.
The new guide has four checked EN/RO desktop views; final paired guards follow
this documentary closure. Reports, sources and triage remain in the evidence
dossier; the analysis is not an automatic zero-warning gate.

<a id="m-012"></a>
## M-012: focused documentation governance responsibilities

Status: TODO. Owner: documentation governance.
Priority 68 (impact 70 / exposure 70 / urgency 60).
Baseline quality 82 (correctness 92 / verification 90 / clarity 60).

PMD identifies complexity in MarkdownDocumentationRules. Source review confirms
that technology ownership, readability and edition parity share one large helper.
Extract responsibilities gradually into their owning governance helpers while
preserving every rule and repair hint.

- Start with technology catalog validation; preserve the existing public API.
- Retain every negative control and repaired example, without reducing assertions.
- Compare native cases, active rules and EN/RO before and after extraction.
- Recheck with the same profile; the raw PMD count is not an acceptance criterion.

Evidence: `${ATF_WORK_ROOT}/reviews/static-analysis-20261201` (triage and frozen sources).

### Focused maintenance acceptance

- Keep the extraction in M-012 incremental: technology ownership, readability and edition parity need separate evaluators, unchanged diagnostics and the same invalid/repaired controls. Preserve the existing public facade.
- Review package cohesion separately from file length, including API client/validation and governance test helpers. Prefer semantic owners; any eight-type convention needs an explicit scope, reviewed exceptions and growth/substitution probes rather than mechanical moves.
- Move completed review narratives to durable owner guides or Git history after checking references and retention rules. Close the feedback-hygiene boundary when the active register and owner pages retain actionable gaps instead of repeated delivered scores and execution journals.

<a id="m-013"></a>
## M-013: maintained audit execution and native evidence contracts

Status: VERIFIED. Owner: quality audit and governance.
Priority 87 (impact 88 / exposure 86 / urgency 85).
Baseline quality 82 (correctness 90 / verification 80 / clarity 74).

The first tool comparison is reproducible through review-local scripts. Move the
stable execution and evidence requirements into the owning governance module.
Keep generic detectors in their tools and promote only justified ATF invariants.

- Run sequential native producers from frozen source with owned repair hints.
- Reject stale XML, wrong native scope, processing errors, skipped tests and drift.
- Check the actual runner classes, source and resolved tool identities.
- Preserve original failures and distinguish component fixtures from real tool runs.
- Review EN/RO, rerun relevant native tests and synchronize main/main_RO.

Evidence: `${ATF_WORK_ROOT}/reviews/quality-audit-process-20261201`.

Delivered quality 96 (correctness 97 / verification 97 / clarity 95), for maintained
audit execution. The real command completes four phases, verifies 21 pinned
methods and preserves 28 native analyzer reports. Observations are SpotBugs
372, PMD 3673, Checkstyle 858 and CPD 3 groups; they remain
advisory review candidates, not confirmed defect totals.

The complete RO reactor passes 789 cases at the repaired checkpoint. Current
governance passes 149, including 17 new audit component methods. The five runtime
libraries and application scenarios retain their existing sources; no E2E,
emulator or Atlas is added. Documentary closure receives separate paired guards.
All 58 document pairs retain current review hashes.

The real probe preserves the output directory's Omega character. UTF-8 inputs,
compiled bootstrap, source and eight resolved analyzer/plugin artifacts have
bound identities. Instructions, outcome meanings and limits use collapsed
examples; four desktop guide views are checked. Native findings remain separate
from TestNG results and Extent reports.

Original refusals remain: Windows read-only Git objects caused TestNG cleanup
configuration failures and skipped checks. The fixture returns ownership and
clears the attribute only inside its allocated temporary directory. A JVM
argument-file probe corrupted a Unicode name; data now travels through UTF-8
Properties and ASCII native arguments. The stopped probe remains unfinished,
without promotion to success. Downstream tool limits for some Unicode paths
remain explicit; there is no automatic conversion to an ASCII checkout.

M-012 remains accepted for focused documentation responsibilities. Generic
detectors stay in their tools; justified ATF invariants receive negative and
repaired controls without recreating equivalent detectors.

Final location calibration prefers a direct SpotBugs source line and labels a
class/member fallback explicitly. The original producers retain their captured
commit; the final parser is checked against unchanged real XML and native
component cases, with separate normalizer provenance.
