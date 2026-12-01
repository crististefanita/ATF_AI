<a id="modular-architecture-feedback"></a>
# Feedback privind arhitectura modulară

<a id="m-001-extract-independent-runtime-artifacts"></a>
## M-001: Extragerea artefactelor de execuție independente

Stare: VERIFIED la 2026-11-24. Responsabil: arhitectura framework-ului.

Versiunea de referință de la commit-ul `6f0d5b7` împacheta SDK-urile de browser, implementările de raportare,
suportul pentru produs și contractele framework-ului într-un singur artefact. Consumatorii nu puteau
selecta un singur adaptor de browser sau rula Core fără acele dependențe de furnizor.

Reactorul conține acum `atf-core`, `atf-playwright`, `atf-selenium`,
`atf-reporting` și modulul `atf-tests`, destinat exclusiv testelor. Furnizorii de servicii Java
compun adaptoarele și raportarea la execuție. Numele publice existente ale pachetelor sunt
păstrate acolo unde este practic; utilitarele de guvernanță a surselor și scenariile aplicației
aparțin surselor de test.

<a id="acceptance-evidence"></a>
## Dovezi de acceptanță

Commit-ul sursă final: `457c4daced169a6947e5ff32e78ae690b778340b`.
Comenzile au fost rulate din copii temporare sub ${ATF_WORK_ROOT}/validation, cu cache-urile Maven
și de browser în afara copiilor de lucru pentru dezvoltare și exploatare. Fișierele temporare
au fost, de asemenea, izolate pentru fiecare rulare. Fiecare rând de acceptanță are zero eșecuri, erori
și teste omise; numerele din profiluri se suprapun și nu trebuie însumate ca teste unice.

| Verificare | Comandă la nivelul reactorului | Cazuri executate | Dovezi sub ${ATF_WORK_ROOT}/runs |
|---|---|---|---|
| Regresii locale, guvernanță și împachetare | `mvn -B -ntp verify` | 361 de cazuri de verificare plus 11 cazuri native ale bibliotecilor = 372 | modules-acceptance-02.log |
| Paritate de browser între Selenium și Playwright | `mvn -B -ntp -Pbrowser test` | 102 cazuri de browser plus 11 cazuri native = 113 | modules-browser-01.log |
| Integrare Allure nativă | `mvn -B -ntp -Datf.test.suite=src/test/resources/suites/framework-allure.xml -Dreporting.engine=allure test` | 11 cazuri de integrare plus 11 cazuri native = 22 | modules-allure-01.log |
| Publicare agregată efectivă | `mvn -B -ntp -Paggregate test` | 361 de cazuri de verificare plus 11 cazuri native = 372 | modules-aggregate-02.log |

Copiile finale pentru rulările locală și agregată corespund tuturor celor 645 de fișiere sursă urmărite la
commit-ul înregistrat. Rulările de browser și Allure au folosit `6723060`; sursele lor de execuție,
resursele, configurația de compilare și sursele de test selectate corespund versiunii
finale. Singurele modificări ulterioare au fost textul despre migrarea consumatorilor din rădăcină și două
surse de guvernanță, acoperite de rerulările finale locală și agregată. Diferențele complete
și hash-urile sunt înregistrate în modules-source-audit-457c4da.json.

Cele 57 de cazuri de guvernanță includ fixture-uri negative relevante pentru profiluri Maven,
coordonate și cicluri de dependențe; proprietatea surselor și domeniile lexicale de umbrire;
înregistrarea serviciilor; referințe Markdown, ancore, exemple literale și blocuri
reale de diagramă. Politica de limbă detectează resturi cunoscute de proză română;
documentația întreținută a fost redactată și revizuită în engleză.

<a id="artifact-inspection"></a>
## Inspectarea artefactelor

- Toate cele cinci module se împachetează cu succes. Cele patru JAR-uri de execuție conțin
  clasele și descriptorii de servicii care le aparțin; atf-tests conține zero clase de
  producție. Nu s-au găsit componente retrase sau scurgeri de suport pentru produs. Hash-urile JAR-urilor
  sunt în modules-jar-audit-6723060.json; sursele de execuție nu s-au schimbat ulterior.
- Copia pentru agregare a produs
  `atf-tests/target/atf-core-aggregate-report/extent/ATFCoreAggregateExtentReport.html`
  și 362 de rezultate Allure reușite: 361 de cazuri plus rezumatul agregat.
- Inspectorul prezentării generale Extent publicate a găsit zero încălcări. Timpii rezultatelor Allure
  au fost valizi. Dovezi: modules-aggregate-02-artifact-audit.log și
  modules-aggregate-02-allure-audit.json.

O rulare de diagnostic anterioară în sandbox, modules-local-04, a fost oprită după restricționarea
înlocuirii fișierelor temporare și blocarea unui utilitar Java. Este marcată explicit
ca abandonată și nu reprezintă dovadă de acceptanță. Rulările reușite de mai sus au folosit directoare
temporare dedicate și permisiuni normale de execuție pe gazdă.

La acest reper istoric, matricea browser desktop/CDP necesita încă
o verificare separată. [Registrul curent](README.md) consemnează dovezile
F-008 ulterioare.

<a id="m-002"></a>
<a id="m-002-explicit-api-and-verification-module-ownership"></a>
## M-002: Responsabilități explicite pentru modulele API și de verificare

Status: VERIFIED în limitele mutării surselor, componentelor, împachetării și consumatorului independent. Responsabil: API și guvernanța surselor.
Prioritate 93 (impact 95 / expunere 92 / urgență 91).
Calitate inițială 84 (corectitudine 91 / verificare 82 / claritate 77).

