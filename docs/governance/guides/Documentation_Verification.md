<a id="documentation-verification"></a>
# Verificarea documentației

Verifică întâi sursa, inspectează rezultatul randat, apoi califică ambele ediții pe baza acelorași fapte.

[Sinteza politicii](../Code_And_Documentation_Policy.md)

<a id="documentation-review-flow"></a>
<a id="review-a-documentation-change"></a>
## Revizuiește o schimbare de documentație

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Claim["Afirmație"] -->|compară| Source
    Source["Sursă"] -->|randează| Render
    Render["Randare"] -->|califică| Pair["Revizie EN/RO"]
```

<details>
<summary><strong>Legendă — sursă, randare și ediții</strong></summary>

- Verifică afirmația pe sursă. Folosește vederea din browser pentru a controla geometria.
- Verifică sensul, linkurile și zonele colapsabile în ambele ediții. Randarea furnizează dovada vizuală.

</details>

Folosește tabelul pentru a alege ce inspectezi. Controalele de sursă, observațiile din browser și revizia edițiilor furnizează dovezi distincte.

| Revizie | Compară | Păstrează |
|---|---|---|
| Sursă | Afirmația cu codul, POM-ul sau resursa | Contractul selectat și rezultatul nativ |
| Randare | Ambele ediții cu zonele colapsabile închise și extinse | Capturi și geometrie legate de sursă |
| EN/RO | Sens, condiții, legături și relațiile diagramelor | Înregistrarea reviziei în pereche și rezultatele native |

<a id="selective-adoption-from-the-archive-and-j0"></a>
<a id="adopting-reviewed-rules"></a>
## Adoptarea regulilor revizuite

Păstrați doar reguli justificate de contractele ATF_AI și de controale independente.
Proveniența și comparațiile istorice aparțin [artefactelor de revizie](../../quality/Review_Evidence.md).
O regulă importată nu devine automat contract al proiectului.

<a id="module-technology-and-boundary-guides"></a>
## Tehnologiile și granițele din ghidurile modulelor

Cerința DOC-MODULE-ORIENTATION-001: ghidul fiecărui modul Maven începe cu scopul
concis și relația cu consumatorul, apoi Pe scurt ca prim H2 vizibil (At a glance
în engleză). Păstrează țintele overview și at-a-glance. Un tabel compact cu două
coloane Decizie/Contract numește rezultatul, limita integrării și selecția locală
de verificare cu link, înaintea tabelului colapsabil de tehnologii. Prima hartă
de responsabilități rămâne vizibilă, cu săgețile explicate în legenda închisă.
Controalele sursei și randării completează revizia contractelor reale.

Cerința DOC-MODULE-TECHNOLOGY-001: fiecare README de modul începe cu scopul și
relația sa cu consumatorii. Un tabel tehnologic colapsat, cu trei coloane, urmează
prezentării generale: tehnologie, rol concis și scop Maven exact. Include toate
dependențele directe active din POM, inclusiv fixture-urile Core private; nu
confunda dependențele tranzitive, gestionate sau din profiluri inactive cu declarații directe.

- Diagrama responsabilităților rămâne deschisă, cu legendă colapsată și săgeți
  care disting utilizarea de implementarea unui contract.
- Tabelele mici numesc responsabilul real; versiunile precise rămân în POM-uri.
- Exemplele complete și comenzile de execuție stau în zone colapsate implicit;
  alegerea furnizorului, premisele și limita dovezii rămân vizibile.
- Guvernanța verifică rânduri reale, scopuri, clasificatori și legături către
  responsabili. Controalele resping deriva și verifică repararea reală. Sensul
  rolurilor și lizibilitatea diagramelor cer în continuare revizuire umană.

Vezi [ghidul API](../../../atf-api/README.md#module-technologies),
[proprietarii testelor](../../testing/Module_Test_Ownership.md) și
[diagnosticele cu indicii](Failure_Diagnostics.md).

<a id="module-diagram-rendering"></a>
<a id="module-diagrams-and-rendering-review"></a>
## Diagramele modulelor și verificarea randării

Cerința DOC-MODULE-DIAGRAM-001: harta principală rămâne deschisă în prezentarea
generală, înaintea detaliilor despre responsabili și configurare. Fiecare diagramă
de modul folosește 4–8 responsabilități etichetate explicit; eticheta are cel mult
două linii ne-goale, fiecare de maximum 24 de caractere. Contractele și relațiile
din cod decid sensul săgeților; limita de dimensiune nu justifică relații inventate.

- Folosește flux orizontal și legendă colapsată imediat după diagramă. Mută
  inventarul claselor în tabelul responsabililor, fără să dublezi harta.
- Verifică ambele ediții în Chromium desktop real la 1000 și 1440, cu detaliile
  închise și deschise. La aceste dimensiuni, urmărește etichete de minimum 13 px,
  fără tăieri sau depășire orizontală a paginii și tabelelor.
- Păstrează sursa exactă, versiunile rendererului, capturile și geometria măsurată.
  Verifică separat că un defect introdus controlat este detectat și repararea trece.
- Limitele sursei și măsurătorile de browser completează revizuirea umană; nu
  certifică sensul fiecărei fraze sau orice renderer, font ori ecran.

Vezi [harta Core](../../../atf-core/README.md#module-boundary) și
[strategia de verificare](../../testing/Testing.md).

Păstrează vizibile harta dependențelor și fluxul de execuție din README-ul principal. Pliază fiecare legendă separat.

**DOC-README-LEGEND-BRIEF** — În README-ul principal și în ghidurile modulelor, scrie două până la patru puncte directe per legendă. Fiecare are 3–25 de cuvinte vizibile. Explică sensul săgeților, responsabilitatea și limitele dovezii. Trimite detaliile de implementare la ghidul responsabil.

Cerința DOC-RENDER-IDENTITY-002: acceptanța curentă cere schema 2 pentru manifest
și captură. Leagă fiecare vedere de SHA-256 al fișierelor Markdown/HTML, de sursa
încărcată efectiv în DOM și de rendererul fixat; leagă captura de manifestul exact.
Etichetele identice nu dovedesc relații sau trasee identice. Nu rescrie metadatele
unui rezultat istoric pentru a-l prezenta drept o captură nouă.

Diagnosticele numesc vederea, diagrama, eticheta sau celula, cu valorile efective
și responsabilul reparării. CLI-ul respinge JSON invalid, surse/asset-uri schimbate,
argumente ambigue și suprascrierea unui rezultat existent. Verificările numerice
completează inspecția vizuală și compararea sensului cu sursa.

<a id="documentation-rule-owners"></a>
## Responsabilitățile regulilor de documentație

Cerința DOC-OWNERS-001: cataloagele tehnologiilor, lizibilitatea și paritatea
edițiilor au evaluatori separați. Păstrați fațada Markdown și diagnosticele;
mutați invariantul cu aceleași controale negative și reparate, nu după lungime.

| Evaluator | Responsabilitate | Dovezi |
|---|---|---|
| DocumentationTechnologyRules | Declarații POM active, domenii și legături către responsabili | Controalele cataloagelor rădăcină și de modul |
| DocumentationReadabilityRules | Proza vizibilă și comenzile colapsate | Controale dens/concis și deschis/închis |
| [DocumentationPresentationRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/DocumentationPresentationRules.java) | Hărți vizibile, legende și rețete shell colapsate | Relații lipsă, ascunse sau redirecționate și remedieri |
| DocumentationEditionRules | Căi pereche, topologie și fapte protejate | Perechi lipsă, schimbate și reparate |
| DocumentationTranslationRules | Indicii de limbă și revizia integrală | Revizie legată de sursă și controale de traducere |
| [DocumentationExecutionRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/execution/DocumentationExecutionRules.java) | Selecții Maven și valori implicite | Intrări greșite și selecții remediate |
| [RootReadmeRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/root/RootReadmeRules.java) | Orientare și navigare | Controale cu text ascuns sau literal și remediere |
| [DocumentationApiSettingsRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/api/DocumentationApiSettingsRules.java) | Valori API și surse | Valori greșite și remediere |
| [Verificări Markdown comune](../shared/README.md#reuse-and-local-responsibility) | Ancore, fragmente de cod, celule și structura secțiunilor colapsabile | Text ascuns, sumare fără pereche și remedieri colapsate |
| [DiagramLegendRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/diagram/DiagramLegendRules.java) | Limite și sumare comune legendelor Markdown/HTML | Limite independente și controale reparate |
| [FeedbackDocumentationRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/feedback/FeedbackDocumentationRules.java) | Roluri în feedback și dovezi | Cazuri închise și dovezi corupte |
| [Regulile de arhitectură ale framework-ului](../../../atf-governance/src/main/java/com/atf/governance/FrameworkArchitectureRules.java) | Granițele modulelor și straturilor, selecția suitelor native și adoptarea guvernanței comune | [Testele de arhitectură](../../../atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java) |
| [Regulile principiilor arhitecturii vii](../../../atf-governance/src/main/java/com/atf/governance/documentation/living/LivingPrincipleRules.java) | Principiile păstrate în Markdown și rutele către implementare și teste | [Testele principiilor](../../../atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java) |
| [Regulile HTML ale arhitecturii vii](../../../atf-governance/src/main/java/com/atf/governance/documentation/living/LivingHtmlRules.java) | Amprenta sursei, limba ediției, ordinea secțiunilor, navigarea și proiecția principiilor | [Testele publicării](../../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java) |

Parsarea Markdown comună aparține bibliotecii fixate Governance Kit. Fațada păstrează
etichetele localizate, rutele documentelor și diagnosticele native.

Punctul de intrare Markdown compune verificările independente ale arhitecturii vii. Versiunea fixată a Governance Kit furnizează datele Markdown și verificarea destinațiilor. Evaluatorii locali păstrează legătura cu sursa, vocabularul și codurile de diagnostic.

- Evaluatorul principal păstrează tipul existent al proiecției și constatările ordonate.
- Parsarea comună furnizează prezența exemplelor; responsabilul principal evaluează poziționarea.
- Contractele apelanților și codurile diagnosticelor rămân stabile.
- Faptele de execuție aparțin unei rădăcini de reactor; directoarele și identitățile artefactelor Maven rămân distincte.

[Ciclul de îmbunătățire](../../quality/Static_Analysis.md#governed-improvement-loop)
cere dovezi independente înaintea promovării unei observații revizuite într-o regulă.
Coeziunea pachetelor se revizuiește separat de lungimea fișierelor. Păstrați
contractele clientului API separate de validare; helperii de teste rămân lângă
responsabilul dovezii. Pragul de dimensiune este consultativ până când perimetrul,
excepțiile exacte și controalele de creștere/substituție justifică o regulă locală.

<a id="directory-file-budget"></a>
## Bugetul fișierelor pe director

GOV-DIR-001 limitează fiecare grup de documente al proiectului sau al unui modul la opt intrări imediate, inclusiv README.md și subgrupurile. Fiecare grup de documente are un index.

Pentru celelalte dosare cu Markdown menținut, arborii de teste ai modulelor și dosarele cu teste de script, limita rămâne de opt fișiere. Se numără helperele, resursele și fișierele README. Rezultatele generate rămân în afara inventarului.

Grupează după responsabilitate și califică împreună pachetele, suitele, legăturile și edițiile EN/RO.

DOC-GRAPH-001 cere și o etichetă semantică pe fiecare săgeată de flux și stilul
compact documentat. Păstrați controale negative și
reparate independente, apoi inspectați randarea efectivă și responsabilul real.
