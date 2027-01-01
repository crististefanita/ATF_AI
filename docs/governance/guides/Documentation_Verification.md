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

Cerința DOC-MODULE-ORIENTATION-001 stabilește ordinea de lectură în README-ul fiecărui modul Maven.

1. Începe cu scopul modulului și relația cu utilizatorii săi. Păstrează Pe scurt ca prim H2 vizibil (At a glance în engleză) și menține țintele overview și at-a-glance.
2. Înaintea catalogului de tehnologii, închis implicit, folosește un tabel compact cu două coloane, Decizie și Contract. Precizează rezultatul modulului, limita integrării și legătura către selecția locală de verificare.
3. Lasă prima hartă a responsabilităților vizibilă, cu legenda închisă. Săgețile disting utilizarea unui contract de implementarea lui.

Cerința DOC-MODULE-TECHNOLOGY-001 definește catalogul închis implicit după prezentarea generală. Folosește trei coloane pentru tehnologie, rolul ei pe scurt și scopul Maven exact.

- Include toate dependențele directe active din POM, inclusiv fixture-urile Core private. Lasă în afara catalogului dependențele tranzitive, cele doar gestionate și cele din profiluri inactive.
- Numește responsabilul în fiecare tabel scurt și păstrează versiunile exacte în POM-uri.
- Lasă vizibile alegerea furnizorului, premisele și limita dovezii. Păstrează exemplele complete și comenzile de execuție într-o secțiune închisă implicit.
- Verificările de sursă controlează rândurile reale, scopurile, clasificatorii și legăturile către responsabili. Un caz respins și remedierea lui probează aceste verificări. Revizuiește rolurile reale și diagramele randate consultând sursa.

Vezi [ghidul API](../../../atf-api/README.md#module-technologies),
[proprietarii testelor](../../testing/Module_Test_Ownership.md) și
[diagnosticele cu indicii](Failure_Diagnostics.md).

<a id="module-diagram-rendering"></a>
<a id="module-diagrams-and-rendering-review"></a>
## Diagramele modulelor și verificarea randării

Cerința DOC-MODULE-DIAGRAM-001 păstrează prima hartă vizibilă în prezentarea generală, înaintea detaliilor despre responsabili și configurare.

- **Sursă.** Arată 4–8 responsabilități cu etichete explicite. Folosește cel mult două rânduri cu text, de până la 24 de caractere fiecare. Desenează relațiile reale pe orizontală, explică-le în legenda alăturată, închisă implicit, și pune inventarul claselor în tabelul responsabililor.
- **Browser.** Inspectează ambele ediții în Chromium desktop real, la lățimi de 1000 și 1440, cu detaliile închise și deschise. Etichetele afișate trebuie să aibă cel puțin 13 px și să fie vizibile integral. Verifică dacă pagina și tabelele au conținut tăiat sau depășiri pe orizontală.
- **Dovezi.** Păstrează sursa exactă, versiunile motorului de randare, capturile și geometria măsurată. Verifică independent respingerea unui defect controlat și acceptarea unei remedieri reale.

Măsoară sursa și rezultatul afișat, apoi verifică sensul. Rezultatul consemnat se aplică vederilor, motorului de randare, fonturilor și dimensiunilor de ecran inspectate.

Vezi [harta Core](../../../atf-core/README.md#module-boundary) și
[strategia de verificare](../../testing/Testing.md).

Păstrează vizibile harta dependențelor și fluxul de execuție din README-ul principal. Pliază fiecare legendă separat.

**DOC-README-LEGEND-BRIEF** cere două până la patru puncte directe per legendă în README-ul principal și în ghidurile modulelor. Folosește 3–25 de cuvinte vizibile per punct pentru a explica săgețile, responsabilitatea și limitele dovezii. Trimite cititorul la ghidul responsabil pentru detaliile de implementare.

Cerința DOC-RENDER-IDENTITY-002 cere schema 2 pentru manifestul de intrare și pentru captură.

- **Identifică fiecare vedere.** Înregistrează SHA-256 al fișierelor Markdown/HTML, sursa încărcată efectiv în DOM și identitatea motorului de randare fixat.
- **Identifică sursa capturii.** Leagă captura de manifestul de intrare exact. Compară relațiile și traseele săgeților și când etichetele coincid. Păstrează metadatele capturilor istorice și consemnează dovezile noi într-o captură nouă.
- **Interpretează diagnosticul.** Diagnosticul identifică vederea, diagrama, eticheta sau celula, valorile efective și responsabilul remedierii. CLI-ul respinge JSON-ul invalid, sursele sau resursele schimbate, argumentele ambigue și încercarea de a suprascrie rezultate existente.

Folosește măsurătorile împreună cu inspecția vizuală și compararea sensului cu sursa.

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