- Extrage implementarea API reutilizabilă existentă și dependențele REST Assured în atf-api; păstrează pachetele și comportamentul.
- Oferă regulilor de cod/documentație propriul modul atf-governance și propria suită implicită.
- Împachetează helperele din main și păstrează clasele TestNG adnotate în test în ambele module de verificare; păstrează inventarul exact al metodelor revizuite.
- Împachetează datele de produs cu helperele lor; păstrează suitele XML și inventarul de guvernanță în resursele de test.
- Păstrează manifestele istorice de audit cu identitatea sursei originale și respinge responsabilitățile de validare duplicate și ambigue.
- Actualizează ghidurile EN/RO, diagramele, responsabilii execuției și Living Markdown/HTML. Nu regenera Atlasul și nu schimba generarea ori contractele RAG.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-api-governance-20261128.
Acceptanța necesită construiri curate în copii relocate pentru ambele ediții, identități păstrate ale metodelor și surselor, inspecția JAR-urilor/depedențelor și verificările existente relevante. Eșecurile de diagnostic originale sunt păstrate separat de calificarea finală.

Calitate livrată 96 (corectitudine 97 / verificare 96 / claritate 95).
Selecțiile pe sursa capturată trec 333 de cazuri de guvernanță, 373 locale ale framework-ului și 42 native ale bibliotecilor. Cele 35 de cazuri focalizate ale reparării se suprapun selecției de guvernanță și nu se adaugă acestor totaluri.

Șapte JAR-uri păstrează bytecode Java 11 și exclud toate cele 113 tipuri sursă adnotate existente. Cele 35 de fișiere sursă API își păstrează conținutul canonic original. Un consumator Maven separat încarcă doar artefactele ATF Core/API, cu REST Assured/schemă prezente și browser/Extent/Mockito absente; fără apeluri HTTP sau browser.

Refuzurile de diagnostic originale rămân în dosarul extern, inclusiv responsabili de surse vechi, proză README densă, lipsa reviziei HTML complete și coliziunea cu identificatorul istoric de feedback. Verificările au fost adaptate noilor responsabili, fără eliminarea controalelor. Rulările finale ale ambelor ediții și sincronizarea au propriile dovezi.

<a id="m-003"></a>
<a id="m-003-owned-module-tests-and-concise-java-namespaces"></a>
## M-003: Teste deținute de module și pachete Java concise

Stare: VERIFIED în limitele verificărilor locale, de browser existente, pachetelor și consumatorului independent. Responsabil: arhitectura modulelor și reutilizarea API.
Prioritate 93 (impact 94 / expunere 92 / urgență 90).
Calitate inițială 84 (corectitudine 90 / verificare 82 / claritate 79).

- Elimină segmentele exacte ai/core din sursele Java proprii, reflecție, servicii și selecțiile menținute. Păstrează identitățile Maven/configurării.
- Mută testele existente ale bibliotecilor și fixture-urile private în modulele lor. Păstrează helperele produsului și scenariile existente în atf-tests, cu integrare explicită între furnizori.
- Partajează helperele de verificare Core prin clasificatorul tests, în scop test. Păstrează fixture-urile și Mockito în afara JAR-urilor de producție.
- Guvernează proprietarii suitelor, scopurile dependențelor, căile pachetelor, denumirea și toate cele 585 de metode existente. Păstrează controale negative și indicii aplicabile.
- Validează un consumator extern Core/API, construirile locale pereche și selecțiile existente afectate pentru browser/raportare. Păstrează eșecurile originale și compară pachetele.
- Actualizează documentația EN/RO și arhitectura vie Markdown/HTML. Păstrează identitățile istorice; nu regenera sau randa Atlas și nu adăuga E2E pentru aplicație.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-package-20261128.
Închiderea cere echivalența surselor/metodelor, selecții explicite, reutilizare independentă și dovezi originale trecute înaintea sincronizării.

Diagnosticul din browser a expus deducerea etichetei Core din vechiul namespace.
Aliniem clasificarea runtime și din fixture-uri la spațiile de nume exacte actuale,
păstrăm gruparea UI reprezentată și verificăm prefixe străine drept controale negative.

Calitate livrată 96 (corectitudine 97 / verificare 96 / claritate 95).
Reactoarele implicite pereche trec câte 748 de cazuri, inclusiv 340 de guvernanță;
cele 58 de cazuri de componentă pentru uneltele de dovezi trec în fiecare ediție.
Selecția existentă de browser trece 286 de cazuri cu dependențele, dintre care
92 pentru raportare și 11 între furnizori. Reactorul agregat de 322 de cazuri
produce un raport pentru exact 173 de cazuri ale raportării, cu sfera explicită.

Toate cele 594 de surse Java originale rămân; două subiecte de raport doar cu
metadate înlocuiesc cuplarea la clase de test. Guvernanța protejează toate cele
585 de identități de metode existente și 113 proprietari de clase. Cele 35 de
implementări API corespund sursei inițiale după înlocuirea namespace-urilor.
Reutilizarea API independentă construiește și validează răspunsuri locale cu
două controale negative, fără cereri HTTP sau apeluri de browser.

| Axă de evaluare | Notă (1–100) | Dovezi și limită |
|---|---:|---|
| Responsabilitatea modulelor | 97 | Proprietari expliciți, suite delimitate și fixture-uri doar pentru test |
| Reutilizare API | 94 | Consumator independent; starea REST/configurării rămâne globală procesului |
| Guvernanța codului/testelor | 97 | Inventare de metode/clase, scopuri de dependențe și indicii de reparare |
| Documentație | 96 | 55 de perechi EN/RO revizuite, arhitectură vie HTML/Markdown și comenzi pe proprietari |
| Stabilitatea testelor | 95 | Rulări locale pereche și verificări existente de browser; acceptanța aplicației la distanță este exclusă |
| Portabilitate | 95 | Căi Windows cu spații/Unicode și LF/CRLF; alte sisteme de operare nu au fost rerulate |

