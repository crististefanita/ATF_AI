<a id="atf-atlas"></a>
# Atlas ATF

<a id="overview"></a>
## Prezentare generală

Atlas este o zonă de documentație și guvernanță pentru înțelegerea comportamentului
reprezentat de testele existente. Începe cu [harta de acoperire](Coverage_Map.md),
apoi inspectează sursa, criteriul de verificare și suita menținută indicate înainte
de a afirma o acoperire.

Pentru alt proiect sau limbaj, folosește separat
[protocolul reutilizabil de analiză](intake/README.md) și șablonul său de dovezi.
Această hartă rămâne specifică framework-ului ATF; analiza generată aparține
rădăcinii de artefacte selectate.

Această zonă de documentație gestionează [contractul raportului complet](Report_Contract.md), [baza de cunoștințe](Knowledge_Base.md) și [CSS-ul dedicat](assets/atlas.css).

- Uneltele opționale de mentenanță verifică și publică analiza revizuită.
- Ele nu execută teste de produs și nu oferă servicii Java de execuție.
- HTML-ul generat aparține rădăcinii de artefacte selectate.
- Reactorul Maven rămâne format din cele șapte module descrise în [Arhitectură](../docs/architecture/Architecture.md).

<a id="ownership"></a>
## Responsabilități

Responsabilul documentației framework-ului menține harta; responsabilii sursei și
testelor fiecărei capabilități răspund în continuare pentru contract și acceptanță.
[indexul de guvernanță](../docs/governance/README.md) trimite documentele
menținute la responsabilii lor dedicați și explică înregistrarea în suite.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Atlas["Atlas"] -. urmărește .-> Tests["Teste framework"]
    Tests -. verifică .-> Runtime["Biblioteci ATF"]
    Providers["Adaptoare browser și raportare"] -->|depind de| Core["Core"]
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Săgețile continue sunt dependențe între biblioteci.
- Cele punctate reprezintă trasabilitatea documentației sau utilizarea în teste;
- Atlas nu introduce dependențe Maven.

</details>

<a id="traceability-contract"></a>
## Contract de trasabilitate

Pentru un flux de aplicație, identifică actorul, intenția, acțiunea vizibilă, obiectul
de afaceri și rezultatul observat. Pentru un contract de framework, folosește consumatorul,
cererea, operația, valoarea sau artefactul și rezultatul observat. Leagă implementarea și suportul
de verificările pozitive și negative relevante, suită și limita rămasă.

De exemplu,
[regresia existentă a executorului de cereri](../atf-api/src/test/java/com/api/contract/ApiCoreExecutionArchitectureContractTest.java)
descrie un răspuns limitat de frecvență, întârzierea înregistrată, o reîncercare și
răspunsul final observat, păstrat neschimbat. Explică acest contract și criteriul
său de verificare separat de o săgeată de dependență Core. Citirea testului nu
demonstrează o execuție nouă.

Contractul Atlas în engleză, arhivat la `main_mcp:docs/prompts/html_EN/atlas/business-test-atlas-reference.html`, fundamentează această abordare pornind de la sursă.

- Regulile sale vizuale dedicate, secțiunile pliabile, trasabilitatea comportamentului și limitele auditului sunt adaptate prin contractul curent.
- Punctele de intrare arhivate pentru execuție și notele automate rămân retrase.
- Modelul de citire leagă subiectul, responsabilul, contractul, sursa și apelantul.

<a id="complete-understanding-report"></a>
## Raport complet de înțelegere

Publicarea nouă folosește rendererul 5: un singur HTML offline de înțelegere
business pentru proiectul selectat. Scopul, valoarea, capabilitățile,
comportamentele și limitele sunt explicate înaintea detaliilor de implementare.

- Secțiunile 01–06 au numere stabile, oglindite în navigare; subtitlurile urmează ierarhia 03.01 și 03.01.01.
- Proiecția business este legată de afirmații, responsabili și cazuri pozitive/negative existente; necunoscutele rămân vizibile.
- Comenzile, căile de sursă, amprentele, JSON-ul brut și dovezile de execuție rămân în atlas-audit.json, lângă analiză și în afara delivery/.
- HTML-ul nu conține pachet tehnic ascuns. Poate fi citit singur; verificarea completă cere auditul adiacent original.
- Stilul canonic este încorporat, diagramele au legende, iar tabelele păstrează textul complet și lizibil.

