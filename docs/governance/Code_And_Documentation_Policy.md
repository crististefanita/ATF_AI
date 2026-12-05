<a id="code-and-documentation-policy"></a>
# Politica de cod și documentație

<a id="at-a-glance"></a>
## Pe scurt

Folosește ghidurile pentru a găsi regula aplicabilă și verificarea care o susține.

| Sarcină | Punct de intrare |
|---|---|
| Decide ce trebuie dovedit | Urmează fluxul de mai jos. Stabilește responsabilul, rezultatul observat și limitele schimbării. |
| Schimbi cod, o suită sau un modul | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md) |
| Scrii un ghid sau actualizezi strategia | [Contracte de documentație](guides/Documentation_Contracts.md) |
| Verifici domeniul, randarea sau o constatare | [Verificarea documentației](guides/Documentation_Verification.md) și [diagnostice](guides/Failure_Diagnostics.md) |
| Califici ambele ediții sau închizi o constatare | [Verificare în pereche](Readme_Editions.md#paired-edition-qualification) și [evaluarea feedback-ului](#feedback-assessment) |

<a id="ownership-and-change-scope"></a>
## Responsabilitate și domeniul schimbării

- Bibliotecile dețin codul reutilizabil și testele lui. [Harta modulelor](../architecture/Architecture.md) arată granițele.
- Helper-ele și fixture-urile produsului aparțin atf-tests. Regulile de sursă, dependențe și documentație aparțin atf-governance.
- Păstrează zonele de documentație fără fișiere de build, provideri Java și rapoarte generate. Lasă în afara acestei activități fațadele istorice de skill-uri, infrastructura de teste generate și validatoarele Java MCP/Atlas.

<a id="review-a-change-at-its-owner"></a>
<a id="owned-change-flow"></a>
## Revizuiește o schimbare la responsabilul său

Revizuiește schimbarea la sursă. Alege selecția minimă care poate observa
comportamentul afectat. Evaluează apoi dacă dovada permite actualizarea
ghidului de referință sau dacă punctul rămâne deschis.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Owner["Responsabil"] -->|alege| Proof["Verificare"]
    Proof -->|produce| Review{"Dovadă suficientă?"}
    Review -->|da| Contract["Ghid de referință"]
    Review -->|nu| Gap["Punct deschis"]
    Gap -->|revine la| Owner
```

<details>
<summary><strong>Legendă — decizii și feedback</strong></summary>

- Săgețile urmăresc decizia responsabilului după o verificare țintită.
- Dovada suficientă actualizează ghidul responsabil. O lacună deschisă revine la responsabil prin feedback.

</details>

<details>
<summary><strong>Referințe — sursă, verificare și feedback</strong></summary>

- [Limitele modulelor](../architecture/Architecture.md)
- [Strategia de testare](../testing/Testing.md)
- [Feedback activ](../feedback/README.md)

</details>

Verifică contractul afectat înainte de a interpreta o rulare anterioară sau un TODO.

- [ ] Identifică responsabilul și contractul public.
- [ ] Folosește un rezultat așteptat independent și un caz negativ plauzibil.
- [ ] Limitează operațiile externe și restabilește starea după oricare rezultat.
- [ ] Păstrează regresiile accesibile. Consemnează responsabilul și limita dovezii pentru orice excludere deliberată.
- [ ] Compară coordonatele, configurația, comenzile și săgețile cu sursa live.
- [ ] Păstrează dovada originală și domeniul ei. Închide feedback-ul pe criterii demonstrate.

Acestea sunt întrebări de revizuire. Responsabilii executabili de mai jos impun
regulile suportate; un control de sursă verde nu stabilește fiecare punct din listă.

<a id="english-source-and-comments"></a>
## Sursă și comentarii în engleză

Cerința ENG-001: `authored identifiers, comments/Javadoc and framework/test messages MUST be written in English.`

Vezi [revizuirea sursei și excepțiile pentru date](guides/Source_And_Test_Contracts.md#english-source-and-comments).

<a id="portable-project-review"></a>
## Revizia portabilă a proiectului

Cerința GOV-PORTABLE-001: aplicați regulile comune pe un proiect Maven selectat
explicit, fără a importa structura modulelor acestui framework și fără a executa
codul proiectului inspectat. Revizia completează poarta locală și uneltele native.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Input["Proiect"] -->|fixează| Snapshot["Captură"]
    Snapshot -->|verifică| Rules["Reguli"]
    Rules -->|explică| Review["Constatări"]
```

<details>
<summary><strong>Legendă — limita reviziei surselor</strong></summary>

- Săgețile urmăresc capturarea, inspectarea și revizuirea sursei UTF-8 fixate.
- Constatările au indicații de remediere pentru responsabil. Execuția nativă și randarea furnizează dovezi proprii.

</details>

<details>
<summary><strong>Referințe — scop și execuție</strong></summary>

- [Execuția reviziei portabile](guides/Portable_Review_Adoption.md#portable-review-execution)
- [Modulul de guvernanță](../../atf-governance/README.md)
- [Analiza statică](../quality/Static_Analysis.md)

</details>

| Punct de intrare | Perimetru | Rezultat |
|---|---|---|
| ProjectGovernance | AST Java, indicii în comentarii și prezentare Markdown comună | Candidați pentru revizia sursei |
| Poarta Maven locală | Arhitectură locală, cataloage, ediții și contracte de componentă | Verdicte native de test |
| QualityAudit | Checkout local înghețat și analizatoare native selectate | Dovezi originale ale producătorilor |

Folosește [ghidul de execuție portabilă](guides/Portable_Review_Adoption.md#portable-review-execution) pentru intrări, comenzi, coduri de ieșire și dovezi.

- Folosește pragul de opt tipuri pentru a examina coeziunea pachetelor și substituțiile. Parsarea folosește JDK-ul curent, fără rezolvare de simboluri sau procesarea adnotărilor.
- Folosește verificări native pentru analizoare, linkuri, tehnologiile selectate, sensul traducerii și geometria randată.
- Adoptă reguli partajate doar când o [revizie](guides/Portable_Review_Adoption.md) a proiectului țintă stabilește invariantul și domeniul său.

<a id="feedback-assessment"></a>
<a id="feedback-lifecycle-and-assessment"></a>
## Ciclul feedback-ului și evaluarea

Cerința DOC-FEEDBACK-HYGIENE-001: feedback-ul activ conține lacune deschise,
responsabili, prioritate, calitate și criterii observabile de închidere. Promovați
regulile stabile la responsabil înainte de retragerea narațiunilor încheiate;
păstrați legăturile și dovezile originale în Git sau dosarul extern. Nu repetați
note și jurnale de execuție în secțiunea activă sau pagina de feedback a modulelor.

Evidențierea Markdown și elementele HTML nu schimbă un status declarat de încheiere.
Exemplele în blocuri de cod, codul inline și comentariile HTML nu declară statusuri.
[Controalele feedback-ului](../../atf-governance/src/test/java/com/atf/governance/documentation/FeedbackGovernanceTest.java)
resping încheierile formatate și acceptă exemplele literale și reparările acționabile.

| Măsură | Calcul | Intrări |
|---|---|---|
| Prioritate | round(0.50 × impact + 0.30 × expunere + 0.20 × urgență) | Efect, risc și timp |
| Calitate | round(0.40 × corectitudine + 0.30 × verificare + 0.30 × claritate) | Corectitudine, dovezi și lizibilitate |

Evaluează fiecare axă de la 1 la 100. Rotunjește jumătățile în sus. Păstrează intrările și observațiile cu dovezile și scorurile originale cu reviziile istorice.

<a id="find-a-specific-rule"></a>
## Găsește o regulă anume

Urmează linkurile pentru regula completă și verificarea ei.

| Regulă | Ghid responsabil |
|---|---|
| <a id="existing-test-quality"></a>Calitatea testelor existente | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#existing-test-quality) |
| <a id="executable-code-contracts"></a>Contracte de cod executabile | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#executable-code-contracts) |
| <a id="explicit-imports-and-visible-dependencies"></a>Importuri explicite și dependențe vizibile | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#explicit-imports-and-visible-dependencies) |
| <a id="visibility-and-execution"></a>Vizibilitate și execuție | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#visibility-and-execution) |
| <a id="reporting-scope"></a>Domeniul raportării | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#reporting-scope) |
| <a id="maintainability-and-exceptions"></a>Mentenabilitate și excepții | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#maintainability-and-exceptions) |
| <a id="documentation-and-evidence"></a>Documentație și dovezi | [Contracte de documentație](guides/Documentation_Contracts.md#documentation-and-evidence) |
| <a id="reader-orientation-and-diagrams"></a>Orientarea cititorului și diagrame | [Contracte de documentație](guides/Documentation_Contracts.md#reader-orientation-and-diagrams) |
| <a id="apply-the-documentation-review-in-practice"></a>Aplică revizuirea documentației în practică | [Contracte de documentație](guides/Documentation_Contracts.md#apply-the-documentation-review-in-practice) |
| <a id="portable-paths-and-executable-facts"></a>Căi portabile și date executabile | [Contracte de documentație](guides/Documentation_Contracts.md#portable-paths-and-executable-facts) |
| <a id="contracts-gaps-and-execution-evidence"></a>Contracte, lacune și dovezi de execuție | [Contracte de documentație](guides/Documentation_Contracts.md#contracts-gaps-and-execution-evidence) |
| <a id="selective-adoption-from-the-archive-and-j0"></a><a id="adopting-reviewed-rules"></a>Adoptarea regulilor revizuite | [Verificarea documentației](guides/Documentation_Verification.md#selective-adoption-from-the-archive-and-j0) |
| <a id="reader-oriented-guides"></a>Ghiduri orientate către cititor | [Contracte de documentație](guides/Documentation_Contracts.md#reader-oriented-guides) |
| <a id="compare-the-three-test-paths"></a>Compară cele trei direcții de testare | [Contracte de documentație](guides/Documentation_Contracts.md#compare-the-three-test-paths) |
| <a id="readability-checks-and-their-limits"></a>Verificările de lizibilitate și limitele lor | [Contracte de documentație](guides/Documentation_Contracts.md#readability-checks-and-their-limits) |
| <a id="execution-recipes-and-retained-scope"></a>Rețetele de execuție și domeniul păstrat | [Contracte de documentație](guides/Documentation_Contracts.md#execution-recipes-and-retained-scope) |
| <a id="inventory-and-reader-boundaries"></a>Limitele inventarului și ale cititorului | [Contracte de documentație](guides/Documentation_Contracts.md#inventory-and-reader-boundaries) |
| <a id="verification-source-ownership"></a>Responsabilitatea surselor de verificare | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#verification-source-ownership) |
| <a id="artifact-versions-and-consumer-isolation"></a>Versiunile artefactelor și izolarea consumatorilor | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#artifact-versions-and-consumer-isolation) |
| <a id="application-sources-and-verification-packages"></a>Sursele aplicației și pachetele de verificare | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#application-sources-and-verification-packages) |
| <a id="module-technology-and-boundary-guides"></a>Tehnologiile și granițele din ghidurile modulelor | [Verificarea documentației](guides/Documentation_Verification.md#module-technology-and-boundary-guides) |
| <a id="module-diagram-rendering"></a><a id="module-diagrams-and-rendering-review"></a>Diagramele modulelor și verificarea randării | [Verificarea documentației](guides/Documentation_Verification.md#module-diagram-rendering) |
| <a id="verification-package-disclosures"></a><a id="collapsed-verification-package-details"></a>Detalii colapsate despre pachetele de verificare | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#verification-package-disclosures) |
| <a id="application-validation"></a>Validarea aplicației | [Contracte pentru sursă și teste](guides/Source_And_Test_Contracts.md#application-validation) |
| <a id="document-roles"></a>Rolurile documentelor | [Contracte de documentație](guides/Documentation_Contracts.md#document-roles) |
| <a id="documentation-rule-owners"></a>Responsabilitățile regulilor de documentație | [Verificarea documentației](guides/Documentation_Verification.md#documentation-rule-owners) |
| <a id="root-project-story"></a>Povestea proiectului în README-ul principal | [Contracte de documentație](guides/Documentation_Contracts.md#root-project-story) |
| <a id="directory-file-budget"></a>Bugetul fișierelor pe director | [Verificarea documentației](guides/Documentation_Verification.md#directory-file-budget) |
