# atf-api

API provides reusable HTTP execution, bounded retries, polling and response assertions in `com.api`. Consumers own endpoints and expected business outcomes; Core supplies shared configuration and neutral reporting.

<a id="overview"></a>
<a id="at-a-glance"></a>
## At a glance

| Decision | Contract |
|---|---|
| Result | HTTP observations, bounded retries and response assertions |
| Consumer boundary | Consumers supply endpoints, authorization and business expectations |
| Verify | [Local suite](src/test/resources/suites/framework-local.xml): API/Core ownership, lifecycle and console contracts |

<a id="module-technologies"></a>
<details>
<summary><strong>Technology stack — roles and Maven scopes</strong></summary>

| Technology | Role in this module | Maven scope |
|---|---|---|
| [Core](../atf-core/README.md) | Neutral contracts, configuration and lifecycle | `compile` |
| REST Assured | Request specifications and HTTP execution | `compile` |
| JSON Schema validator | Response schema assertions | `compile` |
| Gson | JSON serialization and parsing | `compile` |
| Lombok | Compile-time generated accessors and logging | `provided` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Shared private verification helpers | `test` |
| Mockito | Isolated collaborator substitution in owned tests | `test` |

`compile` supplies compilation and runtime APIs; `runtime` adds the execution binding. `provided` is compiler support; `test` stays in private module verification. The [module POM](pom.xml) owns direct declarations and inherited versions; transitive dependencies are not duplicated here.

Coordinates: `com.ai:atf-api:1.0.0`. The [parent](../pom.xml) sets the Java 11 target.

</details>

<a id="module-boundary"></a>
### Module boundary

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Consumer["API checks"] -->|calls| API["atf-api"]
    API -->|uses| HTTP["REST Assured"]
    API -->|uses| Core["Core contracts"]
```

<details>
<summary><strong>Legend — reusable API boundary</strong></summary>

- The library executes HTTP through REST Assured and uses Core configuration and reporting.
- Consumers supply endpoints, authorization and business expectations.

</details>


## Ownership

| Area | Existing entry point |
|---|---|
| Request execution | [ApiClient](src/main/java/com/api/client/ApiClient.java), executor and runtime options |
| Observable API steps | [ApiActions](src/main/java/com/api/client/ApiActions.java), request/result reporting |
| Assertions | [validation](src/main/java/com/api/validation), status, body, headers and schema |
| Data and waits | [utils](src/main/java/com/api/utils), JSON data and bounded polling |
| TestNG lifecycle | [BaseTestAPI](src/main/java/com/api/BaseTestAPI.java), explicit access prerequisites |

REST Assured and its JSON Schema validator are declared here. Gson is a direct
JSON dependency; Selenium declares its own Gson use instead of receiving it from Core.
The API JAR contains no product services, Selenium, Playwright or Extent implementation.

## Consumer integration

Make the qualified parent, Core and API artifacts available in the consumer's
Maven repository. Add the dependency below to the consumer's Java test framework.
Maven resolves Core transitively.

Add `atf-reporting` for HTML reporting.

<details>
<summary><strong>Dependency coordinates</strong></summary>

```xml
<dependency>
  <groupId>com.ai</groupId>
  <artifactId>atf-api</artifactId>
  <version>1.0.0</version>
</dependency>
```

</details>

Use the [shared configuration](../atf-core/README.md#configuration) with your own
endpoints and data. For examples, see the [atf-tests main sources](../atf-tests/src/main/java/com/api/support).
Pass the completed response to the validators to decide business acceptance.

For TestNG, BaseTestAPI provides the existing lifecycle hooks. In another
runner, reuse the client and validators and manage their lifecycle there.

- Use ApiActions for a complete HTTP call with a reporting step. It records
  transport completion. Response validators decide acceptance.
- To use ApiRequestExecutor directly, start an active step through
  ApiExecutionReporter. Mark that step as passed or failed and preserve the
  original exception on failure. The executor can run outside TestNG.

## Request target isolation

ApiClient.init validates base.url.api and leaves RestAssured.baseURI intact.
Each new request specification reads the current configured target. An
existing specification keeps the target it was created with.

| State | Owner and boundary |
|---|---|
| API base URI | Explicitly selected per request; caller's global base URI is preserved |
| Configuration and token | Shared Core configuration; coordinate concurrent changes |
| Other REST Assured defaults | Still inherited from the consumer, including base path and authentication defaults |

Build new request specifications after a deliberate configuration change.
Configuration is shared across threads, so coordinate updates.

The requestWithoutAuth method omits the ATF bearer token. Authentication and
headers from the consumer's REST Assured defaults still apply.

## API settings and wait boundaries

Polling reads the effective timeout for each invocation. Invalid timeouts,
nonpositive intervals and null callbacks fail before observations. Sleep uses
the remaining monotonic budget; it cannot extend a wait by the full poll interval.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Observe["Read response"] -->|compares| Match{"Match?"}
    Match -->|yes| Result["Last response"]
    Match -->|no| Budget{"Time left?"}
    Budget -->|no| Result
    Budget -->|capped pause| Observe
```

<details>
<summary><strong>Legend — polling and acceptance</strong></summary>

- Polling returns the last observation on a match or budget expiry.
- The validator decides acceptance. The caller configures deadlines for blocking operations.

</details>

<details>
<summary><strong>Classpath defaults and admitted settings</strong></summary>

