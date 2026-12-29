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

The run ID alone checks bundle integrity. Adding the expected profile and commit also checks those two fields, including for historical receipts.

Take `selection` from the saved `--plan` output for the intended profile and committed source. It identifies the ordered steps, requested arguments, test scope and source hashes. Supply it with the expected profile and full commit to verify the exact selection.
If the approved plan and its expected fingerprint are unavailable, report only the checks supported by the inputs you have.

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

For exact verification with the expected profile, commit and selection from the approved plan, `COMPLETE` confirms that selection, including the recorded invocation of every launched step.
The [launcher policy](../../../tools/testing/catalog.mjs) allows Maven's `-V` and optional cache, and the fixed Java audit configuration.
The [second-step control](../../../tools/testing/run.test.mjs) verifies refusal when only that invocation differs.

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

The preparation command skips execution and is not acceptance evidence.
The Playwright skip flag affects bootstrap downloads, not browser actions.

### Selenium pinned Manager route

Use the versions selected by the [parent POM](../../../pom.xml) and browser contract:

| Component | Selected version |
|---|---|
| Selenium Java | 4.54.0 |
| Chrome for Testing | 158.0.8127.88 |
| ChromeDriver | 158.0.8127.88 |
| Required typed CDP | 158 |

The [Selenium release](https://www.selenium.dev/downloads/) supplies the Java SDK;
the [Chrome for Testing manifest](https://googlechromelabs.github.io/chrome-for-testing/158.0.8127.88.json)
supplies platform-specific browser/driver downloads. Obtain the exact Chrome
binary for the host OS and set the caller-provided ATF_CHROME_BINARY to that
existing executable. The following setup resolves that input without assuming
a workstation path or operating-system cache layout.

The existing factory gives an explicit webdriver.chrome.driver or an ATF-cached
driver priority over Selenium Manager. Leave that JVM property unset, including
in inherited JVM options, and use an empty or nonexistent ATF fallback cache.
The separate Selenium Manager cache holds its downloaded assets. Its configuration
must agree with these pins; a conflicting se-config.toml can override environment
settings, as described in [Selenium Manager configuration](https://www.selenium.dev/documentation/selenium_manager/#configuration).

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

The selected class executes only Selenium. Run PlaywrightBrowserContractTest
separately in atf-playwright; product selectors belong to InvoiceSelectorContractTest
in atf-tests. Retain the actual browser, driver, selected binary and CDP evidence.
These local components do not certify product journeys.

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

SE_OFFLINE controls Selenium Manager network access; Maven's `-o` controls Maven
artifact resolution. Enable them only after the required assets are cached.
The browser profile selects the existing [reporting browser suite](../../../atf-reporting/src/test/resources/suites/framework-browser.xml)
and [Selenium suite](../../../atf-selenium/src/test/resources/suites/framework-browser.xml),
[Playwright suite](../../../atf-playwright/src/test/resources/suites/framework-browser.xml) and
[application selector suite](../../../atf-tests/src/test/resources/suites/framework-browser.xml).
Other owners retain their local selections in the reactor run.
The suite uses local pages to cover engine parity, screenshots, window/zoom
behavior and reporting interactions.

Preserve complete screenshots when inspecting browser evidence. A version change
requires a fresh matrix check and browser run, with results recorded in feedback.

## Reporting acceptance

The maintained Extent contracts and aggregate publication are explicit:

<details>
<summary><strong>Run Extent checks and aggregate reporting acceptance</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" "-Dreporting.engine=extent" test
mvn -B -ntp -Paggregate test
```

</details>

The [reporting suite](../../../atf-reporting/src/test/resources/suites/framework-reporting.xml)
checks Extent integration. The
[aggregate suite](../../../atf-reporting/src/test/resources/suites/framework-aggregate.xml)
collects executed cases and publishes Extent evidence.
Inspect the generated artifacts as well as the TestNG outcome: verify counts,
statuses, timing, attachments and declared output paths.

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

Use a separate disposable validation copy and output history for each command.
Prepare browser binaries using the sections above. The explicit URL below is
the configured testing demo; replace it with the intended deployment when
appropriate. These retained methods create synthetic customers. They do not
create invoices or change admin orders, and they do not delete their customers.
Browser teardown closes sessions; it is not application-data cleanup.

<details>
<summary><strong>Run the same retained product UI methods through each browser provider</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=RegistrationTests,AccountAuthenticatedAreaTests,ProfileContactAddressMemoryTests" "-Dsurefire.failIfNoSpecifiedTests=false" "-Dui.engine=playwright" "-Dbase.url=https://practicesoftwaretesting.com" "-Dreporting.engine=extent" "-Dreports.timestamp.enabled=false" "-Dui.screenshots.enabled=true" "-Dui.screenshots.on.failure.only=false" "-Dui.screenshots.capture.final.state=true" test
mvn -B -ntp -pl atf-tests -am "-Dtest=RegistrationTests,AccountAuthenticatedAreaTests,ProfileContactAddressMemoryTests" "-Dsurefire.failIfNoSpecifiedTests=false" "-Dui.engine=selenium" "-Dbase.url=https://practicesoftwaretesting.com" "-Dreporting.engine=extent" "-Dreports.timestamp.enabled=false" "-Dui.screenshots.enabled=true" "-Dui.screenshots.on.failure.only=false" "-Dui.screenshots.capture.final.state=true" test
```

</details>

For each engine, retain original Surefire XML, source hashes, command, URL,
browser identity and ExtentReport.html. Reconcile the exact class/method subjects
and statuses with the report nodes. An action PASS establishes action completion;
the separate validation step must state expected/actual observations before
business PASS. Preserve FAIL and SKIP outcomes and distinguish missing or
unreached validation from a successful negative scenario.

The [living principles](../../Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
define the source responsibilities. The
[report publication contract](../../../artifacts/reports/README.md#retained-ui-report-publication)
defines the per-engine reader and proof boundary. Audit consistency does not
establish a test execution, application-data cleanup or exhaustive coverage.

<details>
<summary><strong>Run the retained UI audit maintenance controls</strong></summary>

```powershell
node --test tools/verify-ui-e2e-audit.test.mjs tools/collect-artifacts.test.mjs
```

</details>

The command above executes the maintenance controls. To recheck one already
published native reader without launching browsers or changing its evidence,
set ATF_UI_AUDIT_ROOT to its preserved external four-file engine directory:

<details>
<summary><strong>Recheck one already-published native UI reader without launching a browser</strong></summary>

```powershell
$auditRoot = $env:ATF_UI_AUDIT_ROOT
if (-not $auditRoot) { throw 'Set ATF_UI_AUDIT_ROOT to the external four-file audit bundle' }
node tools/verify-ui-e2e-audit.mjs --source "$auditRoot/source.json" --xml "$auditRoot/native.xml" --html "$auditRoot/ExtentReport.html" --capture "$auditRoot/audit.json"
```

</details>

Select the other engine by choosing its own external bundle. Only its Extent
reader is published in project artifacts; native audit inputs stay external. audit.json is the
preserved native DOM capture, not the consistency result printed by this command.
The checker reads the original files and writes its verdict to standard output;
preserve a new receipt outside source when recording that recheck. A PASSED
consistency result retains the original native PASS, FAIL and SKIP outcomes.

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

The `atf.build.directory` override relocates Maven compile output for atf-tests
only. `surefire.reportsDirectory` selects that module's execution results.
Upstream library targets and runtime report destinations are configured
separately; these properties do not relocate every artifact in the reactor.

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

Record the source checkpoint, exact command, selected suite, counts and external
artifact paths in feedback. Distinguish historical baseline evidence, newly
executed checks, skipped cases and unexecuted checks. A copied report or a
renamed directory is not a new run.

Current owners and the fixture classifier are explained in [test ownership](../Module_Test_Ownership.md). The API subset uses atf.api.suite and reporting uses atf.reporting.suite; aggregate publishes only the reporting module selection.