Notele sunt evaluări bazate pe dovezi, nu procente de acoperire.
Diagnosticele originale eșuate sau oprite rămân separate de dovezile trecute.
Acceptanța finală pereche, inspecția pachetelor și sincronizarea își păstrează
propriile dovezi legate de sursă în dosarul extern.

<a id="m-004"></a>
<a id="m-004-consumer-target-isolation-and-coherent-module-artifacts"></a>
## M-004: Izolarea țintei consumatorului și artefacte de module coerente

Stare: VERIFIED în limitele componentelor, reactorului pereche și consumatorului independent. Responsabil: reutilizare API și guvernanța modulelor.
Prioritate 92 (impact 94 / expunere 90 / urgență 90).
Calitate inițială 88 (corectitudine 87 / verificare 88 / claritate 90).

- Păstrează URI-ul de bază REST Assured al framework-ului consumator. Fiecare cerere API citește ținta configurată actuală și o păstrează independent de modificările ulterioare.
- Păstrează generice diagnosticele pentru pregătire și autentificare; denumirile produsului demonstrativ aparțin suportului de produs.
- Respinge părinți de module nealiniați, versiuni interne diferite și dependențe partajate de test duplicate, inclusiv în profiluri inactive și gestionarea dependențelor.
- Extinde cazurile de componentă existente cu respingere, reparare și controale asupra stării consumatorului. Păstrează metodele, clasele și scenariile existente ale aplicației.
- Validează un consumator fără părintele ATF față de pachetele finale Core/API, cu controale negative pentru cereri/răspunsuri și fără apeluri HTTP.
- Revizuiește aceleași fapte documentate în EN/RO; păstrează dovezile publicate fără legătură și main_mcp. Fără Atlas sau extindere E2E.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-reuse-20261128.
Închiderea cere controalele originale eșuate, verificări proprii reparate, validare pereche și dovada consumatorului cu pachetele finale înainte de sincronizare.

Calitate livrată 96 (corectitudine 97 / verificare 96 / claritate 95).
Două controale originale eșuate demonstrează modificarea URI-ului consumatorului
și versiunea internă nealiniată nedetectată. Selecția reparată trece 34 de
cazuri API și 121 de arhitectură; ele se suprapun reactoarelor implicite pereche,
care trec câte 748 de cazuri, inclusiv 340 de guvernanță.

Consumatorul fără părintele ATF construiește trei specificații ATF și una proprie,
verifică păstrarea țintei și comportamentul căii de bază moștenite și trece trei
contracte pozitive de răspuns și trei controale negative. Nu efectuează apeluri
HTTP/browser. Clasele și resursele Core/API acceptate corespund dependențelor
efective ale consumatorului; tipurile private de test rămân în afara JAR-urilor de producție.

Cele 585 de identități de metode, 113 proprietari de clase executabile, 596 de
fișiere Java și 55 de perechi de documente revizuite rămân neschimbate numeric.
Nu a rulat nicio selecție Atlas, browser sau E2E a aplicației. Celelalte valori
implicite REST Assured și configurarea Core rămân comune; izolarea țintei nu
înseamnă configurare locală firului de execuție.

| Axă de evaluare | Notă (1–100) | Dovezi și limită |
|---|---:|---|
| Responsabilitatea modulelor | 97 | Proprietari existenți păstrați; părinți, versiuni și clasificatori de test controlați |
| Reutilizare API | 96 | Ținta consumatorului păstrată; configurarea și celelalte valori implicite rămân comune |
| Guvernanța codului/testelor | 97 | Respingerea originală, controale de reparare și diagnostice de versiune aplicabile |
| Documentație | 96 | Limite exacte ale consumatorului și 55 de perechi EN/RO revizuite |
| Stabilitatea testelor | 96 | Selecții existente pereche și controale negative independente; fără acceptanță la distanță |
| Portabilitate | 95 | Rădăcini Windows independente cu Unicode/spații și LF/CRLF; alte sisteme nu au fost rerulate |

Notele sunt evaluări bazate pe dovezi, nu procente de acoperire.
Verificările finale doar pentru feedback și sincronizarea au propriile dovezi.
Echivalența sursei de producție le leagă de validarea completă a reactorului.

<a id="m-005"></a>
<a id="m-005-bounded-api-polling-and-source-backed-configuration-guidance"></a>
## M-005: Polling API limitat și ghid de configurare bazat pe sursă

Stare: VERIFIED în limitele API/componentelor locale, sursei și consumatorului. Responsabil: execuție API și guvernanța documentației.
Prioritate 90 (impact 91 / expunere 90 / urgență 88).
Calitate inițială 90 (corectitudine 91 / verificare 86 / claritate 92).

- Citește configurarea polling-ului la fiecare invocare, respinge intrările invalide înaintea callback-urilor și limitează somnul la bugetul monoton rămas. Consumatorul limitează separat execuția callback-urilor.
- Respinge booleenii API configurați greșit și duratele invalide din fabrică, păstrând comportamentul acceptat cu durată zero.
- Guvernează tabelul API față de cheile declarate, valorile implicite din classpath, contractele de admitere și proprietarii sursă, cu diagnostice precise și controale de reparare.
- Compară sursa și documentația inspectate ATF-J4/Whist fără să execuți checkout-ul modificat sau să imporți sfera platformelor.
- Păstrează inventarul metodelor, structura EN/RO și intrările runtime publice. Fără Atlas, extindere E2E sau emulatoare.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-api-packages-20261128.
Închiderea cere controale negative originale, componente reparate, reactor pereche și dovada consumatorului cu pachetele finale.

