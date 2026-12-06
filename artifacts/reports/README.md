<a id="extent-reports-and-evidence"></a>
# Rapoarte Extent și dovezi

<a id="overview"></a>
## Prezentare generală

Deschide [indexul local](local/index.html) pentru raportul publicat și revizia sursei. Consultă [pachetul rulării](../README.md#governed-test-runs) pentru selecția completă, XML-ul original și jurnale.

<a id="where-to-read-extent-reports"></a>
<a id="extent-readers"></a>
## Unde citim rapoartele Extent

| Raport | Rută | Domeniul dovezii |
|---|---|---|
| Raportare locală | [Index](local/index.html) și [înregistrare](local/receipt.json) | Etapa agregată Extent dedicată |
| Playwright păstrat | `current/e2e/playwright/` | Selecția Playwright originală |
| Selenium păstrat | `current/e2e/selenium/` | Selecția Selenium originală |
| Guvernanță păstrată | `current/governance/atlas-construction/` | Dovezi istorice de construcție și de componentă |

Fiecare director păstrat conține propriul fișier `ExtentReport.html`. Când există, `current/index.html` conține revizia și selecția originale, precum și limitele dovezii. Începe cu indexul raportului pe care vrei să îl citezi.

<a id="standalone-reporting-receipt"></a>
## Înregistrarea independentă a raportării

Profilul `extent` execută [suita agregată de raportare](../../atf-reporting/src/test/resources/suites/framework-aggregate.xml) dintr-o copie izolată. Profilul `all` rulează aceeași etapă Extent alături de celelalte verificări. Pornește oricare profil dintr-o copie cu modificările înregistrate în Git.

- **Raport** · `extent/report/ATFCoreAggregateExtentReport.html` în directorul rulării.
- **Manifest nativ** · `extent/native-aggregate/README.md` înregistrează contoarele agregate.
- **Indexul rulării** · `README.md` și `run.json` leagă rezultatele controalelor, XML-ul nativ, jurnalele și amprentele.

<details>
<summary><strong>Planifică și execută selecția Extent existentă de raportare</strong></summary>

```powershell
node tools/testing/run.mjs extent --plan
node tools/testing/run.mjs extent
```

</details>

Planul afișează doar JSON. Acceptanța externă sau live folosește fluxul configurat pentru ea.

<a id="publish-local-extent"></a>
<a id="publish-the-local-extent-reader"></a>
## Publicarea raportului Extent local

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Run["Rulare all"] -->|furnizează| Check{"Eligibil?"}
    Check -->|da| Publish["Copie HTML"]
    Publish -->|scrie| Index["Index și dovadă"]
    Check -->|nu| Retain["Rulare originală"]
```

<details>
<summary><strong>Legendă — dovada originală și publicarea locală</strong></summary>

- Publicatorul verifică rularea înainte de a copia HTML-ul Extent original și resursele sale locale.
- O rulare neeligibilă își păstrează dovezile. Publicarea validă păstrează domeniul și verdictele etapei Extent.

</details>

| Control | Ce trebuie să corespundă |
|---|---|
| Identitatea rulării | `all`, `COMPLETE` și revizia curentă înregistrată în Git |
| Rezultatele verificărilor | Ordinea și stările etapelor, inventarul reconciliat pe grupe și Extent `PASSED` |
| Fișierele originale | Amprentele înregistrate, un raport Extent, manifestul nativ și resursele sale locale |

<details>
<summary><strong>Verifică rularea și publică selecția de raportare</strong></summary>

Înlocuiește `recorded-run-id` cu numele directorului original din `artifacts/runs/`.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
node tools/publication/local-extent.mjs 'recorded-run-id'
node tools/collect-artifacts.mjs --check-layout artifacts
```

</details>

Git urmărește `local/index.html`, `local/receipt.json` și fișierele selectate din `local/report/`. Dovezile unitare, de componentă, de guvernanță, acoperire și calitate rămân în rularea sursă.

<a id="how-to-read-the-evidence"></a>
<a id="reading-evidence"></a>
## Cum citim dovezile

| Întrebare | Deschide | Ce verifici |
|---|---|---|
| Ce s-a executat? | Înregistrarea rulării și XML-ul nativ | Revizia sursei, comanda, subiecții și stările originale |
| Ce a dovedit testul? | Aserțiunea și rezultatul observat | Așteptarea independentă, rezultatul real și cauza păstrată |
| Este raportul coerent? | HTML-ul Extent, înregistrarea și atașamentele | Contoare, stări și resurse din aceeași rulare |

Păstrează rezultatele originale FAIL și SKIP. Distinge dovezile framework-ului, ale componentelor și ale aplicației reale. Copierea păstrează domeniul și identitatea rulării originale.

<a id="ownership"></a>
## Responsabilități

- [Raportarea](../../atf-reporting/README.md) produce raportul. Responsabilul fiecărui test deține aserțiunea.
- [Publicatorul](../../tools/publication/local-extent.mjs) admite și înregistrează copia locală. [Contractul artefactelor](../README.md) definește stocarea rulării.
- [Strategia de testare](../../docs/testing/Testing.md) definește limitele dovezii. [JaCoCo](../../docs/quality/Test_Coverage.md) își păstrează dovezile de măsurare separate.

<a id="collection"></a>
## Colectare

Pentru capturile brute mai vechi, colectorul scrie rularea completă, manifestul și amprentele într-o locație externă nouă. Rulările independente înregistrează deja fișierele native în pachetul original.

<details>
<summary><strong>Colectează dovezile originale în istoricul extern</strong></summary>

```powershell
$sourceRoot = (Get-Location).Path
$evidenceRoot = $env:ATF_EVIDENCE_ROOT
if (-not $evidenceRoot) { throw 'Set ATF_EVIDENCE_ROOT outside the checkout' }
node tools/collect-artifacts.mjs --source "$sourceRoot" --output "$evidenceRoot" --run-id review-run
```

</details>

<a id="current-selection-and-history"></a>
<a id="report-archives"></a>
## Selecție curentă și istoric

1. Păstrează captura originală completă, inclusiv eșecurile native, XML, JSON, TAP, analiza EN/RO și rezultatele Atlas.
2. Selectează HTML-ul Extent original cu resursele sale locale. Grupează rapoartele păstrate după subiect și furnizor.
3. Verifică identitatea amprentelor înainte de a schimba selecția păstrată. Leagă fiecare raport din index.

<a id="retained-ui-report-publication"></a>
### Publicarea rapoartelor UI păstrate

Păstrează raportul, subiecții originali și verdictul fiecărui motor. Înainte de a selecta un raport păstrat, verifică pachetul extern complet cu verificatorul UI. Păstrează octeții HTML, XML-ul Surefire, manifestul sursei și JSON-ul de audit în structura originală.

Rapoartele de guvernanță păstrate descriu verificările istorice de construcție. Păstrează istoricul motoarelor și rezultatele indisponibile sub identitățile originale.

<a id="verification"></a>
## Verificare

| Control | Dovadă |
|---|---|
| Structura publicării | Proprietarul raportului și resurselor, înregistrarea locală și indexul |
| Integritatea rulării | Țintele și amprentele înregistrate |
| Statistici de limbaj | Căile Extent generate și `release/**` excluse din Linguist |

<details>
<summary><strong>Verifică local colectarea, publicarea și potrivirea căilor</strong></summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/collect-artifacts.test.mjs tools/publication/extent-publication.test.mjs tools/verify-ui-e2e-audit.test.mjs tools/publication/linguist-governance.test.mjs
node --test tools/publication/local-extent.test.mjs
```

</details>

<details>
<summary><strong>Verifică fișierele indexate ale unei rulări independente capturate</strong></summary>

Înlocuiește `recorded-run-id` cu numele directorului capturat din `artifacts/runs/`.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

Verifică legăturile către scripturi și stiluri ca resurse ale raportului. Păstrează verdictele native la verificarea integrității. Consultă [atributele căilor](../../.gitattributes) și [controalele Linguist](../../tools/publication/linguist-governance.test.mjs) pentru limitele exacte ale fișierelor generate.
