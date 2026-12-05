<a id="framework-governance"></a>
# Guvernanța framework-ului

<a id="purpose-and-scope"></a>
<a id="at-a-glance"></a>
## Pe scurt

Această zonă gestionează politicile de revizuire pentru cod, testele existente și
documentația menținută. Transformă practici istorice utile în contracte de framework
fără a restaura un registru de skill-uri, un sistem de agenți sau infrastructură de generare.

Reactorul cu șapte module oferă responsabilități explicite pentru [API](../../atf-api/README.md) și [guvernanță](../../atf-governance/README.md). [Atlas](../../atf-atlas/README.md) rămâne în afara Maven.

<a id="choose-a-review-owner"></a>
## Alege responsabilul revizuirii

| Întrebare | Responsabil canonic |
|---|---|
| Cum se revizuiesc codul, testele existente și documentația? | [Politica pentru cod și documentație](Code_And_Documentation_Policy.md) |
| Cum înțeleg un eșec și verific remedierea lui? | [Diagnosticarea eșecurilor și controale negative exacte](guides/Failure_Diagnostics.md) |
| Cum se păstrează echivalența documentelor în engleză și română? | [Edițiile documentației](Readme_Editions.md) |
| Ce modul gestionează contractul modificat? | [Arhitectură](../architecture/Architecture.md) și ghidul de modul indicat |
| Ce teste existente îl protejează? | [Harta de acoperire Atlas](../../atf-atlas/Coverage_Map.md) și [Testare](../testing/Testing.md) |
| Ce rămâne nerezolvat și ce ar închide constatarea? | [Feedback](../feedback/README.md) |
| Unde se fac validarea și sincronizarea? | [Dezvoltare](../testing/execution/Development.md) |
| Ce reguli provin din bibliotecă și ce verificări sunt locale? | [Guvernanță comună](shared/README.md) și [registrul modificărilor testelor](ATF_Test_Changes_Baseline.md) |
| Cum sunt separate rapoartele generate de sursele menținute? | [Artefacte](../../artifacts/README.md) și [arhiva rapoartelor](../../artifacts/reports/README.md) |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Source["Sursă"] -->|identifică| Owner["Responsabil"]
    Owner -->|selectează| Check["Verificare"]
    Check -->|produce| Evidence["Dovadă"]
    Check -. reparare .-> Source
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Fluxul leagă o afirmație factuală de responsabilul și dovada sa.
- O verificare eșuată revine la sursa sau documentul responsabil; nu autorizează slăbirea verificării.
- Regulile stabile rămân în ghidul responsabilului, iar feedback-ul înregistrează lacunele rămase și dovezile de închidere la limitele declarate.

</details>

<a id="existing-executable-surface"></a>
## Verificările executabile existente

| Responsabil | Suprafața verificată în prezent | Ce demonstrează rezultatul |
|---|---|---|
| Arhitectură | [Regulile de arhitectură](../../atf-governance/src/main/java/com/atf/governance/FrameworkArchitectureRules.java) și [fixture-urile existente](../../atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java) | Limitele modulelor și furnizorilor, vizibilitatea surselor și regulile susținute de responsabilitate a execuției |
| Documentație | [Regulile Markdown](../../atf-governance/src/main/java/com/atf/governance/documentation/MarkdownDocumentationRules.java) și [testele README](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java) | README, ediții, Living, structură, feedback și publicare au responsabili separați; ambele suite îi înscriu |
| Lizibilitate | [Reguli pentru cititor și cazuri de componentă](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java) | Decizii în paragrafele strategiei, proză de referință limitată și rețete Maven pliate |
| Prezentare | [Regulile diagramelor](../../atf-governance/src/main/java/com/atf/governance/documentation/DocumentationPresentationRules.java) | Fluxuri orizontale, legende adiacente pliate și revizie desktop a geometriei |
| Revizia edițiilor | [Controale de traducere](../../atf-governance/src/main/java/com/atf/governance/documentation/DocumentationTranslationRules.java) | Semnale românești acceptate, blocuri englezești neschimbate și actualitatea amprentelor reviziei complete |
| Inspecția surselor | [Fixture-urile scanerului Java](../../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java) | Regiuni lexicale susținute, politica markerilor cunoscuți pentru engleză și excepțiile exacte pentru date |
| Comportament | Testele indicate de [harta de acoperire](../../atf-atlas/Coverage_Map.md) | Rezultatele observate explicite și limitele fixture-urilor |

