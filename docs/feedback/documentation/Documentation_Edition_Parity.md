<a id="documentation-edition-parity-and-repair-criteria"></a>
# Paritatea edițiilor documentației și criterii de remediere

Acest backlog separă deriva reproductibilă a traducerii de calibrarea comparatorului.
Responsabilitatea aparține guvernanței documentației; comportamentul de execuție,
fluxurile de produs și funcțiile de randare verificate își păstrează sfera existentă.

Pereche capturată: engleză `bc61f45895179229971aa4d55c2e7088688a92e6` și română
`0a0766611c6526dc96dbed77373365dbf4fce2eb`. Selecția explicită pentru pereche și lizibilitate
a rulat 34 de cazuri: 33 au trecut și unul a eșuat cu 15 constatări grupate. Componenta
de randare a trecut 49 de cazuri. O constatare grupată poate include mai multe ancore
lipsă; niciunul dintre aceste numere nu demonstrează câte defecte de implementare rămân.

Dovezi externe: `${ATF_WORK_ROOT}/readme_parity_refine_20261129`, în special
`tests-ai-current.log`, `ai-current-parity-diagnostic.txt`, `reference-current.json`
și `final-audit.json`. Rezultatele anterioare ale reactorului implicit aparțin perechii
anterioare; acea rulare s-a oprit la guvernanță înainte de executarea modulului de teste ale aplicației.

<a id="d-040"></a>
<a id="d-040-reconcile-the-actual-edition-differences"></a>
## D-040: Alinierea diferențelor reale dintre ediții

Stare: VERIFIED. Responsabili: ownerii documentelor afectate și
[politica edițiilor](../../governance/Readme_Editions.md).
Prioritate 87 (impact 90 / expunere 88 / urgență 80).
Calitate inițială 78 (corectitudine 80 / verificare 76 / claritate 78).

Diferențele observate rămân independente de semnalele suspectate privind coliziunile
ancorelor. Compară fișierele complete; diagnosticul afișează numai prima nepotrivire
structurală, nu o listă exhaustivă de remedieri.

| Responsabil | Lacună observată | Remediere necesară |
|---|---|---|
| [Core](../../../atf-core/README.md) și [Reporting](../../../atf-reporting/README.md) | Structura titlurilor, tabelelor sau secțiunilor colapsabile diferă între ediții | Aliniază aceleași informații, ierarhia, granița secțiunii colapsabile și legăturile către responsabili cu sursa engleză |
| [Testare](../../Testing.md) | Paragraful românesc despre baza locală omite ruta suitei de guvernanță păstrată în engleză | Păstrează ambele legături către suitele implicite și limitele lor distincte de verificare |
| [Living HTML](../../Living_Architecture_UI_API_doc_v1_0.html) | Ruta engleză finală selectează `../atf-governance/README.md`; cea românească selectează `../atf-tests/README.md` | Restabilește aceeași rută către responsabilul intenționat; CSS-ul încorporat este deja identic |
| [Istoricul reviziei traducerii](Documentation_And_Translation_Review.md), [istoricul modulelor](../Module_Architecture.md) și [politica](../../governance/Code_And_Documentation_Policy.md) | Lipsesc din română aliasurile titlurilor engleze curente | Păstrează ancorele engleze pentru legăturile de intrare alături de titlurile traduse, fără rescrierea rezultatelor istorice |

Acceptanță:

- Revizuiește condițiile, negațiile, literalii tehnici, comenzile și rutele către
  responsabili, precum și dispunerea. Egalitatea hash-urilor nu demonstrează singură fidelitatea traducerii.
- Păstrează inventarul neschimbat al execuției/surselor și identitățile dovezilor istorice.
- Exercită eliminarea unei legături reale către responsabil, schimbarea graniței
  unei secțiuni colapsabile și eliminarea unui alias de compatibilitate, apoi restabilește fiecare caz și observă dispariția constatării sale.
- Închide punctul după eliminarea independentă a diferențelor documentare reale.
  D-041 deține semnalele de normalizare; D-042 deține calificarea completă a perechii.

Calitate livrată 97 (corectitudine 98 / verificare 97 / claritate 96).

Corecție verificată: explicațiile despre observații din Core și despre dovezi din
Reporting preced acum detaliile pachetelor private în ambele ediții. Aliasurile
verificării/responsabilității selectează secțiunea corespondentă în afara detaliilor
închise. Eticheta legăturii de guvernanță din Testing rămâne pe o singură linie;
ambele rute ale suitelor implicite sunt vizibile. Living HTML selectează acum
responsabilul guvernanței indicat deja de Markdown. Treisprezece aliasuri engleze
reale identifică secțiunile traduse corespondente din istoric/politică; nu s-a
adăugat un sufix artificial pentru module-boundary.

