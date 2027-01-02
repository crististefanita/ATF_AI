# Framework testing command cookbook

Choose the [proof boundary in the testing strategy](../ATF_TestingStrategy.md#choose-the-proof-boundary) before selecting a recipe.
Each recipe below is collapsed by default. Expand only the commands relevant
to the changed contract; a command printed here is not an execution receipt.

Verification uses a full JDK 21. Application modules retain their Java 11 target; the [governance library boundary](../../governance/shared/README.md) requires Java 21 only in governance.

<a id="choose-a-recipe"></a>
## Choose a recipe

| I want to | Start here |
|---|---|
| Inspect or run a maintained profile | [Standalone execution](#standalone-execution) |
| Check a specific API or UI contract | [Selective checks](#selective-checks) |
| Prepare a real browser for local fixtures | [Browser preparation](#browser-preparation-and-checks) |
| Inspect or publish Extent evidence | [Reporting acceptance](#reporting-acceptance) |
| Qualify both documentation editions | [Paired edition qualification](../../governance/Readme_Editions.md#paired-edition-qualification) |
| Verify an existing run bundle | [Verify run evidence](#verify-run-evidence) |
| Measure Java execution coverage | [Coverage](#coverage-audit) |

<a id="standalone-execution"></a>
## Standalone execution

Run the launcher from the repository root. Inspect a draft with `--plan`. To execute a profile, commit the intended source and start with a clean checkout.

Read plan JSON before running. After execution, use the generated run ID to check the existing bundle.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Profile["Profile"]
    Profile -->|execute| Run["Run in copy"]
    Run -->|records| Bundle["Run bundle"]
    Bundle -->|verify| Integrity["Integrity"]
    Bundle -->|supplies evidence| Verify["Exact --verify"]
    Profile -->|inspect| Plan["Plan JSON"]
    Plan -->|approved selection| Verify
```

<details>
<summary><strong>Legend — plan, execute and verify</strong></summary>

- Plan mode resolves the approved commands, source hashes and time limits. It leaves execution to the run mode.
- Verification checks the existing bundle’s registered paths and hashes. Read native outcomes to establish which checks passed.
- For exact verification, take `selection` from the approved plan and provide the
  expected profile and commit. [Verification recipe](#verify-run-evidence)

</details>

Prepare Git, Node.js `>=24.22.3 <25`, a full JDK 21 and Maven. Set `JAVA_HOME` or use the JDK on `PATH`. Set `MAVEN_HOME` for quality.

`ATF_WORK_ROOT` selects an existing directory outside the checkout for temporary copies. Its default is the system temp directory. `ATF_MAVEN_REPO` selects a caller-owned Maven cache.

Each ordinary step has a 60-minute limit. The quality audit has 130 minutes for
its four bounded producers and audit preparation. The plan and receipt record
the limit of each step.

| Profile | Maintained selection | Proof boundary |
|---|---|---|
| unit | All classes classified as unit tests | Local values and intentional rejections |
| component | All classes classified as component tests | Controlled collaboration and structural contracts |
| local | Default Java reactor suites and maintained Node checks | Complete maintained local baseline |
| governance | Governance Java selection with dependencies and Node checks | Supported source, structure and tooling contracts |
| coverage | Default Java suites with JaCoCo | Execution counters, native verdicts and proof axes |
| quality | Bootstrap and existing QualityAudit producers | Scoped analyzer observations and audit completeness |
| extent | Existing reporting aggregate | Native Extent publication and its owned tests |
| browser | Maintained local browser fixtures, explicitly selected | Real prepared browsers against controlled local pages |
| all | Default Java suites with JaCoCo, Node, quality and Extent | Maintained local proof in one run bundle |

<a id="preview-local-plan"></a>

<details>
<summary><strong>Preview and run the local profile</strong></summary>

```powershell
node tools/testing/run.mjs local --plan
node tools/testing/run.mjs local
```

</details>

<a id="run-component-profile"></a>

<details>
<summary><strong>Run the unit or component profile</strong></summary>

```powershell
node tools/testing/run.mjs unit
node tools/testing/run.mjs component
```

</details>

<details>
<summary><strong>Complete profile and browser checks</strong></summary>

```powershell
node tools/testing/run.mjs all --plan
node tools/testing/run.mjs all
node tools/testing/run.mjs browser
```

</details>

<a id="verify-run-evidence"></a>

Use the run ID to check bundle integrity. Add the expected profile and commit to verify those fields,
including for historical receipts.

When generating a plan, run `git rev-parse HEAD` in the same checkout to capture its full commit ID.
Keep that ID alongside the `--plan` JSON when approving the plan.

To verify the exact selection, supply the approved profile, full commit and saved `selection`. The
fingerprint binds the ordered steps, arguments, test scope and source hashes. If the fingerprint is
unavailable, report only the checks supported by the available inputs.

<details>
<summary><strong>Verify the evidence for an existing run</strong></summary>

```powershell
$runId = Read-Host 'Run ID'
$profile = Read-Host 'Expected profile'
$commit = Read-Host 'Expected full source commit'
$selection = Read-Host 'Expected selection fingerprint'
node tools/testing/run.mjs --verify $runId --profile $profile --commit $commit --selection $selection
```

</details>

`--verify` exits with code `0` when the bundle passes the requested checks. The JSON `status` reports
the run outcome as `COMPLETE` or `INCOMPLETE`. Exact verification also checks the recorded invocation
of every launched step.

The [launcher policy](../../../tools/testing/catalog.mjs) allows Maven's `-V` and optional cache, and the fixed Java audit configuration.
The test [`exact verification refuses a change confined to the second executed step`](../../../tools/testing/run.test.mjs) covers a mismatch limited to that invocation.

For `Missing registered file <path>`, recover the original from the same run's archive. For
`Unexpected file <path>`, verify an intact copy from that archive.

The `unit` and `component` commands select every class at that level in the
[reviewed inventory](../ATF_TestingStrategy.md#local-test-classification) by its fully qualified
name. Browser fixtures and application journeys use separate entry points.

The `all` plan runs `coverage`, `node`, `quality-bootstrap`, `quality` and
`extent` in that order. The `coverage` step runs the default Java reactor once
with JaCoCo and registers `coverage/cohorts.json`. The `extent` step runs the
reporting aggregate in its own scope.

| Mode | Output | How to use it |
|---|---|---|
| Plan | JSON on standard output | Preview the selected commands and limits |
| Execute | `artifacts/runs/<unique-id>/` with `README.md` and run.json | Open the index for native results, logs and registered hashes |
| Verify an existing run | Checked targets, hashes and requested scope | Read the verdict at the scope requested by the invocation |

The standalone run directory is ignored by Git. Read the verdict of each gate and its original failures before using the result.

- **Extent** — The extent/ step owns the native Extent HTML. Coverage and analysis have their own native readers.
- **Earlier publications** — reports/current retains selected historical readers within their original scope.
- **Execution boundary** — The all profile covers maintained local checks. Browser runs are explicit and preserve provider results. Deployment and live application acceptance follow their own workflows.

## Run location and scope

Run every manual Maven command below from the reactor root of a disposable validation
copy, following [Development](Development.md). Do not build in the development
or live checkout. Keep Maven/browser caches and the evidence from manual commands
outside those source checkouts. The standalone runner records its own indexed
bundle under artifacts/runs.

## Local baseline

<details>
<summary><strong>Run the default local and governance selection</strong></summary>

```powershell
mvn -B -ntp test
```

</details>

The root command runs each library-owned local suite, the
[application/integration local suite](../../../atf-tests/src/test/resources/suites/framework-local.xml)
and the independent [governance suite](../../../atf-governance/src/test/resources/suites/framework-governance.xml). Local regressions use fixtures and doubles
for configuration, API execution, UI delegation and reporting. They exclude
browser-dependent cases, intentional failure fixtures and live application
journeys. A successful compile or a skipped suite is not execution evidence.

This Maven recipe selects Java suites. The standalone local profile also runs
the approved Node checks and registers their separate evidence.

For release qualification with both documentation editions, use the [paired command](../../governance/Readme_Editions.md#paired-edition-qualification). Its receipt binds each native suite to its commit and peer.

## Selective checks

Select the actual owner with -pl and include its dependencies with -am.
Suite paths are relative to that owner; each module has its own suite property:

<details>
<summary><strong>Run an existing UI/API subset or named contract selection</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
mvn -B -ntp -pl atf-tests -am "-Datf.test.suite=src/test/resources/suites/framework-ui.xml" test
mvn -B -ntp -pl atf-api -am "-Datf.api.suite=src/test/resources/suites/framework-api.xml" test
mvn -B -ntp -pl atf-tests -am "-Dtest=InvoiceEvidenceContractTest,RegistrationSubmissionContractTest,ConfigManagerFileContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

The class-filter flag lets upstream modules continue when the requested class
exists only in an owning module. Check that every requested class actually ran.
Use the [API](../../../atf-api/src/test/resources/suites/framework-api.xml),
[UI](../../../atf-tests/src/test/resources/suites/framework-ui.xml) or
[reporting](../../../atf-reporting/src/test/resources/suites/framework-reporting.xml) suite
for a maintained subset. These subsets do not replace the complete default
governance run.

The API subset selects BaseTestAPIContractTest and
ApiCoreExecutionArchitectureContractTest. It checks framework setup, write
readiness, retry budgets, call ordering and failure propagation with local
fixtures and doubles. It does not call the GoRest service. The existing
[PositiveUserTests](../../../atf-tests/src/test/java/com/api/tests/PositiveUserTests.java)
contains two opt-in GoRest write journeys; both require auth.token. An empty
token causes the shared setup to skip them, which is not passing API application
acceptance. Record these two execution scopes separately.

A library's native checks can be selected with its module and dependencies,
for example `mvn -B -ntp -pl atf-core -am test`. That selection does not run
the cross-module regressions in atf-tests.

## Test method inventory

The source guard compares executable TestNG method identities with a reviewed,
sorted baseline. If an intentional test addition, rename or retirement changes
the inventory, inspect every reported signature and its proof before updating
the list. Use the canonical SHA-256 from the recipe below to update the pin in
`TestMethodInventoryRules`, then rerun the focused owner. Keep the test-change
review and the inventory update together.

<details>
<summary><strong>Review and recheck the existing TestNG method inventory</strong></summary>

```powershell
mvn -B -ntp "-Dsurefire.failIfNoSpecifiedTests=false" "-Dtest=FrameworkArchitectureGovernanceTest" test
$inventoryPath = 'atf-governance/src/test/resources/governance/test-method-inventory.txt'
$canonicalText = [System.IO.File]::ReadAllText((Resolve-Path -LiteralPath $inventoryPath)).Replace("`r`n", "`n")
$inventoryStream = [System.IO.MemoryStream]::new([System.Text.Encoding]::UTF8.GetBytes($canonicalText))
try {
    (Get-FileHash -InputStream $inventoryStream -Algorithm SHA256).Hash.ToLowerInvariant()
} finally {
    $inventoryStream.Dispose()
}
```

</details>

This component selection injects collaborator failures and starts no browser.
It retains the original failure and observes independent cleanup state. Run the
complete local selection as well before closing feedback.

<details>
<summary><strong>Recheck existing UI lifecycle, configuration and adapter rollback contracts</strong></summary>

```powershell
mvn -B -ntp "-Dsurefire.failIfNoSpecifiedTests=false" "-Dtest=BaseTestUIContractTest,UiEngineRuntimeOptionsContractTest,WaitUtilsContractTest" test
mvn -B -ntp -pl atf-playwright,atf-selenium -am test
```

</details>

## Browser preparation and checks

Use the portable work-root/cache variables from
[Development](Development.md#working-roles), then enter the validation copy's
reactor root. Keep browser acquisition separate from acceptance evidence.

### Playwright runtime

Install the Chromium revision selected by the pinned Playwright Java SDK.
The SDK uses its bundled Node runtime. Prepare local Maven artifacts before
invoking the adapter's CLI:

<details>
<summary><strong>Prepare the pinned Playwright browser runtime</strong></summary>

```powershell
$env:PLAYWRIGHT_BROWSERS_PATH = Join-Path $workRoot 'cache/playwright'
mvn -B -ntp "-Dmaven.repo.local=$mavenCache" -pl atf-playwright -am "-DskipTests" install
mvn -B -ntp "-Dmaven.repo.local=$mavenCache" -f atf-playwright/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install chromium"
$env:PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD = '1'
```

</details>

The installation skips tests. The Playwright flag controls bootstrap downloads. Browser actions still use
the prepared runtime.

### Selenium pinned Manager route

Use the versions selected by the [parent POM](../../../pom.xml) and browser contract:

| Component | Selected version |
|---|---|
| Selenium Java | 4.54.0 |
| Chrome for Testing | 158.0.8127.88 |
| ChromeDriver | 158.0.8127.88 |
| Required typed CDP | 158 |

- **Select the browser.** The [Selenium release](https://www.selenium.dev/downloads/) supplies the Java
  SDK. The
  [Chrome for Testing manifest](https://googlechromelabs.github.io/chrome-for-testing/158.0.8127.88.json)
  lists browser and driver downloads by platform. Set `ATF_CHROME_BINARY` to the exact Chrome executable
  for the host OS. The recipe resolves it without relying on a workstation path or OS cache layout.
- **Let Selenium Manager select the driver.** The factory tries an explicit `webdriver.chrome.driver` or
  an ATF-cached driver first. Leave the JVM property unset, including in inherited JVM options, and
  choose an empty or nonexistent ATF fallback cache.
- **Prepare the Manager cache.** Use a separate cache for the assets Selenium Manager downloads. A
  conflicting `se-config.toml` can override environment settings, so keep its pins consistent with the
  [Selenium Manager configuration](https://www.selenium.dev/documentation/selenium_manager/#configuration).

<details>
<summary><strong>Prepare Selenium Manager and run the existing locator/network parity class</strong></summary>

```powershell
$seleniumCache = Join-Path $workRoot 'cache/selenium'
$fallbackCache = Join-Path $workRoot 'cache/selenium-fallback-empty'
if (Test-Path -LiteralPath $fallbackCache) {
    if (@(Get-ChildItem -LiteralPath $fallbackCache -Force).Count -gt 0) {
        throw 'Use an empty ATF fallback cache to exercise Selenium Manager.'
    }
}
$env:SE_BROWSER_PATH = (Resolve-Path -LiteralPath $env:ATF_CHROME_BINARY -ErrorAction Stop).Path
$env:SE_DRIVER_VERSION = '158.0.8127.88'
$env:SE_CACHE_PATH = $seleniumCache
$env:SE_SKIP_DRIVER_IN_PATH = 'true'
$env:SE_SKIP_BROWSER_IN_PATH = 'true'
$env:SE_AVOID_STATS = 'true'
Remove-Item Env:SE_OFFLINE -ErrorAction SilentlyContinue
mvn -B -ntp "-Dmaven.repo.local=$mavenCache" -pl atf-selenium -am "-Datf.selenium.cache.root=$fallbackCache" "-Dtest=SeleniumBrowserContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

`SeleniumBrowserContractTest` covers Selenium. Run `PlaywrightBrowserContractTest` separately in
`atf-playwright`. Product selectors are checked by `InvoiceSelectorContractTest` in `atf-tests`.

Retain evidence of the actual browser, driver, selected binary and CDP. These local component checks
establish adapter and selector contracts within their fixtures. Use the application journey selection for
product acceptance.

### Complete browser selection

After Maven dependencies and both browser runtimes are prepared, retain the same
environment and fallback-cache argument for offline acceptance:

<details>
<summary><strong>Run the complete browser selection with prepared offline caches</strong></summary>

```powershell
$env:SE_OFFLINE = 'true'
mvn -B -ntp -o "-Dmaven.repo.local=$mavenCache" "-Datf.selenium.cache.root=$fallbackCache" -Pbrowser test
```

</details>

Cache the required assets before enabling either offline option. `SE_OFFLINE` controls network access for
Selenium Manager. Maven's `-o` controls Maven artifact resolution.

The `browser` profile switches four owners to browser selections:

- [Reporting browser suite](../../../atf-reporting/src/test/resources/suites/framework-browser.xml)
- [Selenium suite](../../../atf-selenium/src/test/resources/suites/framework-browser.xml)
- [Playwright suite](../../../atf-playwright/src/test/resources/suites/framework-browser.xml)
- [Application selector suite](../../../atf-tests/src/test/resources/suites/framework-browser.xml)

Other owners keep their local selections. The browser suites use local pages to check engine parity,
screenshots, window and zoom behavior, and reporting interactions.

Preserve complete screenshots when inspecting browser evidence. After a version change, recheck the
matrix, run the browser selection and record the results in feedback.

## Reporting acceptance

Run the reporting integration suite to check Extent, or run the reporting aggregate to collect results
and publish Extent evidence.

<details>
<summary><strong>Run Extent checks and aggregate reporting acceptance</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" "-Dreporting.engine=extent" test
mvn -B -ntp -Paggregate test
```

</details>

Use the [reporting suite](../../../atf-reporting/src/test/resources/suites/framework-reporting.xml) for
the integration and the
[aggregate suite](../../../atf-reporting/src/test/resources/suites/framework-aggregate.xml) for
collection and publication.

Compare the generated artifacts with the TestNG outcome. Check counts, statuses, timing, attachments and
declared output paths.

### Publish the local Extent reader

Use the ID of one `all` run with status `COMPLETE` from the current revision.
The publisher checks its registered Extent evidence and writes the tracked reader,
index and receipt under `artifacts/reports/local/`. The retained reports under
`artifacts/reports/current/` have their own publication workflow.

<details>
<summary><strong>Publish the validated reader from one complete local run</strong></summary>

```powershell
$runId = 'replace-with-complete-all-run-id'
node tools/publication/local-extent.mjs $runId
```

</details>

## Application journeys

Product support and opt-in application classes live in atf-tests. Configure
`base.url` and `base.url.api` for the intended environment. API writes require
an explicit `auth.token`. Select a concrete class with `-Dtest` and the same
upstream no-match flag shown above.

These journeys can create users, orders or invoices. A missing credential,
unavailable service or unexecuted journey does not establish application
acceptance. The active acceptance gaps remain in
[feedback](../../feedback/README.md).

<a id="existing-product-e2e-audit"></a>
## Retained product UI audit

The existing registration, authenticated-account and profile checks use the
same test methods for both providers. They are distinct from framework-ui and
framework-browser, which select framework contracts and browser fixtures.
Neither maintained framework suite silently opts into the public application.

| Existing owner | Methods | Observed contract |
|---|---:|---|
| [RegistrationTests](../../../atf-tests/src/test/java/com/ui/tests/RegistrationTests.java) | 6 | Successful registration and required-field, email, duplicate, password and phone rejection |
| [AccountAuthenticatedAreaTests](../../../atf-tests/src/test/java/com/ui/tests/AccountAuthenticatedAreaTests.java) | 5 | Authenticated account, profile, favorites, invoices and messages navigation |
| [ProfileContactAddressMemoryTests](../../../atf-tests/src/test/java/com/ui/tests/ProfileContactAddressMemoryTests.java) | 5 | Registered contact and address values remain observable in the profile |

Prepare the run for each provider:

- Use a separate disposable validation copy and output history for each command. Prepare the browser
  binaries using the sections above.
- The explicit URL is the configured test demo. Substitute the intended deployment when appropriate.
- The methods create synthetic customers and leave them in the application. They create no invoices and
  make no changes to admin orders. Browser teardown closes the session. Application-data cleanup is a
  separate step.

<details>
<summary><strong>Run the same retained product UI methods through each browser provider</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=RegistrationTests,AccountAuthenticatedAreaTests,ProfileContactAddressMemoryTests" "-Dsurefire.failIfNoSpecifiedTests=false" "-Dui.engine=playwright" "-Dbase.url=https://practicesoftwaretesting.com" "-Dreporting.engine=extent" "-Dreports.timestamp.enabled=false" "-Dui.screenshots.enabled=true" "-Dui.screenshots.on.failure.only=false" "-Dui.screenshots.capture.final.state=true" test
mvn -B -ntp -pl atf-tests -am "-Dtest=RegistrationTests,AccountAuthenticatedAreaTests,ProfileContactAddressMemoryTests" "-Dsurefire.failIfNoSpecifiedTests=false" "-Dui.engine=selenium" "-Dbase.url=https://practicesoftwaretesting.com" "-Dreporting.engine=extent" "-Dreports.timestamp.enabled=false" "-Dui.screenshots.enabled=true" "-Dui.screenshots.on.failure.only=false" "-Dui.screenshots.capture.final.state=true" test
```

</details>

Read the results for each engine:

1. Retain the original Surefire XML, source hashes, exact command, URL, browser identity and
   `ExtentReport.html`.
2. Match each exact class and method, and its status, to the corresponding report node.
3. Read action `PASS` as completion of that action. A business `PASS` requires a separate validation step
   that states what was expected and observed.
4. Preserve native `FAIL` and `SKIP`. A successful negative case must show the expected rejection. Record
   absent validation or a validation step the test never reached as such.

The [living principles](../../Living_Architecture_UI_API_doc_v1_0.md#retained-principles) define source
responsibilities. The
[report publication contract](../../../artifacts/reports/README.md#retained-ui-report-publication)
defines the reader for each engine and the scope of its proof.

A consistency result checks the preserved evidence. Test execution, application-data cleanup and
exhaustive coverage each require their own evidence.

<details>
<summary><strong>Run the retained UI audit maintenance controls</strong></summary>

```powershell
node --test tools/verify-ui-e2e-audit.test.mjs tools/collect-artifacts.test.mjs
```

</details>

The command above runs the maintenance controls. To recheck an already-published native reader, point
`ATF_UI_AUDIT_ROOT` to the external directory with that engine's four original files. The verifier reads
those files as saved and needs no browser session.

<details>
<summary><strong>Recheck one already-published native UI reader without launching a browser</strong></summary>

```powershell
$auditRoot = $env:ATF_UI_AUDIT_ROOT
if (-not $auditRoot) { throw 'Set ATF_UI_AUDIT_ROOT to the external four-file audit bundle' }
node tools/verify-ui-e2e-audit.mjs --source "$auditRoot/source.json" --xml "$auditRoot/native.xml" --html "$auditRoot/ExtentReport.html" --capture "$auditRoot/audit.json"
```

</details>

Use a separate external bundle for the other engine. Only the Extent reader is published in project
artifacts. The original audit inputs stay external, including `audit.json`, the preserved browser DOM
capture.

The verifier reads those inputs and prints its consistency verdict to standard output. Keep that verdict
in a new receipt outside the source checkout. A consistency result of `PASSED` leaves the original test
outcomes `PASS`, `FAIL` and `SKIP` as recorded.

<a id="coverage-audit"></a>
## Java execution coverage

The optional coverage-audit profile measures main-code execution separately from
test verdicts. The [coverage guide](../../quality/Test_Coverage.md) explains
denominators, cohorts and interpretation limits.

<details>
<summary><strong>Measure existing local tests in a validation copy</strong></summary>

```powershell
mvn -B -ntp -Pcoverage-audit -pl atf-api -am clean verify
# Alternatively, the entire default local selection:
mvn -B -ntp -Pcoverage-audit clean verify
```

</details>

Run the alternatives in separate copies or retain outputs before rerunning.
Each module writes target/coverage/jacoco.exec and target/coverage/report with
HTML/XML/CSV. Preserve them externally with Surefire outcomes, exact sources and
classes. Missing data or class mismatches invalidate the measurement.
These commands do not enable E2E selections; do not combine them with live profiles.

## Explicit configuration

[ConfigManager](../../../atf-core/src/main/java/com/support/config/ConfigManager.java)
loads the classpath framework.properties resource by default. An explicit file
replaces that resource; it must provide the settings needed by the selected
consumer. Individual JVM properties still take precedence.

For a consumer-supplied file at config/local.properties in the validation copy,
or an existing file selected through ATF_CONFIG_FILE, resolve the path once at
the reactor root before Maven enters individual modules:

<details>
<summary><strong>Resolve an explicit consumer configuration before Maven enters modules</strong></summary>

```powershell
$projectRoot = (Get-Location).Path
$configInput = if ($env:ATF_CONFIG_FILE) {
    $env:ATF_CONFIG_FILE
} else {
    Join-Path $projectRoot 'config/local.properties'
}
$configPath = (Resolve-Path -LiteralPath $configInput -ErrorAction Stop).Path
mvn -B -ntp "-Dframework.properties=$configPath" test
```

</details>

This file is an explicit consumer prerequisite, not a bundled repository file.
Resolution fails before Maven if it does not exist. Passing the resolved path
avoids relying on each forked test process having the same working directory.

## Output and evidence

The [artifact archive](../../../artifacts/reports/README.md) owns report classification,
copy integrity and the explicit maintenance-tool checks. Run its Node selection
when changing the collector; Java governance checks do not execute that CLI.

For `atf-tests`, `atf.build.directory` changes the Maven build directory and `surefire.reportsDirectory`
sets the path for native test results. Upstream libraries keep their own `target` directories, and
runtime reporting destinations are configured separately.

Under the default configuration, paths are relative to the validation copy:

| Output | Location |
|---|---|
| Surefire/TestNG results | Each tested module's target/surefire-reports |
| Cross-module results | atf-tests/target/surefire-reports |
| Extent reports | atf-tests/target/reports |
| Aggregate Extent publication | Reporting module target · see exact path below |
| Standalone run summary and registration | `artifacts/runs/<unique-id>/README.md` and run.json |
| Reconciled Java test invocations | `coverage/cohorts.json` inside the run folder |
| Curated local Extent reader | `artifacts/reports/local/index.html` |

<details>
<summary><strong>Exact generated paths</strong></summary>

- **Aggregate Extent** · `atf-reporting/target/atf-core-aggregate-report/extent/ATFCoreAggregateExtentReport.html`
- **Java invocation cohorts** · `artifacts/runs/<unique-id>/coverage/cohorts.json`

</details>

Runtime properties can redirect report output. Preserve a fresh copy or unique result directories for
each acceptance run so a focused rerun cannot overwrite earlier XML.

Record the source revision, exact command, selected suite, counts and external artifact paths in
feedback. Mark whether each result comes from a historical baseline, a new run, a skipped case or a
selection that was never run. Copying a report or renaming its directory leaves its source and execution
history unchanged.

Current owners and the fixture classifier are explained in [test ownership](../Module_Test_Ownership.md). The API subset uses atf.api.suite and reporting uses atf.reporting.suite; aggregate publishes only the reporting module selection.
