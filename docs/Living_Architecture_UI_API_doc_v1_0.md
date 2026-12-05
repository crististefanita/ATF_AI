<a id="living-architecture"></a>
# Living architecture: UI and API contracts

This guide retains the useful v1.0 architecture principles and reconciles them
with the current modular code: configuration, observations, validations and evidence.
The [HTML companion](Living_Architecture_UI_API_doc_v1_0.html) carries the same content;
Markdown is canonical, identified in HTML by its SHA-256 digest.

## 1) Responsibilities and owner guides

Seven Maven modules separate shared contracts, REST execution, the two UI adapters,
reporting, governance and application checks. Public packages follow responsibilities:
`com.support`, `com.ui`, `com.api`, `com.reporting` and `com.atf.governance`.
[Architecture](architecture/Architecture.md) owns the dependency map.

| Reader question | Owner guide |
|---|---|
| Which library can I reuse? | [Modules and boundaries](architecture/Architecture.md) |
| What does a test selection prove? | [Testing strategy](testing/Testing.md) |
| Where are commands and browser preparation? | [Execution recipes](testing/execution/Testing_Commands.md) |
| How do flows and validations stay separate? | [Test design](governance/guides/practices/Test_Design_Best_Practices.md) |
| Who preserves reports and results? | [Report publication](../artifacts/reports/README.md) |
| Which obligations remain open? | [Feedback](feedback/README.md) and the principle matrix below |

Module guides own implementation detail. The documentary Atlas remains outside
the Maven reactor; this document is not an Atlas or a fresh execution receipt.

<a id="configuration"></a>
## 2) Configuration before resource acquisition

- [ConfigManager](../atf-core/src/main/java/com/support/config/ConfigManager.java)
  loads `framework.properties` from the classpath or the explicit file selected
  by the JVM property of that name. Individual JVM properties take precedence.
- Required access uses `require(key)`; optional access uses `get(key, default)`.
  Typed option owners handle parsing and validation.
