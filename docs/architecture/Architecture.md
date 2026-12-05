<a id="framework-architecture"></a>
# Arhitectura framework-ului

<a id="module-ownership"></a>
## Responsabilitățile modulelor

[POM-ul părinte](../../pom.xml) coordonează șapte module cu aceeași versiune. Core deține configurarea comună, contractele UI și raportarea neutră. Bibliotecile API, browser și raportare depind de Core. Modulele de verificare separă helperele reutilizabile de clasele TestNG adnotate.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    API["atf-api"] -->|folosește| Core["atf-core"]
    PW["atf-playwright"] -->|implementează| Core
    SE["atf-selenium"] -->|implementează| Core
    Reporting["atf-reporting"] -->|folosește| Core
    Tests["atf-tests"] -->|folosește| API
    Tests -->|folosește| Core
    Tests -. test .-> PW
    Tests -. test .-> SE
    Tests -. test .-> Reporting
    Governance["atf-governance"] -. inspectează .-> Core
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Săgețile continue arată dependențe de compilare selectate.
- Săgețile punctate marcate test arată dependențe de verificare; săgeata guvernanței reprezintă inspecția surselor.
- Core nu expune tipuri din SDK-urile REST Assured, Playwright, Selenium sau Extent.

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

Pachetele elimină segmentele ai/core. Numele simple publice rămân, iar numele
complet calificate se schimbă. Proprietarii, scopurile și importurile definesc limitele.

<a id="provider-composition"></a>
## Compoziția furnizorilor

[UIEngine](../../atf-core/src/main/java/com/ui/engine/UIEngine.java)
este API-ul independent de browser. [UiEngineProvider](../../atf-core/src/main/java/com/ui/engine/UiEngineProvider.java)
este descoperit prin Java ServiceLoader. Setarea `ui.engine` selectează un furnizor
disponibil; JAR-ul adaptorului oferă implementarea și înregistrarea serviciului.
Tipurile SDK-ului de browser rămân în modulul adaptorului responsabil.

Core gestionează și ReportLogger, TestStatus, StepLogger și
[SPI-ul ReportingBackend](../../atf-core/src/main/java/com/reporting/spi/ReportingBackend.java).
Modulul de raportare oferă
[DefaultReportingBackend](../../atf-reporting/src/main/java/com/reporting/DefaultReportingBackend.java)
prin ServiceLoader. Fațada de compatibilitate
[TestListener](../../atf-core/src/main/java/com/reporting/listener/TestListener.java)
din Core transmite evenimentele TestNG către
[ReportingTestListener](../../atf-reporting/src/main/java/com/reporting/listener/ReportingTestListener.java)
concret al implementării. Integrarea Extent aparține atf-reporting;
clasele de bază Core nu declară un ascultător de raportare al unui furnizor.

```mermaid
sequenceDiagram
    %%{init: {"sequence":{"width":80,"actorMargin":16,"messageMargin":22,"diagramMarginX":8,"diagramMarginY":8,"wrap":true,"mirrorActors":false}}}%%
    participant Test as Test
    participant Core as Core
    participant Registry as Registru UI
    participant Adapter as Furnizor UI
    participant Browser as Browser
    participant Listener as Listener
    participant Reports as Rapoarte
    Test->>Core: Pornește testul și solicită sesiunea UI
    Core->>Registry: Rezolvă motorul configurat
    Registry->>Adapter: Creează motorul neutru
    Adapter->>Browser: Deschide sesiunea
    Test->>Core: Execută pași UI sau API
    Core->>Adapter: Deleagă acțiunea UI
    Adapter->>Browser: Acționează și citește dovezile
    Browser-->>Test: Stare observată
    Core->>Reports: Publică pașii prin SPI-ul de raportare
    Listener->>Reports: Publică rezultatul ciclului de viață și atașamentele
    Core->>Adapter: Închide sesiunea UI
    Listener->>Reports: Finalizează și scrie complet execuția
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Săgețile continue arată apeluri sau publicări direcționate; cea punctată întoarce o stare observată.
- Secvența arată limitele responsabilităților, fără să enumere fiecare apel TestNG.

</details>

| ID actor | Responsabilitate reală |
|---|---|
| `Test` | Testul consumatorului și fixture-ul de produs |
| `Core` | Ciclul de viață și pașii Core |
| `Registry` | UiEngineRegistry rezolvă UiEngineProvider configurat |
| `Adapter` | Furnizorul UIEngine instalat selectat și adaptorul său de browser |
| `Browser` | Sesiunea de browser și aplicația țintă |
| `Listener` | ReportingTestListener oferit de atf-reporting |
| `Reports` | ReportingBackend oferit de atf-reporting |

Ascultătorul și implementarea raportării sunt oferite de atf-reporting. Execuția
exclusiv API folosește infrastructura API Core fără o sesiune de browser.

<a id="configuration-and-resources"></a>
## Configurație și resurse

[ConfigManager](../../atf-core/src/main/java/com/support/config/ConfigManager.java)
încarcă valorile implicite Core din classpath sau un fișier selectat explicit.
Proprietățile JVM suprascriu setări individuale. Consumatorii trebuie să rezolve
resursele împachetate din classpath; locațiile surselor servesc guvernanței dezvoltării.

Sursele de producție aparțin arborelui src/main al fiecărei biblioteci. Ambele module de verificare împachetează helperele din src/main/java și păstrează clasele adnotate în src/test/java. Datele de produs și schemele aparțin atf-tests/src/main/resources; suitele XML și inventarul metodelor rămân resurse de test.
Guvernanța care citește surse rezolvă rădăcina reactorului și modulul responsabil,
fără să presupună că directorul curent al procesului conține un singur arbore src.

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

[atf-reporting](../../atf-reporting/README.md) transformă operațiile neutre de raportare
în Extent. Registrele de execuție leagă capturile și atașamentele stării
finale de testul corect. Generatoarele agregate păstrează rezultatele executate,
numărătorile, temporizarea și dovezile de execuție cu un descriptor gestionat de apelant.

Execuția obișnuită nu necesită rapoarte istorice sau fișiere de calibrare.
[Testare](../testing/Testing.md) distinge rezultatele native, acceptanța aplicației și inspecția
artefactelor. [Feedback-ul](../feedback/README.md) consemnează verificările incomplete
și corecțiile susținute de dovezi.

Vezi [responsabilitatea testelor și migrarea pachetelor](../testing/Module_Test_Ownership.md) pentru suita fiecărui modul, fixture-uri și limitele dependențelor.
