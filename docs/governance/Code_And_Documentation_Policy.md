<a id="code-and-documentation-policy"></a>
# Politica de cod și documentație

<a id="at-a-glance"></a>
## Pe scurt

Identifică regula, dovada necesară și responsabilul deciziei.
Consultă ghidurile de referință pentru exemple și comenzi complete.

| Sarcină de revizuire | Punct de plecare |
|---|---|
| Schimbi codul sau un test | [Lista de verificare](#review-a-change-at-its-owner) și [calitatea testelor](#existing-test-quality) |
| Scrii sau revizuiești un ghid | [Documentație și dovezi](#documentation-and-evidence) și [ghiduri pentru cititori](#reader-oriented-guides) |
| Verifici o constatare | [Responsabilii regulilor](#documentation-rule-owners) și [diagnosticele](guides/Failure_Diagnostics.md) |
| Califici ambele ediții sau închizi un punct de feedback | [Verificarea edițiilor](Readme_Editions.md#paired-edition-qualification) și [evaluarea feedback-ului](#feedback-assessment) |

<a id="ownership-and-change-scope"></a>
## Responsabilitate și domeniul schimbării

Folosește [limitele modulelor](../architecture/Architecture.md) existente. Contractele Core
rămân independente de implementările browserelor și raportării. Cazurile de produs rămân în atf-tests. Fiecare bibliotecă deține verificările
contractului său de execuție; politica transversală pentru surse și documentație
aparține atf-governance. Zonele exclusiv de documentație nu au POM, sursă Java, raport generat sau furnizor runtime.

Întărește testele existente și cazurile lor utile înaintea adăugării unei noi
suprafețe de execuție. Nu restaura fațade istorice de skills, cataloage de rutare,
validatori Java MCP/Atlas sau infrastructură de teste generate prin lucrul la politici.

<a id="review-a-change-at-its-owner"></a>
<a id="owned-change-flow"></a>
## Revizuiește o schimbare la responsabilul său

Revizuiește schimbarea la sursă. Alege selecția minimă care poate observa
comportamentul afectat. Evaluează apoi dacă dovada permite actualizarea
ghidului de referință sau dacă punctul rămâne deschis.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Owner["Responsabil"] -->|alege| Proof["Verificare"]
    Proof -->|produce| Review{"Dovadă suficientă?"}
    Review -->|da| Contract["Ghid de referință"]
    Review -->|nu| Gap["Punct deschis"]
    Gap -->|revine la| Owner
```

<details>
<summary><strong>Legendă — decizii și feedback</strong></summary>

- Săgețile etichetate arată predarea între pași. Responsabilul alege verificarea și interpretează dovada.
- Dovezile suficiente actualizează ghidul de referință. Un criteriu neîndeplinit intră în feedback-ul activ și revine la responsabil.
- Verificările de sursă protejează structura. Revizorul confirmă comportamentul, sensul traducerii și lizibilitatea în domeniul inspectat.

</details>

<details>
<summary><strong>Referințe — sursă, verificare și feedback</strong></summary>

- [Limitele modulelor](../architecture/Architecture.md)
- [Strategia de testare](../testing/Testing.md)
- [Feedback activ](../feedback/README.md)

</details>

Verifică contractul afectat înainte de a interpreta o rulare anterioară sau un TODO.

- [ ] Schimbarea are un responsabil clar de modul/document și păstrează direcția
  dependențelor; conversiile specifice furnizorului rămân în adaptorul său.
- [ ] Comportamentul public, intrarea și eșecul sunt numite clar, cu un rezultat
  așteptat independent care ar respinge o implementare plauzibilă greșită.
- [ ] Așteptările și operațiile externe sunt limitate, eșecurile păstrează
  diagnosticele, iar starea schimbată este restaurată după succes sau eșec.
- [ ] Regresiile existente rămân accesibile prin selecțiile întreținute; orice
  excludere intenționată are responsabil și limită declarată a dovezii.
- [ ] Coordonatele, configurația, comenzile, exemplele și săgețile diagramelor
  corespund sursei curente, iar legăturile trimit la un singur responsabil canonic al contractului.
- [ ] Verificările și artefactele relevante au fost inspectate în domeniul lor
  real; feedback-ul păstrează eșecurile și închide numai criteriile de acceptanță demonstrate.

Acestea sunt întrebări de revizuire. Responsabilii executabili de mai jos impun
regulile suportate; un control de sursă verde nu stabilește fiecare punct din listă.

<a id="existing-test-quality"></a>
## Calitatea testelor existente

Cerința GOV-DIAG-001: constatările de guvernanță suportate TREBUIE să păstreze
dovada observată și să ofere sensul eșecului, indiciul de reparare, responsabilul
canonic și o selecție întreținută de reverificare. Urmează
[diagnosticele eșecurilor](guides/Failure_Diagnostics.md) și separă dovada brută de
cauzele sugerate. Cazurile negative potrivesc tokenul regulii emise și detaliul
cerut; un prefix înrudit sau un cod menționat în conținut nu stabilește eșecul
așteptat. Constatările necunoscute rămân neclasificate.

- Precizează comportamentul protejat, rezultatul observabil și un caz util
  de eșec. Aserțiunile trebuie să distingă rezultatul intenționat de unul plauzibil greșit.
- Preferă starea observată și o valoare așteptată independentă. Potrivirea
  unui șir copiat, numărarea cuvintelor de aserțiune sau apelarea implementării
  de două ori nu stabilește corectitudinea comportamentală.
- Limitează procesele externe și așteptările de rețea/browser. Expirarea trebuie
  să identifice operația eșuată și să păstreze diagnostice utile.
- Controalele de polling inspectează pauzele cerute și numărul observațiilor. Un
  buget epuizat nu cere altă pauză; evită latența planificatorului gazdei ca rezultat
  așteptat. Separă bugetul de polling de anularea callback-urilor.
- Restaurează proprietățile schimbate, starea motorului și listener-ele prin
  curățare care rulează și după eșec. Nu transforma o excepție neașteptată într-un test trecut.
- Anotările TestNG întreținute din sursă trebuie să omită `enabled` sau să
  folosească literalul `true` (parantezele sunt permise). Indicatorii dezactivați
  sau indirecți pică guvernanța sursei; cazurile imbricate/manuale revizuite păstrează limita explicită.
- Atributul `invocationCount` trebuie omis sau să fie un literal întreg pozitiv
  (parantezele sunt permise). Zero, valorile negative și expresiile/constantele
  indirecte sunt respinse cu `SUITE-INVOCATIONS`; controlul fără rezolvare semantică
  nu certifică valorile constantelor. Repară adnotarea, păstrând metoda și aserțiunile.
- Păstrează clasele semnificative de test existente accesibile prin selecțiile
  de suite întreținute. Distinge testele explicite de aplicație, cazurile
  controlate și probele de mediu de regresiile omise accidental.
- Păstrează identitățile ordonate ale metodelor TestNG executabile în
  [test-method-inventory.txt](../../atf-governance/src/test/resources/governance/test-method-inventory.txt).
  Controlul AST înregistrează tipul declarant, numele metodei și tipurile
  parametrilor, independent de selecția claselor din suită.
- `TEST-METHOD-REMOVED` identifică o metodă fixată care lipsește din sursă;
  `TEST-METHOD-UNREGISTERED` identifică o metodă din sursă absentă din inventarul
  revizuit. Ambele constatări trimit la testul existent de guvernanță și includ
  un indiciu de remediere.
- Pentru adăugarea, redenumirea sau retragerea intenționată a unei metode,
  revizuiește diferența de semnături și dovada afectată, apoi actualizează
  inventarul ordonat și amprenta SHA-256 din `TestMethodInventoryRules`.
  Aceasta este o bază de identități la nivel de sursă, nu o dovadă că metoda s-a
  executat sau că o schimbare Git a fost aprobată. Revizuiește inventarul și
  amprenta împreună cu testul responsabil.
- Sigiliul metodelor executabile folosește UTF-8 cu CRLF normalizat la LF. Conversia
  Git la checkout trebuie să păstreze amprenta; metadatele, spațiile și conținutul
  metodelor rămân protejate. Revizuiește sigiliul canonic cu responsabilul existent.
- Un control de sursă verifică arhitectura sau politica. Etichetează acel
  domeniu separat de execuția runtime și acceptanța controlată a aplicației.

<a id="executable-code-contracts"></a>
## Contracte de cod executabile

<a id="explicit-imports-and-visible-dependencies"></a>
### Importuri explicite și dependențe vizibile

Numește explicit fiecare tip Java și membru static importat. Importurile
wildcard normale și statice ascund responsabilitatea dependențelor și sunt
respinse de controlul existent de arhitectură. Exemplele literale și
comentariile nu sunt declarații de import. Păstrează locale referințele din
același pachet și elimină importurile redundante când schimbi fișierul afectat.
Atribuirea de către compilator și comparația arborilor de implementare sunt
utile curățării exclusive a importurilor; o scanare textuală trecută nu este compilare.

Folosește importuri statice numite când clarifică responsabilitatea. Nu muta
logica de afaceri într-un test sau renderer pentru a scurta apelul. Limitele
modulelor și verificările responsabilității SDK-urilor furnizorilor se aplică independent de stilul importurilor.

<a id="english-source-and-comments"></a>
### Sursă și comentarii în engleză

Cerința ENG-001: `authored identifiers, comments/Javadoc and framework/test messages MUST be written in English.`

Documentația engleză este canonică pe main. Ediția documentației main_RO traduce
toată proza întreținută a documentației și etichetele explicative ale diagramelor,
conform [contractului edițiilor README](Readme_Editions.md). Excepția explicită
nu schimbă cerința ca sursa și comentariile să fie în engleză.

Păstrează conținuturile externe, numele proprii și cazurile intenționate de
localizare/testare negativă drept date; nu traduce tacit un contract extern
pentru a satisface o verificare lingvistică.

Guvernanța surselor inspectează separat codul, comentariile și literalii după
traducerea Unicode Java. Respinge markerii românești cunoscuți din identificatori,
comentarii și mesaje proprii. Vocabularul finit completează revizia umană; nu
detectează universal limba. Fișierele exacte de politică lingvistică au responsabilitate
documentată pentru datele literale; identificatorii și comentariile rămân guvernate.
Excepțiile acoperă date revizuite de politică/test, fără a permite diagnostice
proprii în alte limbi. Excepțiile nefolosite eșuează; producția nu poate primi
scutiri generale pentru date de test. Cazurile externe noi necesită revizia explicită
a responsabilului.

Responsabilul executabil este
[JavaSourceScannerTest](../../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java),
inclusiv inspecția depozitului și cazurile de comentarii/nume/mesaje cu eșec intenționat.
Responsabilii testelor de documentație protejează și cerința obligatorie,
diagramele README și exemplele compilabile ale consumatorilor. Clasele sunt
enumerate explicit în suitele locale și agregate. Dintr-o copie izolată a
reactorului:

<details>
<summary><strong>Rulează comenzile pentru sursă și comentarii în engleză</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am "-Dtest=JavaSourceScannerTest,DocumentationGovernanceTest,DocumentationRootGovernanceTest,DocumentationEditionGovernanceTest,LivingPrinciplesGovernanceTest,DocumentationStructureGovernanceTest,FeedbackGovernanceTest,DocumentationPublicationGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

<a id="visibility-and-execution"></a>
### Vizibilitate și execuție

Inventarele trebuie să păstreze segmentele legale de pachet sursă precum
`target` și `artifacts`; numele directoarelor identifică rezultate de build
numai în afara arborilor sursă deținuți. Un control care ignoră tacit sursa
nu este o verificare de responsabilitate.

Pauzele fixe directe aparțin ApiSleeper, UiSleeper și AtfTestWaiter;
publicarea directă în consolă aparține ConsoleLogger. Restul codului folosește
fațada responsabilă. Tratarea InterruptedException restaurează indicatorul
firului curent. Inspecția structurală a acestor forme de apel completează
testele reale de întrerupere; nu demonstrează orice cale posibilă de control.
Contractul intenționat executor/future al unui API nu justifică o interdicție
textuală globală sau o excepție nouă nerevizuită.

<a id="reporting-scope"></a>
### Domeniul raportării

Extent este implementarea menținută a raportării. Opțiunea runtime reporting.engine acceptă extent; publicarea agregată acceptă extent sau dezactivare explicită. Dependențele
Allure retrase, furnizorii, suitele active și rețetele nu pot reveni printr-o valoare implicită.

Controalele dependențelor/sursei și contractele comenzilor resping integrarea retrasă și valorile nesusținute ale motorului. Colectorii generici pot păstra formate istorice
sau externe; aceasta nu reactivează raportarea framework-ului. Dovezile istorice își păstrează sursa, numerele și verdictele originale.

<a id="maintainability-and-exceptions"></a>
## Mentenabilitate și excepții

Revizuiește coeziunea pachetelor, metodele/clasele mari și creșterea resurselor
acolo unde are loc schimbarea. Măsurătorile sunt semnale pentru inspecția
responsabilului, nu note de calitate sau limite universale moștenite.

Când datoria existentă necesită o excepție, numește în feedback sursa sau
inventarul exact, responsabilul, problema observată, criteriul de reparare
și expirarea/declanșatorul revizuirii. Nu crește un prag doar pentru a accepta
creșterea. Elimină excepția când sursa dispare sau condiția de închidere/expirare
este îndeplinită; excepțiile învechite sau mai ample trebuie respinse la revizuire.

Compatibilitatea Java urmează contractul compilatorului din
[POM-ul părinte](../../pom.xml). Aliniază verificările dependențelor și sursei
la responsabilitatea declarată a modulelor și comportamentul real al
compilatorului; nu deduce suportul Java dintr-o căutare de nume de metodă.

<a id="documentation-and-evidence"></a>
## Documentație și dovezi

Pentru regresiile de concurență, sincronizează evenimentul observat printr-un
punct de întâlnire limitat, în locul unei pauze fixe care face probabilă
suprapunerea. Păstrează observabile eșecurile, identitățile ordonate și
curățarea deținută de finally. Testele de termen-limită își păstrează oracolele
de expirare; creșterea unui buget nu înlocuiește diagnosticarea unei presupuneri de planificare.

[Zona artefactelor](../../artifacts/README.md) deține păstrarea dovezilor și
protocolul reutilizabil Atlas pentru proiecte. Ghidurile/șabloanele întreținute
rămân sursă chiar într-un director artifacts. Numai subarborii declarați de
rulări raport/Atlas sunt date; excluderea lor nu trebuie să ascundă un pachet
sursă/resursă deținut cu același nume. Verificările CLI de mentenanță rulează
separat de suita Java și nu introduc dependență runtime de limbajul utilitarelor.

Păstrează un singur responsabil canonic pentru fiecare contract.
README-urile rădăcină/module orientează cititorul; ghidurile pachetelor explică
responsabilitățile locale; feedback-ul conține lacunele active. Leagă un
responsabil existent în locul întreținerii unor reguli paralele.

<a id="reader-orientation-and-diagrams"></a>
### Orientarea cititorului și diagrame

`DOC-ROOT-FOCUS-001: The root README routes project decisions to owner guides; keep translated branch names and URLs in the edition guide, including references in comments and encoded examples.`

README-ul principal explică scopul proiectului, compoziția și deciziile cititorului.
Păstrează numele și rutele ramurii traduse în [ghidul edițiilor](Readme_Editions.md),
inclusiv referințele plasate în comentarii, exemple sau linkuri codificate.
Aceeași structură a paginii principale se aplică ambelor ediții întreținute.

Primul ecran trebuie să răspundă ce face zona, cine o deține, ce rezultat
produce, cum se verifică și unde trebuie să continue cititorul. Folosește un
tabel scurt întrebare–responsabil când există mai multe intrări utile.
Rădăcina explică alcătuirea; ghidurile modulelor și pachetelor explică propriile contracte.

README-ul rădăcină este harta de orientare a framework-ului: explică separarea
dintre contracte, furnizori, raportare și verificare; rezumă cele șapte module
Maven; arată traseele verificărilor API/UI; apoi trimite cititorul la ghidul
responsabil. Rezumatul modulelor are două coloane. Exemplele compilabile pentru
consumatori Playwright/Selenium stau în README-urile adaptoarelor, lângă
configurația și inițializarea furnizorului.
Plasează harta dependențelor sub secțiunea despre design și diagrama execuției
API/UI sub secțiunea despre rularea verificării; guvernanța confirmă ambele poziții.

Cerința DOC-ROOT-OVERVIEW-001: după introducerea concisă a proiectului, primul
H2 vizibil este At a glance (Pe scurt în română). Păstrează în acea secțiune
o singură hartă vizibilă cu două coloane pentru cele șapte module legate și
responsabilitățile lor. Urmează tabelul tehnologiilor colapsat, apoi hărțile
existente de design și execuție. Comentariile, exemplele și copiile colapsate nu
înlocuiesc prezentarea; contractele detaliate ale modulelor rămân în ghidurile proprii.

Păstrează explicația scopului și a responsabilităților în 8–60 de cuvinte,
înaintea hărții, și ancora stabilă `at-a-glance`.

Cerința DOC-TECHNOLOGY-001: după hartă, în aceeași secțiune, păstrează un singur
tabel tehnologic cu trei coloane într-o zonă închisă implicit. Titlul îngroșat
este „Tehnologii — execuție, raportare și verificare”; ediția EN folosește
titlul echivalent. Fiecare rând numește rolul și responsabilul real. Raportarea
opțională, mock-urile doar pentru teste și suportul de compilare provided rămân explicite.

Verifică declarațiile Maven directe și active, nu exemplele gestionate sau
inactive; Node.js verifică randarea documentației și susține unelte autonome de mentenanță Atlas, fără rol în execuția Java.
Versiunile exacte rămân în fișierele responsabile de compilare. Diagrama de
arhitectură urmează în secțiunea proprie; nu repeta inventarul modulelor.
Indiciile de reparare identifică regula, responsabilul și reverificarea.
Revizuirea sensului și a randării completează guvernanța structurală, în ambele
limbi. Vezi [orientarea](../../README.md#at-a-glance) și
[tehnologiile](../../README.md#technology-stack).

Cerința DOC-PRESENT-001: folosește o diagramă pentru o întrebare: dependență,
flux de execuție sau ciclu de viață. Fluxurile întreținute, inclusiv direcțiile explicite ale subgrafurilor, folosesc citire compactă
`LR`; diagramele de secvență, stare și clase își păstrează direcția semantică.
Simplifică etichetele sau separă întrebarea înainte de lărgirea diagramei. O hartă
verticală propusă necesită cerință cu responsabil, motiv și criteriu de acceptanță revizuit.

Cerința DOC-PRESENT-002: imediat după fiecare bloc Mermaid, pune un singur
`<details>` echilibrat, fără atribut open. Sumarul descriptiv Legendă introduce
explicația săgeților, responsabilităților, ramurilor și omisiunilor. Păstrează
scopul și precondițiile esențiale vizibile înaintea diagramei. Exemplele literale
și diagramele comentate sunt date; o legendă nevidă nu dovedește că explicația
corespunde sursei. Inspectează randarea reală.
Diagramele explică POM-ul sau implementarea; nu înlocuiesc aceste surse.

Cerința DOC-POLICY-FLOW: păstrează fiecare diagramă vizibilă în secțiunea sa,
cu o legendă pliată și referințe de sursă pliate separat. Graful reviziei arată
decizia pe baza dovezii și întoarcerea la responsabil.

Cerința DOC-PRESENT-003: scrie fiecare legendă de diagramă întreținută în cel puțin
două buleturi neordonate, fiecare cu 3–45 de cuvinte vizibile. Explică sensul
săgeților și responsabilitatea sau limitele reale; indentează continuările.
Paragrafele de proză, listele de etichete, listele imbricate și buleturile ascunse
în comentarii sau blocuri literale nu satisfac regula. Păstrează secțiunea
descriptivă colapsată. Controlul de componentă verifică forma delimitată;
revizuirea sursei și randării verifică sensul. Versiunea Living HTML statică
păstrează aceeași prezentare prin buleturi colapsate.

Folosește titluri Markdown semantice, tabele minimale, blocuri de cod tipizate
și etichete concise. Pune detaliile secundare în ghidul responsabil sau
într-un bloc `<details>` numit. Păstrează stilizarea rendererului în afara
Markdown-ului, fără fonturi locale sau CSS încorporat.

Cerința DOC-TABLE-001: fiecare celulă de proză dintr-un tabel Markdown normativ întreținut
TREBUIE să aibă cel mult 140 de caractere vizibile și 22 de cuvinte. Folosește
tabelele pentru corespondențe și comparații scurte; mută explicațiile în proza
alăturată sau într-un responsabil legat și separă tabelele care răspund la
întrebări diferite. Limita este un semnal determinist de revizuire, nu o
garanție de randare sau lizibilitate. Inspectează tabelul modificat la lățimea
sa randată reală. Păstrează distincte câmpuri precum Prioritate și Calitate,
chiar dacă formatul compact cere formulări mai atente.

Tabelele feedback-ului istoric își păstrează forma dovezii capturate; indexul
activ rămâne guvernat. Ghidurile scurte de pachet pot folosi liste sau tabele,
fără cotă artificială de diagrame. Limitele tabelelor nu stabilesc echilibrul
coloanelor: inspectează împărțirea textului, tăierea și proporțiile la 1440 și
900 CSS px într-un browser desktop; păstrează tabelele de referință legitim late
într-o zonă cu derulare locală.

Cerința DOC-REVIEW-001: fiecare document Markdown întreținut TREBUIE să aibă
un H1, să înceapă ierarhia titlurilor de la H1 și să coboare cel mult un nivel
odată. Revenirea la un nivel anterior este validă. Fiecare bloc de cod deschis
declară limba sau `text` pentru rezultat literal; `java compile` și
`properties defaults` își păstrează sensul executabil. Exemplele în blocuri
pot ilustra Markdown invalid fără a deveni structura documentului.

Verificările comune inspectează marcajele de prezentare și secțiunile colapsabile în tot Markdown-ul menținut.
Detaliile opționale se deschid la cerere și au un singur sumar vizibil înaintea conținutului.
Scrie cu aldine titlul din fiecare element summary.
Exemplele literale din comentarii, cod inline și blocuri delimitate rămân date.
Regula editorială locală detectează marcajele de redactare rămase în proză și etichetele diagramelor.

Fiecare diagramă are o explicație adiacentă a săgeților, responsabilităților
și omisiunilor. Revizuirea umană compară explicația cu responsabilitatea
codului/POM-ului și randarea reală. Păstrează o diagramă corectă și aprobată
în locul schimbării geometriei sale doar pentru un stil vizual preferat.

Controalele living LD-02/LD-03/LD-04 păstrează responsabilitatea UIActions, distincția așteptărilor Selenium/Playwright și limitele verdictului WaitUtils. Contraexemplele
schimbă aceste roluri între rânduri. Numele sunt semnale limitate de consistență; revizuiește condițiile și negațiile față de sursă.

<a id="apply-the-documentation-review-in-practice"></a>
### Aplică revizuirea documentației în practică

| Afirmație schimbată | Inspectează sursa reală | Revizuire și dovadă necesare |
|---|---|---|
| O opțiune de browser sau raportare | Responsabilul opțiunii tipizate și `framework.properties` | Separă valorile implicite din sursă de suprascrierile apelantului; reverifică comanda documentată |
| O săgeată de dependență | POM-urile responsabile și limita publică | Explică dacă săgeata înseamnă dependență, invocare sau dovadă; randează graful schimbat |
| O validare eșuată | Aserțiunea existentă și XML/HTML originale | Păstrează așteptat/observat, rezultatul real, responsabilul și indiciul de reparare; indiciul nu este cauza observată |
| Un README tradus | Paragraful, tabelul, codul și diagrama canonice englezești | Păstrează literalii tehnici și cantitățile; revizuiește în română negațiile, condițiile, domeniul și limitele dovezilor |
| Un succes sau o notă istorică | Revizia sursă și dovada originale | Păstrează data și selecția; leagă utilizarea curentă de responsabilul canonic |

Folosește opțiunea reală `ui.engine` ca exemplu: numele ei rămâne identic în
ambele ediții README, în timp ce propoziția explicativă este tradusă.
O valoare implicită schimbată trebuie reconciliată cu responsabilul tipizat/al
sursei; o suprascriere JVM nu demonstrează schimbarea valorii implicite din
pachet. Un oracol Atlas `EXECUTED` trebuie să citeze fragmentele sursă reale
și subiectele executate; o etichetă corespunzătoare nu este un martor independent al aserțiunii.

Revizuiește dinspre sursă spre exterior: afirmație, implementare/POM, ghid
responsabil, contraexemplu protejat, verificare reală, apoi închiderea
feedback-ului. Rulează mai întâi cea mai mică selecție relevantă cu responsabil.
Păstrează cazul eșuat, repară defectul identificat și reverifică; nu relaxa
o regulă doar pentru obținerea unui raport verde.

<a id="portable-paths-and-executable-facts"></a>
### Căi portabile și date executabile

Căile și legăturile urmărite ale proiectului sunt relative la documentul
responsabil sau rădăcina reactorului. Locațiile externe folosesc o suprascriere
explicită furnizată de apelant sau un substituent declarat precum
`${ATF_WORK_ROOT}/runs/...`, conform [Dezvoltării](../testing/execution/Development.md#working-roles).
Nu publica în sursă, configurație sau documentație un disc al stației de lucru,
o partajare de rețea, URI de fișier local sau o rădăcină fixă a unui cont numit.
Intrările dinamice ale directorului utilizatorului și intrările runtime explicite
pot fi rezolvate la căi absolute pe calculatorul apelantului; derivă valorile
din rădăcina reactorului curent sau o suprascriere numită înaintea transmiterii către procesele derivate.

Coordonatele, căile, comenzile, profilurile, valorile implicite și intrările
publice documentate trebuie să corespundă POM-ului, resurselor și surselor
descrise. Întreține proză în engleză și diagrame ale căror săgeți explică
responsabilități reale. Exemplele literale sunt exemple, nu dovadă că există un comportament.

Exemplele Maven executabile folosesc selecții care se rezolvă față de POM-ul/
reactorul real. Blocurile de configurare marcate explicit `properties defaults`
descriu valori implicite verificate ale sursei; exemplele de suprascriere nu
pretind valori implicite. Exemplele publice complete ale consumatorilor,
marcate `java compile` în README-urile adaptoarelor de browser, se compilează
față de API-ul public curent cu Java 11 și procesarea anotărilor dezactivată.
README-ul rădăcină trimite cititorul la exemplele furnizorilor; exemplele
obișnuite parțiale/literale nu sunt executate ca teste.

<a id="contracts-gaps-and-execution-evidence"></a>
### Contracte, lacune și dovezi de execuție

Păstrează notele revizuirii și dovezile de execuție în afara documentației
stabile responsabile. Închiderea feedback-ului trebuie să identifice
reproducerea, responsabilul, rezultatul așteptat și dovada observabilă.
Păstrează revizia sursă și domeniul exact al rulării. Mutarea sursei, copierea
reușită, compilarea sau o suită locală verde nu demonstrează un scenariu de
aplicație controlat. Rezultatele istorice trebuie să-și păstreze domeniul
original. Promovează comportamentul reutilizabil în ghidul responsabil și
leagă înregistrarea închiderii, fără a copia în README un sumar de livrare
datat. Păstrează rulările eșuate când explică reproducerea sau limita unui succes ulterior.

Evaluările feedback-ului declară criteriul, domeniul afectat și referința
susținătoare de sursă/dovadă. Prioritatea și calitatea evaluează întrebări
diferite și urmează [grila feedback-ului](../feedback/README.md); numărul
testelor trecute nu stabilește singur acoperirea sau calitatea zonei.

<a id="selective-adoption-from-the-archive-and-j0"></a>
<a id="adopting-reviewed-rules"></a>
## Adoptarea regulilor revizuite

Păstrați doar reguli justificate de contractele ATF_AI și de controale independente.
Proveniența și comparațiile istorice aparțin [artefactelor de revizie](../quality/Review_Evidence.md).
O regulă importată nu devine automat contract al proiectului.

<a id="reader-oriented-guides"></a>
## Ghiduri orientate către cititor

Cerința DOC-READ-001: păstrează vizibilă decizia cititorului înaintea detaliilor
de implementare sau execuție. Strategia canonică se află la docs/testing/Testing.md și TREBUIE să rămână
singurul responsabil al strategiei, fără duplicat la docs/Testing.md. Directorul testing
grupează strategia, rețetele și proiectarea testelor. Testing.md deține selecția
verificărilor și limitele dovezilor;
[ghidul de comenzi](../testing/execution/Testing_Commands.md) legat deține rețetele reproductibile.

Cerința DOC-STRATEGY-001: Testing.md folosește diagrame compacte `flowchart LR`
pentru căile de execuție și secvența reviziei. Păstrează o întrebare per diagramă
și o legendă adiacentă care explică ramurile, sensul săgeților și responsabilitățile
omise. Cerința explicită pentru strategie nu schimbă diagramele aprobate ale altor
responsabili; o hartă arhitecturală grupată poate avea altă direcție semantică.

Cerința DOC-STRATEGY-002: sub ancora stabilă test-design-contracts, compară API,
Playwright și Selenium exact o dată într-un tabel cu patru coloane: direcție,
responsabil de proiectare cu legătură, oracol observabil și limita dovezii.
Identificatorii direcțiilor rămân identici în ambele ediții. Păstrează comparația în afara details. Controlul verifică
forma susținută a tabelului și prezența câmpurilor de responsabilitate/observație/limită;
nu poate certifica sensul lor. Revizuiește fiecare afirmație față de executor,
furnizori, suitele selectate și aserțiuni.

Păstrează matricele de versiuni, rezolvarea cache-ului și precedența configurației
în ghidul comenzilor. Strategia explică de ce o selecție oferă o anumită dovadă
și trimite la acele operații. Cazurile de componentă pentru lizibilitate resping
fluxuri verticale, direcții lipsă sau duplicate și comparații incomplete, apoi
exersează corecția reală cu diagnostice care au responsabil.

Cerința DOC-STRATEGY-003: rețetele Maven executabile aparțin Testing_Commands.md,
inclusiv cele din details închis. Controlul strategiei ignoră exemplele literale
și comentariile; cazurile negative resping rețeta și verifică eliminarea ei.

| Sarcina cititorului | Structură preferată | Ce trebuie să rămână explicit |
|---|---|---|
| Alegerea între selecții sau opțiuni | Tabel comparativ | Precondițiile și dovada oferită de fiecare alegere |
| Urmărirea lucrului ordonat sau a ciclului de viață | Pași numerotați sau diagramă | Direcție, actori, ramuri și legendă adiacentă |
| Inspectarea verificărilor sau constrângerilor paralele | Liste cu puncte | Condiții independente fără ascunderea excepțiilor |
| Copierea comenzilor de execuție | Details închis implicit, cu sumar descriptiv | Scop, precondiții și dovezi așteptate |
| Înțelegerea unui motiv sau a unei consecințe | Proză scurtă și coerentă | Condiții, negații și limite |

Fragmentele canonice recuperate rămân literali de politică citați în engleză
în ambele ediții; traduce explicația din jurul lor. Aceste alegeri se bazează
pe conținut, nu pe cote de diagrame/tabele/puncte. O diagramă explică relații
reale; legenda sa precizează sensul săgeților, responsabilitatea și omisiunile.
Nu ascunde o precondiție într-un bloc pliabil doar pentru scurtarea paginii.

Controlul de sursă măsoară blocurile logice de proză dincolo de împărțirea
fizică pe linii. Orientarea README-urilor și Testing.md permite cel mult
3 propoziții și 100 de cuvinte vizibile per paragraf. Referințele operaționale
detaliate folosesc limita de paragraf de 100 de cuvinte; toată proza inspectată
folosește limita de 45 de cuvinte per propoziție. Acestea sunt declanșatoare
ale revizuirii, nu note de lizibilitate sau dovezi că textul mai scurt este corect.

Listele, tabelele, codul literal și conținutul pliabil au roluri distincte
de lectură. Proza înregistrărilor istorice își păstrează forma de dovadă;
feedback/README rămâne ghid operațional. Datele sursei, legăturile, codul
și traducerea lor rămân supuse celorlalte controale. Revizuiește manual proza
din blocurile pliabile ca parte a revizuirii întregului document.

Cerința DOC-RUN-001: blocurile shell Maven executabile din documentația
întreținută TREBUIE să fie în details echilibrat, fără niciun atribut open.
Numește în sumar selecția sau scopul real. Păstrează vizibile strategia și
limitele dovezilor; reverificările de diagnostic inline rămân direct lizibile.
Cazurile literale de text/cod nu sunt rețete shell executabile. Controlul
inspectează taguri reale în afara blocurilor/comentariilor și recunoaște
invocări Maven/wrapper, nu un cuvânt-cheie din proză.

Reconcilierea feedback-ului urmează [responsabilul ciclului de viață](../feedback/README.md#recording-and-closing-feedback): un registru activ gol cere o declarație explicită,
iar domeniul închis, extern sau retras își păstrează limitele reale ale dovezii. Un exemplu delimitat nu poate declara lista goală.

Inventarele sursei exclud directoarele generate înaintea inspectării descendenților. Aceeași politică păstrează numele de rezultate sub rădăcinile surselor/resurselor
deținute. Rezolvă rădăcina canonică o singură dată per scanare, păstrează limita sa și califică rădăcini relative, cu spații și Unicode. Observațiile directoarelor verifică
domeniul parcurgerii fără praguri temporale dependente de planificare.

Cititorul Atlas actual respectă [limita publicului](../../atf-atlas/Report_Contract.md#reader-and-audit-responsibilities):
explicații business numerotate, cazuri și limite în HTML; datele tehnice de construire
în auditul adiacent. Controalele [cititorului](../../tools/atlas/reader/atlas-reader.test.mjs)
completează verificările de sursă, fără a certifica automat sensul propozițiilor.

<a id="verification-source-ownership"></a>
## Responsabilitatea surselor de verificare

Reactorul cu șapte module izolează REST Assured și validarea JSON Schema în atf-api.
Core și adaptoarele browser/raportare rămân independente de implementarea API.
Bibliotecile păstrează verificările și fixture-urile private în src/test/java.
atf-tests împachetează helperele produsului din main; guvernanța împachetează regulile reutilizabile din main.

Cerința GOV-MODULE-001: toate clasele TestNG @Test rămân în test, la proprietarul
revizuit. [Inventarul metodelor](../../atf-governance/src/test/resources/governance/test-method-inventory.txt)
și [proprietarii claselor](../../atf-governance/src/test/resources/governance/test-class-owners.txt) definesc domeniul curent. Mutările intenționate cer revizuirea sursei, suitei,
inventarului și digestului; o mutare nu retrage dovada.

Cerința GOV-PACKAGE-001: pachetele Java proprii elimină segmentele exacte ai/core,
iar căile corespund declarațiilor. Actualizează importurile, reflecția, serviciile
și selecțiile împreună, apoi recompilează consumatorii.

Fixture-urile Core partajate se consumă numai cu clasificatorul tests, tipul test-jar
și scopul test. Mockito rămâne în scop test și nu poate intra în sursele de producție.
Datele și schemele produsului aparțin atf-tests/src/main/resources.
Vezi [responsabilitatea testelor](../testing/Module_Test_Ownership.md) pentru limitele complete.

Cerința GOV-MODULE-002: părinții modulelor, versiunile explicite ale modulelor și
versiunile artefactelor interne trebuie aliniate checkpoint-ului declarat al reactorului.
Inspectează dependențele directe și gestionate în toate profilurile, inclusiv
clasificatorii de test partajați; corectează dependențele Core de test duplicate.
Vezi [coerența artefactelor](../testing/Module_Test_Ownership.md#coherent-artifact-versions).

Cerința API-REUSE-001: construirea cererilor păstrează URI-ul global REST Assured
al consumatorului și fixează ținta configurată actuală pentru fiecare cerere.
Controalele existente de componentă verifică o configurare schimbată/goală și
specificații păstrate; diagnosticele de pregătire rămân independente de produs.
Celelalte valori comune păstrează [limita documentată a consumatorului](../../atf-api/README.md#request-target-isolation).

Cerința GOV-APP-PACKAGES-001: sursele Java atf-tests folosesc numai com.api sau com.ui.
Componentele produsului și scenariile opționale rămân distincte de integrarea
existentă între furnizori. Revizuirea dependențelor runtime include furnizorii
ServiceLoader, nu doar importurile. Schimbările de namespace cer migrare bijectivă
a metodelor/proprietarilor și identități istorice coerente. Vezi [harta pachetelor](../../atf-tests/README.md#package-map).

Cerința DOC-API-CONFIG-001: ghidul API prezintă fiecare setare canonică declarată
exact o dată, cu valoarea implicită din sursă, relația admisă și proprietarul sursă.
Exemplele din blocuri de cod/comentarii nu satisfac tabelul. Controalele runtime
protejează admiterea; guvernanța sursei verifică faptele publicate și indiciile
de reparare. Vezi [setările API](../../atf-api/README.md#api-settings-and-wait-boundaries).

Cerința GOV-VERIFICATION-PACKAGES-001: testele și fixture-urile private ale
bibliotecilor folosesc familiile proprii, cu limite exacte ale segmentelor.
Componentele interne ale furnizorilor rămân colocate când accesul în pachet este
intenționat. Singura excepție UI a raportării este UiReportSubject exact, exclusiv
metadate; metodele adnotate sau alte clase sunt respinse. Vezi
[pachetele de verificare](../testing/Module_Test_Ownership.md#verification-package-map).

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

Vezi [ghidul API](../../atf-api/README.md#module-technologies),
[proprietarii testelor](../testing/Module_Test_Ownership.md) și
[diagnosticele cu indicii](guides/Failure_Diagnostics.md).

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

Vezi [harta Core](../../atf-core/README.md#module-boundary) și
[strategia de verificare](../testing/Testing.md).

Cerința DOC-RENDER-IDENTITY-002: acceptanța curentă cere schema 2 pentru manifest
și captură. Leagă fiecare vedere de SHA-256 al fișierelor Markdown/HTML, de sursa
încărcată efectiv în DOM și de rendererul fixat; leagă captura de manifestul exact.
Etichetele identice nu dovedesc relații sau trasee identice. Nu rescrie metadatele
unui rezultat istoric pentru a-l prezenta drept o captură nouă.

Diagnosticele numesc vederea, diagrama, eticheta sau celula, cu valorile efective
și responsabilul reparării. CLI-ul respinge JSON invalid, surse/asset-uri schimbate,
argumente ambigue și suprascrierea unui rezultat existent. Verificările numerice
completează inspecția vizuală și compararea sensului cu sursa.

<a id="verification-package-disclosures"></a>
<a id="collapsed-verification-package-details"></a>
## Detalii colapsate despre pachetele de verificare

Cerința DOC-PACKAGE-DISCLOSURE-001: cele șase ghiduri de bibliotecă/guvernanță
păstrează ancora verification-packages imediat înaintea detaliilor colapsate
implicit. Nu elimina responsabilul sau limita fixture-urilor private. Deciziile
de verificare și harta API/UI a aplicației rămân vizibile; colapsarea nu ascunde
premise necesare pentru alegerea unei selecții.

Cerința TEST-DESIGN-001: testele descriu intrarea, acțiunea și verdictul.
Fixture-urile dețin resursele pe invocare; validările dețin oracolul. Contractul
acțiunilor folosește BeforeMethod și AfterMethod(alwaysRun=true), cu închidere
reală. Guvernanța respinge AfterTest în acest rol și cleanup duplicat în corpul
acestui contract. Folosește [ghidul de proiectare](guides/practices/Test_Design_Best_Practices.md)
și [regula subiectului aplicației](../testing/Module_Test_Ownership.md#application-test-subjects).


<a id="application-validation"></a>
## Validarea aplicației

Cerința TEST-DESIGN-002 păstrează oracolele de aserțiuni, HTTP și schemă în helperele validării aplicației. Scenariile adnotate apelează validări denumite; păstrează
contraexemplele reale și identitatea eșecului. [Contractul proiectării validărilor](guides/practices/Test_Design_Best_Practices.md#application-validation-layer) deține
amplasarea surselor, auditul temporar și integrarea ulterioară a raportării. APPLICATION-VALIDATION-LAYER oferă îndrumare fără excepție generală.

<a id="document-roles"></a>
## Rolurile documentelor

- Ghidurile explică numai scopul, arhitectura și contractele actuale ale ATF_AI.
- Feedback-ul păstrează probleme reproductibile, responsabili și criterii de închidere.
- Artefactele păstrează comparații, note și revizii încheiate cu identitatea originală.
- Regulile de întreținere a edițiilor sunt detalii pentru mentenanți; nu domină povestea proiectului.

DOC-ROLE-001 interzice comparațiile cu alte framework-uri în ghidurile curente și
reviziile încheiate în fișierele problemelor deschise. DOC-REVIEW-ARCHIVE verifică
manifestul și octeții arhivați; nu certifică afirmațiile istorice.

<a id="documentation-rule-owners"></a>
## Responsabilitățile regulilor de documentație

Cerința DOC-OWNERS-001: cataloagele tehnologiilor, lizibilitatea și paritatea
edițiilor au evaluatori separați. Păstrați fațada Markdown și diagnosticele;
mutați invariantul cu aceleași controale negative și reparate, nu după lungime.

| Evaluator | Responsabilitate | Dovezi |
|---|---|---|
| DocumentationTechnologyRules | Declarații POM active, domenii și legături către responsabili | Controalele cataloagelor rădăcină și de modul |
| DocumentationReadabilityRules | Proza vizibilă și comenzile colapsate | Controale dens/concis și deschis/închis |
| DocumentationEditionRules | Căi pereche, topologie și fapte protejate | Perechi lipsă, schimbate și reparate |
| DocumentationTranslationRules | Indicii de limbă și revizia integrală | Revizie legată de sursă și controale de traducere |
| [DocumentationExecutionRules](../../atf-governance/src/main/java/com/atf/governance/documentation/execution/DocumentationExecutionRules.java) | Selecții Maven și valori implicite | Intrări greșite și selecții remediate |
| [RootReadmeRules](../../atf-governance/src/main/java/com/atf/governance/documentation/root/RootReadmeRules.java) | Orientare și navigare | Controale cu text ascuns sau literal și remediere |
| [DocumentationApiSettingsRules](../../atf-governance/src/main/java/com/atf/governance/documentation/api/DocumentationApiSettingsRules.java) | Valori API și surse | Valori greșite și remediere |
| [Verificări Markdown comune](shared/README.md#reuse-and-local-responsibility) | Ancore, fragmente de cod, celule și structura secțiunilor colapsabile | Text ascuns, sumare fără pereche și remedieri colapsate |
| [DiagramLegendRules](../../atf-governance/src/main/java/com/atf/governance/documentation/diagram/DiagramLegendRules.java) | Limite și sumare comune legendelor Markdown/HTML | Limite independente și controale reparate |
| [FeedbackDocumentationRules](../../atf-governance/src/main/java/com/atf/governance/documentation/feedback/FeedbackDocumentationRules.java) | Roluri în feedback și dovezi | Cazuri închise și dovezi corupte |
| [Regulile de arhitectură ale framework-ului](../../atf-governance/src/main/java/com/atf/governance/FrameworkArchitectureRules.java) | Granițele modulelor și straturilor, selecția suitelor native și adoptarea guvernanței comune | [Testele de arhitectură](../../atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java) |
| [Regulile principiilor arhitecturii vii](../../atf-governance/src/main/java/com/atf/governance/documentation/LivingPrincipleRules.java) | Principiile păstrate în Markdown și rutele către implementare și teste | [Testele principiilor](../../atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java) |
| [Regulile HTML ale arhitecturii vii](../../atf-governance/src/main/java/com/atf/governance/documentation/LivingHtmlRules.java) | Amprenta sursei, limba ediției, ordinea secțiunilor, navigarea și proiecția principiilor | [Testele publicării](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java) |

Parsarea Markdown comună aparține bibliotecii fixate Governance Kit. Fațada păstrează
etichetele localizate, rutele documentelor și diagnosticele native.

Punctul de intrare Markdown compune verificările independente ale arhitecturii vii. Versiunea fixată a Governance Kit furnizează datele Markdown și verificarea destinațiilor. Evaluatorii locali păstrează legătura cu sursa, vocabularul și codurile de diagnostic.

- Evaluatorul principal păstrează tipul existent al proiecției și constatările ordonate.
- Parsarea comună furnizează prezența exemplelor; responsabilul principal evaluează poziționarea.
- Contractele apelanților și codurile diagnosticelor rămân stabile.
- Faptele de execuție aparțin unei rădăcini de reactor; directoarele și identitățile artefactelor Maven rămân distincte.

[Ciclul de îmbunătățire](../quality/Static_Analysis.md#governed-improvement-loop)
cere dovezi independente înaintea promovării unei observații revizuite într-o regulă.
Coeziunea pachetelor se revizuiește separat de lungimea fișierelor. Păstrați
contractele clientului API separate de validare; helperii de teste rămân lângă
responsabilul dovezii. Pragul de dimensiune este consultativ până când perimetrul,
excepțiile exacte și controalele de creștere/substituție justifică o regulă locală.

<a id="portable-project-review"></a>
## Revizia portabilă a proiectului

Cerința GOV-PORTABLE-001: aplicați regulile comune pe un proiect Maven selectat
explicit, fără a importa structura modulelor acestui framework și fără a executa
codul proiectului inspectat. Revizia completează poarta locală și uneltele native.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Input["Proiect declarat"] -->|fixează| Snapshot["Sursă înghețată"]
    Snapshot -->|inspectează| Rules["Reguli comune"]
    Rules -->|explică| Review["Candidați și indicii"]
```

<details>
<summary><strong>Legendă — limita reviziei surselor</strong></summary>

- Săgețile arată capturarea și inspecția surselor.
- Copia păstrează octeții UTF-8 originali.
- Un candidat cere revizie față de baseline-ul aprobat al proiectului; nu dovedește un defect, acceptanța aplicației sau randarea observată.

</details>

<details>
<summary><strong>Referințe — scop și execuție</strong></summary>

- [Execuția reviziei portabile](guides/Portable_Review_Adoption.md#portable-review-execution)
- [Modulul de guvernanță](../../atf-governance/README.md)
- [Analiza statică](../quality/Static_Analysis.md)

</details>

| Punct de intrare | Perimetru | Rezultat |
|---|---|---|
| ProjectGovernance | AST Java, indicii în comentarii și prezentare Markdown comună | Candidați pentru revizia sursei |
| Poarta Maven locală | Arhitectură locală, cataloage, ediții și contracte de componentă | Verdicte native de test |
| QualityAudit | Checkout local înghețat și analizatoare native selectate | Dovezi originale ale producătorilor |

Folosește [ghidul de execuție portabilă](guides/Portable_Review_Adoption.md#portable-review-execution) pentru intrări, comenzi, coduri de ieșire și dovezi.

Pragul de opt tipuri pe director/set de surse cere
revizie, nu numără defecte și nu dă automat note. Identitățile tipurilor arată
creșterea și substituția; limita numerică nu dovedește coeziunea semantică.
Indiciile de limbă sunt limitate. Parsarea folosește JDK-ul executat fără
rezoluția simbolurilor sau procesoare de adnotări. Analizatoarele native, legăturile,
tehnologiile, sensul traducerii și geometria randată cer verificări proprii
calificate. Nu copiați mecanic convențiile exacte ale altui proiect.

[Contractul de adoptare](guides/Portable_Review_Adoption.md) separă invarianții,
preferințele editoriale și deciziile responsabilului, legate de surse exacte.

<a id="feedback-assessment"></a>
<a id="feedback-lifecycle-and-assessment"></a>
## Ciclul feedback-ului și evaluarea

Cerința DOC-FEEDBACK-HYGIENE-001: feedback-ul activ conține lacune deschise,
responsabili, prioritate, calitate și criterii observabile de închidere. Promovați
regulile stabile la responsabil înainte de retragerea narațiunilor încheiate;
păstrați legăturile și dovezile originale în Git sau dosarul extern. Nu repetați
note și jurnale de execuție în secțiunea activă sau pagina de feedback a modulelor.

Evidențierea Markdown și elementele HTML nu schimbă un status declarat de încheiere.
Exemplele în blocuri de cod, codul inline și comentariile HTML nu declară statusuri.
[Controalele feedback-ului](../../atf-governance/src/test/java/com/atf/governance/documentation/FeedbackGovernanceTest.java)
resping încheierile formatate și acceptă exemplele literale și reparările acționabile.

Prioritatea și calitatea au scări întregi distincte de la 1 la 100. Prioritatea
este round(0.50 × impact + 0.30 × expunere/risc + 0.20 × urgență). Calitatea este
round(0.40 × corectitudine + 0.30 × verificare + 0.30 × claritate), cu jumătățile
rotunjite în sus. Sunt judecăți de revizie delimitate, nu procente de acoperire.
Păstrați intrările și observațiile cu dovezile; nu renotați istoricul vechi.

<a id="root-project-story"></a>
## Povestea proiectului în README-ul principal

Cerința DOC-ROOT-001: README-ul principal trebuie să lege scopul, rolurile modulelor,
execuția, configurația, verificarea și dovezile, cu acces direct și vizibil la
[feedback](../feedback/README.md). Comenzile detaliate rămân colapsate;
[standardul documentației](guides/practices/Documentation_Best_Practices.md) deține prezentarea.

<a id="directory-file-budget"></a>
## Bugetul fișierelor pe director

GOV-DIR-001 limitează fiecare grup de documente al proiectului sau al unui modul la opt intrări imediate, inclusiv README.md și subgrupurile. Fiecare grup de documente are un index.

Pentru celelalte dosare cu Markdown menținut, arborii de teste ai modulelor și dosarele cu teste de script, limita rămâne de opt fișiere. Se numără helperele, resursele și fișierele README. Rezultatele generate rămân în afara inventarului.

Grupează după responsabilitate și califică împreună pachetele, suitele, legăturile și edițiile EN/RO.

DOC-GRAPH-001 cere și o etichetă semantică pe fiecare săgeată de flux și stilul
compact documentat. Păstrați controale negative și
reparate independente, apoi inspectați randarea efectivă și responsabilul real.
