<a id="atf-artifacts"></a>
# Artefacte ATF

<a id="overview"></a>
## Prezentare generală

Fiecare execuție independentă scrie dovezile în `runs/<unique-id>/`. Git urmărește
raportul Extent local selectat în `reports/local/`.

Directorul `reports/current/` păstrează rapoartele anterioare. Reviziile istorice
EN/RO și Atlasurile rămân sub `ATF_EVIDENCE_ROOT`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
Source["Sursă + profil"] -->|înregistrează| Bundle["Pachetul rulării"]
Bundle -->|păstrează| Evidence["Dovezi native"]
Bundle -->|publică raportul Extent selectat| Reader["Indexul raportului local"]
```

<details>
<summary><strong>Legendă: păstrare și selecție</strong></summary>

- Pachetul rulării leagă selecția aprobată și rezultatele native de revizia sursei.
- Indexul local trimite la raportul Extent selectat și la înregistrarea publicării.
- Rapoartele din `reports/current/` își păstrează identitățile și verdictele anterioare.

</details>

<a id="governed-test-runs"></a>
## Rulări de test guvernate

Stările rulării sunt RUNNING, apoi COMPLETE sau INCOMPLETE. Stările pașilor sunt
PASSED, ANALYZED, PREPARED, FAILED, INCOMPLETE sau BLOCKED. Citește scopul lor:
pregătirea nu execută teste, iar analiza terminată cere revizuirea constatărilor.

Planul `all` include acoperirea, controalele Node, pregătirea și analiza calității,
precum și Extent. Rezultatele native ale pasului de acoperire numără fiecare caz o
singură dată. Controlul compară clasele raportate cu inventarele unitare și de
componentă ale modulelor și înregistrează separat guvernanța Java.

Directoarele dovezilor folosesc tipul pasului, cu un identificator când acel tip
are mai mulți pași. Dovezile Maven păstrează `native/<module>/TEST-*.xml`, iar acoperirea
păstrează `coverage/<module>/report/index.html`, înregistrarea calității rămâne la
quality/quality/audit/run.json, iar raportul Extent este
extent/report/ATFCoreAggregateExtentReport.html. Aceste căi sunt relative la
rădăcina unică a rulării.

README.md trimite la artefactele înregistrate, iar run.json
le păstrează identitățile și hash-urile. --plan afișează JSON doar la ieșirea standard.

<a id="ownership"></a>
## Responsabilități

| Conținut | Locație |
|---|---|
| Înregistrarea rulării, loguri/XML originale și rezultate măsurate | `runs/<unique-id>/` |
| HTML Extent nativ din acea rulare | `runs/<unique-id>/extent/` |
| Raport Extent local urmărit, înregistrare și resurse necesare | [Ghidul publicării](reports/README.md#publish-local-extent) · `reports/local/` |
| Rapoarte Extent anterioare și resurse necesare | [Ghidul rapoartelor](reports/README.md#current-selection-and-history) · `reports/current/` |
| Revizii și audituri istorice EN/RO | Istoric extern, sub identitatea rulării originale |
| Înțelegerea proiectelor | [Modulul Atlas](../atf-atlas/README.md), cu rezultate externe |
| Contextul reviziilor finalizate | [Dovezi de revizie](../docs/quality/Review_Evidence.md) |

```text
artifacts/
  README.md
  runs/
    <unique-id>/
      README.md
      run.json
      <kind>/
      extent/
  reports/
    README.md
    local/
      index.html
      receipt.json
      report/ATFCoreAggregateExtentReport.html
    current/
      index.html
      e2e/playwright/ExtentReport.html
      e2e/selenium/ExtentReport.html
      governance/atlas-construction/ExtentReport.html
```

Git urmărește ghidurile și publicarea locală. Pachetele rulărilor și selecția
anterioară sunt rezultate ignorate.

Fiecare rulare are `README.md` și `run.json` în rădăcină. Directoarele pașilor
păstrează tipul, starea, logurile originale și XML-ul nativ.

HTML-ul Extent nativ aparține directorului extent/. Rezultatele acoperirii și
analizoarelor își păstrează tipul și sensul. Înregistrarea reține artefactele
capturate și hash-urile lor.

Rulează [comanda independentă](../docs/testing/execution/Testing_Commands.md#standalone-execution)
dintr-un checkout cu sursa comisă. Catalogul leagă profilurile aprobate de ancore
de sursă de încredere, hash-uri și argumente fixe ale comenzilor. Planul descrie selecția aprobată.

Inspectează fiecare control și rezultatele native înaintea acceptării unei afirmații.
Păstrează rezultatele originale ale controalelor eșuate sau incomplete cu înregistrarea
terminală. Un raport absent, un test omis ori un producător eșuat nu oferă dovadă de reușită.

<a id="verification"></a>
## Verificare

<details>
<summary><strong>Verificați structura și controalele negative ale publicării</strong></summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/publication/extent-publication.test.mjs
```

</details>

Controlul structurii verifică înregistrarea publicării, HTML-ul Extent, legăturile
din index și resursele locale necesare. Datele native rămân în pachetul rulării.

<details>
<summary><strong>Verifică identificatorii de fișier și hash-urile înregistrate ale unei rulări</strong></summary>

Înlocuiește recorded-run-id cu numele directorului rulării capturate.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

Controlul separat --verify validează țintele și hash-urile indexate ale rulării.
Reușita lui confirmă integritatea pachetului. [Contractul rapoartelor](reports/README.md)
păstrează verdictele originale ale execuției și limitele dovezii.
