# Modular architecture feedback

Only pending module work belongs here. Stable responsibilities live in
[module ownership](../Module_Test_Ownership.md), [documentation rule owners](../governance/Code_And_Documentation_Policy.md#documentation-rule-owners)
and the [audit guide](../quality/Static_Analysis.md). Original completed reviews remain in Git.

<a id="m-014"></a>
## M-014: calibrated portable review adoption

Status: TODO. Owner: governance and documentation.
Priority 64 (impact 70 / exposure 60 / urgency 55).
Baseline quality 86 (correctness 90 / verification 85 / clarity 82).

Portable findings retain explicit metrics and structured source identities.
J1 calibration distinguishes its owned style and cohesion baselines from pending
presentation recommendations. The [adoption contract](../governance/Portable_Review_Adoption.md)
keeps target decisions separate from the source-review verdict.

- Resolve the remaining J1 presentation recommendations against its approved
  policy; gate adoption still needs target-owned tests and source-bound decisions.
- Qualify another OS and target build/runtime behavior before broad portability
  claims. Source-only CLI qualification across Java language levels does not
  establish dependency resolution, reactor compatibility or application behavior.
- Maven roots outside src and rendering need separate qualification; syntax
  inspection does not establish dependencies or application behavior.
- Close this item after those boundaries and target-owner adoption qualify
  without weakening existing controls.

Evidence: `${ATF_WORK_ROOT}/reviews/execution-owner-20261202`.

<a id="m-016"></a>
## M-016: separate the remaining documentation rule responsibilities

Status: TODO. Owner: documentation governance.
Priority 63 (impact 70 / exposure 60 / urgency 50).
Baseline quality 85 (correctness 92 / verification 88 / clarity 72).

Pending boundary: project-specific cross-document orchestration and the retained
Living HTML contract still share the local policy facade. Common traversal,
Markdown interpretation and reusable evaluators now belong to the shared-library
candidate; [M-019](#m-019) tracks its native qualification.

- Separate local orchestration from the Living HTML policy when independently
  justified, preserving callers, diagnostic tokens, observations and recheck hints.
- Keep fixture orchestration separate from the evaluator; preserve existing
  executable identities, negative cases and repaired controls. Include formatted
  prose and literal/comment counterexamples when changing interpretation rules.
- Qualify source ownership, directory budgets and EN/RO guidance together.
  Do not raise limits or introduce a generic rule router to accommodate a move.
- Close after each retained responsibility has a named owner and independent
  focused proof, with unchanged acceptance of the maintained documents.

Evidence: `${ATF_WORK_ROOT}/reviews/execution-owner-20261202`.

<a id="m-018"></a>
## M-018: classify the remaining local test inventory

Status: TODO. Owner: test owners and governance.
Priority 65 (impact 70 / exposure 65 / urgency 55).
Baseline quality 85 (correctness 95 / verification 80 / clarity 80).

The default Maven suites include several proof boundaries. The focused
unit and component profiles classify selected existing contracts. The complete
local profile retains its mixed scope.

- Review the remaining [test owners](../Module_Test_Ownership.md) against their fixtures, collaborators and independent oracles.
- Reconcile each approved classification with the executed class and method inventory. Preserve parameterized cases and negative assertions.
- Close when coverage and test counts can be compared on the same reviewed cohort without duplicate counting or unowned classifications.

Evidence owner: [governed test runs](../testing/Testing.md#governed-test-runs).

<details>
<summary>Retained routes for completed module decisions</summary>
<a id="m-017"></a>
<a id="m-017-local-api-collection-validation-oracles"></a>


<a id="acceptance-evidence"></a>
<a id="artifact-inspection"></a>
<a id="criterii-pentru-mentenanță-focalizată"></a>
<a id="dovezi-de-acceptanță"></a>
<a id="feedback-privind-arhitectura-modulară"></a>
<a id="focused-maintenance-acceptance"></a>
<a id="inspectarea-artefactelor"></a>
<a id="m-001-extract-independent-runtime-artifacts"></a>
<a id="m-001-extragerea-artefactelor-de-execuție-independente"></a>
<a id="m-002"></a>
<a id="m-002-explicit-api-and-verification-module-ownership"></a>
<a id="m-002-responsabilități-explicite-pentru-modulele-api-și-de-verificare"></a>
<a id="m-003"></a>
<a id="m-003-owned-module-tests-and-concise-java-namespaces"></a>
<a id="m-003-teste-deținute-de-module-și-pachete-java-concise"></a>
<a id="m-004"></a>
<a id="m-004-consumer-target-isolation-and-coherent-module-artifacts"></a>
<a id="m-004-izolarea-țintei-consumatorului-și-artefacte-de-module-coerente"></a>
<a id="m-005"></a>
<a id="m-005-bounded-api-polling-and-source-backed-configuration-guidance"></a>
<a id="m-005-polling-api-limitat-și-ghid-de-configurare-bazat-pe-sursă"></a>
<a id="m-006"></a>
<a id="m-006-două-familii-de-pachete-ale-aplicației-în-atf-tests"></a>
<a id="m-006-two-application-package-families-in-atf-tests"></a>
<a id="m-007"></a>
<a id="m-007-library-owned-verification-packages-and-api-reuse-boundaries"></a>
<a id="m-007-pachete-de-verificare-ale-bibliotecilor-și-limitele-reutilizării-api"></a>
<a id="m-008"></a>
<a id="m-008-eliminarea-rezultatului-regenerabil-după-păstrarea-dovezilor"></a>
<a id="m-008-remove-disposable-workspace-output-after-preserving-proof"></a>
<a id="m-009"></a>
<a id="m-009-application-subjects-and-owned-framework-contracts"></a>
<a id="m-009-subiecte-ale-aplicației-și-contracte-de-framework-cu-proprietari-clari"></a>
<a id="m-010"></a>
<a id="m-010-explicit-application-validation-boundaries"></a>
<a id="m-010-limite-explicite-pentru-validarea-aplicației"></a>
<a id="m-011"></a>
<a id="m-011-analiză-statică-gratuită-și-triere-pe-codul-real"></a>
<a id="m-011-free-static-analysis-and-source-grounded-triage"></a>
<a id="m-012"></a>
<a id="m-012-focused-documentation-governance-responsibilities"></a>
<a id="m-012-responsabilități-clare-în-guvernanța-documentației"></a>
<a id="m-013"></a>
<a id="m-013-execuție-menținută-a-auditului-și-contracte-pentru-dovezile-native"></a>
<a id="m-013-maintained-audit-execution-and-native-evidence-contracts"></a>
<a id="modular-architecture-feedback"></a>
<a id="revizuirea-surselor-atf-j4whist"></a>
<a id="source-review-of-atf-j4whist"></a>

| Decision area | Stable owner |
|---|---|
| Collection-validation proof | [API contract](../../atf-api/README.md#collection-validation) |
| Module and application boundaries | [Ownership map](../Module_Test_Ownership.md) |
| API client and validation | [API contract](../../atf-api/README.md) |
| Documentation evaluator extraction | [Rule owners](../governance/Code_And_Documentation_Policy.md#documentation-rule-owners) |
| Native audit execution | [Audit guide](../quality/Static_Analysis.md) |
| Feedback retention | [Lifecycle policy](../governance/Code_And_Documentation_Policy.md#feedback-assessment) |

These compatibility targets preserve incoming links. They route to maintained
contracts; they do not relabel a historical execution as current acceptance.

<a id="m-015"></a>
<a id="m-015-governed-story-directories-and-diagrams"></a>
<a id="m-015-poveste-directoare-și-diagrame-guvernate"></a>

</details>

<a id="m-019"></a>
## M-019 — Shared governance acceptance

Qualify the pinned shared library through all retained source, architecture, documentation and quality-report fixtures. Preserve TestNG identities and application Java 11 targets; require Java 21 only in governance. Confirm one compiler task for each admitted source-analysis batch, immutable facts and rejection/repair of renamed copied engines.

Native report parsing must preserve processing failures, exact testcase totals, frozen source ownership and complete main/test inventories. The [shared contract](../governance/shared/README.md) owns the mechanism/policy boundary. Retire this pending item only after real native qualification and paired documentation review.
