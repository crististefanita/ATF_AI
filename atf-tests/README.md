# atf-tests

This module owns API/UI helpers and application checks. Library contracts stay
with their owners; structural adapter comparisons belong to
[governance](../atf-governance/README.md).

<a id="overview"></a>
<a id="at-a-glance"></a>
## At a glance

| Decision | Contract |
|---|---|
| Result | Product support and application checks |
| Consumer boundary | Library components stay in their owners; journeys need explicit selection |
| Verify | [Local suite](src/test/resources/suites/framework-local.xml): Product components |

<a id="module-technologies"></a>
<details>
<summary><strong>Technology stack — roles and Maven scopes</strong></summary>

| Technology | Role in this module | Maven scope |
|---|---|---|
| [Core](../atf-core/README.md) | Neutral contracts, configuration and lifecycle | `compile` |
| [API](../atf-api/README.md) | Reusable HTTP execution and response assertions | `compile` |
| [Playwright adapter](../atf-playwright/README.md) | Provider composition and browser verification | `test` |
| [Selenium adapter](../atf-selenium/README.md) | Provider composition and browser verification | `test` |
| [Reporting backend](../atf-reporting/README.md) | Optional Extent integration checks | `test` |
| Lombok | Compile-time generated accessors and logging | `provided` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Shared private verification helpers | `test` |
| Mockito | Isolated collaborator substitution in owned tests | `test` |

`compile` supplies compilation and runtime APIs; `runtime` adds the execution binding. `provided` is compiler support; `test` stays in private module verification. The [module POM](pom.xml) owns direct declarations and inherited versions; transitive dependencies are not duplicated here.

Coordinates: `com.ai:atf-tests:1.0.0`. The [parent](../pom.xml) sets the Java 11 target.

</details>

<a id="module-boundary"></a>
### Module boundary

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Local["Application components"] -->|verifies| Product["Product helpers"]
    Journeys["Existing journeys"] -->|exercises| Product
    Selectors["Invoice selectors"] -->|locates| Pages["Product pages"]
```

<details>
<summary><strong>Legend: responsibility and execution boundary</strong></summary>

- Arrows run from checks to the collaborators they use.
- Application components and journeys use product helpers; selector checks protect application pages.
- Local inputs qualify components, while application journeys require their deployment and identities and remain explicitly selected.

</details>


## Ownership

| Source root | Responsibility |
|---|---|
| [API support](src/main/java/com/api/support) | Product endpoints, models, factories and steps |
| [UI support](src/main/java/com/ui/support) | Product pages, workflows, evidence and assertions |
| [Main resources](src/main/resources/tests) | Product JSON data and schema fixtures |
| [Annotated tests](../docs/testing/Module_Test_Ownership.md#responsibilities) | Existing application checks |
| [Selections](src/test/resources/suites) | Product components, browser selectors and UI subset |

Helpers are packaged from main; annotated TestNG classes execute from test.
Core/API are compile dependencies. Browser/reporting adapters, Mockito and the
shared Core test JAR are test dependencies and do not enter the product helper JAR.

See [module test ownership](../docs/testing/Module_Test_Ownership.md) for the complete map.

## Package map

Both Java source sets have only two families below com: api and ui.
The packages describe application responsibility, not the module's build phase.

| Package | Main sources | Test sources |
|---|---|---|
| com.api.support | Product endpoints, data, steps and validation | None |
| com.api.tests | Lifecycle support under lifecycle | Existing API journeys and lifecycle demonstrations |
| com.api.tests.component | None | Local validation counterexamples without HTTP requests |
| com.ui.support | Product pages, actions, evidence and validation | None |
| com.ui.tests | Shared application-test support | Existing UI journeys |
| com.ui.tests.component | None | Product component checks with local inputs |

The [application-subject rule](../docs/testing/Module_Test_Ownership.md#application-test-subjects)
rejects tests that use only framework types.
[Invoice selectors](src/test/java/com/ui/tests/component/InvoiceSelectorContractTest.java)
use product pages and stay here, with both providers on the classpath.


<a id="validation-boundaries"></a>
## Validation boundaries

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Test["Test intent"] -->|invokes| Act["Action / service"]
    Act -->|observes| Observe["Observation"]
    Observe -->|checks| Validate["Validation"]
```

<details>
<summary><strong>Legend: scenario and validation ownership</strong></summary>

- Arrows show scenario intent, execution, observed state and owned validation.
- Product validation helpers stay in main; annotated cases and private engine doubles stay in test.

</details>

API cases call UserValidation; UI cases use product and contract validators. ValidationAudit records subject evidence and restores the invocation reporter. See the [test design guide](../docs/governance/guides/practices/Test_Design_Best_Practices.md#application-validation-layer) for the exact owners and lifecycle.

## Execution

<details>
<summary><strong>Run the existing owned selections from an isolated reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -pl atf-tests -am "-Datf.test.suite=src/test/resources/suites/framework-ui.xml" test
```

</details>

The default selects four product component classes. The browser selection
retains the two existing invoice-selector checks.
Library-local checks run in their upstream owner modules, not through this suite.

Application journeys remain explicit class selections. They need configured
URLs/accounts and can create data; local results do not establish application acceptance.
The [retained UI audit](../docs/testing/Testing.md#retained-product-ui-audit) keeps its
existing subjects and original evidence identities.

## Evidence and maintenance

Actions record completion; validations supply expected/actual business evidence
and a terminal verdict. A negative scenario passes only when its rejection
oracle succeeds. The [living principles](../docs/Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
retain the explicit application-data cleanup boundary.

Preserve each run's exact source, selection, native outcomes and artifacts outside
the source checkout. [Testing](../docs/testing/Testing.md) owns strategy;
[feedback](../docs/feedback/README.md) records accepted work and bounded closure.