Calitate livrată 97 (corectitudine 98 / verificare 97 / claritate 96).
Cinci invocări originale eșuate expun configurarea de polling memorată, admiterea
opțiunilor invalide și lipsa regulii pentru namespace-ul aplicației. Selecția API
reparată trece 29 de cazuri, iar controalele valorilor raportării trec trei cazuri.
După repararea identităților fixture-urilor și legăturilor sursă, trec 127 de cazuri
de arhitectură/documentație și două ale registrului instalat. Ele se suprapun
reactoarelor complete pereche, care trec câte 748 de cazuri, fără eșecuri, erori
sau cazuri omise. Toate cele 58 de componente ale uneltelor de audit trec cu trei epoci coerente.

Consumatorul extern trece șase controale negative independente, inclusiv
configurarea actuală de polling invalidă, opțiuni greșite și durate nule ale
fabricii. Verifică recuperarea și compatibilitatea duratei zero fără apeluri
HTTP/browser. Pachetele acceptate păstrează bytecode Java 11 și exclud tipurile
private de test. Polling-ul limitează programarea și somnul; consumatorul limitează callback-urile.

<a id="source-review-of-atf-j4whist"></a>
### Revizuirea surselor ATF-J4/Whist

Sursa Whist inspectată este la de6441618b060ea408281d0b9b083330beb7b72f, cu 7 modificări
de lucru capturate. Nu a rulat nicio suită Whist, platformă, emulator sau procedură
de release/RAG. Modelele transferabile cele mai utile sunt starea locală evaluării,
hărțile de compilare verificate față de declarații și proveniența JAR-urilor fizice
ale consumatorului. Iterația aplică principiile la admiterea API și faptele setărilor.
Nu copiază motorul jocului, sfera platformelor sau subsetul de scheme.

| Axă a contractului inspectat | ATF_AI (1–100) | ATF-J4/Whist (1–100) |
|---|---:|---:|
| Responsabilitatea modulelor/surselor | 97 | 96 |
| Reutilizare API/validare | 97 | 97 |
| Guvernanța codului/pachetelor | 97 | 97 |
| Claritatea documentației | 97 | 97 |
| Controlul faptelor documentate din sursă | 97 | 97 |
| Proiectarea controalelor negative | 97 | 98 |
| Contracte de dovezi/proveniență | 96 | 98 |
| Proiectarea compilării relocabile | 95 | 95 |

Acestea sunt evaluări ale surselor, nu procente de acoperire, măsurători de
performanță sau un verdict Whist actual de acceptanță. Dosarul extern păstrează
hash-urile surselor selectate, sfera modificărilor locale, observațiile și limitele.
Dovezile actuale de execuție ATF_AI și proiectarea contractelor Whist inspectate
nu se combină într-un total de teste trecute sau un clasament general necondiționat.

<a id="m-006"></a>
<a id="m-006-two-application-package-families-in-atf-tests"></a>
## M-006: Două familii de pachete ale aplicației în atf-tests

Stare: VERIFIED în limitele migrării pachetelor, selecțiilor proprii și auditului istoric. Responsabil: proprietarii pachetelor aplicației.
Prioritate 91 (impact 93 / expunere 90 / urgență 88).
Calitate inițială 89 (corectitudine 92 / verificare 87 / claritate 87).

- Păstrează numai familiile com.api și com.ui sub com în ambele seturi de surse ale aplicației; distinge componentele produsului, scenariile opționale și integrarea existentă între furnizori.
- Păstrează verificarea registrului cu furnizori instalați în integrarea aplicației: ServiceLoader cere ambele adaptoare. Contractele neutre ale registrului rămân în Core. Mută helper-ul de ciclu de viață al aplicației cu testele sale; înlocuiește descrierea veche exclusiv despre framework.
- Migrează împreună identitățile exacte de clase, selecțiile, căile sursă, inventarele revizuite și legăturile curente. Păstrează identitățile istorice capturate și respinge epoci amestecate.
- Protejează limita pachetelor prin respingere/reparare. Păstrează aceleași metode și scenarii ale aplicației; nu executa sau adăuga fluxuri E2E.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-api-packages-20261128.
Închiderea cere migrare bijectivă a identităților/proprietarilor, selecții native proprii, controale de audit istoric și verificări ale documentelor pereche.

Calitate livrată 97 (corectitudine 98 / verificare 97 / claritate 96).
Toate cele 18 mutări Java sunt păstrate; 17 corpuri executabile/de suport sunt
echivalente după înlocuirea identităților, iar o descriere de pachet este corectată.
Inventarele migrează bijectiv la 585 de metode și 113 proprietari. Main are 11
fișiere Java API și 30 UI; test are nouă API și zece UI. Registrul rămâne integrare
cu furnizori instalați, păstrând dependența reală de ServiceLoader.

Regula pachetelor respinge o a treia familie și validează repararea. Toate selecțiile
implicite proprii trec. Componentele de audit păstrează subiectele vechi cu ai,
aplatizate anterior și actuale ale aplicației fără rescrierea dovezilor capturate.
Cele 55 de perechi de documente rămân aliniate, inclusiv arhitectura vie Markdown/HTML.
S-au schimbat doar legături sursă menținute din harta de acoperire Atlas; generarea,
renderer-ul, codul RAG și cititorul publicat rămân neschimbate. Verificările finale
doar pentru feedback și sincronizarea au dovezi separate legate de runtime.

