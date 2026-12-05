# Java test coverage

Coverage shows which compiled code a selected test run executed. Use it to
locate review candidates, then inspect the test's independent oracle and the
source contract before deciding whether a gap needs work.

## From selection to evidence

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Cohort["Checks"] -->|runs| Code["Code"]
    Code -->|records| Counts["Counters"]
    Counts -->|guides| Review["Review"]
    Review -->|informs| Work["Feedback"]
```

<details>
<summary><strong>Legend: measured execution and reviewed meaning</strong></summary>

- Arrows describe one source checkpoint and one Java selection.
- JaCoCo records execution. Review the assertions to establish what a test protects.
- The reviewed inventory and Surefire results establish the proof axes and invocation counts.
- Feedback retains the source, counter, owner and required proof before a gap becomes accepted work.

</details>

## Tool and scope

The opt-in coverage-audit [parent profile](../../pom.xml) pins
[JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/maven.html), available under
[EPL 2.0](https://www.jacoco.org/jacoco/trunk/doc/license.html). It attaches the
agent to one reused Surefire fork per module and retains caller JVM arguments.

| Observation | Meaning | Review action |
|---|---|---|
| Instruction coverage | Executed bytecode instructions | Locate code absent from the selected execution |
| Line coverage | Source lines with executed instructions | Inspect uncovered and partially exercised lines |
| Branch coverage | Executed if/switch outcomes | Inspect missing decisions and independent expectations |
| Zero total branches | No measured branch denominator | Report N/A rather than a fabricated percentage |

[Counter definitions](https://www.jacoco.org/jacoco/trunk/doc/counters.html)
exclude exception handling from branch counts. Source highlighting requires
matching debug information; generated-code filtering also affects the denominator.
Keep exception and original-cause assertions even when counters are green.

## Cohorts before percentages

The [local classification](../testing/Testing.md#local-test-classification)
assigns an owning module and proof level to each class in the default local
suites. The `atf-governance` suite supplies its own axis. A class that spans
unit and component checks belongs to component.

- `coverage/cohorts.json` reconciles original Surefire invocations by owning class into `unit`, `component` and `governance`. Each invocation belongs to one axis.
- Suite or class drift stops planning. Missing or unmatched native evidence makes the run incomplete.
- JaCoCo percentages describe the combined Java selection. To compare code coverage for different selections, keep their native files separate and use the same main classes and bytecode.
- A module report includes that module's main classes; cross-module execution needs merged data from the same checkpoint.
- Child JVMs are outside the Surefire agent by default; their passing tests can leave parent coverage gaps.

No numerical coverage threshold is enabled. Missing execution data, absent
reports or class-mismatch diagnostics make the declared measurement incomplete.
A successful build alone cannot establish measurement completeness.

## Reproducible use

The standalone `coverage` profile and the `coverage` step of `all` use the
same Maven profile. Each runs the full default Java selection once with JaCoCo.
Invoke the runner from a committed checkout for an isolated build.

<details>
<summary><strong>Plan and run the maintained coverage selection</strong></summary>

```powershell
node tools/testing/run.mjs coverage --plan
node tools/testing/run.mjs coverage
```

</details>

The run's `README.md` and `run.json` register native verdicts, inputs and artifact
hashes. Within `artifacts/runs/<unique-id>/`, read the cohort record at
`coverage/cohorts.json` and JaCoCo at `coverage/<module>/report/index.html`.

Native Extent report HTML retains the extent/ kind. Validate the cohort,
denominator and measurement completeness from their scoped gate and native outputs.

Run the [collapsed coverage recipes](../testing/execution/Testing_Commands.md#coverage-audit)
manually from an isolated validation copy when reproducing the native producer.
The profile writes per-module data to
target/coverage/jacoco.exec and HTML/XML/CSV to target/coverage/report.

| Required record | Retain externally |
|---|---|
| Inputs | Source checkpoint, clean/dirty state, JDK/Maven/tool versions and hashes |
| Execution | Exact arguments, cohort definition, native outcomes and processing diagnostics |
| Coverage | Original exec, HTML, XML/CSV and corresponding main class/source hashes |
| Decision | A source-backed gap, its owner, limits and a focused recheck |

Use the [JaCoCo CLI](https://www.jacoco.org/jacoco/trunk/doc/cli.html) to combine
compatible execution data with the exact main classes and sources when a
cross-module view is needed. Retain the original module reports alongside it.

## Governance and feedback

[StaticAnalysisGovernanceTest](../../atf-governance/src/test/java/com/atf/governance/StaticAnalysisGovernanceTest.java)
rejects implicit activation, floating versions, stale-data append, missing agent
arguments, missing formats and blanket filtering. Invalid controls are repaired
and checked again; native runs separately qualify actual instrumentation.

The `all` profile gives JaCoCo and QualityAudit separate execution steps and evidence.
Preserve its HTML, XML/CSV and exec in the registered run bundle or original
external archive, following the [artifact contract](../../artifacts/README.md#governed-test-runs).

Selected Extent readers retain their publication kind. [Feedback](../feedback/README.md)
retains pending acceptance; completed measurements remain in external evidence.

For [API collections](../../atf-api/README.md#collection-validation), compare the
retained and expanded selections against the same final main classes. Preserve
each execution separately before replacing data. A code repair can change the
denominator; report that separately from the tests' contribution and review
remaining branches without exclusions to obtain a desired percentage.

After copying sources into an already-built validation copy, perform a clean
rebuild. Copying can preserve an older timestamp than the existing class even
when content differs. An incremental no-change result does not establish
source/bytecode correspondence; retain the command and rebuilt inputs.
