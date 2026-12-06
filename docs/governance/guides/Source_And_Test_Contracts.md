<a id="source-and-test-contracts"></a>
# Contracte pentru sursă și teste

Verifică sursa executabilă, responsabilitatea testelor și izolarea consumatorilor înainte de a interpreta rezultatul.

[Sinteza politicii](../Code_And_Documentation_Policy.md)

| Decizie | Punct de intrare |
|---|---|
| Revizuiești un test existent | [Oracol și curățare](#oracle-and-cleanup) |
| Schimbi selecția sau identitatea unui test | [TestNG și inventar](#testng-and-inventory) |
| Schimbi cod, pachet sau dependență | [Contracte executabile](#executable-code-contracts) și [responsabilitate](#verification-source-ownership) |

<a id="existing-test-quality"></a>
## Calitatea testelor existente

Cerința GOV-DIAG-001: constatările de guvernanță suportate TREBUIE să păstreze
dovada observată și să ofere sensul eșecului, indiciul de reparare, responsabilul
canonic și o selecție întreținută de reverificare. Urmează
[diagnosticele eșecurilor](Failure_Diagnostics.md) și separă dovada brută de
cauzele sugerate. Cazurile negative potrivesc tokenul regulii emise și detaliul
cerut; un prefix înrudit sau un cod menționat în conținut nu stabilește eșecul
așteptat. Constatările necunoscute rămân neclasificate.

<a id="oracle-and-cleanup"></a>
### Oracol și curățare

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
- **Concurență** — Coordonează evenimentul observat printr-un punct de întâlnire cu limită de timp. Reține ordinea identităților și erorile și garantează curățarea. Păstrează oracolul de timeout când investighezi planificarea.

<a id="testng-and-inventory"></a>
### TestNG și inventar

Revizuiește declarația, selecția și rezultatul ca fapte distincte.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Suite["Suită XML"] -->|selectează| Method["Metodă TestNG"]
    Method -->|apare în| Inventory["Inventar AST"]
    Method -->|produce| Native["XML Surefire"]
```

<details>
<summary><strong>Legendă — identitate declarată și rezultat nativ</strong></summary>

- Controlul AST compară identitățile metodelor declarate. Suita XML selectează execuția.
- Surefire furnizează rezultatele native ale invocărilor. Consultă aserțiunile și rularea pentru a evalua comportamentul.

</details>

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
  [test-method-inventory.txt](../../../atf-governance/src/test/resources/governance/test-method-inventory.txt).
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

[Cerința privind sursa în engleză](../Code_And_Documentation_Policy.md#english-source-and-comments).

- **Contractul edițiilor** — Documentația engleză este canonică pe main. Ediția documentației main_RO traduce
toată proza întreținută a documentației și etichetele explicative ale diagramelor,
conform [contractului edițiilor README](../Readme_Editions.md). Excepția explicită
nu schimbă cerința ca sursa și comentariile să fie în engleză.

- **Date externe** — Păstrează conținuturile externe, numele proprii și cazurile intenționate de
localizare/testare negativă drept date; nu traduce tacit un contract extern
pentru a satisface o verificare lingvistică.

- **Domeniul scanării** — Guvernanța surselor inspectează separat codul, comentariile și literalii după
traducerea Unicode Java. Respinge markerii românești cunoscuți din identificatori,
comentarii și mesaje proprii. Vocabularul finit completează revizia umană; nu
detectează universal limba. Fișierele exacte de politică lingvistică au responsabilitate
documentată pentru datele literale; identificatorii și comentariile rămân guvernate.
Excepțiile acoperă date revizuite de politică/test, fără a permite diagnostice
proprii în alte limbi. Excepțiile nefolosite eșuează; producția nu poate primi
scutiri generale pentru date de test. Cazurile externe noi necesită revizia explicită
a responsabilului.

- **Rulează verificările la responsabil** — Responsabilul executabil este
[JavaSourceScannerTest](../../../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java),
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

Inspectează metodele și clasele mari și creșterea resurselor la responsabilul schimbării. Folosește fiecare măsurătoare ca semnal de revizie.

| Decizie | Ce păstrezi |
|---|---|
| Verifici coeziunea sau creșterea | Locația sursei, măsura și impactul asupra contractului responsabil |
| Accepți o excepție delimitată | Inventar exact, responsabil, problemă, criteriu de remediere și expirare sau revizie |
| Închizi o excepție | Eliminarea sursei, acceptanța demonstrată sau expirarea |
| Respingi o excepție | Înregistrare depășită sau domeniu extins |

Păstrează pragul când singura justificare este creșterea.

Compatibilitatea Java urmează contractul compilatorului din
[POM-ul părinte](../../../pom.xml). Aliniază verificările dependențelor și sursei
la responsabilitatea declarată a modulelor și comportamentul real al
compilatorului; nu deduce suportul Java dintr-o căutare de nume de metodă.

<a id="verification-source-ownership"></a>
## Responsabilitatea surselor de verificare

Reactorul cu șapte module izolează REST Assured și validarea JSON Schema în atf-api.
Core și adaptoarele browser/raportare rămân independente de implementarea API.
Bibliotecile păstrează verificările și fixture-urile private în src/test/java.
atf-tests împachetează helperele produsului din main; guvernanța împachetează regulile reutilizabile din main.

Cerința GOV-MODULE-001: toate clasele TestNG @Test rămân în test, la proprietarul
revizuit. [Inventarul metodelor](../../../atf-governance/src/test/resources/governance/test-method-inventory.txt)
și [proprietarii claselor](../../../atf-governance/src/test/resources/governance/test-class-owners.txt) definesc domeniul curent. Mutările intenționate cer revizuirea sursei, suitei,
inventarului și digestului; o mutare nu retrage dovada.

Cerința GOV-PACKAGE-001: pachetele Java proprii elimină segmentele exacte ai/core,
iar căile corespund declarațiilor. Actualizează importurile, reflecția, serviciile
și selecțiile împreună, apoi recompilează consumatorii.

Fixture-urile Core partajate se consumă numai cu clasificatorul tests, tipul test-jar
și scopul test. Mockito rămâne în scop test și nu poate intra în sursele de producție.
Datele și schemele produsului aparțin atf-tests/src/main/resources.
Vezi [responsabilitatea testelor](../../testing/Module_Test_Ownership.md) pentru limitele complete.

<a id="artifact-versions-and-consumer-isolation"></a>
### Versiunile artefactelor și izolarea consumatorilor

Cerința GOV-MODULE-002: părinții modulelor, versiunile explicite ale modulelor și
versiunile artefactelor interne trebuie aliniate checkpoint-ului declarat al reactorului.
Inspectează dependențele directe și gestionate în toate profilurile, inclusiv
clasificatorii de test partajați; corectează dependențele Core de test duplicate.
Vezi [coerența artefactelor](../../testing/Module_Test_Ownership.md#coherent-artifact-versions).

Cerința API-REUSE-001: construirea cererilor păstrează URI-ul global REST Assured
al consumatorului și fixează ținta configurată actuală pentru fiecare cerere.
Controalele existente de componentă verifică o configurare schimbată/goală și
specificații păstrate; diagnosticele de pregătire rămân independente de produs.
Celelalte valori comune păstrează [limita documentată a consumatorului](../../../atf-api/README.md#request-target-isolation).

<a id="application-sources-and-verification-packages"></a>
### Sursele aplicației și pachetele de verificare

Cerința GOV-APP-PACKAGES-001: sursele Java atf-tests folosesc numai com.api sau com.ui.
Componentele produsului și scenariile opționale rămân distincte de integrarea
existentă între furnizori. Revizuirea dependențelor runtime include furnizorii
ServiceLoader, nu doar importurile. Schimbările de namespace cer migrare bijectivă
a metodelor/proprietarilor și identități istorice coerente. Vezi [harta pachetelor](../../../atf-tests/README.md#package-map).

Cerința DOC-API-CONFIG-001: ghidul API prezintă fiecare setare canonică declarată
exact o dată, cu valoarea implicită din sursă, relația admisă și proprietarul sursă.
Exemplele din blocuri de cod/comentarii nu satisfac tabelul. Controalele runtime
protejează admiterea; guvernanța sursei verifică faptele publicate și indiciile
de reparare. Vezi [setările API](../../../atf-api/README.md#api-settings-and-wait-boundaries).

Cerința GOV-VERIFICATION-PACKAGES-001: testele și fixture-urile private ale
bibliotecilor folosesc familiile proprii, cu limite exacte ale segmentelor.
Componentele interne ale furnizorilor rămân colocate când accesul în pachet este
intenționat. Singura excepție UI a raportării este UiReportSubject exact, exclusiv
metadate; metodele adnotate sau alte clase sunt respinse. Vezi
[pachetele de verificare](../../testing/Module_Test_Ownership.md#verification-package-map).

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
acestui contract. Folosește [ghidul de proiectare](practices/Test_Design_Best_Practices.md)
și [regula subiectului aplicației](../../testing/Module_Test_Ownership.md#application-test-subjects).

<a id="application-validation"></a>
## Validarea aplicației

Cerința TEST-DESIGN-002 păstrează oracolele de aserțiuni, HTTP și schemă în helperele validării aplicației. Scenariile adnotate apelează validări denumite; păstrează
contraexemplele reale și identitatea eșecului. [Contractul proiectării validărilor](practices/Test_Design_Best_Practices.md#application-validation-layer) deține
amplasarea surselor, auditul temporar și integrarea ulterioară a raportării. APPLICATION-VALIDATION-LAYER oferă îndrumare fără excepție generală.
