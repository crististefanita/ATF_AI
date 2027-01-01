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

Use the [standalone prerequisites](execution/Testing_Commands.md#standalone-execution) to prepare the tools. Work from the repository root of a clean Git checkout containing the intended commit.

- **Local baseline.**
  [Preview or run the local profile](execution/Testing_Commands.md#preview-local-plan).
- **Component contract.** Use the
  [component recipe](execution/Testing_Commands.md#run-component-profile).
- **Receipt.** [Verify the evidence](execution/Testing_Commands.md#verify-run-evidence) against the
  intended profile, commit and exact selection.

For an isolated change, run the [governance recipe](execution/Testing_Commands.md#selective-checks) or
[native Extent recipe](execution/Testing_Commands.md#reporting-acceptance) from the reactor root of a
validation copy.

Prepare the selected browser and pin its runtime before `node tools/testing/run.mjs browser`. The
[command cookbook](execution/Testing_Commands.md) covers browser prerequisites, native API and UI
selections, and application acceptance.

<a id="read-the-evidence"></a>
<a id="native-test-evidence"></a>
### Native test evidence

Use the [native results guide](../quality/Review_Evidence.md#native-test-evidence) to reconcile the
evidence. The [artifact contract](../../artifacts/README.md#governed-test-runs) defines retention.

- Check the run ID, scope and assertions in the original result. Follow the
  [artifact contract](../../artifacts/README.md) before opening the HTML report.
- Use local browser fixtures to verify the provider's behavior. For application acceptance, use the
  business selection and its own native result.
- Mark an unexecuted selection `NOT RUN` and record the missing prerequisite. The
  [published reports](../../artifacts/reports/README.md) record scope and provenance.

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

The [source inventory](../../tools/testing/local-test-classification.json) covers all 71 classes selected
by the six default `framework-local.xml` suites. It records each class's owning module, fully qualified
name and reason for its classification. Plan retrieval stops if the inventory and the default suites
disagree.

| Axis | Reviewed selection | What to look for |
|---|---|---|
| Unit | 13 classes | Direct values and intentional rejections |
| Component | 58 classes | Controlled collaboration or a structural contract |
| Governance | Own suite in `atf-governance` | Architecture, source and documentation rules |

- **Classify the test.** Check its oracle and collaborators. Put classes that cover both unit and
  component behavior in the component axis.
- **Scope the claim.** Structural contracts establish properties of source or configuration. Observe
  application behavior through its own checks.
- **Attribute each invocation.** `coverage/cohorts.json` assigns each Surefire test invocation to one
  axis using its owning module and class.
- **Register nested fixtures explicitly.** `FailureAttachmentRegistryTest` owns two nested TestNG
  fixtures. The cohort record keeps their native class names and attributes both invocations to the
  owning component class. Each fixture needs its own inventory entry.

Start with checks for the changed owner, then run the relevant complete selection. The
[recipes](execution/Testing_Commands.md#selective-checks) and
[inventory policy](../governance/Code_And_Documentation_Policy.md#existing-test-quality) define the
evidence for focused checks and full qualification.

## Coverage supports review

[Java coverage](../quality/Test_Coverage.md) shows which lines and branches the Java selection executed.
The cohort record counts actual invocations at each proof level. Use those measurements to direct the
review, then examine the contract, independent oracle and collaborators before opening a ToDo.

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

An action `PASS` records technical completion. A business `PASS` requires an independent comparison of
the expected and observed result. A negative case passes when it shows the expected rejection.

- Match native statuses, subjects, counts and attachments to the generated Extent reader.
- Preserve the original failures and source identities. Use actual execution results as evidence.
  Compilation, an empty selection and `SKIP` provide no execution proof.
- Use the reporting aggregate for its owned component selection and each other module's Surefire results
  for its native outcomes.
- Read the report within the executed scope. Controlled presentation inputs support claims about
  presentation only.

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

Run standalone profiles from the clean checkout of the intended commit. Run manual native recipes from
the reactor root of a validation copy.

Keep builds and caches isolated. Keep collected receipts in `artifacts/runs/<unique-id>/` as specified by
the [artifact contract](../../artifacts/README.md). Consult the
[living principles](../Living_Architecture_UI_API_doc_v1_0.md#retained-principles) when reviewing
lifecycle, audit steps and business validations.
