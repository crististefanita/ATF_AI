<a id="source-and-test-contracts"></a>
# Source and test contracts

Use this guide to decide what to inspect when a test, source file or module changes. Each route links to its proof and owner. See the [policy overview](../Code_And_Documentation_Policy.md) for the full review workflow.

| Change | First check | Proof to retain |
|---|---|---|
| Behavior or test assertion | [Oracle and cleanup](#oracle-and-cleanup) | Observation, independent expectation and useful failure |
| Test selection or identity | [TestNG and inventory](#testng-and-inventory) | Suite, AST inventory and native result |
| Java source or dependency | [Executable contracts](#executable-code-contracts) | Owning source and compiler result |
| Module or package | [Verification ownership](#verification-source-ownership) | Class owner, suite and compiled consumers |

<a id="existing-test-quality"></a>
## Existing test quality

**GOV-DIAG-001** requires the observed evidence, failure meaning, repair hint, canonical owner and maintained recheck. Keep suggested causes separate from observations. Match the exact emitted rule and required detail in negative fixtures. Leave unknown findings unclassified. See [failure diagnostics](Failure_Diagnostics.md).

<a id="oracle-and-cleanup"></a>
### Oracle and cleanup

- **Oracle** · Name the behavior, observation, independent expectation and plausible wrong result.
- **External waits** · Bound process, network and browser waits. Identify the failed operation in the timeout.
- **Polling** · Check requested pauses and observation count. An exhausted budget stops pauses. Test callback cancellation separately.
- **Concurrency** · Use a bounded rendezvous. Record ordered identities and failures. Preserve timeout proof and cleanup.
- **Cleanup** · Restore changed properties, engine state and listeners after failure. Propagate unexpected exceptions.

Use actual observations. Copied strings, assertion-word counts, duplicate implementation calls and host scheduling latency can produce misleading oracles.

<a id="testng-and-inventory"></a>
### TestNG and inventory

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Suite["Suite XML"] -->|selects| Method["TestNG method"]
    Method -->|appears in| Inventory["AST inventory"]
    Method -->|yields| Native["Surefire XML"]
```

<details>
<summary><strong>Legend — declared identity and native result</strong></summary>

- Suite XML selects execution. The AST inventory stores declaring type, method name and parameter types.
- Surefire records invocations. Use the actual assertions and native result to evaluate behavior.

</details>

| Decision | Contract |
|---|---|
| Keep a test enabled | Omit `enabled` or use literal `true`. |
| Set repetitions | Omit `invocationCount` or use a positive integer literal. |
| Change a selection | Keep meaningful regressions reachable in maintained suites. |
| Change a signature | Update the sorted inventory and SHA-256 pin with the owning test. |

Parentheses are allowed for both literal forms. `SUITE-INVOCATIONS` rejects zero, negatives and indirect expressions such as named constants.

Mark opt-in application tests, reviewed nested or manual fixtures, and environment probes explicitly. Before updating the seal, review the signature change and the proof it adds or removes.

The [method inventory](../../../atf-governance/src/test/resources/governance/test-method-inventory.txt) and `TestMethodInventoryRules` protect source identities. `TEST-METHOD-REMOVED` points to a missing declaration. `TEST-METHOD-UNREGISTERED` points to a declaration absent from the inventory. Both route to the framework governance test.

The seal uses UTF-8 with CRLF normalized to LF. Preserve the digest through Git checkout conversion. Review metadata, whitespace and content changes with the source owner. Treat this check as source-level proof. Use native test results for execution and the controlled application workflow for acceptance.

<a id="executable-code-contracts"></a>
## Executable code contracts

<a id="explicit-imports-and-visible-dependencies"></a>
### Explicit imports and visible dependencies

- Name Java types and static members explicitly. The architecture guard rejects normal and static wildcards in declarations. It treats comments and string examples as data.
- Keep same-package references local. Remove redundant imports when editing the affected file. Review attribution and implementation-tree equivalence for import-only changes.
- Keep business logic with its owner. Module and vendor SDK boundaries apply to tests and renderers as well as runtime code.

<a id="english-source-and-comments"></a>
### English source and comments

| Review | Contract |
|---|---|
| Authored source | Use English for code, comments and diagnostic messages under the [source policy](../Code_And_Documentation_Policy.md#english-source-and-comments). |
| Documentation | English is canonical on `main`. The [edition contract](../Readme_Editions.md) translates documentation prose and diagram labels on `main_RO`. |
| External data | Preserve payloads, proper names and deliberate localization or negative fixtures in their original form. |

The scanner inspects code, comments and literals separately after Java Unicode translation. It rejects known Romanian markers and supports human review with a finite vocabulary.

Scope exceptions to the literal regions of the reviewed fixture files. Their identifiers, comments and authored diagnostics follow the English rule. Reject unused exceptions and blanket production exemptions. Review new external-language fixtures with their owner.

[JavaSourceScannerTest](../../../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java) checks the source and failing samples. Documentation checks cover the source requirement, README diagrams and compilable consumer examples. Local and aggregate suites list their owners.

<details>
<summary><strong>Run the source language and documentation checks</strong></summary>

Run from an isolated reactor copy.

```powershell
mvn -B -ntp -pl atf-governance -am "-Dtest=JavaSourceScannerTest,DocumentationGovernanceTest,DocumentationRootGovernanceTest,DocumentationEditionGovernanceTest,LivingPrinciplesGovernanceTest,DocumentationStructureGovernanceTest,FeedbackGovernanceTest,DocumentationPublicationGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

<a id="visibility-and-execution"></a>
### Visibility and execution

| Concern | Owner or check |
|---|---|
| Source inventory | Include legal `target` and `artifacts` package segments inside owned source trees. |
| Fixed pauses | Use `ApiSleeper`, `UiSleeper` or `AtfTestWaiter` through the owning facade. |
| Console publication | Use `ConsoleLogger`. |
| Interrupt handling | Restore the current thread flag in `InterruptedException` handling. Recheck with execution. |

Treat structural matches as source evidence. Review intentional executor and future contracts with their owner before any exception.

<a id="reporting-scope"></a>
### Reporting scope

- **Runtime** · `reporting.engine` accepts `extent`.
- **Aggregate** · The engine accepts `extent` or explicit disablement.
- **History** · Collectors preserve original external formats, counts and verdicts. Dependency, source and command guards reject retired Allure integration and unsupported values.

See the [Extent publication guide](../../../artifacts/reports/README.md#publish-local-extent) for the native reader and its receipt.

Keep each proof table under its named heading. Governance Kit scopes visible tables to the explicit anchor and its heading. ATF_AI checks suite routes and exit codes inside that section.

<a id="maintainability-and-exceptions"></a>
## Maintainability and exceptions

| Decision | What to retain |
|---|---|
| Review cohesion or growth | Source location, method/class/resource measurement and impact on the owning contract |
| Allow a scoped exception | Exact inventory, owner, issue, repair criterion and expiry or review trigger |
| Close an exception | Source removal, observed acceptance or expiry |
| Reject an exception | Stale record or widened scope |

Keep the threshold when growth alone is the justification. Use the [parent POM](../../../pom.xml) and actual compiler behavior to verify Java compatibility.

<a id="verification-source-ownership"></a>
## Verification source ownership

| Location | Ownership |
|---|---|
| `atf-api` | REST Assured and JSON Schema implementation. Core, browser and reporting adapters stay independent of it. |
| Library `src/test/java` | Verification and private fixtures for the owning module |
| `atf-tests` main | Product helpers, data and schemas. Product data uses `src/main/resources`. |
| `atf-governance` main | Reusable source and test rules |

- **GOV-MODULE-001** · Keep TestNG `@Test` classes in test under their reviewed owner. Review source, suite, [method inventory](../../../atf-governance/src/test/resources/governance/test-method-inventory.txt), [class owners](../../../atf-governance/src/test/resources/governance/test-class-owners.txt) and digest together when moving a test. Preserve its proof.
- **GOV-PACKAGE-001** · Match Java declarations to their source paths. Omit exact `ai` and `core` package segments. Update imports, reflection, services and selections together, then recompile consumers.
- **Shared fixtures** · Use the Core `tests` classifier, `test-jar` type and test scope. Keep Mockito test-scoped. See [test ownership](../../testing/Module_Test_Ownership.md).

<a id="artifact-versions-and-consumer-isolation"></a>
### Artifact versions and consumer isolation

- **GOV-MODULE-002** · Align module parents and explicit internal versions with the reactor checkpoint. Check direct and managed dependencies in every profile, including test classifiers. Remove duplicate Core test dependencies. See [artifact coherence](../../testing/Module_Test_Ownership.md#coherent-artifact-versions).
- **API-REUSE-001** · Preserve the consumer’s global REST Assured base URI. Bind the current target on each request. Component checks cover changed or blank configuration and retained specifications. Keep readiness diagnostics product-neutral. See [consumer isolation](../../../atf-api/README.md#request-target-isolation).

<a id="application-sources-and-verification-packages"></a>
### Application sources and verification packages

- **GOV-APP-PACKAGES-001** · Use `com.api` or `com.ui` in `atf-tests`. Keep product components and opt-in journeys distinct from provider integration. Review `ServiceLoader` providers as runtime dependencies. Migrate namespace identities one-to-one across methods, owners and historical audit records. See the [package map](../../../atf-tests/README.md#package-map).
- **DOC-API-CONFIG-001** · List each canonical API setting once with its source default, admitted relation and owner. Runtime checks prove admission. Documentation checks verify the actual table and repair hints. See [API settings](../../../atf-api/README.md#api-settings-and-wait-boundaries).
- **GOV-VERIFICATION-PACKAGES-001** · Keep private tests and fixtures in their owning package families with exact segment boundaries. Co-locate provider internals when package access is intentional. Reporting’s sole UI exception is the metadata-only `UiReportSubject`. The guard rejects annotated methods and other types. See the [verification package map](../../testing/Module_Test_Ownership.md#verification-package-map).

<a id="verification-package-disclosures"></a>
<a id="collapsed-verification-package-details"></a>
## Collapsed verification-package details

**DOC-PACKAGE-DISCLOSURE-001** keeps the `verification-packages` anchor directly before a default-closed detail in the six library and governance guides. Preserve the owner link and private fixture boundary. Keep the application API/UI map and selection decisions visible.

<a id="application-validation"></a>
## Application validation

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Scenario["Scenario"] -->|calls| Action["Action"]
    Action -->|returns| Observation["Result"]
    Observation -->|feeds| Validation["Validation"]
    Validation -->|decides| Verdict["Verdict"]
```

<details>
<summary><strong>Legend — behavior and the independent oracle</strong></summary>

- The scenario names the input and action. The fixture owns resources for each invocation.
- A named validation compares the result to its expectation and preserves the original failure.

</details>

- **TEST-DESIGN-001** · Show input, action and verdict. Release resources per invocation.
- **TEST-DESIGN-002** · Keep assertion, HTTP and schema oracles in named validation helpers. Preserve real counterexamples and the original failure.

The action fixture uses `BeforeMethod` and `AfterMethod(alwaysRun=true)` with an actual close. The guard rejects `AfterTest` for this role and duplicated cleanup.

**Component example** · [RegistrationValidationContractTest](../../../atf-tests/src/test/java/com/ui/tests/component/RegistrationValidationContractTest.java) drives a sequence of observed messages through [RegistrationValidation](../../../atf-tests/src/main/java/com/ui/support/validation/RegistrationValidation.java). It checks the timeout assertion when the expected phone error never appears.

Use the [test design guide](practices/Test_Design_Best_Practices.md), [application subject rule](../../testing/Module_Test_Ownership.md#application-test-subjects) and [validation contract](practices/Test_Design_Best_Practices.md#application-validation-layer) for source placement, audit bindings and the reporting seam. The `APPLICATION-VALIDATION-LAYER` hint points to the owning rule.
