<a id="atf--ui-and-api-test-automation"></a>
# ATF — automatizarea testelor UI și API

ATF este un framework Java modular pentru automatizarea testelor API REST și UI în browser. REST Assured susține verificările API, iar Playwright sau Selenium furnizează motorul de browser. Ciclul de viață TestNG, rapoartele HTML Extent opționale și guvernanța executabilă mențin coerente dovezile execuției, codul și documentația.

<a id="at-a-glance"></a>
## Pe scurt

Cele șapte module separă contractele reutilizabile, execuția, raportarea și verificarea. Testele aplicației compun aceste biblioteci; guvernanța protejează granițele lor.

| Modul | Responsabilitate |
|---|---|
| [atf-core](atf-core/README.md) | Configurare, contracte UI, ciclu de viață și SPI de raportare |
| [atf-api](atf-api/README.md) | Execuție REST Assured reutilizabilă, reîncercări și aserțiuni ale răspunsului |
| [atf-playwright](atf-playwright/README.md) | Implementarea contractului UI prin Playwright |
| [atf-selenium](atf-selenium/README.md) | Implementarea contractului UI prin Selenium |
| [atf-reporting](atf-reporting/README.md) | Adaptoare de raportare TestNG și publicare agregată |
| [atf-governance](atf-governance/README.md) | Reguli pentru surse, dependențe și documentație, cu contracte independente |
| [atf-tests](atf-tests/README.md) | Helpere, componente ale produsului și scenarii existente |

<a id="technology-stack"></a>
<details>
<summary><strong>Tehnologii — execuție, raportare și verificare</strong></summary>

| Tehnologie | Rol în ATF | Responsabil / utilizare |
|---|---|---|
| Java + Maven | Biblioteci reutilizabile și compilare în șapte module | [Proiect părinte](pom.xml) |
| TestNG | Suite, hook-uri de ciclu de viață, grupuri și aserțiuni | [atf-core](atf-core/README.md) |
| REST Assured | Execuție HTTP și contracte JSON Schema ale răspunsului | [atf-api](atf-api/README.md) |
| Playwright | Automatizare în browser prin contractul UI comun | [atf-playwright](atf-playwright/README.md) |
| Selenium WebDriver | Implementare alternativă a contractului UI în browser | [atf-selenium](atf-selenium/README.md) |
| ExtentReports | Rapoarte HTML și dovezi ale execuției | [atf-reporting](atf-reporting/README.md) · opțional |
| Mockito | Mock-uri pentru verificări izolate de componente | [Verificări pe module](docs/Module_Test_Ownership.md) · `test` |
| ArchUnit | Limitele dependențelor compilate | [Guvernanță](atf-governance/README.md) · `test` |
| SpotBugs + PMD/CPD + Checkstyle | Descoperire locală opțională și auditabilă a calității codului | [Analiză statică](docs/Static_Analysis.md) · compilare |
| Gson | Date JSON pentru API și parsarea logurilor Selenium | [API](atf-api/README.md) · [Selenium](atf-selenium/README.md) |
| SnakeYAML Engine | Metadatele contractelor YAML ale framework-ului | [Suport Core](atf-core/src/main/java/com/support/README.md) |
| Lombok | Generare de cod în timpul compilării | [Configurarea compilatorului](pom.xml) · `provided` |
| SLF4J | Diagnosticarea bibliotecilor și implementarea jurnalizării la execuție | [atf-core](atf-core/README.md) |
| Markdown + Mermaid | Ghidurile proiectului și diagrame de arhitectură | [Documentație](docs/README.md) |
| Node.js | Verificarea randării documentației și mentenanța Atlas | [Verificări de randare](atf-governance/tools/readme-rendering.mjs) · [Utilitare Atlas](tools/verify-atlas.mjs) · mentenanță |

Identitate build: `com.ai:atf-parent:1.0.0`. Versiunile dependențelor și plugin-urilor
aparțin [părintelui](pom.xml) și POM-urilor modulelor. Node.js rulează utilitare independente de mentenanță.

</details>

<a id="the-design-in-one-view"></a>
## Designul într-o singură imagine

Core oferă configurarea, contractele UI și interfețele neutre de raportare. Execuția API, implementările de browser și publicarea HTML au responsabili separați; verificările de guvernanță protejează aceste limite.

```mermaid
flowchart LR
    API["atf-api"] --> Core["atf-core"]
    PW["atf-playwright"] --> Core
    SE["atf-selenium"] --> Core
    Reporting["atf-reporting"] --> Core
    Tests["atf-tests"] --> API
    Tests --> Core
    Tests -. test .-> PW
    Tests -. test .-> SE
    Tests -. test .-> Reporting
    Governance["atf-governance"] -. inspectează .-> Core
```

<details>
<summary>Legendă: relații și limita dovezii</summary>

Săgețile continue arată dependențe de compilare selectate. Săgețile punctate marcate test arată dependențe de verificare; săgeata guvernanței reprezintă inspecția surselor.