- [Core](../atf-core/README.md#validated-ui-configuration-and-cleanup) validates
  UI options before provider acquisition. Invalid or ambiguous selection does
  not authorize a silent engine change.
- Paths derive from the reactor root, packaged resources or explicit caller
  inputs; examples do not assume the author's machine location.

Effective defaults belong to the [configuration file](../atf-core/src/main/resources/framework.properties).
The [API guide](../atf-api/README.md) explains authentication, polling and retries;
the [reporting guide](../atf-reporting/README.md) explains optional Extent.
Those catalogs are not duplicated here. `BaseTestAPI` skips write-oriented
readiness when the token is absent; a SKIP is not application acceptance.

<details>
<summary><strong>Selected defaults checked against the packaged configuration</strong></summary>

The complete file and typed option owners define the configuration contract.
These literals are a source-checked orientation sample, not execution evidence.

```properties defaults
ui.engine=playwright
ui.headless=true
ui.wait.timeout.seconds=20
api.wait.timeout.seconds=10
api.rate.limit.max.retries=2
auth.token=
reporting.engine=extent
reports.dir=target/reports
```

</details>

<a id="ui-execution"></a>
## 3) UI: action, observation, validation

Application flows use UIActions. The selected provider executes the operation;
validation compares observed state with an independent expectation.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Flow["Flow"] -->|calls| Actions["UIActions"]
    Actions -->|delegates| Engine["UIEngine"]
    Engine -->|reads| State["State"]
    State -->|input to| Validate["Validation"]
```

<details>
<summary><strong>Legend: UI calls and verdict ownership</strong></summary>

- Arrows show delegation and the observation reaching validation, not Maven dependencies.
- UIEngine represents the Playwright or Selenium provider; application pages and rules stay with the consumer.
- UIActions records the action; validation owns the expected/actual comparison and business verdict.
- Configuration, setup and reporting are omitted to keep the diagram's question focused.

</details>

| Decision | Current contract |
|---|---|
| UI waiting | Selenium uses facade waits; Playwright declares native auto-wait |
| Observing a condition | WaitUtils bounds observation; the action or validation owns FAIL |
| Expected rejection | The test passes only when that rejection is independently observed |
| Browser lifecycle | BaseTestUI owns the class-scoped engine and always-run teardown |
| Engine parity | The same 16 methods are selected; each engine needs its own native results |

Locators describe observable elements; a constructed ID does not prove persisted
state. Password/secret-labelled inputs are reported as `[REDACTED]` while the
original value reaches the browser. The classification does not sanitize
arbitrary fields or SDK exception text; inspect the generated evidence.

<a id="api-execution"></a>
## 4) API: transport separate from acceptance

The service owns the relative endpoint; ApiActions wraps the supplied call,
retry policy and details, while ApiClient executes the request. The validator
receives the actual response without deriving its expectation from the sent request.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Steps["Steps"] -->|coordinate| Service["Service"]
    Service -->|calls| HTTP["HTTP call"]
    HTTP -->|returns| Response["Response"]
    Response -->|input to| Validate["Validator"]
```

<details>
<summary><strong>Legend: HTTP response and application acceptance</strong></summary>

- Arrows follow orchestration and the observed response; HTTP execution groups ApiActions and ApiClient.
- Product services and models belong to the consumer; atf-api stays reusable without a browser.
- A response arriving does not prove correct content: the validator compares status, schema or expected values.
- Authentication, polling and cleanup have their own limits and are not hidden branches in this diagram.

</details>

- Polling and rate-limit retries have distinct policies; expiry is not success,
  and repeating a write does not prove that the operation was safe to repeat.
- Negative authentication and payload fixtures remain explicit; do not replace
  them with valid data just to obtain a green result.
- Data factories avoid collisions; fixtures declare lifecycle and cleanup.
  Successful registration does not establish subsequent deletion.

<a id="reporting"></a>
## 5) Auditable steps and outcome truth

TestNG owns the test outcome. The Core listener delegates reporting lifecycle
to the backend; atf-reporting owns Extent implementation, sessions, attachments
and finalization. Application steps do not control start/end/flush.

- StepLogger requires an active step for details and verdicts; nested scopes
  return to their parent. Closing an unfinished StepScope does not imply PASS.
- An action records intent and technical observation; a Validate step explains
  the expectation, actual value and assertion. Do not infer success from a screenshot.
- The original failure remains visible; failure and final-state screenshots
  serve distinct purposes. A missing attachment does not change the verdict.
- Core can run without a backend. An absent provider, invalid configuration
  and an adapter diagnostic are distinct conditions.

[Reporting](../atf-reporting/README.md) owns the publication contract;
[preserved reports](../artifacts/reports/README.md) bind the Extent reader to
executed source, selection and native XML. Source inspection is not live acceptance.

<a id="canonical-rules"></a>
## 6) Retained principles and explicit limits

`MAINTAINED` identifies a current owner and an existing check; it declares
neither execution nor complete coverage. `PARTIAL` retains an unfulfilled obligation.
**LD-11 remains PARTIAL:** `ACCOUNT_DELETION_NOT_IMPLEMENTED`; demo tests create
accounts without deletion. Documentation reorganization does not close that limit.

<a id="retained-principles"></a>
### The twelve principles and their checks

<details>
<summary><strong>Principle matrix: implementation, verification and proof boundary</strong></summary>

| ID | Retained intent | Implementation | Existing checks | State | Proof boundary |
|---|---|---|---|---|---|
| LD-01 | One configuration owner; use required/optional typed access. | [ConfigManager](../atf-core/src/main/java/com/support/config/ConfigManager.java) | [Configuration loading](../atf-core/src/test/java/com/support/config/ConfigManagerFileContractTest.java) | MAINTAINED | Source-owned precedence and validation; caller credentials and environment availability remain separate. |
| LD-02 | Application interactions use UIActions; provider engines own capabilities, not business decisions. | [UIActions](../atf-core/src/main/java/com/ui/support/actions/UIActions.java) | [Engine delegation](../atf-core/src/test/java/com/ui/contract/UiEngineDelegationContractTest.java) | MAINTAINED | Technical engine tests may call the interface directly; application scenarios may not branch on vendor SDKs. |
| LD-03 | Selenium uses facade waits; Playwright supplies native auto-wait capability. | [UiActionWait](../atf-core/src/main/java/com/ui/support/actions/UiActionWait.java) | [Action and input parity](../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java) | MAINTAINED | Both wait paths have component contracts; native browser and product outcomes need separate execution. |
| LD-04 | WaitUtils observes bounded conditions and does not independently emit FAIL. | [WaitUtils](../atf-core/src/main/java/com/ui/support/wait/WaitUtils.java) | [Bounded wait regressions](../atf-core/src/test/java/com/ui/contract/WaitUtilsContractTest.java) | MAINTAINED | WaitUtils does not emit FAIL; the enclosing action/validation owns the verdict. A polling timeout is not success. |
| LD-05 | Validations compare independent actual values with expected business conditions in explicit Validate steps. | [Registration validation](../atf-tests/src/main/java/com/ui/support/validation/RegistrationValidation.java) and [Profile validation](../atf-tests/src/main/java/com/ui/support/validation/ProfileAccountValidation.java) | [Registration validation contracts](../atf-tests/src/test/java/com/ui/tests/component/RegistrationValidationContractTest.java) | MAINTAINED | Expected/actual details and one terminal verdict explain the assertion; action completion alone does not establish business success. |
| LD-06 | The listener owns test lifecycle and preserves the actual failure outside an action step. | [Reporting listener](../atf-reporting/src/main/java/com/reporting/listener/ReportingTestListener.java) and [BaseTestUI](../atf-core/src/main/java/com/ui/runtime/BaseTestUI.java) | [Listener failures](../atf-reporting/src/test/java/com/reporting/contract/lifecycle/TestListenerFailureContractTest.java) | MAINTAINED | Class setup/teardown are configuration evidence, not product tests; preserve the original failure scope. |
| LD-07 | Details need an active step, one terminal verdict and supported nested depth. | [StepLogger](../atf-core/src/main/java/com/reporting/StepLogger.java) and [StepScope](../atf-core/src/main/java/com/reporting/step/StepScope.java) | [Step lifecycle regressions](../atf-core/src/test/java/com/reporting/step/StepLoggerContractTest.java) | MAINTAINED | Nested actions must return to their validation scope; closing an unfinished scope is not an implicit PASS. |
| LD-08 | One failing-step stacktrace and listener-owned failure attachments at test level. | [UI screenshot handler](../atf-core/src/main/java/com/ui/reporting/UiScreenshotFailureHandler.java) and [Failure attachment registry](../atf-core/src/main/java/com/reporting/attachment/FailureAttachmentRegistry.java) | [Failure attachment contracts](../atf-reporting/src/test/java/com/reporting/contract/attachment/FailureAttachmentRegistryTest.java) | MAINTAINED | Configured final-state capture is distinct from a failure screenshot; missing attachments do not convert a failure into success. |
| LD-09 | Neutral evidence facade; Reporting owns adapters and lifecycle. | [ReportingManager](../atf-core/src/main/java/com/reporting/ReportingManager.java) and [Default backend](../atf-reporting/src/main/java/com/reporting/DefaultReportingBackend.java) | [Reporting manager contracts](../atf-reporting/src/test/java/com/reporting/contract/regression/ReportingManagerSessionContractTest.java) | MAINTAINED | Missing backend, invalid configuration and adapter diagnostics remain distinct; no universal silent fallback. |
| LD-10 | Unique factory data, method-order independence and explicit shared-fixture lifecycle. | [UserDataFactory](../atf-tests/src/main/java/com/ui/support/factory/UserDataFactory.java) and [Profile component](../atf-tests/src/main/java/com/ui/support/component/ProfileAccountComponent.java) | [Registration submission contracts](../atf-tests/src/test/java/com/ui/tests/component/RegistrationSubmissionContractTest.java) | MAINTAINED | Malformed-data counterexamples remain valid; class-scoped account/profile fixtures only read account state. |
| LD-11 | Cleanup of created application data remains mandatory and must have its own observable contract. | [RegistrationService](../atf-tests/src/main/java/com/ui/support/service/RegistrationService.java) and [Profile component](../atf-tests/src/main/java/com/ui/support/component/ProfileAccountComponent.java) | [Registration submission contracts](../atf-tests/src/test/java/com/ui/tests/component/RegistrationSubmissionContractTest.java) | PARTIAL | ACCOUNT_DELETION_NOT_IMPLEMENTED: demo tests create accounts without deletion; submission checks do not prove cleanup. |
| LD-12 | Select the same retained scenarios through configuration for Playwright and Selenium. | [UIEngineRegistry](../atf-core/src/main/java/com/ui/engine/UiEngineRegistry.java) | [Registration scenarios](../atf-tests/src/test/java/com/ui/tests/RegistrationTests.java), [Account scenarios](../atf-tests/src/test/java/com/ui/tests/AccountAuthenticatedAreaTests.java) and [Profile scenarios](../atf-tests/src/test/java/com/ui/tests/ProfileContactAddressMemoryTests.java) | MAINTAINED | SAME_RETAINED_SCENARIOS: both engines select the same 16 methods; only native results and application observations prove execution. |

</details>

[Principle governance](../atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java)
checks identities, source owners, states and the HTML projection. It does not
certify semantic completeness or an external application's outcome.

<a id="living-refresh"></a>
## 7) Maintaining this document

1. Check the claim against its source and owned test; retain the counterexample.
2. Update Markdown and its translated edition; explain diagrams through bullets in closed legends.
3. Regenerate HTML from Markdown, check the digest, sections and matrix, then inspect rendering.
4. Run relevant selections and update feedback only for demonstrated criteria.

The filename retains its historical v1.0 lineage, not a library version.
Old rules requiring a single step depth, a mandatory backend and no native
waiting are superseded by the current contracts above. The original history remains in Git.

<details>
<summary><strong>Compatibility with historical document targets</strong></summary>

<a id="approach"></a>
<a id="ownership-map"></a>
<a id="configuration-precedence"></a>
<a id="ui-configuration"></a>
<a id="api-report-configuration"></a>
<a id="architecture-diagrams"></a>
<a id="module-dependencies"></a>
<a id="configuration-boundary"></a>
<a id="ui-interactions"></a>
<a id="bounded-waits"></a>
<a id="validation-layer"></a>
<a id="api-orchestration"></a>
<a id="step-contract"></a>
<a id="module-constraints"></a>
<a id="reporting-ui-flow"></a>
<a id="reporting-api-flow"></a>
<a id="test-lifecycle"></a>
<a id="ui-screenshots"></a>
<a id="api-lifecycle"></a>
<a id="report-node-model"></a>
<a id="reporting-engines"></a>
<a id="console-and-details"></a>
<a id="test-organization"></a>
<a id="ui-scenarios"></a>
<a id="api-scenarios"></a>
<a id="test-data-and-auth"></a>
<a id="test-oracles"></a>
<a id="delivery"></a>
<a id="historical-reconciliation"></a>
<a id="verification-map"></a>

Earlier targets remain resolvable. Use the current sections and owner guides
above; obsolete implementation copies are not retained here.

</details>
