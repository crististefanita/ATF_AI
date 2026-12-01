# Framework testing

This guide explains which existing checks answer a change, what they observe,
and how their results support a claim. Start with the design boundaries below;
use the [command cookbook](testing/Testing_Commands.md) for setup and execution recipes.

<a id="test-design-contracts"></a>
## Three lanes, explicit proof

API and UI checks share configuration and reporting. API uses its own request
executor; UI uses the same engine contract through two independent providers.
A test must observe the result at the boundary it claims to protect.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    API["API check"] -->|executes| Request["Request executor"]
    UI["UI check"] -->|delegates| Port["UIEngine"]
    Port -->|selects| PW["Playwright"]
    Port -->|selects| SE["Selenium"]
```

<details>
<summary>Legend: execution paths and shared responsibilities</summary>

- Solid arrows mean execution or delegation; the provider branches are alternatives.
- API request execution has its own budgets, retries and response assertions.
- UIEngine supplies the common UI contract; provider adapters own browser acquisition,
  interaction and release. Selecting one provider does not validate the other.
- Configuration and reporting support both paths; they are omitted to keep this
  diagram focused. [Architecture](Architecture.md) owns the module/dependency map.

</details>

| Lane | Design owner | Observable oracle | Proof limit |
|---|---|---|---|
| API | [Request executor](../atf-api/src/main/java/com/api/client/ApiRequestExecutor.java) | Request order, retry budget and original failure | Doubles prove local execution contracts; GoRest needs separate execution |
| Playwright | [Playwright provider](../atf-playwright/src/main/java/com/ui/engine/playwright/PlaywrightProvider.java) | Acquired resources, page state and actual response | Component collaborators do not prove Chromium behavior |
| Selenium | [Selenium provider](../atf-selenium/src/main/java/com/ui/engine/selenium/SeleniumProvider.java) | Acquired resources, page state and actual response | Browser proof binds the selected binary, driver and typed CDP |

The [API subset](../atf-api/src/test/resources/suites/framework-api.xml) owns
local API selection. Provider-native checks observe resource rollback;
[Selenium browser contracts](../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java) and
[Playwright browser contracts](../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightBrowserContractTest.java)
observes actual page state and a local server's request/response through both adapters.
These are distinct proof levels, even when they protect the same abstraction.

## Choose the proof boundary

| Change or question | Existing selection | Required observation |
|---|---|---|
| One library contract | Owning module and dependencies | Selected assertions and resource ownership |
| Source or documentation ownership | [Governance suite](../atf-governance/src/test/resources/suites/framework-governance.xml) | Owned finding, negative control and actual repair |
| Configuration or cross-module behavior | Default local suite | Local outcomes and meaningful negative controls |
| Real UI interaction or response | Browser profile | Both adapters, actual state/response and cleanup |
| Report integration and publication | Reporting subset and aggregate profile | Outcomes, attachments and generated reader |
| Existing application behavior | Explicit concrete class | Target deployment, identities and persisted state |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Boundary["Choose boundary"] -->|select| Check["Existing checks"]
    Check -->|observe| Result["Native outcome"]
    Result -->|retain| Proof["Evidence and limits"]
```

<details>
<summary>Legend: how a result becomes a bounded claim</summary>

- Solid arrows describe the review sequence, not runtime dependencies.
- Select the smallest existing check that exposes the changed boundary, then run
  the relevant complete selection before closing feedback.
- Retain original PASS, FAIL and SKIP outcomes. A skipped check supplies no execution proof.
- Source governance proves its supported inspection rule. Fixtures prove their
  local behavior; application acceptance requires the intended deployment.

</details>

## Local baseline

The default reactor runs each library's owned local suite, the independent
[governance suite](../atf-governance/src/test/resources/suites/framework-governance.xml)
and the [application local suite](../atf-tests/src/test/resources/suites/framework-local.xml).
Default class ownership is explicit; dependency test classes are not selected implicitly.

- API owns request budgets, call ordering, lifecycle and original failure propagation.
- Core owns shared configuration, common UI delegation and neutral support contracts.
- Reporting owns backend integration, emitted evidence and component presentation.
- Application components, Core action checks and governance comparisons have distinct subjects.

Keep fixture outcomes separate from deployment acceptance. Observe independent
state or failure identity, retain negative controls and verify the actual repair.

See [module test ownership](Module_Test_Ownership.md) for source and test-JAR boundaries.

