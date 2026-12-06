<a id="documentation-best-practices"></a>
# Bune practici pentru documentație

<a id="the-root-tells-the-project-story"></a>
Explicați fiecare săgeată ca relație între sursă și destinație. Datele observate
intră în validare; validatorul deține comparația și verdictul. Verificați sensul
în cod înaintea stilului și a randării.

## README-ul principal prezintă povestea proiectului

Explicați scopul, limita consumatorului, rolurile modulelor și calea de execuție
înaintea detaliilor de implementare. Păstrați catalogul tehnologiilor colapsat.
Faceți ușor de găsit verificarea, configurația, dovezile și [registrul de feedback](../../../feedback/README.md).

| Întrebarea cititorului | Formă preferată |
|---|---|
| Ce livrează și cine răspunde? | Scop concis și tabel de responsabilități |
| Cum interacționează responsabilitățile? | O diagramă compactă și legenda imediată, închisă |
| Cum se verifică afirmația? | Selecția testelor, rezultat observabil și limită a dovezii |
| Ce urmează să se schimbe? | Legătură vizibilă spre feedback și criterii observabile de închidere |

Scrie cu aldine fiecare titlu colapsabil și păstrează prima decizie la vedere.

Folosește [regula pentru proza vizibilă](../../Code_And_Documentation_Policy.md#readability-checks-and-their-limits) pentru a găsi pasajele lungi. Alege forma după acțiunea cititorului. Un subtitlu introduce o decizie, o listă arată verificări independente, iar un tabel compară informații de același tip.

<a id="diagrams-describe-real-relationships"></a>
## Diagramele descriu relații reale

Cerința DOC-GRAPH-001: fiecare relație dintr-un flux trebuie să aibă o etichetă cu sens.
Folosiți un verb sau o relație scurtă; explicați actorii, sensul săgeților și
detaliile omise în legenda închisă imediat următoare. Poziția nodului nu constituie un contract.

- Porniți de la o singură întrebare. Scurtați numele nodurilor; mutați inventarele claselor într-un tabel de responsabilități.
- Explică săgețile și responsabilitatea sau limitele în cel puțin două buleturi concise; păstrează legenda colapsată.
- Folosiți consecvent stilul compact de mai jos. Păstrați semantica diagramelor de secvență și stare.
- Inspectați responsabilul real, POM-ul sau calea apelurilor înainte de a descrie o relație.
- Inspectați randarea la lățimile desktop declarate. Sintaxa sursei nu demonstrează lizibilitatea sau adevărul de business.

Auditul acțiunilor arată unde observația devine verdict.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Action["Acțiune"] -->|returnează| Observed
    Observed["Observație"] -->|transmite| Validate
    Validate["Validare"] -->|decide| Verdict["Verdict"]
```

<details>
<summary><strong>Legendă — acțiune și verdict</strong></summary>

- Acțiunea furnizează datele observate. Validarea le compară cu o așteptare independentă.
- Verdictul acoperă contractul acțiunii selectate. Acceptanța produsului are propriile dovezi de execuție.

</details>

Folosește stilul compact din exemplu: 15 px pentru noduri, 14 px pentru muchii, trasee drepte și 24 px între noduri. Verifică dimensiunea efectivă, tăierea textului și contrastul în vederea randată.

Folosește [strategia](../../../testing/Testing.md) pentru limitele dovezii, [ghidul comenzilor](../../../testing/execution/Testing_Commands.md) pentru execuție și [proiectarea testelor](Test_Design_Best_Practices.md) pentru straturi și oracole. Revizuiește documentele Living Markdown și HTML împreună pe implementarea curentă, inclusiv cele douăsprezece principii și limita de curățare.

<a id="eight-direct-files-per-documentation-or-test-directory"></a>
<a id="directory-budgets-for-documentation-and-tests"></a>
## Limite pentru directoarele de documentație și teste

GOV-DIR-001 limitează fiecare grup din docs/ al proiectului sau al unui modul la opt intrări imediate. Numără o dată indexul README.md și fiecare subgrup direct. Fiecare grup de documente are nevoie de propriul index.

Celelalte directoare cu Markdown menținut sau cu teste păstrează limita de opt fișiere, inclusiv helperele, fixture-urile, resursele și testele de script.

| Limită | Calificare |
|---|---|
| Toate directoarele cu Markdown menținut | Include README-uri de proiect/modul/pachet și feedback |
| Întregul arbore src/test al fiecărui modul | Include pachete Java, helpere, suite și resurse |
| Directoarele cu teste de componentă Node | Include uneltele Atlas relocate structural |
| Rezultate generate și rapoarte curente păstrate | Excluse prin inventarul existent al surselor menținute |

Grupează după responsabilitate. Actualizează împreună pachetele, importurile, suitele, legăturile și inventarul revizuit al metodelor.
Un fixture local poate fi retras prin revizie explicită când testul publicat al producătorului acoperă același oracol, iar acceptanța locală acoperă integrarea.

Revizia portabilă a numărului de tipuri Java rămâne o analiză consultativă separată.

<a id="enforcement-and-review"></a>
## Verificare automată și revizie

| Contract | Control executabil | Rămâne în revizia umană |
|---|---|---|
| Acces vizibil la feedback | DocumentationRootGovernanceTest | Poveste completă și concisă a proiectului |
| Buget de fișiere | DirectoryLayoutGovernanceTest | Responsabilitatea fiecărui grup |
| Etichete pe săgeți și stil compact | DiagramStyleRulesTest | Adevăr, geometrie și echilibru vizual |
| Legende, proză, tabele și comenzi | DocumentationReadabilityRulesTest | Valoarea informației și sensul traducerii |

Controalele păstrează intrările negative și reparările reale. Indicațiile numesc
responsabilul și reverificarea. ATF_AI deține contractele sale TestNG și de module.

Textul săgeților rămâne peste pragul măsurat de 13px. Deplasarea în sus cu 18px
separă textul de săgeată; randarea verifică încadrarea și decuparea.

<a id="fragment-truth"></a>
## Adevărul fragmentelor

Un fragment local trebuie să identifice o țintă reală suportată, nu un cuvânt
identic dintr-un comentariu sau exemplu literal. Evaluatorul suportă titluri ATX
și identificatori expliciți pentru ancore/titluri; este un parser limitat al depozitului.

| Context | Comportamentul țintei | Dovadă existentă |
|---|---|---|
| Titlu real sau țintă explicită | Păstrează ținta și sufixul titlului | Controale pentru duplicate și căi codificate |
| Comentariu HTML sau exemplu delimitat | Nu creează țintă | Controale pentru interacțiunea comentariu/bloc |
| Cod în linie sau etichetă cu escapare | Nu creează țintă HTML explicită | Respingerea literalului și reparare cu țintă reală |

[Contractul sursă](../../../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationStructureGovernanceTest.java)
verifică mulțimea exactă, ruta nerezolvată și repararea reală. Comentariile nu pot
consuma sufixele titlurilor sau schimba starea parserului apelului următor.
Pozițiile fragmentelor de cod și fațada publică Markdown păstrează contractul existent.

Revizuiește separat sensul randat când introduci altă construcție Markdown.
Nu copia un parser străin și nu extinde sintaxa acceptată fără un contraexemplu
local și o decizie privind ținta suportată.
