# Framework feedback and TODOs

This register routes pending work. Stable rules belong to owner guides; completed
reviews belong to [captured artifacts](../quality/Review_Evidence.md).
The [report guide](../../artifacts/reports/README.md) owns execution-report retention.

<a id="active-todos"></a>
## Active TODOs

| ID | Finding | Owner | Priority (1-100) | Quality (1-100) | Status | Closure evidence |
|---|---|---|---:|---:|---|---|
| M-019 | Qualify shared governance ownership and batched source analysis | Governance | 88 | 90 | TODO | [Native acceptance](Module_Architecture.md#m-019) |
| M-018 | Reconcile the remaining local test inventory by proof boundary | Test owners | 65 | 85 | TODO | [Classification criteria](Module_Architecture.md#m-018) |
| M-014 | Qualify J1 adoption and remaining portability boundaries | Governance | 64 | 94 | TODO | [Observable criteria](Module_Architecture.md#m-014) |
| M-016 | Separate remaining documentation rule responsibilities | Documentation governance | 63 | 91 | TODO | [Extraction criteria](Module_Architecture.md#m-016) |

The register tracks framework governance, stability and documentation gaps.
Each pending item has an owner and observable closure criteria.

<a id="verified-corrections"></a>
## Verified corrections

Stable rules belong to their owner guides. [Captured reviews](../quality/Review_Evidence.md)
preserve completed history; this register retains pending work and closure criteria.

Response rejection and report language classification are qualified in their owner guides.
[API validation](../../atf-api/README.md#collection-validation) · [Extent reporting](../../artifacts/reports/README.md)

Governed test execution and run retention are owned by the [testing strategy](../testing/Testing.md#governed-test-runs).

<a id="recording-and-closing-feedback"></a>
## Recording and closing feedback

1. Record a small reproducer, expected behavior, observation and responsible owner.
2. Keep priority and quality separate using the [assessment rubric](../governance/Code_And_Documentation_Policy.md#feedback-assessment).
3. Retain the original failure, qualify the repair and state the proof boundary.
4. Promote stable rules to owner documentation and retire the completed ToDo.
5. Preserve incoming links and source-bound evidence before removing old prose.

An empty active register keeps its table header and exactly one standalone
empty-state declaration outside fences. It means no accepted item is pending;
it does not certify defect-free code or complete a PARTIAL living principle.

<details>
<summary>Compatibility routes for earlier feedback sections</summary>

<a id="assessment-rubric-and-evidence-locations"></a>
<a id="criterii-de-evaluare-și-locațiile-dovezilor"></a>
<a id="current-maintenance-scope"></a>
<a id="feedback-și-todo-uri-pentru-framework"></a>
<a id="framework-feedback-and-todos"></a>
<a id="limitele-mentenanței-curente"></a>

Use the [assessment and lifecycle owner](../governance/Code_And_Documentation_Policy.md#feedback-assessment)
for stable rules. Original ratings and execution journals remain in Git history.

</details>
