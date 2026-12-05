<a id="readable-test-design"></a>
# Readable test design

A test explains its input, action and acceptance criterion. The fixture owns
context; services and flows express product operations; validations explain the
observed result. Use only the layers the subject needs.
[Testing strategy](../../../testing/Testing.md) selects the proof boundary;
[module ownership](../../../testing/Module_Test_Ownership.md) selects its owner.

<a id="purpose-before-mechanics"></a>
## Purpose before mechanics

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Fixture["Context"] -->|prepares| Test["Test"]
    Test -->|invokes| Flow["Action"]
    Flow -->|observes| State["Result"]
    State -->|supplies| Validate["Validation"]
    Validate -->|records| Verdict["Evidence"]
```

<details>
<summary><strong>Legend: responsibility and evidence</strong></summary>

- Arrows show verification order.
- Action may be a direct call, a service operation or a flow; the observed result stays separate from its expected value.
- The fixture precedes the action and releases context when the invocation ends.
- The flow supplies observations; validation compares them with an independent expected result.
- Reporting preserves the verdict and limits rather than replacing the oracle.

</details>

<a id="layers-with-a-reason"></a>
## Layers with a reason

| Layer | Responsibility | Project example |
|---|---|---|
| Test | Intent, data and visible oracle | [Action contract](../../../../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java) |
| Fixture / data | Context, collaborators and release | [Audit fixture](../../../../atf-core/src/test/java/com/ui/contract/support/UiActionAuditFixture.java) |
| Service / actions | Application operations | [Registration service](../../../../atf-tests/src/main/java/com/ui/support/service/RegistrationService.java) |
| Flow / component | Compose steps that belong together | [Profile flow](../../../../atf-tests/src/main/java/com/ui/support/component/ProfileAccountComponent.java) |
| Page | Localize and describe interactions | [Account page](../../../../atf-tests/src/main/java/com/ui/support/pages/AccountPage.java) |
| Validation | Expected/observed and useful diagnostics | [Audit assertions](../../../../atf-core/src/test/java/com/ui/contract/support/UiActionAuditAssertions.java) |

Pages retain locators and operations; tests or validations own the business
verdict. This separation follows [Selenium page-object guidance](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/).
A small library contract can use fixture and assertions directly; an additional
flow class helps when it expresses real composition.

<a id="invocation-lifecycle"></a>
## Invocation lifecycle

Use `@BeforeMethod` for each invocation context and
`@AfterMethod(alwaysRun = true)` for release, including after failure or skip.
`@AfterTest` covers the XML `<test>` block rather than one invocation. See
[TestNG annotation semantics](https://testng.org/annotations.html).

This excerpt comes from the [executable contract](../../../../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java):

```java
@BeforeMethod(alwaysRun = true)
public void prepareActionContext() { fixture = new UiActionAuditFixture(); }

@AfterMethod(alwaysRun = true)
public void releaseActionContext() {
    UiActionAuditFixture owned = fixture;
    fixture = null;
    if (owned != null) owned.close();
}
```

The fixture closes idempotently and attempts every owned cleanup operation.
Its first action saves the invocation logger after listener setup.
The validation boundary returns the recorder before listeners publish their
observations, including when an assertion fails; the original failure is retained.

The synthetic-rejection case is acknowledged after validation and before the
listener verdict; the hook remains the fallback for intermediate failures. A
real assertion failure remains a native failure. Never empty the oracle to pass.

Current selections are sequential. A fixture field does not certify parallel
execution. Playwright Java recommends isolated browser contexts and clear thread
ownership; see [Java runner integration](https://playwright.dev/java/docs/test-runners).
Selenium recommends [isolated state and owned drivers](https://www.selenium.dev/documentation/test_practices/encouraged/avoid_sharing_state/).
The adapters retain their current session policy.

<a id="small-tests-explicit-oracles"></a>
## Small tests, explicit oracles

The existing input-audit body states preparation, action and validation:

```java
UiActionInputCase input = new UiActionInputCase(caseId, selector, description, valueKind, sensitive, autoWait);
fixture.givenInput(input.autoWait, null);
fixture.type(input.selector, input.description, input.value);
fixture.validate(() -> UiActionAuditAssertions.acceptedInput(fixture, input));
```

- Compare values, ordering, event counts and the identity of the original cause.
- A negative case passes when the correct rejection is observed; an arbitrary exception is insufficient.
- Report narratives describe the executed subject. Neutral action checks use delegation metadata; product selectors do not inherit adapter-reflection claims.
- Preserve null, empty, sensitive and ordinary inputs; data does not replace assertions.
- Move resource mechanics into fixtures. Use try-with-resources or try/finally there when lexical lifetime requires it.
- A style rule does not forbid dedicated tests of cleanup behavior.

<a id="verification-and-hints"></a>
## Verification and hints

Governance checks the application subject and scoped action-contract lifecycle.
It rejects marker imports, absent cleanup, AfterTest used as invocation release
and duplicated finally blocks in the owned contract body. Negative controls are
repaired and checked again. These structural rules complement assertion review
and native outcomes; they do not independently certify test meaning.

<details>
<summary><strong>Run the relevant existing checks</strong></summary>

```powershell
mvn -B -ntp -pl atf-core -am "-Dtest=UiEngineActionContractTest,UiActionAuditFixtureTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-governance -am "-Dtest=FrameworkArchitectureGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

