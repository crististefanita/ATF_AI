<a id="english-and-romanian-documentation-editions"></a>
# Edițiile documentației în engleză și română

Contractul următor este destinat mentenanților edițiilor. Cititorii proiectului
pot începe cu [prezentarea ATF_AI](../../README.md); reviziile și dovezile
aparțin [artefactelor](../quality/Review_Evidence.md).

<a id="ownership-and-scope"></a>
## Responsabilitate și domeniu

Ramura main deține frameworkul și documentația în engleză. Ramura main_RO
oferă o ediție română completă la aceleași căi din proiect. Aceasta include
toate documentele Markdown întreținute, nu doar README.md, și proiecția
esențială Living HTML. Rapoartele istorice generate își păstrează limba și sursa capturate.

| Conținut | main | main_RO |
|---|---|---|
| Proză, titluri, tabele și etichete de diagramă Markdown întreținute | Engleză | Traducere română completă, cu același sens și aceeași ierarhie |
| Căi, destinații ale legăturilor și ancore de intrare în engleză | Canonice | Păstrate; titlurile traduse adaugă aliasuri de ancore englezești |
| Cod executabil, comenzi, coordonate, identificatori și comentarii sursă | Exemple canonice în engleză | Exemple identice |
| Cod inline și date numerice în rândurile de tabel corespunzătoare | Literali și cantități canonice | Aceleași valori, ordine și asociere cu rândurile |
| Topologie Mermaid și directive de randare | Canonice | Aceleași noduri, muchii și geometrie; etichete explicative traduse |
| Living HTML | Proiecție legată de sursa engleză | Proiecție legată de sursa română, cu același CSS dedicat și aceleași rute responsabile |
| Runtime, teste, POM-uri, configurație, înregistrări de cunoaștere și utilitare | Canonice | Sursă identică |
| config/atf-native-test-matrix.json | Etichetele matricei în engleză | Etichete în română cu aceleași selecții native |
| docs/governance/readme-edition.properties | language=en | language=ro |
| docs/governance/translation-review.xml | Declarație comună de revizuire EN/RO | Declarație identică, cu ambele digesturi ale documentelor |

Numele istoric al fișierului de proprietăți rămâne compatibil; limba sa se
aplică întregii ediții întreținute a documentației. Politica acceptă exact
o cheie language cu valoarea en sau ro. Setările duplicate, cheile suplimentare,
secvențele escape malformate și limbile nesuportate eșuează în mod închis.

Cerința sursei/comentariilor în engleză se aplică în ambele ramuri. Traducerea
este o excepție pentru proza documentației și etichetele explicative ale diagramelor;
nu permite mesaje Java, comentarii de cod sau exemple executabile în română.

<a id="synchronization-and-review"></a>
## Sincronizare și revizuire

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Freeze["Reper englez"] -->|traduce| Translate["Traduceți perechile complete"]
    Translate -->|revizuiește| Review["Sens și randare"]
    Review -->|verifică| Check["Verificări pereche"]
    Check -->|păstrează dovezile| Audit["Auditul rapoartelor păstrate"]
    Audit -->|consemnează| Verdict["Verdict și amprenta fișei"]
    Audit -->|VERIFIED| Publish["Sincronizați ramurile"]
    Check -. divergență .-> Translate
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Săgețile continue arată ordinea livrării; săgeata întreruptă întoarce deriva observată la responsabil.
- Verificările urmează revizuirii textelor complete. Auditul recitește rapoartele și leagă verdictul favorabil de amprenta fișei.
- Publicarea urmează stării sursă validate și nu stabilește singură calitatea semantică.

</details>

1. Folosește copii separate main și main_RO sub rădăcina de lucru selectată
   de apelant. Păstrează schimbările concurente și referința arhivei locale.
2. Reconciliază codul/configurația și traduce complet fiecare document întreținut.
   Păstrează exemplele, datele, legăturile, structura tabelelor și topologia diagramelor.
3. Adaugă aliasuri explicite pentru titlurile englezești, astfel încât legăturile
   de intrare să rămână valide. Regenerează Living HTML din Markdown-ul românesc, inclusiv propriul digest al sursei.
4. Revizuiește fiecare pereche completă prin procesul de mai jos. Leagă declarația
   comună de ambele hash-uri normalizate ale documentelor după revizuire.
5. Validează instantanee temporare cu o pereche explicită. Înregistrează
   commiturile sursă, selecția, rezultatele reale și dovezile externe înaintea sincronizării.

