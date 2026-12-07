<a id="atf-ai-testing-guide"></a>

# ATF AI testing guide

<a id="at-a-glance"></a>

## At a glance

Use the [testing strategy](ATF_TestingStrategy.md) to choose the proof boundary. This guide maps that boundary to a runnable selection and its evidence.

<a id="test-matrix"></a>

## Test matrix

| Scope | Levels | Selection | Evidence |
| --- | --- | --- | --- |
| `atf-core` | Unit and component | `local`, or `unit` for direct rules | Native assertions for policy, configuration and lifecycle |
| `atf-governance` | Governance | Maven module selection below | Rule diagnostics for architecture, source and documentation |
| `atf-tests`, `atf-api` | Component | `component`, or native TestNG suite | Fixture-backed behavior and expected failures |
| `atf-playwright`, `atf-selenium` | Component and browser integration | `component` or `browser` | Controlled adapter contracts or native browser observations |
| `atf-reporting` | Component and integration | Native Extent selection below | TestNG results, receipt and HTML steps |
| Configured application | E2E acceptance | [Application journeys](execution/Testing_Commands.md#application-journeys) | Business assertions in the configured API or UI |

See [module test ownership](Module_Test_Ownership.md) for individual classes and their collaborators.

<a id="run-the-checks"></a>

## Run the checks

Preview the selected commands from the repository root. Run the standalone selection from a clean Git checkout. Use the [standalone prerequisites](execution/Testing_Commands.md#standalone-execution) to prepare the tools.

<details>
<summary>Local selection and run verification</summary>

```powershell
node tools/testing/run.mjs local --plan
node tools/testing/run.mjs local
node tools/testing/run.mjs component
node tools/testing/run.mjs --verify $runId
```

</details>

Set `$runId` to the identifier printed by the run before verifying its evidence. For an isolated governance or reporting change, run the matching Maven command from the reactor root of a validation copy.

<details>
<summary>Maven selections for governance and Extent</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" "-Dreporting.engine=extent" test
```

</details>

Prepare the selected browser and pin its runtime before `node tools/testing/run.mjs browser`. Use the [command cookbook](execution/Testing_Commands.md) for native API and UI selections, browser prerequisites and application acceptance.

<a id="read-the-evidence"></a>

## Read the evidence

- Check the run ID, scope and assertions in the native result. Read the [artifact contract](../../artifacts/README.md) before opening the HTML report.
- Local browser fixtures prove provider behavior. Application acceptance requires the business selection and its own native result.
- Mark unexecuted selections `NOT RUN` and record the missing prerequisite. The [published reports](../../artifacts/reports/README.md) record scope and provenance.
