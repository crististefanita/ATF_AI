<a id="report-archives"></a>
<a id="extent-reports-and-evidence"></a>
# Rapoarte Extent și dovezi

<a id="overview"></a>
## Prezentare generală

Extent prezintă rezultatele, pașii și atașamentele rulărilor care folosesc
[modulul Reporting](../../atf-reporting/README.md). XML-ul nativ păstrează
rezultatul execuției; manifestul sursei arată ce cod a fost executat.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Run["Rulare cu Reporting"] -->|publică| Extent["HTML Extent"]
    Run -->|înregistrează| Native["XML nativ"]
    Extent -->|păstrează| History["Istoric extern"]
    Native -->|păstrează| History
    History -->|selectează| Current["Selecție curentă"]
```

<details>
<summary>Legendă: producere, păstrare și selecție</summary>

- Săgețile urmăresc ieșirile aceleiași rulări încheiate.
- Extent explică pașii;
- XML-ul și sursa executată păstrează rezultatul și identitatea.
- Colectarea copiază octeții originali, iar publicarea selectează cititori și dovezi legate explicit.
- Niciuna dintre aceste operații nu execută teste sau schimbă un FAIL în PASS.

</details>

<a id="extent-readers"></a>
<a id="where-to-read-extent-reports"></a>
## Unde se citesc rapoartele Extent

| Cititor | Locație relativă | Semnificație |
|---|---|---|
| Rulare obișnuită | `target/reports/ExtentReport_<timestamp>.html` | Pașii și rezultatele rulării cu Reporting |
| UI Playwright păstrat | `current/e2e/playwright/ExtentReport.html` | Selecția UI existentă, cu dovezi alăturate |
| UI Selenium păstrat | `current/e2e/selenium/ExtentReport.html` | Aceeași selecție UI, executată prin Selenium |

Prima locație este relativă la directorul de lucru al producătorului; locațiile
`current` sunt relative la acest ghid. Deschide `current/index.html` pentru
navigare și `current/README.md` pentru selecții, rezultate, revizii și limite.

Acești cititori generați există numai într-o publicație populată, nu într-o
copie curată a sursei. „Curent” înseamnă selectat pentru cititori, nu executat pe HEAD.

<details>
<summary>Configurarea numelui și alte tipuri de cititori Extent</summary>

[Valorile implicite Core](../../atf-core/src/main/resources/framework.properties)
selectează `reporting.engine=extent`, `reports.dir=target/reports` și
`reports.timestamp.enabled=true`. `reports.timestamp.format` controlează
marcajul temporal. Fără timestamp, numele este `ExtentReport.html`;
`reports.file.name` poate selecta explicit un nume HTML sigur.
[Setările Reporting](../../atf-reporting/src/main/java/com/reporting/adapters/extent/config/ExtentReportSettings.java)
și [regulile numelui](../../atf-reporting/src/main/java/com/reporting/adapters/extent/config/ExtentReportFiles.java)
dețin acest comportament. Căile relative sunt rezolvate de procesul producător.

- [Raportarea agregată](../../atf-reporting/src/main/java/com/reporting/aggregate/README.md) produce un cititor separat din înregistrările cazurilor executate; acesta rămâne în istoricul complet dacă nu este selectat explicit.
- `current/atlas-construction/ExtentReport.html` este un cititor derivat de mentenanță păstrat. Reunește dovezi de componente, randare și publicare; nu este acceptanță de produs sau o rulare MCP nouă.
- Extent este implementarea activă de raportare. Formatele istorice ale colectorului, inclusiv Allure, nu activează alte implementări.

</details>

<a id="reading-evidence"></a>
<a id="how-to-read-the-evidence"></a>
## Cum se citesc dovezile

Comanda menținută QualityAudit păstrează și source.json, run.json, toolchain.json și rapoartele originale pe fază; COMPLETE permite observații consultative și nu înseamnă zero avertismente.

Rapoartele despre calitatea statică a codului păstrează observațiile analizoarelor
și deciziile revizuite. Identitățile sursei/configurației și diagnosticele de
procesare urmează [ghidul analizei statice](../../docs/quality/Static_Analysis.md);
rezultatele execuțiilor de teste rămân legate de XML-ul nativ original.

| Întrebare | Citește | Limită |
|---|---|---|
| Ce s-a întâmplat? | Cazul, pașii și atașamentele Extent | Un pas de acțiune PASS nu substituie validarea business |
| Ce a fost executat? | XML nativ și manifestul sursei | Revizia și selecția pot fi mai vechi decât sursa curentă |
| Sunt dovezile corelate? | Auditul și inventarul publicației | Coerența și amprentele nu certifică exhaustiv pixelii sau aserțiunile |

Păstrează separat PASS, FAIL și SKIP. Capturile încorporate și resursele relative
rămân împreună cu raportul.

Unele rapoarte Extent păstrate folosesc resurse CDN;
prezența unui singur HTML nu garantează funcționarea offline. Citește limitele și
observațiile de partajare din `current/README.md` înainte de distribuire.

<details>
<summary>Clasificarea tehnică a arhivei</summary>

[Colectorul](../../tools/collect-artifacts.mjs) folosește Node 20+ și funcțiile sale
incluse. Rulează numai după terminarea producătorilor. Categoriile descriu
locația și formatul fișierelor, fără a decide rezultatul testelor.

| Categorie | Producător/rezultat observat | Interpretare |
|---|---|---|
| test-results | target/surefire-reports sau target/failsafe-reports ale modulelor | XML-ul original al testelor, paginile TestNG și resursele lor |
| extent | Arborii obișnuiți target/reports | Paginile și datele existente ale rapoartelor; fără reconstrucție |
| allure | allure-results nativ/de modul, target/allure-results sau un allure-report existent | Rezultate brute sau un site deja generat |
| aggregate | target/atf-core-aggregate-report | Site-ul agregat existent complet și resursele sale |
| browser | Rezultate de capturi, urme, video și atașamente | Dovezi păstrate, fără a demonstra că fiecare fixture provine dintr-un browser real |
| build | JAR/ZIP și metadate Maven de construcție | Artefacte existente de construcție; fără a implica o versiune publicată |
| execution | Jurnale/proveniență explicite și diagnostice de proces | Contextul original al execuției și revizia declarată a sursei |
| unclassified | Alte rezultate păstrate | Dovezi vizibile care necesită revizuirea responsabilului, niciodată eliminate implicit |

Căile dovezilor sunt ordonate ordinal după unitățile UTF-16, independent de
colaționarea gazdei. Perechile cale/amprentă rămân comparabile între colaționări;
această ordine nu face identice marcajele temporale sau rezultatele execuției.

Colectorul parcurge rădăcina furnizată și modulele imediate care au POM.

- Copiază rezultatele target, exceptând directoarele compilate/temporare declarate și fișierele Java/class generate din afara arborilor de raportare.
- Sursele atașate în rapoarte rămân dovezi.
- Sunt incluse allure-results și .codex-artifacts de la nivel de modul.
- Această clasificare nu schimbă configurația producătorilor și nu adaugă o selecție E2E.
- Arborii aggregate/Allure își păstrează categoria producătorului; celelalte fișiere media sunt indexate ca dovezi de browser.
- Clasificarea descrie locația și formatul, nu un verdict.

</details>

<a id="ownership"></a>
## Responsabilități

Apelantul furnizează rădăcina validării încheiate, o rădăcină distinctă de arhivare și un ID de rulare portabil, unic.

- Rezultatul trebuie să stea în afara fiecărei rădăcini colectate.
- Nu colecta cât timp există scrieri active.
- Căile sunt rezolvate la execuție; unealta nu include unitatea autorului, directoare fixe de cache sau căi de conturi.

Colecțiile complete și încercările eșuate aparțin unei rădăcini externe de istoric.

- Copia live publică dovezile originale selectate în reports/current, conform [contractului publicației limitate](../README.md).
- Compilarea, cache-urile, celelalte site-uri complete de raportare și investigațiile temporare rămân în afara copiei live.
- Păstrează pachetele istorice intacte, inclusiv resursele relative și identitatea surselor.

```text
external-history/artifacts/reports/runs/<run-id>/
  collection-status.json
  manifest.json
  index.html
  catalog/<category>.json
  files/<original source-relative path>
  evidence/<input-number>/<original filename>
