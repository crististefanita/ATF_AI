# atf-core

Core supplies configuration, browser-neutral UI contracts and lifecycle, and neutral reporting interfaces. Consumers choose browser and reporting implementations through separate modules.

<a id="overview"></a>
<a id="at-a-glance"></a>
## At a glance

| Decision | Contract |
|---|---|
| Result | Neutral configuration, UI lifecycle and reporting contracts |
| Consumer boundary | Browser sessions and HTML publication use separately selected providers |
| Verify | [Local suite](src/test/resources/suites/framework-local.xml): Configuration, waits, lifecycle and steps |

<a id="module-technologies"></a>
<details>
<summary><strong>Technology stack — roles and Maven scopes</strong></summary>

| Technology | Role in this module | Maven scope |
|---|---|---|
| TestNG | Lifecycle hooks and test contracts | `compile` |
| SnakeYAML Engine | Read structured contract metadata | `compile` |
| Lombok | Compile-time generated accessors and logging | `provided` |
| SLF4J API | Neutral logging facade | `compile` |
| SLF4J Simple | Default runtime logging binding | `runtime` |
| Apache Commons Lang | Shared string utilities | `compile` |
| Mockito | Isolated collaborator substitution in owned tests | `test` |

`compile` supplies compilation and runtime APIs; `runtime` adds the execution binding. `provided` is compiler support; `test` stays in private module verification. The [module POM](pom.xml) owns direct declarations and inherited versions; transitive dependencies are not duplicated here.

Coordinates: `com.ai:atf-core:1.0.0`. The [parent](../pom.xml) sets the Java 11 target.

</details>

<a id="module-boundary"></a>
### Module boundary

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Adapter["Browser adapter"] -. implements .-> UI
    Consumer["Consumer tests"] -->|configures| Config["Configuration"]
    Consumer -->|extends| Lifecycle["UI lifecycle"]
    Lifecycle -->|delegates| UI["Neutral UI engine"]
    Lifecycle -->|records| Reports["Reporting contracts"]
    Backend["Optional backend"] -. implements .-> Reports
```

<details>
<summary><strong>Legend: composition and dependency boundary</strong></summary>

- Solid arrows show configuration and the lifecycle using a neutral UI engine and reporting events.
- Dotted arrows show external implementations of Core contracts;
- Core does not depend on either implementation.
- API execution belongs to [atf-api](../atf-api/README.md).

</details>

## Ownership and entry points

| Area | Entry point and responsibility |
|---|---|
| Configuration | [ConfigManager](src/main/java/com/support/config/ConfigManager.java), typed options and classpath defaults |
| UI contracts | [UIEngine](src/main/java/com/ui/engine/UIEngine.java), capabilities, locators and request/response values |
| UI composition | [UiEngineProvider](src/main/java/com/ui/engine/UiEngineProvider.java), registry and factory |
| UI lifecycle | [BaseTestUI](src/main/java/com/ui/runtime/BaseTestUI.java), session and runtime metadata |
| Reporting contracts | [ReportLogger](src/main/java/com/reporting/ReportLogger.java), TestStatus and [ReportingBackend SPI](src/main/java/com/reporting/spi/ReportingBackend.java) |
| Steps | [StepLogger](src/main/java/com/reporting/StepLogger.java), scopes, console output and neutral report delegation |

[Core support](src/main/java/com/support/README.md) owns reusable
configuration, metadata, YAML and HTML primitives. Neutral UIActions remains in
Core; product pages, services, workflows and business assertions belong to
[atf-tests](../atf-tests/README.md).

## Dependencies and extension

Core has no dependency on another ATF module.

- Consumers add a browser adapter for UI execution and atf-reporting for Extent publication.
- Java ServiceLoader discovers UiEngineProvider and ReportingBackend implementations.
- Public Core signatures remain independent of vendor SDK types.
- The neutral [TestListener](src/main/java/com/reporting/listener/TestListener.java) compatibility facade forwards lifecycle events to the selected backend.

See [Architecture](../docs/architecture/Architecture.md) for provider composition and the
runtime sequence.

## Configuration

[framework.properties](src/main/resources/framework.properties) supplies defaults.

- JVM properties override individual keys; `framework.properties` can select an explicit file.
- Important defaults include `ui.engine=playwright`, `ui.headless=true`, `ui.wait.timeout.seconds=20`, `api.wait.timeout.seconds=10` and `reporting.engine=extent`.
- Browser and report implementations are supplied by their modules.

## Validated UI configuration and cleanup

UI options are validated before provider acquisition. Core owns the shared
boolean and wait readers; adapters receive the validated values. JVM overrides,
classpath or explicit-file defaults and the legacy wait fallback retain their
existing precedence.

| Input | Accepted values | Failure boundary |
|---|---|---|
| UI booleans | Trimmed, case-insensitive `true` or `false`; blank retains the owning fallback | Invalid text identifies its actual key and value |
| Configured wait | `1..2147483` whole seconds | Reject zero, negative, malformed and millisecond-overflowing values |
| Engine | `playwright`, `selenium` or legacy `default` | Normalize with `Locale.ROOT` and reject unknown names before acquisition |
| Legacy wait | `explicit.wait.seconds` when `ui.wait.timeout.seconds` is absent | Apply the same range and name the selected key in diagnostics |

The boolean boundary covers headless, console details, runtime metadata and the three screenshot flags.

- Screenshot handling reuses the same boolean reader.
- WaitUtils reads validated configured seconds; explicit Duration budgets follow the observation rules below.
- Supported zoom normalization remains unchanged.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Config["Validate options"] -->|acquires| Acquire["Acquire session"]
    Acquire -->|admits| Ready["Use session"]
    Acquire -->|failure| Rollback["Release acquired parts"]
    Ready -->|releases| Close["Close + clear state"]
    Rollback -->|preserves| Cause["Original cause"]
```

