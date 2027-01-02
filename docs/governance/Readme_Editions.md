# English and Romanian documentation editions

The following contract is for edition maintainers. Project readers can start
with the [ATF_AI overview](../../README.md); reviews and evidence belong to
[artifacts](../quality/Review_Evidence.md).

## Ownership and scope

The main branch owns the English framework and documentation. The main_RO branch
provides a complete Romanian edition at the same project paths. This includes
all maintained Markdown, not only README.md, and the essential Living HTML
projection. Generated historical reports keep their captured language and source.

| Content | main | main_RO |
|---|---|---|
| Maintained Markdown prose, headings, tables and diagram labels | English | Complete Romanian translation with the same meaning and hierarchy |
| Paths, link destinations and incoming English anchors | Canonical | Preserved; translated headings add English anchor aliases |
| Executable code, commands, coordinates, identifiers and source comments | English canonical examples | Identical examples |
| Inline code and numeric facts in corresponding table rows | Canonical literals and quantities | Same values, order and row association |
| Mermaid topology and rendering directives | Canonical | Same nodes, edges and geometry; explanatory labels translated |
| Living HTML | English source-bound projection | Romanian source-bound projection with the same dedicated CSS and owner routes |
| Runtime, tests, POMs, configuration, knowledge records and tools | Canonical | Identical source |
| config/atf-native-test-matrix.json | English matrix labels | Romanian labels with the same native selections |
| docs/governance/readme-edition.properties | language=en | language=ro |
| docs/governance/translation-review.xml | Shared EN/RO review declaration | Identical declaration with both document digests |

The historical property filename remains compatible; its language applies to the
whole maintained documentation edition. The policy accepts exactly one language
key with value en or ro. Duplicate settings, extra keys, malformed escapes and
unsupported languages fail closed.

The English source/comment requirement applies in both branches. Translation is
an exception for documentation prose and explanatory diagram labels; it does not
permit Romanian Java messages, code comments or executable examples.

## Synchronization and review

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Freeze["English checkpoint"] -->|translates| Translate["Translate complete pairs"]
    Translate -->|reviews| Review["Meaning and rendering"]
    Review -->|verifies| Check["Paired checks"]
    Check -->|retains evidence| Audit["Audit saved reports"]
    Audit -->|records| Verdict["Verdict and receipt hash"]
    Audit -->|VERIFIED| Publish["Synchronize branches"]
    Check -. drift .-> Translate
