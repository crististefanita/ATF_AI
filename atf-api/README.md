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
    Consumer["Consumer API checks"] -->|invokes| API["atf-api"]
    API -->|executes| HTTP["REST Assured"]
    API -->|uses| Core["Core contracts"]
```

<details>
<summary><strong>Legend: dependencies and reusable boundary</strong></summary>

- Solid arrows show library use.
- API owns HTTP execution and response contracts;
- Core supplies configuration and neutral reporting.
- Browser adapters and Extent are independent choices.
- Product endpoints and business fixtures belong to the consumer.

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

Make the qualified parent, Core and API artifacts available in the consumer Maven repository. Add this dependency to another Java test framework; Maven brings Core transitively.
Choose `atf-reporting` separately when HTML reporting is required.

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

Configuration still uses the [shared configuration owner](../atf-core/README.md#configuration).
Use consumer-owned endpoints and data; repository examples live in
[atf-tests main sources](../atf-tests/src/main/java/com/api/support).
A completed request supplies an observation; response assertions decide acceptance.

For another test runner, reuse the client and validators with a caller-owned lifecycle. BaseTestAPI retains its existing TestNG hooks.

ApiActions owns the report step for a complete call and records transport
completion; response validators still decide acceptance. Direct use of
ApiRequestExecutor requires an active caller-owned step: start it through
ApiExecutionReporter, then complete or fail it while preserving the original
exception. This lower-level contract does not require TestNG execution.

## Request target isolation

ApiClient.init validates base.url.api without changing RestAssured.baseURI.
Each request reads the current configured target into its own specification;
an earlier specification keeps its original target after a configuration change.

| State | Owner and boundary |
|---|---|
| API base URI | Explicitly selected per request; caller's global base URI is preserved |
| Configuration and token | Shared Core configuration; coordinate concurrent changes |
| Other REST Assured defaults | Still inherited from the consumer, including base path and authentication defaults |

requestWithoutAuth omits the configured ATF bearer token. It does not clear
authentication or headers supplied through the consumer's REST Assured defaults.
Construct requests after deliberate configuration changes; this boundary does
not provide per-thread configuration isolation.

## API settings and wait boundaries

Polling reads the effective timeout for each invocation. Invalid timeouts,
nonpositive intervals and null callbacks fail before observations. Sleep uses
the remaining monotonic budget; it cannot extend a wait by the full poll interval.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Admit["Inputs"] -->|calls| Observe["Response"]
    Observe -->|compares| Match{"Match?"}
    Match -->|yes| Result["Observation"]
    Match -->|no| Budget{"Time left?"}
    Budget -->|no| Result
    Budget -->|capped sleep| Observe
```

<details>
<summary><strong>Legend: observation, scheduling and acceptance</strong></summary>

- Arrows show one polling invocation.
- The helper returns the last observation when its budget expires; the validator decides acceptance.
- A callback can block, so its network/process deadline remains the consumer's responsibility.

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

[RetryAfterParser](src/main/java/com/api/client/RetryAfterParser.java) retains the existing numeric contract. The first nonblank
supported header is authoritative; a malformed value uses the configured fallback
rather than selecting a later alias.

Positive integer seconds are capped by
maxRateLimitDelay. Missing, nonpositive, overflowing and HTTP-date values use
defaultRateLimitDelay unchanged, even when it exceeds the positive-header cap.

The retry budget counts retries after the initial call. A zero budget still
executes once. Expiry or transport completion is not a business assertion;
response validators decide whether the observation meets the expected contract.

<a id="collection-validation"></a>
## Collection validation

[ResponseValidator](src/main/java/com/api/validation/ResponseValidator.java) compares
individual observations. [ApiContractValidator](src/main/java/com/api/validation/ApiContractValidator.java)
composes pagination and filtering checks; the consumer owns the schema and expectations.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Response["Response"] -->|applies| Contract["Contract"]
    Contract -->|compares| Body["Body + headers"]
    Contract -->|checks| Schema["Schema"]
    Body -->|supports| Verdict["Verdict"]
    Schema -->|supports| Verdict
```

<details>
<summary><strong>Legend: independent conditions and verdict</strong></summary>

- Arrows show proof responsibilities; each composition retains its own verified order.
- The body must be a JSON array before size checks; null, objects and scalars are not empty collections.
- Comparisons use caller-declared bounds, headers and values; the schema separately defines admitted fields and types.
- Reporting retains the diagnostic, original failure and cause; every opened step closes after acceptance or rejection.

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

The [existing API subset](src/test/resources/suites/framework-api.xml) and default local API contracts execute in this module. Application-specific API journeys remain in atf-tests. Source ownership is checked by [atf-governance](../atf-governance/README.md).

<details>
<summary><strong>Run module packaging and existing local API checks</strong></summary>

```powershell
mvn -B -ntp -pl atf-api -am -DskipTests package
mvn -B -ntp -pl atf-api -am "-Datf.api.suite=src/test/resources/suites/framework-api.xml" test
```

</details>

These local contracts do not establish remote API authorization or application writes.
See [Testing](../docs/testing/Testing.md) for selection and evidence boundaries.

Fully qualified names change: update imports and recompile the consumer using the [migration guide](../docs/testing/Module_Test_Ownership.md#java-package-migration). Build Core/API from the same qualified checkpoint; see [artifact coherence](../docs/testing/Module_Test_Ownership.md#coherent-artifact-versions).