<a id="paired-edition-qualification"></a>
<a id="qualify-both-editions"></a>
## Calificarea ambelor ediții

Folosește referințele locale actualizate sau indică două commituri pentru calificarea versiunii.
Runnerul fixează ambele commituri și bazele Git înainte de pregătirea reactoarelor.

<details>
<summary><strong>Rulează calificarea ambelor ediții</strong></summary>

```powershell
node tools/testing/run.mjs qualify-editions origin/main origin/main_RO
```

</details>

Fiecare ediție primește explicit cealaltă copie temporară pentru comparație. După pregătirea reactorului,
rulează o suită TestNG completă pentru fiecare commit. Runnerul cere toate clasele declarate și compară cazurile Surefire după clasă, nume și număr de invocări. Fiecare caz trebuie să treacă.

Directorul de calificare păstrează `qualification.json`, jurnalele Maven și XML-urile originale TestNG și Surefire.

Poți indica prin `ATF_WORK_ROOT` un director temporar extern. Pentru `--offline`, configurează un cache dedicat existent prin `ATF_MAVEN_REPO`.

Regulile comune verifică structura documentelor și citesc rapoartele native.
ATF_AI răspunde de pregătirea reactorului, selecția suitei și verdictul pentru pereche.

<a id="audit-downloaded-evidence"></a>
<a id="check-a-downloaded-audit"></a>

## Verificarea unui audit descărcat

