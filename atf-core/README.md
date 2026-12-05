# atf-core

Core oferă configurare, contracte UI independente de browser, ciclu de viață și interfețe neutre de raportare. Consumatorii aleg implementările de browser și raportare prin module separate.

<a id="overview"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Contract |
|---|---|
| Rezultat | Configurare neutră, ciclu de viață UI și contracte de raportare |
| Limita integrării | Sesiunile de browser și publicarea HTML folosesc furnizori selectați separat |
| Verificare | [Suita locală](src/test/resources/suites/framework-local.xml): Configurare, așteptări, ciclu de viață și pași |

<a id="module-technologies"></a>
<details>
<summary><strong>Tehnologii — roluri și scopuri Maven</strong></summary>

| Tehnologie | Rol în modul | Scop Maven |
|---|---|---|
| TestNG | Hook-uri de ciclu de viață și contracte de test | `compile` |
| SnakeYAML Engine | Citirea metadatelor structurate ale contractelor | `compile` |
| Lombok | Generarea accesorilor și jurnalizării la compilare | `provided` |
| SLF4J API | Fațadă neutră de jurnalizare | `compile` |
| SLF4J Simple | Implementarea implicită de jurnalizare la execuție | `runtime` |
| Apache Commons Lang | Utilitare partajate pentru șiruri | `compile` |
| Mockito | Înlocuirea izolată a colaboratorilor în testele proprii | `test` |

`compile` oferă API-uri de compilare și execuție; `runtime` adaugă implementarea la execuție. `provided` este suport de compilare, iar `test` rămâne în verificarea privată a modulului. [POM-ul modulului](pom.xml) deține declarațiile directe și versiunile moștenite; dependențele tranzitive nu sunt duplicate în tabel.

Coordonate: `com.ai:atf-core:1.0.0`. [Părintele](../pom.xml) stabilește ținta Java 11.

</details>

<a id="module-boundary"></a>
### Granița modulului

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Adapter["Adaptor de browser"] -. implementează .-> UI
    Consumer["Teste consumatoare"] -->|configurează| Config["Configurare"]
    Consumer -->|extinde| Lifecycle["Ciclu de viață UI"]
    Lifecycle -->|deleagă| UI["Motor UI neutru"]
    Lifecycle -->|înregistrează| Reports["Contracte de raportare"]
    Backend["Implementare opțională"] -. implementează .-> Reports
