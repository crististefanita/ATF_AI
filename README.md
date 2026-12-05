<a id="atf--ui-and-api-test-automation"></a>
# ATF — automatizarea testelor UI și API

ATF este un framework Java modular pentru automatizarea testelor REST API și de browser. Consumatorul deține intenția testului, datele aplicației și rezultatul așteptat; bibliotecile furnizează execuția reutilizabilă, ciclul de viață și raportarea Extent opțională.

Playwright și Selenium implementează același contract UI. REST Assured are o cale API independentă de browser. Testele modulelor și guvernanța executabilă protejează aceste granițe și coerența documentației.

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
| Java + Maven | Compilare cu JDK 21; bibliotecile aplicației țintesc Java 11 | [Proiect părinte](pom.xml) |
| Governance Kit | Mecanisme comune pentru surse, documentație și dovezi | [Contractul bibliotecii](lib/README.md) · `compile` |
| TestNG | Suite, hook-uri de ciclu de viață, grupuri și aserțiuni | [atf-core](atf-core/README.md) |
| REST Assured | Execuție HTTP și contracte JSON Schema ale răspunsului | [atf-api](atf-api/README.md) |
| Playwright | Automatizare în browser prin contractul UI comun | [atf-playwright](atf-playwright/README.md) |
| Selenium WebDriver | Implementare alternativă a contractului UI în browser | [atf-selenium](atf-selenium/README.md) |
| ExtentReports | Rapoarte HTML și dovezi ale execuției | [atf-reporting](atf-reporting/README.md) · opțional |
| Mockito | Mock-uri pentru verificări izolate de componente | [Verificări pe module](docs/testing/Module_Test_Ownership.md) · `test` |
| ArchUnit | Limitele dependențelor compilate | [Guvernanță](atf-governance/README.md) · `test` |
| SpotBugs + PMD/CPD + Checkstyle | Descoperire locală opțională și auditabilă a calității codului | [Analiză statică](docs/quality/Static_Analysis.md) · compilare |
| JaCoCo | Acoperire opțională a liniilor și ramurilor pentru testele selectate | [Acoperire](docs/quality/Test_Coverage.md) · [Profil](pom.xml) · compilare |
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
- [Atlas](atf-atlas/README.md) rămâne exclusiv documentație, în afara reactorului.

</details>

<a id="how-a-check-runs"></a>
## Cum rulează o verificare

Un test furnizează date de intrare și un rezultat așteptat. Clientul API sau furnizorul de browser ales înregistrează observația; validatorii decid acceptanța. Un backend opțional de raportare păstrează dovezile ciclului de viață și diagnosticarea.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Runner["TestNG"] -->|selectează| Test["Test consumator"]
    Test -->|alege| Route["API sau UI"]
    Route -->|execută| Api["Execuție API"]
    Route -->|deleagă| Ui["Furnizor UI"]
    Runner -. ciclu de viață .-> Reporting["Backend raportare"]
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Săgețile continue arată calea contractului ales.
- Cele punctate arată raportarea opțională a ciclului de viață TestNG.
- Calea API nu pornește un browser; furnizorul UI se alege înainte de inițializare.
- Paginile și aserțiunile produsului aparțin consumatorului.
- [Arhitectura](docs/architecture/Architecture.md) explică detaliile contractelor.

</details>

<a id="how-to-choose-a-consumer-route"></a>
## Cum alegi calea consumatorului