Lipsa rutelor către responsabili, detaliile schimbate și eliminarea aliasurilor
reale sunt respinse, iar restaurările trec. Randarea nouă legată de sursă acoperă
28 de vederi de module și patru Living; stilurile dedicate esențiale rămân neschimbate.

<a id="d-041"></a>
<a id="d-041-calibrate-mermaid-and-anchor-comparison"></a>
## D-041: Calibrarea comparației Mermaid și a ancorelor

Stare: VERIFIED. Responsabil:
[MarkdownDocumentationRules](../../../atf-governance/src/main/java/com/atf/governance/documentation/MarkdownDocumentationRules.java),
în special `readmeContract` și `anchors`, împreună cu
[controalele edițiilor](../../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationEditionGovernanceTest.java) și
[controalele parității de la rădăcină](../../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java).
Prioritate 86 (impact 88 / expunere 85 / urgență 80).
Calitate inițială 80 (corectitudine 78 / verificare 82 / claritate 82).

Două semnale distincte necesită controale punctuale:

| Semnal | Reproducere | Oracol corect |
|---|---|---|
| Etichete de decizie traduse | Diagrama de sondare API păstrează nodurile `Match` și `Budget` și muchiile, dar textul tradus din acoladele deciziilor Mermaid rămâne literal în contractul comparat | Acceptă etichetele explicative traduse, păstrând identitatea nodului, forma și muchiile orientate |
| Coliziune între ancora explicită și titlu | Șapte constatări de modul cer `module-boundary-1`, deși ambele ediții păstrează `module-boundary`; ancora engleză explicită și titlul identic intră în aceeași numărare a sufixelor | Stabilește ID-urile reale cu rendererul Markdown țintă înainte de schimbarea tratării coliziunilor; păstrează ancorele titlurilor cu adevărat duplicate |

Abordare și controale:

- Păstrează mai întâi cele mai mici fixture-uri pozitive pentru noduri de decizie
  traduse și o ancoră explicită asociată unui titlu tradus. Leagă așteptarea pentru ancoră
  de ID-urile randate observate; diagnosticul sufixului este o inferență din sursă.
- Păstrează cazuri negative pentru muchii eliminate sau redirecționate, schimbarea
  formei/identității nodului, aliasuri reale lipsă și titluri cu adevărat duplicate. Repară fiecare fixture și verifică din nou acceptarea.
- Normalizează textul explicativ în proiecția existentă a contractului. Păstrează
  stricte regiunile de parsare și faptele tehnice; nu șterge blocuri Mermaid întregi și
  nu excepta toate constatările despre ancore.
- Nu adăuga în masă aliasuri cu sufixe speculative în documentele românești doar
  pentru a elimina diagnosticul. Constatarea politicii combină un alias real lipsă cu
  un semnal de coliziune și trebuie descompusă.
- Crește claritatea OOP numai în jurul acestei granițe demonstrate: o proiecție
  pură și mică a contractului sau a ancorelor poate separa comparația textului de accesul la fișiere/revizie.
  Evită un scanner paralel, dependențe noi sau împărțirea clasei numai după dimensiune.

Închide după trecerea fixture-urilor pozitive/negative și a reparărilor lor, apoi
repetă verificarea perechii reale. Diferențele D-040 rămase trebuie să rămână vizibile.

Calitate livrată 98 (corectitudine 99 / verificare 99 / claritate 95).

Corecție verificată: țintele explicite nu mai consumă numărătoarea automată a
titlurilor. Permalink-ul real al Core din GitHub și contractul său documentat
calibrează fixture-ul; titlurile repetate și coliziunile reale de sufix păstrează
obligația țintelor lor reale. Răspunsul brut al API-ului Markdown este păstrat cu
limita lipsei ID-urilor de titlu și nu este folosit drept acel oracol.

Etichetele explicative pătrate/de decizie se pot traduce, păstrând stricte ID-urile,
formele, muchiile direcționate, directivele de dispunere, comenzile și literalii.
Schimbarea unui dreptunghi în cilindru este respinsă. Constatările structurale
indică primul element EN/RO al contractului; constatările de ancoră listează exact
aliasurile lipsă și oferă indicii de reparare cu responsabil. Cele 16 invocări
focalizate originale eșuează pe regulile vechi; selecția corectată trece 16, iar
selecția întărită de 18 cazuri include controale pentru ruta responsabilului și
cilindru. Fiecare mutație este restaurată și verificată din nou.

<a id="d-042"></a>
<a id="d-042-keep-qualification-and-feedback-evidence-current"></a>
## D-042: Menținerea la zi a calificării și a dovezilor din feedback

