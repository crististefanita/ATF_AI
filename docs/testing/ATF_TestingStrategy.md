<a id="framework-testing"></a>
# Testing strategy

Choose the evidence that matches the claim. Start with the narrowest observable behavior, then add browser or application proof when the claim crosses that boundary.

Use the [test matrix](#test-matrix) to find a selection, [run the checks](#run-the-checks) and [read the native evidence](#native-test-evidence).

[Commands](execution/Testing_Commands.md) select execution. [Test design](../governance/guides/practices/Test_Design_Best_Practices.md) explains fixtures, actions and independent assertions.

Verification uses a full JDK 21. Application modules retain their Java 11 target; the [governance library boundary](../governance/shared/README.md) requires Java 21 only in governance.

<a id="choose-the-proof-boundary"></a>
## Choose the proof boundary

Choose the smallest check that can observe the failure. Compare the observation with an independently defined expectation before deciding what the result proves.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Change["Change"] -->|selects| Check["Smallest check"]
    Check -->|observes| Comparison["Comparison"]
    Comparison -->|decides| Verdict["Scoped verdict"]
```

<details>
<summary><strong>Legend — choosing proof</strong></summary>

- The owning module selects the check that can observe the risk.
- A negative case passes when it observes the intended rejection. The verdict applies to the executed context.

</details>

<details>
<summary><strong>References — ownership and native proof</strong></summary>

[Module test ownership](Module_Test_Ownership.md) · [Read native test results](../quality/Review_Evidence.md#native-test-evidence)

</details>

| Proof boundary | Choose it for | Required observation | Limit |
|---|---|---|---|
| Unit | A policy, parser or validator | Expected value or exact rejection | Direct behavior only |
| Component | Module behavior with controlled collaborators | Public result, call order or resource ownership | Collaborators stand in for external systems |
| Integration | Real interaction between components | Exchanged state and failure propagation | The components actually connected |
| Browser | Adapter interaction and page behavior | Page state, response and cleanup | Local pages prove local behavior |
| Application journey | An existing target workflow | Independent business oracle on the configured deployment | The executed scenario and context |

TestNG XML selects classes. [Module test ownership](Module_Test_Ownership.md) identifies the test owner and shared fixtures.

<a id="test-matrix"></a>

## Test matrix

| Scope | Levels | Selection | Evidence |
| --- | --- | --- | --- |
| `atf-core` | Unit and component | `local`, or `unit` for direct rules | Native assertions for policy, configuration and lifecycle |
| `atf-governance` | Governance | Maven module selection below | Rule diagnostics for architecture, source and documentation |
| `atf-tests`, `atf-api` | Component | `component`, or native TestNG suite | Fixture-backed behavior and expected failures |
| `atf-playwright`, `atf-selenium` | Component and browser integration | `component` or `browser` | Controlled adapter contracts or native browser observations |
| `atf-reporting` | Component and integration | Native Extent selection below | TestNG results, receipt and HTML steps |
| Configured application | E2E acceptance | [Application journeys](execution/Testing_Commands.md#application-journeys) | Business assertions in the configured API or UI |

<a id="test-design-contracts"></a>
## Three lanes, explicit proof

API has its own request executor. UI calls share an engine contract and use the configured Playwright or Selenium provider.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Test["Test"] -->|API request| Request["Request executor"]
    Test -->|UI action| Actions["UIActions"]
    Actions -->|delegates| Port["UIEngine"]
    PW["Playwright"] -->|implements| Port
    SE["Selenium"] -->|implements| Port
```

<details>
<summary><strong>Legend — API and UI paths</strong></summary>

- API requests go straight to the executor. UI actions delegate to the common engine.
- The registry selects one adapter. Its evidence applies to that provider and session.

</details>

| Lane | Design owner | Observable oracle | Proof limit |
|---|---|---|---|
| API | [Request executor](../../atf-api/src/main/java/com/api/client/execution/ApiRequestExecutor.java) | Call order, retry budget and original failure | Local doubles do not prove GoRest behavior |
| Playwright | [Playwright provider](../../atf-playwright/src/main/java/com/ui/engine/playwright/PlaywrightProvider.java) | Acquired resources, page state and response | Collaborators do not prove Chromium behavior |
| Selenium | [Selenium provider](../../atf-selenium/src/main/java/com/ui/engine/selenium/SeleniumProvider.java) | Acquired resources, page state and response | Browser proof binds the selected binary, driver and typed CDP |

<a id="standalone-selection"></a>
<a id="governed-test-runs"></a>
## Standalone selection and receipts

Start with the [local classification](#local-test-classification) to choose the profile.

- **Unit or component** · Verify the changed contract at its smallest observable boundary.
- **All** · Run the default Java tests with JaCoCo, Node checks, quality audit and the native Extent aggregate.
- **Browser or application** · Select these explicitly when the claim needs that context.

Read the step verdict and preserve the original result. A failed, incomplete, blocked or skipped step gives no passing proof.

<a id="run-the-checks"></a>

### Run the checks

From the repository root, [preview the local test plan](execution/Testing_Commands.md#preview-local-plan). Run the standalone selection from a clean Git checkout containing the intended commit. Use the [standalone prerequisites](execution/Testing_Commands.md#standalone-execution) to prepare the tools.

<details>
<summary>Local selection and run verification</summary>

```powershell
node tools/testing/run.mjs local
node tools/testing/run.mjs component
node tools/testing/run.mjs --verify $runId
```

</details>

Set `$runId` to the identifier printed by the run before verifying its evidence. For an isolated change, use the [governance recipe](execution/Testing_Commands.md#selective-checks) or the [native Extent recipe](execution/Testing_Commands.md#reporting-acceptance) from the reactor root of a validation copy.

Prepare the selected browser and pin its runtime before `node tools/testing/run.mjs browser`. Use the [command cookbook](execution/Testing_Commands.md) for native API and UI selections, browser prerequisites and application acceptance.

<a id="read-the-evidence"></a>
<a id="native-test-evidence"></a>
### Native test evidence

[Read native test results](../quality/Review_Evidence.md#native-test-evidence) for reconciliation. The [artifact contract](../../artifacts/README.md#governed-test-runs) owns retention.

- Check the run ID, scope and assertions in the native result. Read the [artifact contract](../../artifacts/README.md) before opening the HTML report.
- Local browser fixtures prove provider behavior. Application acceptance requires the business selection and its own native result.
- Mark unexecuted selections `NOT RUN` and record the missing prerequisite. The [published reports](../../artifacts/reports/README.md) record scope and provenance.

## Local baseline

The default reactor selects each library's owned local suite, independent
[governance](../../atf-governance/src/test/resources/suites/framework-governance.xml)
and the [application local suite](../../atf-tests/src/test/resources/suites/framework-local.xml).

- Library checks protect configuration, request execution, UI delegation and reporting contracts with local fixtures.
- Application component checks protect product behavior through its existing services, flows and validations.
- Governance checks supported source and documentation contracts, including negative inputs and real repairs.
- Browser-dependent and live application selections remain opt-in; dependency test classes are not selected implicitly.

<a id="local-test-classification"></a>
### Class ownership and proof levels

The [source inventory](../../tools/testing/local-test-classification.json) covers
all 71 classes selected by the six default `framework-local.xml` suites. It
records each owning module, fully qualified class name and reason for its level.
Plan retrieval stops if the inventory and the default suites disagree.

| Axis | Reviewed selection | What to look for |
|---|---|---|
| Unit | 13 classes | Direct values and intentional rejections |
| Component | 58 classes | Controlled collaboration or a structural contract |
| Governance | Own suite in `atf-governance` | Architecture, source and documentation rules |

- Review the oracle and collaborators to assign a level. Keep classes that span both levels in the component axis.
- Structural contracts establish properties of source or configuration. Application behavior requires its own observations.
- `coverage/cohorts.json` assigns each Surefire test invocation to one axis using its owning module and class.
- `FailureAttachmentRegistryTest` explicitly owns two nested TestNG fixtures.
  The cohort record preserves the native class names and attributes both invocations
  to the owning component class. Each nested fixture needs an explicit inventory registration.

Start with the changed owner's checks, then run the relevant complete selection.
Keep focused outcomes distinct from full qualification; [recipes](execution/Testing_Commands.md#selective-checks)
and the [inventory policy](../governance/Code_And_Documentation_Policy.md#existing-test-quality) define their operational boundaries.

## Coverage supports review

[Java coverage](../quality/Test_Coverage.md) identifies lines and branches executed
by the Java selection. The cohort record counts actual test invocations by proof
level. Review the contract, independent oracle and collaborators before turning a
counter into a ToDo.

<a id="existing-product-e2e-audit"></a>
<a id="retained-product-ui-audit"></a>
## Application acceptance

Existing application journeys run only with explicit target configuration.
The [journey recipes](execution/Testing_Commands.md#application-journeys) own prerequisites;
the [retained UI selection](execution/Testing_Commands.md#retained-product-ui-audit) owns the existing scenario inventory.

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

The [local publication recipe](execution/Testing_Commands.md#publish-the-local-extent-reader)
curates the reporting aggregate from one `all` run with status `COMPLETE`. Its
tracked reader lives under `artifacts/reports/local/`.

The [report contract](../../artifacts/reports/README.md#retained-ui-report-publication)
owns publication and retention. Use the [reporting recipes](execution/Testing_Commands.md#reporting-acceptance)
for the selected integration and reader checks.

## Read the right detail

| Decision | Owner guide |
|---|---|
| Prepare browsers, configure a run or select commands | [Command cookbook](execution/Testing_Commands.md) |
| Structure fixtures, services, flows and validations | [Readable test design](../governance/guides/practices/Test_Design_Best_Practices.md) |
| Locate source, tests and shared helpers | [Module ownership](Module_Test_Ownership.md) |
| Prepare an isolated validation copy and retain evidence | [Development](execution/Development.md) |

Invoke the standalone entry point from the committed checkout and run manual native
recipes from the reactor root of a validation copy. Keep builds and caches in
isolation and retain collected receipts in `artifacts/runs/<unique-id>/`, following
the [artifact contract](../../artifacts/README.md). Retain the [living principles](../Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
when reviewing lifecycle, audit steps and business validations.
