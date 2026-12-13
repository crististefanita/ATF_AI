<a id="documentation-contracts"></a>
# Contracte de documentație

Alege o formă care pune în evidență decizia cititorului. Păstrează afirmațiile, comenzile și dovezile la responsabilii lor.

[Sinteza politicii](../Code_And_Documentation_Policy.md)

<a id="documentation-and-evidence"></a>
## Documentație și dovezi

| Document | Păstrează aici | Trimite către |
|---|---|---|
| Ghid responsabil | Contractul curent și verificarea lui | Sursă, POM sau resursă |
| Feedback | Lacună deschisă reproductibilă, responsabil și criteriu de închidere | [Registrul activ](../../feedback/README.md) |
| Dovezi | Observații originale, selecție și identitatea sursei | [Contractul artefactelor](../../../artifacts/README.md) |

Ghidurile de pachet explică responsabilitățile locale. README-ul principal și cele de modul orientează cititorul. Trimite fiecare fapt către responsabilul său canonic.

Fișierele README și șabloanele rămân sursă chiar în zona de artefacte. Numai directoarele declarate pentru rapoarte și rulări Atlas sunt date. Excluderile păstrează sursa și resursele proprii vizibile. Verificările CLI de mentenanță rulează separat de suita Java.

<a id="reader-orientation-and-diagrams"></a>
### Orientarea cititorului și diagrame

Începe fiecare ghid cu rezultatul, responsabilul și următoarea decizie a cititorului. Arată cum se verifică rezultatul și unde sunt explicațiile detaliate.

| Ce caută cititorul | Lasă la vedere | Trimite detaliile la |
|---|---|---|
| Înțelegerea framework-ului | Scopul, alcătuirea și execuția API/UI | [Arhitectură](../../architecture/Architecture.md) |
| Alegerea unui modul | O responsabilitate și o legătură per modul | Contractul public și exemplele din README-ul modulului |
| Revizuirea unei afirmații | Dovada observabilă și domeniul ei | [Strategia de testare](../../testing/Testing.md) |
| Accesul la cealaltă ediție | Aceeași ordine de lectură a proiectului | [Ghidul edițiilor](../Readme_Editions.md) |

- **Legături între ediții** — Păstrează numele ramurilor traduse și URL-urile în ghidul edițiilor, inclusiv legăturile din comentarii și exemple codificate.

