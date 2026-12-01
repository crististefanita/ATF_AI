<a id="adopting-portable-governance"></a>
# Adoptarea guvernanței portabile

Revizia portabilă ajută responsabilul să decidă ce reguli de sursă se potrivesc
proiectului. Păstrează candidați și indicii de reparare; testele menținute ale
țintei dețin în continuare acceptanța. [Invocarea și codurile de ieșire](Code_And_Documentation_Policy.md#portable-project-review)
definesc limita executabilă.

<a id="from-observation-to-an-owned-rule"></a>
## De la observație la o regulă cu responsabil

Cerința GOV-PORTABLE-002: calificați perimetrul surselor și triați candidații reali
înainte de adoptarea unei reguli comune ca poartă a proiectului țintă. Păstrați
raportul original, identitățile exacte ale surselor și motivul fiecărei decizii.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Source["Sursă capturată"] -->|produce| Review["Candidați de revizie"]
    Review -->|informează| Decision["Triere de responsabil"]
    Decision -->|califică| Gate["Poartă locală"]
```

<details>
<summary>Legendă: deciziile de adoptare</summary>

Săgețile descriu procesul de revizie. Responsabilul clasifică observațiile și
dovedește regula locală propusă prin cazuri pozitive, negative și reparate.
CLI-ul nu decide adoptarea și nu modifică proiectul consumator.

</details>

| Limită | Decizia de adoptare | Dovada cerută |
|---|---|---|
| Admiterea surselor | Inspectează intrările scrise fără a ascunde nume legale de pachete | Inventar și controale pentru nume generate/de sursă |
| Sintaxa Java | Folosește un compilator compatibil fără a executa codul țintei | Sursă validă, invalidă și reparată |
| Dimensiunea pachetului | Revizuiește responsabilitățile și identitățile exacte ale tipurilor | Controale de creștere, substituție și excepții învechite |
| Stilul documentației | Compară cu regulile de lectură aprobate de țintă | Triere pe surse și revizie vizuală separată |
| Comportamentul aplicației | Păstrează responsabilul acceptanței native a țintei | Rezultatele existente ale aplicației, în afara reviziei surselor |

<a id="triage-against-the-captured-project"></a>
## Trierea față de proiectul capturat

Clasificați fiecare candidat ca reparare propusă, design acceptat, limitare a
detectorului sau revizie amânată la responsabil. O locație din sursă nu dovedește
singură un defect; inspectați afirmația sau declarația care a produs constatarea.

<details>
<summary>Înregistrează o decizie auditabilă</summary>

| Dovadă | Ce se înregistrează |
|---|---|
| Producător | Amprenta JAR, JDK-ul executant și sistemul de operare |
| Observație | Amprenta raportului, regula, calea, linia și valoarea observată |
| Sursă | Amprenta fișierului capturat; candidații de pachet păstrează și identitățile tuturor tipurilor |
| Decizie | Clasificare, motivare, responsabil și reverificare |

Păstrați deciziile de design acceptat separat de defectele detectorului.
Schimbarea sursei, implementării regulii sau producătorului invalidează
aplicabilitatea deciziei anterioare; inspectați un raport nou în loc să ascundeți
candidații prin mărirea pragului. Acesta este un contract de revizie a
responsabilului, nu un mecanism automat de excepții.

</details>

J0 oferă controale pentru excepții exacte și substituție; J1 demonstrează
responsabilități explicite pentru surse și controale pentru pachete cu nume de
ieșiri. J4 oferă un CLI reutilizabil pentru documentație, cu diagnostice
structurate. Bucla istorică main_mcp oferă semnale reproductibile și reverificări,
fără a importa infrastructura sa de execuție.

<a id="source-and-portability-limits"></a>
## Limitele surselor și ale portabilității

Java este selectat sub un segment literal src, inclusiv structuri nestandard
din această limită. Directoarele cu nume generate sunt excluse înainte de src;
pachetele cu nume de ieșiri și resursele Markdown de sub src rămân vizibile.
Metadatele Git sunt mereu excluse, iar lib/release/artifacts din rădăcină rămân
în afara perimetrului.

CLI-ul capturează POM-ul rădăcină, dar nu calculează modelul Maven efectiv și nu
rezolvă rădăcini arbitrare de surse în afara src. Verificați construcția țintei
înaintea adoptării; asemenea rădăcini cer o decizie explicită de perimetru și
verificări proprii. Dependențele nerezolvate sunt permise la parsarea doar a sintaxei.

<details>
<summary>Izolarea parserului de sintaxă</summary>

Atât [inspecția tipurilor](../../atf-governance/src/main/java/com/atf/governance/JavaTypeReferences.java),
cât și [revizia portabilă Java](../../atf-governance/src/main/java/com/atf/governance/review/ProjectJavaRules.java)
golesc căile de căutare a claselor, surselor și procesoarelor de adnotări ale
apelantului. Parsează intrările explicite fără a moșteni căutarea dependențelor apelantului.

[Contractul gestionarului de fișiere JDK](https://docs.oracle.com/en/java/javase/21/docs/api/java.compiler/javax/tools/StandardJavaFileManager.html#setLocationFromPaths(javax.tools.JavaFileManager.Location,java.util.Collection))
definește aceste locații. Rezultatele exacte de sintaxă și controalele negative
ale responsabililor califică o schimbare; durata este o observație, niciodată
un prag instabil de test.

</details>

Stările emise disting revizia completă de inspecția incompletă. Numărul de
candidați nu este număr de defecte sau clasament al proiectelor. Altă distribuție
JDK pe același OS reduce un risc; alt OS și alt nivel al limbajului Java cer
calificări independente.

Folosiți [responsabilul feedback-ului](../feedback/Module_Architecture.md#m-014)
pentru adoptarea rămasă și [ghidul modulului](../../atf-governance/README.md) pentru responsabilitățile regulilor.
