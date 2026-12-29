<a id="framework-testing-command-cookbook"></a>
# Colecția comenzilor de testare a framework-ului

Alege [limita dovezii în strategia de testare](../ATF_TestingStrategy.md#choose-the-proof-boundary) înaintea unei rețete.
Fiecare rețetă de mai jos este pliată implicit. Extinde numai comenzile relevante
pentru contractul schimbat; o comandă afișată aici nu este o dovadă de execuție.

Verificarea folosește un JDK 21 complet. Modulele aplicației păstrează ținta Java 11; [granița bibliotecii de guvernanță](../../governance/shared/README.md) necesită Java 21 numai în guvernanță.

<a id="choose-a-recipe"></a>
## Alege o rețetă

| Ce vrei să faci | De unde începi |
|---|---|
| Inspectezi sau rulezi un profil întreținut | [Execuție independentă](#standalone-execution) |
| Verifici un contract API sau UI precis | [Verificări selective](#selective-checks) |
| Pregătești un browser real pentru fixture-urile locale | [Pregătirea browserelor](#browser-preparation-and-checks) |
| Consulți sau publici dovezile Extent | [Acceptanța raportării](#reporting-acceptance) |
| Califici ambele ediții ale documentației | [Calificarea perechii EN/RO](../../governance/Readme_Editions.md#paired-edition-qualification) |
| Verifici pachetul unei rulări existente | [Verifică dovezile rulării](#verify-run-evidence) |
| Măsori acoperirea execuției Java | [Acoperire](#coverage-audit) |

<a id="standalone-execution"></a>
## Execuție independentă

Rulează lansatorul din rădăcina depozitului. Inspectează o versiune de lucru cu `--plan`. Pentru execuție, înregistrează sursa într-un commit și pornește dintr-un checkout curat.

Consultă planul JSON înainte de rulare. După execuție, verifică pachetul existent folosind ID-ul de rulare generat.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Profile["Profil"]
    Profile -->|execută| Run["Rulare în copie"]
    Run -->|produce| Bundle["Pachet rulare"]
    Bundle -->|verifică| Integrity["Integritate"]
    Bundle -->|furnizează dovezi| Verify["--verify exact"]
    Profile -->|inspectează| Plan["Plan JSON"]
    Plan -->|selecția aprobată| Verify
```

<details>
<summary><strong>Legendă — plan, execuție și verificare</strong></summary>

- Planificarea rezolvă comenzile aprobate, amprentele surselor și limitele de timp. Execuția are propriul mod.
- Verificarea controlează căile și amprentele înregistrate. Consultă rezultatele native pentru a stabili ce controale au trecut.
- Pentru verificarea exactă, preia `selection` din planul aprobat și furnizează
  profilul și commitul așteptate. [Rețeta de verificare](#verify-run-evidence)

</details>

Pregătește Git, Node.js `>=24.22.3 <25`, un JDK 21 complet și Maven. Setează `JAVA_HOME` sau folosește JDK-ul din `PATH`. Setează `MAVEN_HOME` pentru quality.

`ATF_WORK_ROOT` alege un director existent în afara checkout-ului pentru copii temporare. Implicit se folosește directorul temporar al sistemului. `ATF_MAVEN_REPO` alege cache-ul Maven al apelantului.

Fiecare etapă obișnuită are o limită de 60 de minute. Auditul de calitate are
130 de minute pentru cei patru producători cu limite proprii și pregătirea
execuției. Planul și manifestul consemnează limita fiecărei etape.

| Profil | Selecție menținută | Limita dovezii |
|---|---|---|
| unit | Toate clasele încadrate ca teste unitare | Valori locale și respingeri intenționate |
| component | Toate clasele încadrate ca teste de componentă | Colaborare controlată și contracte structurale |
| local | Suitele Java implicite ale reactorului și verificările Node menținute | Baza locală menținută completă |
| governance | Selecția Java de guvernanță, cu dependențe și verificări Node | Contractele susținute de sursă, structură și instrumente |
| coverage | Suitele Java implicite cu JaCoCo | Contoarele execuției, verdicte native și axe de dovadă |
| quality | Compilarea inițială și producătorii QualityAudit existenți | Observațiile analizoarelor și completitudinea auditului în scopul lor |
| extent | Agregarea existentă a raportării | Publicarea Extent nativă și testele sale proprii |
| browser | Fixture-uri locale menținute pentru browser, selectate explicit | Browsere reale pregătite, pe pagini locale controlate |
| all | Suitele Java implicite cu JaCoCo, Node, calitate și Extent | Dovezile locale menținute într-un singur pachet |

<a id="preview-local-plan"></a>

<details>
<summary><strong>Previzualizează și rulează profilul local</strong></summary>

```powershell
node tools/testing/run.mjs local --plan
node tools/testing/run.mjs local
```

</details>

<a id="run-component-profile"></a>

<details>
<summary><strong>Rulează profilul unitar sau de componentă</strong></summary>

```powershell
node tools/testing/run.mjs unit
node tools/testing/run.mjs component
```

</details>

<details>
<summary><strong>Verificarea completă și selecția de browser</strong></summary>

```powershell
node tools/testing/run.mjs all --plan
node tools/testing/run.mjs all
node tools/testing/run.mjs browser
```

</details>

<a id="verify-run-evidence"></a>

Identificatorul rulării verifică integritatea pachetului. Adăugarea profilului și a commitului așteptate verifică și aceste două câmpuri, inclusiv pentru recipisele istorice.

Preia câmpul `selection` din rezultatul `--plan` salvat pentru profilul și commitul vizate. Amprenta identifică ordinea etapelor, argumentele cerute, domeniul testelor și amprentele surselor. Furnizeaz-o împreună cu profilul așteptat și commitul complet pentru a verifica selecția exactă.
Când planul aprobat și amprenta așteptată lipsesc, consemnează doar verificările susținute de datele disponibile.

<details>
<summary><strong>Verifică dovezile unei rulări existente</strong></summary>

```powershell
$runId = Read-Host 'Run ID'
$profile = Read-Host 'Expected profile'
$commit = Read-Host 'Expected full source commit'
$selection = Read-Host 'Expected selection fingerprint'
node tools/testing/run.mjs --verify $runId --profile $profile --commit $commit --selection $selection
```

</details>

La verificarea exactă cu profilul, commitul și selecția așteptate din planul aprobat, `COMPLETE` confirmă acea selecție, inclusiv invocarea consemnată a fiecărei etape lansate.
[Politica lansatorului](../../../tools/testing/catalog.mjs) permite `-V` și cache-ul opțional pentru Maven, plus configurația fixă a auditului Java.
[Martorul pentru etapa a doua](../../../tools/testing/run.test.mjs) verifică refuzul când diferă doar acea invocare.

Comenzile `unit` și `component` selectează după numele complet fiecare clasă de
la nivelul respectiv din [inventarul revizuit](../ATF_TestingStrategy.md#local-test-classification).
Testele pe pagini locale în browser și scenariile aplicației au puncte de intrare separate.

Planul `all` rulează `coverage`, `node`, `quality-bootstrap`, `quality` și
`extent`, în această ordine. Etapa `coverage` execută o singură dată reactorul
Java implicit cu JaCoCo și înregistrează `coverage/cohorts.json`. Etapa `extent`
execută agregatul raportării în domeniul propriu.

| Mod | Rezultat | Cum îl folosești |
|---|---|---|
| Planificare | JSON la ieșirea standard | Vezi comenzile selectate și limitele |
| Execuție | `artifacts/runs/<unique-id>/` cu `README.md` și run.json | Deschide indexul pentru rezultate native, loguri și hash-uri înregistrate |
| Verificarea unei rulări existente | Căi, amprente și domeniul cerut verificate | Citește verdictul în limitele verificării cerute de comandă |

Directorul rulării independente este ignorat de Git. Citește verdictul fiecărui control și erorile sale originale înainte de a folosi rezultatul.

- **Extent** — Pasul extent/ produce HTML-ul Extent nativ. Acoperirea și analiza au rapoarte native proprii.
- **Publicări anterioare** — reports/current păstrează rapoarte istorice selectate, cu domeniul lor original.
- **Limita execuției** — Profilul all acoperă verificările locale întreținute. Rulările în browser sunt explicite și păstrează rezultatele fiecărui furnizor. Implementarea și acceptanța aplicației live au fluxuri proprii.

<a id="run-location-and-scope"></a>
## Locația și domeniul rulării

Rulează fiecare comandă Maven manuală de mai jos din rădăcina reactorului unei copii
temporare de validare, conform [Dezvoltare](Development.md). Nu compila în
checkout-ul de dezvoltare sau live. Păstrează cache-urile Maven/browser și dovezile
comenzilor manuale în afara acestor checkout-uri sursă. Lansatorul independent
înregistrează propriul pachet indexat în artifacts/runs.

<a id="local-baseline"></a>
## Baza locală

<details>
<summary><strong>Rulează selecția implicită locală și de guvernanță</strong></summary>

```powershell
mvn -B -ntp test
```

</details>

Comanda din rădăcină rulează suitele locale ale bibliotecilor,
[suita locală a aplicației/integrării](../../../atf-tests/src/test/resources/suites/framework-local.xml)
și [suita independentă de guvernanță](../../../atf-governance/src/test/resources/suites/framework-governance.xml). Regresiile locale folosesc fixture-uri și dubluri
pentru configurație, execuție API, delegare UI și raportare. Exclud cazurile dependente
de browser, fixture-urile cu eșec intenționat și scenariile live de aplicație.
O compilare reușită sau o suită omisă nu reprezintă dovezi de execuție.

Această rețetă Maven selectează suite Java. Profilul independent local rulează
și verificările Node aprobate, înregistrând separat dovezile lor.

Pentru calificarea cu ambele ediții ale documentației, folosește [comanda pentru pereche](../../governance/Readme_Editions.md#paired-edition-qualification). Recipisa leagă fiecare suită nativă de commit și de ediția pereche.

<a id="selective-checks"></a>
## Verificări selective

Selectează proprietarul real cu -pl și include dependențele sale cu -am.
Căile suitelor sunt relative la proprietar; fiecare modul are proprietatea sa de selecție:

<details>
<summary><strong>Rulează un subset UI/API existent sau o selecție de contracte numite</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
mvn -B -ntp -pl atf-tests -am "-Datf.test.suite=src/test/resources/suites/framework-ui.xml" test
mvn -B -ntp -pl atf-api -am "-Datf.api.suite=src/test/resources/suites/framework-api.xml" test
mvn -B -ntp -pl atf-tests -am "-Dtest=InvoiceEvidenceContractTest,RegistrationSubmissionContractTest,ConfigManagerFileContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

Opțiunea filtrului de clasă permite modulelor din amonte să continue când clasa
cerută există numai într-un modul proprietar. Verifică dacă fiecare clasă cerută
s-a executat. Folosește suita [API](../../../atf-api/src/test/resources/suites/framework-api.xml),
[UI](../../../atf-tests/src/test/resources/suites/framework-ui.xml) sau
[raportare](../../../atf-reporting/src/test/resources/suites/framework-reporting.xml)
pentru un subset menținut. Subseturile nu înlocuiesc rularea completă implicită de guvernanță.

Subsetul API selectează BaseTestAPIContractTest și
ApiCoreExecutionArchitectureContractTest. Verifică inițializarea framework-ului,
pregătirea scrierii, bugetele reîncercărilor, ordinea apelurilor și propagarea eșecului
cu fixture-uri și dubluri locale. Nu apelează serviciul GoRest. Clasa existentă
[PositiveUserTests](../../../atf-tests/src/test/java/com/api/tests/PositiveUserTests.java)
conține două scenarii opționale de scriere GoRest; ambele necesită auth.token.
Un token gol determină omiterea lor în inițializarea comună, ceea ce nu reprezintă
acceptanță API a aplicației trecută. Consemnează separat aceste două domenii de execuție.

Verificările native ale unei biblioteci pot fi selectate prin modul și dependențe,
de exemplu `mvn -B -ntp -pl atf-core -am test`. Selecția nu rulează regresiile
între module din atf-tests.

<a id="test-method-inventory"></a>
## Inventarul metodelor de test

Controlul sursei compară identitățile metodelor TestNG executabile cu o bază revizuită și ordonată. Dacă adăugarea, redenumirea sau retragerea intenționată a unui test schimbă inventarul,
inspectează fiecare semnătură semnalată și dovada asociată înainte de a actualiza lista.
Folosește SHA-256 canonic din rețeta de mai jos pentru fixarea valorii în `TestMethodInventoryRules`, apoi rulează din nou verificarea responsabilă.
Păstrează împreună revizia modificării testelor și actualizarea inventarului.

<details>
<summary><strong>Revizuiește și verifică inventarul existent de metode TestNG</strong></summary>

```powershell
mvn -B -ntp "-Dsurefire.failIfNoSpecifiedTests=false" "-Dtest=FrameworkArchitectureGovernanceTest" test
$inventoryPath = 'atf-governance/src/test/resources/governance/test-method-inventory.txt'
$canonicalText = [System.IO.File]::ReadAllText((Resolve-Path -LiteralPath $inventoryPath)).Replace("`r`n", "`n")
$inventoryStream = [System.IO.MemoryStream]::new([System.Text.Encoding]::UTF8.GetBytes($canonicalText))
try {
    (Get-FileHash -InputStream $inventoryStream -Algorithm SHA256).Hash.ToLowerInvariant()
} finally {
    $inventoryStream.Dispose()
}
```

</details>

Această selecție de componentă injectează eșecuri ale colaboratorilor și nu
pornește browsere. Păstrează eroarea originală și observă independent starea
curățării. Rulează și selecția locală completă înaintea închiderii feedback-ului.

<details>
<summary><strong>Verifică contractele existente de ciclu de viață UI, configurație și curățare a adaptoarelor</strong></summary>

```powershell
mvn -B -ntp "-Dsurefire.failIfNoSpecifiedTests=false" "-Dtest=BaseTestUIContractTest,UiEngineRuntimeOptionsContractTest,WaitUtilsContractTest" test
mvn -B -ntp -pl atf-playwright,atf-selenium -am test
```

</details>

<a id="browser-preparation-and-checks"></a>
## Pregătirea și verificarea browserelor

Folosește variabilele portabile pentru rădăcina de lucru/cache din
[Dezvoltare](Development.md#working-roles), apoi intră în rădăcina reactorului copiei
de validare. Separă obținerea browserelor de dovezile de acceptanță.

<a id="playwright-runtime"></a>
### Mediul de execuție Playwright

Instalează revizia Chromium selectată de SDK-ul Java Playwright fixat.
SDK-ul folosește propriul mediu Node inclus. Pregătește artefactele Maven locale
înainte de invocarea CLI-ului adaptorului:

<details>
<summary><strong>Pregătește mediul de browser Playwright fixat</strong></summary>

```powershell
$env:PLAYWRIGHT_BROWSERS_PATH = Join-Path $workRoot 'cache/playwright'
mvn -B -ntp "-Dmaven.repo.local=$mavenCache" -pl atf-playwright -am "-DskipTests" install
mvn -B -ntp "-Dmaven.repo.local=$mavenCache" -f atf-playwright/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install chromium"
$env:PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD = '1'
```

</details>

Comanda de pregătire omite execuția și nu este dovadă de acceptanță.
Opțiunea de omitere Playwright afectează descărcările inițiale, nu acțiunile browserului.

<a id="selenium-pinned-manager-route"></a>
### Calea Selenium Manager cu versiuni fixate

Folosește versiunile selectate de [POM-ul părinte](../../../pom.xml) și contractul browserului:

| Componentă | Versiune selectată |
|---|---|
| Selenium Java | 4.54.0 |
| Chrome for Testing | 158.0.8127.88 |
| ChromeDriver | 158.0.8127.88 |
| CDP tipizat obligatoriu | 158 |

[Versiunea Selenium](https://www.selenium.dev/downloads/) oferă SDK-ul Java;
[manifestul Chrome for Testing](https://googlechromelabs.github.io/chrome-for-testing/158.0.8127.88.json)
oferă descărcările browserului/driverului pentru fiecare platformă. Obține binarul
Chrome exact pentru sistemul gazdă și setează ATF_CHROME_BINARY oferit de apelant
către acel executabil existent. Pregătirea următoare rezolvă intrarea fără să
presupună o cale de stație de lucru sau o structură de cache a sistemului de operare.

Fabrica existentă acordă prioritate unui webdriver.chrome.driver explicit sau
unui driver din cache-ul ATF față de Selenium Manager. Lasă proprietatea JVM
nesetată, inclusiv în opțiunile JVM moștenite, și folosește un cache alternativ
ATF gol sau inexistent. Cache-ul separat Selenium Manager ține resursele descărcate.
Configurația lui trebuie să respecte versiunile fixate; un se-config.toml conflictual
poate suprascrie setările de mediu, conform [configurației Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/#configuration).

<details>
<summary><strong>Pregătește Selenium Manager și rulează clasa existentă de paritate locatori/rețea</strong></summary>

```powershell
$seleniumCache = Join-Path $workRoot 'cache/selenium'
$fallbackCache = Join-Path $workRoot 'cache/selenium-fallback-empty'
if (Test-Path -LiteralPath $fallbackCache) {
    if (@(Get-ChildItem -LiteralPath $fallbackCache -Force).Count -gt 0) {
        throw 'Use an empty ATF fallback cache to exercise Selenium Manager.'
    }
}
$env:SE_BROWSER_PATH = (Resolve-Path -LiteralPath $env:ATF_CHROME_BINARY -ErrorAction Stop).Path
$env:SE_DRIVER_VERSION = '158.0.8127.88'
$env:SE_CACHE_PATH = $seleniumCache
$env:SE_SKIP_DRIVER_IN_PATH = 'true'
$env:SE_SKIP_BROWSER_IN_PATH = 'true'
$env:SE_AVOID_STATS = 'true'
Remove-Item Env:SE_OFFLINE -ErrorAction SilentlyContinue
mvn -B -ntp "-Dmaven.repo.local=$mavenCache" -pl atf-selenium -am "-Datf.selenium.cache.root=$fallbackCache" "-Dtest=SeleniumBrowserContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

Clasa selectată execută numai Selenium. Rulează separat PlaywrightBrowserContractTest
în atf-playwright; selectorii produsului apar în InvoiceSelectorContractTest, în
atf-tests. Păstrează browser-ul, driverul, binarul selectat și CDP-ul reale.
Aceste componente locale nu certifică scenarii de produs.

<a id="complete-browser-selection"></a>
### Selecția completă de browser

După pregătirea dependențelor Maven și a ambelor medii de browser, păstrează același
mediu și argumentul cache-ului alternativ pentru acceptanța offline:

<details>
<summary><strong>Rulează selecția completă de browser cu cache-uri offline pregătite</strong></summary>

```powershell
$env:SE_OFFLINE = 'true'
mvn -B -ntp -o "-Dmaven.repo.local=$mavenCache" "-Datf.selenium.cache.root=$fallbackCache" -Pbrowser test
```

</details>

SE_OFFLINE controlează accesul la rețea al Selenium Manager; `-o` Maven controlează
rezolvarea artefactelor Maven. Activează-le numai după punerea în cache a resurselor
necesare. Profilul browser selectează [suita browser reporting](../../../atf-reporting/src/test/resources/suites/framework-browser.xml)
și [suita Selenium](../../../atf-selenium/src/test/resources/suites/framework-browser.xml),
[suita Playwright](../../../atf-playwright/src/test/resources/suites/framework-browser.xml) și
[suita selectorilor aplicației](../../../atf-tests/src/test/resources/suites/framework-browser.xml).
Ceilalți proprietari păstrează selecțiile locale în reactor. Suita folosește pagini locale pentru paritatea motoarelor, capturi,
comportamentul ferestrei/zoomului și interacțiunile raportării.

Păstrează capturile complete când inspectezi dovezile browserului. O schimbare de
versiune necesită o nouă verificare a matricei și o rulare de browser, cu rezultate
consemnate în feedback.

<a id="reporting-acceptance"></a>
## Acceptanța raportării

Contractele Extent menținute și publicarea agregată sunt explicite:

<details>
<summary><strong>Rulează verificările Extent și acceptanța raportării agregate</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" "-Dreporting.engine=extent" test
mvn -B -ntp -Paggregate test
```

</details>

[Suita raportării](../../../atf-reporting/src/test/resources/suites/framework-reporting.xml)
verifică integrarea Extent.
[Suita agregată](../../../atf-reporting/src/test/resources/suites/framework-aggregate.xml)
colectează cazuri executate și publică dovezi Extent. Inspectează
artefactele generate împreună cu rezultatul TestNG: verifică numărătorile, stările,
temporizarea, atașamentele și căile declarate ale rezultatelor.

<a id="publish-the-local-extent-reader"></a>
### Publică raportul Extent local

Folosește ID-ul unei singure rulări `all` cu starea `COMPLETE`, de la revizia
curentă. Comanda verifică dovezile Extent înregistrate și scrie sub
`artifacts/reports/local/` raportul, indexul și manifestul versionate. Rapoartele
păstrate în `artifacts/reports/current/` au propriul flux de publicare.

<details>
<summary><strong>Publică raportul validat dintr-o singură rulare locală completă</strong></summary>

```powershell
$runId = 'replace-with-complete-all-run-id'
node tools/publication/local-extent.mjs $runId
```

</details>

<a id="application-journeys"></a>
## Scenarii de aplicație

Suportul produsului și clasele opționale de aplicație se află în atf-tests.
Configurează `base.url` și `base.url.api` pentru mediul țintă. Scrierile API cer
`auth.token` explicit. Selectează o clasă concretă cu `-Dtest` și aceeași opțiune
de permitere a modulelor fără potrivire din amonte arătată mai sus.

Aceste scenarii pot crea utilizatori, comenzi sau facturi. O acreditare absentă,
un serviciu indisponibil sau un scenariu neexecutat nu stabilesc acceptanța
aplicației. Lacunele active de acceptanță rămân în
[feedback](../../feedback/README.md).

<a id="existing-product-e2e-audit"></a>
<a id="retained-product-ui-audit"></a>
## Auditul UI de produs păstrat

Verificările existente de înregistrare, zonă autentificată și profil folosesc
aceleași metode de test pentru ambii furnizori. Sunt distincte de framework-ui
și framework-browser, care selectează contracte de framework și fixture-uri de
browser. Nicio suită menținută de framework nu selectează tacit aplicația publică.

| Responsabil existent | Metode | Contract observat |
|---|---:|---|
| [RegistrationTests](../../../atf-tests/src/test/java/com/ui/tests/RegistrationTests.java) | 6 | Înregistrare reușită și respingerea câmpurilor obligatorii, emailului, duplicatelor, parolei și telefonului |
| [AccountAuthenticatedAreaTests](../../../atf-tests/src/test/java/com/ui/tests/AccountAuthenticatedAreaTests.java) | 5 | Navigare autentificată în cont, profil, favorite, facturi și mesaje |
| [ProfileContactAddressMemoryTests](../../../atf-tests/src/test/java/com/ui/tests/ProfileContactAddressMemoryTests.java) | 5 | Valorile înregistrate de contact și adresă rămân observabile în profil |

Folosește o copie temporară de validare și un istoric separat pentru fiecare
comandă. Pregătește binarele browserelor conform secțiunilor de mai sus. URL-ul
explicit de mai jos este demo-ul de testare configurat; înlocuiește-l cu ținta dorită
când este cazul. Metodele păstrate creează clienți sintetici. Nu creează facturi,
nu schimbă comenzile admin și nu șterg acești clienți. Închiderea browserului
închide sesiunile; nu curăță datele aplicației.

<details>
<summary><strong>Rulează aceleași metode UI de produs păstrate prin fiecare furnizor de browser</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am "-Dtest=RegistrationTests,AccountAuthenticatedAreaTests,ProfileContactAddressMemoryTests" "-Dsurefire.failIfNoSpecifiedTests=false" "-Dui.engine=playwright" "-Dbase.url=https://practicesoftwaretesting.com" "-Dreporting.engine=extent" "-Dreports.timestamp.enabled=false" "-Dui.screenshots.enabled=true" "-Dui.screenshots.on.failure.only=false" "-Dui.screenshots.capture.final.state=true" test
mvn -B -ntp -pl atf-tests -am "-Dtest=RegistrationTests,AccountAuthenticatedAreaTests,ProfileContactAddressMemoryTests" "-Dsurefire.failIfNoSpecifiedTests=false" "-Dui.engine=selenium" "-Dbase.url=https://practicesoftwaretesting.com" "-Dreporting.engine=extent" "-Dreports.timestamp.enabled=false" "-Dui.screenshots.enabled=true" "-Dui.screenshots.on.failure.only=false" "-Dui.screenshots.capture.final.state=true" test
```

</details>

Pentru fiecare motor, păstrează XML-ul Surefire original, hash-urile sursei, comanda,
URL-ul, identitatea browserului și ExtentReport.html. Reconciliază subiecții exacți
clasă/metodă și stările cu nodurile raportului. PASS al acțiunii stabilește finalizarea
acțiunii; pasul separat al validării trebuie să declare observații așteptate/reale
înainte de PASS de afaceri. Păstrează FAIL și SKIP și distinge validarea absentă sau
neatinsă de un scenariu negativ reușit.

[Principiile vii](../../Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
definesc responsabilitățile sursei.
[Contractul publicării rapoartelor](../../../artifacts/reports/README.md#retained-ui-report-publication)
definește cititorul fiecărui motor și limitele dovezii. Consistența auditului nu
stabilește execuția unui test, curățarea datelor aplicației sau acoperire exhaustivă.

<details>
<summary><strong>Rulează controalele de mentenanță ale auditului UI păstrat</strong></summary>

```powershell
node --test tools/verify-ui-e2e-audit.test.mjs tools/collect-artifacts.test.mjs
```

</details>

Comanda de mai sus execută controalele de mentenanță. Pentru reverificarea unui
cititor nativ deja publicat fără lansarea browserelor sau schimbarea dovezilor,
setează ATF_UI_AUDIT_ROOT la directorul extern păstrat cu cele patru fișiere ale motorului:

<details>
<summary><strong>Reverifică un cititor UI nativ deja publicat fără lansarea browserului</strong></summary>

```powershell
$auditRoot = $env:ATF_UI_AUDIT_ROOT
if (-not $auditRoot) { throw 'Set ATF_UI_AUDIT_ROOT to the external four-file audit bundle' }
node tools/verify-ui-e2e-audit.mjs --source "$auditRoot/source.json" --xml "$auditRoot/native.xml" --html "$auditRoot/ExtentReport.html" --capture "$auditRoot/audit.json"
```

</details>

Selectează celălalt motor prin propriul pachet extern. Doar cititorul Extent
este publicat în artefactele proiectului; intrările native ale auditului rămân externe. audit.json este captura
DOM nativă păstrată, nu rezultatul consistenței afișat de această comandă.
Verificatorul citește fișierele originale și scrie verdictul la ieșirea standard;
păstrează o înregistrare nouă în afara sursei când consemnezi reverificarea.
Un rezultat de consistență PASSED păstrează rezultatele native originale PASS, FAIL și SKIP.

<a id="coverage-audit"></a>
<a id="java-execution-coverage"></a>
## Acoperirea codului Java

Profilul opțional coverage-audit măsoară execuția codului principal, separat de
verdictul testelor. [Ghidul de acoperire](../../quality/Test_Coverage.md) explică
numitorii, cohortele și limitele interpretării.

<details>
<summary><strong>Măsoară testele locale existente într-o copie de validare</strong></summary>

```powershell
mvn -B -ntp -Pcoverage-audit -pl atf-api -am clean verify
# Alternatively, the entire default local selection:
mvn -B -ntp -Pcoverage-audit clean verify
```

</details>

Rulați alternativele în copii distincte sau păstrați ieșirile înainte de reluare.
Fiecare modul scrie target/coverage/jacoco.exec și target/coverage/report cu
HTML/XML/CSV. Păstrați-le extern împreună cu rezultatele Surefire, sursele și
clasele exacte. Lipsa datelor sau nepotrivirea claselor invalidează măsurarea.
Comenzile nu activează selecțiile E2E; nu le combinați cu profiluri live.

<a id="explicit-configuration"></a>
## Configurație explicită

[ConfigManager](../../../atf-core/src/main/java/com/support/config/ConfigManager.java)
încarcă implicit resursa framework.properties din classpath. Un fișier explicit
înlocuiește acea resursă; trebuie să ofere setările consumatorului selectat.
Proprietățile JVM individuale au în continuare prioritate.

Pentru un fișier al consumatorului la config/local.properties în copia de validare
sau un fișier existent selectat prin ATF_CONFIG_FILE, rezolvă calea o singură dată
la rădăcina reactorului înainte ca Maven să intre în module:

<details>
<summary><strong>Rezolvă configurația explicită a consumatorului înainte ca Maven să intre în module</strong></summary>

```powershell
$projectRoot = (Get-Location).Path
$configInput = if ($env:ATF_CONFIG_FILE) {
    $env:ATF_CONFIG_FILE
} else {
    Join-Path $projectRoot 'config/local.properties'
}
$configPath = (Resolve-Path -LiteralPath $configInput -ErrorAction Stop).Path
mvn -B -ntp "-Dframework.properties=$configPath" test
```

</details>

Fișierul este o precondiție explicită a consumatorului, nu un fișier inclus în depozit.
Rezolvarea eșuează înainte de Maven dacă nu există. Transmiterea căii rezolvate evită
presupunerea că fiecare proces separat de test are același director curent.

<a id="output-and-evidence"></a>
## Rezultate și dovezi

[Arhiva artefactelor](../../../artifacts/reports/README.md) definește clasificarea rapoartelor,
integritatea copiilor și verificările explicite ale instrumentelor de mentenanță.
Rulează selecția sa Node când schimbi colectorul; guvernanța Java nu execută acel CLI.

Suprascrierea `atf.build.directory` mută rezultatele compilării Maven numai pentru
atf-tests. `surefire.reportsDirectory` selectează rezultatele execuției acelui modul.
Directoarele target ale bibliotecilor din amonte și destinațiile rapoartelor de
execuție sunt configurate separat; aceste proprietăți nu mută fiecare artefact al reactorului.

În configurația implicită, căile sunt relative la copia de validare:

| Rezultat | Locație |
|---|---|
| Rezultate Surefire/TestNG | target/surefire-reports al fiecărui modul testat |
| Rezultate între module | atf-tests/target/surefire-reports |
| Rapoarte Extent | atf-tests/target/reports |
| Publicare Extent agregată | Directorul target al modulului de raportare · vezi calea exactă mai jos |
| Rezumatul și înregistrarea rulării independente | `artifacts/runs/<unique-id>/README.md` și run.json |
| Invocări Java reconciliate | `coverage/cohorts.json` în directorul rulării |
| Raport Extent local selectat | `artifacts/reports/local/index.html` |

<details>
<summary><strong>Căi exacte generate</strong></summary>

- **Extent agregat** · `atf-reporting/target/atf-core-aggregate-report/extent/ATFCoreAggregateExtentReport.html`
- **Grupe de invocări Java** · `artifacts/runs/<unique-id>/coverage/cohorts.json`

</details>

Proprietățile de execuție pot redirecționa rapoartele. Păstrează o copie nouă sau directoare unice de rezultate
pentru fiecare rulare de acceptanță, ca o rerulare focalizată să nu suprascrie XML-ul anterior.

Consemnează în feedback punctul sursei, comanda exactă, suita selectată, numărătorile
și căile externe ale artefactelor. Distinge dovezile bazei istorice, verificările
nou executate, cazurile omise și verificările neexecutate. Un raport copiat sau un
director redenumit nu reprezintă o rulare nouă.

Proprietarii curenți și clasificatorul de fixture-uri sunt explicați în [responsabilitatea testelor](../Module_Test_Ownership.md). Subsetul API folosește atf.api.suite, iar reporting folosește atf.reporting.suite; profilul aggregate publică doar selecția modulului reporting.
