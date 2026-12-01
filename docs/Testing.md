<a id="framework-testing"></a>
# Testarea framework-ului

Acest ghid explică ce verificări existente răspund unei schimbări, ce observă și
cum susțin rezultatele o afirmație. Începeți cu limitele de proiectare de mai jos;
folosiți [ghidul comenzilor](testing/Testing_Commands.md) pentru pregătire și execuție.

<a id="test-design-contracts"></a>
<a id="three-lanes-explicit-proof"></a>
## Trei direcții, dovezi explicite

Verificările API și UI folosesc aceeași configurație și raportare. API are un
executor propriu de cereri; UI folosește același contract al motorului prin doi
furnizori independenți. Un test trebuie să observe rezultatul la limita pe care
afirmă că o protejează.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    API["Verificare API"] -->|execută| Request["Executor cereri"]
    UI["Verificare UI"] -->|deleagă| Port["UIEngine"]
    Port -->|selectează| PW["Playwright"]
    Port -->|selectează| SE["Selenium"]
```

<details>
<summary>Legendă: căi de execuție și responsabilități comune</summary>

- Săgețile continue arată execuția sau delegarea; ramurile furnizorilor sunt alternative.
- Execuția cererilor API are bugete, reîncercări și aserțiuni proprii asupra răspunsurilor.
- UIEngine oferă contractul UI comun; adaptoarele furnizorilor dețin achiziția,
  interacțiunea și eliberarea browserului. Selectarea unuia nu îl validează pe celălalt.
- Configurația și raportarea susțin ambele căi; sunt omise pentru a păstra scopul
  diagramei. [Arhitectura](Architecture.md) deține harta modulelor și dependențelor.

</details>

| Direcție | Responsabil de proiectare | Oracol observabil | Limita dovezii |
|---|---|---|---|
| API | [Executor de cereri](../atf-api/src/main/java/com/api/client/ApiRequestExecutor.java) | Ordinea cererilor, bugetul de reîncercare și eroarea originală | Dublurile dovedesc contractele locale de execuție; GoRest necesită execuție separată |
| Playwright | [Furnizor Playwright](../atf-playwright/src/main/java/com/ui/engine/playwright/PlaywrightProvider.java) | Resurse dobândite, starea paginii și răspunsul real | Colaboratorii de componentă nu dovedesc comportamentul Chromium |
| Selenium | [Furnizor Selenium](../atf-selenium/src/main/java/com/ui/engine/selenium/SeleniumProvider.java) | Resurse dobândite, starea paginii și răspunsul real | Dovada browserului se leagă de binarul, driverul și CDP-ul tipizat selectate |

[Subsetul API](../atf-api/src/test/resources/suites/framework-api.xml) deține
selecția API locală. Testele native ale furnizorilor observă eliberarea resurselor
la eșec; [contractele browser Selenium](../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java) și
[contractele browser Playwright](../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightBrowserContractTest.java)
observă starea reală a paginii și cererea/răspunsul unui server local prin ambele adaptoare.
Acestea sunt niveluri distincte de dovadă, chiar când protejează aceeași abstracție.

<a id="choose-the-proof-boundary"></a>
## Alegeți limita dovezii

| Schimbare sau întrebare | Selecție existentă | Observație necesară |
|---|---|---|
| Contractul unei biblioteci | Modulul responsabil și dependențele | Aserțiunile selectate și responsabilitatea resurselor |
| Responsabilitatea surselor sau documentației | [Suita de guvernanță](../atf-governance/src/test/resources/suites/framework-governance.xml) | Constatare cu responsabil, control negativ și reparare reală |
| Configurație sau comportament între module | Suita locală implicită | Rezultate locale și controale negative relevante |
| Interacțiune sau răspuns UI real | Profilul browser | Ambele adaptoare, stare/răspuns real și curățare |
| Integrarea și publicarea rapoartelor | Subsetul raportării și profilul agregat | Rezultate, atașamente și cititor generat |
| Comportament existent al aplicației | Clasă concretă explicită | Mediul țintă, identități și stare persistentă |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Boundary["Alegeți limita"] -->|selectați| Check["Verificări existente"]
    Check -->|observați| Result["Rezultat nativ"]
    Result -->|păstrați| Proof["Dovezi și limite"]
```

<details>
<summary>Legendă: cum susține un rezultat o afirmație delimitată</summary>

- Săgețile continue descriu secvența reviziei, nu dependențe de execuție.
- Selectați cea mai mică verificare existentă care expune limita schimbată, apoi
  rulați selecția completă relevantă înainte de închiderea feedback-ului.
- Păstrați rezultatele originale PASS, FAIL și SKIP. O verificare omisă nu oferă dovadă de execuție.
- Guvernanța sursei dovedește regula de inspecție susținută. Fixture-urile dovedesc
  comportamentul lor local; acceptanța aplicației necesită mediul intenționat.