<a id="m-007"></a>
<a id="m-007-library-owned-verification-packages-and-api-reuse-boundaries"></a>
## M-007: Pachete de verificare ale bibliotecilor și limitele reutilizării API

Stare: VERIFIED în limitele sursei locale, consumatorului împachetat și componentelor Extent. Responsabil: arhitectura modulelor și verificarea API reutilizabilă.
Prioritate 90 (impact 92 / expunere 90 / urgență 85).
Calitate inițială 90 (corectitudine 94 / verificare 88 / claritate 86).

- Aliniază verificările private API, Core, Selenium, raportare și guvernanță cu responsabilitatea modulului. Păstrează testele furnizorilor în pachetul implementării unde accesul contează; conservă metodele și modulele proprietare.
- Guvernează namespace-urile verificărilor și ale surselor main. Permite în afara familiei raportării doar subiectul UI exact, exclusiv metadate, nu o excepție arbitrară pentru teste UI.
- Actualizează împreună importurile, suitele, reflecția, rutele sursă, etichetele actuale și identitățile revizuite. Păstrează subiectele istorice capturate.
- Verifică API într-un consumator independent fără părintele ATF, browser, Extent sau fixture-uri private. Păstrează diferența intenționată dintre întârzierea implicită și plafonul antetului pozitiv; documentează onest parsarea acceptată.
- Corectează descrierea pachetului Core și aliniază ghidurile schimbate EN/RO. Generarea Atlas, extinderea E2E și emulatoarele rămân în afara iterației.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-boundaries-20261128.
Închiderea cere controale negative/reparate, reactoare pereche, izolare în pachete, oracole ale consumatorului și legarea exactă a surselor/identităților.

Calitate livrată 98 (corectitudine 98 / verificare 98 / claritate 97).
Cele 135 de relocări Java păstrează 585 de identități de metode și 113 module
proprietare. Din cele 134 de corpuri executabile/de suport, 125 rămân echivalente
după maparea identităților, iar nouă au schimbări explicite revizuite de importuri,
rute sursă, oracole sau etichete. Mutarea rămasă corectează o descriere de pachet.
Ghidul privat al raportării urmează verificările; cele 55 de perechi de documente
păstrează aceeași ierarhie.

Lipsa inițială a controlului namespace-urilor produce eșec înainte de reparare.
Eșecurile ulterioare de compilare/documentație au expus un fixture partajat
package-private și rute vechi. Primele reactoare complete păstrează câte două
eșecuri reale: un fixture negativ nu mai modifica subiectul mutat, iar textul
API depășea bugetul de lectură. Controalele au fost reparate fără suprimări.
Reactoarele finale curate trec câte 748 de cazuri, inclusiv 34 API și 340 de guvernanță.

Trec toate cele 18 cazuri existente de randare locală Extent. Consumatorul Maven
independent trece șapte controale negative, trei secvențe exacte de reîncercare
și o secvență prin fațada publică, fără HTTP, browser sau execuție TestNG.
Apelul său inițial de nivel inferior a expus necesitatea unui pas activ de
raportare; proba eșuată este păstrată separat. Apelantul reparat deține ciclul
pasului și păstrează excepția originală. Diferența dintre întârzierea implicită
și plafonul antetului numeric rămâne neschimbată și documentată.

Inspecția JAR-urilor ține toate cele 173 de tipuri private în afara artefactelor
de producție. Sursa, suitele, reflecția și etichetele actuale migrează coerent;
subiectele native istorice nu sunt rescrise. Nu se invocă generarea/randarea
Atlas; sunt menținute doar rutele actuale către surse/documente.

<a id="m-008"></a>
<a id="m-008-remove-disposable-workspace-output-after-preserving-proof"></a>
## M-008: Eliminarea rezultatului regenerabil după păstrarea dovezilor

Stare: VERIFIED la publicarea finală prin dovezile curățării limitate și păstrării. Responsabil: retenția spațiului de lucru și dovezile mentenanței.
Prioritate 85 (impact 85 / expunere 88 / urgență 80).
Calitate inițială 91 (corectitudine 94 / verificare 90 / claritate 88).

- Inventariază spațiul fără urmărirea punctelor de reanalizare. Separă sursele menținute, dovezile active, referințele fixate, dosarele istorice sigilate și rezultatul regenerabil al compilării.
- Elimină doar copiile de validare proprii, lansatoarele compilate, rezultatul temporar și directoarele sursă abandonate goale după păstrarea rezultatelor originale și JAR-urilor acceptate.
- Păstrează main_mcp, ierarhia HTML/CSS de referință, cache-urile folosite și toate dovezile istorice sigilate. Consemnează zonele păstrate și eliminările măsurate; ștergerea nu echivalează cu maturitatea.
- Actualizează indexurile spațiului, sincronizează ambele ramuri și verifică păstrarea artefactelor live publicate.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-boundaries-20261128.
Închiderea cere dovada curățării limitate, sigilii istorice neschimbate, surse pereche/live curate și sincronizare legată de sursă.

Calitate livrată 97 (corectitudine 98 / verificare 97 / claritate 96).
Inventarul separă sursele, dovezile actuale, istoricul sigilat, referințele fixate
și dependențele folosite. Curățarea elimină doar copiile de validare proprii
iterației, rezultatul compilat/temporar și directoarele Java abandonate goale,
după păstrarea XML-urilor originale și JAR-urilor acceptate. Un XML deja capturat
este referit prin digest, fără a doua copie.

