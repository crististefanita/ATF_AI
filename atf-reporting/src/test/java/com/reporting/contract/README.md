# Reporting contract tests

## Overview

These [atf-reporting](../../../../../../README.md) checks protect the Core
reporting contracts and [reporting implementation](../../../../../../README.md):
lifecycle, steps, Extent rendering, attachments, runtime audit
and aggregate publication.

## Test ownership

| Area | Example |
|---|---|
| Suite/session isolation | [ReportingManagerSessionContractTest](../../reporting/contract/regression/ReportingManagerSessionContractTest.java) |
| Lifecycle failure preservation | [TestListenerFailureContractTest](../../reporting/contract/lifecycle/TestListenerFailureContractTest.java) |
| Vendor publication | [adapters](adapters) |
| Aggregate counts, timing and publication | [aggregate](aggregate) |
| Real-browser attachments | [screenshot](screenshot) |

Neutral step contracts stay in [atf-core](../../../../../../../atf-core/src/test/java/com/reporting/step/StepLoggerContractTest.java); the table above lists Reporting-owned checks.

Keep expected failure fixtures explicit and preserve the original test outcome
when reporting diagnostics fail. A focused regression should protect observable
behavior rather than duplicate implementation tokens.

## Execution

Run from an isolated reactor copy:

<details>
<summary>Run Execution commands</summary>

```powershell
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" test
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" "-Dreporting.engine=extent" test
mvn -B -ntp -Paggregate test
```

</details>

Browser rendering and screenshot checks use the explicit browser profile after
preparation. [Testing](../../../../../../../docs/Testing.md) owns setup and artifact
acceptance. Inspect generated reports as well as TestNG results, and preserve
each run separately.
