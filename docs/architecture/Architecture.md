<a id="framework-architecture"></a>
# Arhitectura framework-ului

Identifică modulul responsabil, apoi urmărește execuția API sau UI. POM-ul părinte construiește șapte module cu aceeași versiune.

<a id="module-ownership"></a>
## Responsabilitățile modulelor

Săgețile de compilare merg de la consumator la biblioteca declarată în POM. Core deține configurația, contractul UI și interfețele de raportare.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    API["atf-api"] -->|folosește| Core["atf-core"]
    PW["atf-playwright"] -->|folosește SPI| Core
    SE["atf-selenium"] -->|folosește SPI| Core
    Reporting["atf-reporting"] -->|folosește| Core
    Tests["atf-tests"] -->|folosește| API
    Tests -->|folosește| Core
```

<details>
<summary><strong>Legendă — dependențe de compilare</strong></summary>

- Fiecare săgeată indică o dependență directă de compilare în reactor.
- Tabelul arată dependențele private de verificare. Guvernanța folosește biblioteca partajată din afara reactorului.

</details>

| Modul | Responsabilitatea surselor |
|---|---|
| [atf-core](../../atf-core/README.md) | com.support, com.reporting neutru, com.ui neutru și UIActions |
| [atf-api](../../atf-api/README.md) | com.api: execuție REST Assured, ciclu de viață API și contractele răspunsului |
| [atf-playwright](../../atf-playwright/README.md) | com.ui.engine.playwright |
| [atf-selenium](../../atf-selenium/README.md) | com.ui.engine.selenium |
| [atf-reporting](../../atf-reporting/README.md) | Furnizori de raportare, adaptoare, ascultători, publicarea atașamentelor, audit de execuție și generatoare agregate |
| [atf-governance](../../atf-governance/README.md) | Reguli/helpere în main; teste de guvernanță adnotate și inventarul metodelor în test |
| [atf-tests](../../atf-tests/README.md) | Main: helpere de produs; test: aplicație și integrare între furnizori |

<details>
<summary><strong>Dependențe folosite doar în teste</strong></summary>

| Responsabil | Dependențe din reactor pentru verificare |
|---|---|
| atf-tests | Playwright, Selenium și Reporting |
| atf-governance | Core, API, Playwright, Selenium și Reporting |
| atf-reporting | Playwright și Selenium |
| JAR-ul de fixture-uri Core | API, Playwright, Selenium, Reporting, Governance și Tests |

Tabelul arată dependențele directe de test. Fixture-urile Core folosesc clasificatorul `tests` și tipul `test-jar`.

</details>

Vezi [responsabilitatea testelor](../testing/Module_Test_Ownership.md) pentru fixture-uri private și migrarea pachetelor.

<a id="provider-composition"></a>
## Compoziția furnizorilor

Inițializarea TestNG deleagă din BaseTestUI către DriverManager. Registrul selectează providerul cu Java ServiceLoader și `ui.engine`. Citirea trece prin UIActions către motorul firului curent.

```mermaid
%%{init: {"sequence":{"width":104,"height":46,"actorMargin":22,"messageMargin":15,"diagramMarginX":8,"diagramMarginY":8,"wrap":true,"mirrorActors":false}}}%%
sequenceDiagram
    participant Test as TestNG / test
    participant Core as Core
    participant Registry as Registru UI
    participant Adapter as Adaptor UI
    participant Browser as Browser
    Test->>Core: Pornește UI
    Core->>Registry: Alege motorul
    Registry->>Adapter: Creează sesiunea
    Adapter->>Browser: Deschide browserul
    Test->>Core: Citește text
    Core->>Adapter: Citește elementul
    Adapter->>Browser: Citește pagina
    Browser-->>Adapter: Text din pagină
    Adapter-->>Core: Valoare observată
    Core-->>Test: Returnează valoarea
    Core->>Adapter: Eliberează sesiunea
    Adapter->>Browser: Închide browserul