Dovada curățării consemnează căile exacte, totalurile de fișiere/octeți și limitele
de stocare păstrate. Verificările finale leagă sursele EN/RO/live curate, sigiliile
anterioare, ambele ramuri sincronizate și cele 25 de fișiere live publicate păstrate.
main_mcp și referința HTML/CSS rămân disponibile. Dovezile istorice și cache-urile
utilizabile sunt păstrate intenționat; vechimea nu le face automat dispensabile.


<a id="m-009"></a>
<a id="m-009-application-subjects-and-owned-framework-contracts"></a>
## M-009: subiecte ale aplicației și contracte de framework cu proprietari clari

Stare: VERIFIED.
Responsabil: Core, adaptoare, guvernanță și documentația testării.
Prioritate 88 (impact 90 / expunere 90 / urgență 80).
Calitate inițială 80 (corectitudine 88 / verificare 84 / claritate 66).

Patru clase din atf-tests protejau contracte de framework. Clasa de locatori
amesteca două adaptoare și pagini ale produsului. Contractul acțiunilor repeta
try/finally pentru context, acțiune și validare în aceeași metodă.

- Mută contractele neutre în Core și pe cele native în adaptorul propriu.
- Păstrează comparațiile dintre furnizori în guvernanță și selectorii produsului în atf-tests.
- Păstrează cele 11 invocări browser și toate oracolele existente; actualizează inventarele și suitele împreună.
- Folosește context per invocare, validări separate și AfterMethod(alwaysRun=true); nu slăbi așteptările sau limitele.
- Respinge contracte fără subiect al aplicației și cleanup absent sau duplicat; oferă indicii de reparare.
- Păstrează documentația și diagramele EN/RO, împachetarea helperelor și publicarea sincronizată.

Prima selecție de bază execută 45 de cazuri; un startup Playwright la rece
depășește limita existentă de 60 de secunde înaintea observației. Rezultatul
original rămâne FAIL; rerularea cu runtime pregătit are evidență separată.
Nu se adaugă E2E, nu se folosesc emulatoare și nu se regenerează Atlas.

Dovezi: `${ATF_WORK_ROOT}/reviews/test-ownership-20261130`.

Calitate livrată 96 (corectitudine 96 / verificare 96 / claritate 97).
Reactoarele complete calificate trec câte 763 de cazuri pe ediție. Selecția finală
a fixture-ului acțiunilor trece câte 30; reluarea cu backend-ul Extent real trece
tot 30, cu 28 de narațiuni așteptat/observat/verdict și toate cele 26 de intrări.
Dovada relocării native păstrează cele 45 de invocări metodă/date originale și
cele 11 cazuri browser: 5 Selenium, 4 Playwright și 2 selectori ai produsului.

Fixture-ul restituie legăturile temporare de raport înaintea narațiunii listener-ului
și păstrează eșecul original al validării. Cleanup-ul invocării aparține hook-ului.
Revizia semantică HTML a găsit etichete moștenite despre reflecția adaptoarelor;
acțiunile neutre folosesc acum narațiunea existentă a delegării, iar selectorii
produsului păstrează pașii proprii. Verificările sursei finale și o nouă reluare
semantică sunt obligatorii înaintea publicării sincronizate; dovezile native
asociază aceste verificări cu sursa publicată.

Toate cele 459 de clase runtime rămân identice cu baza. Cele opt JAR-uri păstrate
exclud 230 de clase private de verificare din producție; fixture-urile partajate
rămân în clasificatorul tests din Core. Inventarele au 591 de metode și 117
proprietari: două puncte de intrare separate pe furnizor și patru verificări noi
ale framework-ului, fără scenariu nou al aplicației. Cele 57 de perechi documentare
și 28 de vederi ale modulelor/4 ale ghidului păstrează căi relative, comenzi pliate,
hărți orizontale și legende alăturate.

Eșecurile originale rămân originale: o expirare la pornirea inițială, importul
Reporter omis, patru eșecuri de guvernanță pe ediție, o proprietate shell neîncadrată
care nu a executat teste și două expirări Playwright sub încărcare. Reluarea
pregătită de 11 cazuri trece fără modificarea bugetelor sau oracolelor. Aceasta
califică selecția proprie; stabilitatea pornirii inițiale rămâne o limită declarată,
notată 88/100. Nu se pretinde acceptanță publică a produsului, emulator sau generare Atlas.

<a id="m-010"></a>
<a id="m-010-explicit-application-validation-boundaries"></a>
## M-010: limite explicite pentru validarea aplicației

Stare: VERIFIED. Responsabil: validarea aplicației, dovezile contractelor și guvernanța.
Prioritate 88 (impact 90 / expunere 90 / urgență 80).
Calitate inițială 81 (corectitudine 88 / verificare 86 / claritate 66).

Contractele înregistrării amestecau pregătirea, observațiile, aserțiunile și starea recorderului. Cazurile API includeau direct oracole HTTP/schemă/identitate. Păstrează condițiile și metodele existente, mutând oracolele reutilizabile în helperele main; scenariile UI rămân neschimbate, fără E2E noi sau emulatoare.

- Păstrează cele 18 invocări locale și ambele cazuri existente de selectori.
- Verifică local contraexemple de identitate, HTTP, conținut și schemă, fără cereri GoRest.
- Restituie delegații temporari înaintea narațiunii rezultatului; păstrează identitatea eșecului și observațiile imuabile.
- Respinge aserțiunile directe prin indicii clare, controale negative reale și exemple reparate.
- Revizuiește documentele EN/RO, inventarele, pachetele și rezultatele native înaintea sincronizării.

Dovezi: `${ATF_WORK_ROOT}/reviews/validation-layer-20261130`.

