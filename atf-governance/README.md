# atf-governance

## Overview

Code, dependency, test-selection and documentation governance has its own owner:
com.ai:atf-governance:1.0.0. Reusable rules are packaged from main; existing
annotated contracts and their negative controls execute from test.

```mermaid
flowchart LR
    Source["All owned source trees"] --> Rules["Rules and explicit boundaries"]
    Rules --> Finding["Observed finding and repair hint"]
    Cases["Owned negative controls"] --> Rules
```

<details>
<summary>Legend: inspection and independent controls</summary>

Arrows show inspection and rule invocation. A finding identifies the observed
rule, owner and recheck. Tests retain the violation and the real repair;
inspection does not establish remote application behavior.

</details>

## Ownership

| Source root | Responsibility |
|---|---|
| [Main rules](src/main/java/com/atf/governance) | Architecture, source, documentation and translation inspection |
| [Annotated contracts](src/test/java) | Existing governance checks, source discipline and negative fixtures |
| [Method inventory](src/test/resources/governance) | All 585 existing methods across seven module test trees |
| [Default suite](src/test/resources/suites/framework-governance.xml) | Explicit owned class selection |

Runtime libraries are test dependencies for provider discovery and compilation
of documented examples. Shared source-path helpers come from the test-scoped
Core tests classifier. Neither dependency category becomes a runtime dependency
of consumers of this rule JAR.

## Verification packages

Rules and private controls use com.atf.governance. UI source-boundary checks live in its ui subgroup: they inspect architecture rather than own browser behavior. The same rule family governs every module test namespace.

See the [verification package map](../docs/Module_Test_Ownership.md#verification-package-map) for owner rules, exact exceptions and migration obligations.

## Execution

<details>
<summary>Run the owned gate or complete reactor</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
mvn -B -ntp verify
```

</details>

Library-local tests execute in their owners before governance. Module browser
and aggregate profiles retain independent selections. A focused result supplies
its own evidence and does not replace complete reactor qualification.

Use the [policy](../docs/governance/Code_And_Documentation_Policy.md),
[module ownership](../docs/Module_Test_Ownership.md) and
[diagnostic workflow](../docs/governance/Failure_Diagnostics.md) to inspect a failure.
Preserve original outcomes, verify the repair and keep its proof boundary explicit.