```

Arborele original cu căi relative la sursă păstrează legăturile dintre rapoarte și resurse.

- Indexul și cataloagele oferă vederi după scopul raportului, fără a aplatiza fișierele.
- Manifestul înregistrează dimensiuni, SHA-256, locații originale, categorii și căi de construcție ignorate. collectionStatus descrie copierea; executionVerdict rămâne NOT_INFERRED.
- Citește XML-ul și jurnalele păstrate pentru rezultatele reale ale testelor.
- Un producător absent este NOT_FOUND; colectorul nu fabrică un raport Extent/Allure.

ID-urile existente sunt respinse fără suprascriere.

- Un eșec de copiere/legătură/hash lasă collection-status.json în starea FAILED, fără manifest complet.
- Păstrează acele dovezi parțiale și folosește un ID nou pentru colectarea corectată.
- Colectorul nu șterge surse, nu urmărește arbori de raportare legați și nu rescrie dovezi vechi.

<a id="collection"></a>
## Colectare

Rezolvă rădăcina de lucru conform ghidului [Dezvoltare](../../docs/Development.md).
Intrările de mai jos indică o rulare existentă încheiată, jurnalul și manifestul surselor sale:

<details>
<summary>Colectează o rulare încheiată și păstrează proveniența</summary>

```powershell
$snapshotRoot = (Resolve-Path -LiteralPath $env:ATF_ARTIFACT_SOURCE -ErrorAction Stop).Path
$runLog = (Resolve-Path -LiteralPath $env:ATF_ARTIFACT_LOG -ErrorAction Stop).Path
$sourceManifest = (Resolve-Path -LiteralPath $env:ATF_ARTIFACT_MANIFEST -ErrorAction Stop).Path
$provenance = Get-Content -LiteralPath $sourceManifest -Raw | ConvertFrom-Json
$historyRoot = (Resolve-Path -LiteralPath $env:ATF_ARTIFACT_HISTORY_ROOT -ErrorAction Stop).Path
$archiveRoot = Join-Path $historyRoot 'artifacts/reports/runs'
$runId = $env:ATF_ARTIFACT_RUN_ID
node tools/collect-artifacts.mjs --source "$snapshotRoot" --output "$archiveRoot" --run-id "$runId" --revision "$($provenance.sourceCommit)" --evidence "$runLog" --evidence "$sourceManifest"
```

</details>

Revizia este declarată de apelant, iar manifestul surselor este păstrat; colectarea singură nu poate demonstra ce sursă a produs un raport vechi.

- Pentru un reports.dir personalizat, rezultate Surefire externe sau altă destinație, repetă --include cu category=existing-path.
- Include părintele comun al unui site HTML personalizat și al resurselor sale.
- Fișierele din intrările explicite își păstrează subarborele sub files/_included.
- Rădăcinile suplimentare și fișierele de dovezi trebuie să existe deja.

Deschide index.html pentru navigare pe categorii. Unele site-uri producătoare necesită
un server HTTP local; servește întregul pachet când formatul o cere. Colectorul nu
instalează un server, nu regenerează rapoarte și nu transformă eșecurile în succese.

<a id="current-selection-and-history"></a>
## Selecția curentă și istoricul

Selectează numai XML/TAP native, manifestele surselor executate și confirmările finale de verificare necesare rezumatului curent.

- Leagă-le în publication.json.
- Fișierele generate reports/current/index.html și README.md precizează reviziile capturate, selecțiile reale, rezultatele și limitele.
- Verificarea structurii nu execută teste.
- Un raport mai vechi rămâne istoric, iar o selecție eșuată rămâne eșuată.

Păstrează arborii compleți Allure, aggregate, browser și ai fixture-urilor corupte deliberat în istoricul extern.

- Nu duplica fiecare colecție originală în live.
- Identifică istoricul prin ID-ul instantaneului și digestul inventarului; apelantul rezolvă rădăcina externă prin ATF_ARTIFACT_HISTORY_ROOT.
- Instrucțiunile menținute nu conțin căi fixe ale calculatorului autorului.
- Căile originale rezolvate rămân proveniență, fără a deveni cerințe pentru locația copiei proiectului.

Mută împreună un instantaneu complet de istoric.

- Intrările Atlas pot referi mai multe rulări de rapoarte; mutarea rulărilor izolate rupe aceste dependențe.
- Păstrează contextul surselor și indexurile originale.
- O copie a surselor fără metadate Git este context de lectură, fără a substitui verificarea Git canonică.
- Retrage o selecție curentă veche numai după verificarea arhivei sale externe intacte.

<a id="retained-ui-report-publication"></a>
## Publicarea rapoartelor UI păstrate

Selecția explicită de teste de produs păstrate poate publica un document original reports/current/e2e/playwright/ExtentReport.html și un document original reports/current/e2e/selenium/ExtentReport.html.

- Capturile de ecran rămân încorporate în raportul lor nativ.
- Selectează trei fișiere suplimentare de dovezi pentru fiecare motor: XML-ul Surefire original, manifestul original al surselor executate și JSON-ul de audit guvernat.
- Rulările complete, jurnalele, încercările anterioare și celelalte site-uri de raportare rămân în istoric.

Fiecare fișier selectat declară uiEngine, runId și sourceRevision în publication.json.

- Intrarea Extent are kind extent și referințe nativeResultsPath, executedSourcePath și auditPath.
- Referințele trebuie să selecteze fișiere declarate distincte test-results/execution/execution din același director al motorului, cu aceeași identitate de rulare/sursă.
- Documentul declară și executionScope.
- Nu sunt valide dovezile orfane, un al doilea document, un HTML generic de execuție sau o referință între motoare diferite.

[Verificatorul de audit](../../tools/verify-ui-e2e-audit.mjs) reconciliază subiecții și rezultatele XML-ului original cu nodurile native Extent pentru metode/pași, dovezile de validare așteptate/observate, metadatele capturilor și identitatea sursei/motorului.

- Rezultatul său reprezintă consistența limitată a auditului.
- Un FAIL sau SKIP nativ al aplicației rămâne vizibil; copierea unui raport sau trecerea unei verificări de structură/audit nu îl poate transforma în PASS.
- Un PASS al acțiunii nu poate înlocui validarea separată a regulii de afaceri.

[Ghidul de execuție](../../docs/Testing.md#retained-product-ui-audit) gestionează
aceleași metode păstrate și cele două comenzi de browser.
[Principiile vii](../../docs/Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
gestionează responsabilitățile și limitele dovezilor, inclusiv lacuna privind curățarea datelor demonstrative.

<a id="verification"></a>
## Verificare

Din rădăcina reactorului, cu Node 20+ disponibil:

<details>
<summary>Rulează verificările colectorului, publicației și auditului</summary>

```powershell
$artifactRoot = Join-Path (Get-Location).Path 'artifacts'
node --test tools/collect-artifacts.test.mjs
node --test tools/verify-ui-e2e-audit.test.mjs
node tools/collect-artifacts.mjs --check-layout "$artifactRoot"
```

</details>

Aceste regresii de sistem de fișiere și CLI acoperă fidelitatea octeților/resurselor,
rapoarte reale eșuate, categorii goale, refuzul suprascrierii, ID-uri invalide, destinații
recursive, arbori legați, modificări în timpul copierii, rădăcini personalizate și căi cu spații.
Sunt verificări ale uneltelor de mentenanță, nu teste E2E de produs. Suita Java locală
guvernează ghidurile menținute, vizibilitatea surselor și paritatea edițiilor;
nu înlocuiește această selecție explicită a uneltei.

Fixture-urile publicației acoperă și inventare malformate, proiecte duplicate, HTML-uri nedeclarate, fișiere orfane, dovezi modificate/lipsă, căi nesigure, legături și directoare vechi de istoric/construcție/temporare.

- Verificările care resping structura păstrează fișierele și marcajele lor temporale.
- Aceste controale nu adaugă scenarii E2E de produs sau funcționalități la execuție.
- Controalele UI păstrate resping în plus motoarele, rulările, reviziile și referințele la dovezi nealiniate, păstrând rezultatele originale de eșec/omitere.

<details>
<summary>Dovadă Extent pentru construcția Atlasului</summary>

Selecția poate include `reports/current/atlas-construction/ExtentReport.html`,
cu `id` egal cu `atlas-construction-extent` și `kind` egal cu `extent`. Acest raport
derivat leagă cititorul exact și cele trei familii de dovezi originale: componente
Node, randare nativă și controale de publicare. Nu este o execuție MCP sau E2E nouă.

Chitanța `business-atlas-acceptance` păstrează identitățile sursei, cititorului,
raportului și dovezilor. Raportul arhivat MCP este numai reper; alte site-uri
HTML rămân în arhiva externă. Noul caz de guvernanță refuză legături sau
verdicte nepotrivite și verifică repararea cu octeții declarați.

</details>

Raportul Extent autonom de construcție reprezintă dovezi derivate. Tabloul său de bord
trebuie să arate identitatea sursei și a cititorului originale; deschide fiecare refuz așteptat
pentru observația, hint-ul, responsabilul și comanda de reverificare vizibile. Contoarele și
ora creării raportului SDK nu înlocuiesc dovada originală de execuție XML/TAP.