Stare: VERIFIED. Responsabili: [checkpoint-urile de dezvoltare](../../Development.md),
[registrul activ](../README.md#active-todos) și
[contractul reviziei traducerii](../../governance/Readme_Editions.md).
Prioritate 83 (impact 86 / expunere 82 / urgență 75).
Calitate inițială 76 (corectitudine 78 / verificare 70 / claritate 78).

Registrul capturat declara că nu mai există lucru activ, deși gate-ul cu perechea
explicită eșua. Un digest curent al reviziei textului și controalele de randare trecute nu
înlocuiesc calificarea completă a edițiilor. Starea goală înseamnă că nu este înregistrat
niciun punct acceptat; nu reprezintă un verdict de absență a defectelor.

- Menține vizibile D-040 și D-041 până când criteriile proprii trec. Calibrează scannerul
  înainte de a interpreta numărul grupat drept inventar al defectelor documentare.
- Folosește gate-ul existent cu pereche explicită înainte de a declara acceptanța între ediții.
  Leagă în dovezile externe commit-urile sursă, intrarea perechii, selecția reală, codul de ieșire și rezultatele native;
  păstrează distincte revizia semantică și acceptanța automată.
- Inspectează comanda originală și intrările perechii pentru afirmațiile istorice de paritate.
  Păstrează rezultatele lor reale. Dacă selecția nu avea perechea explicită, restrânge
  calificarea în loc să o reetichetezi drept o nouă rulare eșuată sau trecută.
- Păstrează sfera verificată D-039 pentru identitatea capturilor. Această constatare nici nu invalidează
  acele controale de componentă, nici nu autorizează declararea acceptanței perechii curente.
- Menține scurt indexul activ și trimite detaliile istorice la responsabilul lor existent.
  După închidere, promovează regulile reutilizabile în politică și elimină rândurile active;
  păstrează extern dovezile eșecurilor originale, fără duplicarea jurnalelor sau notelor.

Închide după ce ambele ediții trec selecția completă documentată pentru pereche și
metadatele reviziei sunt actuale. Eșecurile ignorate, regulile slăbite sau rezultatele
retroactive inventate nu permit închiderea.

Calitate livrată 97 (corectitudine 98 / verificare 98 / claritate 95).

Corecție verificată: selecția completă documentată pentru pereche, împreună cu
verificările arhitecturii și scanerului de surse, trece 343 de cazuri în fiecare
direcție pe commit-uri candidate înghețate. XML-ul nativ original conține intrarea
reală a perechii pentru ambele ediții. Controalele de formă întărite trec 18 cazuri;
perechea finală comisă este verificată din nou cu proiecția mai strictă și cu
metadatele actuale ale reviziei.

Auditul istoric păstrează selecțiile anterioare de 340/112 cazuri în sfera locală
când perechea nu ajungea în XML-ul nativ. Eșecurile explicite anterioare, controalele
Node și randarea își păstrează rezultatele și sferele originale. Niciun octet sau
verdict vechi nu este rescris. Calibrarea reutilizabilă și dovada intrării native
aparțin [contractului edițiilor](../../governance/Readme_Editions.md#comparison-calibration-and-proof).

<a id="reproduce-and-close"></a>
## Reproducere și închidere

Dintr-un reactor izolat, furnizează cealaltă ediție prin
`ATF_DOCS_PEER_ROOT` și reproduce eșecul curent:

<details>
<summary>Reproduce verificarea existentă a documentației cu ediția pereche explicită</summary>

```powershell
$peerRoot = (Resolve-Path -LiteralPath $env:ATF_DOCS_PEER_ROOT -ErrorAction Stop).Path
mvn -B -ntp -pl atf-governance -am '-Dtest=DocumentationRootGovernanceTest#maintainedDocumentationRespectsLinksDiagramsAndTheLanguagePolicy' '-Dsurefire.failIfNoSpecifiedTests=false' "-Datf.docs.peer.root=$peerRoot" test
```

</details>

Repară D-041 și D-040 la responsabilii lor, apoi rulează selecția completă
[pentru documentația în pereche](../../governance/Readme_Editions.md#existing-executable-checks)
în ambele direcții. Păstrează controalele existente ale componentei de randare și revizuiește
dispunerile vizibile schimbate cu procedura curentă de randare legată de sursă. Abia
apoi închide D-042. Acest backlog cere întreținerea contractelor existente, fără
un flux nou de produs sau o funcție nouă de execuție.

Dovezi curente: `${ATF_WORK_ROOT}/reviews/edition-parity-20261129`.
Cele trei criterii sunt verificate în sferele declarate. Commit-urile finale,
proprietatea nativă a perechii, selecțiile și rezultatele originale sunt păstrate
în dosar; egalitatea tehnică nu certifică automat fiecare nuanță a traducerii.
Nu se adaugă E2E, nu se regenerează Atlas și nu se folosesc emulatoare.
