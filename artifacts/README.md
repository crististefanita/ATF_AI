<a id="atf-artifacts"></a>
# Artefacte ATF

<a id="overview"></a>
## Prezentare generală

Acest director separă dovezile rulărilor independente de rapoartele Extent selectate.
Lansatorul menținut scrie fiecare execuție în `runs/<unique-id>/`, ignorat de Git;
reports/current păstrează publicarea anterioară pentru citire. Reviziile istorice
EN/RO și Atlasurile își păstrează responsabilitatea externă sub ATF_EVIDENCE_ROOT.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
Source["Sursă + profil"] -->|înregistrează| Archive["Pachetul rulării"]
Archive -->|rezumă| Extent["README-ul rulării"]
Extent -->|trimite la| Reader["Dovezi native"]
```

<details>
<summary>Legendă: păstrare și selecție</summary>

- Săgețile arată înregistrarea execuției legate de sursă și punctul său de citire.
- Fiecare rulare păstrează selecția, rezultatele independente ale controalelor și dovezile native originale.
- Rapoartele selectate în reports/current își păstrează identitățile și verdictele anterioare.

</details>

<a id="governed-test-runs"></a>
## Rulări de test guvernate

Stările rulării sunt RUNNING, apoi COMPLETE sau INCOMPLETE. Stările pașilor sunt
PASSED, ANALYZED, PREPARED, FAILED, INCOMPLETE sau BLOCKED. Citește scopul lor:
pregătirea nu execută teste, iar analiza terminată cere revizuirea constatărilor.

Directoarele dovezilor folosesc tipul pasului, cu un identificator când acel tip
are mai mulți pași. Dovezile Maven păstrează `native/<module>/TEST-*.xml`; acoperirea
păstrează `coverage/<module>/report/index.html`, înregistrarea calității rămâne la
quality/quality/audit/run.json, iar raportul Extent este
extent/report/ATFCoreAggregateExtentReport.html. Aceste căi sunt relative la
rădăcina unică a rulării.

README.md trimite la artefactele înregistrate; run.json
le păstrează identitățile și hash-urile. --plan afișează JSON doar la ieșirea standard.

<a id="ownership"></a>
## Responsabilități

| Conținut | Locație |
|---|---|
| Înregistrarea rulării, loguri/XML originale și rezultate măsurate | `runs/<unique-id>/` |
| HTML Extent nativ din acea rulare | `runs/<unique-id>/extent/` |
| Rapoarte Extent și resurse necesare | [Rapoarte](reports/README.md) și reports/current |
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
    current/
      index.html
      e2e/playwright/ExtentReport.html
      e2e/selenium/ExtentReport.html
      governance/atlas-construction/ExtentReport.html
```

Un checkout curat conține ghidurile menținute; rulările și cititoarele selectate
sunt rezultate locale ignorate. Fiecare rulare are README.md și run.json în
rădăcină. Directoarele pașilor păstrează tipul, starea, logurile originale și
XML-ul nativ.

Doar extent/ conține HTML Extent nativ; rezultatele acoperirii și
analizoarelor își păstrează tipul și sensul. Înregistrarea reține artefactele
capturate și hash-urile lor.

Rulează [comanda independentă](../docs/testing/Testing_Commands.md#standalone-execution)
dintr-un checkout cu sursa comisă. Catalogul leagă profilurile aprobate de ancore
de sursă de încredere și hash-uri; nu acceptă comenzi generate de un LLM sau
intrări shell arbitrare. Planul descrie selecția fără a oferi dovadă de execuție.

Inspectează fiecare control și rezultatele native înaintea acceptării unei afirmații.
O orchestrare terminată poate avea un control eșuat sau incomplet; păstrează acel
rezultat. Un raport absent, un test omis ori un producător eșuat nu oferă dovadă de reușită.

<a id="verification"></a>
## Verificare

<details>
<summary>Verificați structura și controalele negative ale publicării</summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/publication/extent-publication.test.mjs
```

</details>

Controlul structurii verifică separarea directoarelor și HTML-ul Extent,
indexul și resursele locale ale cititoarelor selectate. Respinge fișierele străine,
legăturile simbolice și datele native amestecate în cititoarele selectate.

<details>
<summary>Verifică identificatorii de fișier și hash-urile înregistrate ale unei rulări</summary>

Înlocuiește recorded-run-id cu numele directorului rulării capturate.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

Controlul separat --verify validează țintele și hash-urile indexate ale rulării.
Reușita lui confirmă integritatea pachetului; [contractul rapoartelor](reports/README.md)
păstrează verdictele originale ale execuției și limitele dovezii.
