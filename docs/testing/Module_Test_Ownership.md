# Module test ownership and package migration

## Responsibilities

- **Libraries.** Verify contracts in their own suites.
- **Application (`atf-tests`).** Owns product helpers, existing journeys and
  product-page selector checks.
- **Governance.** Inspects the entire reactor and owns installed-provider
  registry checks and comparisons.

In both `main` and `test`, application code belongs under `com.api` or `com.ui`.
The [application package map](../../atf-tests/README.md#package-map) separates
product checks, existing live journeys and selector checks.

Governance loads both adapters for comparisons, even if the checks import
only Core interfaces. Each provider-native suite loads only its own adapter.

<a id="detailed-module--test-level-matrix"></a>
## Detailed module × test level matrix

The [local profile](../../config/atf-native-test-matrix.json) defines the runnable witnesses marked ✅. Read run outcomes in the native receipts.

| Maven module | Unit | Component | Integration | E2E | Main verification boundary |
|---|---|---|---|---|---|
| [`atf-core`](../../atf-core/pom.xml) | ✅ | ✅ | — | — | Provider registry and renderer-independent lifecycle. |
| [`atf-api`](../../atf-api/pom.xml) | — | ✅ | — | — | Transport contracts and local execution with the native API suite. |
| [`atf-playwright`](../../atf-playwright/pom.xml) | — | ✅ | ✅ | — | Provider contracts and real browser traffic against local pages. |
| [`atf-selenium`](../../atf-selenium/pom.xml) | — | ✅ | ✅ | — | Provider contracts and real browser traffic against local pages. |
| [`atf-reporting`](../../atf-reporting/pom.xml) | — | ✅ | ✅ | — | Extent patching and runtime audit against the native TestNG inventory. |
| [`atf-governance`](../../atf-governance/pom.xml) | — | ✅ | — | — | Source boundaries and independently verified governance decisions. |
| [`atf-tests`](../../atf-tests/pom.xml) | — | ✅ | ✅ | ✅ | Product contracts, real browser selectors on local pages and explicit deployed registration. |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Libraries["Library contracts"] -->|verifies| Owned["Owned test suites"]
    Application["Application and product selector checks"] -->|verifies| Product["atf-tests selections"]
    Governance["Reactor governance"] -->|inspects| Sources["All source and documents"]
```

<details>
<summary><strong>Legend: test responsibility and proof</strong></summary>

- Arrows show verification responsibility.
- Each library suite protects its declared contracts. Product component checks and product-page selector checks have distinct subjects.
- Existing application journeys remain explicit opt-in selections.

</details>

<a id="evidence-by-selection"></a>
## Evidence by selection

| Selection | Where to run it | What to inspect |
|---|---|---|
| Unit or component | [Local profile](Testing.md#standalone-selection-and-receipts) or the owning native suite | The case and verdict in the original Surefire XML. Inspect Extent if the selected suite publishes a reporting contract. |
| Browser integration | [Browser commands](execution/Testing_Commands.md#selective-checks) for the owning adapter or product module | Native results and any report emitted by that selection. Match its browser evidence to the same case. |
| Deployed journey | [Application acceptance](Testing.md#application-acceptance) with an explicit target | The selected case, target and native verdict. Inspect the journey evidence if published. |
| Bilingual governance | [Paired qualification](../governance/Readme_Editions.md#paired-edition-qualification) | Both commit IDs, the class inventory and the original XML in the qualification receipt. |

## Source and artifact boundaries

- **Runtime modules.** Put production code in `main` and private checks in
  `test`. Keep fixtures with their tests, outside production JARs.
- **Application.** Package product helpers from `main`. Keep annotated tests in
  `test`.
- **Governance.** Package reusable rules from `main`. Keep tests for those rules
  in `test`.

Reporting uses [metadata-only fixtures](#verification-package-map) to verify
package grouping and semantic tags. Core verification applies the same exact
namespace exclusions in report and fixture tags for UI, API, reporting and
governance.

Core attaches its `tests` classifier at `process-test-classes`. Use that JAR
only as a `test-jar` in `test` scope. Keep Mockito in `test` scope.

The shared JAR supplies helpers for source paths and observations. Core shares
them without a dependency back to governance or the application module.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Core["Core production JAR"] -->|supplies| Consumer["Runtime consumer"]
    Fixtures["Core tests classifier"] -. test scope .-> Checks["Owned module checks"]
    Checks -->|records| Results["Original native results"]
```

<details>
<summary><strong>Legend: runtime and verification classpaths</strong></summary>

- The solid runtime arrow represents a normal library dependency.
- The dotted arrow exists only during verification.
- A shared test JAR contains Core test classes as well as fixtures; explicit owned suites prevent implicit execution of those dependency classes in another module.

</details>

## Selection and reporting

**Choose the suite.** Each module declares a default suite and its own selection
property. Run API and reporting subsets in their owning modules. Choose browser
checks at the adapter, reporting or product-selector boundary.

**Read the result.** The root default build runs each owned local selection once
and keeps separate module results. The `aggregate` profile belongs to reporting
and publishes Extent for that module's local selection only. Read the other
modules' original Surefire reports for their verdicts.

Use the [command cookbook](execution/Testing_Commands.md) for exact selections.

## Verification package map

Package names describe responsibility. The source set determines what gets published
and executed. Keep private checks in the library's package family.

Provider tests may stay in the exact implementation package to observe
`package-private` behavior without widening the API.

| Owner | Private verification packages | Representative source |
|---|---|---|
| atf-core | com.support, neutral com.ui, com.reporting | [Configuration contract](../../atf-core/src/test/java/com/support/config/ConfigManagerFileContractTest.java) |
| atf-api | com.api.contract | [API execution contract](../../atf-api/src/test/java/com/api/contract/ApiCoreExecutionArchitectureContractTest.java) |
| atf-playwright | com.ui.engine.playwright | [Provider contract](../../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightProviderTest.java) |
| atf-selenium | com.ui.engine.selenium | [Internal engine contract](../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumEngineInternalContractTest.java) |
| atf-reporting | com.reporting.contract; native com.reporting | [Publication contract](../../atf-reporting/src/test/java/com/reporting/contract/regression/RuntimeAuditPublisherCoordinatorContractTest.java) |
| atf-governance | com.atf.governance and its ui subgroup | [UI boundary rule](../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineBoundaryContractTest.java) |
| atf-tests | com.api.tests and com.ui.tests | [Application package map](../../atf-tests/README.md#package-map) |

**Reporting fixtures.** Reporting owns metadata-only API and UI subjects. They
allow grouping and tags to be checked without importing annotated application
or API test classes.

[UiReportSubject](../../atf-reporting/src/test/java/com/ui/tests/reporting/UiReportSubject.java)
is reporting's sole UI exception. It represents the UI lifecycle and keeps
the namespace used for package grouping. It contains no executable tests.
The exception excludes other UI classes and annotated methods.

**Core fixtures.** A normal runtime dependency pulls in the production JAR.
Private Core fixtures ship in the `tests` classifier.

- `VERIFICATION-NAMESPACE` checks the module's package family and rejects
  lookalike prefixes.
- `TESTS-NAMESPACE` enforces the application's two package families.

Both findings link here for repair guidance. During review, also verify the
module owner, suite selection and actual packaged classes.

**Report identities.** Current tags recognize aligned API, UI, reporting and
support subjects and continue to support historical namespaces. Synthetic
metadata carries an explicit source identity. Preserve captured native records.
Source checks resolve exact class identities, including when a prefix is obsolete.

<a id="application-test-subjects"></a>
## Application test subjects

Under `TEST-OWNER-001`, `atf-tests` owns product behavior. An annotated test
must use a model, page, service or support type from the application's `main`
source set.

- Governance rejects framework-only contracts even after a rename.
- Unused imports, comments and example strings do not establish the test subject.
- Review what the assertions prove as well as which application type the test uses.

| Subject | Owner | Existing check |
|---|---|---|
| Neutral actions and audit | Core | [Actions](../../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java) |
| Selenium locators and responses | Selenium | [Browser](../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java) |
| Playwright locators and responses | Playwright | [Browser](../../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightBrowserContractTest.java) |
| Compatibility and discovery | Governance | [Registry](../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineRegistryContractTest.java) |
| Product-page selectors | atf-tests | [Invoices](../../atf-tests/src/test/java/com/ui/tests/component/InvoiceSelectorContractTest.java) |

**API lifecycle.** Keep these methods in `atf-tests`. They use GoRest and
product types.

**Browser inventory.** Of the 11 existing invocations, 5 belong to Selenium,
4 to Playwright and 2 to product-selector checks. The two parameterized methods
have entry points in each adapter for the same scenarios.

**Current inventory.** 631 methods across 122 owners, including two new
governance checks and two fixture-lifetime checks.

## Java package migration

| Previous namespace | Current namespace |
|---|---|
| com.ai.api.core | com.api |
| com.ai.ui.core | com.ui |
| com.ai.core.reporting | com.reporting |
| com.ai.core.support | com.support |
| com.ai.atf.core | com.atf |
| com.ai.atf.governance | com.atf.governance |

1. Using the map above, remove the exact `ai` and `core` segments from owned
   Java packages, including nested support packages.
2. Update imports, reflective class names, service descriptors and explicit test
   selections together. Preserve public simple class names and behavior.
3. Recompile consumers for the new fully qualified names. When refreshing an
   external consumer's local repository, build and install Core and API from the
   same qualified checkpoint.

Use the existing Maven coordinates `com.ai:artifact:1.0.0` and the existing
configuration-key contracts.

**Earlier package checkpoint.** The inventory pinned 585 existing methods.
It recorded all 561 previously pinned methods under their migrated names and
added 24 existing native methods. These counts describe the inventory.
Additional test functionality and E2E execution each require their own evidence.

**Historical reports.** Preserve original records as captured, including class
names and source hashes. Audit components accept coherent historical or current
subjects and reject mixed identities.

## Coherent artifact versions

- **Parent and modules.** Every module inherits `com.ai:atf-parent` at the
  declared reactor version. An explicit module version must match it.
- **Internal dependencies.** Use the managed version, the reactor's literal
  version, `project.version` or `pom.version`. Apply the same alignment to
  dependency management and inactive profiles.
- **Core fixtures.** Use the `tests` classifier from the same checkpoint at most
  once per dependency context. Verify both the owner and the version, even in
  `test` scope.

| Check | Proof and limit |
|---|---|
| Source governance | Rejects declared parent/version drift, including profiles and managed dependencies |
| Packaging | Inspects actual production and test JARs, including packaged resources |
| Foreign consumer | Resolves without the ATF parent and exercises the actual Core/API payload |

**Check the bytes resolved by a foreign consumer.** Rebuild the parent, Core
and API from one qualified checkpoint. Compare the resolved payload with the
accepted packages even when their Maven versions match. Packaging with
`skipTests` prepares the producer. Count only test runs as execution evidence.

**Validation-layer checkpoint.** It retains all earlier methods and adds four
local API counterexample methods and one governance method.

Product validators and contract oracles belong in application helpers in
`main`. Annotated cases own orchestration and their private engine doubles.
See [validation boundaries](../governance/guides/practices/Test_Design_Best_Practices.md#application-validation-layer).