```

<details>
<summary><strong>Legend: relationships and proof boundary</strong></summary>

- Solid arrows show delivery order; the dashed arrow returns observed drift to its owner.
- Checks follow full-text review. The audit rereads the reports and binds a passing verdict to the receipt hash.
- Publishing follows the validated source state and does not establish semantic quality by itself.

</details>

1. Use separate main and main_RO checkouts below the caller-selected work root.
   Preserve concurrent changes and the local archive reference.
2. Reconcile code/configuration and translate every maintained document completely.
   Preserve examples, facts, links, table shape and diagram topology.
3. Add explicit English heading aliases so incoming links remain valid. Regenerate
   Living HTML from the Romanian Markdown, including its own source digest.
4. Review each complete pair using the workflow below. Bind the shared declaration
   to both normalized document hashes after the review.
5. Validate disposable snapshots with an explicit peer. Record source commits,
   selection, actual outcomes and external evidence before synchronizing.

<a id="paired-edition-qualification"></a>
## Qualify both editions

Use current local tracking refs or pass two commit IDs for release qualification.
The runner pins both commits and their Git bases before it prepares either reactor.

<details>
<summary><strong>Run paired edition qualification</strong></summary>

```powershell
node tools/testing/run.mjs qualify-editions origin/main origin/main_RO
```

</details>

The temporary checkout for each edition receives the other edition as its explicit peer. After reactor preparation,
one unfiltered TestNG suite runs per commit. The runner requires all declared classes and matches each Surefire testcase by class, name and invocation count. Every case must pass.

The qualification directory retains `qualification.json`, Maven logs and the original TestNG and Surefire XML.

Set `ATF_WORK_ROOT` to an external scratch directory if needed. For `--offline`, use an existing dedicated cache via `ATF_MAVEN_REPO`.

Shared rules handle document structure and native report parsing. ATF_AI owns
reactor preparation, suite selection and the paired evidence verdict.

<a id="audit-downloaded-evidence"></a>

## Check a downloaded audit

On the [edition workflow](https://github.com/crististefanita/ATF_AI/actions/workflows/atf-documentation-editions.yml) run page, download `atf-ai-editions-*` from **Artifacts**. Open `pair.txt` for the two revisions and `audit.json` for the audit outcome.

| Outcome | What to do |
|---|---|
| `VERIFIED` | Recheck the extracted directory that contains `qualification.json`. Compare it with the saved audit using the command below. |
| `REJECTED` | Read the diagnostic and expected commits in `audit.json`. Follow the recovery steps below. |
| `audit.json` is absent | Open `qualification.json` for the edition, outcome and diagnostic. |

If an XML file is missing, restore the named file from the original archive for that qualification. Rerun the audit with those exact commits. For other failures, consult the job log and original XML.

The test [`edition audit verifies the pinned pair and refuses changed or substituted original evidence`](../../tools/testing/run.test.mjs) verifies the original bundle and rejects a changed Surefire XML with `Unregistered or changed file`.

For `INCOMPLETE`, read `prepare.log` or `governance.log`. The archive keeps the original TestNG and Surefire XML available from the run, including an unreadable report. If the qualification receipt is absent, open the qualification step in the job log.

<a id="read-edition-receipt"></a>

### Read one edition entry

For the direct lookup in `qualification.json`, set `$bundle` to the extracted qualification directory. Set `$branch` to `main` for EN or `main_RO` for RO.

~~~powershell
node tools/testing/run.mjs read-edition-receipt "$bundle" "$branch"
~~~

The command returns the entry recorded for that branch and the receipt status. Use the full audit below to verify the revisions and the original files.


<details>
<summary><strong>Recheck the qualification and compare the saved verdict</strong></summary>

Use the exact commit IDs from `pair.txt`. Set `$bundle` to the directory that holds `qualification.json` and `$audit` to the downloaded `audit.json` when its status is `VERIFIED`.

~~~powershell
node tools/testing/run.mjs verify-editions "$bundle" "$enCommit" "$roCommit" "$audit"
~~~

The audit checks commits, peers, hashes and Surefire cases. Omit the fourth argument to generate a fresh verdict linked to the exact `qualification.json` bytes.

To exercise a controlled refusal, select `reject_audit_fixture` under **Run workflow**. Actions alters a copy of one Romanian XML. The rejection diagnostic refers to that copy. The download still contains the original qualification bundle.

To exercise a failure before audit, select `fail_qualification_fixture` under **Run workflow**. The qualification uses an empty Maven cache in offline mode. The expected failed run retains the incomplete receipt and preparation logs for both editions.

</details>

<a id="paired-edition-preflight"></a>

## Check an EN/RO edit early

From an isolated reactor, set `ATF_DOCS_PEER_ROOT` to the other edition’s checkout. Run the two governance classes for reviewed digests, links, diagrams, anchors and structural parity. Use [full qualification](#paired-edition-qualification) for the published pair.

<details>
<summary><strong>Run the focused peer checks</strong></summary>

~~~powershell
$peerRoot = (Resolve-Path -LiteralPath $env:ATF_DOCS_PEER_ROOT -ErrorAction Stop).Path
mvn -B -ntp -pl atf-governance -am "-Dtest=DocumentationEditionGovernanceTest,DocumentationRootGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.docs.peer.root=$peerRoot" test
~~~

</details>

## Existing executable checks

The explicit documentation-test owners protect links, structure, examples,
defaults, commands, anchors, topology and technical facts for every maintained
Markdown. The root README, bilingual editions, Living principles, Markdown
structure, feedback and publication checks are separate TestNG classes listed
in the local and aggregate suites. `DocumentationGovernanceTest` checks that
diagnostic owners and their recheck selections remain executable.
The Living pair additionally checks language, section order, source digest and
principle rows. Non-document source must remain identical between editions.

From a disposable reactor root, select an existing peer snapshot:

<details>
<summary><strong>Check the complete paired documentation editions</strong></summary>

```powershell
$peerRoot = (Resolve-Path -LiteralPath $env:ATF_DOCS_PEER_ROOT -ErrorAction Stop).Path
mvn -B -ntp -pl atf-governance -am "-Dtest=DocumentationGovernanceTest,DocumentationRootGovernanceTest,DocumentationEditionGovernanceTest,LivingPrinciplesGovernanceTest,DocumentationStructureGovernanceTest,FeedbackGovernanceTest,DocumentationPublicationGovernanceTest,DocumentationReadabilityRulesTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.docs.peer.root=$peerRoot" test
```

</details>

ATF_DOCS_PEER_ROOT and atf.docs.peer.root are verification inputs, not runtime
options. They may point to any existing location. Cross-edition identity is
claimed only after the explicit pair selection succeeds.

| Guard | Supported observation | Limit |
|---|---|---|
| DOC-EDITION-LANGUAGE | A declared Romanian document with meaningful prose lacks a known Romanian marker | A vocabulary signal cannot prove the language of every sentence |
| DOC-EDITION-UNTRANSLATED | A meaningful visible English block remains unchanged in the paired translation | Reworded English or a reversed meaning needs semantic review |
| DOC-EDITION-PARITY / FACTS / ANCHOR | Structure, commands, literals, numeric table facts, topology or routes drift | Technical equality does not establish faithful prose |
| DOC-TRANSLATION-REVIEW | A maintained document has no complete declared review entry | A declaration records reviewer accountability, not an automatic language verdict |
| DOC-TRANSLATION-STALE | The reviewed local document hash differs from current normalized content | Any edited document requires renewed review |

Equivalent code-span delimiters, plain-paragraph reflow and LF/CRLF remain valid.
Structural link inspection currently requires single-line link labels and
canonical link placement in wrapped list items; it is a bounded source contract,
not a complete Markdown parser.

The unchanged-block comparison excludes literal fences, inline code and link
URLs; headings, list items and table rows are separate prose units. It rejects
matching units with at least 12 letter words. Local language detection uses the
same threshold and known-marker vocabulary, with its finite limits stated above.

## Comparison calibration and proof

| Observation | Contract retained | Repair |
|---|---|---|
| Translated Mermaid labels | Node IDs, shapes, directed edges and rendering directives | Translate display text within the supported square or decision node |
| Custom anchor beside a heading | Independent heading numbering and the explicit target | Preserve the target; retain genuine duplicate-heading suffixes |
| Structural drift | First differing contract item and EN/RO values | Reconcile the matching section, disclosure or route |
| Missing alias | Exact missing English targets | Add each alias at its corresponding translated section |

GitHub's [custom-anchor contract](https://docs.github.com/en/get-started/writing-on-github/getting-started-with-writing-and-formatting-on-github/basic-writing-and-formatting-syntax#custom-anchors)
keeps custom targets outside automatic heading numbering. Regression fixtures
cover a same-named target, repeated headings and suffix collisions.

Mermaid normalization changes explanatory labels only; commands, literals and
topology remain strict. Each real mutation must fail and its restoration must pass.

Qualification records both frozen commits, the selection, exit code and original
XML. Confirm that `atf.docs.peer.root` reaches the native test JVM and resolves
to the selected peer snapshot.

A property visible only in a launcher, or an absent native peer property, limits
the receipt to local checks. Preserve old outcomes at that scope; use fresh
paired evidence for complete acceptance.

<a id="whole-document-review"></a>
## Whole-document review

Use retrieval to supply context, then read the complete canonical document and
its complete Romanian counterpart. Retrieved excerpts never substitute for the
full pair. The maintained Atlas retrieval is deterministic lexical retrieval;
it supplies no translation service or semantic language guarantee.

<details>
<summary><strong>Retrieve policy context for a bilingual documentation review</strong></summary>

```powershell
node tools/atlas/publication/atlas-report.mjs retrieve --query "English documentation governance evidence complete source review"
```

</details>

Retain that receipt outside source, together with the current edition contract,
code/documentation policy and the complete selected EN/RO files. The source files
are the evidence; the receipt explains the requirements consulted.

- Read every section, paragraph, list item, table row, disclosure and diagram
  legend. Check purpose, actor, conditions, negations, ordering and proof limits.
- Preserve literal examples and technical status/ID tokens. Translate explanatory
  text completely; a Romanian heading over an English body is insufficient.
- Inspect the actual source/POM behind factual claims. Render changed diagrams
  and Living HTML; automated structure does not certify appearance.
- Repair discrepancies before marking the pair reviewed. Bind both normalized
  SHA-256 values in translation-review.xml and retain detailed review evidence
  outside source. Do not refresh hashes for unread or partially reviewed files.

The shared declaration enumerates every maintained Markdown and the Living HTML.
Its required dimensions are language, meaning, conditions, facts, links, diagrams
and disclosures. Missing, duplicate, foreign, partial or stale entries fail.
The declared reviewer remains responsible for semantic quality that deterministic
checks cannot establish. A passing pair check has exactly those stated limits.
