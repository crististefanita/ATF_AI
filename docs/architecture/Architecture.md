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

Un test UI apelează Core prin [UIActions](../../atf-core/src/main/java/com/ui/support/actions/UIActions.java). Core păstrează un [UIEngine](../../atf-core/src/main/java/com/ui/engine/UIEngine.java) pentru firul curent. [Registrul](../../atf-core/src/main/java/com/ui/engine/UiEngineRegistry.java) folosește `ui.engine` și Java ServiceLoader pentru a alege [furnizorul](../../atf-core/src/main/java/com/ui/engine/UiEngineProvider.java) instalat.

Exemplul urmărește o singură citire. Observația din browser trece prin adaptorul selectat și prin Core înainte ca testul să o verifice.

```mermaid
%%{init: {"sequence":{"width":104,"height":52,"actorMargin":26,"messageMargin":16,"diagramMarginX":8,"diagramMarginY":8,"wrap":true,"mirrorActors":false}}}%%
sequenceDiagram
    participant Test as Test
    participant Core as Core
    participant Registry as Registru UI
    participant Adapter as Adaptor UI
    participant Browser as Browser
    Test->>Core: Pregătește UI
    Core->>Registry: Alege motorul
    Registry->>Adapter: Creează motorul
    Adapter->>Browser: Deschide sesiunea
    Test->>Core: Citește textul
    Core->>Adapter: Cere textul
    Adapter->>Browser: Citește elementul
    Browser-->>Adapter: Text din pagină
    Adapter-->>Core: Text
    Core-->>Test: Valoare observată
    Core->>Adapter: Închide motorul
```

<details>
<summary><strong>Legendă — inițializare, citire și închidere</strong></summary>

- Săgețile continue arată apeluri. Cele punctate întorc textul observat prin aceleași limite.
- Coloana adaptorului grupează furnizorul și motorul. Tipurile SDK rămân în modulul adaptorului.
- Core gestionează închiderea motorului. Testul consumator deține aserțiunea.

</details>

<details>
<summary><strong>Referințe — responsabilii ciclului UI</strong></summary>

- [Pregătirea și închiderea testului UI](../../atf-core/src/main/java/com/ui/runtime/BaseTestUI.java)
- [Motorul deținut de fir](../../atf-core/src/main/java/com/ui/runtime/DriverManager.java)
- [Observarea textului](../../atf-core/src/main/java/com/ui/support/actions/UiReadActions.java)

</details>

Verificările exclusiv API folosesc [executorul de cereri](../../atf-api/src/main/java/com/api/client/ApiRequestExecutor.java) din atf-api. Traseul UI deține sesiunea de browser. Ambele trasee pot folosi [contractul neutru de raportare](#reporting-and-evidence).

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
