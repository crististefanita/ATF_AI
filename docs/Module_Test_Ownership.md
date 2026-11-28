# Module test ownership and package migration

## Responsibilities

Each library verifies its own contracts. The application module keeps product
helpers, existing journeys and the few checks that intentionally compose providers.
Governance inspects the complete reactor rather than owning runtime components.

The application module uses only com.api and com.ui package families under com,
in both main and test. Its [package map](../atf-tests/README.md#package-map)
distinguishes product checks, existing live journeys and provider integration.
Installed-provider checks retain both adapters even when their imports reference
only Core interfaces; inspect ServiceLoader behavior before moving their owner.

| Owner | Existing checks and helpers |
|---|---|
| atf-core | Configuration, common UI/support contracts and shared test fixtures |
| atf-api | Request execution, API lifecycle and local response contracts |
| atf-playwright | Native Playwright provider contracts |
| atf-selenium | Native Selenium provider and internal engine contracts |
| atf-reporting | Reporting components, failure fixtures, browser rendering and aggregate helpers |
| atf-governance | Architecture, documentation, source discipline and negative controls |
| atf-tests | Product API/UI helpers, retained application tests and cross-provider integration |

```mermaid
flowchart LR
    Libraries["Library contracts"] --> Owned["Owned test suites"]
    Application["Application and provider integration"] --> Product["atf-tests selections"]
    Governance["Reactor governance"] --> Sources["All source and documents"]
```

<details>
<summary>Legend: test responsibility and proof</summary>

Arrows show verification responsibility. Library-local results protect their
declared contracts; product components and cross-provider checks have separate
subjects. Existing application journeys remain explicit opt-in selections.

</details>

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
flowchart LR
    Core["Core production JAR"] --> Consumer["Runtime consumer"]
    Fixtures["Core tests classifier"] -. test scope .-> Checks["Owned module checks"]
    Checks --> Results["Original native results"]
```

<details>
<summary>Legend: runtime and verification classpaths</summary>

The solid runtime arrow represents a normal library dependency. The dotted
arrow exists only during verification. A shared test JAR contains Core test
classes as well as fixtures; explicit owned suites prevent implicit execution
of those dependency classes in another module.

</details>

## Selection and reporting

Each module declares an explicit default suite and its own suite property.
API and reporting subsets live with their owner; browser selections remain in
reporting and the application integration module. The root default build runs
the owned local selections once and retains separate per-module results.

The aggregate profile now belongs to reporting. Its Extent reader covers the
reporting module's local selection. It does not represent the complete reactor;
the reactor's original Surefire reports remain the evidence for other owners.
See the [command cookbook](Testing_Commands.md) for exact selections.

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

The reviewed inventory now pins 585 existing methods: all 561 previously pinned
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