```

<details>
<summary><strong>Legendă — sesiunea browserului și observația</strong></summary>

- Săgețile continue sunt apeluri. Cele punctate returnează textul observat către test.
- Core deține inițializarea și închiderea. Adaptorul selectat deține resursele browserului; testul deține aserțiunea.

</details>

<details>
<summary><strong>Referințe — responsabilii ciclului UI</strong></summary>

- [Pregătirea și închiderea testului UI](../../atf-core/src/main/java/com/ui/runtime/BaseTestUI.java)
- [Motorul deținut de fir](../../atf-core/src/main/java/com/ui/runtime/DriverManager.java)
- [Observarea textului](../../atf-core/src/main/java/com/ui/support/actions/UiReadActions.java)

- [Selectarea providerului](../../atf-core/src/main/java/com/ui/engine/UiEngineRegistry.java)

</details>

Verificările exclusiv API folosesc [executorul de cereri](../../atf-api/src/main/java/com/api/client/execution/ApiRequestExecutor.java) din atf-api. Traseul UI deține sesiunea de browser. Ambele trasee pot folosi [contractul neutru de raportare](#reporting-and-evidence).

<a id="configuration-and-resources"></a>
<a id="configuration-and-source-ownership"></a>
## Configurație și responsabilitatea surselor

| Zonă | Responsabil | Regulă |
|---|---|---|
| Configurație la execuție | [ConfigManager](../../atf-core/src/main/java/com/support/config/ConfigManager.java) | Valori din classpath sau dintr-un fișier explicit; proprietățile JVM au prioritate |
| Fixture-uri și scheme de produs | atf-tests | Împachetate în `src/main/resources` |
| Intrări pentru testarea nativă | Modulul responsabil | XML-urile suitelor și inventarul metodelor rămân resurse de test |
| Guvernanță de sursă | Rădăcina reactorului și modulul responsabil | Rezolvă căile din arborele sursă respectiv |

<a id="observable-product-evidence"></a>
## Dovezi observabile ale produsului

[Verificările dovezilor de factură](../../atf-tests/src/test/java/com/ui/tests/component/InvoiceEvidenceContractTest.java)
protejează rândul exact al clientului observat în lista facturilor. Deschiderea
detaliilor cu un ID din răspunsul de creare necesită în continuare observarea
rândului corespunzător. Dovada stării admin consemnează selecția persistată după
redeschiderea paginii de editare și rândul comenzii corespunzătoare. Valoarea
persistată și eticheta sa vizibilă rămân observații separate.

[Verificările trimiterii înregistrării](../../atf-tests/src/test/java/com/ui/tests/component/RegistrationSubmissionContractTest.java)
protejează o singură trimitere a unei singure identități. Apelanții validează
rezultatul observat; o eroare de formular nu declanșează implicit un client înlocuitor.

<a id="reporting-and-evidence"></a>
## Raportare și dovezi

[atf-reporting](../../atf-reporting/README.md) deține integrarea Extent. Core deține tipurile neutre de raportare și puntea către TestNG.

| Intrare | Traseu | Ce se păstrează |
|---|---|---|
| Operații ReportLogger și StepLogger | [SPI-ul ReportingBackend](../../atf-core/src/main/java/com/reporting/spi/ReportingBackend.java) → [DefaultReportingBackend](../../atf-reporting/src/main/java/com/reporting/DefaultReportingBackend.java) prin ServiceLoader | Pașii și starea testului curent |
| Ciclul TestNG | [TestListener din Core](../../atf-core/src/main/java/com/reporting/listener/TestListener.java) → [ReportingTestListener](../../atf-reporting/src/main/java/com/reporting/listener/ReportingTestListener.java) | Verdictul și atașamentele proprii |

Registrele de execuție asociază capturile de ecran și atașamentele de stare finală cu testul. Generatorul agregat păstrează rezultate, totaluri, durate și dovezi alături de descriptorul furnizat de apelant.

Execuția obișnuită nu necesită rapoarte istorice sau fișiere de calibrare.
[Testare](../testing/Testing.md) distinge rezultatele native, acceptanța aplicației și inspecția
artefactelor. [Feedback-ul](../feedback/README.md) consemnează verificările incomplete
și corecțiile susținute de dovezi.

Vezi [responsabilitatea testelor și migrarea pachetelor](../testing/Module_Test_Ownership.md) pentru suita fiecărui modul, fixture-uri și limitele dependențelor.