</details>

<a id="local-baseline"></a>
## Referința locală

Reactorul implicit rulează suita locală a fiecărei biblioteci,
[suita independentă de guvernanță](../atf-governance/src/test/resources/suites/framework-governance.xml)
și [suita locală a aplicației/integrării](../atf-tests/src/test/resources/suites/framework-local.xml).
Proprietatea claselor implicite este explicită; clasele de test dependente nu sunt selectate implicit.

- API deține bugetele cererilor, ordinea apelurilor, ciclul de viață și propagarea eșecului original.
- Core deține configurarea comună, delegarea UI și contractele neutre de suport.
- Reporting deține integrarea backend-ului, dovezile emise și prezentarea componentelor.
- Componentele aplicației, acțiunile Core și comparațiile de guvernanță au subiecte distincte.

Separă rezultatele fixture-urilor de acceptanța unui mediu. Observă stare
independentă sau identitatea eșecului, păstrează controalele negative și verifică
repararea reală.

[Responsabilitatea testelor](Module_Test_Ownership.md) explică limitele surselor și JAR-urilor de test.

[Politica inventarului](governance/Code_And_Documentation_Policy.md#existing-test-quality)
fixează toate cele 637 de metode existente și 124 proprietari ai claselor executabile.
Inventarul nu stabilește execuția. Folosește [rețeta bazei locale](testing/Testing_Commands.md#local-baseline).

<a id="selective-checks"></a>
## Verificări selective

| Zonă | Selecție existentă la proprietar | Întrebare de design |
|---|---|---|
| API | [Suită API](../atf-api/src/test/resources/suites/framework-api.xml) | Se păstrează local inițializarea, pregătirea, bugetele și eșecurile? |
| Core | [Suită locală Core](../atf-core/src/test/resources/suites/framework-local.xml) | Își păstrează contractele opțiunile, acțiunile și ciclul de viață comun? |
| Reporting | [Suită reporting](../atf-reporting/src/test/resources/suites/framework-reporting.xml) | Păstrează adaptoarele rezultatele și structura dovezilor? |
| Product | [Suită locală a aplicației](../atf-tests/src/test/resources/suites/framework-local.xml) | Își păstrează componentele produsului oracolele aplicației? |

Un filtru de clase poate permite explicit continuarea modulelor din amonte fără
potrivire. Inspectează identitățile cerute și rezultatele native; compilarea sau
o selecție goală nu reprezintă dovadă suficientă. [Rețetele selective](testing/Testing_Commands.md#selective-checks)
declară proprietarul real și separă rezultatele focalizate de validarea completă.

<a id="browser-preparation-and-checks"></a>
## Pregătirea browserelor și verificări

Verificările browser folosesc pagini locale și rulează din modulele responsabile:

| Subiect | Selecție |
|---|---|
| Locatori și răspunsuri Selenium | [Suita Selenium](../atf-selenium/src/test/resources/suites/framework-browser.xml) |
| Locatori și răspunsuri Playwright | [Suita Playwright](../atf-playwright/src/test/resources/suites/framework-browser.xml) |
| Selectori ai paginilor produsului | [Suita aplicației](../atf-tests/src/test/resources/suites/framework-browser.xml) |
| Capturi, ferestre și integrarea raportării | [Suita reporting](../atf-reporting/src/test/resources/suites/framework-browser.xml) |

Datele fiecărui furnizor rulează numai în adaptorul său. Selectorii produsului
verifică ambele adaptoare; suita aplicației păstrează acele două verificări existente.

<a id="playwright-runtime"></a>
### Mediul Playwright

Pregătiți revizia Chromium selectată de SDK-ul Java fixat, apoi verificați
comportamentul real al paginii/răspunsului. Simpla achiziție a browserului nu
este dovadă de execuție. Consultați [pregătirea Playwright](testing/Testing_Commands.md#playwright-runtime).

<a id="selenium-pinned-manager-route"></a>
### Ruta Selenium Manager fixată

Aliniați browserul, driverul și CDP-ul tipizat cu matricea deținută de POM;
păstrați identitățile reale lângă rezultat. Suprascrierile cache-ului și pregătirea
Manager aparțin [rețetei Selenium](testing/Testing_Commands.md#selenium-pinned-manager-route).

<a id="complete-browser-selection"></a>
### Selecția browser completă

Rulați [selecția browser completă](testing/Testing_Commands.md#complete-browser-selection)
după pregătirea ambelor medii. Succesul pe pagini locale nu dovedește acceptanța
aplicației publice. Păstrați capturile complete și eșecurile originale.

<a id="reporting-acceptance"></a>
## Acceptanța raportării

[Subsetul reporting](../atf-reporting/src/test/resources/suites/framework-reporting.xml)
verifică integrarea backend-ului. [Suita sa aggregate](../atf-reporting/src/test/resources/suites/framework-aggregate.xml)
păstrează exact clasele locale ale modulului reporting și publică Extent.
Raportul acoperă acele componente, fără a reprezenta întregul reactor sau scenariile aplicației.

Reconciliază stările, numărătorile, temporizarea și atașamentele cu rezultatele
native originale. Celelalte module păstrează rapoartele lor Surefire. Subiectele
de raport limitate la metadate furnizează intrări controlate pentru prezentare,
fără a reprezenta o execuție a aplicației.

Folosește [rețetele reporting](testing/Testing_Commands.md#reporting-acceptance).

<a id="application-journeys"></a>
## Scenariile aplicației

Clasele existente ale aplicației se selectează explicit. Configurați `base.url`
sau `base.url.api` pentru mediul intenționat; scrierile API necesită un
`auth.token` explicit. Subsetul API local folosește fixture-uri/dubluri și nu
trimite cereri GoRest.

[PositiveUserTests](../atf-tests/src/test/java/com/api/tests/PositiveUserTests.java)
conține două scrieri GoRest existente. Lipsa accesului poate produce SKIP la
inițializare; acesta nu reprezintă acceptanța aplicației. Folosiți
[condițiile aplicației](testing/Testing_Commands.md#application-journeys).

<a id="existing-product-e2e-audit"></a>
<a id="retained-product-ui-audit"></a>
## Auditul UI de produs păstrat

Aceleași metode UI existente pot rula prin oricare furnizor. Ele rămân
separate de framework-ui și framework-browser.

| Responsabil existent | Metode | Limită observată |
|---|---:|---|
| [RegistrationTests](../atf-tests/src/test/java/com/ui/tests/RegistrationTests.java) | 6 | Înregistrarea și respingerea datelor invalide |
| [AccountAuthenticatedAreaTests](../atf-tests/src/test/java/com/ui/tests/AccountAuthenticatedAreaTests.java) | 5 | Navigarea în cont, profil, favorite, facturi și mesaje |
| [ProfileContactAddressMemoryTests](../atf-tests/src/test/java/com/ui/tests/ProfileContactAddressMemoryTests.java) | 5 | Valorile înregistrate pentru contact/adresă observate în profil |

- PASS al acțiunii înseamnă finalizare tehnică. PASS de business necesită validare
  separată așteptat/observat; un caz negativ trece când reușește oracolul de respingere.
- Folosiți istorii distincte pentru motoare. Demo-ul configurat creează clienți
  sintetici; selecțiile nu creează facturi, nu modifică comenzi admin și nu șterg clienți.
- Închiderea browserului închide sesiunile. Curățarea datelor aplicației este o obligație separată.

[Principiile living](Living_Architecture_UI_API_doc_v1_0.md#retained-principles),
[contractul publicării per motor](../artifacts/reports/README.md#retained-ui-report-publication)
și [rețetele UI păstrate](testing/Testing_Commands.md#retained-product-ui-audit) dețin detaliile.

<a id="run-location-and-scope"></a>
## Locul și scopul execuției

Folosiți rădăcina reactorului dintr-o copie de validare separată, conform
[Dezvoltării](Development.md). Păstrați build-urile, cache-urile browser/Maven și
istoria completă în afara copiilor de dezvoltare și live. Mențineți inventarul
E2E existent și browserele desktop; nu adăugați scenarii și nu folosiți emulatoare.

<a id="explicit-configuration"></a>
## Configurație explicită

Rezolvați o singură dată un fișier existent al consumatorului la rădăcina
reactorului, înainte de intrarea Maven în module. [Rețeta configurației](testing/Testing_Commands.md#explicit-configuration)
explică înlocuirea resursei, precedența JVM și rezolvarea portabilă.

<a id="output-and-evidence"></a>
## Ieșiri și dovezi

| Rolul dovezii | Loc de păstrare | Criteriu de revizie |
|---|---|---|
| Execuții complete, inclusiv eșecuri | Istorie externă a execuțiilor | Reper sursă, comandă, subiecte și rezultate native |
| Dovadă nativă selectată | Zona ignorată artifacts/reports/current | Revizia capturată și verdictul original |
| Cititor UI păstrat | Un cititor auditat per motor | Aceleași subiecte/stări în XML-ul nativ și raport |
| Înțelegerea Atlas | Un HTML per proiect în artifacts/atlas/current | Sursă/dovezi capturate și necunoscute explicite |

Păstrați separat fiecare execuție. [Ghidul ieșirilor](testing/Testing_Commands.md#output-and-evidence)
deține căile implicite; [contractul artefactelor](../artifacts/README.md#verification)
deține publicarea și verificările de consistență. Regăsirea Atlas ajută revizia
afirmațiilor despre sursă; regăsirea ori consistența reușită nu reprezintă o nouă execuție a testelor.

Convențiile de structură, fixture-uri și validări apar în [ghidul de proiectare a testelor](testing/Test_Design_Best_Practices.md).
