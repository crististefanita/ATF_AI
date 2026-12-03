# Adopting portable governance

Portable review helps an owner decide which source rules fit a project. It
retains candidates and repair hints; the target's maintained tests still own
acceptance. [Invocation and exits](Code_And_Documentation_Policy.md#portable-project-review)
define the executable boundary.

## From observation to an owned rule

Requirement GOV-PORTABLE-002: qualify source scope and triage actual candidates
before adopting a shared rule as a target project's gate. Keep the original
report, exact source identities and the reason for each decision.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Source["Captured source"] -->|produces| Review["Review candidates"]
    Review -->|informs| Decision["Owner triage"]
    Decision -->|qualifies| Gate["Local gate"]
```

<details>
<summary>Legend: adoption decisions</summary>

- Arrows describe the review process.
- The owner classifies candidates and proves the proposed local rule with positive, negative and repaired cases.
- The CLI does not make adoption decisions or modify a consumer project.

</details>

| Boundary | Adoption decision | Required proof |
|---|---|---|
| Source admission | Inspect authored inputs without hiding legal package names | Inventory and generated/source-name controls |
| Java syntax | Use a compatible compiler without running target code | Valid, malformed and repaired source |
| Package size | Review responsibilities and exact type identities | Growth, substitution and stale-exception controls |
| Documentation style | Compare with the target's approved reader contract | Source triage and separate visual review |
| Application behavior | Retain the target's native acceptance owner | Existing application results, outside source review |

## Triage against the captured project

Classify each candidate as a proposed fix, accepted design, detector limitation
or deferred owner review. A source location alone cannot establish a defect;
inspect the statement or declaration that produced the finding.

### Check the unit before adopting a limit

Package findings expose their metric and source identities in evidence. A file
budget and a declaration budget answer different questions; compare the target's
actual rule before classifying a candidate.

| Field | Meaning | Review use |
|---|---|---|
| metric / value | TOP_LEVEL_DECLARATIONS and its count | Includes package-private top-level types |
| sourceFileCount | Distinct Java source paths | Compare with a target's file budget |
| declarations | Separate path and type fields | Verify identity without splitting display text |

Eight files may contain ten declarations. An exact reviewed exception may also
permit nine files; retain its named identities and growth/substitution controls.
Neither situation authorizes increasing this framework's own limits.

<details>
<summary>Record an auditable decision</summary>

| Evidence | Record |
|---|---|
| Producer | JAR digest, executing JDK and operating system |
| Observation | Report digest, rule, path, line and observed value |
| Source | Captured file digest; package candidates also retain all type identities |
| Decision | Classification, rationale, responsible owner and recheck |

Keep accepted-design decisions separate from detector defects. Changed source,
rule implementation or producer invalidates the earlier decision's applicability;
inspect a fresh report rather than suppressing candidates with a larger cap.
This is an owner review contract, not an automatic waiver engine.

Use the structured path and type fields for source binding. The human-readable
identity text is for display; a real filename may itself contain a hash sign.

</details>

Adoption requires exception controls, explicit source ownership and structured
diagnostics. Each reviewed rule retains reproducible signals, repair and recheck.

## Source and portability limits

Java is selected below a literal src path segment, including nonstandard layouts
within that boundary. Generated-name directories are pruned before src;
output-named packages and Markdown resources below src remain visible. Git
metadata is always excluded, and root lib/release/artifacts remain outside scope.

The CLI captures the root POM but does not calculate Maven's effective model or
resolve arbitrary source roots outside src. Check the target build before
adoption; such roots need an explicit scope decision and their own verification.
Unresolved dependencies are permitted during syntax-only parsing.

<details>
<summary>Syntax parser isolation</summary>

Both [type inspection](../../atf-governance/src/main/java/com/atf/governance/JavaTypeReferences.java)
and [portable Java review](../../atf-governance/src/main/java/com/atf/governance/review/ProjectJavaRules.java)
clear caller class, source and annotation-processor search paths. They parse
explicit inputs without inheriting the caller's dependency search.

The [JDK file-manager contract](https://docs.oracle.com/en/java/javase/21/docs/api/java.compiler/javax/tools/StandardJavaFileManager.html#setLocationFromPaths(javax.tools.JavaFileManager.Location,java.util.Collection))
defines these locations. Exact syntax outputs and owned negative controls
qualify a change; elapsed time is an observation, never a flaky test threshold.

</details>

<details>
<summary>Declared build facts and native qualification</summary>

| Reader | Uses | Proof boundary |
|---|---|---|
| Portable source CLI | Captured Java/Markdown and root POM bytes | No dependency or consumer build execution |
| Owned command evaluator | Declared module aliases, profiles, suites and source defaults | No effective Maven model resolution |
| Native qualification | Offline validate on controlled reactors | Only the named selection boundary is established |

Declared direct dependency edges use unique literal group/artifact coordinates.
A renamed artifact can belong to a different directory; a same-named external
group cannot supply a reactor test owner. An inventory cannot be reused for a
different reactor root. Version mediation, property-expanded coordinates and
profile-added dependencies require separate effective-model qualification.

Keep original native logs and source identities alongside positive, negative
and repaired controls. A metadata check is not execution of its documented test
command or acceptance of an application.

</details>

## Compiler and runtime boundary

The portable CLI targets Java 21 class files and requires a full JDK 21. Application modules retain their Java 11 target. The
executing compiler determines accepted Java syntax; class-file compatibility
does not make newer consumer syntax valid on an older compiler.

| Input boundary | Expected interpretation | Proof limit |
|---|---|---|
| Compatible Java syntax | Inspect the captured source and retain explicit candidates | Parsing does not resolve dependencies or execute consumer code |
| Syntax newer than the executing compiler | Return INCOMPLETE with the observed PORT-SYNTAX failure | Choose a compatible JDK; do not report an empty successful inspection |
| Repaired compatible source | Use a fresh output and inspect again | Retain the original refusal and source identity |

Native cross-JDK qualification must preserve source digests, producer identity,
compiler/runtime versions and original exits. Exercise valid, incompatible and
repaired inputs, including UTF-8 path data through the config entry point.
This qualifies the named CLI boundary on the executing OS; it does not qualify
the whole reactor, other operating systems or a consumer application.

The emitted statuses distinguish completed review from incomplete inspection.
A candidate count is neither a defect count nor a project ranking. Another
JDK distribution on the same OS narrows one risk; another OS and a different
Java language level need independent qualification.

Use the [feedback owner](../feedback/Module_Architecture.md#m-014) for remaining
adoption work and the [module guide](../../atf-governance/README.md) for rule ownership.