<details>
<summary><strong>Legend: relationships and proof boundary</strong></summary>

- Validation precedes allocation.
- The failure branch releases only acquired resources and preserves the original cause, with distinct cleanup failures suppressed.
- Normal teardown closes the session and clears interaction state even when engine shutdown throws.

</details>

The existing [UI option contracts](src/test/java/com/ui/contract/UiEngineRuntimeOptionsContractTest.java),
[wait contracts](src/test/java/com/ui/contract/WaitUtilsContractTest.java)
and [base lifecycle contracts](src/test/java/com/ui/runtime/BaseTestUIContractTest.java)
exercise these boundaries without starting a browser. Native adapter provider
tests inject acquisition failures; they do not establish live-site acceptance.

## Observation and optional reporting boundaries

| Decision | Existing contract | Evidence boundary |
|---|---|---|
| Wait for a state | Return the first matching observation; on expiry, return the last observed value | A returned value alone does not establish a match or a real-time deadline |
| Explicit polling budget | Nonnegative timeout representable as nanoseconds; positive interval; invalid inputs fail before observation | Zero permits one observation without a pause |
| Polling pause | Measure elapsed time monotonically; cap each requested pause to the remaining budget | A blocking supplier or predicate cannot be preempted |
| Require a condition | The condition wrapper raises the caller assertion when no match was observed | Supplier errors and blocking operations keep their own failure boundary |
| Run Core without reporting | Optional logger lookup is absent; explicitly requiring a logger fails clearly | Console-only callbacks do not create an Extent report |

The [wait components](src/test/java/com/ui/contract/WaitUtilsContractTest.java)
compare values, observation counts and requested pauses without using host scheduling latency as the budget oracle. [Core-only reporting](src/test/java/com/reporting/ConsoleOnlyReportingContractTest.java)
and [provider discovery](src/test/java/com/reporting/spi/ReportingBackendLoaderTest.java)
separate no provider, one provider and ambiguity before construction. The backend
is selected during class initialization; classpath changes do not hot-replace it.

<a id="verification-packages"></a>
<details>
<summary><strong>Verification packages and private fixtures</strong></summary>

Neutral verification follows com.support, com.ui and com.reporting. The Core tests classifier retains private fixtures; no browser or Extent implementation moves into production.

See the [verification package map](../docs/testing/Module_Test_Ownership.md#verification-package-map) for owner rules, exact exceptions and migration obligations.

</details>

## Verification

From an isolated reactor copy:

<details>
<summary><strong>Run Verification commands</strong></summary>

```powershell
mvn -B -ntp -pl atf-core -am test
mvn -B -ntp -pl atf-core -am "-Dtest=ConfigManagerFileContractTest,BaseTestUIContractTest,UiEngineRuntimeOptionsContractTest,WaitUtilsContractTest,StepLoggerContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

The first command runs the complete owned Core selection; the second focuses
on existing Core regressions. [Testing](../docs/testing/Testing.md) owns complete local, browser and
reporting acceptance.

Core contracts and shared fixtures belong to its test tree. The tests classifier is shared only in test scope; [test ownership](../docs/testing/Module_Test_Ownership.md) explains selections and artifact boundaries.

The [action contract](src/test/java/com/ui/contract/UiEngineActionContractTest.java)
uses invocation-owned fixtures and [separate assertions](src/test/java/com/ui/contract/support/UiActionAuditAssertions.java).
[Shared browser fixtures](src/test/java/com/ui/contract/support/UiProviderBrowserContractSupport.java)
remain neutral and appear only in the tests classifier; adapters execute their own checks.
