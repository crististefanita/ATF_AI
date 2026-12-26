<a id="shared-governance"></a>
# Guvernanță comună

Biblioteca fixată Governance Kit deține mecanismele portabile de inspecție. Acest reactor deține contractele modulelor, selecția TestNG, pragurile acceptate și dovezile originale. Adaptoarele subțiri păstrează diagnosticele native, iar o singură implementare primește corecțiile reutilizabile.

<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Responsabil |
|---|---|
| Analiză reutilizabilă | Governance Kit publicat și analizorul lexical Core neutru |
| Acceptanța proiectului | Verificări TestNG native și cazuri negative/cu remediere |
| Adevărul surselor | Inventar explicit, text imuabil și un lot AST pentru fiecare analiză |
| Autoritatea dovezilor | Producător original, copie înghețată și identități revizuite ale surselor |
| Amprentele dovezilor | Governance Kit măsoară octeții. ATF_AI alege documentele, arhivele și textul canonic. |

Controlul suitelor TestNG și inventarul metodelor revizuite folosesc `ReviewedTestMethods.project`. Biblioteca rezolvă identitatea adnotărilor din sursă și din vocabularul declarat.
ATF_AI selectează clasele concrete de nivel superior, păstrează excepțiile manuale revizuite și impune valori literale pentru opțiunile testelor menținute.

Responsabilitatea se verifică prin aceeași proiecție, pe un singur lot de surse admise. ATF_AI păstrează regulile locale pentru amplasare, clasele de suport, fixture-ul de metadate, tipurile aplicației și validări.

Controlul fixture-ului folosește aceeași proiecție a adnotărilor. ATF_AI cere `alwaysRun` literal și verifică închiderea fixture-ului în metoda de teardown adnotată.

