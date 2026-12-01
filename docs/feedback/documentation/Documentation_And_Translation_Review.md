<a id="documentation-contracts-and-semantic-translation-review"></a>
# Contractele documentației și revizuirea semantică a traducerilor

Arie istorică: F-011 era deschis în această revizie capturată. Corecția ulterioară
a componentei și acceptanța curentă sunt în [F-011](../atlas/Behavior_And_Negative_Cases.md#f-011);
aceasta nu rerulează și nu redenumește dovezile anterioare de produs/Atlas.

Bază: engleză `fd5cf47f403bd01d00dbb1a40f17d9a37496e843` și română
`b62d4e9dd3690b25f7ea9de16b84867cb88c561d`. Referința J0 doar pentru citire este
`96f50e5f277771ca9dfac3b7c959b47188afd0b0`, inclusiv cele două schimbări locale
de feedback observate. Această revizuire nu schimbă surse, lucru în curs sau
rezultate de test J0. Domeniu: teste existente de guvernanță/componentă,
documentație întreținută și aceleași 21 de căi README; fără funcționalități runtime sau scenarii de produs.

<a id="d-009"></a>
<a id="d-009-protect-complete-documentation-and-faithful-readme-editions"></a>
## D-009: Protejează documentația completă și edițiile README fidele

- Responsabil: regulile existente de documentație, diagnosticele eșecurilor și
  politica edițiilor README; fiecare afirmație factuală păstrează responsabilul implementării/POM-ului.
- Prioritate: 85, din impact/risc/urgență 90/80/80.
- Calitate inițială: 78, din corectitudine/verificare/claritate 85/65/80.
- Observație inițială: toate cele 47 de fișiere Markdown întreținute au deja
  blocuri tipizate, progresie validă a titlurilor și niciun tag de prezentare
  interzis, dar controlul impune unele reguli structurale doar README-urilor.
  Un inventar conform al documentelor nu demonstrează respingerea unei regresii viitoare de către control.
- Contraexemple inițiale: schimbarea valorii inline `ui.engine` în `unknown.engine`
  sau a unui rând numeric de tabel din versiunea 1.0.0 / 16 cazuri în 9.0.0 / 99
  cazuri nu produce constatări în verificatorul de paritate acceptat înaintea
  revizuirii. Structura și legăturile corespund, dar sensul tehnic se schimbă.
- Revizuire semantică: toate cele 21 de perechi README și cele 20 de blocuri de
  cod obișnuite sunt revizuite. Perechile existente păstrează conținutul tehnic
  inline, căile, diagramele și exemplele. Totuși, unele precizări din feedback-ul
  românesc pierd sens: succesul limitat al catalogului, starea sursei modificate,
  controalele wildcard, dovezile opționale de recuperare și commitul sursă exact necesită formulări precise.
- Alte defecte observate: un fragment de responsabil pentru remediere emis
  de Node nu se rezolvă; exemplul de subiect Atlas omite un index obligatoriu
  de referință sursă; unele observații istorice folosesc prezentul; diagrama
  de închidere din documentația vie omite precizarea cunoscută a căii de eșec F-011.
- Așteptat: aplică verificările structurale/editoriale suportate fiecărui
  document Markdown întreținut, protejează codul inline și datele numerice din
  tabele, păstrează responsabilii/reverificările reale de diagnostic și controalele
  negative exacte și revizuiește explicit semantic fiecare README românesc.
  Cazurile pozitive trebuie să accepte exemple literale, reveniri valide în ierarhie și delimitări echivalente de cod.
- Adoptare selectivă J0: blocuri tipizate, titlu/ierarhie, structura blocurilor
  pliabile, marcaje editoriale limitate și revizuirea afirmație–sursă. Păstrează
  verificările factuale AI existente, exemplele Java 11, legarea sursei perechii
  vii și identitatea exactă a diagnosticului. Cataloagele specifice J0, bugetele
  de stil, legendele obligatoriu pliate și direcția unică a diagramelor nu sunt copiate.
- Stare: VERIFIED pentru domeniul revizuirii documentației/guvernanței și semanticii
  README de mai jos. Aceasta nu certifică toate traducerile sau diagramele posibile.
- Calitate livrată: 94, din corectitudine/verificare/claritate 94/94/94.
  Prioritatea și evaluarea inițială de mai sus își păstrează domeniul original.

<a id="acceptance-and-proof-boundaries"></a>
## Acceptanță și limitele dovezilor

1. Exercită mutații negative semnificative și demonstrează reparări reale pentru
   noile limite ale documentației și datelor protejate. Păstrează contraexemplele
   inițiale originale și orice încercare nereușită de verificare.
2. Validează toate documentele Markdown întreținute și perechea esențială Living
   HTML/Markdown, inclusiv digestul sursei, legăturile reale responsabile și limitările declarate.
3. Revizuiește toate cele 21 de perechi README pentru sens complet. Păstrează
   căile, ancorele de intrare în engleză, codul inline/blocuri, datele numerice
   din tabele și topologia diagramelor; traduce complet etichetele explicative și proza lizibilă.
4. Rezolvă rutele reale ale indiciilor emise și execută reverificarea lor
   întreținută în domeniul componentei. Un șir sursă cu numele regulii nu este un oracol.
5. Randează diagramele schimbate și inspectează etichetele, săgețile și aranjamentul
   vizibile. Validarea structurală nu certifică aspectul vizual sau paritatea semantică.
6. Păstrează codul, inventarul de teste și identitatea non-README între ediții,
   exceptând unica proprietate de ediție declarată. Rulează verificările în
   instantanee izolate sub rădăcina externă de lucru și sincronizează commiturile verificate.

Rădăcina externă a revizuirii este
`${ATF_WORK_ROOT}/reviews/20261125-documentation-deep-review`. Contraexemplele
inițiale, domeniul de revizuire per document, instantaneele sursei, comenzile
selectate și rezultatele native reale au roluri distincte. Cititoarele generate
E2E/Atlas curente își păstrează reviziile capturate și octeții originali;
acest document nu le redenumește drept execuții ale unor schimbări ulterioare de documentație.

F-011 este verificat în înregistrarea de componentă legată; G-014 rămâne o observație externă capturată. Obligația LD-11 de
curățare a datelor aplicației rămâne PARTIAL. Revizuirea nu adaugă în feedback îmbunătățiri ale fluxurilor E2E.

<a id="verified-review-and-execution"></a>
## Revizuirea și execuția verificate

Inventarul sursă întreținut conține acum 48 de documente Markdown, inclusiv
această înregistrare de feedback, și HTML-ul Living pereche. Toate cele 21 de
README-uri românești au fost citite în comparație cu sursele responsabile
englezești; sunt păstrate 113 poziții de titluri, toate cele 20 de blocuri de
cod obișnuite, conținuturile tehnice inline, legăturile, cantitățile și topologia
Mermaid. Patru README-uri responsabile românești au primit reparări semantice/de
claritate limitate; noua secțiune de guvernanță este tradusă complet. Celelalte documente păstrează aceeași sursă engleză în ambele ediții.

| Verificare | Sursă capturată | Rezultat real | Înregistrare externă |
|---|---|---|---|
| Responsabilii compleți de guvernanță a documentației, arhitecturii și limbii sursei | Engleză `f51cceaefa898f6683775d6cce26b16699e24834` | 250/250 PASS, zero erori/eșecuri/omiteri | modules-documentation-review-main-governance-01 |
| Aceiași responsabili cu perechea engleză explicită | Română `76331087fcf4b37bdde3809ea0a889cd66abc14e` | 250/250 PASS, zero erori/eșecuri/omiteri | modules-documentation-review-ro-governance-01 |
| Toate utilitarele Node întreținute de componentă/guvernanță | Engleză `f51cceaefa898f6683775d6cce26b16699e24834` | 182/182 PASS, zero cazuri anulate/omise/TODO | node-01 |
| Contraexemple noi focalizate, reparări reale și responsabili de diagnostic | Sursă de guvernanță revizuită, hash-uri de fișiere păstrate înaintea reviziei | 20 de invocări directe de componentă PASS | focused-01 |
| Randare desktop nativă | Surse de guvernanță EN/RO păstrate și Living HTML actualizat | 6 înregistrări, 10 observații SVG, 12 capturi; fără constatări de pagină/consolă/cereri/depășire | docsDiagram01 |

Selecția Java execută DocumentationGovernanceTest,
FrameworkArchitectureGovernanceTest și JavaSourceScannerTest existente, cu
cealaltă ediție materializată furnizată explicit. Cele 250 de cazuri sunt
rezultate de guvernanță, nu rerularea fiecărei regresii a frameworkului sau
a E2E-urilor de produs păstrate. XML-urile native, manifestele sursei,
argumentele rezolvate, jurnalele și codurile de ieșire sunt sub
`${ATF_WORK_ROOT}/runs`; dovezile Node și vizuale folosesc rădăcina revizuirii de mai sus.

Controalele existente de sursă protejează acum structura tuturor documentelor
Markdown întreținute și marcajele editoriale cunoscute. Cazuri negative
independente resping deriva literalilor tehnici și a tabelelor numerice,
apoi o corecție reală elimină constatarea. Exemplele literale, revenirile
titlurilor, reașezarea prozei și delimitările echivalente de cod rămân valide.
Mesajele de eșec păstrează dovada, sensul, indiciul de reparare, responsabilul
și reverificarea; noul control de componentă rezolvă și execută o comandă reală Node de remediere emisă pe intrări sintetice.

Revizuirea vizuală a folosit lățimi desktop native de 1440 și 900, cu resurse
Mermaid/Markdown capturate local și intrări neschimbate. Acoperă diagramele de
guvernanță schimbate și secțiunea Living F-011. Nu este un certificat vizual
pentru toate documentele, de accesibilitate sau de absență universală a
coliziunilor diagramelor. Revizuirea de sursă și cea semantică umană își păstrează limitele distincte ale dovezilor.

Nu s-au schimbat Java de producție, POM-uri, resurse runtime, metode de test
de produs sau scenarii de browser. Cititoarele generate existente și
observațiile lor eșuate rămân la reviziile originale capturate. Verificarea
de închidere a documentației/edițiilor și identitățile finale ale ramurilor
sunt păstrate separat după reconcilierea acestei înregistrări; copierea sau
sincronizarea sursei nu execută din nou testele acesteia.

<a id="d-036"></a>
<a id="d-036-concise-project-identity-and-source-backed-technology-orientation"></a>
## D-036: Identitatea concisă a proiectului și tehnologiile susținute de surse

Stare: VERIFIED în limitele faptelor sursă, regulilor editoriale și documentației pereche. Responsabil: documentația principală și guvernanța documentației.
Prioritate 83 (impact 86 / expunere 82 / urgență 77).
Calitate inițială 91 (corectitudine 93 / verificare 88 / claritate 91).

- Explică într-o introducere concisă scopul framework-ului și relația dintre REST Assured, furnizorii de browser, TestNG, Extent opțional și guvernanță.
- Plasează un singur tabel cu trei coloane într-o zonă colapsată după introducere. Păstrează lizibile rolurile și rutele către module; versiunile exacte rămân la proprietarii Maven reali.
- Distinge raportarea opțională, mock-urile exclusiv pentru teste și suportul compilatorului cu provided. Verifică declarațiile active, scope-urile sursă și rutele documentare reale prin controale negative/reparate constructive.
- Păstrează cele două diagrame de arhitectură, inventarul testelor și sensul/structura EN/RO. Codul runtime, E2E și generarea Atlas rămân neschimbate.

Dovezi: ${ATF_WORK_ROOT}/reviews/readme-technology-20261128.
Închiderea cere fapte tehnologice legate de sursă, controale reale de respingere/reparare, verificări documentare pereche și ramuri curate sincronizate.

Calitate livrată 97 (corectitudine 98 / verificare 97 / claritate 96).
Introducerea explică în trei propoziții automatizarea API/UI și tehnologiile reale
ale execuției. Un singur tabel colapsat cu trei coloane mapează douăsprezece
tehnologii selectate la roluri, responsabili sursă și utilizare; versiunile exacte
rămân în POM-uri. Repetițiile sunt eliminate, iar observația rămâne distinctă de acceptanță.

DOC-TECHNOLOGY-STACK verifică rândurile reale, rutele sursă și scope-urile
dependențelor directe active. Controalele resping prezentarea absentă, delimitată
ca exemplu sau comentată, poziționarea prematură/deschisă, separatorul greșit,
rândurile lipsă/duplicate, responsabilii greșiți, raportarea retrasă, Extent
obligatoriu și scope-urile greșite ale mock-urilor/compilatorului. O declarație
doar gestionată sau într-un profil inactiv nu înlocuiește dependența activă.
Reparațiile reale elimină constatările și păstrează hint-uri cu responsabil.
Diagramele sursă existente rămân neschimbate.

Rularea negativă inițială de un caz eșuează cu o regulă fără efect. Prima selecție
reparată expune spațiile celulelor Markdown; normalizarea corectează parserul
fără relaxarea faptelor. Primele rulări pereche de 340 de cazuri detectează un
literal localizat în test; preluarea etichetei din datele documentului îl repară,
fără excepții de limbă. Ambele selecții finale de guvernanță trec 340 de cazuri,
fără eșecuri, erori sau omiteri. Inventarul de 585 de metode/113 proprietari,
codul runtime, POM-urile și Atlas rămân neschimbate; toate cele 55 de perechi își păstrează rutele.

Controalele structurale/sursă completează revizuirea umană a rolurilor și sensului
tradus. Nu reprezintă un catalog exhaustiv al dependențelor sau un certificat
vizual pentru orice renderer Markdown. Verificările finale de feedback/ediție
și identitățile ramurilor sincronizate sunt capturate separat în dosarul extern.

<a id="d-037"></a>
<a id="d-037-module-roles-and-complete-direct-dependency-scope"></a>
## D-037: Rolurile modulelor și scopul tuturor dependențelor directe

Stare: VERIFIED în sfera documentației și a guvernanței bazate pe surse. Responsabil: documentația modulelor și guvernanța documentației.
Prioritate 81 (impact 84 / expunere 81 / urgență 74).
Calitate inițială 90 (corectitudine 89 / verificare 88 / claritate 93).

- Prezintă concis scopul fiecărui modul, cu o diagramă deschisă a responsabilităților și legendă colapsată.
- Documentează toate dependențele directe active într-un tabel tehnologic colapsat cu trei coloane; distinge scopurile de execuție, compilare și verificare privată.
- Verifică declarațiile față de POM-ul responsabil, păstrează exemplele sursă și corectează responsabilitatea învechită a raportului agregat.
- Păstrează sensul EN/RO, legăturile sursă și inventarul testelor existente; califică ambele ediții fără E2E noi sau emulatoare.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-readmes-20261129.
Închiderea cere controale reale de respingere/reparare, rezultate native în ambele ediții și main/main_RO sincronizate.

Calitate livrată 97 (corectitudine 98 / verificare 98 / claritate 95).

Cele șapte ghiduri de module prezintă concis scopul și toate cele 45 de declarații
directe din configurația implicită a POM-urilor. Tabelele cu trei coloane disting
compile, runtime, provided și test, inclusiv clasificatorul privat Core. Core are
o diagramă proprie de compoziție; legendele, exemplele complete de browser și
comenzile rămân colapsate. Trei ghiduri de pachete clarifică responsabilitatea
ascultătorului Core, a contractelor de pași și a publicării agregate.

DOC-MODULE-TECHNOLOGY respinge deriva tabelului și a sursei prin 90 de controale
negative în testul existent. O regulă dezactivată produce eșecul nativ așteptat;
regula reparată trece. O invocare inițială cu un argument PowerShell separat
greșit se oprește înainte de teste și este păstrată distinct. Ambele selecții
complete de guvernanță trec câte 340 de cazuri, fără eșecuri, erori sau omiteri.

Inventarul de 585 de metode și 113 responsabili executabili, codul de execuție,
POM-urile și Atlasul rămân neschimbate. Toate cele 55 de perechi de documente
păstrează codul, structura și legăturile tehnice. Verificarea finală a feedback-ului
și a edițiilor este capturată separat după această închidere. Aceste rezultate
nu rerulează întregul runtime sau scenariile de produs.

<details>
<summary>Comparație focalizată a documentației — ATF_AI / ATF-J0 / ATF-J1</summary>

Notele 1–100 sunt judecăți de revizuire a surselor selectate, nu procente de
acoperire sau verdicte de execuție pentru proiecte întregi. J0 și J1 au modificări
locale înregistrate; fișierele citite sunt păstrate în dosarul extern. Nu le-am
rulat testele în această revizuire.

| Axă | ATF_AI | ATF-J0 | ATF-J1 |
|---|---:|---:|---:|
| Orientarea README-ului principal | 97 | 94 | 96 |
| Prezentarea tehnologiilor în README-ul principal | 98 | 95 | 94 |
| Scopul și responsabilitățile modulelor | 97 | 94 | 96 |
| Trasabilitatea tehnologiilor și scopurilor pe module | 98 | 90 | 91 |
| Ghidarea consumatorului reutilizabil | 96 | 95 | 94 |
| Sensul diagramelor și legende | 94 | 91 | 94 |
| Concizie și detalii progresive | 96 | 90 | 93 |
| Guvernanța executabilă a documentației | 97 | 95 | 96 |

Controalele automate completează revizuirea umană a sensului rolurilor și a
diagramelor; nu certifică fiecare formulare sau randarea în orice cititor Markdown.
Scorul diagramelor păstrează explicit această limită. README-ul principal și
prezentarea sa tehnologică au fost reverificate; conținutul lor rămâne stabil.

</details>

<a id="d-038"></a>
<a id="d-038-compact-diagrams-and-browser-reviewed-readability"></a>
## D-038: Diagrame compacte și lizibilitate verificată în browser

Stare: VERIFIED în sfera sursei și a randării documentației. Responsabil: ghidurile modulelor și guvernanța prezentării.
Prioritate 79 (impact 82 / expunere 79 / urgență 72).
Calitate inițială 93 (corectitudine 96 / verificare 87 / claritate 95).

- Verifică fiecare README de modul în Chromium real la lățimi desktop de 1440 și 1000, cu detaliile închise și deschise.
- Corectează sensul săgeților din Core și arată harta modulului înaintea explicațiilor detaliate; păstrează responsabilitățile și limitele sursei.
- Scurtează diagramele fără a pierde deciziile și cazurile negative; guvernează dimensiunea hărții și etichetele cu indicii concrete.
- Compară EN/RO și verifică geometria randată, tabelele și exemplele existente. Fără schimbări Atlas, E2E noi sau emulatoare.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-readability-20261129.
Închiderea cere capturi revizuite, controale negative/reparații reale și rezultate native pentru ambele ediții.

Calitate livrată 97 (corectitudine 98 / verificare 98 / claritate 95).

Toate cele șapte module au harta deschisă în prezentarea generală, cu 4–8
responsabilități și etichete scurte. Core distinge folosirea contractului de
ciclul de viață și păstrează cauza inițială pe ramura eșecului de achiziție.
Hărțile adaptoarelor explică selecția detaliată în legendă; sondarea API păstrează
cinci noduri, decizia, expirarea bugetului și pauza limitată.

Cele 28 de combinații modul/limbă/lățime sunt măsurate în Chromium real, la
1000 și 1440. Toate cele nouă diagrame au fost inspectate vizual în ambele
limbi. Eticheta minimă efectivă este aproximativ 13,6 px, față de 10,6 px
inițial; pagina și tabelele deschise nu depășesc lățimea.

Un traseu Core care intersecta zona adaptorului a trecut măsurătorile numerice;
inspecția vizuală a corectat ordinea nodurilor fără schimbarea relațiilor. Patru
vederi Core au fost refăcute, iar celelalte 24 sunt reutilizate numai după
identitatea exactă a sursei și HTML-ului. Capturile originale rămân păstrate.

Guvernanța adaugă 12 controale de sursă în testul existent și o componentă
reutilizabilă cu 29 de teste. Respinge capturi lipsă, etichete care nu corespund
sursei, text mic, tăieri și geometrie invalidă. O primă verificare prea strictă
a respins diferența legitimă de -1 px produsă de bordurile colapsate; componenta
are acum un control separat pentru această măsurătoare reală și pentru depășirea
pozitivă. Observațiile nereușite și reparația sunt păstrate distinct.

Selecția extinsă inițială trece câte 340 de cazuri în EN/RO; componenta reparată
trece câte 29. După închiderea acestui feedback, selecția extinsă este rerulată
pe sursa finală. Cele 55 de perechi, 585 de metode Java și 113 responsabili
executabili rămân aliniate. Codul runtime, POM-urile și Atlasul sunt neschimbate.

<details>
<summary>Reevaluarea documentației — note 1–100</summary>

Notele sunt judecăți de revizuire, nu procente de acoperire. Scorurile comparative
J0/J1 din D-037 rămân legate de sursele capturate atunci; nu sunt verdicte noi
de execuție.

| Axă | Înainte | Acum |
|---|---:|---:|
| Orientarea README-ului principal | 97 | 97 |
| Prezentarea tehnologiilor în README-ul principal | 98 | 98 |
| Scopul și responsabilitățile modulelor | 97 | 97 |
| Trasabilitatea tehnologiilor și scopurilor pe module | 98 | 98 |
| Ghidarea consumatorului reutilizabil | 96 | 96 |
| Sensul diagramelor și legende | 94 | 97 |
| Concizie și detalii progresive | 96 | 97 |
| Guvernanța executabilă a documentației | 97 | 98 |

Limitele sursei și geometria nu certifică sensul sau fiecare renderer, font,
ecran ori cerință de accesibilitate. Revizuirea umană rămâne parte din acceptanță.

</details>

<a id="d-039"></a>
<a id="d-039-capture-identity-and-concise-module-guidance"></a>
## D-039: Identitatea capturilor și explicații concise ale modulelor

Stare: VERIFIED în sfera documentației și a identității capturilor. Responsabil: guvernanța randării și ghidurile modulelor.
Prioritate 85 (impact 88 / expunere 85 / urgență 78).
Calitate inițială 93 (corectitudine 91 / verificare 93 / claritate 95).

- Cazul negativ reprodus arată că vechiul verificator acceptă măsurători nemodificate după schimbarea unei relații, dacă etichetele rămân identice. Dovezile anterioare cu registru explicit de identitate rămân legate de reviziile lor; componenta reutilizabilă cere întărire.
- Leagă măsurătorile de fișierele Markdown/HTML, de sursa încărcată efectiv în DOM și de rendererul folosit. Respinge versiunile istorice fără dovezi noi.
- Include valorile observate și poziția celulei/etichetei în diagnostice. Verifică erorile CLI, repararea reală și păstrarea observațiilor inițiale.
- Colapsează explicațiile repetitive despre pachetele de verificare, păstrând ancorele și responsabilitățile; verifică randarea EN/RO și curăță ieșirile temporare.

Dovezi: ${ATF_WORK_ROOT}/reviews/module-render-contract-20261129.
Fără schimbări Atlas/runtime, E2E noi sau emulatoare.

Calitate livrată 97 (corectitudine 98 / verificare 98 / claritate 95).

Cele șase ghiduri de bibliotecă/guvernanță colapsează explicațiile repetate despre
pachetele de verificare, cu ancorele și limitele private intacte. Harta API/UI a
aplicației și deciziile de verificare rămân vizibile. Șase controale de sursă
resping lipsa, duplicarea, expunerea și exemplele care pretind a fi secțiuni reale.

Componenta cere schema 2 și compară identitatea manifestului, rendererului,
fișierelor Markdown/HTML și sursei încărcate în DOM. Cazul negativ real schimbă
o relație cu etichete identice: verificatorul anterior accepta măsurători vechi;
cel actual le respinge. Un format istoric este respins fără modificarea
octeților săi; dovezile istorice nu sunt redenumite drept acceptanță curentă.

Diagnosticele indică vederea, diagrama, eticheta/celula și valorile măsurate. CLI-ul
respinge JSON invalid, surse/asset-uri schimbate, nume nesigure, argumente ambigue
și suprascrierea rezultatelor. Cele 49 de teste de componentă trec în ambele
ediții, inclusiv reparări reale și păstrarea unui rezultat existent.

Capturi Chromium noi acoperă 28 de combinații EN/RO la 1000 și 1440. Manifestul
și sursa efectivă sunt identificate înaintea măsurătorilor; eticheta minimă rămâne
aproximativ 13,6 px, fără tăieri sau depășirea paginii/tabelelor. Verificarea
focalizată trece 68 de cazuri; selecția extinsă trece 340 pe ediție. După această
închidere, feedback-ul, prezentarea și edițiile sunt verificate pe sursa finală.

Cele 55 de perechi, 585 de metode Java și 113 responsabili executabili rămân
aliniate. Runtime-ul, POM-urile și Atlasul sunt neschimbate. Curățenia păstrează
dovezile originale și elimină numai clasele și directoarele temporare proprii;
istoricul deja compactat, main_mcp și celelalte proiecte rămân protejate.

<details>
<summary>Note 1–100 și limita dovezii</summary>

| Axă | Înainte | Acum |
|---|---:|---:|
| Scopul și responsabilitățile modulelor | 97 | 97 |
| Trasabilitatea tehnologiilor pe module | 98 | 98 |
| Diagrame și legende | 97 | 97 |
| Concizie și detalii progresive | 97 | 98 |
| Identitatea capturilor în componenta reutilizabilă | 93 | 98 |
| Diagnostice de randare cu indicii precise | 94 | 98 |
| Corespondența documentației EN/RO | 98 | 98 |
| Orientarea README-ului principal | 97 | 97 |

Notele sunt judecăți de revizuire pe această componentă și documentație, nu
procente de acoperire. Identitatea declarată și geometria nu autentifică un
producător ostil și nu certifică orice renderer, ecran sau sens al relațiilor.
Inspecția vizuală și compararea cu sursa rămân obligatorii.

</details>

<a id="d-043"></a>
<a id="d-043-extent-readers-and-evidence-navigation"></a>
## D-043: Cititorii Extent și orientarea în dovezi

Stare: VERIFIED în sfera ghidurilor, a reviziei vizuale și a publicației existente.
Responsabil: ghidul rapoartelor și modulul Reporting.
Prioritate 75 (impact 80 / expunere 75 / urgență 60).
Calitate inițială 84 (corectitudine 90 / verificare 85 / claritate 75).
Calitate livrată 97 (corectitudine 98 / verificare 97 / claritate 96).

Ghidul anterior începea cu formatele arhivei și nu avea o schemă pentru cititorii
Extent. Locația, numele configurat și corelarea cu XML-ul/sursa necesitau căutări
separate; comenzile de colectare și verificare erau expuse implicit.

- Ghidul rapoartelor începe cu o hartă LR deschisă și legendă colapsată: rulare, HTML/XML, păstrare și selecție explicită.
- Tabelele disting raportul obișnuit de cititorii UI Playwright/Selenium și explică pașii, rezultatul nativ, sursa și auditul.
- Valorile implicite și regulile numelui trimit la proprietarii live. Locațiile sunt relative la producător sau la ghid, fără dependență de calculatorul autorului.
- Formatele istorice și comenzile sunt colapsate; README-ul Reporting trimite la ghidul unic al cititorilor.

Opt vederi Chromium EN/RO la 1000 și 1440 păstrează identitatea sursei/HTML/DOM,
fără depășirea paginii/tabelelor sau etichete tăiate. Eticheta minimă este 16 px.
Revizia vizuală verifică ambele ghiduri de rapoarte la 1000. Verificarea structurii
acceptă copiile curate ale sursei și publicația existentă; toate cele 25 de
fișiere generate păstrate rămân identice.

Ghidul nu declară rapoartele istorice ca rulări pe HEAD. Extent rămâne implementarea
activă; XML-ul, limitele capturilor și resursele CDN păstrează semnificații distincte.
Nu se regenerează Atlas sau rapoarte, nu se adaugă E2E și nu se folosesc emulatoare.
Verificările Java existente se rulează pe commiturile finale; rezultatele lor
originale sunt păstrate în dosarul reviziei, separat de rezultatele produsului.

Prima selecție de 112 cazuri pe ediție a respins două unități de lectură dense.
Repararea separă responsabilitatea căilor de sfera publicației, iar citirea
dovezilor de limitele distribuirii. Eșecurile originale rămân alături de rularea
corectată; succesul randării nu a stabilit singur respectarea regulilor de proză.

Dovezi: ${ATF_WORK_ROOT}/reviews/extent-report-guide-20261129.
Notele privesc ghidul și verificarea sa, nu acoperirea sau acceptanța produsului.

La acest checkpoint, feedback-ul integrat păstra D-040–D-042 active. D-043
privește orientarea în rapoarte și sursa modificată; selecțiile locale și
amprentele revizuite își păstrează sfera. [Corecția ulterioară a perechii](Documentation_Edition_Parity.md)
păstrează separat calificarea completă nouă.


<a id="d-044"></a>
<a id="d-044-root-orientation-and-source-grounded-technologies"></a>
## D-044: orientare principală și tehnologii corelate cu sursa

Stare: VERIFIED.
Responsabil: README principal și guvernanța documentației.
Prioritate 77 (impact 80 / expunere 75 / urgență 70).
Calitate inițială 87 (corectitudine 94 / verificare 86 / claritate 79).

Modelul atf-j0 pune orientarea locală înaintea detaliilor. README-ul nostru
avea deja tehnologii verificate, dar tabelul preceda secțiunile și lipsea
„Pe scurt”. Adaptarea păstrează arhitectura reală cu șapte module.

- O singură hartă vizibilă explică responsabilitățile înaintea detaliilor.
- Zona tehnologică închisă separă execuția, raportarea și verificarea.
- Testele resping orientarea ascunsă, repetată, târzie sau în limba greșită.
- Proprietarii, declarațiile active și scope-urile păstrează verificările stricte.
- Fiecare control negativ trebuie reparat și reverificat cu indicii utile.

Acceptanță: verificarea completă a edițiilor cu pereche explicită, controale
negative și reparate, apoi inspecție Chromium locală la 1000 și 1440.
Nu se adaugă E2E, nu se regenerează Atlas și nu se folosesc emulatoare.
Guvernanța structurală nu certifică automat fiecare sens al descrierilor.

Dovezi: `${ATF_WORK_ROOT}/reviews/readme-orientation-20261129`.

Corecție verificată: cele două secțiuni urmează structura atf-j0, fără copierea
tehnologiilor sau arhitecturii sale. Prima selecție de 344 de cazuri în fiecare
ediție respinge aliasul englez lipsă din noua înregistrare tradusă. Acesta este
reparat fără slăbirea regulii; celelalte 343 de cazuri trec.
Controalele suplimentare pentru încadrarea în detalii și poziția titlului trec
prin invocarea directă a metodei existente, separată de rezultatele Maven.
Perechea finală comisă repetă verificarea înainte de sincronizare; rezultatul
original și limitele inspecției vizuale rămân în dosar.

Patru vederi Chromium, în ambele limbi la 1000 și 1440, păstrează identitatea
sursei și stările închisă/deschisă. Tabelele au șapte module și 13 tehnologii,
fără depășirea paginii sau a celulelor. Inspecția folosește o gazdă Markdown
locală, fără a pretinde echivalență exactă cu stilul GitHub.

Calitate livrată 97 (corectitudine 98 / verificare 98 / claritate 95).
Scorul evaluează această orientare și guvernanța ei, nu acceptanța produsului.

Integrarea publicării paralele păstrează proiecția comună a orientării, controalele
fixturii generale, mentenanța Node.js și clarificările istorice de feedback.
Perechea calificată inițial trece 344 de cazuri în fiecare ediție; noua pereche
integrată are dovezi proprii înainte de publicare. Nicio ramură nu este forțată.
