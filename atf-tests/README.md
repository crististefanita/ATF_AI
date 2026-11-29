# atf-tests

## Overview

Application-owned API/UI helpers and existing application checks live here.
Library component tests belong to their library; [governance](../atf-governance/README.md)
has a separate owner. The remaining provider integration checks compose both adapters.

<a id="module-technologies"></a>
<details>
<summary>Technologies — roles and Maven scopes</summary>

| Technology | Role in this module | Maven scope |
|---|---|---|
| [Core](../atf-core/README.md) | Neutral contracts, configuration and lifecycle | `compile` |
| [API](../atf-api/README.md) | Reusable HTTP execution and response assertions | `compile` |
| [Playwright adapter](../atf-playwright/README.md) | Provider composition and browser verification | `test` |
| [Selenium adapter](../atf-selenium/README.md) | Provider composition and browser verification | `test` |
| [Reporting backend](../atf-reporting/README.md) | Optional Extent integration checks | `test` |
| Lombok | Compile-time generated accessors and logging | `provided` |
| [Core fixtures](../docs/Module_Test_Ownership.md) | Shared private verification helpers | `test` |
| Mockito | Isolated collaborator substitution in owned tests | `test` |

`compile` supplies compilation and runtime APIs; `runtime` adds the execution binding. `provided` is compiler support; `test` stays in private module verification. The [module POM](pom.xml) owns direct declarations and inherited versions; transitive dependencies are not duplicated here.

Coordinates: `com.ai:atf-tests:1.0.0`. The [parent](../pom.xml) sets the Java 11 target.

</details>

<a id="module-boundary"></a>
### Module boundary

```mermaid
flowchart LR
    Product["Product helpers"] --> Local["Application components"]
    Product --> Journeys["Existing journeys"]
    Providers["Browser adapters"] --> Integration["Provider integration"]
```

<details>
<summary>Legend: responsibility and execution boundary</summary>

Arrows show which collaborators a check observes. Component checks use local
inputs; integration checks deliberately compare providers. Existing application
journeys require their deployment and identities and remain explicitly selected.

</details>


## Ownership

| Source root | Responsibility |
|---|---|
| [API support](src/main/java/com/api/support) | Product endpoints, models, factories and steps |
| [UI support](src/main/java/com/ui/support) | Product pages, workflows, evidence and assertions |
| [Main resources](src/main/resources/tests) | Product JSON data and schema fixtures |
| [Annotated tests](../docs/Module_Test_Ownership.md#responsibilities) | Existing application and cross-provider checks |
| [Selections](src/test/resources/suites) | Local product/integration, browser parity and UI subset |

Helpers are packaged from main; annotated TestNG classes execute from test.
Core/API are compile dependencies. Browser/reporting adapters, Mockito and the
shared Core test JAR are test dependencies and do not enter the product helper JAR.

See [module test ownership](../docs/Module_Test_Ownership.md) for the complete map.

## Package map

Both Java source sets have only two families below com: api and ui.
The packages describe application responsibility, not the module's build phase.

| Package | Main sources | Test sources |
|---|---|---|
| com.api.support | Product endpoints, data and steps | None |
| com.api.tests | Lifecycle support under lifecycle | Existing API journeys and lifecycle demonstrations |
| com.ui.support | Product pages, actions, evidence and validation | None |
| com.ui.tests | Shared application-test support | Existing UI journeys |
| com.ui.tests.component | None | Product component checks with local inputs |
| com.ui.tests.integration | None | Retained cross-provider and installed-registry checks |

The registry integration requires both ServiceLoader providers even though it
imports Core interfaces. Core's neutral registry checks use local provider
fixtures instead. Keep that runtime dependency visible when assigning owners.

## Execution

<details>
<summary>Run the existing owned selections from an isolated reactor</summary>

```powershell
mvn -B -ntp -pl atf-tests -am test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -pl atf-tests -am "-Datf.test.suite=src/test/resources/suites/framework-ui.xml" test
```

</details>

The default selects three product component classes and three provider integration
classes. The browser selection retains the locator/network parity class.
Library-local checks run in their upstream owner modules, not through this suite.

Application journeys remain explicit class selections. They need configured
URLs/accounts and can create data; local results do not establish application acceptance.
The [retained UI audit](../docs/Testing.md#retained-product-ui-audit) keeps its
existing subjects and original evidence identities.

## Evidence and maintenance

Actions record completion; validations supply expected/actual business evidence
and a terminal verdict. A negative scenario passes only when its rejection
oracle succeeds. The [living principles](../docs/Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
retain the explicit application-data cleanup boundary.

Preserve each run's exact source, selection, native outcomes and artifacts outside
the source checkout. [Testing](../docs/Testing.md) owns strategy;
[feedback](../docs/feedback/README.md) records accepted work and bounded closure.
