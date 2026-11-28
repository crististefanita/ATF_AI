# atf-api

## Overview

A reusable REST API library: request execution, bounded retries, response assertions
and API test lifecycle. Coordinates: `com.ai:atf-api:1.0.0`; Java packages are now
`com.api`. Existing behavior and public class names are preserved.

```mermaid
flowchart LR
    Consumer["Consumer API checks"] --> API["atf-api"]
    API --> HTTP["REST Assured"]
    API --> Core["Core configuration and neutral reporting"]
```

<details>
<summary>Legend: dependencies and reusable boundary</summary>

Solid arrows show library use. API owns HTTP execution and response contracts;
Core supplies configuration and neutral reporting. Browser adapters and Extent
are independent choices. Product endpoints and business fixtures belong to the consumer.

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
<summary>Dependency coordinates</summary>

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

## Verification

The [existing API subset](src/test/resources/suites/framework-api.xml) and default local API contracts execute in this module. Application-specific API journeys remain in atf-tests. Source ownership is checked by [atf-governance](../atf-governance/README.md).

<details>
<summary>Run module packaging and existing local API checks</summary>

```powershell
mvn -B -ntp -pl atf-api -am -DskipTests package
mvn -B -ntp -pl atf-api -am "-Datf.api.suite=src/test/resources/suites/framework-api.xml" test
```

</details>

These local contracts do not establish remote API authorization or application writes.
See [Testing](../docs/Testing.md) for selection and evidence boundaries.

Fully qualified names change: update imports and recompile the consumer using the [migration guide](../docs/Module_Test_Ownership.md#java-package-migration). Build Core/API from the same qualified checkpoint; see [artifact coherence](../docs/Module_Test_Ownership.md#coherent-artifact-versions).
