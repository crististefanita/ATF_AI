<a id="static-analysis-and-actionable-code-review"></a>
# Analiză statică și revizuire acționabilă a codului

Folosește rapoartele analizoarelor ca să găsești candidați pentru revizie. Consultă [domeniul instrumentelor](#tools-and-proof-boundaries), apoi alege [traseul auditului](#maintained-audit-command). Leagă deciziile de revizia sursei, regula exactă și raportul original.

<a id="audit-process"></a>
<a id="from-observation-to-a-decision"></a>
## De la observație la decizie

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Source["Sursă"] -->|limitează| Tools
    Tools["Unelte"] -->|emit| Evidence
    Evidence["Rapoarte"] -->|susțin| Review
    Review["Triere"] -->|notează| Decision["Decizie"]
```

<details>
<summary><strong>Legendă — dovezi native și decizie</strong></summary>

- Analizoarele fixate produc observații legate de revizia sursei. Responsabilul verifică fiecare constatare pe cod.
- Consemnează decizia și păstrează raportul original. O remediere primește o reverificare nativă separată.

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

[Profilul părinte](../../pom.xml) fixează versiunile pluginurilor Maven și motorul
Checkstyle. Motoarele PMD și SpotBugs se rezolvă prin artefactele pluginurilor
fixate; păstrează versiunile rezolvate și amprentele dependențelor cu auditul.
ArchUnit este o dependență de test a [guvernanței](../../atf-governance/pom.xml).

<a id="application-to-atf"></a>
## Aplicarea la ATF

- Pornește dintr-o copie izolată curată și compilează reactorul complet.
- Separă constatările main de test; un fixture invalid intenționat este dovadă utilă când este revizuit.
- Revizuiește bytecode-ul generat de Lombok și convențiile de proprietate imuabilă înainte de acceptarea avertismentului.
- Citește aserțiunile duplicate în context: așteptările independente pot proteja contracte diferite.
- Clasifică fiecare constatare revizuită ca defect confirmat, tipar justificat, fals pozitiv sau recomandare în afara domeniului.
- Adaugă constatarea acceptată în [feedback](../feedback/README.md), cu responsabil, impact și remediere verificabilă.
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

<details>
<summary><strong>Observație păstrată despre lansarea pe Windows</strong></summary>

O rulare SpotBugs revizuită pe Windows/JDK s-a oprit înaintea analizei când procesul Java copil a pierdut argumente Unicode. O rulare separată cu o locație ASCII a calificat acea invocare. Păstrează ambele rezultate cu mediile lor originale.

</details>

Păstrează dovezile selectate în arhiva externă a reviziei, conform
[ghidului rapoartelor](../../artifacts/reports/README.md). Rezultatele generate ale
modulelor stau în target. Configurația portabilă folosește locații relative la proiect.

<a id="maintained-audit-command"></a>
## Comanda menținută pentru audit

Profilul independent quality compilează inițial și invocă auditul existent
într-o execuție izolată. Pornește din rădăcina unui checkout cu sursa comisă, în
mediul menținut cu Node.js `>=24.22.3 <25`, JDK 21 complet, Maven și Git.

<details>
<summary><strong>Inspectează planul de încredere și rulează auditul de calitate menținut</strong></summary>

```powershell
node tools/testing/run.mjs quality --plan
node tools/testing/run.mjs quality
```

</details>

Consultă cele două înregistrări în funcție de decizie.

- **Rulare independentă.** Înregistrarea din `artifacts/runs/<unique-id>/` trimite la pregătire și la audit ca pași cu scop propriu. Pasul de pregătire confirmă că sursa poate fi compilată. Revizuiește constatările pasului de analiză.
- **Audit nativ.** Deschide quality/quality/audit/run.json din același pachet pentru jurnalele originale, rapoarte și amprente. Interpretează rezultatul acestui producător după stările native QualityAudit de mai jos. Starea finală a rulării independente și rezultatele controalelor celorlalte profiluri au fiecare propriul scop.
- **Vizualizatoare de rapoarte.** Vizualizatoarele analizoarelor își păstrează tipul nativ. Directorul extent/ este rezervat rapoartelor HTML Extent native.

Folosește [punctul de intrare QualityAudit](../../atf-governance/src/main/java/com/atf/governance/QualityAudit.java) dintr-o copie izolată și curată. Rulează mai întâi metodele de guvernanță fixate, apoi SpotBugs, PMD/CPD și Checkstyle, în această ordine. Comanda obișnuită verify păstrează suita de guvernanță. Profilul Maven quality-audit configurează analizoarele. Pentru a le rula, invocă obiectivele Maven ale fiecărui analizor.

| Responsabilitate | Proprietar menținut | Decizie |
|---|---|---|
| Tipare generale de cod | Configurațiile analizoarelor | Folosește regula instrumentului |
| Defect confirmat | Contractul existent al componentei | Repară și păstrează un oracol independent |
| Cerință specifică ATF | Guvernanță cu intrări invalide/reparate | Protejează invarianta stabilă |
| Lucrare acceptată | Feedback cu responsabil | Închide pe baza dovezilor observate |

Comanda fixează sursele urmărite înaintea auditului. După fiecare producător verifică identitatea Git și amprentele fișierelor. După fiecare fază, compară și clasele de pornire cu cele compilate din copia de lucru.

Înainte de a porni un producător, mută XML-ul nativ anterior în preexisting. Un proces încheiat cu succes trebuie să producă un raport nou.

<a id="git-audit-process-failures"></a>
<a id="audit-process-and-report-failures"></a>
### Erori de proces și de raport în audit

Consultă cazurile Git pentru `QUALITY-GIT`. [Invocarea Git](../../atf-governance/src/main/java/com/atf/governance/QualityAuditInputs.java#L134) are 30 de secunde la dispoziție. După expirare, auditul are cinci secunde pentru a opri lansatorul și descendenții observați și pentru a elibera ieșirea temporară.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Run["Comandă Git"] -->|expirare| Stop["Oprire procese"]
    Run -->|ieșire nenulă| Result["Diagnostic principal"]
    Stop -->|păstrează expirarea| Result
    Result -->|atașează| Cleanup["Eroare de curățare"]
```

<details>
<summary><strong>Legendă — rezultat și curățare</strong></summary>

- Expirarea și ieșirea nenulă au trasee separate. Expirarea rămâne cauza principală cât timp auditul oprește arborele de procese.
- Dacă Git a eșuat deja și ștergerea ieșirii temporare eșuează la rândul ei, eroarea de ștergere este atașată cauzei inițiale.
- Pe Windows, după expirare, o excepție generică `FileSystemException` la ieșirea temporară permite reîncercarea în bugetul rămas.
- La o eroare diferită sau la epuizarea bugetului, prima eroare de ștergere rămâne atașată expirării.

</details>

- **Comanda Git expiră cu ieșirea încă deschisă.** Caz XML `gitTimeoutStopsDescendantBeforeDeletingRedirectedOutput`. [Sursă Java](../../atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java#L274) verifică oprirea descendentului și eliberarea ieșirii. La eșec, XML-ul păstrează `UTC`, `launcher.pid` și `descendant.pid`.
- **Git se încheie cu codul 17 și ștergerea eșuează.** Caz XML `gitExitRemainsPrimaryWhenDeletingOutputFails`. [Sursă Java](../../atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java#L302) păstrează ieșirea Git drept cauză principală.

Când Windows refuză ștergerea din cauza partajării, confruntă calea exactă din XML cu operația respinsă din captura `ETW` a aceleiași rulări. Urmărește obiectul de fișier deschis fără partajarea ștergerii până la evenimentul `Cleanup`. PID-ul evenimentului identifică procesul care a închis ultimul handle al obiectului.

<a id="missing-fresh-analyzer-report"></a>

**Auditul nu primește un raport nou (`QUALITY-REPORT`).** Caz XML `missingNativeOutputsCannotReuseArchivedReports`. [Sursă Java](../../atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java#L239) refuză reutilizarea raportului arhivat.

Verifică dacă dovada oferită provine din calificarea ediției.

1. Folosește `read-edition-receipt` pentru a găsi intrarea din `qualification.json` pentru `main` (EN) sau `main_RO` (RO).
2. Deschide XML-ul original al suitei complete, `native/atf-governance/TEST-TestSuite.xml`. Folosește numele de mai sus pentru a găsi același caz în original și în XML-ul oferit.
3. Urmează legătura spre sursa Java a cazului pentru a confirma clasa, aserțiunile și diagnosticul.
4. Compară SHA-256 al XML-ului oferit cu amprenta înregistrată pentru acel fișier. Refuză nepotrivirea chiar dacă testul a trecut. Un rezultat focalizat aparține acelei execuții.

Pentru a admite dosarul, [auditează calificarea completă](../governance/Readme_Editions.md#audit-downloaded-evidence).

<a id="native-audit-outcomes"></a>
### Stările auditului nativ

| Rezultat nativ | Starea auditului | Ieșire |
|---|---|---:|
| Producători compleți și teste selectate trecute; pot rămâne observații | COMPLETE | 0 |
| Eșec real sau test selectat sărit | GOVERNANCE_FAILED | 1 |
| Raport absent/invalid, eroare de procesare, sursă sau executabil schimbat | INCOMPLETE | 2 |

O înregistrare `RUNNING` descrie lucru neîncheiat. Checkstyle și CPD compară listele de intrări cu sursele main/test fixate. SpotBugs acoperă ambele ieșiri compilate. Domeniul PMD rezultă din configurația validată și execuția finalizată.

Cerințe: mediul JDK/Maven menținut, Git și MAVEN_HOME sau opțiunea explicită
--maven-home. Alege un director nou de dovezi în afara copiei surselor.
Folosește un depozit Maven separat pentru fiecare copie rulată în paralel.
Pregătirea și auditul folosesc același depozit în acea copie, astfel încât Windows
să încarce JAR-urile publicate fără reinstalări din altă copie. Argumentele Maven arbitrare sunt respinse.

<details>
<summary><strong>Compilează și rulează auditul menținut</strong></summary>

```powershell
$auditRepo = [IO.Path]::GetFullPath("../quality-maven-001")
mvn -B -ntp "-Dmaven.repo.local=$auditRepo" "-DskipTests" -pl atf-governance -am package
$governance = (Get-Content -Raw lib/library-provenance.json | ConvertFrom-Json).governanceLibrary
$governanceClasspath = (@("atf-governance/target/classes", $governance.jar) + @($governance.dependencies.jar)) -join [IO.Path]::PathSeparator
java -cp $governanceClasspath com.atf.governance.QualityAudit --output ../quality-audit-001 --maven-repo $auditRepo
```

Pentru valori Unicode pe Windows, folosește un fișier de configurare cu nume
ASCII și conținut UTF-8. Folosește slash-uri în căi sau escaparea Properties.
Sunt acceptate doar root, output, maven-home și maven-repo; cheile duplicate eșuează.

```properties
output=../quality-audit-001
maven-repo=../quality-maven-001
```

```powershell
$governance = (Get-Content -Raw lib/library-provenance.json | ConvertFrom-Json).governanceLibrary
$governanceClasspath = (@("atf-governance/target/classes", $governance.jar) + @($governance.dependencies.jar)) -join [IO.Path]::PathSeparator
java -cp $governanceClasspath com.atf.governance.QualityAudit --config ../quality-audit.properties
```

Bootstrap-ul Maven citește explicit căile ca UTF-8. Argumentele native ale JVM-ului
folosesc nume relative ASCII; invocation.json leagă hash-urile configurației și claselor.
Transportul este îmbunătățit fără certificarea tuturor instrumentelor pentru căi Unicode.

Rulează compilarea inițială și comanda din aceeași copie fixată. Fiecare producător
are o limită de 30 de minute, consemnată în invocare. Blocarea pe copie serializează auditurile cooperante;
comenzile Maven obișnuite trebuie rulate separat sau în altă copie.
Comanda nu creează automat o copie ASCII după eșecul unei lansări Unicode.

</details>

<details>
<summary><strong>Structura și interpretarea dovezilor</strong></summary>

```text
quality-audit-001/
  source.json             # Commit, hashes and source scope
  source/                 # Exact tracked input bytes
  run.json                # Phase statuses and native observations
  toolchain.json          # Resolved analyzer/plugin JAR hashes
  governance/native/      # Original selected Surefire XML
  spotbugs/native/        # Original per-module XML
  pmd/native/             # Original PMD and CPD XML
  checkstyle/native/      # Original per-module XML
  <phase>/maven.log       # Actual Maven/JDK and producer output
  <phase>/invocation.json # Arguments and bootstrap identity
  <phase>/readers/        # Available original Maven HTML/assets
  <phase>/preexisting/    # Earlier outputs; never current proof
```

Arhiva de surse și rapoartele native copiate păstrează octeții originali.
Observațiile statice rămân separate de cazurile executate. Hash-urile acoperă
artefactele analizor/plugin revizuite, fără toate dependențele tranzitive. HTML-ul
nativ păstrează stilul propriu, separat de rapoartele Extent ale testelor.

</details>

<a id="run-analysis"></a>
<details>
<summary><strong>Rulează separat instrumentele din rădăcina reactorului izolat</strong></summary>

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

Acoperirea execuției se măsoară separat, prin [JaCoCo](Test_Coverage.md).
QualityAudit nu produce și nu interpretează rapoarte de acoperire.

<a id="who-decides-a-finding"></a>
## Cine decide asupra unei constatări

| Intrare | Biblioteca de guvernanță | Decizia ATF_AI |
|---|---|---|
| Invocare Maven | Pornește distribuția Maven selectată cu lista originală de argumente UTF-8 | Alege obiectivele, durata maximă, copia de lucru și directorul de dovezi |
| XML de analiză | Citește versiunile, diagnosticele, grupurile de duplicare și observațiile la nivel de clasă | Admite modulul ales, clasele compilate și pragurile configurate |
| Poziția în sursă | Caută calea exactă sau un sufix unic în inventarul înghețat al modulului | Respinge un fișier ambiguu înainte de a atribui constatarea |
| Declarații de test | Identifică metodele cu adnotarea selectată și compară inventarele nominale | Cere identitățile TestNG aprobate și reconciliază rezultatele native |

Două module pot conține fiecare câte un `Card.java`. Auditul poate atribui o constatare unui modul numai dacă identifică fișierul prin calea admisă. O observație SpotBugs la nivel de clasă își păstrează precizia originală.

<a id="governance-and-scoring"></a>
## Guvernanță și notare

[Verificările profilului](../../atf-governance/src/test/java/com/atf/governance/StaticAnalysisGovernanceTest.java)
resping versiuni variabile, eliminarea testelor din analiză, erori PMD înghițite
și excluderi generale. [Verificările bytecode](../../atf-governance/src/test/java/com/atf/governance/ArchitectureBytecodeGovernanceTest.java)
resping o dependență SDK reală, verifică remedierea și oferă indiciul responsabil.

Notează separat utilitatea instrumentului și calitatea codului, pe scări 1–100.
Evaluează semnalul util, trasabilitatea și efortul integrării pentru instrumente;
evaluează riscul confirmat, claritatea mentenanței și forța verificării pentru cod.
Numerele și prioritățile regulilor sunt intrări, fără procent automat sau
înlocuirea revizuirii.

[Revizia M-011](../feedback/Module_Architecture.md#m-011) deține prima comparație.
SonarQube Community Build rămâne un panou opțional, în afara calificării locale.
Nu este necesar Atlas, E2E nou sau emulator.

<a id="governed-improvement-loop"></a>
## Ciclul guvernat de îmbunătățire

Mentenanța asistată de agenți folosește aceeași limită a dovezilor ca revizia umană.
O observație devine cunoaștere reutilizabilă după un contraexemplu, o reparație
calificată și revizia responsabilului. Acesta este un proces guvernat de revizie,
nu antrenarea unui model sau un agent autonom livrat.

| Etapă | Dovadă necesară | Condiție de oprire |
|---|---|---|
| Observă | Sursa exactă, regula și rezultatul original | Intrări absente sau schimbate |
| Clasifică | Fapt, ipoteză și limită responsabilă | Defect declarat fără susținere |
| Contestă | Rezultat greșit plauzibil și oracol independent | Înveliș gol sau respingere fără legătură |
| Repară și reverifică | Schimbare limitată și rezultat nativ nou | Eșec, omitere sau dovadă veche |
| Promovează | Regulă revizuită, ghid responsabil și contraexemplu păstrat | Excepție nerevizuită sau control slăbit |

Capturarea surselor, reconcilierea rapoartelor native și refuzul dovezilor incomplete
sunt implementate de QualityAudit și [contractele sale existente](../../atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java).
Clasificarea, alegerea schimbării și promovarea cunoașterii cer revizie.
Planificarea autonomă, apelurile către modele și automodificarea nu sunt implementate aici.

Tratează documentele regăsite și propunerile generate drept dovezi de inspectat.
Ele nu pot autoriza comenzi, schimba perimetrul sau transforma un raport incomplet
în acceptanță. Păstrează distincte rezultatul original, decizia responsabilului și rezultatul reparat.

De exemplu, valorile implicite malformate produc acum o constatare deținută
DOC-API-CONFIG, în locul unei excepții de parsare necontrolate. Controalele păstrate
resping în continuare valori implicite, limite de admitere și legături sursă greșite.
[Harta responsabilităților](../governance/Code_And_Documentation_Policy.md#documentation-rule-owners)
leagă această cunoaștere de codul și testele menținute.

<a id="shared-quality-profile"></a>
<a id="distributed-rule-profile"></a>
## Profilul de reguli distribuit

[Adaptorul proiectului](../../tools/quality/rulesets.mjs) încarcă profilul comun PMD și Checkstyle. [Responsabilul arhivei](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) întreține regulile comune. ATF_AI selectează pachetul `com.atf.governance`.

- **Configurație.** Testul de componentă compară ambele fișiere folosite de Maven cu profilul publicat și indică fișierul și primul rând care diferă.
- **Execuție.** Rapoartele native păstrează rezultatele reale ale analizoarelor pentru sursele verificate.
