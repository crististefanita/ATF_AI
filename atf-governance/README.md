# atf-governance

Guvernanța aplică biblioteca comună granițelor dintre module, disciplinei surselor, selecției testelor și documentației. Modulul deține regulile specifice ATF și rulează testele native din arborele de test.

<a id="overview"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Contract |
|---|---|
| Rezultat | [Constatări cu regulă, indicație de corecție și reverificare](../docs/governance/guides/Failure_Diagnostics.md#message-structure) |
| Limita integrării | Inspecția sursei și fixture-urile controlate verifică contractele declarate |
| Verificare | [Suita locală](src/test/resources/suites/framework-governance.xml): Arhitectură, documentație și controale de încălcare/corecție |

<a id="module-technologies"></a>
<details>
<summary><strong>Tehnologii — roluri și scopuri Maven</strong></summary>

| Tehnologie | Rol în modul | Scop Maven |
|---|---|---|
| [Governance Kit](../docs/governance/shared/README.md) | Algoritmi portabili de inspecție și fapte imuabile | `compile` |
| TestNG | Hook-uri de ciclu de viață și contracte de test | `compile` |
| ArchUnit | Limitele dependențelor compilate de execuție | `test` |
| [Core](../atf-core/README.md) | Contracte neutre, configurare și ciclu de viață | `test` |
| [API](../atf-api/README.md) | Execuție HTTP reutilizabilă și aserțiuni asupra răspunsului | `test` |
| [Playwright adapter](../atf-playwright/README.md) | Compoziția furnizorilor și verificarea browserului | `test` |
| [Selenium adapter](../atf-selenium/README.md) | Compoziția furnizorilor și verificarea browserului | `test` |
| [Reporting backend](../atf-reporting/README.md) | Verificări ale integrării opționale Extent | `test` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Helpere private partajate pentru verificare | `test` |

`compile` oferă API-uri de compilare și execuție; `runtime` adaugă implementarea la execuție. `provided` este suport de compilare, iar `test` rămâne în verificarea privată a modulului. [POM-ul modulului](pom.xml) deține declarațiile directe și versiunile moștenite; dependențele tranzitive nu sunt duplicate în tabel.

Coordonate: `com.ai:atf-governance:1.0.0`. [Părintele](../pom.xml) stabilește ținta Java 11.
Numai guvernanța țintește Java 21; modulele aplicației păstrează Java 11.

</details>

<a id="module-boundary"></a>
### Granița modulului

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Cases["Controale negative"] -->|probează| Rules["Reguli guvernanță"]
    Rules -->|inspectează| Source["Surse proprii"]
    Rules -->|raportează| Finding["Constatare și indiciu"]
```

<details>
<summary><strong>Legendă — inspecție și remediere</strong></summary>

- Regulile inspectează sursele selectate. Constatările indică responsabilul, remedierea și reverificarea.
- Controalele negative resping un defect precis și acceptă remedierea lui.

</details>


<a id="auditable-quality-maintenance"></a>
## Mentenanță auditabilă a calității

[Punctul de intrare QualityAudit](src/main/java/com/atf/governance/QualityAudit.java)
coordonează guvernanța nativă și analizoarele dintr-o copie fixată.
Păstrează rapoartele originale, respinge intrările incomplete și verifică scopul main/test.
[Ghidul auditului](../docs/quality/Static_Analysis.md#maintained-audit-command) deține comenzile
colapsate, stările, limitele blocării și structura dovezilor.

[Ciclul guvernat de îmbunătățire](../docs/quality/Static_Analysis.md#governed-improvement-loop)
leagă observații, contraexemple, corecții și cunoaștere revizuită.
[Evaluatorul documentației API](src/main/java/com/atf/governance/documentation/api/DocumentationApiSettingsRules.java)
deține faptele configurației în spatele fațadei Markdown existente.

[Regulile Markdown comune](../docs/governance/shared/README.md#reuse-and-local-responsibility)
parsează ancore, fragmente de cod, celule de tabel și secțiuni colapsabile. [Contractul fragmentelor](../docs/governance/guides/practices/Documentation_Best_Practices.md#fragment-truth)
definește țintele acceptate și verificările contextelor literale.

<a id="ownership"></a>
<a id="reusable-project-review"></a>
## Revizia reutilizabilă a proiectelor

[ProjectGovernance](src/main/java/com/atf/governance/review/ProjectGovernance.java)
inspectează sursele unui proiect Maven explicit prin AST și reguli Markdown comune.
Păstrează intrările exacte și recomandări cu indicii, fără a executa codul țintei.
[Contractul portabil](../docs/governance/Code_And_Documentation_Policy.md#portable-project-review)
deține comenzile colapsate, perimetrul, ieșirile și limitele dovezii.

[Adoptarea](../docs/governance/guides/Portable_Review_Adoption.md) deține trierea
față de regulile acceptate ale țintei, înainte de adoptarea ca poartă locală.

| Responsabil | Contract |
|---|---|
| ProjectReviewInputs | Admiterea surselor, copie, hashuri și dovezi |
| ProjectJavaRules | Sintaxă, comentarii și metrici distincte pentru declarații/fișiere |
| ProjectDocumentationRules | Lizibilitate comună fără schema locală |

## Responsabilități

| Rădăcină de surse | Responsabilitate |
|---|---|
| [Reguli main](src/main/java/com/atf/governance) | Inspecția arhitecturii, surselor, documentației și traducerilor |
| [Contracte adnotate](src/test/java) | Verificări existente de guvernanță, disciplină a surselor și fixture-uri negative |
| [Inventar de metode](src/test/resources/governance) | Toate cele 660 de metode menținute din cele șapte rădăcini de test |
| [Suită implicită](src/test/resources/suites/framework-governance.xml) | Selecție explicită a claselor proprii |

Bibliotecile runtime sunt dependențe de test pentru descoperirea furnizorilor și
compilarea exemplelor documentate. Helperele pentru surse vin din clasificatorul
tests al Core, în scop test. Niciuna dintre aceste categorii nu devine dependență
runtime pentru consumatorii JAR-ului cu reguli.

<a id="verification-packages"></a>
<details>
<summary><strong>Pachete de verificare și fixture-uri private</strong></summary>

Cei patru responsabili ai reviziei portabile formează familia înregistrată explicit com.atf.governance.review. Controlul de creștere/substituție respinge helperii nerevizuiți.

Regulile și controalele private folosesc com.atf.governance. Verificările limitelor sursei UI stau în subgrupul ui: inspectează arhitectura, fără a deține comportamentul browser-ului. Aceeași familie de reguli guvernează namespace-urile de test ale tuturor modulelor.

Vezi [harta pachetelor de verificare](../docs/testing/Module_Test_Ownership.md#verification-package-map) pentru reguli, excepții exacte și obligațiile migrării.

</details>

<a id="execution"></a>
## Execuție

Folosește prima comandă pentru guvernanță și modulele necesare din reactor.
Ruleaz-o pe a doua pentru verificarea completă a reactorului.

Testele bibliotecilor rulează în modulele responsabile înaintea guvernanței.
Profilurile pentru browser și agregare păstrează selecții independente.

<details>
<summary><strong>Rulează verificarea proprie sau întregul reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
mvn -B -ntp verify
```

</details>

Consultă [politica](../docs/governance/Code_And_Documentation_Policy.md),
[responsabilitatea modulelor](../docs/testing/Module_Test_Ownership.md) și
[fluxul de diagnostic](../docs/governance/guides/Failure_Diagnostics.md)
pentru a analiza un eșec. Păstrează rezultatul original, verifică remedierea
și notează ce afirmație susține reverificarea țintită.

<a id="rendered-documentation-review"></a>
## Verificarea documentației randate

[Componenta de verificare](tools/readme-rendering.mjs) compară capturile
locale cu etichetele din sursă. Verifică dimensiunea efectivă a textului,
elementele tăiate și tabelele la lățimile desktop stabilite pentru cele două ediții.

Descriptorul fixează Node.js `>=24.22.3 <25` pentru aceste unelte opționale.
Execuția Maven este independentă de Node.

Rulează testul componentei pentru a verifica regulile de randare pe cazuri controlate.

<details>
<summary><strong>Rulează controalele componentei de randare</strong></summary>

```powershell
node --test atf-governance/tools/readme-rendering.test.mjs
```

Pentru a accepta randarea, folosește o captură conform schemei 2, cu
identitatea manifestului și a randorului, amprentele fișierelor Markdown și
HTML pentru fiecare vedere și sursa încărcată în DOM. Refă captura când se
schimbă o relație, chiar dacă etichetele rămân identice.

| Dovadă | Comparație | Dacă nu corespunde |
|---|---|---|
| Markdown / HTML | Fișierele revizuite, captura și sursa din DOM | Regenerează cititorul și captura |
| Renderer | Asset-urile fixate și folosite de captură | Reîncarcă versiunile exacte |
| Geometrie | Eticheta/celula identificată și valoarea măsurată | Corectează conținutul și verifică vizual |

Păstrează fișierele lângă inputs.json. Rulează verificatorul cu `--inputs`,
`--capture` și un `--out` nou. Constatările indică valoarea observată,
semnificația, îndrumarea pentru remediere și responsabilul. Folosește o
destinație nouă pentru a păstra rezultatele existente. Capturile istorice
rămân legate de reviziile lor, în [limitele politicii](../docs/governance/Code_And_Documentation_Policy.md#module-diagram-rendering).

</details>

Comparațiile structurale dintre adaptoarele instalate și descoperirea registrului
sunt verificate aici. Acțiunile neutre aparțin Core, iar browser-ul real fiecărui
adaptor; vezi [proprietarii testelor](../docs/testing/Module_Test_Ownership.md).

<a id="shared-implementation-and-local-acceptance"></a>
## Implementare comună și acceptanță locală

Consultă [dovada producătorului și acceptanța consumatorului](../docs/governance/shared/README.md#producer-proof-and-consumer-acceptance)
pentru dovezile mecanismelor comune, fațadelor subțiri și cazurilor TestNG
native. ATF_AI răspunde de acceptanța propriului proiect.
[Ghidul uneltelor comune](../tools/README.md) documentează încărcătorul cu
versiune fixată, profilurile proiectului și arhiva binară a uneltelor.

- Legendele diagramelor, limitele de cuvinte și verificările statice Living
  HTML folosesc aceeași proiecție comună a elementelor de listă.
  [Profilurile locale](src/main/java/com/atf/governance/documentation/DocumentationPresentationRules.java)
  definesc numele modulelor, rândurile prezentării și rutele suitelor.
  [Politica legendelor](src/main/java/com/atf/governance/documentation/diagram/DiagramLegendRules.java)
  stabilește etichetele și limitele calibrate.
- [Politica locală a directoarelor](src/main/java/com/atf/governance/layout/DirectoryLayoutRules.java)
  selectează directoarele cu surse scrise manual și aplică numărarea comună
  cu limita de opt.
- Politica locală de feedback definește două scoruri independente și stările ciclului de viață.

Folosește verificările native pentru fiecare regulă locală. Revizuiește
separat randarea și sensul relațiilor.
