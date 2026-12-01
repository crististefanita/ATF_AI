<a id="static-analysis-and-actionable-code-review"></a>
# Analiză statică și revizuire acționabilă a codului

Analiza statică oferă constatări candidate pentru corectitudine, mentenabilitate
și arhitectură. Leagă fiecare constatare de sursa exactă, regulă și raportul
original. Verifică efectiv codul înainte de acceptarea recomandării.

<a id="audit-process"></a>
<a id="from-observation-to-a-decision"></a>
## De la observație la decizie

```mermaid
flowchart LR
    Source["Sursă fixată"] --> Tools["Analizoare fixate"]
    Tools --> Evidence["Rapoarte originale"]
    Evidence --> Review["Revizuire pe cod"]
    Review --> Decision["Feedback / remediere"]
```

<details>
<summary>Legendă: execuție, dovezi și revizuire</summary>

Săgețile descriu un singur reper de sursă. Procesul reușit al analizorului
confirmă execuția; constatările cer revizuire. Cazul remediat primește o rulare
separată. Păstrează rezultatul anterior și distinge defecte confirmate, modele
justificate, fals pozitive și recomandări din afara scopului curent.

</details>

<a id="tools-and-proof-boundaries"></a>
## Instrumente și limitele dovezii

| Instrument | Întrebare | Scop menținut |
|---|---|---|
| [SpotBugs](https://spotbugs.github.io/) | Ce modele compilate pot avea defecte? | Bytecode de producție și test; efort Max, prag Low |
| [PMD](https://pmd.github.io/) | Ce modele de sursă merită revizuite? | Cinci categorii Java explicite, producție și teste |
| CPD, inclus în PMD | Unde se repetă secvențe consistente de tokenuri? | Surse pe modul, 100 de tokenuri; identificatori și literali păstrați |
| [ArchUnit](https://www.archunit.org/) | Dependențele compilate respectă responsabilii? | Cinci module de execuție; controale invalide și reparate reale |
| [Checkstyle](https://checkstyle.org/) | Structura sursei este consecventă? | Opt verificări explicite, producție și teste |

PMD acoperă bune practici, proiectare, cod predispus la erori, fire de execuție
și performanță. LoosePackageCoupling înlocuiește varianta generală neconfigurată
cu aceeași regulă restrânsă la helperele guvernanței; limitele modulelor au și
verificări pe sursă/bytecode. Checkstyle verifică importuri cu wildcard/redundante/nefolosite,
instrucțiuni multiple, acolade obligatorii, instrucțiuni goale, fall-through și
perechea equals/hashCode. Acestea sunt scopuri revizuite de descoperire, fără
a pretinde că rulează toate regulile disponibile.

[Profilul părinte](../pom.xml) fixează versiunile pluginurilor Maven și motorul
Checkstyle. Motoarele PMD și SpotBugs se rezolvă prin artefactele pluginurilor
fixate; păstrează versiunile rezolvate și amprentele dependențelor cu auditul.
ArchUnit este o dependență de test a [guvernanței](../atf-governance/pom.xml).

<a id="application-to-atf"></a>
## Aplicarea la ATF

- Pornește dintr-o copie izolată curată și compilează reactorul complet.
- Separă constatările main de test; un fixture invalid intenționat este dovadă utilă când este revizuit.
- Revizuiește bytecode-ul generat de Lombok și convențiile de proprietate imuabilă înainte de acceptarea avertismentului.
- Citește aserțiunile duplicate în context: așteptările independente pot proteja contracte diferite.
- Adaugă constatarea acceptată în [feedback](feedback/README.md), cu responsabil, impact și remediere verificabilă.
- Reverifică comportamentul modificat cu testele existente relevante și păstrează ambele rezultate ale analizoarelor.

ArchUnit importă rezultatul compilat al fiecărui modul de execuție fără pornirea
furnizorilor. Modulul aplicației se compilează ulterior în reactor; limitele sale
rămân acoperite de verificările existente pe sursă. Verificările bytecode adaugă
dovezi acestor verificări. Ele nu execută scenarii UI sau scrieri API publice.

<a id="auditable-evidence"></a>
## Dovezi auditabile

| Înregistrare | Conținut obligatoriu |
|---|---|
| Sursă | Commit, stare curată/modificată, manifest și număr de surse main/test |
| Invocare | Argumente exacte, versiuni JDK/Maven, identități instrument/configurație, început/sfârșit și cod de ieșire |
| Rezultat nativ | XML original, HTML/SARIF disponibil, erori de procesare și diagnostice despre clase lipsă |
| Triere | ID-ul nativ al regulii, locație relativă, explicație, decizie și indiciu cu responsabil |
| Comparație | Aceeași sursă și scop sau schimbare explicită de sursă/configurație; rulări separate |

Generarea rapoartelor este consultativă: constatările nu blochează verificarea
obișnuită. Eșecul instrumentului, rapoartele așteptate absente, erorile de
procesare sau intrările incomplete se consemnează ca analiză incompletă.
Zero constatări parsate nu este suficient. Nu se acceptă suprimări sau excluderi
generale pentru creșterea notei.

Pe combinația Windows/JDK revizuită, lansarea Java directă a procesului copil
pierde argumente Unicode. Prima rulare SpotBugs eșuează astfel înaintea analizei;
rularea separată din staging ASCII confirmă analiza în acel mediu. Păstrează
limita explicită la notarea portabilității. Configurația relativă singură nu
certifică orice combinație de lansator și sistem de fișiere.

Păstrează dovezile selectate în arhiva externă a reviziei, conform
[ghidului rapoartelor](../artifacts/reports/README.md). Rezultatele generate ale
modulelor stau în target. Configurația portabilă folosește locații relative la proiect.

<a id="run-analysis"></a>
<details>
<summary>Rulează separat instrumentele din rădăcina reactorului izolat</summary>

```powershell
mvn -B -ntp -Pquality-audit "-DskipTests" package spotbugs:spotbugs
mvn -B -ntp -Pquality-audit "-DskipTests" package pmd:pmd pmd:cpd
mvn -B -ntp -Pquality-audit "-DskipTests" package checkstyle:checkstyle
mvn -B -ntp -pl atf-governance -am "-Dtest=ArchitectureBytecodeGovernanceTest,StaticAnalysisGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Primele trei comenzi pregătesc bytecode-ul și generează rapoarte; testele omise
reprezintă pregătirea producătorului, fără execuții de teste trecute. Ultima
comandă execută cele patru metode native de guvernanță. Verificarea implicită le
păstrează de asemenea. Salvează rapoartele după fiecare producător încheiat,
înaintea altei invocări.

</details>

<a id="governance-and-scoring"></a>
## Guvernanță și notare

[Verificările profilului](../atf-governance/src/test/java/com/atf/governance/StaticAnalysisGovernanceTest.java)
resping versiuni variabile, eliminarea testelor din analiză, erori PMD înghițite
și excluderi generale. [Verificările bytecode](../atf-governance/src/test/java/com/atf/governance/ArchitectureBytecodeGovernanceTest.java)
resping o dependență SDK reală, verifică remedierea și oferă indiciul responsabil.

Notează separat utilitatea instrumentului și calitatea codului, pe scări 1–100.
Evaluează semnalul util, trasabilitatea și efortul integrării pentru instrumente;
evaluează riscul confirmat, claritatea mentenanței și forța verificării pentru cod.
Numerele și prioritățile regulilor sunt intrări, fără procent automat sau
înlocuirea revizuirii.

[Revizia M-011](feedback/Module_Architecture.md#m-011) deține prima comparație.
SonarQube Community Build rămâne un panou opțional, în afara calificării locale.
Nu este necesar Atlas, E2E nou sau emulator.
