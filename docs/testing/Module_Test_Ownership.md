# Module test ownership and package migration

## Responsibilities

Each library verifies its own contracts. The application module keeps product
helpers, existing journeys and checks of product-page selectors. Governance owns
installed-provider comparisons and complete-reactor inspection.

The application module uses only com.api and com.ui package families under com,
in both main and test. Its [package map](../../atf-tests/README.md#package-map)
distinguishes product checks, existing live journeys and product selector checks.
Installed-provider checks retain both adapters in governance, even when their
imports reference only Core interfaces. Provider-native suites load one adapter.

<a id="detailed-module--test-level-matrix"></a>
## Detailed module × test level matrix

✅ marks an executable witness declared in the [local profile](../../config/atf-native-test-matrix.json). The marker describes the selection. Run results belong in the native receipts.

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
- Library-local results protect their declared contracts; product components and product selector checks have separate subjects.
- Existing application journeys remain explicit opt-in selections.

</details>

<a id="evidence-by-selection"></a>
## Evidence by selection

| Selection | Where to run it | What to inspect |
|---|---|---|
| Unit or component | [Local profile](Testing.md#standalone-selection-and-receipts) or the owning native suite | The case and verdict in the original Surefire XML. Inspect Extent when the selected suite publishes a reporting contract. |
| Browser integration | [Browser commands](execution/Testing_Commands.md#selective-checks) for the owning adapter or product module | Native results and any report emitted by that selection. Match its browser evidence to the same case. |
| Deployed journey | [Application acceptance](Testing.md#application-acceptance) with an explicit target | The selected case, target and native verdict. Inspect the journey evidence if published. |
| Bilingual governance | [Paired qualification](../governance/Readme_Editions.md#paired-edition-qualification) | Both commit IDs, the class inventory and the original XML in the qualification receipt. |

## Source and artifact boundaries

Runtime modules keep production code in main and private verification code in
test. Their fixtures move with their tests and stay outside production JARs.
The application module packages its product helpers from main; annotated tests
stay in test. Governance packages reusable rules from main and their tests from test.

Reporting owns metadata-only API/UI subjects for its fixtures. The UI subject
retains the represented UI namespace, so package grouping and semantic tags
are verified without importing annotated application or API test classes.

Report tags follow the current exact namespaces. Core verification excludes the
UI, API, reporting and governance namespaces; fixture tags use the same rule.

Core attaches a tests classifier at process-test-classes. Other modules consume
that JAR only with type test-jar and test scope; Mockito remains test-scoped.
This shares source-path and observation helpers without a dependency back to
governance or an application module.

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

Each module declares an explicit default suite and its own suite property.
API and reporting subsets live with their owner. Browser selections belong to
each adapter, reporting and product-selector checks. The root default build runs
the owned local selections once and retains separate per-module results.

The aggregate profile now belongs to reporting. Its Extent reader covers the
reporting module's local selection. It does not represent the complete reactor;
the reactor's original Surefire reports remain the evidence for other owners.
See the [command cookbook](execution/Testing_Commands.md) for exact selections.

## Verification package map

Package names describe responsibility; source sets describe publication and execution.
Private checks follow their library family. Provider tests may stay in the exact
implementation package to observe package-private behavior without widening APIs.

| Owner | Private verification packages | Representative source |
|---|---|---|
| atf-core | com.support, neutral com.ui, com.reporting | [Configuration contract](../../atf-core/src/test/java/com/support/config/ConfigManagerFileContractTest.java) |
| atf-api | com.api.contract | [API execution contract](../../atf-api/src/test/java/com/api/contract/ApiCoreExecutionArchitectureContractTest.java) |
| atf-playwright | com.ui.engine.playwright | [Provider contract](../../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightProviderTest.java) |
| atf-selenium | com.ui.engine.selenium | [Internal engine contract](../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumEngineInternalContractTest.java) |
| atf-reporting | com.reporting.contract; native com.reporting | [Publication contract](../../atf-reporting/src/test/java/com/reporting/contract/regression/RuntimeAuditPublisherCoordinatorContractTest.java) |
| atf-governance | com.atf.governance and its ui subgroup | [UI boundary rule](../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineBoundaryContractTest.java) |
| atf-tests | com.api.tests and com.ui.tests | [Application package map](../../atf-tests/README.md#package-map) |

Reporting has one precise exception: the metadata-only
[UiReportSubject](../../atf-reporting/src/test/java/com/ui/tests/reporting/UiReportSubject.java)
represents a UI lifecycle for report components. It contains no executable test.
The exception does not permit other UI classes or annotated methods in reporting.
Core's private fixtures remain in its test classifier; runtime consumers do not
receive those fixtures through a normal dependency.

VERIFICATION-NAMESPACE checks the module family and package boundary, including
lookalike prefixes. TESTS-NAMESPACE retains the two application families. Findings
link back here with repair guidance; matching a package does not replace the
reviewed module owner, suite selection or actual packaged-class inspection.

Current report tags recognize the aligned API/UI/reporting/support subjects and
retain historical namespace support. Synthetic metadata has an explicit source
identity; no captured native record is renamed. Source checks resolve exact
class identities rather than guessing an owner from an obsolete package prefix.

<a id="application-test-subjects"></a>
## Application test subjects

Requirement TEST-OWNER-001: atf-tests owns product behavior. Annotated tests
use an application main type: model, page, service or test support. Governance
rejects framework-only contracts even after renaming; unused imports, comments
and example strings do not prove the subject. This structural criterion is
necessary evidence; review the actual assertion meaning as well.

| Subject | Owner | Existing check |
|---|---|---|
| Neutral actions and audit | Core | [Actions](../../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java) |
| Selenium locators and responses | Selenium | [Browser](../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java) |
| Playwright locators and responses | Playwright | [Browser](../../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightBrowserContractTest.java) |
| Compatibility and discovery | Governance | [Registry](../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineRegistryContractTest.java) |
| Product-page selectors | atf-tests | [Invoices](../../atf-tests/src/test/java/com/ui/tests/component/InvoiceSelectorContractTest.java) |

API lifecycle methods use GoRest and product types, so they stay in atf-tests.
The 11 existing browser invocations split into 5 Selenium, 4 Playwright and
2 product-selector checks. Two parameterized methods now have entry points in
each adapter; these are not new scenarios. The inventory has 631 methods and
122 owners, including two new governance and two fixture-lifetime checks.

## Java package migration

| Previous namespace | Current namespace |
|---|---|
| com.ai.api.core | com.api |
| com.ai.ui.core | com.ui |
| com.ai.core.reporting | com.reporting |
| com.ai.core.support | com.support |
| com.ai.atf.core | com.atf |
| com.ai.atf.governance | com.atf.governance |

Remove exact ai/core segments throughout owned Java packages, including nested
support packages. Update imports, reflective class names, service descriptors
and explicit test selections together. Public simple class names and behavior
remain; fully qualified names change and consumers must recompile.

Maven coordinates remain com.ai:artifact:1.0.0 and configuration keys retain
their existing contracts. Build and install Core/API from the same qualified
checkpoint when refreshing a foreign consumer's local repository.

The earlier package checkpoint pinned 585 existing methods: all 561 previously pinned
methods, with their migrated names, plus 24 existing native methods. This is an
inventory expansion, not additional test functionality or E2E execution.

Historical reports keep their captured classes and source hashes. Audit
components accept coherent historical or current subjects and reject mixed
identities; an original record is never rewritten to resemble a newer run.

## Coherent artifact versions

Every module inherits com.ai:atf-parent at the reactor's declared version.
An explicit module version must match it. Internal dependencies use the managed
version, the reactor's literal version, project.version or pom.version;
dependency management and inactive profiles obey the same alignment.

The Core tests classifier also uses that checkpoint and appears at most once
per dependency context. Ownership and version checks complement each other:
test scope does not make an older fixture JAR compatible with current Core.

| Check | Proof and limit |
|---|---|
| Source governance | Rejects declared parent/version drift, including profiles and managed dependencies |
| Packaging | Inspects actual production and test JARs, including packaged resources |
| Foreign consumer | Resolves without the ATF parent and exercises the actual Core/API payload |

A matching Maven version alone does not prove identical local package bytes.
Rebuild the parent, Core and API from one qualified checkpoint; compare the
consumer's resolved payload with those accepted packages. Packaging with
skipTests is producer preparation, not another test execution.

The validation-layer checkpoint retains all earlier methods and adds four local API counterexample methods and one governance method. Product validators and contract oracles belong to the application helpers in main; annotated cases keep orchestration and private engine doubles. See [validation boundaries](../governance/guides/practices/Test_Design_Best_Practices.md#application-validation-layer).