[Contractul cititorului](Report_Contract.md#reader-and-audit-responsibilities)
definește separarea publicurilor și ciclul regăsire–redactare–audit–randare.
Controalele componente refuză detaliile tehnice în textul cititorului, cazurile
omise și numerotarea modificată. Revizorul verifică în continuare sensul.

Cititorii istorici 1–4 și dovezile lor rămân imuabile, conform contractului capturat.

<a id="review-breadth-and-quality-axes"></a>
## Aria revizuirii și axele de calitate

Capturile noi declară aria revizuirii PROJECT sau SELECTED, unitățile reale de analiză cu responsabilitate asupra surselor și șapte perspective de lectură susținute de dovezi: scop, structură, comportament, date, configurație, eșec și verificare.

- REVIEWED, PARTIAL, UNKNOWN și NOT_APPLICABLE fac vizibilă lectura rămasă.
- Un fișier capturat pentru identitate nu este automat revizuit.
- Arhitectura declarată, componentele responsabile ale unităților și fluxurile existente se referă reciproc.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Inventory["Sursă și scop"] -->|delimitează| Facets["Șapte fațete"]
    Facets -->|explică| Behavior["Comportament și oracol"]
    Behavior -->|leagă| Cases["Subiecte de test păstrate"]
    Cases -->|publică| Reader["Un HTML complet"]
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Săgețile descriu revizuirea și asamblarea dovezilor.
- Sunt separate de diagrama dependențelor de execuție de mai sus.
- Un proiect simplu nu necesită module sau teste inventate.
- Comportamentul verificat din surse păstrează acel statut; un comportament sau criteriu executat necesită identitatea exactă a cazului păstrat, sursa responsabilă citată și rezultatul său.

</details>

Evaluările opționale 1–100 declară responsabilul revizuirii, aria, justificarea, limitele, afirmațiile sursă și dovezile păstrate.

- Calitatea proiectului și calitatea Atlas au grupuri și axe ponderate separate.
- Criteriile și câmpurile verificabile aparțin [contractului raportului](Report_Contract.md); observațiile curente și dovezile de închidere aparțin [feedback-ului despre profunzime](../docs/quality/Review_Evidence.md#retained-snapshots).
- Nicio verificare automată și niciun inventar al surselor nu stabilesc înțelegerea semantică completă sau o notă automată de calitate.

<a id="behavior-cases-and-negative-scope"></a>
## Cazuri de comportament și limitele analizei negative

Capturile noi renderVersion 5 explică situațiile pozitive și negative existente, cu precondiții, declanșatori, observații așteptate și fragmentele exacte ale criteriilor din surse.

- Fiecare flux declară intrarea, ID-uri stabile ale săgeților, parcursuri continue și aria revizuirii negative.
- Fiecare rezultat are un caz martor; toate nodurile sunt accesibile de la intrare și pot ajunge la un rezultat.
- Buclele finite susținute rămân valide.
- Comportamentul negativ lipsă sau nerevizuit rămâne explicit, fără teste inventate sau sens dedus din numele cazului.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Entry["Intrare și declanșator"] -->|poate produce| Positive["Observație pozitivă"]
    Entry -->|poate produce| Negative["Respingere"]
    Positive -->|verificată de| Oracle["Oracol existent"]
    Negative -->|verificată de| Oracle
    Oracle -->|identifică| Case["Caz și traseu demonstrat"]
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Săgețile arată întrebările despre dovezi la redactare, nu ramuri de execuție inventate.
- [Contractul cazurilor](Report_Contract.md#behavior-cases-and-negative-observations) deține câmpurile.
- Invariantele grafului, mutațiile metamorfice și verificările de componentă ale publicării îmbunătățesc coerența declarată.
- Revizuirea umană verifică în continuare sensul sursei.
- Constatările aparțin [feedback-ului despre comportament](../docs/quality/Review_Evidence.md#retained-snapshots).

</details>

<a id="verification"></a>
## Verificare

Rulează dintr-o copie izolată a reactorului, conform ghidului [Dezvoltare](../docs/testing/execution/Development.md):

<details>
<summary><strong>Rulează comenzile: Verificare</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am "-Dtest=FrameworkArchitectureGovernanceTest,DocumentationGovernanceTest,DocumentationRootGovernanceTest,DocumentationEditionGovernanceTest,LivingPrinciplesGovernanceTest,DocumentationStructureGovernanceTest,FeedbackGovernanceTest,DocumentationPublicationGovernanceTest,DocumentationReadabilityRulesTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

Rulează verificările opționale de mentenanță Atlas din rădăcina reactorului:

```powershell
node --test tools/verify-atlas.test.mjs tools/atlas/publication/atlas-report.test.mjs tools/atlas/reader/atlas-presentation.test.mjs tools/atlas/analysis/atlas-knowledge.test.mjs tools/atlas/publication/atlas-bundle.test.mjs tools/atlas/publication/atlas-execution.test.mjs tools/atlas/analysis/atlas-understanding.test.mjs tools/atlas/analysis/atlas-behavior.test.mjs
```

Această selecție verifică documentația și arhitectura declarată; nu execută
scenariile de afaceri ale aplicației. Comenzile menținute pentru comportament
și pregătirea browserelor aparțin ghidului [Testare](../docs/testing/Testing.md).

- [Acoperire și limitele dovezilor](Coverage_Map.md)
- [Contractul raportului complet și al eșecurilor constructive](Report_Contract.md)
- [Cunoștințe citate și recuperare](Knowledge_Base.md)
- [Politica pentru cod și documentație](../docs/governance/Code_And_Documentation_Policy.md)
- [Feedback activ și dovezi istorice](../docs/feedback/README.md)

Păstrează notele, numărătorile datate și dovezile de livrare în afara acestei hărți.
Folosește feedback-ul și dovezile externe de validare pentru aceste observații. O verificare
a aplicației absentă sau neexecutată rămâne o limită explicită.

Acceptanța desktop nativă verifică perechile de etichete, suprapunerile dintre
etichete și noduri, săgețile prin noduri fără legătură și decuparea textului,
folosind limitele randate reale. Observă fiecare graf declarat la ambele lățimi
înregistrate și păstrează controalele cu suprapunere, corectate și cu limite
care doar se ating. Raportează lipsa dovezii `edgeLabelPairOverlaps` ca
NOT_ASSESSED și rerulează verificarea de componentă a documentului înainte de publicare.

Harta business principală este deschisă de la început, cu obiecte reale și dovezi locale pe nod. Subdiagramele, legendele și justificările notelor rămân colapsate. [Profilul de referință](Report_Contract.md#business-reference-opening-and-local-proof) păstrează judecățile redactate, plafoanele motivate și limitele parțiale.

<a id="artifact-calibration"></a>
## Calibrarea artefactului

Înțelegerea nouă a proiectului folosește `understand` cu cele patru
[profile ancorate în sursă](Report_Contract.md#current-source-bound-authoring-profiles).
Fiecare caz explică ce compară oracolul existent și de ce contează o nepotrivire.

Diagramele randate cer trei noduri cu sens și două relații reale; ideile compacte
folosesc text motivat. Sursa modificată și responsabilitatea bibliotecilor consumate
rămân limite explicate cititorului, cu dovezile tehnice exacte în auditul alăturat.

Compatibilitatea `publish` păstrează capturile istorice la evaluarea originală.
Nici pagina validă, nici componentele selectate care trec nu transformă o captură
modificată, sursa absentă a producătorului sau o poartă completă eșuată în acceptanță deplină.

Cititorul explică scopul business, arhitectura și comportamentele proiectului. Hărțile arhitecturii păstrează relațiile reale și folosesc denumiri pentru cititor; hărțile comportamentale stau în secțiuni colapsabile, cu legende adiacente.

- Compară artefactul efectiv cu implementările live și documentele proiectului.
- Urmărește delegarea până la operație; nu extinde mascarea detaliilor la toate capturile sau mesajele.
- Păstrează verdictul observat separat de rezultatul așteptat al scenariului și afișează revizia parțială.
- Verifică navigarea din secțiuni închise, capturile native, lizibilitatea și identitatea octeților selectați.

[Contractul](Report_Contract.md) definește schema și limitele; [componenta de calibrare](../tools/atlas/calibration/atlas-calibration.mjs) explică eșecurile și calea de reparație. Notele pe axe rămân evaluări motivate, nu rate de teste.

[Modulul de guvernanță a diagramelor](governance/README.md) adaptează regulile
istorice fixate în componente curente. Diagramele și tabelele curente încap fără
scroll orizontal; fiecare graf are două secțiuni locale închise pentru legendă
și referințe legate de sursă.

Textul transformat, geometria și dovada originală
sunt inspectate împreună. Ideile ample cer subvederi cu sens sau proză.

<a id="review-what-the-reader-learns"></a>
### Revizuiește ce află cititorul

Cititorul concis începe cu un rezumat și întrebări scurte legate de sursă.
Tabelele de responsabilități și comportamente sprijină comparația; cazurile și
justificările individuale ale notelor se deschid la cerere. Limitele comune
exacte apar o singură dată, iar limitele distincte și construcția tehnică completă
rămân atribuibile.

Revizia semantică folosește observații distincte, surse responsabile și criterii independente pentru fiecare fațetă, cu limite vizibile. Identitatea Atlasului rămâne compactă; data aparține încrederii. Vezi [contractul semantic](Report_Contract.md#semantic-review-and-compact-identity).

Pentru o revizie succesivă, păstrează [reperul și deciziile fiecărei fațete](Report_Contract.md#partial-facet-refinement), apoi aplică [regulile grafice adaptate arhivei](Report_Contract.md#source-graph-quality-and-archive-adaptation). Numărul de fațete promovate nu înlocuiește dovezile sau revizia sensului.

Pentru observațiile browser și ale aplicației, folosește [dovezi delimitate](Report_Contract.md#bounded-observation-and-application-non-claims): previzualizarea nu este corpul integral, iar imaginea capturată nu certifică sensul pixelilor.

Reviziile succesive păstrează dovezile și limitele precedente. [Întrebările rămase](Report_Contract.md#successive-application-boundaries) explică ce nu demonstrează componentele locale; ele nu cer scenarii E2E suplimentare.
