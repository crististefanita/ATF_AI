<a id="framework-testing"></a>
# Testing strategy

Choose the behavior to protect, its owning module and the smallest check that can
observe it. This strategy explains the proof; the [command cookbook](Testing_Commands.md)
owns execution recipes and the [test design guide](Test_Design_Best_Practices.md) owns test structure.

Verification uses a full JDK 21. Application modules retain their Java 11 target; the [governance library boundary](../governance/shared/README.md) requires Java 21 only in governance.

## Choose the proof boundary

Select by observable behavior rather than class names or the size of a suite.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Change["Behavior"] -->|belongs to| Owner["Module"]
    Owner -->|selects| Check["Smallest check"]
    Check -->|observes| Result["Actual result"]
    Result -->|supports| Proof["Claim"]
```

<details>
<summary>Legend: from a change to an observable claim</summary>

- Arrows show the review sequence, not runtime dependencies.
- The expected result comes from the contract; the observation comes from execution.
- The claim remains limited to the executed check and context.
- Add browser or deployment proof when the claimed behavior depends on that boundary.
- Negative cases verify the intended rejection and original cause; an arbitrary exception is insufficient.

</details>

| Proof boundary | Choose it for | Required observation | Limit |
|---|---|---|---|
| Unit | A policy, parser or validator | Expected value or exact rejection | No browser or application acceptance |
| Component | A module contract with controlled collaborators | Public result, call order and resource ownership | Collaborators do not prove an external system |
| Integration | Real collaboration between components | Actual exchanged state and failure propagation | Building dependencies alone proves no collaboration |
| Browser | Adapter interactions and page behavior | Actual page state, response and cleanup | Local pages do not establish deployment acceptance |
| Application journey | An existing target workflow | Independent business oracle on the configured deployment | Applies only to the executed scenario and context |

The existing TestNG XML suites select execution. These boundaries describe what
their results can establish; [module ownership](../Module_Test_Ownership.md) identifies the test owner.

<a id="test-design-contracts"></a>
## Three lanes, explicit proof

API and UI share configuration and reporting. API executes requests through its
own executor; UI delegates through the common UIEngine contract to one provider.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    API["API check"] -->|executes| Request["Request executor"]
    UI["UI check"] -->|delegates| Port["UIEngine"]
    Port -->|selects| PW["Playwright"]
    Port -->|selects| SE["Selenium"]
```

<details>
<summary>Legend: execution paths and provider alternatives</summary>

- Solid arrows mean execution or delegation; the provider branches are alternatives.
- API owns request budgets, retries and response assertions.
- Each UI adapter owns browser acquisition, interaction and release; one provider's result does not validate the other.
- Configuration and reporting support both paths; [Architecture](../Architecture.md) owns their dependency map.

</details>

| Lane | Design owner | Observable oracle | Proof limit |
|---|---|---|---|
| API | [Request executor](../../atf-api/src/main/java/com/api/client/ApiRequestExecutor.java) | Call order, retry budget and original failure | Local doubles do not prove GoRest behavior |
| Playwright | [Playwright provider](../../atf-playwright/src/main/java/com/ui/engine/playwright/PlaywrightProvider.java) | Acquired resources, page state and response | Collaborators do not prove Chromium behavior |
| Selenium | [Selenium provider](../../atf-selenium/src/main/java/com/ui/engine/selenium/SeleniumProvider.java) | Acquired resources, page state and response | Browser proof binds the selected binary, driver and typed CDP |

<a id="standalone-selection"></a>
<a id="governed-test-runs"></a>
## Standalone selection and receipts