Calitate livrată 96 (corectitudine 96 / verificare 95 / claritate 96).
Ambele reactoare complete trec 768 de cazuri fără eșecuri, erori sau omiteri.
Cele 22 de invocări ale componentelor aplicației păstrează cele 18 inițiale și
adaugă patru contraexemple API în memorie. Ambii selectori browser existenți trec.
Trec și cele 34 de contracte ale framework-ului API; scenariile publice cu scrieri
API sunt compilate, fără a fi executate în această calificare.

Opt helpere reutilizabile de validare sunt împachetate în main al aplicației.
Dublurile private ale motorului rămân cu testele adnotate; 230 de clase private
de verificare rămân în afara JAR-urilor de producție. Toate cele 416 clase din
cele cinci biblioteci de execuție corespund bazei. Inventarele păstrează toate
cele 591 de metode inițiale și declară acum 596 de metode și 118 clase executabile.

Raportul Extent real corespunde tuturor celor 22 de rezultate ale componentelor.
Cele opt contracte ale înregistrării păstrează narațiunea așteptat/observat/verdict
după restituirea auditului temporar. Metodele numite de validare și observațiile
imuabile sunt puncte de integrare; schimbarea nu include un adaptor nou de raportare.

Cele 57 de documente pereche și 28 de vederi ale modulelor/4 ale ghidului păstrează
legături relative, diagrame orizontale, legende alăturate și comenzi colapsate.
Guvernanța respinge dependențele directe și statice de aserțiuni, verifică exemple
reparate și separă exemplele literale de codul executabil. Verificările finale
ale ambelor ediții sunt reluate după consemnarea închiderii.

Refuzurile originale rămân păstrate: primele două reactoare resping pachetul de
validare API al produsului cu aspect generic. Acesta trece sub domeniul user,
fără slăbirea regulii pachetelor. O proprietate Maven neîncadrată în ghilimele
execută zero teste de selectori; invocarea corectată are propria dovadă cu două
cazuri trecute. Nu se adaugă E2E, nu se folosește emulator și nu se generează Atlas.

<a id="m-011"></a>
<a id="m-011-free-static-analysis-and-source-grounded-triage"></a>
## M-011: analiză statică gratuită și triere pe codul real

Stare: VERIFIED. Responsabil: calitatea codului, guvernanță și dovezile rapoartelor.
Prioritate 88 (impact 90 / expunere 80 / urgență 95).
Calitate inițială 67 (corectitudine 85 / verificare 50 / claritate 60), pentru procesul auditului, fără evaluarea comportamentului produsului.

Aplică SpotBugs, PMD/CPD, ArchUnit și Checkstyle unui reper fixat de sursă. Separă diagnosticele native și notele zonelor de cod de utilitatea instrumentului; păstrează refuzurile inițiale și verifică recomandările în raport cu contractele reale.

- Fixează identitățile instrumentelor/configurației, include main și teste, păstrând XML/HTML/SARIF original.
- Tratează intrările și rapoartele absente, precum și erorile de procesare, ca analiză incompletă.
- Verifică dependența SDK și remedierea reală, plus contraexemple despre versiuni/scop/excluderi, cu indicii.
- Mută recomandările utile în feedback cu responsabil; nu suprima avertismentul pentru creșterea notei.
- Păstrează structura EN/RO, testele native relevante și sincronizarea main/main_RO.

Invocarea inițială SpotBugs eșuează într-o cale Unicode înaintea analizei. O probă independentă a lansării Java confirmă transformarea lui Omega în semnul întrebării în argumentul procesului copil pe această combinație Windows/JDK. Rularea din staging ASCII este o calificare separată; ea nu certifică portabilitatea Unicode.

Dovezi: `${ATF_WORK_ROOT}/reviews/static-analysis-20261201`.

Calitate livrată 95 (corectitudine 94 / verificare 96 / claritate 94), pentru
procesul de analiză. Reactorul complet EN trece 772 de cazuri; selecția RO trece
387 de cazuri. Cazul existent pentru capturi trece separat cu codificarea windows-1252.
Cele patru metode noi verifică granițele bytecode și configurația auditului;
nu se adaugă E2E, emulator sau funcționalitate runtime.

Cele șapte rapoarte per instrument sunt complete: SpotBugs 338, PMD
3437, Checkstyle 857 observații și CPD 3 grupuri. Aceste valori
sunt recomandări de analizat, fără echivalare cu defecte sau note de calitate.
Utilitatea evaluată: ArchUnit 96, SpotBugs 90, PMD 88, CPD 87, Checkstyle 86.

Fixture-ul existent folosește explicit UTF-8 și este reutilizat de testul pentru
capturi, cu un oracol independent al decodificării. Trei importuri neutilizate
sunt eliminate. Contractele negative cu null și aserțiunile utile rămân intacte.
Prima configurație PMD păstrează cele șapte erori de procesare; aceeași regulă
LoosePackageCoupling primește apoi un domeniu explicit, fără suprimare globală.

Sunt păstrate cele două invocări oprite de operator înaintea testelor, după
detectarea a doi scriitori Maven în același snapshot. Rulările de înlocuire sunt
izolate. Primele reactoare complete refuză inventarul nesortat, catalogul tehnic,
aliasul RO și datele de probă neconforme politicii de limbă; repararea păstrează
toate verificările și contraexemplele. Limitarea lansării Unicode rămâne explicită.
Ghidul nou are patru vederi desktop EN/RO verificate; închiderea documentară este
urmată de verificări finale în ambele ediții. Rapoartele, sursele și triajul rămân
în dosarul de dovezi; analiza nu este un prag automat de zero avertismente.

