<a id="adopting-portable-governance"></a>
# Adoptarea guvernanței portabile

Revizia portabilă ajută responsabilul să decidă ce reguli de sursă se potrivesc
proiectului. Păstrează candidați și indicii de reparare; testele menținute ale
țintei dețin în continuare acceptanța. [Invocarea și codurile de ieșire](#portable-review-execution)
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
<summary><strong>Legendă: deciziile de adoptare</strong></summary>

- Săgețile descriu procesul de revizie.
- Responsabilul clasifică observațiile și dovedește regula locală propusă prin cazuri pozitive, negative și reparate.
- CLI-ul nu decide adoptarea și nu modifică proiectul consumator.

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

<a id="check-the-unit-before-adopting-a-limit"></a>
### Verifică unitatea înaintea adoptării unui prag

Constatările pentru pachete expun metrica și identitățile surselor în evidence.
Un buget de fișiere și unul de declarații răspund unor întrebări diferite;
comparați regula reală a țintei înainte de clasificarea candidatului.

| Câmp | Semnificație | Utilizare în revizie |
|---|---|---|
| metric / value | TOP_LEVEL_DECLARATIONS și numărul său | Include tipurile de nivel superior cu acces la pachet |
| sourceFileCount | Căi distincte de surse Java | Compară cu bugetul de fișiere al țintei |
| declarations | Câmpuri separate path și type | Verifică identitatea fără a împărți textul de afișare |

Opt fișiere pot conține zece declarații. O excepție revizuită exact poate permite
și nouă fișiere; păstrați identitățile numite și controalele de creștere/substituție.
Niciuna dintre situații nu autorizează mărirea limitelor acestui framework.

<details>
<summary><strong>Înregistrează o decizie auditabilă</strong></summary>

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

Folosiți câmpurile structurate path și type pentru legarea de sursă. Textul
identității pentru cititor servește afișării; un nume real de fișier poate conține
el însuși caracterul diez.

</details>

Adoptarea cere controale pentru excepții, responsabilități sursă explicite și
diagnostice structurate. Fiecare regulă revizuită păstrează semnalul, repararea
și reverificarea reproductibile.

<a id="source-and-portability-limits"></a>
## Limitele surselor și ale portabilității

Inventarul comun admite rădăcini Maven literale main/test, inclusiv în afara src.
Codul Java de sub un segment literal src rămâne inclus. Se exclud numele generate
din afara rădăcinilor proprii, metadatele Git și lib/release/artifacts din rădăcină.

Captura include fiecare POM admis. Expresiile din profiluri, rădăcinile moștenite sau
adăugate de pluginuri și setările Maven efective cer dovezi din buildul nativ.
Parsarea sintactică permite dependențe nerezolvate.

<details>
<summary><strong>Izolarea parserului de sintaxă</strong></summary>

Atât [inspecția tipurilor](../../../atf-governance/src/main/java/com/atf/governance/JavaTypeReferences.java),
cât și [revizia portabilă Java](../../../atf-governance/src/main/java/com/atf/governance/review/ProjectJavaRules.java)
golesc căile de căutare a claselor, surselor și procesoarelor de adnotări ale
apelantului. Parsează intrările explicite fără a moșteni căutarea dependențelor apelantului.

[Contractul gestionarului de fișiere JDK](https://docs.oracle.com/en/java/javase/21/docs/api/java.compiler/javax/tools/StandardJavaFileManager.html#setLocationFromPaths(javax.tools.JavaFileManager.Location,java.util.Collection))
definește aceste locații. Rezultatele exacte de sintaxă și controalele negative
ale responsabililor califică o schimbare; durata este o observație, niciodată
un prag instabil de test.

</details>

<details>
<summary><strong>Fapte de compilare declarate și calificare nativă</strong></summary>

| Cititor | Folosește | Limita dovezii |
|---|---|---|
| CLI portabil de surse | Octeții capturați Java/Markdown și POM-urile admise | Sintaxa surselor și rădăcinile literale |
| Evaluatorul comenzilor proiectului | Aliasuri de module, profiluri, suite și valori implicite declarate | Fără rezolvarea modelului Maven efectiv |
| Calificare nativă | Validate offline pe reactoare controlate | Este stabilită doar limita de selecție numită |

Muchiile dependențelor directe declarate folosesc coordonate literale unice de
grup/artefact. Un artefact redenumit poate aparține altui director; un grup extern
cu același nume nu poate furniza proprietarul unui test din reactor. Inventarul
nu poate fi refolosit pentru altă rădăcină de reactor. Medierea versiunilor,
coordonatele cu proprietăți și dependențele adăugate prin profiluri cer calificarea
separată a modelului efectiv.

Păstrează jurnalele native originale și identitățile surselor lângă controalele
pozitive, negative și reparate. Verificarea metadatelor nu execută comanda de
testare documentată și nu acceptă o aplicație.

</details>

<a id="compiler-and-runtime-boundary"></a>
## Limita compilatorului și a execuției

CLI-ul portabil țintește fișiere de clasă Java 21 și necesită un JDK 21 complet. Modulele aplicației păstrează ținta Java 11.
Compilatorul care rulează determină sintaxa Java acceptată; compatibilitatea
fișierelor de clasă nu face validă sintaxa nouă a consumatorului pe un compilator mai vechi.

| Limita intrării | Interpretare așteptată | Limita dovezii |
|---|---|---|
| Sintaxă Java compatibilă | Inspectează sursele capturate și păstrează candidații expliciți | Parsarea nu rezolvă dependențe și nu execută codul consumatorului |
| Sintaxă mai nouă decât compilatorul care rulează | Returnează INCOMPLETE cu eșecul PORT-SYNTAX observat | Alege un JDK compatibil; nu raporta o inspecție goală drept succes |
| Sursă compatibilă reparată | Folosește o ieșire nouă și inspectează din nou | Păstrează refuzul inițial și identitatea sursei |

Calificarea nativă între JDK-uri trebuie să păstreze hash-urile surselor,
identitatea producătorului, versiunile compilatorului/execuției și codurile originale
de ieșire. Exercită intrări valide, incompatibile și reparate, inclusiv căi UTF-8
prin intrarea config. Aceasta califică limita CLI numită pe OS-ul folosit;
nu califică întregul reactor, alte sisteme de operare sau aplicația consumatoare.

Stările emise disting revizia completă de inspecția incompletă. Numărul de
candidați nu este număr de defecte sau clasament al proiectelor. Altă distribuție
JDK pe același OS reduce un risc; alt OS și alt nivel al limbajului Java cer
calificări independente.

Folosiți [responsabilul feedback-ului](../../feedback/Module_Architecture.md#m-014)
pentru adoptarea rămasă și [ghidul modulului](../../../atf-governance/README.md) pentru responsabilitățile regulilor.

<a id="portable-review-execution"></a>
<a id="run-the-portable-source-review"></a>
## Rulează revizia portabilă a surselor

Rulează din rădăcina reactorului cu JDK 21, clasele de guvernanță și arhivele Governance Kit și Core fixate. Admiterea respinge inventarul Java gol, legăturile, refolosirea ieșirii și sursele modificate.

<details>
<summary><strong>Construiește și apelează revizia portabilă</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am package -DskipTests
$governance = (Get-Content -Raw lib/library-provenance.json | ConvertFrom-Json).governanceLibrary
$governanceClasspath = (@("atf-governance/target/classes", $governance.jar) + @($governance.dependencies.jar)) -join [IO.Path]::PathSeparator
java -cp $governanceClasspath com.atf.governance.review.ProjectGovernance --root ../other-project --out ../project-review-001
```

Pentru căi Unicode pe Windows, păstrați argumentul nativ ASCII și citiți căile
din Properties UTF-8. Declarați exact root și out, fără chei duplicate.

```properties
root=../other-project
out=../project-review-002
```

```powershell
$governance = (Get-Content -Raw lib/library-provenance.json | ConvertFrom-Json).governanceLibrary
$governanceClasspath = (@("atf-governance/target/classes", $governance.jar) + @($governance.dependencies.jar)) -join [IO.Path]::PathSeparator
java -cp $governanceClasspath com.atf.governance.review.ProjectGovernance --config ../project-review.properties
```

Folosiți o ieșire externă nouă cu un părinte existent. Căile sunt furnizate de
apelant; proiectul poate fi oriunde. Poarta obișnuită rămâne obligatorie pentru
publicarea modulului; skipTests de mai sus pregătește doar cititorul opțional.

| Ieșire | Semnificație | Decizia următoare |
|---|---|---|
| 0 | Niciun candidat în regulile declarate | Revizuiți perimetrul și limitele dovezii |
| 1 | Inspecție completă cu candidați | Triați sursa, baseline-ul și responsabilul |
| 2 | Inspecție incompletă sau intrări respinse | Păstrați refuzul și reparați intrările |

Păstrați source.json, review.json, sursa capturată, hashul JAR-ului producător și
identitatea JDK-ului executat. Legătura responsabilului din raport se referă la
contractul acestui producător, nu la un document inventat în proiectul inspectat.

</details>