- **API REST:** adaugă `atf-api`; baza și clientul API nu necesită un furnizor de browser.
- **UI în browser:** adaugă un adaptor și setează `ui.engine` înaintea inițializării TestNG. Folosește exemplul concret [Playwright](atf-playwright/README.md#consumer-example) sau [Selenium](atf-selenium/README.md#consumer-example).
- **Rapoarte Extent:** adaugă `atf-reporting` când consumatorul are nevoie de raportare HTML.

<a id="start"></a>
<a id="build-and-verify"></a>
## Construiește și verifică

Folosește un JDK 21 complet și Maven. Modulele aplicației țintesc Java 11; guvernanța țintește Java 21. Pregătește o copie izolată de validare conform [Dezvoltării](docs/testing/execution/Development.md), apoi rulează din rădăcina reactorului.

<details>
<summary><strong>Rulează selecțiile implicite, browser și agregare</strong></summary>

```powershell
mvn -B -ntp test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -Paggregate test
```

</details>

Selecția implicită rulează verificări native ale modulelor și regresiile existente de framework și guvernanță.

- Profilul browser selectează fixture-uri locale și necesită binare pregătite; profilul aggregate publică și dovezi Extent.
- [Testare](docs/testing/Testing.md) selectează limitele dovezilor și trimite către rețetele de execuție.
- Scenariile existente ale produsului rămân opționale; acest ghid nu adaugă scenarii.

<a id="configuration"></a>
<a id="consumer-migration"></a>
<a id="configure-and-migrate"></a>
## Configurează și migrează

[framework.properties](atf-core/src/main/resources/framework.properties) furnizează valorile implicite din classpath; proprietățile JVM le suprascriu individual. Proprietatea JVM `framework.properties` poate indica un fișier existent, deținut de consumator. Setează `ui.engine` și `reporting.engine`; [configurația Core](atf-core/README.md#configuration) enumeră opțiunile.

Înlocuiește vechiul `com.ai:test-framework` cu `com.ai:atf-core:1.0.0`, `com.ai:atf-api:1.0.0` pentru REST, adaptorul de browser necesar și opțional `com.ai:atf-reporting:1.0.0`. Fluxurile API nu au nevoie de browser sau modul de raportare. `atf-tests` conține verificările depozitului și fixture-urile produsului; nu este un API runtime pentru consumatori.


Pachetele Java folosesc acum com.api, com.ui, com.reporting, com.support și com.atf. Vezi [migrarea și responsabilitatea testelor](docs/testing/Module_Test_Ownership.md) pentru importuri, proprietari și limitele JAR-urilor.

<a id="maintenance-and-feedback"></a>
## Mentenanță și feedback

Începeți o schimbare în [registrul de feedback](docs/feedback/README.md): notați
lipsa observată, contractul așteptat și responsabilul. Inspectați codul actual
înainte de a alege corecția minimă suficientă. Închideți elementul după păstrarea
observației eșuate, a rezultatului corectat și a limitelor rămase.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Feedback["Lipsă observată"] -->|inspectează| Source["Responsabil actual"]
    Source -->|corectează| Change["Schimbare delimitată"]
    Change -->|verifică| Evidence["Dovezi native"]
    Evidence -->|actualizează| Feedback
```

<details>
<summary><strong>Legendă: ciclul de mentenanță</strong></summary>

- Elementul de feedback descrie o lipsă concretă; implementarea și POM-urile stabilesc responsabilitatea.
- Cea mai mică verificare relevantă de componentă sau guvernanță validează corecția.
- Rezultatele native și inspectarea rapoartelor generate susțin afirmații distincte; o verificare de sursă nu certifică comportamentul browserului.
- Deciziile stabile trec în ghidul responsabil; elementele încheiate ies din tabelul ToDo activ.

</details>

| Întrebare de revizie | Ghid responsabil |
|---|---|
| Ce este în așteptare și cum se închide? | [Feedback și criterii observabile](docs/feedback/README.md) |
| Cărui modul îi aparține un test? | [Responsabilitatea testelor](docs/testing/Module_Test_Ownership.md) · [Proiectarea testelor](docs/governance/guides/practices/Test_Design_Best_Practices.md) |
| Ce protejează codul și documentația? | [Politica de guvernanță](docs/governance/Code_And_Documentation_Policy.md) · [Indicații pentru eșecuri](docs/governance/guides/Failure_Diagnostics.md) |
| Cum se revizuiesc observațiile analizoarelor? | [Analiză statică auditabilă](docs/quality/Static_Analysis.md) |



<a id="read-by-task"></a>
## Citește în funcție de sarcină

| Nevoie | Continuă cu |
|---|---|
| Înțelegerea limitelor modulelor și furnizorilor | [Arhitectură](docs/architecture/Architecture.md) |
| Selectarea verificărilor și interpretarea dovezilor | [Testare](docs/testing/Testing.md) |
| Configurarea unui browser pentru consumator | [Playwright](atf-playwright/README.md) · [Selenium](atf-selenium/README.md) |
| Revizuirea unei schimbări de cod, test sau documentație | [Guvernanță](docs/governance/README.md) · [Indicii de depanare](docs/governance/guides/Failure_Diagnostics.md) |
| Înțelegerea contractelor detaliate de ciclu de viață UI/API | Arhitectura vie în [Markdown](docs/Living_Architecture_UI_API_doc_v1_0.md) · [HTML](docs/Living_Architecture_UI_API_doc_v1_0.html) |
| Trasarea capabilităților sau păstrarea rapoartelor | [Harta de acoperire Atlas](atf-atlas/Coverage_Map.md) · [Artefacte](artifacts/README.md) |
| Scrie un README sau o diagramă | [Bune practici pentru documentație](docs/governance/guides/practices/Documentation_Best_Practices.md) |
| Consultarea hărții complete a documentației | [Indexul documentației](docs/README.md) |