[Descriptorul instrumentelor](../../../config/atf-documentation-tools.json) fixează ZIP-ul, manifestul și loaderul publicate prin SHA-256. TestNG verifică referințele între proiecte și matricea de teste. [Acceptanța fațadelor](#producer-proof-and-consumer-acceptance) acoperă fiecare punct de intrare, inclusiv inventarul comun al dovezilor.

- ATF_AI alege comanda nativă și termenul ei.
- API-ul `OwnedProcesses` oprește lansatorul și descendenții observați la expirare.
- Testul verifică ieșirea copilului real și păstrarea numelui comenzii și a stdout-ului în diagnostic.

<a id="from-source-to-an-owned-finding"></a>
<a id="source-to-owned-finding"></a>
## De la sursă la o constatare cu responsabil

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Inputs["Surse declarate"] -->|capturează| Facts["Fapte comune din surse"]
    Facts -->|susțin| Policy["Politica locală"]
    Policy -->|explică| Findings["Constatare și remediere"]
```

<details>
<summary><strong>Legendă: mecanisme și decizii ale proiectului</strong></summary>

- Faptele din surse descriu sintaxa fără rezolvarea dependențelor aplicației.
- Politica locală alege modulele, sistemele de testare și responsabilii acceptați.
- Constatările păstrează o condiție observată și o cale concretă de remediere.

</details>

<details>
<summary><strong>Referințe: implementare și contracte păstrate</strong></summary>

- [Granița modulului](../../../atf-governance/README.md#module-boundary) deține punctul de intrare pentru verificare.
- [Regulile arhitecturii](../../../atf-governance/src/main/java/com/atf/governance/FrameworkArchitectureRules.java) păstrează deciziile proiectului.
- [Suita nativă de guvernanță](../../../atf-governance/src/test/resources/suites/framework-governance.xml) păstrează responsabilitatea executabilă.

</details>

<a id="reuse-and-local-responsibility"></a>
## Reutilizare și responsabilitate locală

| Mecanism | Implementare comună | Responsabilitate locală |
|---|---|---|
| Sintaxă Java | Un lot AST admis; domenii și fapte despre declarații | Importuri TestNG, mascarea numelor, activare și identități ale metodelor |
| Disciplina surselor | Proiecții lexicale cu Unicode; importuri duplicate și spații de nume | Responsabili SDK, familii de pachete și politica limbii engleze |
| Modele de compilare | XML securizat și fapte Maven literale | Graful celor șapte module și domeniile dependențelor |
| Inventarul testelor | Admiterea canonică a fișierelor Java și SHA-256 publicat | Șapte rădăcini TestNG, identitatea metodelor și baza revizuită |
| Rapoarte native | Schemele analizoarelor, contoarele și identificarea sursei | Inventarul înghețat, clasele compilate așteptate și identitățile exacte ale testelor |
| Modificarea testelor | Admitere Git și recipise native legate de sursă | [Căi exacte și controale TestNG](../ATF_Test_Changes_Baseline.md) |
| Markdown | Ancore, fragmente de cod, lizibilitatea tabelelor, secțiuni colapsabile și proiecții ale edițiilor | Tabele întreținute, limite de text, contracte bilingve și relații între module |
| Feedback | Liniile vizibile ale politicii și celulele Markdown | Prioritate și calitate distincte, ciclul de viață și starea goală explicită |
| Coeziunea directoarelor | Numărarea elementelor grupurilor declarate | Opt intrări în grupurile de documente și opt fișiere în directoarele de verificare |
| Dovezi | Hash-uri calculate incremental și căi obligatorii canonice | Copie înghețată, politică fără legături, scopul producătorului și recipise originale |

FrameworkArchitectureRules, TestMethodInventoryRules și adaptorul de revizie consumă fapte comune.
JavaSourceScanner păstrează contractul apelanților.

Markdown folosește direct API-urile comune. QualityAudit deține invocarea și păstrează rezultatele originale ale analizoarelor.

MarkdownDocumentationRules și GovernanceFiles dețin orchestrarea locală și perimetrul surselor.
Același adaptor păstrează codul local și poziția pentru o legătură lipsă din Markdown sau HTML.
Proiecția Living HTML deține modelul semantic cu douăsprezece principii și șase coloane.

[Tabelul responsabilităților auditului](../../quality/Static_Analysis.md) urmărește un raport nativ de la invocarea Maven până la verdictul proiectului. Biblioteca identifică fișierele sursă și compară declarațiile. Proiectul alege inventarul modulelor, adnotarea TestNG și metodele obligatorii.

[Runnerul Node](../../../tools/testing/run.mjs) admite un jurnal TAP liniar când rezultatele individuale corespund planului și celor șase contoare. Rezultatele lipsă sau contoarele duplicate lasă rularea incompletă. [Cititorul comun](../../../tools/evidence/native-test-reports.mjs) furnizează dovezile, iar proiectul stabilește verdictul procesului.

Totalurile Surefire trebuie să corespundă rezultatelor fiecărei invocări păstrate. Două rânduri de date cu același nume de metodă TestNG reprezintă două execuții.

<a id="route-findings-to-their-owner"></a>
## Trimite constatările către responsabili

| Observație | Responsabil | Dovezi de închidere |
|---|---|---|
| Defect reproductibil într-o regulă portabilă, cititor de raport sau admiterea dovezilor | Producătorul Governance Kit | Caz la producător, versiune publicată și regresie în proiectul consumator |
| Prag, selecție TestNG sau cerință Extent specifică proiectului | Guvernanța ATF_AI | Politică locală și controale native negative/cu remediere |
| Defect confirmat în surse sau teste | Modulul responsabil din ATF_AI | Remediere punctuală și rezultat nativ nou |

Folosește [feedback-ul producătorului](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Governance_Library_Feedback.md) pentru mecanisme comune. Include versiunea publicată, cel mai mic caz reproductibil, rezultatul așteptat și reverificarea în proiectul consumator.

<a id="java-targets-and-portability"></a>
## Ținte Java și portabilitate

Modulele aplicației continuă să țintească Java 11. Numai atf-governance țintește Java 21 pentru a consuma biblioteca comună și API-urile sintactice JDK. Rularea guvernanței necesită așadar un JDK Java 21 complet; niciun adaptor de producție nu moștenește dependența de guvernanță.

- Căile se rezolvă de la rădăcina proiectului selectat.
- Contextul capturează o singură dată fișierele admise. O sarcină de compilare analizează întregul lot, iar contextul se închide la sfârșitul invocării.
- Măsurătorile descriu durata și numărul sarcinilor pentru inventarul verificat. Fiecare proiect își păstrează verificările semantice.

<a id="qualification-boundary"></a>
## Limita calificării

Producătorul deține instantaneele parserului, proiecțiile lexicale și formele de referință Markdown. Fixture-urile locale verifică publicația încărcată, profilul TestNG, rutele surselor,
dirijarea diagnosticelor și integritatea dovezilor native.

Responsabilitatea modulelor și inventarul revizuit al metodelor rămân oracole locale. Retrage un fixture local doar când producătorul acoperă același comportament, iar verificarea de acceptanță ATF_AI exercită integrarea activă.

Acceptarea sintaxei nu dovedește rezolvarea tipurilor, comportamentul la execuție, corectitudinea de business sau calitatea vizuală. Exemplele documentației păstrează verificarea reală de compilare Java 11; analiza sintactică nu înlocuiește acea autoritate.

[Calificarea perechii](../Readme_Editions.md#paired-edition-qualification) reutilizează cititorul de rapoarte native. Reactorul TestNG, edițiile selectate și verdictul publicării aparțin proiectului.

<a id="loaded-publication-boundary"></a>
## Limita publicării încărcate

CLI-ul de audit verifică clasele încărcate pentru analizoare, teste native, rapoarte XML și citire XML față de perechile binare fixate în copia înghețată, înaintea lansării Maven. O arhivă substituită în cache eșuează la admitere; restaurarea publicării exacte remediază problema. Etichetele seturilor de surse sunt date explicite ale profilului de audit, astfel încât amplasările arbitrare nu moștenesc presupuneri despre directoarele aplicației.

<a id="producer-proof-and-consumer-acceptance"></a>
## Dovada producătorului și acceptanța consumatorului

| Contract | Responsabilul verificării |
|---|---|
| Proiecția spațiilor de nume Java și alinierea regiunilor lexicale | Suita lexicală calificată a producătorului și testele Core c6 fixate |
| Referințe complete, abreviate, implicite și pentru imagini; exemple literale | Suita calificată a producătorului pentru legături Markdown |
| Cod scris în engleză, excepții de date aprobate și legături locale întreținute | Acceptanța locală a codului și documentației |

- **Fațada Node.** [Puntea](../../../tools/governance/common-tools.mjs) verifică legăturile exportate efectiv. [Testul copierii și remedierii](../../../tools/governance/common-tools.test.mjs#L43) refuză funcția copiată cu `GOV-TOOLS-DELEGATION` și acceptă restaurarea legăturii originale.
- **Proveniența Java.** [Testul publicației încărcate](../../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L21) leagă sursele și rapoartele calificate ale producătorului de publicația încărcată. [Testul substituției în cache](../../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L105) refuză JAR-ul schimbat cu `QUALITY-RUNNER-DRIFT` și acceptă restaurarea.
- **Politica locală.** [Suita TestNG nativă](../../../atf-governance/src/test/resources/suites/framework-governance.xml) selectează verificările proiectului. Testele locale de documentație păstrează traseele invalide și corectate către responsabili.