Pe pagina rulării din [fluxul pentru ediții](https://github.com/crististefanita/ATF_AI/actions/workflows/atf-documentation-editions.yml), descarcă `atf-ai-editions-*` din **Artifacts**. Deschide `pair.txt` pentru cele două revizii și `audit.json` pentru rezultatul auditului.

| Rezultat | Ce faci |
|---|---|
| `VERIFIED` | Verifică din nou directorul extras care conține `qualification.json`. Compară cu auditul salvat folosind comanda de mai jos. |
| `REJECTED` | Citește diagnosticul și commiturile așteptate în `audit.json`. Urmează pașii de recuperare de mai jos. |
| Lipsește `audit.json` | Deschide `qualification.json` pentru ediție, rezultat și diagnostic. |

Dacă lipsește un fișier XML, recuperează fișierul indicat din arhiva originală a aceleiași calificări. Repetă auditul cu exact acele commituri. Pentru alte eșecuri, consultă jurnalul jobului și XML-urile originale.

Testul [`edition audit verifies the pinned pair and refuses changed or substituted original evidence`](../../tools/testing/run.test.mjs) verifică pachetul original și refuză un XML Surefire modificat cu diagnosticul `Unregistered or changed file`.

Pentru `INCOMPLETE`, consultă `prepare.log` sau `governance.log`. Arhiva păstrează XML-urile originale TestNG și Surefire disponibile din rulare, inclusiv un raport care nu poate fi citit. Dacă lipsește fișa de calificare, deschide pasul de calificare în jurnalul jobului.

<a id="read-edition-receipt"></a>
<a id="read-one-edition-entry"></a>

### Citirea intrării pentru o ediție

Pentru citirea directă din `qualification.json`, setează `$bundle` la directorul de calificare extras. Setează `$branch` la `main` pentru EN sau `main_RO` pentru RO.

~~~powershell
node tools/testing/run.mjs read-edition-receipt "$bundle" "$branch"
~~~

Comanda întoarce intrarea înregistrată pentru ramură și starea recipisei. Folosește auditul complet de mai jos pentru a verifica reviziile și fișierele originale.


<details>
<summary><strong>Verifică din nou calificarea și compară verdictul salvat</strong></summary>

Folosește commiturile exacte din `pair.txt`. Setează `$bundle` la directorul care conține `qualification.json` și `$audit` la fișierul `audit.json` descărcat când are starea `VERIFIED`.

~~~powershell
node tools/testing/run.mjs verify-editions "$bundle" "$enCommit" "$roCommit" "$audit"
~~~

Auditul verifică commiturile, edițiile pereche, amprentele fișierelor și cazurile Surefire. Omite al patrulea argument pentru a genera un verdict nou, legat de conținutul exact al fișierului `qualification.json`.

Pentru a proba un refuz controlat, selectează `reject_audit_fixture` în **Run workflow**. Actions modifică o copie a unui XML din ediția română. Diagnosticul refuzului se referă la acea copie. Arhiva descărcată conține pachetul de calificare original.

Pentru a proba un eșec înainte de audit, selectează `fail_qualification_fixture` în **Run workflow**. Calificarea folosește un cache Maven gol în mod offline. Rularea eșuată așteptată păstrează fișa incompletă și jurnalele de pregătire pentru ambele ediții.

</details>

<a id="paired-edition-preflight"></a>
<a id="check-an-enro-edit-early"></a>

## Verificarea rapidă a unei modificări EN/RO

Dintr-un reactor izolat, setează `ATF_DOCS_PEER_ROOT` la copia celeilalte ediții. Rulează cele două clase de guvernanță pentru amprentele revizuite, linkuri, diagrame, ancore și paritate structurală. Folosește [calificarea completă](#paired-edition-qualification) pentru perechea publicată.

<details>
<summary><strong>Rulează verificările țintite ale perechii</strong></summary>

~~~powershell
$peerRoot = (Resolve-Path -LiteralPath $env:ATF_DOCS_PEER_ROOT -ErrorAction Stop).Path
mvn -B -ntp -pl atf-governance -am "-Dtest=DocumentationEditionGovernanceTest,DocumentationRootGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.docs.peer.root=$peerRoot" test
~~~

</details>

<a id="existing-executable-checks"></a>
## Verificările executabile existente

Responsabilii expliciți ai testelor de documentație protejează legăturile,
structura, exemplele, valorile implicite, comenzile, ancorele, topologia și
datele tehnice ale fiecărui Markdown întreținut. README-ul rădăcină, edițiile
bilingve, principiile Living, structura Markdown, feedback-ul și publicarea sunt
clase TestNG separate, listate în suitele locale și agregate.
`DocumentationGovernanceTest` verifică responsabilii diagnosticelor și selecțiile
lor de reverificare. Perechea Living verifică suplimentar limba, ordinea
secțiunilor, digestul sursei și rândurile principiilor. Sursa din afara documentației trebuie să rămână identică între ediții.

Din rădăcina unui reactor temporar, selectează un instantaneu pereche existent:

<details>
<summary><strong>Verifică edițiile complete pereche ale documentației</strong></summary>

```powershell
$peerRoot = (Resolve-Path -LiteralPath $env:ATF_DOCS_PEER_ROOT -ErrorAction Stop).Path
mvn -B -ntp -pl atf-governance -am "-Dtest=DocumentationGovernanceTest,DocumentationRootGovernanceTest,DocumentationEditionGovernanceTest,LivingPrinciplesGovernanceTest,DocumentationStructureGovernanceTest,FeedbackGovernanceTest,DocumentationPublicationGovernanceTest,DocumentationReadabilityRulesTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.docs.peer.root=$peerRoot" test
```

</details>

ATF_DOCS_PEER_ROOT și atf.docs.peer.root sunt intrări de verificare, nu opțiuni
runtime. Pot indica orice locație existentă. Identitatea între ediții este
afirmată numai după reușita selecției explicite a perechii.

| Control | Observație suportată | Limită |
|---|---|---|
| DOC-EDITION-LANGUAGE | Un document declarat românesc cu proză semnificativă nu conține un marcaj românesc cunoscut | Un semnal de vocabular nu poate dovedi limba fiecărei fraze |
| DOC-EDITION-UNTRANSLATED | Un bloc englezesc vizibil și semnificativ rămâne neschimbat în traducerea pereche | Engleza reformulată sau sensul inversat necesită revizuire semantică |
| DOC-EDITION-PARITY / FACTS / ANCHOR | Structura, comenzile, literalii, datele numerice din tabele, topologia sau rutele derivă | Egalitatea tehnică nu stabilește fidelitatea prozei |
| DOC-TRANSLATION-REVIEW | Un document întreținut nu are o înregistrare completă de revizuire declarată | Declarația consemnează responsabilitatea revizorului, nu un verdict lingvistic automat |
| DOC-TRANSLATION-STALE | Hash-ul documentului local revizuit diferă față de conținutul normalizat curent | Orice document editat necesită reînnoirea revizuirii |

Delimitările echivalente de cod inline, reașezarea paragrafelor simple și LF/CRLF
rămân valide. Inspecția structurală a legăturilor cere momentan etichete pe un
singur rând și poziționare canonică în elementele de listă reașezate; este un
contract limitat al sursei, nu un parser Markdown complet.

Comparația blocurilor neschimbate exclude blocurile literale,
codul inline și URL-urile legăturilor; titlurile, elementele listelor și
rândurile tabelelor sunt unități de proză separate. Respinge unitățile identice
cu cel puțin 12 cuvinte alfabetice. Detectarea lingvistică locală folosește
același prag și vocabularul de marcaje cunoscute, cu limitele finite precizate mai sus.

<a id="comparison-calibration-and-proof"></a>
## Calibrarea comparației și dovezile

| Observație | Contract păstrat | Reparare |
|---|---|---|
| Etichete Mermaid traduse | ID-uri de nod, forme, muchii direcționate și directive de randare | Tradu textul explicativ din nodul pătrat sau de decizie acceptat |
| Ancoră explicită lângă un titlu | Numerotarea independentă a titlurilor și ținta explicită | Păstrează ținta și sufixele duplicatelor reale de titlu |
| Diferență structurală | Primul element diferit al contractului și valorile EN/RO | Aliniază secțiunea, detaliile colapsate sau ruta corespondentă |
| Alias lipsă | Țintele exacte lipsă din engleză | Adaugă fiecare alias la secțiunea tradusă corespondentă |

[Contractul GitHub pentru ancore explicite](https://docs.github.com/en/get-started/writing-on-github/getting-started-with-writing-and-formatting-on-github/basic-writing-and-formatting-syntax#custom-anchors)
separă aceste ținte de numerotarea automată a titlurilor. Fixture-urile acoperă
o țintă cu același nume, titluri repetate și coliziuni de sufix.

Normalizarea Mermaid modifică doar etichetele explicative; comenzile, valorile
literale și topologia rămân stricte. Fiecare mutație reală trebuie să eșueze,
iar restaurarea să treacă.

Calificarea păstrează ambele commit-uri înghețate, selecția, codul de ieșire și
XML-ul original. Confirmă că `atf.docs.peer.root` ajunge la JVM-ul nativ al testelor
și indică instantaneul pereche selectat.

O proprietate vizibilă doar în lansator, sau lipsa proprietății native, limitează
dovada la verificări locale. Păstrează rezultatele vechi în acea sferă; folosește
dovezi noi ale perechii pentru acceptanța completă.

<a id="whole-document-review"></a>
<a id="whole-document-review-1"></a>
## Revizuirea întregului document

Folosește recuperarea pentru context, apoi citește documentul canonic complet
și corespondentul său românesc complet. Fragmentele recuperate nu înlocuiesc
niciodată perechea completă. Recuperarea Atlas întreținută este lexicală
deterministă; nu oferă un serviciu de traducere sau garanție lingvistică semantică.

<details>
<summary><strong>Recuperează contextul politicii pentru revizuirea bilingvă a documentației</strong></summary>

```powershell
node tools/atlas/publication/atlas-report.mjs retrieve --query "English documentation governance evidence complete source review"
```

</details>

Păstrează acea dovadă în afara sursei, împreună cu contractul curent al ediției,
politica de cod/documentație și fișierele EN/RO selectate complete. Fișierele
sursă sunt dovada; înregistrarea recuperării explică cerințele consultate.

- Citește fiecare secțiune, paragraf, element de listă, rând de tabel, bloc pliabil
  și legendă. Verifică scopul, actorul, condițiile, negațiile, ordinea și limitele dovezilor.
- Păstrează exemplele literale și tokenurile tehnice de stare/ID. Traduce complet
  textul explicativ; un titlu românesc peste un corp englezesc este insuficient.
- Inspectează sursa/POM-ul real din spatele afirmațiilor factuale. Randează
  diagramele schimbate și Living HTML; structura automată nu certifică aspectul.
- Repară discrepanțele înainte de marcarea perechii ca revizuită. Leagă ambele
  valori SHA-256 normalizate în translation-review.xml și păstrează dovezile
  detaliate externe. Nu reîmprospăta hash-urile fișierelor necitite sau revizuite parțial.

Declarația comună enumeră fiecare Markdown întreținut și Living HTML.
Dimensiunile obligatorii sunt limba, sensul, condițiile, datele, legăturile,
diagramele și blocurile pliabile. Intrările lipsă, duplicate, străine, parțiale
sau învechite eșuează. Revizorul declarat rămâne responsabil pentru calitatea
semantică pe care verificările deterministe nu o pot stabili. O verificare
reușită a perechii are exact limitele declarate.
