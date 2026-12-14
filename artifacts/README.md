<a id="atf-artifacts"></a>
# Artefacte ATF

<a id="overview"></a>
## Prezentare generală

Începe cu pachetul rulării ca să verifici ce s-a executat. Deschide [indexul Extent local](reports/local/index.html) pentru selecția de raportare publicată. Consultă [ghidul rapoartelor](reports/README.md) ca să alegi raportul potrivit.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Run["Rulare"] -->|înregistrează| Bundle["Pachet"]
    Bundle -->|păstrează| Native["Fișiere native"]
    Bundle -->|furnizează| Gate{"Eligibil?"}
    Gate -->|publică| Reader["Extent"]
```

<details>
<summary><strong>Legendă — dovezile rulării și selecția raportului</strong></summary>

- Pachetul păstrează rezultatele native pentru rularea și revizia selectate.
- Controlul de publicare admite raportul Extent dintr-o rulare `all` eligibilă.

</details>

<a id="governed-test-runs"></a>
## Rulări de test guvernate

Începe cu `artifacts/runs/<unique-id>/README.md`. Fișierul `run.json` consemnează selecția, revizia sursei, rezultatele verificărilor și amprentele artefactelor. Căile din tabel sunt relative la directorul acelei rulări.

| Dovadă | Cale în rulare |
|---|---|
| Rezultate Maven originale | `<step>/native/<module>/TEST-*.xml` |
| Acoperire Java și contoare pe grupe | `coverage/<module>/report/index.html` și `coverage/cohorts.json` |
| Înregistrarea analizei statice | `quality/quality/audit/run.json` |
| Raport Extent nativ | [Calea raportului](reports/README.md#standalone-reporting-receipt) |

[Comanda independentă](../docs/testing/execution/Testing_Commands.md#standalone-execution) leagă profilul aprobat de reperele sursei, amprente și argumente fixe. Folosește o copie cu modificările înregistrate în Git. Planul afișează doar JSON.

- **Starea rulării** începe la `RUNNING` și se încheie cu `COMPLETE` sau `INCOMPLETE`.
- **Starea etapei** poate fi `PASSED`, `ANALYZED`, `PREPARED`, `FAILED`, `INCOMPLETE` sau `BLOCKED`.
- **Dovada** vine din fișierele native ale fiecărei etape. Revizuiește constatările după `ANALYZED`. `PREPARED` consemnează pregătirea. Păstrează rezultatele eșuate, incomplete și omise cu starea originală.

Profilul `all` rulează acoperirea, controalele Node, pregătirea analizei, analiza și Extent. Contoarele Java reconciliază invocările native cu inventarele unitare și de componentă. Guvernanța Java are o grupă separată.

<a id="ownership"></a>
## Responsabilități

| Destinație | Ce conține | Git |
|---|---|---|
| `runs/<unique-id>/` | Rularea individuală, dovezile native și amprentele | Ignorat |
| [`reports/local/`](reports/README.md#publish-local-extent) | HTML-ul Extent selectat, resursele, indexul și înregistrarea | Urmărit |
| [`reports/current/`](reports/README.md#current-selection-and-history) | Rapoarte Extent mai vechi, când sunt păstrate | Ignorat |
| `ATF_EVIDENCE_ROOT` | Audituri istorice, revizii EN/RO și [rezultate Atlas](../atf-atlas/README.md) | Extern |

Păstrează directorul rulării cu fișierele originale. Consultă [dovezile de revizie](../docs/quality/Review_Evidence.md) când citezi o revizie încheiată.

<a id="verification"></a>
## Verificare

| Afirmație | Control |
|---|---|
| Raportul publicat și resursele corespund înregistrării | Structura publicării |
| Căile și amprentele înregistrate ale pachetului corespund | Verificarea rulării independente |
| Selecția a trecut în domeniul declarat | Verdicte originale și rezultate native |

<details>
<summary><strong>Verifică structura și controalele negative ale publicării</strong></summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/publication/extent-publication.test.mjs
```

</details>

<details>
<summary><strong>Verifică rutele și amprentele înregistrate ale unei rulări</strong></summary>

Înlocuiește `recorded-run-id` cu numele directorului rulării capturate.

```powershell
node tools/testing/run.mjs --verify 'recorded-run-id'
```

</details>

Consultă verdictele originale și limitele dovezii în [contractul rapoartelor](reports/README.md).

[Controlul comun pentru rapoarte](../.github/workflows/report-artifacts.yml) verifică destinațiile din [profilul proiectului](../config/atf-report-artifacts.json).
