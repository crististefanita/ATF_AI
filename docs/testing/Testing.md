<a id="framework-testing"></a>
<a id="testing-strategy"></a>
# Strategia de testare

Alegeți comportamentul protejat, modulul responsabil și cea mai mică verificare
care îl poate observa. Strategia explică dovada; [ghidul comenzilor](execution/Testing_Commands.md)
deține rețetele de execuție, iar [ghidul de proiectare](../governance/guides/practices/Test_Design_Best_Practices.md) deține structura testelor.

Verificarea folosește un JDK 21 complet. Modulele aplicației păstrează ținta Java 11; [granița bibliotecii de guvernanță](../governance/shared/README.md) necesită Java 21 numai în guvernanță.

<a id="choose-the-proof-boundary"></a>
## Alegeți limita dovezii

Selectați după comportamentul observabil, nu după numele clasei sau dimensiunea suitei.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Change["Comportament"] -->|aparține| Owner["Modul"]
    Owner -->|selectează| Check["Verificare minimă"]
    Check -->|observă| Result["Rezultat real"]
    Result -->|susține| Proof["Afirmație"]
```

<details>
<summary><strong>Legendă: de la schimbare la o afirmație observabilă</strong></summary>

- Săgețile arată ordinea reviziei, nu dependențe de execuție.
- Rezultatul așteptat provine din contract; observația provine din execuție.
- Afirmația rămâne limitată la verificarea și contextul executate.
- Adăugați dovada prin browser sau mediu când comportamentul afirmat depinde de acea limită.
- Cazurile negative verifică respingerea intenționată și cauza originală; o excepție arbitrară este insuficientă.

</details>

| Limita dovezii | Alegeți-o pentru | Observație necesară | Limită |
|---|---|---|---|
| Unitate | O politică, un parser sau un validator | Valoarea așteptată sau respingerea exactă | Fără acceptanță de browser sau aplicație |
| Componentă | Contractul unui modul cu colaboratori controlați | Rezultat public, ordinea apelurilor și responsabilitatea resurselor | Colaboratorii nu dovedesc un sistem extern |
| Integrare | Colaborare reală între componente | Starea schimbată efectiv și propagarea erorilor | Compilarea dependențelor nu dovedește colaborarea |
| Browser | Interacțiunile adaptorului și comportamentul paginii | Starea reală a paginii, răspunsul și curățarea | Paginile locale nu demonstrează acceptanța mediului |
| Scenariu de aplicație | Un flux existent al aplicației vizate | Oracol business independent în mediul configurat | Se aplică doar scenariului și contextului executate |

Suitele XML TestNG existente selectează execuția. Aceste limite descriu ce pot
dovedi rezultatele lor; [responsabilitatea modulelor](Module_Test_Ownership.md) identifică responsabilul testului.

<a id="test-design-contracts"></a>
<a id="three-lanes-explicit-proof"></a>
## Trei direcții, dovezi explicite

API și UI folosesc aceeași configurație și raportare. API execută cereri prin
executorul propriu; UI deleagă prin contractul comun UIEngine către un furnizor.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    API["Verificare API"] -->|execută| Request["Executor cereri"]
    UI["Verificare UI"] -->|apelează| Actions["UIActions"]
    Actions -->|deleagă| Port["UIEngine"]
    PW["Playwright"] -->|implementează| Port
    SE["Selenium"] -->|implementează| Port
```

<details>
<summary><strong>Legendă: căi de execuție și furnizori alternativi</strong></summary>

- Citește fiecare săgeată după verb. API folosește executorul propriu. Playwright și Selenium implementează același contract UI.
- [Registrul UI](../../atf-core/src/main/java/com/ui/engine/UiEngineRegistry.java) selectează furnizorul configurat.
- API deține bugetele cererilor, reîncercările și aserțiunile asupra răspunsurilor.
- Fiecare adaptor UI deține achiziția, interacțiunea și eliberarea browserului; rezultatul unui furnizor nu îl validează pe celălalt.
- Configurația și raportarea susțin ambele căi; [Arhitectura](../architecture/Architecture.md) deține harta dependențelor.

</details>

| Direcție | Responsabil de proiectare | Oracol observabil | Limita dovezii |
|---|---|---|---|
| API | [Executor de cereri](../../atf-api/src/main/java/com/api/client/ApiRequestExecutor.java) | Ordinea apelurilor, bugetul de reîncercare și eroarea originală | Dublurile locale nu dovedesc comportamentul GoRest |
| Playwright | [Furnizor Playwright](../../atf-playwright/src/main/java/com/ui/engine/playwright/PlaywrightProvider.java) | Resurse dobândite, starea paginii și răspunsul | Colaboratorii nu dovedesc comportamentul Chromium |
| Selenium | [Furnizor Selenium](../../atf-selenium/src/main/java/com/ui/engine/selenium/SeleniumProvider.java) | Resurse dobândite, starea paginii și răspunsul | Dovada browserului se leagă de binarul, driverul și CDP-ul tipizat selectate |

<a id="standalone-selection"></a>
<a id="standalone-selection-and-receipts"></a>
<a id="governed-test-runs"></a>
## Selecție independentă și înregistrări ale rulărilor

Folosește [punctul de intrare independent](execution/Testing_Commands.md#standalone-execution)
din rădăcina unui checkout cu sursa comisă. Catalogul local de încredere leagă
profilul de comenzi fixe și ancore de sursă cu hash. Regăsirea planului afișează
selecția, iar execuția gestionează izolarea și produce un pachet ignorat, identificat
unic, cu README.md și run.json în rădăcină.

- Profilurile `unit` și `component` rulează clasele încadrate la nivelul respectiv în [clasificarea testelor locale](#local-test-classification).
- Profilul `all` rulează testele Java implicite cu JaCoCo într-o singură execuție a reactorului. Aceeași rulare înregistrează apoi verificările Node, auditul de calitate și agregatul Extent nativ.
- Execuția în browser este o selecție explicită pe fixture-uri locale controlate, cu browsere reale pregătite.
- Verificările aplicației externe și ale implementării în mediu folosesc fluxuri explicite proprii.
- Citește starea și dovezile native ale fiecărui control. Un control eșuat, incomplet, blocat sau omis nu oferă dovadă de reușită.

[Contractul artefactelor](../../artifacts/README.md#governed-test-runs) deține
înregistrarea și păstrarea rulărilor. Starea terminală a orchestrării descrie
rularea, iar rezultatele native susțin afirmațiile limitate ale controalelor cu scop independent.

<a id="native-test-evidence"></a>
### Dovezi native ale testelor

- Cititorul fixat reconciliază rezultatele individuale TAP din Node, planul și contoarele.
- Contoarele Surefire trebuie să corespundă verdictelor individuale. Invocările TestNG repetate cu aceeași clasă și metodă se numără separat.
- Dovezile native invalide marchează etapa afectată ca `INCOMPLETE`. Pachetul rulării păstrează fișierul TAP sau XML original.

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
