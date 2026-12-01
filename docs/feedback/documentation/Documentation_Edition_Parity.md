# Documentation edition parity and repair criteria

This backlog separates reproduced translation drift from comparator calibration.
The owner is documentation governance; runtime behavior, product journeys and
previously verified rendering features retain their existing scope.

Captured pair: English `bc61f45895179229971aa4d55c2e7088688a92e6` and Romanian
`0a0766611c6526dc96dbed77373365dbf4fce2eb`. The explicit peer/readability selection
ran 34 cases: 33 passed and one failed with 15 grouped findings. The rendering
component passed 49 cases. A grouped finding can contain several missing anchors;
neither count proves how many implementation defects remain.

External evidence: `${ATF_WORK_ROOT}/readme_parity_refine_20261129`, especially
`tests-ai-current.log`, `ai-current-parity-diagnostic.txt`, `reference-current.json`
and `final-audit.json`. Earlier default-reactor results belong to the earlier pair;
that run stopped at governance before the application test module executed.

<a id="d-040"></a>
## D-040: Reconcile the actual edition differences

Status: VERIFIED. Owner: the affected document owners and the
[edition policy](../../governance/Readme_Editions.md).
Priority 87 (impact 90 / exposure 88 / urgency 80).
Baseline quality 78 (correctness 80 / verification 76 / clarity 78).

Observed differences survive independently of the suspected anchor-collision
signals. Compare the complete files; the diagnostic prints only the first
structural mismatch, not an exhaustive repair list.

| Owner | Observed gap | Required repair |
|---|---|---|
| [Core](../../../atf-core/README.md) and [Reporting](../../../atf-reporting/README.md) | Heading, table or disclosure structure differs between the editions | Reconcile the same information, hierarchy, disclosure boundary and owner links against the English source |
| [Testing](../../Testing.md) | The Romanian local-baseline paragraph omits the governance-suite route retained in English | Preserve both default-suite owner links and their distinct proof scopes |
| [Living HTML](../../Living_Architecture_UI_API_doc_v1_0.html) | The final English route selects `../atf-governance/README.md`; Romanian selects `../atf-tests/README.md` | Restore the same intended owner route; the inline CSS is already identical |
| [Translation review history](Documentation_And_Translation_Review.md), [module history](../Module_Architecture.md) and [policy](../../governance/Code_And_Documentation_Policy.md) | Current English heading aliases are missing in Romanian | Preserve incoming English anchors alongside translated headings without rewriting historical outcomes |

Acceptance:

- Review conditions, negations, technical literals, commands and owner routes,
  as well as layout. Equal hashes alone do not establish faithful translation.
- Keep the unchanged runtime/source inventory and historical evidence identities.
- Exercise a real missing owner link, changed disclosure boundary and removed
  compatibility alias, then restore each and observe its finding disappear.
- Close this item after the real document differences are independently cleared.
  D-041 owns normalization signals; D-042 owns complete pair qualification.

Delivered quality 97 (correctness 98 / verification 97 / clarity 96).

Verified correction: Core observation guidance and Reporting evidence now precede
their private package disclosures in both editions. Verification/ownership aliases
select the matching section outside closed details. The Testing governance link
keeps its label on one line; both default-suite owner routes are visible. Living
HTML now selects the governance owner already named by its Markdown. Thirteen
real English aliases identify their corresponding translated history/policy
sections; no artificial module-boundary suffix was added.

Missing owner routes, changed disclosures and removed real aliases are rejected
and their restorations pass. Fresh source-bound rendering covers 28 module views
and four Living views; the essential dedicated styles remain unchanged.

<a id="d-041"></a>
## D-041: Calibrate Mermaid and anchor comparison

Status: VERIFIED. Owner:
[MarkdownDocumentationRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/MarkdownDocumentationRules.java),
especially `readmeContract` and `anchors`, with existing
[edition controls](../../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationEditionGovernanceTest.java) and
[root parity controls](../../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java).
Priority 86 (impact 88 / exposure 85 / urgency 80).
Baseline quality 80 (correctness 78 / verification 82 / clarity 82).

Two distinct signals need focused controls:

| Signal | Reproduction | Correct oracle |
|---|---|---|
| Translated decision labels | The API polling diagram retains `Match` and `Budget` nodes and edges, but translated text inside Mermaid decision braces remains literal in the compared contract | Accept translated display labels while preserving node identity, shape and directed edges |
| Explicit anchor and heading collision | Seven module findings demand `module-boundary-1` although both editions retain `module-boundary`; the English explicit anchor and equal heading enter the same suffix accounting | Establish actual IDs with the target Markdown renderer before changing collision behavior; preserve genuine duplicate-heading anchors |

Repair approach and controls:

- First retain the smallest positive fixtures for translated decision nodes and
  an explicit anchor paired with a translated heading. Bind the anchor expectation
  to observed rendered IDs; the suffix diagnosis is a source-based inference.
- Keep negatives for removed or redirected edges, changed node shape/identity,
  missing real aliases and genuine duplicate headings. Repair each fixture and
  verify acceptance again.
