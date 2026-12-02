<a id="java-test-coverage"></a>
# Acoperirea codului Java prin teste

Acoperirea arată ce cod compilat a executat o cohortă selectată de teste.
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
<summary>Legendă: execuție măsurată și sens revizuit</summary>

- Săgețile descriu un singur reper de sursă și o cohortă explicită.
- JaCoCo înregistrează execuția; revizia aserțiunilor stabilește ce protejează efectiv testul.
- Cohortele unitare, de componentă și mixte cer selecții revizuite pe sursă; instrumentul nu deduce aceste categorii.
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

[Strategia de testare](../testing/Testing.md) alege limita comportamentului.
XML-ul TestNG selectează metodele existente; selecția revizuită poate conține
politici verificate unitar, colaborări de componentă sau ambele.

- Înregistrați clasele și metodele selectate, parametrii, identitățile surselor și numărul nativ real al testelor.
- Comparați același numitor al claselor principale și același bytecode înainte de interpretarea diferențelor între cohorte.
- Păstrați separat datele de execuție și rapoartele native ale fiecărei cohorte înaintea înlocuirii lor prin altă rulare.
- Raportul unui modul include clasele principale ale acelui modul; execuția între module cere date reunite din același reper.
- Procesele JVM copil rămân implicit în afara agentului Surefire; testele lor trecute pot lăsa lacune în acoperirea părintelui.

Nu este activat un prag numeric de acoperire. Datele de execuție lipsă, rapoartele
absente sau diagnosticele de nepotrivire a claselor fac măsurarea declarată incompletă.
O compilare reușită nu demonstrează singură că măsurarea este completă.

<a id="reproducible-use"></a>
## Utilizare reproductibilă

Profilul independent coverage măsoară selecția Java locală implicită completă
prin producătorul coverage-audit existent. Invocă-l din rădăcina unui checkout
cu sursa comisă, iar lansatorul gestionează compilarea izolată.

<details>
<summary>Planifică și rulează selecția menținută de acoperire</summary>

```powershell
node tools/testing/run.mjs coverage --plan
node tools/testing/run.mjs coverage
```

</details>

README.md și run.json ale rulării înregistrează verdictele native originale,
intrările și hash-urile artefactelor. Rapoartele măsurărilor JaCoCo rămân sub
`coverage/<module>/report/index.html` în `artifacts/runs/<unique-id>/`.

HTML-ul Extent nativ își păstrează tipul extent/. Validează cohorta, numitorul și
completitudinea măsurării din controlul cu scop propriu și rezultatele native.

Rulați [rețetele colapsate de acoperire](../testing/Testing_Commands.md#coverage-audit)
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

Acoperirea rulează separat de comanda QualityAudit pentru analiză statică.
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