This guide calibrates official guidance against project code, without introducing
E2E journeys, emulators or universal rules for every kind of test.

<a id="application-validation-layer"></a>
## Application validation layer

Requirement TEST-DESIGN-002: application test classes describe inputs, actions
and named validations. Low-level TestNG assertions, HTTP predicates and schemas
belong to the application's validation helpers in main. Keep their original
conditions, failure identity and negative examples when extracting them.

| Responsibility | Maintained owner |
|---|---|
| API product acceptance | [UserValidation](../../../../atf-tests/src/main/java/com/api/support/user/validation/UserValidation.java) |
| Registration audit oracles | [RegistrationContractValidation](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/RegistrationContractValidation.java) |
| Submission data and copy invariants | [RegistrationSubmissionValidation](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/RegistrationSubmissionValidation.java) |
| Invoice evidence and exact selectors | [Evidence](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/InvoiceContractValidation.java), [selectors](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/InvoiceSelectorValidation.java) |
| Temporary subject audit | [ValidationAudit](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/ValidationAudit.java) |

The product validator is the subject of a component contract. Its contract
validator independently checks observations, polling bounds, cause identity and
recorded verdicts. Nested engine doubles remain private to their executable
test class; reusable product validation helpers stay in main, without Core test
classifier imports or Mockito dependencies.

For example, the registration contract supplies the operation and observation:

```java
audit.verify(() -> {
    validation.assertPasswordErrorContains("longer than 6");
    verify.passwordMessage(audit, engine);
});
```

ValidationAudit captures the invocation logger after listener setup. Its verify
boundary runs the real oracles and restores reporting before result listeners,
including assertion failure; AfterMethod remains the fallback. Returned event,
detail and failure lists are immutable copies, suitable for a later adapter.

Named validation methods provide the reporting seam. An adapter can decorate
those entry points or consume recorded observations; validations do not import
Extent, construct HTML or start application flows. Existing API response checks
continue through ResponseValidator and its current reporting facade.

Governance rejects direct assertion dependencies in annotated atf-tests classes,
including static imports; comments and examples are not executable checks.
Its hint points here and requires a repaired counterexample. Structural separation
does not prove an oracle: local component checks must reject wrong evidence.

<a id="small-boundaries-useful-failures"></a>
## Small boundaries, useful failures

Requirement TEST-DESIGN-003: extract a responsibility while preserving its
acceptance boundary and rejection evidence. Fewer lines are a review signal,
not permission to hide assertions, merge statements or add an empty execute wrapper.

| Decision | Keep visible | Existing proof |
|---|---|---|
| Test orchestration | Input, action and named validation | Application validation-layer guard |
| Reusable capability | Real callers and correct dependencies | Module ownership and compilation |
| Invalid observation | Rejected condition and useful actual value | Local identity counterexamples |

The assigned-identity validator requires a response and a non-null ID; zero and
negative IDs remain accepted at that boundary. The positive-identity validator
also requires a value greater than zero. Missing data must produce an assertion
explaining the observation, rather than a dereference exception.

The existing [identity contract](../../../../atf-tests/src/test/java/com/api/tests/component/UserValidationContractTest.java)
exercises assigned, absent, zero and negative IDs with in-memory responses.
It also verifies the original response, body and schema acceptance boundaries.
These are component checks, not evidence of live API acceptance.

The source guard recognizes TestNG Assert/Assertion/SoftAssert, Hamcrest
MatcherAssert, the owned HTTP/schema validators and Java assert statements.
Qualified names and static imports remain dependencies when formatted with
whitespace; comments and string examples remain outside this rule.

Keep private artificial collaborators beside the contract when they require
test-only dependencies. Introduce a service or flow for real operations or
composition; use a validator for the independent expected/observed comparison.
The [static-analysis process](../../../quality/Static_Analysis.md) supplies size and
duplication candidates for review, without treating line counts as correctness.

<a id="additional-e2e-decision"></a>
## Proof before an additional journey

An additional E2E needs a named business gap that the existing journeys and
lower-level checks cannot establish. Record the target, identities, observable
result and cleanup before selecting that execution boundary.

The existing registration submission contracts now challenge both factory routes
with a required-field failure. They verify the original cause, no later field
writes and zero submissions, without a browser. That proves local stop behavior;
the existing journeys remain responsible for real registration and profile state.

Keep the gap and proof plan in [feedback](../../../feedback/README.md).
Add a journey after reviewing the gap and controlled environment, then update
the executable inventory, owning suite and EN/RO guidance together.

[Local API collection validation](../../../../atf-api/README.md#collection-validation)
illustrates this model: the test names the condition, the fixture builds the
response and the observer checks diagnostics, order and step closure. A negative
case repairs its input or expectation and then proves acceptance. Compare declared
sizes and values with the result; do not calculate the expectation through the
function under test. Reporting cleanup belongs to @AfterMethod(alwaysRun = true).