Use the [standalone entry point](Testing_Commands.md#standalone-execution) from
the repository root of a committed checkout. Its trusted local catalog maps a
profile to fixed commands and hashed source anchors. Plan retrieval prints the
selection, and execution owns isolation and produces an ignored, uniquely identified
run bundle with README.md and run.json at its root.

- Unit and component profiles select existing focused contracts, and local and governance retain their maintained Java and Node selections.
- Coverage records execution counters, quality retains analyzer observations, and extent preserves native reporting acceptance.
- Browser execution is an explicit selection against controlled local fixtures with prepared real browsers.
- The all profile covers the maintained local axes. External/live suites and deployment use their explicit workflows.
- Read each gate's own status and native evidence. A failed, incomplete, blocked or skipped check supplies no passing proof.

The [artifact contract](../../artifacts/README.md#governed-test-runs) owns run
registration and retention. A terminal orchestration state describes the run, and
native results establish the limited claims of each independently scoped gate.

## Local baseline

The default reactor selects each library's owned local suite, independent
[governance](../../atf-governance/src/test/resources/suites/framework-governance.xml)
and the [application local suite](../../atf-tests/src/test/resources/suites/framework-local.xml).

- Library checks protect configuration, request execution, UI delegation and reporting contracts with local fixtures.
- Application component checks protect product behavior through its existing services, flows and validations.
- Governance checks supported source and documentation contracts, including negative inputs and real repairs.
- Browser-dependent and live application selections remain opt-in; dependency test classes are not selected implicitly.

Start with the changed owner's checks, then run the relevant complete selection.
Keep focused outcomes distinct from full qualification; [recipes](Testing_Commands.md#selective-checks)
and the [inventory policy](../governance/Code_And_Documentation_Policy.md#existing-test-quality) define their operational boundaries.

## Coverage supports review

[Java coverage](../quality/Test_Coverage.md) identifies lines and branches executed
by an explicit cohort. It does not establish assertion quality or test level.
Review the contract, independent oracle and collaborators before turning a counter
into a ToDo; keep each selection's evidence separate.

<a id="existing-product-e2e-audit"></a>
<a id="retained-product-ui-audit"></a>
## Application acceptance

Existing application journeys run only with explicit target configuration.
The [journey recipes](Testing_Commands.md#application-journeys) own prerequisites;
the [retained UI selection](Testing_Commands.md#retained-product-ui-audit) owns the existing scenario inventory.

| Lane | Preconditions | Acceptance oracle |
|---|---|---|
| API | Intended base.url.api and auth.token for writes | Actual response and required application state |
| UI | Intended base.url and a prepared desktop provider | Actual business state through the selected adapter |

- Local API fixtures do not call GoRest; missing write credentials can cause SKIP, which supplies no acceptance proof.
- Keep separate Playwright and Selenium histories; compare the same subjects without merging engine results.
- Session teardown releases the browser; application-data cleanup remains a separate obligation.

## Reporting acceptance

Action PASS records technical completion. Business PASS requires an independent
expected/actual comparison; a negative case passes when its intended rejection is observed.

- Reconcile native statuses, subjects, counts and attachments with the generated Extent reader.
- Preserve original failures and source identities; compilation, an empty selection or SKIP supplies no execution proof.
- The reporting aggregate covers its owned component selection; other modules retain their own Surefire results.
- A report describes the executed scope; controlled presentation inputs do not establish application behavior.

The [report contract](../../artifacts/reports/README.md#retained-ui-report-publication)
owns publication and retention. Use the [reporting recipes](Testing_Commands.md#reporting-acceptance)
for the selected integration and reader checks.

## Read the right detail

| Decision | Owner guide |
|---|---|
| Prepare browsers, configure a run or select commands | [Command cookbook](Testing_Commands.md) |
| Structure fixtures, services, flows and validations | [Readable test design](Test_Design_Best_Practices.md) |
| Locate source, tests and shared helpers | [Module ownership](../Module_Test_Ownership.md) |
| Prepare an isolated validation copy and retain evidence | [Development](../Development.md) |

Invoke the standalone entry point from the committed checkout and run manual native
recipes from the reactor root of a validation copy. Keep builds and caches in
isolation and retain collected receipts in `artifacts/runs/<unique-id>/`, following
the [artifact contract](../../artifacts/README.md). Retain the [living principles](../Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
when reviewing lifecycle, audit steps and business validations.