<a id="m-012"></a>
<a id="m-012-focused-documentation-governance-responsibilities"></a>
## M-012: responsabilități clare în guvernanța documentației

Stare: TODO. Responsabil: guvernanța documentației.
Prioritate 68 (impact 70 / expunere 70 / urgență 60).
Calitate inițială 82 (corectitudine 92 / verificare 90 / claritate 60).

PMD semnalează complexitate în MarkdownDocumentationRules. Revizuirea codului
confirmă amestecul dintre catalogul tehnologiilor, lizibilitate și paritatea
documentelor. Separă gradual responsabilitățile în helper-ele de guvernanță
corespunzătoare, păstrând toate regulile și mesajele de remediere.

- Începe cu validarea catalogului tehnic; păstrează API-ul public existent.
- Păstrează fiecare control negativ și exemplu reparat, fără reducerea aserțiunilor.
- Compară cazurile native, regulile active și EN/RO înainte/după extragere.
- Verifică noua structură prin același profil; numărul brut PMD nu este criteriu de acceptare.

Dovezi: `${ATF_WORK_ROOT}/reviews/static-analysis-20261201` (triaj și surse fixate).

<a id="focused-maintenance-acceptance"></a>
### Criterii pentru mentenanță focalizată

- Păstrează extragerea din M-012 incrementală: responsabilitatea tehnologiilor, lizibilitatea și paritatea edițiilor au nevoie de evaluatori separați, diagnostice neschimbate și aceleași controale invalide/reparate. Păstrează fațada publică existentă.
- Revizuiește coeziunea pachetelor separat de lungimea fișierelor, inclusiv clientul/validarea API și helperele testelor de guvernanță. Preferă responsabilități semantice; orice convenție de opt tipuri are nevoie de scop explicit, excepții revizuite și probe de creștere/substituție, fără mutări mecanice.
- Mută narațiunile revizuirilor încheiate în ghidurile responsabile sau istoricul Git după verificarea referințelor și a regulilor de păstrare. Închide criteriul igienei feedback-ului când registrul activ și paginile responsabile păstrează lacune acționabile, fără note livrate și jurnale de execuție repetate.

<a id="m-013"></a>
<a id="m-013-maintained-audit-execution-and-native-evidence-contracts"></a>
## M-013: execuție menținută a auditului și contracte pentru dovezile native

Stare: VERIFIED. Responsabil: auditul calității și guvernanță.
Prioritate 87 (impact 88 / expunere 86 / urgență 85).
Calitate inițială 82 (corectitudine 90 / verificare 80 / claritate 74).

Prima comparație a instrumentelor este reproductibilă prin scripturi locale de
revizuire. Mută cerințele stabile de execuție și dovezi în modulul de guvernanță.
Păstrează detectorii generici în instrumente și promovează doar invariante ATF justificate.

- Rulează producători nativi secvențial, pe sursă fixată, cu indicii de remediere.
- Respinge XML vechi, scop nativ greșit, erori de procesare, teste sărite și schimbări.
- Verifică executabilul real, sursa și identitățile instrumentelor rezolvate.
- Păstrează eșecurile originale și separă fixture-urile de rulările reale ale instrumentelor.
- Revizuiește EN/RO, reia testele native relevante și sincronizează main/main_RO.

Dovezi: `${ATF_WORK_ROOT}/reviews/quality-audit-process-20261201`.

Calitate livrată 96 (corectitudine 97 / verificare 97 / claritate 95), pentru
execuția menținută a auditului. Comanda reală încheie patru faze, verifică cele
21 de metode fixate și păstrează 28 de rapoarte native ale analizoarelor.
Observațiile sunt SpotBugs 372, PMD 3673, Checkstyle 858 și CPD
3 grupuri; sunt recomandări consultative, fără echivalare cu defecte.

Reactorul complet RO trece 789 de cazuri la reperul reparat. Selecția curentă
de guvernanță trece 149, inclusiv 17 metode noi pentru componentele auditului.
Cele cinci biblioteci runtime și scenariile aplicației păstrează sursele existente;
nu se adaugă E2E, emulator sau Atlas. Închiderea documentară are reverificare
separată în ambele ediții. Cele 58 de perechi au revizuirea actualizată.

Proba reală păstrează corect numele directorului cu Omega. Configurația UTF-8,
bootstrap-ul compilat, sursele și cele opt artefacte analizor/plugin au identități
legate de dovezi. Instrucțiunile, stările și limitele au exemple colapsate;
patru vederi desktop ale ghidului sunt verificate. Rapoartele native rămân
separate de rezultatele TestNG și de rapoartele Extent.

Refuzurile originale sunt păstrate: curățarea obiectelor Git read-only pe
Windows provoca erori de configurare TestNG și verificări sărite. Fixture-ul
eliberează responsabilitatea și elimină atributul numai în directorul temporar
alocat. O probă de argumente JVM producea un nume Unicode corupt; datele trec
acum prin Properties UTF-8 și argumente native ASCII. Proba oprită rămâne
neîncheiată, fără promovare la succes. Limita instrumentelor din aval pentru
unele căi Unicode rămâne explicită; nu există conversie automată în ASCII.

M-012 rămâne acceptat pentru separarea responsabilităților documentației.
Detectorii generici rămân în instrumente; invariantele ATF primesc controale
negative și exemple reparate justificate, fără multiplicarea regulilor identice.

Calibrarea finală preferă linia directă SpotBugs și etichetează explicit contextul
clasei/metodei. Producătorii originali păstrează commit-ul capturat; parserul final
este verificat pe XML real nemodificat și cazuri native de componentă, cu
proveniență separată a normalizării.
