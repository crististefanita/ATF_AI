# atf-reporting

Reporting implementează contractul neutru ReportingBackend din Core și traduce evenimentele TestNG de ciclu de viață și pașii în HTML Extent. Deține sesiunile de raportare, atașamentele și publicarea; codul de test deține acceptanța.

<a id="overview"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Contract |
|---|---|
| Rezultat | HTML Extent, atașamente și publicare agregată |
| Limita integrării | Testele dețin acceptanța; backend-ul publică dovezile furnizate |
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
    Events["Evenimente TestNG"] -->|înregistrează| Backend["Backend de raportare"]
    Steps["Pași Core"] -->|înregistrează| Backend
    Backend -->|publică| Extent["HTML Extent"]
```

<details>
<summary><strong>Legendă: selecție, responsabilitate și rezultate</strong></summary>

- Săgețile arată evenimentele TestNG și pașii neutri Core ajungând la implementarea Extent.
- Modulul deține publicarea, sesiunile, atașamentele și finalizarea.
- Acceptanța agregată produce un cititor Extent separat din cazurile executate.

</details>

Vezi [rapoartele Extent și dovezile](../artifacts/reports/README.md#extent-readers) pentru schema publicării, locațiile cititorilor și modul de corelare cu XML-ul, sursa și auditul.

<a id="ownership-and-entry-points"></a>
## Responsabilități și puncte de intrare

| Zonă | Responsabil |
|---|---|
| Conversie către furnizori | [Adaptoare](src/main/java/com/reporting/adapters/README.md) |
| Evenimente TestNG și rezultate de execuție | [Ascultător](src/main/java/com/reporting/listener/README.md) |
| Publicarea combinată a cazurilor executate | [Raportare agregată](src/main/java/com/reporting/aggregate/README.md) |
| Artefacte de execuție | Registre de atașamente, capturi, audit și HTML pentru rapoarte |

[DefaultReportingBackend](src/main/java/com/reporting/DefaultReportingBackend.java) implementează SPI-ul Core ReportingBackend și este descoperit prin ServiceLoader.

- [ReportingTestListener](src/main/java/com/reporting/listener/ReportingTestListener.java) este ascultătorul concret al ciclului de viață, accesat prin fațada de compatibilitate Core.
- Core gestionează contractele neutre ReportLogger/TestStatus/pași și nu include adnotarea ascultătorului unui furnizor.

<a id="dependencies-and-configuration"></a>
## Dependențe și configurație

[Valorile implicite Core](../atf-core/src/main/resources/framework.properties) selectează `reporting.engine=extent` și `reports.dir=target/reports`.

- Cheile de marcaj temporal controlează denumirea rezultatelor Extent.
- Profilul aggregate selectează suita sa menținută și publică HTML Extent folosind configurația de agregare.

Raportarea obișnuită nu depinde de dovezi istorice sau de fișiere de calibrare.

<a id="evidence-ownership-and-limits"></a>
## Proprietatea dovezilor și limitele lor

Fiecare invocare deține propriul context de pași și propria eligibilitate pentru
capturi. Componentele locale existente compară observatori separați într-o
suprapunere controlată, șterg starea veche înaintea altei invocări și permit o
singură captură eligibilă pentru fiecare context UI. Ele nu demonstrează orice
planificare, pixelii unui browser real sau siguranța distribuirii imaginilor.

Hook-urile de atașare la eșec își diagnostichează erorile și continuă distribuirea
către handler-ele sănătoase în fixture-ul selectat. Hook-urile stării de succes
apelează direct handler-ele; testele cu handler-e sănătoase nu demonstrează
recuperarea din orice eroare de hook sau jurnal. Vezi [registrele de atașare Core](../atf-core/src/main/java/com/reporting/attachment)
și [contractele existente pentru capturi](src/test/java/com/reporting/contract/screenshot/FinalUiScreenshotContractTest.java).

<a id="verification-packages"></a>
<details>
<summary><strong>Pachete de verificare și fixture-uri private</strong></summary>

Componentele și helperele raportării folosesc com.reporting.contract; testul nativ al backend-ului rămâne în com.reporting. Un singur subiect UI, exclusiv metadate, reprezintă ciclul UI în fixture-uri. Excepția exactă nu poate conține teste executabile.

Vezi [harta pachetelor de verificare](../docs/testing/Module_Test_Ownership.md#verification-package-map) pentru reguli, excepții exacte și obligațiile migrării.

</details>

<a id="verification"></a>
## Verificare

Dintr-o copie izolată a reactorului:

<details>
<summary><strong>Rulează comenzile: Verificare</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am test
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" test
mvn -B -ntp -Paggregate test
```

</details>

Verificările native protejează integrarea modulului; regresiile între module protejează
ciclul de viață și prezentarea. [Testare](../docs/testing/Testing.md) definește și verificările
agregate și acceptanța artefactelor în browsere reale. Inspectează rapoartele și
atașamentele emise, împreună cu rezultatul testelor.

Testele de backend și fixture-urile private aparțin acestui modul. Raportul Extent aggregate reprezintă selecția locală reporting; celelalte module își păstrează rezultatele native separate. Vezi [responsabilitatea testelor](../docs/testing/Module_Test_Ownership.md).
