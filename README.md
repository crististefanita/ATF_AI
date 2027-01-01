<a id="atf--ui-and-api-test-automation"></a>
# ATF — automatizarea testelor UI și API

ATF este un framework Java modular pentru teste REST API și de browser. Testele definesc cazul și rezultatul așteptat. Framework-ul execută cereri sau acțiuni în browser și poate publica dovezi Extent.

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
| [atf-governance](atf-governance/README.md) | Reguli pentru surse, dependențe și documentație, cu contracte independente. [Linkuri lipsă și proba remedierii](docs/governance/guides/Failure_Diagnostics.md#message-structure) · [Erori Git în audit](docs/quality/Static_Analysis.md#git-audit-process-failures) |
| [atf-tests](atf-tests/README.md) | Helpere, componente ale produsului și scenarii existente |

[Raport de analiză lipsă](docs/quality/Static_Analysis.md#missing-fresh-analyzer-report)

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

<a id="how-a-check-runs"></a>
## Cum rulează o verificare

Cazul de test stabilește rezultatul așteptat. Clientul API sau browserul ales furnizează observația. Comparația dintre ele determină verdictul testului.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Test["Caz TestNG"] -->|rulează| Action["API sau UI"]
    Action -->|observă| Comparison["Comparație"]
    Comparison -->|decide| Verdict["Verdict nativ"]
    Comparison -->|se explică în| Report["Extent HTML"]
```

<details>
<summary><strong>Legendă — verdict și raport</strong></summary>

- Testul stabilește valorile așteptate. Clientul sau adaptorul furnizează observația.
- TestNG consemnează verdictul. Listenerul opțional Extent îl prezintă împreună cu pașii și informațiile de diagnostic.

</details>

<details>
<summary><strong>Referințe — verificări și raportare</strong></summary>

[Alege limita dovezii](docs/testing/ATF_TestingStrategy.md#choose-the-proof-boundary) · [Listener Extent](atf-reporting/src/main/java/com/reporting/listener/ReportingTestListener.java)

</details>

<a id="the-design-in-one-view"></a>
## Designul într-o singură imagine

Core furnizează configurația, contractele UI și interfețele de raportare. Adaptoarele de browser implementează contractul UI. Vezi [responsabilitatea modulelor](docs/architecture/Architecture.md#module-ownership) pentru scopurile dependențelor și [Atlasul](atf-atlas/README.md) pentru harta proiectului.

<a id="how-to-choose-a-consumer-route"></a>
## Cum alegi calea consumatorului

- **API REST:** adaugă `atf-api`; baza și clientul API nu necesită un furnizor de browser.
- **UI în browser:** adaugă un adaptor și setează `ui.engine` înaintea inițializării TestNG. Folosește exemplul concret [Playwright](atf-playwright/README.md#consumer-example) sau [Selenium](atf-selenium/README.md#consumer-example).
- **Rapoarte Extent:** adaugă `atf-reporting` când consumatorul are nevoie de raportare HTML.

<a id="start"></a>
<a id="build-and-verify"></a>
## Construiește și verifică

Folosește un JDK 21 complet și Maven. Modulele aplicației țintesc Java 11,
iar guvernanța țintește Java 21. Pregătește o copie izolată de validare
conform ghidului de [dezvoltare](docs/testing/execution/Development.md) și
rulează din rădăcina reactorului.

- **Implicit** rulează verificările native ale modulelor și regresiile existente
  ale frameworkului și ale guvernanței.
- **Browser** rulează fixture-urile locale cu binarele de browser pregătite.
- **Agregat** generează raportul Extent HTML pentru selecția locală de raportare.

<details>
<summary><strong>Rulează selecțiile implicite, browser și agregare</strong></summary>

```powershell
mvn -B -ntp test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -Paggregate test
```

</details>

Consultă [strategia de testare](docs/testing/ATF_TestingStrategy.md) pentru
limita dovezii și rețeta de execuție.
[Verifică recipisa rulării](docs/testing/execution/Testing_Commands.md#verify-run-evidence)
pentru a confirma integritatea și selecția exactă. Scenariile existente ale
produsului cer selectare explicită.

<a id="configuration"></a>
<a id="consumer-migration"></a>
<a id="configure-and-migrate"></a>
## Configurează și migrează

[framework.properties](atf-core/src/main/resources/framework.properties)
oferă valorile implicite din classpath. Indică un fișier existent prin
proprietatea JVM `framework.properties` pentru a folosi valorile implicite
ale consumatorului. Proprietățile JVM individuale suprascriu valorile
implicite.

Alege `ui.engine` și `reporting.engine` conform
[configurației Core](atf-core/README.md#configuration).

Înlocuiește vechiul `com.ai:test-framework` cu `com.ai:atf-core:1.0.0`.
Pentru REST, folosește `com.ai:atf-api:1.0.0` împreună cu Core. Adaugă un
adaptor de browser pentru UI și, opțional, `com.ai:atf-reporting:1.0.0`
pentru Extent.

Fluxurile API pot rula doar cu artefactele Core și API.
`atf-tests` conține verificările depozitului și fixture-urile produsului
pentru verificarea internă.

Actualizează importurile, după caz, la com.api, com.ui, com.reporting,
com.support și com.atf. Consultă [migrarea și responsabilitatea testelor](docs/testing/Module_Test_Ownership.md)
pentru importuri, responsabili și limitele JAR-urilor.

<a id="maintenance-and-feedback"></a>
## Mentenanță și feedback

Începeți o schimbare în [registrul de feedback](docs/feedback/README.md): notați
lipsa observată, contractul așteptat și responsabilul. Inspectați codul actual
înainte de a alege corecția minimă suficientă. Închideți elementul după păstrarea
observației eșuate, a rezultatului corectat și a limitelor rămase.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Feedback["Lipsă observată"] -->|inspectează| Source["Responsabil"]
    Source -->|corectează| Change["Corecție delimitată"]
    Change -->|verifică| Evidence["Dovezi native"]
    Evidence -->|actualizează| Feedback
```

<details>
<summary><strong>Legendă — ciclul de mentenanță</strong></summary>

- Feedback-ul descrie lipsa. Sursa și POM-urile identifică responsabilul.
- Alege verificarea potrivită afirmației. Rezultatele native și rapoartele randate susțin afirmații distincte.
- Păstrează dovezile. Documentează contractul la responsabil și închide punctul activ.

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
| Selectarea verificărilor și interpretarea dovezilor | [Testare](docs/testing/ATF_TestingStrategy.md) · [Rularea verificărilor](docs/testing/ATF_TestingStrategy.md#run-the-checks) |
| Configurarea unui browser pentru consumator | [Playwright](atf-playwright/README.md) · [Selenium](atf-selenium/README.md) |
| Revizuirea unei schimbări de cod, test sau documentație | [Guvernanță](docs/governance/README.md) · [Indicii de depanare](docs/governance/guides/Failure_Diagnostics.md) |
| Înțelegerea contractelor detaliate de ciclu de viață UI/API | Arhitectura vie în [Markdown](docs/Living_Architecture_UI_API_doc_v1_0.md) · [HTML](docs/Living_Architecture_UI_API_doc_v1_0.html) |
| Trasarea capabilităților sau păstrarea rapoartelor | [Harta de acoperire Atlas](atf-atlas/Coverage_Map.md) · [Artefacte](artifacts/README.md) |
| Scrie un README sau o diagramă | [Bune practici pentru documentație](docs/governance/guides/practices/Documentation_Best_Practices.md) |
| Consultarea hărții complete a documentației | [Indexul documentației](docs/README.md) |
