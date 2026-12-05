# Rapoarte Extent și dovezi

<a id="overview"></a>
## Prezentare generală

Deschide [indexul Extent local](local/index.html) pentru selecția de raportare publicată. Consultă pachetul rulării originale pentru rezultate native, loguri și domeniul complet al testării.

Publicatorul verifică rularea înregistrată înainte de a copia raportul Extent original și resursele sale locale.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Source["Rulare all înregistrată"] -->|furnizează| Gate{"Eligibilă?"}
    Gate -->|da| Publish["Publică Extent"]
    Publish -->|actualizează| Index["Index local"]
    Gate -->|nu| Evidence["Dovada originală"]
```

<details>
<summary><strong>Legendă — dovezi și publicare</strong></summary>

- Eligibilitatea cere o rulare all completă din revizia comisă exactă, hash-uri verificate și un pas Extent nativ trecut.
- Publicarea copiază raportul original și scrie indexul și înregistrarea locală. Raportul acoperă selecția Extent dedicată.
- O rulare neeligibilă rămâne dovadă în domeniul înregistrat. Citirea sau verificarea ei nu execută teste.

</details>

<details>
<summary><strong>Referințe — responsabilii publicării</strong></summary>

- [Dovezile rulării înregistrate](../README.md#governed-test-runs)
- [Modulul de raportare](../../atf-reporting/README.md)
- [Publicatorul Extent local](../../tools/publication/local-extent.mjs)
- [Înregistrarea publicată](local/receipt.json)

</details>

<a id="standalone-reporting-receipt"></a>
## Înregistrarea independentă a raportării

Profilul `extent` execută agregarea existentă a raportării într-o copie
izolată, fiind invocat din rădăcina unui checkout cu sursa comisă. Scrie raportul
nativ la `artifacts/runs/<unique-id>/extent/report/ATFCoreAggregateExtentReport.html`.

Profilul `all` include aceeași selecție. Deschide `README.md` al rulării pentru
`run.json`, rezultatele controalelor, XML-ul și logurile originale și hash-urile artefactelor.

<details>
<summary><strong>Planifică și execută selecția Extent existentă de raportare</strong></summary>

```powershell
node tools/testing/run.mjs extent --plan
node tools/testing/run.mjs extent
```

</details>

Planul afișează doar JSON. Raportarea acoperă selecția proprie, iar acceptanța
externă/live folosește fluxul configurat explicit. Un rezultat nativ eșuat sau incomplet își
păstrează starea.

[Contractul rulării](../README.md#governed-test-runs) definește pachetul complet de dovezi.

<a id="publish-local-extent"></a>
<a id="publish-the-local-extent-reader"></a>
## Publicarea raportului Extent local

Folosește o rulare verificată cu starea `COMPLETE` din profilul `all`, executată
pentru revizia exactă a sursei comise. Publicatorul verifică înregistrarea rulării și copiază raportul
Extent original și resursele necesare în `local/report/`. Git urmărește publicarea locală.

<details>
<summary><strong>Verifică rularea și publică selecția de raportare</strong></summary>

Înlocuiește `recorded-run-id` cu numele directorului rulării din `artifacts/runs/`.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
node tools/publication/local-extent.mjs 'recorded-run-id'
node tools/collect-artifacts.mjs --check-layout artifacts
```

</details>

- Deschide [indexul local](local/index.html) pentru raport și `local/receipt.json` pentru proveniența lui.
- HTML-ul Extent acoperă selecția dedicată de raportare executată în pasul Extent.
- Pachetul complet păstrează dovezile native unitare, de componentă, de guvernanță, de acoperire și de calitate.

<a id="where-to-read-extent-reports"></a>
## Unde citim rapoartele Extent

| Selecție | Cale relativă la acest ghid | Domeniu |
|---|---|---|
| Raportare locală | `local/index.html` | Selecția dedicată de raportare Extent dintr-o rulare `all` verificată |
| UI Playwright | current/e2e/playwright/ExtentReport.html | Scenariile existente executate prin Playwright |
| UI Selenium | current/e2e/selenium/ExtentReport.html | Selecția executată prin Selenium |
| Guvernanță păstrată | current/governance/atlas-construction/ExtentReport.html | Dovezi istorice de construcție și componentă |

Rutele istorice se aplică selecțiilor păstrate. Când este prezent, `current/index.html` indică revizia originală, selecția și limitele dovezii.

<a id="how-to-read-the-evidence"></a>
## Cum citim dovezile

| Întrebare | Dovadă necesară | Limită |
|---|---|---|
| Ce a rulat? | Revizie, comandă, subiecți și XML nativ extern | Compilarea sau copierea nu execută teste |
| De ce a trecut? | Comparație așteptat/observat și cauza păstrată | PASS tehnic nu înlocuiește oracolul business |
| Raportul corespunde? | Stări, numere și atașamente reconciliate | Structura HTML nu certifică toate aserțiunile |