The [method inventory policy](governance/Code_And_Documentation_Policy.md#existing-test-quality)
pins all 637 existing methods and 124 executable class owners. Inventory checks
do not establish execution. Use the [local baseline recipe](testing/Testing_Commands.md#local-baseline).

## Selective checks

| Focus | Existing owner selection | Design question |
|---|---|---|
| API | [API suite](../atf-api/src/test/resources/suites/framework-api.xml) | Are setup, readiness, budgets and failures preserved locally? |
| Core | [Core local suite](../atf-core/src/test/resources/suites/framework-local.xml) | Do common options, actions and lifecycle retain their contracts? |
| Reporting | [Reporting suite](../atf-reporting/src/test/resources/suites/framework-reporting.xml) | Do adapters preserve outcomes and evidence structure? |
| Product | [Application local suite](../atf-tests/src/test/resources/suites/framework-local.xml) | Do product components retain their own application oracles? |

A class filter can explicitly allow upstream modules with no match to continue.
Inspect the requested identities and native outcomes; compilation or an empty
selection is insufficient proof. [Selective recipes](testing/Testing_Commands.md#selective-checks)
state the real owner and keep focused results separate from full qualification.

## Browser preparation and checks

Browser checks use local pages and run from their owning modules:

| Subject | Selection |
|---|---|
| Selenium locators and responses | [Selenium suite](../atf-selenium/src/test/resources/suites/framework-browser.xml) |
| Playwright locators and responses | [Playwright suite](../atf-playwright/src/test/resources/suites/framework-browser.xml) |
| Product-page selectors | [Application suite](../atf-tests/src/test/resources/suites/framework-browser.xml) |
| Screenshots, windows and report integration | [Reporting suite](../atf-reporting/src/test/resources/suites/framework-browser.xml) |

Provider data runs only in its adapter. Product selectors exercise both adapters;
the application suite retains those two existing checks.

### Playwright runtime

Prepare the Chromium revision selected by the pinned Java SDK, then verify actual
page/response behavior. Browser acquisition alone is not execution evidence.
See the [Playwright preparation](testing/Testing_Commands.md#playwright-runtime).

### Selenium pinned Manager route

Align the browser, driver and typed CDP with the POM-owned matrix; retain their
actual identities with the result. Cache overrides and Manager preparation belong
to the [Selenium recipe](testing/Testing_Commands.md#selenium-pinned-manager-route).

### Complete browser selection

Run the [complete browser selection](testing/Testing_Commands.md#complete-browser-selection)
after preparing both runtimes. Local-page success does not establish public
application acceptance. Preserve complete screenshots and original failures.

## Reporting acceptance

The [reporting subset](../atf-reporting/src/test/resources/suites/framework-reporting.xml)
checks backend integration. Its [aggregate suite](../atf-reporting/src/test/resources/suites/framework-aggregate.xml)
retains exactly the reporting module's local class inventory and publishes Extent.
The reader covers those component cases, not the complete reactor or application journeys.

Reconcile statuses, counts, timing and attachments with the original native
results. Other modules retain their own Surefire reports. Metadata-only report
subjects supply controlled presentation inputs and do not represent an application execution.

Use the [reporting recipes](testing/Testing_Commands.md#reporting-acceptance).

## Application journeys

Existing application classes are opt-in. Configure the intended `base.url` or
`base.url.api`; API writes require an explicit `auth.token`. The local API subset
uses fixtures/doubles and makes no GoRest request.

[PositiveUserTests](../atf-tests/src/test/java/com/api/tests/PositiveUserTests.java)
contains two existing GoRest writes. Missing credentials can produce setup SKIP;
that is not application acceptance. Use the
[application prerequisites](testing/Testing_Commands.md#application-journeys).

<a id="existing-product-e2e-audit"></a>
## Retained product UI audit

The same existing UI methods can run through either provider. They remain
separate from framework-ui and framework-browser.

| Existing owner | Methods | Observed boundary |
|---|---:|---|
| [RegistrationTests](../atf-tests/src/test/java/com/ui/tests/RegistrationTests.java) | 6 | Registration and invalid-input rejection |
| [AccountAuthenticatedAreaTests](../atf-tests/src/test/java/com/ui/tests/AccountAuthenticatedAreaTests.java) | 5 | Account, profile, favorites, invoices and messages navigation |
| [ProfileContactAddressMemoryTests](../atf-tests/src/test/java/com/ui/tests/ProfileContactAddressMemoryTests.java) | 5 | Registered contact/address values observed in profile |

- Action PASS means technical completion. Business PASS needs a separate
  expected/actual validation; a negative case passes when its rejection oracle succeeds.
- Use separate engine histories. The configured demo creates synthetic customers;
  these selections do not create invoices, alter admin orders or delete customers.
- Browser teardown closes sessions. Application-data cleanup is a separate obligation.

The [living principles](Living_Architecture_UI_API_doc_v1_0.md#retained-principles),
[per-engine publication contract](../artifacts/reports/README.md#retained-ui-report-publication)
and [retained UI recipes](testing/Testing_Commands.md#retained-product-ui-audit) own the details.

## Run location and scope

Use the reactor root of a disposable validation copy, following
[Development](Development.md). Keep builds, browser/Maven caches and complete
run history outside development and live checkouts. Maintain the existing E2E
inventory and desktop-browser scope; do not add journeys or use emulators.

## Explicit configuration

Resolve an existing consumer file once at the reactor root before Maven enters
modules. The [configuration recipe](testing/Testing_Commands.md#explicit-configuration)
explains resource replacement, JVM precedence and portable resolution.

## Output and evidence

| Evidence role | Retention boundary | Review criterion |
|---|---|---|
| Complete runs, including failures | External run history | Source checkpoint, command, subjects and native outcomes |
| Selected native proof | Ignored artifacts/reports/current | Captured revision and original verdict |
| Retained UI reader | One audited reader per engine | Same subjects/statuses in native XML and report |
| Atlas understanding | One HTML per project in artifacts/atlas/current | Captured source/evidence and explicit unknowns |

Keep each run separate. The [output cookbook](testing/Testing_Commands.md#output-and-evidence)
owns default paths; the [artifact contract](../artifacts/README.md#verification)
owns publication and consistency checks. Atlas retrieval helps review source
claims; retrieval or a successful consistency check supplies no fresh test execution.

Fixture, layering and validation conventions are maintained in the [test design guide](testing/Test_Design_Best_Practices.md).