Core nu expune tipuri din SDK-urile REST Assured, Playwright, Selenium sau Extent. [Atlas](atf-atlas/README.md) rămâne exclusiv documentație, în afara reactorului.

</details>

<a id="how-a-check-runs"></a>
## Cum rulează o verificare

Un test furnizează date de intrare și un rezultat așteptat. Clientul API sau furnizorul de browser ales înregistrează observația; validatorii decid acceptanța. Un backend opțional de raportare păstrează dovezile ciclului de viață și diagnosticarea.

```mermaid
flowchart LR
    Runner["TestNG"] --> Test["Test consumator"]
    Test --> Route["API sau UI"]
    Route --> Api["Execuție API"]
    Route --> Ui["Furnizor UI"]
    Runner -. ciclu de viață .-> Reporting["Backend raportare"]
```

<details>
<summary>Legendă: relații și limita dovezii</summary>

Săgețile continue arată calea contractului ales. Cele punctate arată raportarea opțională a ciclului de viață TestNG. Calea API nu pornește un browser; furnizorul UI se alege înainte de inițializare. Paginile și aserțiunile produsului aparțin consumatorului. [Arhitectura](docs/Architecture.md) explică detaliile contractelor.

</details>

<a id="how-to-choose-a-consumer-route"></a>
## Cum alegi calea consumatorului

- **API REST:** adaugă `atf-api`; baza și clientul API nu necesită un furnizor de browser.
- **UI în browser:** adaugă un adaptor și setează `ui.engine` înaintea inițializării TestNG. Folosește exemplul concret [Playwright](atf-playwright/README.md#consumer-example) sau [Selenium](atf-selenium/README.md#consumer-example).
- **Rapoarte Extent:** adaugă `atf-reporting` când consumatorul are nevoie de raportare HTML.

<a id="start"></a>
<a id="build-and-verify"></a>
## Construiește și verifică

Folosește JDK 17+ și Maven; rezultatul țintește Java 11. Pregătește o copie izolată de validare conform [Dezvoltării](docs/Development.md), apoi rulează din rădăcina reactorului.

<details>
<summary>Rulează selecțiile implicite, browser și agregare</summary>

```powershell
mvn -B -ntp test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -Paggregate test
```

</details>

Selecția implicită rulează verificări native ale modulelor și regresiile existente de framework și guvernanță.

- Profilul browser selectează fixture-uri locale și necesită binare pregătite; profilul aggregate publică și dovezi Extent.
- [Testare](docs/Testing.md) descrie precondițiile, comenzile selective și limitele dovezilor.
- Scenariile existente ale produsului rămân opționale; acest ghid nu adaugă scenarii.

<a id="configuration"></a>
<a id="consumer-migration"></a>
<a id="configure-and-migrate"></a>
## Configurează și migrează

[framework.properties](atf-core/src/main/resources/framework.properties) furnizează valorile implicite din classpath; proprietățile JVM le suprascriu individual. Proprietatea JVM `framework.properties` poate indica un fișier existent, deținut de consumator. Setează `ui.engine` și `reporting.engine`; [configurația Core](atf-core/README.md#configuration) enumeră opțiunile.

Înlocuiește vechiul `com.ai:test-framework` cu `com.ai:atf-core:1.0.0`, `com.ai:atf-api:1.0.0` pentru REST, adaptorul de browser necesar și opțional `com.ai:atf-reporting:1.0.0`. Fluxurile API nu au nevoie de browser sau modul de raportare. `atf-tests` conține verificările depozitului și fixture-urile produsului; nu este un API runtime pentru consumatori.


Pachetele Java folosesc acum com.api, com.ui, com.reporting, com.support și com.atf. Vezi [migrarea și responsabilitatea testelor](docs/Module_Test_Ownership.md) pentru importuri, proprietari și limitele JAR-urilor.

<a id="read-by-task"></a>
## Citește în funcție de sarcină

| Nevoie | Continuă cu |
|---|---|
| Înțelegerea limitelor modulelor și furnizorilor | [Arhitectură](docs/Architecture.md) |
| Selectarea verificărilor și interpretarea dovezilor | [Testare](docs/Testing.md) |
| Configurarea unui browser pentru consumator | [Playwright](atf-playwright/README.md) · [Selenium](atf-selenium/README.md) |
| Revizuirea unei schimbări de cod, test sau documentație | [Guvernanță](docs/governance/README.md) · [Indicii de depanare](docs/governance/Failure_Diagnostics.md) |
| Înțelegerea contractelor detaliate de ciclu de viață UI/API | Arhitectura vie în [Markdown](docs/Living_Architecture_UI_API_doc_v1_0.md) · [HTML](docs/Living_Architecture_UI_API_doc_v1_0.html) |
| Trasarea capabilităților sau păstrarea rapoartelor | [Harta de acoperire Atlas](atf-atlas/Coverage_Map.md) · [Artefacte](artifacts/README.md) |
| Consultarea hărții complete a documentației | [Indexul documentației](docs/README.md) |
