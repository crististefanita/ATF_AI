<a id="isolated-development-and-synchronization"></a>
# Dezvoltare izolată și sincronizare

Verificarea folosește un JDK 21 complet. Modulele aplicației păstrează ținta Java 11; [granița bibliotecii de guvernanță](../../governance/shared/README.md) necesită Java 21 numai în guvernanță.

<a id="working-roles"></a>
## Rolurile locațiilor

| Rolul locației | Scop |
|---|---|
| Checkout de dezvoltare | Modificări ale surselor și documentației pe main |
| Checkout live | Destinație separată de sincronizare pentru puncte de control verificate |
| Rădăcină de lucru externă | Copii temporare de validare, cache-uri comune și dovezi păstrate ale rulărilor |
| Ramura main_mcp | Implementarea originală păstrată |

Compilează într-o copie temporară a reviziei pe care o verifici. Pentru fiecare
rulare de acceptanță, folosește o copie nouă de validare sau un director unic
pentru dovezi.

- **Profil guvernat.** Pornește [instrumentul de rulare a testelor](../Testing.md#governed-test-runs)
  din checkout-ul curat. Acesta pregătește copiile de validare și indexează
  rezultatele în directorul ignorat artifacts/runs al apelantului.
- **Rulare manuală Maven.** Rezolvă căile externe din rădăcina reactorului de
  dezvoltare înainte de a crea directoarele. Pregătește o copie unică de
  validare și rulează Maven din rădăcina reactorului din acea copie.

Pentru rularea manuală, folosește `ATF_WORK_ROOT` sau directorul vecin
`.atf-work`, în afara ambelor checkout-uri sursă. Rezolvă căile cu secvența
de mai jos.

<details>
<summary><strong>Rezolvă căile externe pentru validare</strong></summary>

```powershell
$projectRoot = (Get-Location).Path
$workRootInput = if ($env:ATF_WORK_ROOT) {
    $env:ATF_WORK_ROOT
} else {
    Join-Path (Split-Path -Parent $projectRoot) '.atf-work'
}
$workRoot = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($workRootInput)
$validationRoot = Join-Path $workRoot 'validation'
$mavenCache = Join-Path $workRoot 'cache/m2'
$evidenceRoot = Join-Path $workRoot 'runs'
```

</details>

În feedback, `${ATF_WORK_ROOT}/…` desemnează o locație sub rădăcina externă rezolvată. Folosește calea efectivă în PowerShell.

<a id="checkpoint-workflow"></a>
## Fluxul punctelor de control

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Edit["Editare"] -->|fixează| Stage["Instantaneu"]
    Stage -->|verifică| Verify["Verificare"]
    Verify -->|publică| Sync["Sincronizare"]
    Verify -. eșec .-> Edit
    Sync -. divergență .-> Stage
```

<details>
<summary><strong>Legendă — revizia punctului de control</strong></summary>

- Traseul continuu duce instantaneul izolat prin verificare până la sincronizare.
- O verificare eșuată revine la editare. Divergența cere un instantaneu nou și o nouă verificare.

</details>

1. Inspectează bazele Git și modificările în așteptare din dezvoltare și live.
   Consemnează lacuna observată și un criteriu de acceptanță verificabil în
   [feedback](../../feedback/README.md).
2. Modifică numai checkout-ul de dezvoltare. Păstrează schimbările bibliotecilor în
   modulul responsabil, iar suportul produsului în atf-tests.
3. Pregătește un instantaneu separat cu întreaga stare dorită a sursei. Păstrează
   proveniența, inclusiv commit-ul de bază și orice diferență neînregistrată folosită
   pentru validare.
4. Rulează verificările native afectate, suita locală/de guvernanță și acceptanța
   de browser/raportare potrivită. [Ghidul comenzilor](Testing_Commands.md) deține rețetele de execuție.
5. Păstrează observațiile eșuate și inspectează artefactele. Revizuiește diferențele
   de sursă și documentație, apoi înregistrează punctul de control verificat pe main.
6. Reconciliază și validează ediția română față de revizia aleasă din main,
   folosind
   [fluxul edițiilor](../../governance/Readme_Editions.md#synchronization-and-review).
   Reverifică ambele ramuri sursă, referințele lor remote și checkout-ul live
   pentru modificări concurente. Dacă au apărut divergențe, păstrează acele
   modificări și verifică din nou perechea reconciliată. Publică reviziile
   verificate main și main_RO prin push-uri normale fast-forward.
7. Actualizează fiecare checkout live după publicare. Preia referința
   publicată și integrează ramura origin corespunzătoare cu `--ff-only`.
   Pentru acea ramură, compară commit-ul exact din dezvoltare, live și remote.

Sincronizarea Git aduce în live sursele urmărite și documentația menținută.
Folosește următoarele locații pentru rezultate.

- Păstrează rezultatele compilării, binarele de browser descărcate, cache-urile
  și jurnalele intermediare în directoarele externe de validare și dovezi.
- Când responsabilul selectează explicit dovezile, publică doar setul minim.
  Copiază câte un vizualizator Extent auditat pentru UI-ul păstrat al fiecărui
  motor în artifacts/reports/current din live și câte un HTML Atlas pentru
  fiecare proiect în ${ATF_EVIDENCE_ROOT}/atlas/current.
  [Contractul publicării artefactelor](../../../artifacts/README.md) reglementează
  aceste destinații locale ignorate, separat de Git și de compilare.
- Păstrează dosarele rulărilor guvernate în directorul ignorat artifacts/runs al apelantului.
  Păstrează în istoricul extern punctele de control selectate pentru retenție îndelungată.
- Păstrează în istoricul extern controalele temporare de randare și capturile Atlas anterioare.
- Inventarul publicării consemnează identitățile sursei capturate; selectarea unui
  instantaneu nu îl transformă în cel mai recent HEAD.

Nu rula compilări simultane în același director, nu opri procese fără legătură,
nu suprascrie dovezi anterioare și nu folosi `reset --hard` sau `git clean` pentru sincronizare.

<a id="module-and-documentation-changes"></a>
## Schimbări ale modulelor și documentației

Actualizează README-ul unui modul când se schimbă contractul public, dependențele,
resursele sau verificarea. Păstrează concisă [prezentarea principală](../../../README.md).
Regulile proiectului aparțin acestor ghiduri responsabile; main nu conține `AGENTS.md`
sau un strat activ de instrucțiuni pentru agenți/skill-uri.
[Arhitectura](../../architecture/Architecture.md) definește limitele dintre module; README-urile pachetelor
explică responsabilitățile locale ale implementării. [Politica de revizuire](../../governance/Code_And_Documentation_Policy.md)
canonică definește lista de verificare; ghidurile modulelor descriu numai aplicarea ei concretă.

Guvernanța din atf-governance verifică responsabilitățile modulelor, limitele surselor și
documentația menținută. Modificările unui control trebuie să păstreze un fixture util
care eșuează sau o regresie comportamentală; simpla mutare a sursei nu justifică
slăbirea unei limite.

<a id="feedback-and-closure"></a>
## Feedback și închidere

Consemnează ce s-a întâmplat, ce așteptai, cine răspunde de problemă și cum
o poți reproduce. Închide observația după ce trec verificările declarate.
Înregistrează ca dovezi de închidere revizia sursei, comanda exactă și
artefactele externe păstrate.

Păstrează dovezile istorice la limitele lor originale. Mută regulile durabile în
documentul responsabil și menține vizibilă activitatea deschisă în
[registrul de feedback](../../feedback/README.md).
