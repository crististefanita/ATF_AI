<a id="module-test-ownership-and-package-migration"></a>
# Responsabilitatea testelor pe module și migrarea pachetelor

<a id="responsibilities"></a>
## Responsabilități

Fiecare bibliotecă își verifică propriile contracte. Modulul aplicației păstrează
helperele produsului, componentele și scenariile existente. Guvernanța deține
inspecția reactorului și comparațiile dintre adaptoarele instalate.

Modulul aplicației folosește numai familiile com.api și com.ui în main și test.
[Harta pachetelor](../../atf-tests/README.md#package-map) separă suportul produsului
de verificările lui. Suitele native încarcă numai adaptorul propriu; registrul
complet și comparațiile dintre furnizori sunt verificate în guvernanță.

<a id="detailed-module--test-level-matrix"></a>
## Matrice detaliată modul × nivel de test

✅ marchează un caz executabil declarat în [profilul local](../../config/atf-native-test-matrix.json). Marcajul descrie selecția. Rezultatele rulărilor se păstrează în recipisele native.

| Modul Maven | Unitar | Componentă | Integrare | E2E | Limită principală de verificare |
|---|---|---|---|---|---|
| [`atf-core`](../../atf-core/pom.xml) | ✅ | ✅ | — | — | Registrul furnizorilor și ciclul de viață independent de randare. |
| [`atf-api`](../../atf-api/pom.xml) | — | ✅ | — | — | Contracte de transport și execuție locală prin suita API nativă. |
| [`atf-playwright`](../../atf-playwright/pom.xml) | — | ✅ | ✅ | — | Contractele furnizorului și trafic real în browser pe pagini locale. |
| [`atf-selenium`](../../atf-selenium/pom.xml) | — | ✅ | ✅ | — | Contractele furnizorului și trafic real în browser pe pagini locale. |
| [`atf-reporting`](../../atf-reporting/pom.xml) | — | ✅ | ✅ | — | Ajustarea Extent și auditul execuției față de inventarul nativ TestNG. |
| [`atf-governance`](../../atf-governance/pom.xml) | — | ✅ | — | — | Limitele surselor și decizii de guvernanță verificate independent. |
| [`atf-tests`](../../atf-tests/pom.xml) | — | ✅ | ✅ | ✅ | Contracte ale produsului, selectori în browser pe pagini locale și înregistrare explicită în aplicația publicată. |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Libraries["Contractele bibliotecilor"] -->|verifică| Owned["Suite deținute de module"]
    Application["Aplicație și verificări ale selectorilor produsului"] -->|verifică| Product["Selecții atf-tests"]
    Governance["Guvernanța reactorului"] -->|inspectează| Sources["Toate sursele și documentele"]
```

<details>
<summary><strong>Legendă: responsabilitatea verificării și dovada</strong></summary>

- Săgețile arată responsabilitatea verificării.
- Rezultatele locale unei biblioteci protejează contractele declarate; componentele produsului și verificările dintre furnizori au subiecte distincte.
- Scenariile existente ale aplicației rămân selecții opționale explicite.

</details>

<a id="evidence-by-selection"></a>
## Dovezi pentru fiecare selecție

| Selecție | Unde o rulezi | Ce inspectezi |
|---|---|---|
| Unitar sau componentă | [Profilul local](Testing.md#standalone-selection-and-receipts) sau suita nativă a modulului | Cazul și verdictul din XML-ul Surefire original. Inspectează Extent dacă suita publică raportul. |
| Integrare în browser | [Comenzile pentru browser](execution/Testing_Commands.md#selective-checks) ale modulului | Rezultatele native și dovezile din browser asociate aceluiași caz. |
| Parcurs în aplicația publicată | [Acceptanța aplicației](Testing.md#application-acceptance) cu o țintă explicită | Cazul, ținta și verdictul nativ. Consultă dovezile parcursului dacă au fost publicate. |
| Guvernanță bilingvă | [Calificarea perechii](../governance/Readme_Editions.md#paired-edition-qualification) | Cele două commituri, inventarul claselor și XML-ul original din recipisa de calificare. |

<a id="source-and-artifact-boundaries"></a>
## Limitele surselor și artefactelor

Modulele runtime păstrează codul de producție în main și verificările private în
test. Fixture-urile se mută împreună cu testele și rămân în afara JAR-urilor de
producție. Modulul aplicației împachetează helperele produsului din main;
testele adnotate rămân în test. Guvernanța împachetează regulile reutilizabile
din main și testele lor din test.

Raportarea deține subiecte API/UI doar cu metadate pentru fixture-urile sale.
Subiectul UI păstrează spațiul de nume UI reprezentat, astfel încât gruparea pe
pachete și etichetele semantice sunt verificate fără clase de test adnotate ale aplicației sau API-ului.

Etichetele rapoartelor urmează exact spațiile de nume actuale. Verificarea Core
exclude spațiile UI, API, raportare și guvernanță; fixture-urile aplică aceeași regulă.

Core atașează clasificatorul tests la process-test-classes. Celelalte module
consumă acest JAR numai cu tipul test-jar și scopul test; Mockito rămâne în
scopul test. Astfel partajăm helperele pentru surse și observații fără o
dependență înapoi spre guvernanță sau modulul aplicației.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Core["JAR-ul de producție Core"] -->|furnizează| Consumer["Consumator runtime"]
    Fixtures["Clasificatorul tests din Core"] -. scop test .-> Checks["Verificări deținute de module"]
    Checks -->|înregistrează| Results["Rezultate native originale"]
```

<details>
<summary><strong>Legendă: classpath pentru execuție și verificare</strong></summary>

- Săgeata continuă de execuție reprezintă o dependență normală de bibliotecă.
- Săgeata punctată există numai la verificare.
- JAR-ul de test partajat conține atât clasele de test Core, cât și fixture-uri; suitele explicite ale proprietarilor împiedică executarea implicită a acelor clase dependente în alt modul.

</details>

<a id="selection-and-reporting"></a>
## Selecție și raportare

Fiecare modul declară o suită implicită explicită și propria proprietate pentru
selectarea suitei. Subseturile API și reporting stau la proprietar; selecțiile
browser aparțin adaptoarelor, raportării și verificărilor selectorilor produsului. Construirea implicită
din rădăcină rulează o singură dată selecțiile locale și păstrează rezultate pe module.

Profilul aggregate aparține acum modulului reporting. Raportul său Extent acoperă
selecția locală a modulului reporting. Nu reprezintă întregul reactor; rapoartele
Surefire originale rămân dovada celorlalți proprietari. Vezi
[rețetele de execuție](execution/Testing_Commands.md) pentru selecțiile exacte.

<a id="verification-package-map"></a>
## Harta pachetelor de verificare

Pachetele descriu responsabilitatea; rădăcinile sursă descriu publicarea și execuția.
Verificările private urmează familia bibliotecii. Testele furnizorilor pot rămâne
în pachetul implementării pentru accesul package-private, fără lărgirea API-urilor.

| Proprietar | Pachete de verificare privată | Sursă reprezentativă |
|---|---|---|
| atf-core | com.support, com.ui neutru, com.reporting | [Contractul configurării](../../atf-core/src/test/java/com/support/config/ConfigManagerFileContractTest.java) |
| atf-api | com.api.contract | [Contractul execuției API](../../atf-api/src/test/java/com/api/contract/ApiCoreExecutionArchitectureContractTest.java) |
| atf-playwright | com.ui.engine.playwright | [Contractul furnizorului](../../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightProviderTest.java) |
| atf-selenium | com.ui.engine.selenium | [Contractul motorului intern](../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumEngineInternalContractTest.java) |
| atf-reporting | com.reporting.contract; com.reporting nativ | [Contractul publicării](../../atf-reporting/src/test/java/com/reporting/contract/regression/RuntimeAuditPublisherCoordinatorContractTest.java) |
| atf-governance | com.atf.governance și subgrupul ui | [Regula limitei UI](../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineBoundaryContractTest.java) |
| atf-tests | com.api.tests și com.ui.tests | [Harta pachetelor aplicației](../../atf-tests/README.md#package-map) |

Raportarea are o singură excepție precisă:
[UiReportSubject](../../atf-reporting/src/test/java/com/ui/tests/reporting/UiReportSubject.java),
exclusiv metadate, reprezintă ciclul UI pentru componentele raportării. Nu conține
teste executabile. Excepția nu permite alte clase UI sau metode adnotate în raportare.
Fixture-urile private Core rămân în clasificatorul său de test; consumatorii runtime
nu le primesc printr-o dependență obișnuită.

VERIFICATION-NAMESPACE verifică familia modulului și limitele pachetelor, inclusiv
prefixele asemănătoare. TESTS-NAMESPACE păstrează cele două familii ale aplicației.
Diagnosticarea trimite aici cu indicații de reparare; potrivirea pachetului nu
înlocuiește proprietarul revizuit, selecția suitei sau inspecția claselor împachetate.

Etichetele actuale recunosc subiectele API/UI/raportare/suport aliniate și păstrează
namespace-urile istorice. Metadatele sintetice au identitate sursă explicită;
nicio înregistrare nativă capturată nu este redenumită. Verificările sursei rezolvă
clase exacte, fără ghicirea proprietarului dintr-un prefix vechi.

<a id="application-test-subjects"></a>
## Subiectele testelor aplicației

Cerința TEST-OWNER-001: atf-tests deține comportamente ale produsului. Testele
adnotate folosesc un tip main al aplicației: model, pagină, serviciu sau suport.
Guvernanța respinge contracte numai de framework, chiar după redenumire; importurile
nefolosite, comentariile și șirurile demonstrative nu dovedesc subiectul.
Referința este un criteriu structural necesar; revizuiește și sensul aserțiunilor.

| Subiect | Proprietar | Verificare existentă |
|---|---|---|
| Acțiuni și audit neutru | Core | [Acțiuni](../../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java) |
| Locatori și răspunsuri Selenium | Selenium | [Browser](../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java) |
| Locatori și răspunsuri Playwright | Playwright | [Browser](../../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightBrowserContractTest.java) |
| Compatibilitate și descoperire | Guvernanță | [Registru](../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineRegistryContractTest.java) |
| Selectori ai paginilor produsului | atf-tests | [Facturi](../../atf-tests/src/test/java/com/ui/tests/component/InvoiceSelectorContractTest.java) |

Metodele API lifecycle folosesc GoRest și tipurile produsului; rămân în atf-tests.
Cele 11 invocări browser existente sunt repartizate 5 Selenium, 4 Playwright și
2 pentru selectorii produsului. Două metode parametrizate au acum intrări proprii
în fiecare adaptor; nu sunt scenarii noi. Inventarul are 631 de metode și 122
proprietari, inclusiv două teste noi de guvernanță și două de viață a fixture-ului.

<a id="java-package-migration"></a>
## Migrarea pachetelor Java

| Spațiu de nume anterior | Spațiu de nume curent |
|---|---|
| com.ai.api.core | com.api |
| com.ai.ui.core | com.ui |
| com.ai.core.reporting | com.reporting |
| com.ai.core.support | com.support |
| com.ai.atf.core | com.atf |
| com.ai.atf.governance | com.atf.governance |

Elimină segmentele exacte ai/core din toate pachetele Java proprii, inclusiv
cele de suport imbricate. Actualizează împreună importurile, numele reflective,
descriptorii de servicii și selecțiile explicite. Numele simple publice și
comportamentul rămân; numele complet calificate se schimbă, iar consumatorii trebuie recompilați.

Coordonatele Maven rămân com.ai:artifact:1.0.0, iar cheile de configurare își
păstrează contractele. Construiește și instalează Core/API din același checkpoint
validat când actualizezi depozitul local al unui consumator extern.

Checkpoint-ul anterior al pachetelor fixa 585 de metode existente: toate cele 561 de
metode fixate anterior, cu numele migrate, plus 24 de metode native existente.
Este extinderea inventarului, fără funcționalități suplimentare de test sau execuție E2E.

Rapoartele istorice își păstrează clasele și hash-urile capturate. Componentele
de audit acceptă subiecte istorice sau curente coerente și resping identități
amestecate; o înregistrare originală nu este rescrisă ca să semene cu o rulare nouă.

<a id="coherent-artifact-versions"></a>
## Versiuni coerente ale artefactelor

Fiecare modul moștenește com.ai:atf-parent la versiunea declarată a reactorului.
O versiune explicită a modulului trebuie să corespundă. Dependențele interne
folosesc versiunea gestionată, versiunea literală a reactorului, project.version
sau pom.version; gestionarea dependențelor și profilurile inactive respectă aceeași aliniere.

Clasificatorul tests din Core folosește același checkpoint și apare cel mult o
dată pe context de dependențe. Verificările de proprietar și versiune se completează:
scopul test nu face compatibil un JAR de fixture-uri vechi cu versiunea Core actuală.

| Verificare | Dovadă și limită |
|---|---|
| Guvernanța surselor | Respinge părinți/versiuni declarate nealiniate, inclusiv profiluri și dependențe gestionate |
| Împachetare | Inspectează JAR-urile reale de producție și test, inclusiv resursele împachetate |
| Consumator extern | Rezolvă fără părintele ATF și exercită conținutul efectiv Core/API |

Aceeași versiune Maven nu dovedește singură conținut local identic.
Reconstruiește părintele, Core și API dintr-un singur checkpoint validat;
compară conținutul rezolvat de consumator cu pachetele acceptate. Împachetarea
cu skipTests pregătește producătorul, fără să reprezinte altă execuție de teste.

Reperul stratului de validare păstrează metodele anterioare și adaugă patru contraexemple API locale și o metodă de guvernanță. Validatorii produsului și oracolele contractelor aparțin helperelor din main; cazurile adnotate păstrează orchestrarea și dublurile private. Vezi [limitele validării](../governance/guides/practices/Test_Design_Best_Practices.md#application-validation-layer).