- Păstrați FAIL și SKIP originale; un test sărit nu oferă dovadă de execuție.
- Separați rezultatele framework-ului, componentelor și aplicației reale.
- Raportarea agregată descrie selecția propriului modul, nu întregul reactor.
- Calea fișierului și data copierii nu schimbă identitatea rulării.

<a id="ownership"></a>
## Responsabilități

Reporting deține emiterea rapoartelor; fiecare modul deține aserțiunile sale.
[Strategia de testare](../../docs/testing/Testing.md) selectează limita dovezii,
iar [contractul artefactelor](../README.md) delimitează publicarea din proiect.

<a id="collection"></a>
## Colectare

Pentru capturile brute anterioare, colectorul păstrează o rulare completă într-o destinație externă unică, cu
manifest și hash-uri. Nu suprascrie o rulare existentă și nu deduce verdictul testelor.
Execuțiile independente înregistrează deja dovezile selectate într-un pachet unic
al rulării și păstrează acea înregistrare alături de fișierele native originale.

<details>
<summary><strong>Colectați dovezile originale în istoricul extern</strong></summary>

```powershell
$sourceRoot = (Get-Location).Path
$evidenceRoot = $env:ATF_EVIDENCE_ROOT
if (-not $evidenceRoot) { throw 'Set ATF_EVIDENCE_ROOT outside the checkout' }
node tools/collect-artifacts.mjs --source "$sourceRoot" --output "$evidenceRoot" --run-id review-run
```

</details>

<a id="current-selection-and-history"></a>
## Selecție curentă și istoric

Această procedură se aplică rapoartelor anterioare din `current/` și dovezilor lor externe originale.

1. Verificați rezultatele native și arhivați rularea completă, inclusiv erorile.
2. Selectați doar HTML-urile Extent originale și resursele locale necesare.
3. Grupați cititoarele după domeniu și furnizor, cu o legătură pentru fiecare în index.
4. Verificați egalitatea hash-urilor înaintea înlocuirii selecției anterioare.
5. Păstrați XML, JSON, TAP, analiza EN/RO și Atlasurile în istoricul extern.

<a id="retained-ui-report-publication"></a>
## Publicarea rapoartelor UI păstrate

Fiecare motor păstrează raportul propriu, cu subiecții și verdictul original.
Pachetul extern de audit reține raportul, XML-ul Surefire, manifestul sursei și
auditul JSON în structura lor originală; copierea în proiect păstrează octeții HTML.

- Rulați verificatorul UI pe pachetul extern complet înaintea selecției cititorului.
- Nu transformați o indisponibilitate sau un SKIP în succes și nu reuniți motoarele.
- Cititorul de guvernanță păstrat nu este o nouă rulare MCP sau acceptanță de produs.

<a id="verification"></a>
## Verificare

<details>
<summary><strong>Verificați colectarea și publicarea fără execuții E2E</strong></summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/collect-artifacts.test.mjs tools/publication/extent-publication.test.mjs tools/verify-ui-e2e-audit.test.mjs tools/publication/linguist-governance.test.mjs
node --test tools/publication/local-extent.test.mjs
```

</details>

Controlul structurii verifică separarea directoarelor, înregistrarea locală și
rapoartele Extent cu resursele lor valide. Pachetul rulării sau arhiva originală
păstrează XML, JSON, TAP și celelalte dovezi native. Rapoartele din `current/`
își păstrează domeniul anterior.

<details>
<summary><strong>Verifică fișierele indexate ale unei rulări independente capturate</strong></summary>

Înlocuiește recorded-run-id cu numele directorului capturat sub artifacts/runs.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

Verificatorul separat al rulării controlează țintele și hash-urile înregistrate.
Verdictele native și datele originale ale analizoarelor/acoperirii își păstrează
scopul. Verificarea integrității păstrează rezultatele originale ale testelor.

<details>
<summary><strong>Rute anterioare ale raportării</strong></summary>

<a id="report-archives"></a>
<a id="extent-reports-and-evidence"></a>
<a id="extent-readers"></a>
<a id="reading-evidence"></a>

Folosiți contractele curente de mai sus pentru selecție, istoric și verificare.

</details>

Fiecare cititor deține propriile resurse locale: o imagine sau un script din
folderul altui cititor nu poate atesta această execuție. Verificarea urmărește și
resursele script/style, fără a interpreta textul literal din corpul scriptului.
Rapoartele [JaCoCo](../../docs/quality/Test_Coverage.md), datele exec și sursele
măsurării rămân alături de rezultatele native, în pachetul rulării sau arhiva originală.

Statisticile de limbaj GitHub exclud arborele release și HTML-ul generat în
directoarele Extent de publicare, execuție și agregare. Codul și HTML-ul scris
pentru proiect își păstrează atributele obișnuite.

Testul Git verifică potrivirea
căilor și detectează excluderile prea largi.
[Regulile de căi](../../.gitattributes) · [Guvernanța Linguist](../../tools/publication/linguist-governance.test.mjs)
