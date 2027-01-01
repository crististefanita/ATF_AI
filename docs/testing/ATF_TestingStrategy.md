<a id="framework-testing"></a>
<a id="testing-strategy"></a>
# Strategia de testare

Alege dovada potrivită afirmației. Pornește de la cel mai restrâns comportament observabil și adaugă dovezi de browser sau de aplicație când afirmația depășește acea limită.

Consultă [matricea testelor](#test-matrix), apoi [rulează verificările](#run-the-checks) și [citește dovezile native](#native-test-evidence).

[Comenzile](execution/Testing_Commands.md) aleg execuția. [Proiectarea testelor](../governance/guides/practices/Test_Design_Best_Practices.md) explică fixture-urile, acțiunile și aserțiunile independente.

Verificarea folosește un JDK 21 complet. Modulele aplicației păstrează ținta Java 11; [granița bibliotecii de guvernanță](../governance/shared/README.md) necesită Java 21 numai în guvernanță.

<a id="choose-the-proof-boundary"></a>
## Alegeți limita dovezii

Alege verificarea cea mai restrânsă care poate observa defectul. Compară observația cu o așteptare definită independent, apoi stabilește ce dovedește rezultatul.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Change["Schimbare"] -->|alege| Check["Verificare minimă"]
    Check -->|observă| Comparison["Comparație"]
    Comparison -->|decide| Verdict["Verdict în context"]
```

<details>
<summary><strong>Legendă — alegerea dovezii</strong></summary>

- Modulul responsabil alege verificarea capabilă să observe riscul.
- Un caz negativ trece când observă respingerea așteptată. Verdictul se aplică în contextul executat.

</details>

<details>
<summary><strong>Referințe — responsabilitate și dovezi native</strong></summary>

[Responsabilitatea testelor](Module_Test_Ownership.md) · [Interpretarea rezultatelor native](../quality/Review_Evidence.md#native-test-evidence)

</details>

| Limita dovezii | Alege pentru | Observație necesară | Limită |
|---|---|---|---|
| Unitar | O regulă, un parser sau un validator | Valoare așteptată sau respingere exactă | Comportament direct |
| Componentă | Comportament cu colaboratori controlați | Rezultat public, ordine sau proprietatea resurselor | Colaboratorii substituie sisteme externe |
| Integrare | Interacțiune reală între componente | Starea schimbată și propagarea erorii | Componentele conectate efectiv |
| Browser | Interacțiunea adaptorului și a paginii | Starea paginii, răspuns și eliberare | Paginile locale dovedesc comportament local |
| Scenariu de aplicație | Un flux țintă existent | Oracol business independent în mediul configurat | Scenariul și contextul executat |

XML-ul TestNG selectează clasele. [Responsabilitatea testelor](Module_Test_Ownership.md) indică modulul responsabil și fixture-urile comune.

<a id="test-matrix"></a>

## Matricea testelor

| Perimetru | Niveluri | Selecție | Dovezi |
| --- | --- | --- | --- |
| `atf-core` | Unitar și componentă | `local` sau `unit` pentru reguli directe | Aserțiuni native pentru politici, configurare și ciclu de viață |
| `atf-governance` | Guvernanță | Selecția Maven de mai jos | Diagnosticul regulilor de arhitectură, sursă și documentație |
| `atf-tests`, `atf-api` | Componentă | `component` sau suita nativă TestNG | Comportament pe date controlate și erori așteptate |
| `atf-playwright`, `atf-selenium` | Componentă și integrare în browser | `component` sau `browser` | Contracte ale adaptoarelor sau observații native în browser |
| `atf-reporting` | Componentă și integrare | Selecția Extent nativă de mai jos | Rezultate TestNG, recepție și pași HTML |
| Aplicație configurată | Acceptanță E2E | [Scenarii de aplicație](execution/Testing_Commands.md#application-journeys) | Aserțiuni de business prin API-ul sau interfața configurată |

<a id="test-design-contracts"></a>
<a id="three-lanes-explicit-proof"></a>
## Trei direcții, dovezi explicite

API are propriul executor de cereri. Acțiunile UI folosesc același contract de motor și providerul configurat, Playwright sau Selenium.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Test["Test"] -->|cerere API| Request["Executor HTTP"]
    Test -->|acțiune UI| Actions["UIActions"]
    Actions -->|deleagă| Port["UIEngine"]
    PW["Playwright"] -->|implementează| Port
    SE["Selenium"] -->|implementează| Port
```

<details>
<summary><strong>Legendă — căile API și UI</strong></summary>

- Cererile API merg direct la executor. Acțiunile UI deleagă motorului comun.
- Registrul selectează un adaptor. Dovada se aplică providerului și sesiunii folosite.

</details>

| Direcție | Responsabil de proiectare | Oracol observabil | Limita dovezii |
|---|---|---|---|
| API | [Executor de cereri](../../atf-api/src/main/java/com/api/client/execution/ApiRequestExecutor.java) | Ordinea apelurilor, bugetul de reîncercare și eroarea originală | Dublurile locale nu dovedesc comportamentul GoRest |
| Playwright | [Furnizor Playwright](../../atf-playwright/src/main/java/com/ui/engine/playwright/PlaywrightProvider.java) | Resurse dobândite, starea paginii și răspunsul | Colaboratorii nu dovedesc comportamentul Chromium |
| Selenium | [Furnizor Selenium](../../atf-selenium/src/main/java/com/ui/engine/selenium/SeleniumProvider.java) | Resurse dobândite, starea paginii și răspunsul | Dovada browserului se leagă de binarul, driverul și CDP-ul tipizat selectate |

<a id="standalone-selection"></a>
<a id="standalone-selection-and-receipts"></a>
<a id="governed-test-runs"></a>
## Selecție independentă și înregistrări ale rulărilor

Pornește de la [clasificarea locală](#local-test-classification) pentru a alege profilul.

- **Unitar sau componentă** · Verifică schimbarea la cea mai restrânsă limită observabilă.
- **All** · Rulează testele Java implicite cu JaCoCo, controalele Node, analiza de calitate și agregatul Extent nativ.
- **Browser sau aplicație** · Selectează explicit aceste verificări când afirmația cere contextul lor.

Citește verdictul etapei și păstrează rezultatul original. O etapă eșuată, incompletă, blocată sau omisă nu oferă dovadă de trecere.

<a id="run-the-checks"></a>

### Rularea verificărilor

Pregătește utilitarele conform [precondițiilor rulării independente](execution/Testing_Commands.md#standalone-execution). Lucrează din rădăcina unui checkout Git curat, cu modificările înregistrate.

- **Verificare locală de bază.**
  [Previzualizează sau rulează profilul local](execution/Testing_Commands.md#preview-local-plan).
- **Contract de componentă.** Folosește
  [rețeta pentru componente](execution/Testing_Commands.md#run-component-profile).
- **Fișa rulării.** [Verifică dovezile rulării](execution/Testing_Commands.md#verify-run-evidence) față
  de profilul, commitul și selecția exactă vizate.

Pentru o schimbare izolată, rulează
[rețeta de guvernanță](execution/Testing_Commands.md#selective-checks) sau
[rețeta Extent nativă](execution/Testing_Commands.md#reporting-acceptance) din rădăcina reactorului unei
copii de validare.

Pregătește browserul selectat și fixează versiunea mediului său de execuție înainte de
`node tools/testing/run.mjs browser`. [Ghidul comenzilor](execution/Testing_Commands.md) descrie
condițiile de rulare în browser, selecțiile native API și UI și acceptanța aplicației.

<a id="read-the-evidence"></a>
<a id="native-test-evidence"></a>
### Dovezi native ale testelor

Pentru a compara rapoartele cu rezultatele originale, folosește
[ghidul rezultatelor native](../quality/Review_Evidence.md#native-test-evidence).
[Contractul artefactelor](../../artifacts/README.md#governed-test-runs) stabilește ce se păstrează.

- Verifică ID-ul rulării, domeniul și aserțiunile în rezultatul original. Consultă
  [contractul artefactelor](../../artifacts/README.md) înainte de a citi raportul HTML.
- Folosește fixture-urile locale de browser pentru a verifica adaptorul. Pentru acceptanța aplicației,
  folosește selecția de produs și rezultatul nativ al acesteia.
- Marchează cu `NOT RUN` selecțiile neexecutate și notează condiția care a lipsit.
  [Rapoartele publicate](../../artifacts/reports/README.md) indică domeniul și proveniența.

<a id="local-baseline"></a>
## Verificarea locală de bază

Reactorul implicit selectează suita locală a fiecărei biblioteci,
[guvernanța](../../atf-governance/src/test/resources/suites/framework-governance.xml)
independentă și [suita locală a aplicației](../../atf-tests/src/test/resources/suites/framework-local.xml).

- Verificările bibliotecilor protejează configurația, execuția cererilor, delegarea UI și raportarea prin fixture-uri locale.
- Verificările componentelor aplicației protejează comportamentul produsului prin serviciile, fluxurile și validările existente.
- Guvernanța verifică regulile susținute pentru surse și documentație, inclusiv intrări negative și reparări reale.
- Selecțiile dependente de browser și de aplicația reală rămân explicite; clasele de test din dependențe nu sunt selectate implicit.

<a id="local-test-classification"></a>
<a id="class-ownership-and-proof-levels"></a>
### Responsabilitatea claselor și nivelul dovezii

[Inventarul din depozit](../../tools/testing/local-test-classification.json) acoperă toate cele 71 de
clase selectate de cele șase suite implicite `framework-local.xml`. Pentru fiecare clasă, indică modulul
responsabil, numele complet și motivul încadrării. Pregătirea planului se oprește dacă inventarul diferă
de selecția din suite.

| Axă | Selecție revizuită | Ce urmărim |
|---|---|---|
| Unitară | 13 clase | Valori directe și respingeri intenționate |
| Componentă | 58 de clase | Colaborare controlată sau un contract structural |
| Guvernanță | Suită proprie în `atf-governance` | Reguli de arhitectură, sursă și documentație |

- **Încadrează testul.** Verifică oracolul și colaboratorii. Încadrează la componentă clasele care
  acoperă și comportament unitar, și comportament de componentă.
- **Stabilește ce dovedește.** Contractele structurale verifică proprietăți ale sursei sau configurației.
  Pentru comportamentul aplicației sunt necesare verificări care îl observă direct.
- **Atribuie fiecare invocare.** `coverage/cohorts.json` alocă fiecare invocare Surefire unei singure
  axe, după modulul responsabil și clasă.
- **Înregistrează explicit fixture-urile imbricate.** Clasa `FailureAttachmentRegistryTest` are două
  fixture-uri TestNG imbricate. Fișierul cohortelor păstrează numele claselor raportate de TestNG și
  atribuie ambele invocări clasei responsabile din axa de componentă. Fiecare fixture are nevoie de
  propria intrare în inventar.

Pornește de la verificările modulului modificat, apoi rulează selecția completă relevantă.
[Rețetele](execution/Testing_Commands.md#selective-checks) și
[politica inventarului](../governance/Code_And_Documentation_Policy.md#existing-test-quality) definesc
dovezile pentru verificările țintite și pentru calificarea completă.

<a id="coverage-supports-review"></a>
## Acoperirea susține revizia

[Acoperirea Java](../quality/Test_Coverage.md) arată ce linii și ramuri a executat selecția Java.
Fișierul cohortelor numără invocările reale pentru fiecare nivel de verificare. Orientează revizia după
aceste măsurători, apoi verifică contractul, oracolul independent și colaboratorii înainte de a deschide
un ToDo.

<a id="existing-product-e2e-audit"></a>
<a id="retained-product-ui-audit"></a>
<a id="application-acceptance"></a>
## Acceptanța aplicației

Scenariile existente ale aplicației rulează doar cu configurarea explicită a mediului.
[Rețetele scenariilor](execution/Testing_Commands.md#application-journeys) dețin condițiile prealabile;
[selecția UI păstrată](execution/Testing_Commands.md#retained-product-ui-audit) deține inventarul scenariilor existente.

| Direcție | Condiții prealabile | Oracol de acceptanță |
|---|---|---|
| API | base.url.api vizat și auth.token pentru scrieri | Răspunsul real și starea necesară a aplicației |
| UI | base.url vizat și un furnizor desktop pregătit | Starea business reală prin adaptorul selectat |

- Fixture-urile API locale nu apelează GoRest; lipsa accesului pentru scrieri poate produce SKIP, fără dovadă de acceptanță.
- Păstrați istorice Playwright și Selenium separate; comparați aceiași subiecți fără a reuni rezultatele motoarelor.
- Închiderea sesiunii eliberează browserul; curățarea datelor aplicației rămâne o obligație separată.

<a id="reporting-acceptance"></a>
## Acceptanța raportării

La o acțiune, `PASS` consemnează finalizarea tehnică. Pentru comportamentul produsului, `PASS` cere o
comparație independentă între rezultatul așteptat și cel observat. Un caz negativ trece atunci când
observă respingerea așteptată.

- Compară stările native, identificatorii, numărul de cazuri și atașamentele cu raportul Extent.
- Păstrează erorile originale și identitatea surselor. Folosește ca dovadă rezultatele efective ale
  rulării. Compilarea, o selecție goală și `SKIP` nu dovedesc execuția.
- Folosește agregatul de raportare pentru selecția proprie de componente și rezultatele Surefire pentru
  verdictul nativ al fiecărui alt modul.
- Citește raportul în limitele selecției rulate. Datele controlate pentru prezentare susțin doar
  concluzii despre prezentare.

[Rețeta de publicare locală](execution/Testing_Commands.md#publish-the-local-extent-reader)
publică agregatul raportării dintr-o singură rulare `all` cu starea `COMPLETE`.
Raportul versionat se află în `artifacts/reports/local/`.

[Contractul rapoartelor](../../artifacts/reports/README.md#retained-ui-report-publication)
deține publicarea și păstrarea. Folosiți [rețetele raportării](execution/Testing_Commands.md#reporting-acceptance)
pentru verificările selectate ale integrării și raportului.

<a id="read-the-right-detail"></a>
## Consultați detaliul potrivit

| Decizie | Ghid responsabil |
|---|---|
| Pregătiți browsere, configurați o rulare sau selectați comenzi | [Ghidul comenzilor](execution/Testing_Commands.md) |
| Structurați fixture-uri, servicii, fluxuri și validări | [Proiectarea lizibilă a testelor](../governance/guides/practices/Test_Design_Best_Practices.md) |
| Localizați sursele, testele și helper-ele comune | [Responsabilitatea modulelor](Module_Test_Ownership.md) |
| Pregătiți o copie izolată de validare și păstrați dovezile | [Dezvoltare](execution/Development.md) |

Rulează profilurile independente dintr-un checkout curat la revizia vizată. Pentru comenzile native
rulate manual, folosește rădăcina reactorului din copia de validare.

Păstrează compilările și cache-urile izolate. Păstrează fișele rulărilor în
`artifacts/runs/<unique-id>/`, conform [contractului artefactelor](../../artifacts/README.md). Consultă
[principiile de arhitectură](../Living_Architecture_UI_API_doc_v1_0.md#retained-principles) când
revizuiești ciclul de viață, pașii auditabili și validările comportamentului de produs.
