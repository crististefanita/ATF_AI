<a id="java-test-coverage"></a>
# Acoperirea codului Java prin teste

Acoperirea arată ce cod compilat a executat o rulare de teste selectată.
Folosiți-o pentru a identifica subiecți de revizie, apoi inspectați oracolul
independent al testului și contractul sursei înainte de a accepta o lacună.

<a id="from-selection-to-evidence"></a>
## De la selecție la dovezi

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Cohort["Teste"] -->|rulează| Code["Cod"]
    Code -->|produce| Counts["Contoare"]
    Counts -->|susțin| Review["Revizie"]
    Review -->|ghidează| Work["Feedback"]
```

<details>
<summary><strong>Legendă: execuție măsurată și sens revizuit</strong></summary>

- Săgețile descriu un singur reper de sursă și o selecție Java.
- JaCoCo înregistrează execuția. Revizuiește aserțiunile pentru a stabili ce protejează testul.
- Inventarul revizuit și rezultatele Surefire stabilesc axele de dovadă și numărul invocărilor.
- Feedback-ul păstrează sursa, contorul, responsabilul și dovada cerută înaintea acceptării unei lacune.

</details>

<a id="tool-and-scope"></a>
## Instrument și domeniu

Profilul opțional coverage-audit din [POM-ul părinte](../../pom.xml) fixează
[JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/maven.html), disponibil sub
[EPL 2.0](https://www.jacoco.org/jacoco/trunk/doc/license.html). Acesta atașează
agentul unui singur proces Surefire reutilizat per modul și păstrează argumentele JVM ale apelantului.

| Observație | Sens | Acțiune de revizie |
|---|---|---|
| Acoperirea instrucțiunilor | Instrucțiuni bytecode executate | Localizați codul absent din execuția selectată |
| Acoperirea liniilor | Linii sursă cu instrucțiuni executate | Inspectați liniile neacoperite și parțial exersate |
| Acoperirea ramurilor | Rezultate if/switch executate | Inspectați deciziile lipsă și așteptările independente |
| Total de ramuri egal cu zero | Lipsește un numitor măsurat pentru ramuri | Raportați N/A, fără procent fabricat |

[Definițiile contoarelor](https://www.jacoco.org/jacoco/trunk/doc/counters.html)
exclud tratarea excepțiilor din numărul ramurilor. Evidențierea sursei cere
informații de depanare corespunzătoare; filtrarea codului generat schimbă și numitorul.
Păstrați aserțiunile pentru excepții și cauza originală chiar dacă toate contoarele sunt verzi.

<a id="cohorts-before-percentages"></a>
## Cohorte înaintea procentelor

[Clasificarea testelor locale](../testing/Testing.md#local-test-classification)
stabilește modulul responsabil și nivelul dovezii pentru fiecare clasă din suitele
locale implicite. Suita `atf-governance` are propria axă. O clasă care combină
verificări unitare și de componentă este încadrată la componentă.

- `coverage/cohorts.json` reconciliază invocările Surefire originale după clasa responsabilă și le împarte între `unit`, `component` și `governance`. Fiecare invocare aparține unei singure axe.
- Diferențele dintre suite și inventar opresc generarea planului. Dovezile native lipsă sau necorelate fac rularea incompletă.
- Procentele JaCoCo descriu selecția Java combinată. Pentru a compara acoperirea între selecții, păstrează separat fișierele native și folosește aceleași clase principale și același bytecode.
- Raportul unui modul include clasele principale ale acelui modul; execuția între module cere date reunite din același reper.
- Procesele JVM copil rămân implicit în afara agentului Surefire; testele lor trecute pot lăsa lacune în acoperirea părintelui.

Nu este activat un prag numeric de acoperire. Datele de execuție lipsă, rapoartele
absente sau diagnosticele de nepotrivire a claselor fac măsurarea declarată incompletă.
O compilare reușită nu demonstrează singură că măsurarea este completă.

<a id="reproducible-use"></a>
## Utilizare reproductibilă

Profilul independent `coverage` și etapa `coverage` din `all` folosesc același
profil Maven. Fiecare rulează o singură dată cu JaCoCo selecția Java implicită
completă. Invocă lansatorul dintr-un checkout cu sursa comisă pentru a compila izolat.

<details>
<summary><strong>Planifică și rulează selecția menținută de acoperire</strong></summary>

```powershell
node tools/testing/run.mjs coverage --plan
node tools/testing/run.mjs coverage
```

</details>

Fișierele `README.md` și `run.json` ale rulării înregistrează verdictele native,
intrările și hash-urile artefactelor. În `artifacts/runs/<unique-id>/`, găsești
evidența cohortelor la `coverage/cohorts.json` și raportul JaCoCo la
`coverage/<module>/report/index.html`.

HTML-ul Extent nativ își păstrează tipul extent/. Validează cohorta, numitorul și
completitudinea măsurării din controlul cu scop propriu și rezultatele native.

Rulați [rețetele colapsate de acoperire](../testing/execution/Testing_Commands.md#coverage-audit)
manual dintr-o copie izolată de validare când reproduceți producătorul nativ.
Profilul scrie date per modul în
target/coverage/jacoco.exec și HTML/XML/CSV în target/coverage/report.

| Înregistrare necesară | Păstrați extern |
|---|---|
| Intrări | Reperul sursei, starea curată/modificată, versiuni JDK/Maven/instrument și hash-uri |
| Execuție | Argumente exacte, definiția cohortei, rezultate native și diagnostice de procesare |
| Acoperire | Exec, HTML, XML/CSV originale și hash-urile claselor principale și surselor corespunzătoare |
| Decizie | Lacună susținută de sursă, responsabilul, limitele și reverificarea focalizată |

Folosiți [CLI-ul JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/cli.html) pentru
combinarea datelor compatibile cu clasele principale și sursele exacte când
este necesară o vedere între module. Păstrați și rapoartele originale ale modulelor.

<a id="governance-and-feedback"></a>
## Guvernanță și feedback

[StaticAnalysisGovernanceTest](../../atf-governance/src/test/java/com/atf/governance/StaticAnalysisGovernanceTest.java)
respinge activarea implicită, versiunile flotante, acumularea datelor vechi,
argumentele lipsă ale agentului, formatele lipsă și filtrarea generală. Controalele
invalide sunt reparate și reverificate; rulările native califică separat instrumentarea efectivă.

Profilul `all` păstrează etapele și dovezile JaCoCo și QualityAudit separate.
Păstrați HTML, XML/CSV și exec în pachetul înregistrat al rulării sau arhiva externă
originală, conform [contractului artefactelor](../../artifacts/README.md#governed-test-runs).

Rapoartele Extent selectate își păstrează tipul publicării. [Feedback-ul](../feedback/README.md)
păstrează acceptanța în așteptare; măsurările finalizate rămân dovezi externe.

Pentru [colecțiile API](../../atf-api/README.md#collection-validation), comparați
selecția păstrată cu cea extinsă pe aceleași clase principale finale. Păstrați
separat fiecare execuție înaintea înlocuirii datelor. O corecție de cod poate
schimba numitorul; raportați-o separat de contribuția testelor și revizuiți
ramurile rămase fără excluderi pentru obținerea unui procent dorit.

După copierea surselor într-o copie de validare deja compilată, executați o
recompilare curată. Copierea poate păstra un timestamp mai vechi decât clasa
existentă, deși conținutul diferă. O compilare incrementală fără modificări nu
dovedește corespondența sursă–bytecode; păstrați comanda și intrările reconstruite.
