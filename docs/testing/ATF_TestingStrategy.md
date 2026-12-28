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

Din rădăcina proiectului, [previzualizează planul testelor locale](execution/Testing_Commands.md#preview-local-plan). Pentru rularea independentă folosește un checkout Git curat, cu modificările înregistrate. Pregătește utilitarele conform [ghidului comenzilor](execution/Testing_Commands.md#standalone-execution).

<details>
<summary>Selecția locală și verificarea rulării</summary>

```powershell
node tools/testing/run.mjs local
node tools/testing/run.mjs component
node tools/testing/run.mjs --verify $runId
```

</details>

Atribuie lui `$runId` identificatorul afișat la rulare înainte de a verifica dovezile. Pentru o schimbare izolată, folosește [rețeta de guvernanță](execution/Testing_Commands.md#selective-checks) sau [rețeta Extent nativă](execution/Testing_Commands.md#reporting-acceptance) din rădăcina reactorului unei copii de validare.

Pregătește browserul selectat și fixează versiunea runtime-ului înainte de `node tools/testing/run.mjs browser`. [Ghidul comenzilor](execution/Testing_Commands.md) descrie selecțiile native API și UI, precondițiile browserelor și acceptanța aplicației.

<a id="read-the-evidence"></a>
<a id="native-test-evidence"></a>
### Dovezi native ale testelor

Vezi [interpretarea rezultatelor native](../quality/Review_Evidence.md#native-test-evidence) pentru reconciliere. [Contractul artefactelor](../../artifacts/README.md#governed-test-runs) stabilește ce se păstrează.

- Verifică în rezultatul nativ ID-ul, perimetrul și aserțiunile. Consultă [contractul artefactelor](../../artifacts/README.md) înainte de a citi HTML-ul.
- Datele controlate din browser dovedesc comportamentul furnizorului. Acceptanța aplicației cere selecția de business și rezultatul ei nativ.
- Marchează `NOT RUN` și notează precondiția lipsă. [Rapoartele publicate](../../artifacts/reports/README.md) indică perimetrul și proveniența.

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

[Inventarul din repo](../../tools/testing/local-test-classification.json) acoperă
toate cele 71 de clase selectate de cele șase suite implicite `framework-local.xml`.
Inventarul consemnează modulul responsabil, numele complet al clasei și motivul
încadrării. Generarea planului se oprește dacă inventarul diferă de suitele implicite.

| Axă | Selecție revizuită | Ce urmărim |
|---|---|---|
| Unitară | 13 clase | Valori directe și respingeri intenționate |
| Componentă | 58 de clase | Colaborare controlată sau un contract structural |
| Guvernanță | Suită proprie în `atf-governance` | Reguli de arhitectură, sursă și documentație |

- Revizuiește oracolul și colaboratorii pentru a stabili nivelul. Încadrează la componentă clasele care acoperă ambele niveluri.
- Contractele structurale verifică proprietăți ale sursei sau configurației. Comportamentul aplicației cere observații proprii.
- `coverage/cohorts.json` alocă fiecare invocare de test din Surefire unei singure axe, după modulul responsabil și clasă.
- `FailureAttachmentRegistryTest` are în responsabilitate două fixture-uri TestNG
  imbricate, înregistrate explicit. Evidența cohortelor păstrează numele claselor
  native și atribuie ambele invocări clasei responsabile din axa de componentă.
  Fiecare fixture imbricat trebuie înregistrat explicit în inventar.

Începeți cu verificările responsabilului schimbat, apoi rulați selecția completă
relevantă. Separați rezultatele focalizate de calificarea completă;
[rețetele](execution/Testing_Commands.md#selective-checks) și [politica inventarului](../governance/Code_And_Documentation_Policy.md#existing-test-quality) definesc limitele operaționale.

<a id="coverage-supports-review"></a>
## Acoperirea susține revizia

[Acoperirea Java](../quality/Test_Coverage.md) arată ce linii și ramuri a executat
selecția Java. Evidența cohortelor numără invocările reale după nivelul dovezii.
Verifică contractul, oracolul independent și colaboratorii înainte de a transforma
un contor într-un ToDo.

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

PASS la acțiune înregistrează finalizarea tehnică. PASS business cere o comparație
independentă așteptat/observat; un caz negativ trece când respingerea intenționată este observată.

- Reconciliați stările native, subiecții, numerele și atașamentele cu raportul Extent generat.
- Păstrați erorile originale și identitățile surselor; compilarea, o selecție goală sau SKIP nu dovedesc execuția.
- Agregatul raportării acoperă selecția proprie de componente; celelalte module își păstrează rezultatele Surefire.
- Raportul descrie domeniul executat; intrările controlate pentru prezentare nu dovedesc comportamentul aplicației.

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

Invocă punctul de intrare independent din checkout-ul cu sursa comisă și rulează
rețetele native manuale din rădăcina reactorului unei copii de validare. Păstrează
compilările și cache-urile izolate, iar înregistrările colectate în
`artifacts/runs/<unique-id>/`, conform [contractului artefactelor](../../artifacts/README.md).
Păstrează [principiile de arhitectură](../Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
la revizia ciclului de viață, pașilor auditabili și validărilor business.