- Normalize explanatory text in the existing contract projection. Keep parsing
  regions and technical facts strict; do not erase whole Mermaid blocks or waive
  all anchor findings.
- Do not bulk-add speculative suffixed aliases to Romanian documents merely to
  silence the checker. The policy finding mixes a real missing alias with a
  collision signal and must be decomposed.
- Improve OOP clarity only around this proven seam: a small pure contract or
  anchor projection can separate text comparison from filesystem/review concerns.
  Avoid a parallel scanner, new dependencies or a class split based only on size.

Close after positive/negative fixtures and their repairs pass, then repeat the
real paired check. Remaining D-040 differences must stay visible.

Delivered quality 98 (correctness 99 / verification 99 / clarity 95).

Verified correction: custom targets no longer consume automatic heading counters.
The actual GitHub Core permalink and its documented naming contract calibrate
the fixture; genuine repeated and suffix-colliding headings still need their
real targets. The raw Markdown API response is retained with its missing-heading
ID limitation and is not used as that oracle.

Square/decision display labels can translate while IDs, shapes, directed edges,
layout directives, commands and literals stay strict. A rectangle changed into
a cylinder is rejected. Structural findings include the first EN/RO contract
item; anchor findings list the exact missing aliases, with owned repair hints.
The original 16 focused invocations fail on the old rules; the corrected selection
passes 16, and the tightened 18-case selection includes owner-route and cylinder
controls. Every mutation is restored and checked again.

<a id="d-042"></a>
## D-042: Keep qualification and feedback evidence current

Status: VERIFIED. Owner: [development checkpoints](../../Development.md), the
[active register](../README.md#active-todos) and
[translation review contract](../../governance/Readme_Editions.md).
Priority 83 (impact 86 / exposure 82 / urgency 75).
Baseline quality 76 (correctness 78 / verification 70 / clarity 78).

The captured register declared no active work while the explicitly paired gate
failed. A current text-review digest and successful rendering controls do not
replace complete edition qualification. Empty means no accepted item is recorded;
it is not a defect-free verdict.

- Keep D-040 and D-041 visible until their own criteria pass. Calibrate the scanner
  before interpreting its grouped count as a document-defect inventory.
- Use the existing explicit-peer gate before claiming cross-edition acceptance.
  Bind source commits, peer input, actual selection, exit code and native results
  in the external evidence; keep semantic review and automated acceptance distinct.
- Inspect the original command and peer inputs behind historical pair claims.
  Preserve their actual outcomes. If a selection lacked the explicit peer, narrow
  its qualification instead of relabelling it as a new failed or passing run.
- Retain D-039's verified capture-identity scope. This finding neither invalidates
  those component controls nor authorizes declaring current pair acceptance.
- Keep the active index short and route historical detail to its existing owner.
  After closure, promote reusable rules into policy and remove active rows;
  retain original failed receipts externally without duplicating logs or scores.

Close after both editions pass the documented complete peer selection and their
review metadata is current. No ignored failures, weakened rules or invented
retroactive results qualify as closure.

Delivered quality 97 (correctness 98 / verification 98 / clarity 95).

Verified correction: the complete documented pair selection plus architecture
and source-scanner guards passes 343 cases in each direction on frozen candidate
commits. Original native XML contains the actual peer input for both editions.
The tightened shape controls pass 18 cases; the final committed pair is checked
again with that stricter projection and current review metadata.

The historical audit keeps the earlier 340/112-case selections local-only when
the peer did not reach native XML. Earlier explicit-peer failures, Node controls
and rendering retain their original outcomes and scopes. No old bytes or verdicts
are rewritten. Reusable calibration and native-input proof belong to the
[edition contract](../../governance/Readme_Editions.md#comparison-calibration-and-proof).

## Reproduce and close

From an isolated reactor root, supply the other edition through
`ATF_DOCS_PEER_ROOT` and reproduce the current failure:

<details>
<summary>Reproduce the existing explicit-peer documentation check</summary>

```powershell
$peerRoot = (Resolve-Path -LiteralPath $env:ATF_DOCS_PEER_ROOT -ErrorAction Stop).Path
mvn -B -ntp -pl atf-governance -am '-Dtest=DocumentationRootGovernanceTest#maintainedDocumentationRespectsLinksDiagramsAndTheLanguagePolicy' '-Dsurefire.failIfNoSpecifiedTests=false' "-Datf.docs.peer.root=$peerRoot" test
```

</details>

Repair D-041 and D-040 in their owners, then run the complete
[paired documentation selection](../../governance/Readme_Editions.md#existing-executable-checks)
in both directions. Preserve the existing rendering component controls and review
changed visible layouts with the current source-bound rendering procedure. Only
then close D-042. This backlog requests maintenance of existing contracts, with
no new product flow or runtime feature.

Current evidence: `${ATF_WORK_ROOT}/reviews/edition-parity-20261129`.
The three criteria are verified within their declared scopes. Final commits,
native peer property, selections and original results are retained in the dossier;
technical equality does not automatically certify every translation nuance.
No E2E is added, no Atlas is regenerated and no emulator is used.
