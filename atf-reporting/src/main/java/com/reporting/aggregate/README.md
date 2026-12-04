# Aggregate reporting

## Overview

Aggregate publication in [atf-reporting](../../../../../../README.md)
builds one report from executed case records, counts, timings and a caller-owned
descriptor.

## Entry points

- [AggregateReportDescriptor](AggregateReportDescriptor.java): caller-supplied report identity and metadata.
- [AggregateExtentReportWriter](AggregateExtentReportWriter.java): Extent aggregate entry point.
- [AggregateExtentPublicationPipeline](AggregateExtentPublicationPipeline.java): ordered publication of report sections and evidence.

The library publishes observed records. The
[test aggregate infrastructure](../../../../../test/java/com/reporting/contract/aggregate)
collects framework cases through its TestNG listener and supplies the descriptor.
Publication preserves outcome and timing evidence; it does not infer acceptance
from historical reports.

## Verification

The aggregate profile selects the suite in [atf-reporting](../../../../../../pom.xml), with native results in the owning module. The default report directory is
atf-reporting/target/atf-core-aggregate-report.

<details>
<summary><strong>Aggregate publication command</strong></summary>

```powershell
mvn -B -ntp -Paggregate test
```

</details>

Check the generated counts, statuses, timing and attachments. Full commands,
artifact locations and evidence rules belong to
[Testing](../../../../../../../docs/testing/Testing.md).
