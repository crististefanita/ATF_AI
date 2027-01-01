# atf-reporting

Raportarea publică dovezi Extent pentru invocările TestNG și rezultatele colectate ale suitelor. Core furnizează contractul neutru de raportare. Testele stabilesc acceptanța.

<a id="overview"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Contract |
|---|---|
| Rezultat | HTML Extent, atașamente și publicare agregată |
| Limita integrării | Testele stabilesc acceptanța. Backend-ul publică dovezile furnizate. |
| Verificare | [Suita locală](src/test/resources/suites/framework-local.xml): Contractele backend-ului, listener-ului, agregării și HTML-ului |

<a id="module-technologies"></a>
<details>
<summary><strong>Tehnologii — roluri și scopuri Maven</strong></summary>

| Tehnologie | Rol în modul | Scop Maven |
|---|---|---|
| Lombok | Generarea accesorilor și jurnalizării la compilare | `provided` |
| [Core](../atf-core/README.md) | Contracte neutre, configurare și ciclu de viață | `compile` |
| ExtentReports | Publicare HTML, pași și atașamente | `compile` |
| [Playwright adapter](../atf-playwright/README.md) | Compoziția furnizorilor și verificarea browserului | `test` |
| [Selenium adapter](../atf-selenium/README.md) | Compoziția furnizorilor și verificarea browserului | `test` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Helpere private partajate pentru verificare | `test` |
| Mockito | Înlocuirea izolată a colaboratorilor în testele proprii | `test` |

`compile` oferă API-uri de compilare și execuție; `runtime` adaugă implementarea la execuție. `provided` este suport de compilare, iar `test` rămâne în verificarea privată a modulului. [POM-ul modulului](pom.xml) deține declarațiile directe și versiunile moștenite; dependențele tranzitive nu sunt duplicate în tabel.

Coordonate: `com.ai:atf-reporting:1.0.0`. [Părintele](../pom.xml) stabilește ținta Java 11.

</details>

<a id="module-boundary"></a>
### Granița modulului

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Events["Evenimente TestNG"] -->|pornesc| Listener["Ascultător"]
    Listener -->|scrie| Runtime["HTML de execuție"]
    Cases["Cazuri din suită"] -->|intră în| Aggregate["Agregare"]
    Aggregate -->|scrie| Reader["HTML agregat"]
```

<details>
<summary><strong>Legendă — două rapoarte Extent</strong></summary>

- Ascultătorul captează pașii, rezultatele și atașamentele unei rulări.
- Generatorul agregat primește cazurile executate de la apelant. Ambele rapoarte păstrează rezultatele originale ale aserțiunilor.

</details>

<a id="ownership-and-entry-points"></a>
## Responsabilități și puncte de intrare

| Nevoie | Responsabil | Rezultat |
|---|---|---|
| Urmărești pașii, rezultatele și atașamentele | [Ascultătorul de execuție](src/main/java/com/reporting/listener/README.md) | HTML Extent sub `reports.dir` |
| Consulți cazurile executate în suita de raportare | [Ghidul agregării](src/main/java/com/reporting/aggregate/README.md) | HTML agregat și manifestul nativ |
| Urmărești integrarea Extent | [Adaptoare](src/main/java/com/reporting/adapters/README.md) | Conversia apelurilor neutre către furnizor |
| Găsești raportul publicat | [Indexul rapoartelor Extent](../artifacts/reports/README.md#extent-readers) | Raport și înregistrarea sursei |

[DefaultReportingBackend](src/main/java/com/reporting/DefaultReportingBackend.java) implementează SPI-ul de raportare Core și este descoperit prin `ServiceLoader`. Fațada Core transmite evenimentele către ascultătorul concret.

Core definește contractele neutre `ReportLogger`, `TestStatus` și pașii. Aserțiunile testelor stabilesc acceptanța.

<a id="dependencies-and-configuration"></a>
## Dependențe și configurație

- **Execuție** · [Valorile implicite Core](../atf-core/src/main/resources/framework.properties) stabilesc `reporting.engine=extent` și `reports.dir=target/reports`. Setările temporale controlează numele fișierului.
- **Agregare** · [POM-ul modulului](pom.xml) activează agregarea și selectează `framework-aggregate.xml` în profilul `aggregate`. Consultă rezultatele native ale modulului pentru domeniul execuției.
- **Publicare** · [Ghidul artefactelor](../artifacts/reports/README.md#publish-local-extent) definește controlul și rapoartele păstrate. Raportarea obișnuită folosește dovezile rulării curente.

<a id="evidence-ownership-and-limits"></a>
## Proprietatea dovezilor și limitele lor

Fiecare invocare deține propriii pași de raportare. Verificările locale
acoperă suprapunerea limitată, curățarea stării vechi și o captură eligibilă
pentru fiecare context UI.

Folosește [contractele pentru capturi](src/test/java/com/reporting/contract/screenshot/FinalUiScreenshotContractTest.java)
pentru eligibilitate și responsabilitate. Capturile în
browser real și fiecare eroare de planificare sau de callback cer dovezi proprii.

[Registrele de atașare Core](../atf-core/src/main/java/com/reporting/attachment)
apelează hook-urile. La eșec, hook-urile de atașare diagnostichează erorile
de callback și continuă cu handler-ele funcționale. La succes, hook-urile
apelează direct handler-ele înregistrate.

Verifică raportul emis împreună cu rezultatul nativ.

<a id="verification-packages"></a>
<details>
<summary><strong>Pachete de verificare și fixture-uri private</strong></summary>

Componentele și helperele raportării folosesc com.reporting.contract. Testul nativ al backend-ului rămâne în com.reporting. Un singur subiect UI, exclusiv metadate, reprezintă ciclul UI în fixture-uri. Excepția exactă exclude testele executabile.

Vezi [harta pachetelor de verificare](../docs/testing/Module_Test_Ownership.md#verification-package-map) pentru reguli, excepții exacte și obligațiile migrării.

</details>

<a id="verification"></a>
## Verificare

Rulează dintr-o copie izolată a reactorului. Alege comanda după dovada
de care ai nevoie.

- Folosește [suita locală](src/test/resources/suites/framework-local.xml)
  implicită pentru descoperirea backendului și contractele ascultătorului
  și ale raportului HTML.
- Selectează suita de raportare pentru contractele de raportare.
- Profilul de agregare generează raportul Extent HTML pentru selecția locală de raportare.

<details>
<summary><strong>Rulează verificările de raportare și agregare</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am test
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" test
mvn -B -ntp -Paggregate test
```

</details>

Corelează raportul cu suita selectată și rezultatele sale native. Celelalte
module își păstrează propriile rezultate. Consultă
[strategia de testare](../docs/testing/Testing.md) pentru dovezi agregate sau
din browser real și [responsabilitatea testelor](../docs/testing/Module_Test_Ownership.md)
pentru limitele modulelor.