O politică scrisă nu este dovada unei verificări automate. Menține identificabile
criteriile de revizuire manuală; înregistrează verificarea lipsă ca lacună, fără a afirma
că o suită verde demonstrează întreaga politică.

<a id="best-practices-for-a-documentation-review"></a>
## Bune practici pentru revizuirea documentației

| Nivelul revizuirii | Întrebare concretă | Dovezi pentru finalizare |
|---|---|---|
| Faptele din surse | Există această opțiune, valoare implicită, comandă sau dependență la sursa de referință indicată? | Inspecția POM-ului, resurselor și API-ului și verificarea faptelor definită de responsabil |
| Structura documentului | Poate cititorul urmări un singur titlu, o ierarhie logică, exemple cu limbaj declarat și secțiuni pliabile echilibrate? | Verificarea existentă a documentației, cu controale care eșuează intenționat |
| Traducerea | Păstrează fiecare paragraf românesc condițiile, negațiile, literalii tehnici și limitele dovezilor? | Revizuirea umană integrală a perechilor și verificarea faptelor protejate, legăturilor, exemplelor și topologiei |
| Diagramele | Ce înseamnă săgețile și corespunde redarea lor vizibilă surselor? | Legendă alăturată, comparație cu sursele/POM-ul și inspecția fiecărei redări modificate |
| Închiderea | Ce observație exactă s-a schimbat și ce rămâne necunoscut? | Commit-urile surselor, rezultatele selecțiilor efectiv executate și feedback cu limite explicite |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Claim["Afirmație"] -->|verifică| Guard["Control sursă"]
    Claim -->|revizuiește| Review["Sens și redare"]
    Guard -->|susține| Evidence["Dovadă"]
    Review -->|susține| Evidence
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Săgețile disting verificările automate de revizuirea semantică și vizuală.
- Ambele trasee contribuie cu dovezi; niciunul nu certifică singur o traducere sau întregul comportament de execuție.
- Urmează [procedura de revizuire](Code_And_Documentation_Policy.md#apply-the-documentation-review-in-practice) și [contractul edițiilor](Readme_Editions.md) înainte de sincronizare.

</details>

Verificările de stil susținute se aplică tuturor documentelor Markdown menținute.

- Regulile specifice README-urilor păstrează rădăcina axată pe orientarea modulelor și a execuției, impun diagrame separate pentru dependențe și flux și trimit exemplele către responsabilii Playwright/Selenium.
- README-urile modulelor/pachetelor dețin contractele și verificările locale.
- Limita pentru celulele de tabel semnalează proza densă; nu înlocuiește revizuirea la lățimea randată.
- Codul literal rămâne în engleză în ambele ediții, iar observațiile istorice își păstrează sursa și selecția capturate.
- [Ghidul eșecurilor](guides/Failure_Diagnostics.md) explică locația emisă, regula, indicația de remediere, responsabilul și comanda de reverificare.

Vezi [responsabilitatea testelor și migrarea pachetelor](../testing/Module_Test_Ownership.md) pentru suita fiecărui modul, fixture-uri și limitele dependențelor.

[Standardul documentației](guides/practices/Documentation_Best_Practices.md) precizează povestea principală, etichetele diagramelor și limita fișierelor.

[Adoptarea reviziei portabile](guides/Portable_Review_Adoption.md) deține trierea
candidaților și dovezile necesare unei reguli reutilizate în alt proiect.

[Guvernanța comună](shared/README.md) separă mecanismele reutilizabile, acceptanța locală și autoritatea dovezilor.

[Registrul modificărilor testelor](ATF_Test_Changes_Baseline.md) · [Ghidurile de guvernanță](guides/README.md).

ATF verifică publicația încărcată, granițele locale și indiciile de remediere. Gruparea parsării, instantaneele nemodificabile și refuzul selecțiilor de surse invalide sunt verificate de suita calificată în [proveniența bibliotecii](../../lib/library-provenance.json).