- **DOC-ROOT-OVERVIEW-001** — După o introducere de 8–60 de cuvinte despre scop și responsabilitate, păstrează Pe scurt (At a glance în engleză) ca primul H2 vizibil. Păstrează ancora `at-a-glance` și un singur tabel vizibil cu două coloane, cu rolurile și legăturile celor șapte module Maven. Comentariile, exemplele și copiile pliate nu țin locul hărții.
- **DOC-TECHNOLOGY-001** — După hartă, în aceeași secțiune, păstrează un singur tabel tehnologic cu trei coloane, pliat implicit. Folosește titlul cu aldine „Tehnologii — execuție, raportare și verificare” sau echivalentul englezesc. Numește rolul real și responsabilul fiecărei tehnologii. Marchează raportarea opțională, mock-urile folosite în teste și suportul de compilare cu scopul `provided`.
- **Sursa catalogului** — Verifică declarațiile Maven directe și active. Versiunile exacte rămân la responsabilii buildului. Node.js verifică randarea documentației și rulează uneltele de mentenanță Atlas în afara execuției Java.
- **Continuarea README-ului principal** — Prezintă traseul vizibil al testului în [Cum rulează o verificare](../../../README.md#how-a-check-runs). Leagă verdictul și raportul de contractele lor într-un panou separat de referințe. Trimite dependențele complete la ghidul de arhitectură și exemplele compilabile la ghidurile adaptoarelor.

| Regulă | Ce păstrezi | Față de ce verifici |
|---|---|---|
| `DOC-PRESENT-001` | O întrebare per hartă. Numește rolurile reale și etichetează relațiile. | Sursa, POM-ul sau lanțul de apeluri |
| `DOC-PRESENT-002` | O legendă descriptivă, pliată, imediat după fiecare bloc Mermaid. | Săgețile și responsabilitățile din hartă |
| `DOC-PRESENT-003` | Cel puțin două puncte directe în legendă, cu câte 3–45 de cuvinte vizibile. | Sensul săgeților, responsabilitatea și limitele |
| `DOC-POLICY-FLOW` | Hărți de politică vizibile în secțiunile lor, cu un bloc separat și pliat de referințe. | Decizia și întoarcerea la responsabil sau limita reviziei portabile |
| `DOC-DIAGRAM-REFERENCES` | Un bloc pliat de referințe imediat după legendă, în fiecare secțiune declarată. | Legături către fiecare responsabil declarat, în corpul panoului |
| `DOC-GUIDE-LEGEND-BRIEF` | Folosește 2–4 puncte directe de 3–25 de cuvinte în legendele strategiei, arhitecturii și politicii. | Sensul săgeților, responsabilul și limita dovezii |
| `DOC-GUIDE-DISCLOSURE` | Păstrează secțiunile principale vizibile. Colapsează separat legendele și rețetele. | Ordinea implicită a lecturii |
| `DOC-GUIDE-RECIPE` | Colapsează rețetele shell din ghidurile de execuție și cele tematice. Lasă condițiile și dovada la vedere. | Maven, Node și pregătire PowerShell |
| `DOC-TABLE-001` | Celulele de proză normativă au maximum 140 de caractere vizibile și 22 de cuvinte. | Echilibrul coloanelor și împachetarea la 900 și 1440 px CSS |
| `DOC-TABLE-FIT` | Limitează fiecare șir vizibil neîntrerupt la 42 de caractere în tabelele întreținute. | Folosește etichete scurte și verifică randarea coloanelor |
| `DOC-REVIEW-001` | Exact un H1, fără salturi descendente între niveluri și cu limbaj la fiecare bloc de cod. | Ierarhia titlurilor și exemplele executabile |

- **Direcția fluxului** — Păstrează diagramele de flux și direcțiile explicite ale subgrafurilor compacte, în `LR`. Diagramele de secvență, stare și clase își păstrează direcția semantică. Un flux vertical propus cere o cerință revizuită, cu responsabil, motiv și criteriu de acceptanță.
- **Exemple din proiect** — Vezi [prezentarea proiectului](../../../README.md#at-a-glance) și [catalogul tehnologic](../../../README.md#technology-stack).
- **Context vizibil** — Spune înaintea diagramei ce explică și ce precondiții are. Scurtează etichetele sau separă întrebarea când figura cere mai mult loc.
- **Legende** — Indentează doar continuările. Listele imbricate, enumerările de termeni, paragrafele și punctele ascunse în comentarii sau blocuri de cod nu se numără. Păstrează și în versiunea Living HTML legendele pliate și cu puncte.
- **Blocuri de referințe** — `DiagramSupportRules` verifică perechea legendă–referințe. Păstrează blocurile alăturate și leagă sursele responsabile în afara exemplelor de cod.
- **Tabele** — Compară informații de același tip. Separă întrebările diferite și mută explicațiile lungi în proză sau în ghidul responsabil. Păstrează distincte Prioritatea și Calitatea. Tabelele de referință care chiar au nevoie de lățime pot derula local. Tabelele istorice de feedback își păstrează forma originală.
- **Marcaj** — Începe fiecare secțiune pliabilă cu un singur sumar descriptiv. Legendele și panourile de referințe ale diagramelor pot folosi text simplu sau `<strong>`. Respectă cerințele secțiunii. Folosește `text` pentru ieșiri literale. Păstrează sensul executabil pentru `java compile` și `properties defaults`. Comentariile și exemplele dintre delimitatori rămân date. Marcajele de lucru rămase în proză ori etichete sunt semnalate.
- **Randare și lectură** — La ambele lățimi, verifică tăieturile, împachetarea, proporțiile și poziția legendei. Compară săgețile cu sursa curentă în ambele limbi. Ghidurile scurte de pachet se pot baza pe liste sau tabele. Păstrează geometria unui flux corect dacă direcția explică relația.
- **Controale Living** — Verifică LD-02/LD-03/LD-04 față de responsabilitatea UIActions, așteptările specifice furnizorilor și limitele verdictului WaitUtils. Contraexemplele schimbă aceste roluri între ele. Confirmă condițiile, negațiile și numele responsabililor.

<details>
<summary><strong>Formularea normativă a regulii privind edițiile</strong></summary>

`DOC-ROOT-FOCUS-001: The root README routes project decisions to owner guides; keep translated branch names and URLs in the edition guide, including references in comments and encoded examples.`

</details>

Păstrează o pagină scurtă de intrare în politică, cu linkuri directe spre ghidurile de sursă, redactare și verificare. Menține ancorele publicate.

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

- **Căi portabile** — Căile și legăturile urmărite ale proiectului sunt relative la documentul
responsabil sau rădăcina reactorului. Locațiile externe folosesc o suprascriere
explicită furnizată de apelant sau un substituent declarat precum
`${ATF_WORK_ROOT}/runs/...`, conform [Dezvoltării](../../testing/execution/Development.md#working-roles).
Nu publica în sursă, configurație sau documentație un disc al stației de lucru,
o partajare de rețea, URI de fișier local sau o rădăcină fixă a unui cont numit.
Intrările dinamice ale directorului utilizatorului și intrările runtime explicite
pot fi rezolvate la căi absolute pe calculatorul apelantului; derivă valorile
din rădăcina reactorului curent sau o suprascriere numită înaintea transmiterii către procesele derivate.

- **Afirmații susținute de sursă** — Coordonatele, căile, comenzile, profilurile, valorile implicite și intrările
publice documentate trebuie să corespundă POM-ului, resurselor și surselor
descrise. Întreține proză în engleză și diagrame ale căror săgeți explică
responsabilități reale. Exemplele literale sunt exemple, nu dovadă că există un comportament.

- **Tipuri de exemple executabile** — Exemplele Maven executabile folosesc selecții care se rezolvă față de POM-ul/
reactorul real. Blocurile de configurare marcate explicit `properties defaults`
descriu valori implicite verificate ale sursei; exemplele de suprascriere nu
pretind valori implicite. Exemplele publice complete ale consumatorilor,
marcate `java compile` în README-urile adaptoarelor de browser, se compilează
față de API-ul public curent cu Java 11 și procesarea anotărilor dezactivată.
README-ul rădăcină trimite cititorul la exemplele furnizorilor; exemplele
obișnuite parțiale/literale nu sunt executate ca teste.

<a id="contracts-gaps-and-execution-evidence"></a>
### Contracte, lacune și dovezi de execuție

Folosește captura originală dacă susține afirmația în domeniul reviziei curente. Păstrează revizia sursei și selecția exactă a rulării.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Checkpoint["Revizie"] -->|fixează| Capture["Dovada rulării"]
    Capture -->|susține| Scope{"Același scop?"}
    Scope -->|da| Retain["Dovadă păstrată"]
    Scope -->|nu| Gap["Lacună activă"]
```

<details>
<summary><strong>Legendă — când se aplică dovada</strong></summary>

- Compară revizia sursei, selecția exactă și rezultatul original cu afirmația.
- O observație potrivită își păstrează domeniul. Un criteriu neîndeplinit rămâne în feedback-ul activ.

</details>

<details>
<summary><strong>Referințe — responsabilii dovezilor</strong></summary>

- [Dovezi de revizie](../../quality/Review_Evidence.md)
- [Strategia de testare](../../testing/Testing.md)
- [Ciclul feedback-ului](../../feedback/README.md#recording-and-closing-feedback)

</details>

| Decizie | Ce păstrezi la responsabil |
|---|---|
| Închizi feedback-ul | Reproducerea, responsabilul, rezultatul așteptat și dovada observabilă |
| Publici o regulă stabilă | Comportamentul reutilizabil în ghid, legat de înregistrarea închiderii |
| Păstrezi o rulare | Domeniul și revizia efective, inclusiv eșecurile care explică o limită ulterioară |
| Evaluezi calitatea | Criteriul, domeniul și sursa. Aplică separat prioritatea și calitatea, după [grilă](../../feedback/README.md). |

O mutare, o copiere reușită, o compilare sau o suită locală își demonstrează doar propriul domeniu. Acceptanța controlată a aplicației are nevoie de observația ei. Numărul de teste trecute nu stabilește singur acoperirea sau calitatea. Păstrează notele și dovezile datate în zona de evidențe.

<a id="reader-oriented-guides"></a>
## Ghiduri orientate către cititor

Cerința DOC-READ-001: păstrează vizibilă decizia cititorului înaintea detaliilor
de implementare sau execuție. Strategia canonică se află la docs/testing/Testing.md și TREBUIE să rămână
singurul responsabil al strategiei, fără duplicat la docs/Testing.md. Directorul testing
grupează strategia, rețetele și proiectarea testelor. Testing.md deține selecția
verificărilor și limitele dovezilor;
[ghidul de comenzi](../../testing/execution/Testing_Commands.md) legat deține rețetele reproductibile.

Cerința DOC-STRATEGY-001: Testing.md folosește diagrame compacte `flowchart LR`
pentru căile de execuție și secvența reviziei. Păstrează o întrebare per diagramă
și o legendă adiacentă care explică ramurile, sensul săgeților și responsabilitățile
omise. Cerința explicită pentru strategie nu schimbă diagramele aprobate ale altor
responsabili; o hartă arhitecturală grupată poate avea altă direcție semantică.

<a id="compare-the-three-test-paths"></a>
### Compară cele trei direcții de testare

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

<a id="readability-checks-and-their-limits"></a>
### Verificările de lizibilitate și limitele lor

Controlul de sursă măsoară blocurile logice de proză dincolo de împărțirea
fizică pe linii. Orientarea README-urilor și Testing.md permite cel mult
3 propoziții și 100 de cuvinte vizibile per paragraf. Referințele operaționale
detaliate folosesc limita de paragraf de 100 de cuvinte; toată proza inspectată
folosește limita de 45 de cuvinte per propoziție. Acestea sunt declanșatoare
ale revizuirii, nu note de lizibilitate sau dovezi că textul mai scurt este corect.

**DOC-PROSE-RUN** — Limitează la 180 de cuvinte secvențele de proză vizibilă. Liniile goale și ancorele invizibile nu întrerup o secvență. Fă următoarea decizie ușor de găsit printr-un subtitlu relevant, o listă, un tabel comparativ sau o diagramă etichetată. Pliază justificările secundare și păstrează la vedere precondițiile și limitele dovezii.

Listele, tabelele, codul literal și conținutul pliabil au roluri distincte
de lectură. Proza înregistrărilor istorice își păstrează forma de dovadă;
feedback/README rămâne ghid operațional. Datele sursei, legăturile, codul
și traducerea lor rămân supuse celorlalte controale. Revizuiește manual proza
din blocurile pliabile ca parte a revizuirii întregului document.

<a id="execution-recipes-and-retained-scope"></a>
### Rețetele de execuție și domeniul păstrat

Cerința DOC-RUN-001: blocurile shell Maven executabile din documentația
întreținută TREBUIE să fie în details echilibrat, fără niciun atribut open.
Numește în sumar selecția sau scopul real. Păstrează vizibile strategia și
limitele dovezilor; reverificările de diagnostic inline rămân direct lizibile.
Cazurile literale de text/cod nu sunt rețete shell executabile. Controlul
inspectează taguri reale în afara blocurilor/comentariilor și recunoaște
invocări Maven/wrapper, nu un cuvânt-cheie din proză.

Reconcilierea feedback-ului urmează [responsabilul ciclului de viață](../../feedback/README.md#recording-and-closing-feedback): un registru activ gol cere o declarație explicită,
iar domeniul închis, extern sau retras își păstrează limitele reale ale dovezii. Un exemplu delimitat nu poate declara lista goală.

<a id="inventory-and-reader-boundaries"></a>
### Limitele inventarului și ale cititorului

Inventarele sursei exclud directoarele generate înaintea inspectării descendenților. Aceeași politică păstrează numele de rezultate sub rădăcinile surselor/resurselor
deținute. Rezolvă rădăcina canonică o singură dată per scanare, păstrează limita sa și califică rădăcini relative, cu spații și Unicode. Observațiile directoarelor verifică
domeniul parcurgerii fără praguri temporale dependente de planificare.

Cititorul Atlas actual respectă [limita publicului](../../../atf-atlas/Report_Contract.md#reader-and-audit-responsibilities):
explicații business numerotate, cazuri și limite în HTML; datele tehnice de construire
în auditul adiacent. Controalele [cititorului](../../../tools/atlas/reader/atlas-reader.test.mjs)
completează verificările de sursă, fără a certifica automat sensul propozițiilor.

<a id="document-roles"></a>
## Rolurile documentelor

- Ghidurile explică numai scopul, arhitectura și contractele actuale ale ATF_AI.
- Feedback-ul păstrează probleme reproductibile, responsabili și criterii de închidere.
- Artefactele păstrează comparații, note și revizii încheiate cu identitatea originală.
- Regulile de întreținere a edițiilor sunt detalii pentru mentenanți; nu domină povestea proiectului.

DOC-ROLE-001 interzice comparațiile cu alte framework-uri în ghidurile curente și
reviziile încheiate în fișierele problemelor deschise. DOC-REVIEW-ARCHIVE verifică
manifestul și octeții arhivați; nu certifică afirmațiile istorice.

<a id="root-project-story"></a>
## Povestea proiectului în README-ul principal

Cerința DOC-ROOT-001: README-ul principal trebuie să lege scopul, rolurile modulelor,
execuția, configurația, verificarea și dovezile, cu acces direct și vizibil la
[feedback](../../feedback/README.md). Comenzile detaliate rămân colapsate;
[standardul documentației](practices/Documentation_Best_Practices.md) deține prezentarea.
