<a id="atlas-diagram-governance"></a>
# Guvernanța diagramelor Atlas

<a id="overview"></a>
## Prezentare generală

Această zonă adaptează contractele utile pentru diagrame din main_mcp în
componente independente de mentenanță. Deține layout-ul delimitat și regulile
de prezentare măsurată; [contractul raportului](../Report_Contract.md) deține
cititorul complet. Nu adaugă un modul Maven sau funcționalități Java la execuție.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Source["Sursa reală"] -->|fundamentează| Meaning["Semnificație asumată"]
    Archive["Reguli istorice fixate"] -->|calibrează| Rules["Verificări curente"]
    Meaning -->|ghidează| Rules
    Rules -->|validează| Render["Revizuire nativă a randării"]
    Render -->|informează| Feedback["Reparare observată și dovezi"]
```

<details>
<summary><strong>Legendă: relații și limita dovezilor</strong></summary>

- Săgețile arată intrările revizuirii și verificările acceptanței.
- O regulă istorică de stil informează contractul curent; nu certifică sursa de astăzi și nu înlocuiește inspecția documentului generat.
- O observație eșuată rămâne vizibilă în timpul reparării.

</details>

<details>
<summary><strong>Referințe și domeniul revizuirii</strong></summary>

[Înregistrările de cunoștințe](../knowledge/atlas-contracts.json) păstrează
digesturile Git fixate și extrasele. [Cazurile de componentă](diagrams/diagram-layout.test.mjs)
verifică layout-ul, referințele semantice, limitele sursei și refuzurile măsurate.
Revizuirea nativă externă furnizează capturile reale și pixelii transformați.

</details>

<a id="ownership"></a>
## Responsabilități

| Regulă istorică | Responsabilitate curentă |
|---|---|
| Scară vizuală și benzi pentru hărți ample | [Layout delimitat și reguli măsurate](diagrams/diagram-layout.mjs); [CSS](../assets/atlas.css) canonic |
| Legendă utilă în puncte | [Proiecție specifică sursei](../../tools/atlas/reader/atlas-reader-graphs.mjs): scop, contribuție la harta principală și limită |
| Dovezi locale și maturitatea nodurilor | [Contractul de referință](../../tools/atlas/calibration/atlas-reference.mjs): fațete reale, verificări independente și maturitatea cel mai puțin stabilită |
| Subgrafuri secundare colapsate | [Cititor](../../tools/atlas/reader/atlas-reader.mjs): harta principală deschisă, suportul închis, două secțiuni închise sub fiecare graf |
| Cazuri negative pentru candidați | [Teste de componentă](diagrams/diagram-layout.test.mjs) și [calibrare nativă](../../tools/atlas/calibration/atlas-calibration.mjs) |
| Orientare concisă legată de sursă | [Componenta de lectură](evidence/reading.mjs) și [cazurile independente](evidence/reading.test.mjs): răspunsuri scurte, limite comune exacte și lățime/secțiuni măsurate |
| Narațiune repetată și detalii expuse devreme | [Componenta de lectură](evidence/reading.mjs): propoziții identice, un grup de revizuire închis și stări distincte ale eșecurilor |
| Spațiu liber în diagrame | [Revizuirea dreptunghiurilor native](diagrams/diagram-layout.mjs): identitățile complete din sursă și minimum șase pixeli CSS între casete și etichete distincte |
| Bandă independentă pentru harta principală și prezentare calmă | [Componenta de lectură](evidence/reading.mjs): panou/desen pe toată lățimea, rezumat deasupra și text în secțiunile responsabile |

Reperul sursei este revizia `main_mcp`
`70a7279c2a9560d39e6bd2554cd2f96a88626692`. Regulile istorice pentru scară
vizuală, calitatea legendei și maturitatea nodurilor ghidează adaptarea.
Execuția vechilor skill-uri, serviciile MCP și Allure nu fac parte din acest modul.

<a id="repair-decisions"></a>
## Decizii de reparare

- Fără scroll orizontal: obiectele reale încap la scară lizibilă. Împarte o
  poveste prea amplă în subvederi cu sens și sursă sau folosește proză substanțială.
- Păstrează relațiile și cazurile originale în auditul adiacent; nu inventa
  noduri și nu omite un rezultat negativ pentru a face desenul să încapă.
- Fiecare diagramă are două secțiuni închise inițial: legenda și referințele
  cu dovada originală și limitele rămase. Secțiunile goale nu sunt suficiente.
- Măsoară textul real după transformările SVG, inclusiv etichetele pe mai multe
  linii. Un font mic într-o casetă înaltă nu devine o dovadă lizibilă.
- Compară referințele vizibile cu cazurile și verdictele originale ale sursei.
  Numărul verificărilor trecute nu promovează o limită parțială a aplicației.

<a id="verification"></a>
## Verificare

`HORIZONTAL_SCROLL`, `DIAGRAM_SCALE` și `DIAGRAM_DISCLOSURES` identifică
eșecurile măsurate. Proiecția sursei, geometria grafului și dovada originală au
verificări independente. Diagnosticele indică responsabilul raportului și o
reverificare concretă; markup-ul valid nu certifică singur adevărul semantic.

`DIAGRAM_SPACING` indică graful, perechea aglomerată și distanța măsurată. Mută
sau scurtează eticheta legată de sursă; păstrează relația și fontul lizibil.

`NEGATIVE_SCOPE` păstrează distincția dintre revizuirea necunoscută și cea parțială
a eșecurilor. Aceste verificări completează inspecția vizuală și comparația cu sursa.

`PRIMARY_BAND` identifică o coloană laterală, un panou/desen îngustat sau un rezumat deplasat.
Măsoară dimensiunile randate; lățimea paginii nu dovedește lățimea hărții.
`READER_NOISE` elimină textele generice și păstrează limitele în secțiunile responsabile.

`DIAGRAM_WIDTH` compară fiecare desen secundar cu lățimea panoului disponibil;
lățirea paginii exterioare nu repară un desen plafonat.

<details>
<summary><strong>Comandă pentru componentele vizate</strong></summary>

```powershell
node --test tools/atlas/reader/atlas-reading.test.mjs tools/atlas/calibration/atlas-fit.test.mjs tools/atlas/reader/atlas-reader-graphs.test.mjs tools/atlas/calibration/atlas-calibration.test.mjs tools/atlas/calibration/atlas-trace.test.mjs
```

</details>

`READER_FRAME` verifică marginile reale și fundalul uniform. `CONFIDENCE_REVIEW`
compară răspunsurile și proveniența cu sursa; cere un singur detaliu colapsat
pentru baza revizuirii. Inspectează separat cele șase secțiuni și toate diagramele.

<a id="verify-the-source-trace"></a>
### Verifică legătura cu sursa

`BUSINESS_SOURCE_TRACE` compară decizia, declarațiile concrete, tipurile cazurilor,
verdictul original și limita cu sursa. [Componenta de corelare](evidence/trace.mjs) și
[cazurile independente](evidence/trace.test.mjs) refuză metode inventate, comentarii sau
șiruri confundate cu declarații și dovezi împrumutate din alte fluxuri.

<a id="check-labels-and-arrowheads"></a>
### Verifică etichetele și vârfurile săgeților

`DIAGRAM_LABEL_SURFACE` cere măsurători native ale conturului opac al etichetelor;
păstrează toate relațiile și textul lizibil. `CONSTRUCTION_LINK` păstrează legătura
relativă și domeniul raportului separat, derivat din dovezi originale.

`DIAGRAM_LABEL_ROUTE` refuză conectorii care trec prin eticheta altei relații.
Ramurile folosesc porturi separate; conturul lizibil nu dovedește singur
apartenența corectă a etichetei. Păstrează toate capetele și textele originale.

`DIAGRAM_STYLE` inspectează fiecare formă reală, umplerea neutră, centrul liniilor și
vârful pictat al săgeții. [Verificările stilului nativ](diagrams/diagram-style.mjs) adaptează principiile arhivate la
primitivele actuale; o clasă pe container nu reprezintă o observație vizuală.

<a id="keep-questions-and-construction-proof"></a>
### Păstrează întrebările și dovada construcției

[Verificările întrebărilor din sursă](evidence/questions.mjs) păstrează fiecare întrebare deschisă și
cerința sa originală de dovezi. Răspunsul delimitat trebuie să citeze implementarea și
verificarea independentă ale aceleiași fațete; nu poate promova acceptanța.

[Verificările randării construcției](evidence/extent.mjs) inspectează raportul Extent derivat,
detaliile complete ale refuzului și atribuirea vizibilă către sursa și cititorul originale.
[Contraexemplele de componentă](../../tools/atlas/calibration/atlas-question-style.test.mjs) verifică
independent lipsa dovezilor, săgețile ascunse, etichetele deplasate și hint-urile tăiate.

Titlurile detaliilor despre întrebări sunt derivate din clasificările efective. Comparația nativă a fațetelor include titlul, fiecare întrebare originală și răspunsul; transformarea unei limite a sursei într-o afirmație de acceptanță este refuzată de verificările existente ale domeniului.

<a id="verify-routing-and-diagram-density"></a>
### Verifică traseele și densitatea diagramelor

[Rutarea conectorilor](diagrams/diagram-routing.mjs) rotunjește vârfurile ortogonale reale cu limite pentru colțuri. [Cazurile independente](diagrams/diagram-routing.test.mjs) acoperă trasee scurte și inversate, vârfuri repetate, translația, porturile păstrate și coordonatele invalide. Verificările native ale distanțelor și săgeților rămân necesare.

[Verificările de compactitate](diagrams/diagram-density.mjs) inspectează înălțimea nativă reală a diagramei și conținutului, geometria nodurilor vizibile, textul și liniile. [Componentele independente](diagrams/diagram-density.test.mjs) refuză spațiul vertical gol, nodurile umflate, conectorii groși, măsurătorile lipsă și textul minuscul. DIAGRAM_DENSITY numește graful și o remediere limitată; verificările existente ale sursei și distanțelor rămân active.
