# atf-governance

Governance applies the shared library to module boundaries, source discipline, test selection and documentation. This module owns ATF-specific rules and runs native tests from the test tree.

<a id="overview"></a>
<a id="at-a-glance"></a>
## At a glance

| Decision | Contract |
|---|---|
| Result | [Owned findings with rule, repair hint and recheck](../docs/governance/guides/Failure_Diagnostics.md#message-structure) |
| Consumer boundary | Source inspection and controlled fixtures qualify declared contracts |
| Verify | [Local suite](src/test/resources/suites/framework-governance.xml): Architecture, documentation and negative/repair controls |

<a id="module-technologies"></a>
<details>
<summary><strong>Technology stack — roles and Maven scopes</strong></summary>

| Technology | Role in this module | Maven scope |
|---|---|---|
| [Governance Kit](../docs/governance/shared/README.md) | Portable inspection algorithms and immutable facts | `compile` |
| TestNG | Lifecycle hooks and test contracts | `compile` |
| ArchUnit | Compiled runtime dependency boundaries | `test` |
| [Core](../atf-core/README.md) | Neutral contracts, configuration and lifecycle | `test` |
| [API](../atf-api/README.md) | Reusable HTTP execution and response assertions | `test` |
| [Playwright adapter](../atf-playwright/README.md) | Provider composition and browser verification | `test` |
| [Selenium adapter](../atf-selenium/README.md) | Provider composition and browser verification | `test` |
| [Reporting backend](../atf-reporting/README.md) | Optional Extent integration checks | `test` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Shared private verification helpers | `test` |

`compile` supplies compilation and runtime APIs; `runtime` adds the execution binding. `provided` is compiler support; `test` stays in private module verification. The [module POM](pom.xml) owns direct declarations and inherited versions; transitive dependencies are not duplicated here.

Coordinates: `com.ai:atf-governance:1.0.0`. The [parent](../pom.xml) keeps application modules on Java 11; this governance module targets Java 21 for the pinned shared library.

</details>

<a id="module-boundary"></a>
### Module boundary

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Cases["Negative controls"] -->|exercise| Rules["Governance rules"]
    Rules -->|inspect| Source["Owned sources"]
    Rules -->|report| Finding["Finding and hint"]
```

<details>
<summary><strong>Legend — inspection and repair</strong></summary>

- Rules inspect selected source. Findings point to the owner, suggested repair and recheck.
- Negative controls reject a specific defect and accept its repair.

</details>


<a id="auditable-quality-maintenance"></a>
## Auditable quality maintenance

The [QualityAudit entry point](src/main/java/com/atf/governance/QualityAudit.java)
coordinates native governance and static analyzers from a frozen checkout.
It preserves original reports, rejects incomplete inputs and checks main/test scope.
The [audit guide](../docs/quality/Static_Analysis.md#maintained-audit-command) owns collapsed
commands, outcome meanings, locking limits and the evidence layout.

The [governed improvement loop](../docs/quality/Static_Analysis.md#governed-improvement-loop)
connects observations, counterexamples, corrections and reviewed knowledge.
The [API documentation evaluator](src/main/java/com/atf/governance/documentation/api/DocumentationApiSettingsRules.java)
owns configuration facts behind the existing Markdown facade.

The [shared Markdown rules](../docs/governance/shared/README.md#reuse-and-local-responsibility)
parse anchors, code spans, table cells and disclosures. The [fragment contract](../docs/governance/guides/practices/Documentation_Best_Practices.md#fragment-truth)
defines supported targets and literal-context controls.

## Reusable project review

[ProjectGovernance](src/main/java/com/atf/governance/review/ProjectGovernance.java)
inspects an explicit Maven project's sources through AST and shared Markdown rules.
It retains exact inputs and candidates with hints without executing target code.
The [portable contract](../docs/governance/Code_And_Documentation_Policy.md#portable-project-review)
owns collapsed commands, scope, exits and proof limits.

[Adoption](../docs/governance/guides/Portable_Review_Adoption.md) owns triage against
the target's accepted rules before promotion into a local gate.

| Owner | Contract |
|---|---|
| ProjectReviewInputs | Source admission, snapshot, hashes and evidence |
| ProjectJavaRules | Syntax, comments and distinct declaration/file metrics |
| ProjectDocumentationRules | Shared readability without the local schema |

## Ownership

| Source root | Responsibility |
|---|---|
| [Main rules](src/main/java/com/atf/governance) | Architecture, source, documentation and translation inspection |
| [Annotated contracts](src/test/java) | Existing governance checks, source discipline and negative fixtures |
| [Method inventory](src/test/resources/governance) | All 660 maintained methods across seven module test trees |
| [Default suite](src/test/resources/suites/framework-governance.xml) | Explicit owned class selection |

Runtime libraries are test dependencies for provider discovery and compilation
of documented examples. Shared source-path helpers come from the test-scoped
Core tests classifier. Neither dependency category becomes a runtime dependency
of consumers of this rule JAR.

<a id="verification-packages"></a>
<details>
<summary><strong>Verification packages and private fixtures</strong></summary>

The four portable source-review owners form the explicitly registered com.atf.governance.review family. Its growth/substitution control rejects unreviewed helper files.

Rules and private controls use com.atf.governance. UI source-boundary checks live in its ui subgroup: they inspect architecture rather than own browser behavior. The same rule family governs every module test namespace.

See the [verification package map](../docs/testing/Module_Test_Ownership.md#verification-package-map) for owner rules, exact exceptions and migration obligations.

</details>

## Execution

Use the first command for governance and its reactor prerequisites. Run the
second for complete reactor verification.

Library-local tests run in their
owner modules before governance. The browser and aggregate profiles keep
independent selections.

<details>
<summary><strong>Run the owned gate or complete reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
mvn -B -ntp verify
```

</details>

Use the [policy](../docs/governance/Code_And_Documentation_Policy.md),
[module ownership](../docs/testing/Module_Test_Ownership.md) and
[diagnostic workflow](../docs/governance/guides/Failure_Diagnostics.md)
to inspect a failure. Keep the original result, verify the repair and record
the claim that the focused recheck proves.

## Rendered documentation review

The [review component](tools/readme-rendering.mjs) compares local captures
with source labels. It checks effective text size, clipping and tables across
the paired desktop widths.

The tools descriptor pins Node.js `>=24.22.3 <25` for these optional tools.
Maven execution is independent of Node.

Run the component test to check the rendering rules on controlled inputs.

<details>
<summary><strong>Run rendering component controls</strong></summary>

```powershell
node --test atf-governance/tools/readme-rendering.test.mjs
```

For rendered acceptance, use a schema 2 capture, including manifest and
renderer identity, Markdown and HTML digests for each view, and the source
loaded into the DOM. Capture again when a relationship changes, even if its
labels stay the same.

| Evidence | Comparison | On mismatch |
|---|---|---|
| Markdown / HTML | Reviewed files, capture and loaded DOM source | Rebuild reader and recapture |
| Renderer | Pinned assets actually used by capture | Reload the exact versions |
| Geometry | Identified label/cell and measured value | Repair content and inspect visually |

Keep the files beside inputs.json. Run the verifier with `--inputs`,
`--capture` and a new `--out`. Findings give the observed value, meaning,
repair guidance and owner. Use a new destination to retain existing results.
Historical captures stay tied to their revisions under the
[policy limits](../docs/governance/Code_And_Documentation_Policy.md#module-diagram-rendering).

</details>

Installed-adapter comparisons and registry discovery are verified here.
Neutral actions belong to Core and real-browser contracts to each adapter;
see [test owners](../docs/testing/Module_Test_Ownership.md).

## Shared implementation and local acceptance

Use [producer proof and consumer acceptance](../docs/governance/shared/README.md#producer-proof-and-consumer-acceptance)
to find evidence for the shared mechanisms, thin facades and native TestNG
fixtures. ATF_AI owns its project acceptance. [Shared maintenance tooling](../tools/README.md)
documents the pinned loader, project profiles and binary tool archive.

- Diagram legends, word budgets and static Living HTML checks use the same
  shared projection of list items. [Local presentation profiles](src/main/java/com/atf/governance/documentation/DocumentationPresentationRules.java)
  define module names, overview rows and suite routes.
  The [legend policy](src/main/java/com/atf/governance/documentation/diagram/DiagramLegendRules.java)
  defines the calibrated labels and budgets.
- The [local directory policy](src/main/java/com/atf/governance/layout/DirectoryLayoutRules.java)
  selects authored directories and applies the shared count with a limit of eight.
- The local feedback policy defines the two independent scores and lifecycle states.

Use native controls for each local rule. Review the rendered result and the
meaning of the relationships separately.