| Setting | Default | Admission | Owner |
|---|---:|---|---|
| `api.wait.timeout.seconds` | `10` | `> 0` | [Polling](src/main/java/com/api/utils/WaitUtils.java) |
| `api.rate.limit.max.retries` | `2` | `>= 0` | [Retries](src/main/java/com/api/client/ApiConfigKeys.java) |
| `api.rate.limit.retry.default.delay.seconds` | `5` | `> 0` | [Retries](src/main/java/com/api/client/ApiConfigKeys.java) |
| `api.rate.limit.retry.max.delay.seconds` | `65` | `> 0` | [Retries](src/main/java/com/api/client/ApiConfigKeys.java) |
| `console.details.enabled` | `true` | `true / false` | [Diagnostics](src/main/java/com/api/client/ApiConfigKeys.java) |

The table is checked against declared source keys and Core framework.properties.
System properties override shared configuration. If the API polling key is
absent or blank, the legacy explicit.wait.seconds alias remains a fallback;
without either value the helper uses 10 seconds.

Configured retry durations are positive. The programmatic options factory
retains zero-delay support but rejects null and negative durations. Boolean
options accept true/false, ignoring case; malformed values fail explicitly.

</details>

## Retry delay contract

[RetryAfterParser](src/main/java/com/api/client/retry/RetryAfterParser.java)
uses the first nonblank supported header. A malformed value in that header
takes the configured fallback and ends header selection.

- For positive integer seconds, cap the delay at maxRateLimitDelay.
- For a missing, nonpositive, overflowing or HTTP-date value, use
  defaultRateLimitDelay unchanged. The fallback can exceed the cap on
  a positive header.

The retry budget counts retries after the initial call. A zero budget still
executes once. Use response validators to decide whether the observation
meets the business expectation when transport completes or a budget expires.

<a id="collection-validation"></a>
## Collection validation

[ResponseValidator](src/main/java/com/api/validation/ResponseValidator.java) compares
individual observations. [ApiContractValidator](src/main/java/com/api/validation/ApiContractValidator.java)
composes pagination and filtering checks; the consumer owns the schema and expectations.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Response["Response"] -->|feeds| Check["Validator"]
    Check -->|compares| Body["Body and headers"]
    Check -->|checks| Schema["Schema"]
    Body -->|informs| Verdict["Verdict"]
    Schema -->|informs| Verdict
```

<details>
<summary><strong>Legend — collection proof</strong></summary>

- Comparisons use caller expectations. Schema checks separately enforce field and type requirements.
- The validator checks array shape before collection size. Each composed contract keeps its verified order.
- The report keeps the original failure cause and closes every opened step.

</details>

| Observation | Existing contract | Local proof |
|---|---|---|
| Empty array | Zero size is valid; a required nonempty collection rejects it | Positive case and exact rejection |
| JSON null or another JSON type | Explicit shape rejection | All three collection checks reject the input |
| Wrong size, headers or fields | Compare with an independent expectation | Rejection at the correct stage and repaired control |
| Malformed JSON or missing schema | Propagate the original failure | Type, cause, identity and closed steps |

The [executable contract](src/test/java/com/api/contract/ApiCollectionValidationContractTest.java)
uses in-memory REST Assured responses, a reporting observer and a
[private test schema](src/test/resources/schemas/collection-contract.json).
It sends no HTTP requests.

Fixtures and schema remain in module verification,
outside the production JAR. [Java coverage](../docs/quality/Test_Coverage.md)
supports review of these oracles.

Missing content type and pagination headers stop validation before body parsing.
A field projection can return null for an absent field. Use the schema's required
properties to distinguish absence from an explicitly permitted null value.

The API response checks cover missing and blank rate-limit headers, wrong status
or message, and missing validation-error objects. A rejected payload produces an
assertion at the relevant validation step and closes the reporting scope.
[Response rejection checks](src/test/java/com/api/contract/ApiResponseRejectionContractTest.java)

<a id="verification-packages"></a>
<details>
<summary><strong>Verification packages and private fixtures</strong></summary>

Existing local contracts live under com.api.contract, outside the production JAR. Product helpers and journeys stay in atf-tests. A foreign framework consumes the normal Core/API artifacts without the Core tests classifier.

See the [verification package map](../docs/testing/Module_Test_Ownership.md#verification-package-map) for owner rules, exact exceptions and migration obligations.

</details>

## Verification

Use the first command to package the module without running tests. Use the
second to run the [existing API subset](src/test/resources/suites/framework-api.xml).
The default module test selection also runs the local API contracts.

<details>
<summary><strong>Run module packaging and existing local API checks</strong></summary>

```powershell
mvn -B -ntp -pl atf-api -am -DskipTests package
mvn -B -ntp -pl atf-api -am "-Datf.api.suite=src/test/resources/suites/framework-api.xml" test
```

</details>

Use local contracts to verify library behavior. Application API journeys
belong to atf-tests. Verify remote authorization and application writes
outside the framework contracts.

[atf-governance](../atf-governance/README.md) checks
source ownership. See [Testing](../docs/testing/Testing.md) for selection and
evidence boundaries.

Update imports for the new fully qualified names and recompile the consumer
with the [migration guide](../docs/testing/Module_Test_Ownership.md#java-package-migration).
Build Core and API from the same qualified checkpoint. See
[artifact coherence](../docs/testing/Module_Test_Ownership.md#coherent-artifact-versions).