```

<details>
<summary><strong>Legendă: compoziție și granița dependențelor</strong></summary>

- Săgețile continue arată configurarea și ciclul de viață care folosește motorul UI neutru și evenimentele de raportare.
- Săgețile punctate arată implementări externe ale contractelor Core;
- Core nu depinde de niciuna.
- Execuția API aparține [atf-api](../atf-api/README.md).

</details>

<a id="ownership-and-entry-points"></a>
## Responsabilități și puncte de intrare

| Zonă | Punct de intrare și responsabilitate |
|---|---|
| Configurație | [ConfigManager](src/main/java/com/support/config/ConfigManager.java), opțiuni tipizate și valori implicite din classpath |
| Contracte UI | [UIEngine](src/main/java/com/ui/engine/UIEngine.java), capabilități, locatori și valori de cerere/răspuns |
| Compoziție UI | [UiEngineProvider](src/main/java/com/ui/engine/UiEngineProvider.java), registru și fabrică |
| Ciclu de viață UI | [BaseTestUI](src/main/java/com/ui/runtime/BaseTestUI.java), sesiune și metadate de execuție |
| Contracte de raportare | [ReportLogger](src/main/java/com/reporting/ReportLogger.java), TestStatus și [SPI ReportingBackend](src/main/java/com/reporting/spi/ReportingBackend.java) |
| Pași | [StepLogger](src/main/java/com/reporting/StepLogger.java), domenii de pas, ieșire în consolă și delegare neutră către rapoarte |

[Suportul Core](src/main/java/com/support/README.md) gestionează primitivele
reutilizabile de configurație, metadate, YAML și HTML. UIActions rămâne neutru în
Core; paginile produsului, serviciile, fluxurile și aserțiunile de afaceri aparțin
[atf-tests](../atf-tests/README.md).

<a id="dependencies-and-extension"></a>
## Dependențe și extensie

Core nu depinde de alt modul ATF.

- Consumatorii adaugă un adaptor de browser pentru execuție UI și atf-reporting pentru publicare Extent.
- Java ServiceLoader descoperă implementările UiEngineProvider și ReportingBackend.
- Semnăturile publice Core rămân independente de tipurile SDK-urilor furnizorilor.
- Fațada neutră de compatibilitate [TestListener](src/main/java/com/reporting/listener/TestListener.java) transmite evenimentele de ciclu de viață către implementarea selectată.

Consultă [Arhitectură](../docs/architecture/Architecture.md) pentru compoziția furnizorilor și
secvența de execuție.

<a id="configuration"></a>
## Configurație

[framework.properties](src/main/resources/framework.properties) furnizează valorile implicite.

- Proprietățile JVM suprascriu chei individuale; `framework.properties` poate selecta un fișier explicit.
- Printre valorile implicite importante se numără `ui.engine=playwright`, `ui.headless=true`, `ui.wait.timeout.seconds=20`, `api.wait.timeout.seconds=10` și `reporting.engine=extent`.
- Implementările de browser și raportare sunt furnizate de modulele lor.

<a id="validated-ui-configuration-and-cleanup"></a>
## Configurație UI validată și curățare

Opțiunile UI sunt validate înaintea achiziției resurselor furnizorului. Core deține
cititorii comuni pentru booleeni și așteptare; adaptoarele primesc valori validate.
Suprascrierile JVM, valorile implicite din classpath sau fișier explicit și
fallback-ul vechi pentru așteptare își păstrează precedența existentă.

| Intrare | Valori acceptate | Limita eșecului |
|---|---|---|
| Booleeni UI | `true` sau `false` după eliminarea spațiilor, fără diferență de majuscule; valoarea goală păstrează fallback-ul responsabil | Textul invalid identifică cheia și valoarea reale |
| Așteptare configurată | `1..2147483` secunde întregi | Respinge zero, valori negative, malformate sau care depășesc reprezentarea în milisecunde |
| Motor | `playwright`, `selenium` sau aliasul vechi `default` | Normalizează cu `Locale.ROOT` și respinge numele necunoscute înaintea achiziției |
| Așteptare veche | `explicit.wait.seconds` când lipsește `ui.wait.timeout.seconds` | Aplică același interval și numește cheia selectată în diagnostic |

Limita pentru booleeni acoperă headless, detaliile consolei, metadatele runtime și cele trei opțiuni de captură.

- Tratarea capturilor reutilizează același cititor.
- WaitUtils citește secundele configurate validate; bugetele Duration explicite urmează regulile de observare de mai jos.
- Normalizarea acceptată a zoom-ului rămâne neschimbată.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Config["Validează opțiunile"] -->|obține| Acquire["Deschide sesiunea"]
    Acquire -->|acceptă| Ready["Folosește sesiunea"]
    Acquire -->|eșec| Rollback["Eliberează resursele"]
    Ready -->|eliberează| Close["Închide și curăță"]
    Rollback -->|păstrează| Cause["Cauza inițială"]
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Validarea precedă alocarea.
- Ramura de eșec eliberează numai resursele dobândite și păstrează cauza inițială, cu eșecurile distincte de curățare suprimate.
- Închiderea normală eliberează sesiunea și curăță starea interacțiunilor chiar dacă motorul aruncă o excepție.

</details>

[Contractele existente pentru opțiuni UI](src/test/java/com/ui/contract/UiEngineRuntimeOptionsContractTest.java),
[așteptare](src/test/java/com/ui/contract/WaitUtilsContractTest.java)
și [lifecycle-ul de bază](src/test/java/com/ui/runtime/BaseTestUIContractTest.java)
verifică aceste limite fără pornirea unui browser. Testele native ale furnizorilor
injectează eșecuri de achiziție; nu demonstrează acceptanța unui site live.

<a id="observation-and-optional-reporting-boundaries"></a>
## Limitele observației și ale raportării opționale

| Decizie | Contract existent | Limita dovezii |
|---|---|---|
| Așteaptă o stare | Returnează prima observație care satisface condiția; la expirare, returnează ultima valoare observată | O valoare returnată nu demonstrează singură o potrivire sau un termen de timp real |
| Buget explicit de polling | Timeout nenegativ reprezentabil în nanosecunde; interval pozitiv; intrările invalide sunt respinse înainte de observare | Zero permite o observare fără pauză |
| Pauză de polling | Măsoară monoton timpul scurs; limitează fiecare pauză cerută la bugetul rămas | Un furnizor de observații sau predicat blocant nu poate fi întrerupt |
| Cere o condiție | Învelișul pentru condiție ridică aserțiunea apelantului când nu s-a observat o potrivire | Erorile furnizorului și operațiile blocante păstrează propria limită de eșec |
| Rulează Core fără raportare | Căutarea opțională nu găsește un jurnal; cererea explicită a unui jurnal eșuează clar | Callback-urile numai pentru consolă nu creează un raport Extent |

[Componentele de așteptare](src/test/java/com/ui/contract/WaitUtilsContractTest.java)
compară valorile, numărul observațiilor și pauzele cerute, fără a folosi latența planificatorului gazdei ca oracol pentru buget. [Raportarea numai cu Core](src/test/java/com/reporting/ConsoleOnlyReportingContractTest.java)
și [descoperirea furnizorilor](src/test/java/com/reporting/spi/ReportingBackendLoaderTest.java)
separă lipsa furnizorului, un furnizor și ambiguitatea înainte de construire.
Backend-ul este selectat la inițializarea clasei; modificarea classpath-ului nu îl
înlocuiește dinamic.

<a id="verification-packages"></a>
<details>
<summary><strong>Pachete de verificare și fixture-uri private</strong></summary>

Verificarea neutră urmează com.support, com.ui și com.reporting. Clasificatorul Core păstrează fixture-urile private; implementările browser/Extent nu intră în producție.

Vezi [harta pachetelor de verificare](../docs/testing/Module_Test_Ownership.md#verification-package-map) pentru reguli, excepții exacte și obligațiile migrării.

</details>

<a id="verification"></a>
## Verificare

Dintr-o copie izolată a reactorului:

<details>
<summary><strong>Rulează comenzile: Verificare</strong></summary>

```powershell
mvn -B -ntp -pl atf-core -am test
mvn -B -ntp -pl atf-core -am "-Dtest=ConfigManagerFileContractTest,BaseTestUIContractTest,UiEngineRuntimeOptionsContractTest,WaitUtilsContractTest,StepLoggerContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

Prima comandă rulează selecția completă a Core; a doua focalizează regresiile
Core existente. [Testare](../docs/testing/Testing.md) descrie verificările complete locale,
de browser și de raportare.

Testele și fixture-urile comune aparțin rădăcinii test a Core. Clasificatorul tests este partajat numai în scop test; [responsabilitatea testelor](../docs/testing/Module_Test_Ownership.md) explică selecțiile și limitele artefactelor.

[Contractul acțiunilor](src/test/java/com/ui/contract/UiEngineActionContractTest.java)
folosește fixture-uri pe invocare și [validări separate](src/test/java/com/ui/contract/support/UiActionAuditAssertions.java).
[Fixture-urile browser partajate](src/test/java/com/ui/contract/support/UiProviderBrowserContractSupport.java)
sunt neutre și apar numai în clasificatorul tests; adaptoarele își execută verificările proprii.
