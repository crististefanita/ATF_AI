<a id="source-and-test-contracts"></a>
# Contracte pentru sursă și teste

Folosește ghidul ca să decizi ce verifici când schimbi un test, un fișier sursă sau un modul. Fiecare rută indică dovada și responsabilul. Consultă [sinteza politicii](../Code_And_Documentation_Policy.md) pentru fluxul complet de revizie.

| Schimbare | Primul control | Dovadă de păstrat |
|---|---|---|
| Comportament sau aserțiune | [Oracol și curățare](#oracle-and-cleanup) | Observație, așteptare independentă și eșec relevant |
| Selecția sau identitatea testului | [TestNG și inventar](#testng-and-inventory) | Suită, inventar AST și rezultat nativ |
| Sursă Java sau dependență | [Contracte executabile](#executable-code-contracts) | Sursa responsabilă și rezultatul compilatorului |
| Modul sau pachet | [Responsabilitatea verificării](#verification-source-ownership) | Proprietarul clasei, suita și consumatorii compilați |

<a id="existing-test-quality"></a>
## Calitatea testelor existente

**GOV-DIAG-001** cere dovada observată, sensul eșecului, indiciul de reparare, responsabilul canonic și reverificarea întreținută. Separă cauzele sugerate de observații. Potrivește exact regula emisă și detaliul cerut în cazurile negative. Lasă constatările necunoscute neclasificate. Consultă [diagnosticele eșecurilor](Failure_Diagnostics.md).

<a id="oracle-and-cleanup"></a>
### Oracol și curățare

- **Oracol** · Numește comportamentul, observația, așteptarea independentă și rezultatul greșit plauzibil.
- **Așteptări externe** · Limitează așteptările de proces, rețea și browser. Include operația eșuată în diagnosticul expirării.
- **Polling** · Verifică pauzele cerute și numărul observațiilor. Bugetul epuizat oprește pauzele. Verifică separat anularea callback-urilor.
- **Concurență** · Folosește un punct de întâlnire cu limită. Înregistrează ordinea identităților și erorile. Păstrează dovada de timeout și curățarea.
- **Curățare** · Restaurează proprietățile, starea motorului și listener-ele după eșec. Propagă excepțiile neașteptate.

Folosește observații reale. Șirurile copiate, numărarea cuvintelor de aserțiune, apelurile duplicate și latența planificatorului gazdei pot produce oracole înșelătoare.

<a id="testng-and-inventory"></a>
### TestNG și inventar

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Suite["Suită XML"] -->|selectează| Method["Metodă TestNG"]
    Method -->|apare în| Inventory["Inventar AST"]
    Method -->|produce| Native["XML Surefire"]
```

<details>
<summary><strong>Legendă — identitate declarată și rezultat nativ</strong></summary>

- Suita XML selectează execuția. Inventarul AST păstrează tipul declarant, metoda și tipurile parametrilor.
- Surefire înregistrează invocările. Evaluează comportamentul cu aserțiunile reale și rezultatul nativ.

</details>

| Decizie | Contract |
|---|---|
| Păstrezi testul activ | Omite `enabled` sau folosește literalul `true`. |
| Stabilești repetările | Omite `invocationCount` sau folosește un literal întreg pozitiv. |
| Schimbi selecția | Păstrează regresiile semnificative accesibile în suitele întreținute. |
| Schimbi o semnătură | Actualizează inventarul ordonat și amprenta SHA-256 cu testul responsabil. |

Parantezele sunt permise pentru ambele forme literale. `SUITE-INVOCATIONS` respinge zero, valorile negative și expresiile indirecte precum constantele numite.

Marchează explicit testele opționale de aplicație, fixture-urile imbricate sau manuale revizuite și probele de mediu. Înainte de actualizarea sigiliului, revizuiește semnătura schimbată și dovada câștigată sau pierdută.

[Inventarul metodelor](../../../atf-governance/src/test/resources/governance/test-method-inventory.txt) și `TestMethodInventoryRules` protejează identitățile din sursă. `TEST-METHOD-REMOVED` indică o declarație lipsă. `TEST-METHOD-UNREGISTERED` indică o declarație absentă din inventar. Ambele trimit la testul de guvernanță.

Sigiliul folosește UTF-8 cu CRLF normalizat la LF. Păstrează amprenta când Git convertește fișierele la checkout. Revizuiește metadatele, spațiile și conținutul cu responsabilul sursei. Tratează controlul ca dovadă de sursă. Folosește rezultatele native pentru execuție și fluxul controlat al aplicației pentru acceptanță.

<a id="executable-code-contracts"></a>
## Contracte de cod executabile

<a id="explicit-imports-and-visible-dependencies"></a>
### Importuri explicite și dependențe vizibile

- Numește explicit tipurile Java și membrii statici. Controlul de arhitectură respinge wildcard-urile normale și statice din declarații. Tratează comentariile și șirurile de exemplu ca date.
- Păstrează referințele din același pachet locale. Elimină importurile redundante când editezi fișierul afectat. Verifică atribuirea și echivalența arborilor de implementare la schimbări de importuri.
- Păstrează logica de afaceri la responsabilul ei. Limitele modulelor și SDK-urilor se aplică și testelor și randării.

<a id="english-source-and-comments"></a>
### Sursă și comentarii în engleză

| Revizie | Contract |
|---|---|
| Sursă proprie | Scrie codul, comentariile și diagnosticele în engleză conform [politicii sursei](../Code_And_Documentation_Policy.md#english-source-and-comments). |
| Documentație | Engleza este canonică pe `main`. [Contractul edițiilor](../Readme_Editions.md) traduce proza și etichetele diagramelor pe `main_RO`. |
| Date externe | Păstrează conținuturile, numele proprii și fixture-urile de localizare sau testare negativă în forma originală. |

Scanarea inspectează separat codul, comentariile și literalii după traducerea Unicode Java. Respinge markerii românești cunoscuți și completează revizia umană cu un vocabular finit.

Limitează excepțiile la regiunile literale din fixture-urile revizuite. Identificatorii, comentariile și diagnosticele proprii rămân în engleză. Respinge excepțiile nefolosite și scutirile generale pentru producție. Revizuiește fixture-urile noi în alte limbi cu responsabilul.

[JavaSourceScannerTest](../../../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java) verifică sursa și cazurile cu eșec. Controalele documentației acoperă cerința de limbă, diagramele README și exemplele compilabile. Suitele locale și agregate listează responsabilii.

<details>
<summary><strong>Rulează controalele de limbă a sursei și de documentație</strong></summary>

Rulează dintr-o copie izolată a reactorului.

```powershell
mvn -B -ntp -pl atf-governance -am "-Dtest=JavaSourceScannerTest,DocumentationGovernanceTest,DocumentationRootGovernanceTest,DocumentationEditionGovernanceTest,LivingPrinciplesGovernanceTest,DocumentationStructureGovernanceTest,FeedbackGovernanceTest,DocumentationPublicationGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

<a id="visibility-and-execution"></a>
### Vizibilitate și execuție

| Aspect | Responsabil sau verificare |
|---|---|
| Inventarul sursei | Include segmentele legale de pachet `target` și `artifacts` din arborii sursă deținuți. |
| Pauze fixe | Folosește `ApiSleeper`, `UiSleeper` sau `AtfTestWaiter` prin fațada responsabilă. |
| Publicare în consolă | Folosește `ConsoleLogger`. |
| Tratarea întreruperii | Restaurează indicatorul firului curent la tratarea `InterruptedException`. Reverifică prin execuție. |

Tratează potrivirile structurale ca dovezi de sursă. Revizuiește contractele intenționate executor și future cu responsabilul înainte de orice excepție.

<a id="reporting-scope"></a>
### Domeniul raportării

- **Execuție** · `reporting.engine` acceptă `extent`.
- **Agregare** · Motorul acceptă `extent` sau dezactivare explicită.
- **Istoric** · Colectorii păstrează formatele externe, contoarele și verdictele originale. Controalele de dependențe, sursă și comandă resping integrarea Allure retrasă și valorile neacceptate.

Consultă [publicarea Extent](../../../artifacts/reports/README.md#publish-local-extent) pentru raportul nativ și înregistrarea sa.

Păstrează fiecare tabel de dovezi sub titlul secțiunii sale. Governance Kit limitează tabelele vizibile la secțiunea ancorei explicite. ATF_AI verifică legăturile către suite și codurile de ieșire în acea secțiune.

<a id="maintainability-and-exceptions"></a>
## Mentenabilitate și excepții

| Decizie | Ce păstrezi |
|---|---|
| Verifici coeziunea sau creșterea | Locația sursei, măsurarea metodei, clasei sau resursei și impactul asupra contractului |
| Accepți o excepție delimitată | Inventar exact, responsabil, problemă, criteriu de remediere și expirare sau revizie |
| Închizi o excepție | Eliminarea sursei, acceptanța demonstrată sau expirarea |
| Respingi o excepție | Înregistrare depășită sau domeniu extins |

Păstrează pragul când singura justificare este creșterea. Verifică compatibilitatea Java cu [POM-ul părinte](../../../pom.xml) și comportamentul real al compilatorului.

<a id="verification-source-ownership"></a>
## Responsabilitatea surselor de verificare

| Locație | Responsabilitate |
|---|---|
| `atf-api` | Implementarea REST Assured și JSON Schema. Core, adaptoarele de browser și raportarea rămân independente de ea. |
| `src/test/java` din biblioteci | Verificări și fixture-uri private ale modulului responsabil |
| `atf-tests` main | Helperele, datele și schemele produsului. Datele folosesc `src/main/resources`. |
| `atf-governance` main | Reguli reutilizabile de sursă și de test |

- **GOV-MODULE-001** · Păstrează clasele TestNG `@Test` în test la responsabilul revizuit. La o mutare, revizuiește sursa, suita, [inventarul metodelor](../../../atf-governance/src/test/resources/governance/test-method-inventory.txt), [proprietarii claselor](../../../atf-governance/src/test/resources/governance/test-class-owners.txt) și amprenta împreună. Păstrează dovada.
- **GOV-PACKAGE-001** · Aliniază declarațiile Java cu căile sursă. Omite segmentele exacte `ai` și `core`. Actualizează împreună importurile, reflecția, serviciile și selecțiile, apoi recompilează consumatorii.
- **Fixture-uri partajate** · Folosește clasificatorul Core `tests`, tipul `test-jar` și scopul test. Păstrează Mockito în scopul test. Consultă [responsabilitatea testelor](../../testing/Module_Test_Ownership.md).

<a id="artifact-versions-and-consumer-isolation"></a>
### Versiunile artefactelor și izolarea consumatorilor

- **GOV-MODULE-002** · Aliniază părinții modulelor și versiunile interne explicite la reperul reactorului. Verifică dependențele directe și gestionate din fiecare profil, inclusiv clasificatorii de test. Elimină dependențele Core de test duplicate. Consultă [coerența artefactelor](../../testing/Module_Test_Ownership.md#coherent-artifact-versions).
- **API-REUSE-001** · Păstrează URI-ul global REST Assured al consumatorului. Fixează ținta curentă pe fiecare cerere. Controalele de componentă acoperă configurația schimbată sau goală și specificațiile păstrate. Păstrează diagnosticele de pregătire independente de produs. Consultă [izolarea consumatorului](../../../atf-api/README.md#request-target-isolation).

<a id="application-sources-and-verification-packages"></a>
### Sursele aplicației și pachetele de verificare

- **GOV-APP-PACKAGES-001** · Folosește `com.api` sau `com.ui` în `atf-tests`. Separă componentele și scenariile opționale de integrarea furnizorilor. Revizuiește furnizorii `ServiceLoader` ca dependențe de execuție. Migrează unu-la-unu identitățile metodelor, responsabililor și înregistrărilor istorice. Consultă [harta pachetelor](../../../atf-tests/README.md#package-map).
- **DOC-API-CONFIG-001** · Listează o singură dată fiecare setare API canonică, cu valoarea implicită din sursă, relația admisă și responsabilul. Controalele runtime dovedesc admiterea. Cele de documentație verifică tabelul real și indiciile de reparare. Consultă [setările API](../../../atf-api/README.md#api-settings-and-wait-boundaries).
- **GOV-VERIFICATION-PACKAGES-001** · Păstrează testele și fixture-urile private în familiile proprii de pachete, cu limite exacte. Păstrează componentele interne ale furnizorilor împreună când accesul de pachet este intenționat. Singura excepție UI a raportării este `UiReportSubject`, doar pentru metadate. Controlul respinge metode adnotate și alte tipuri. Consultă [harta pachetelor de verificare](../../testing/Module_Test_Ownership.md#verification-package-map).

<a id="verification-package-disclosures"></a>
<a id="collapsed-verification-package-details"></a>
## Detalii colapsate despre pachetele de verificare

**DOC-PACKAGE-DISCLOSURE-001** păstrează ancora `verification-packages` imediat înaintea detaliilor colapsate implicit în cele șase ghiduri de bibliotecă și guvernanță. Păstrează legătura spre responsabil și limita fixture-urilor private. Lasă vizibile harta API/UI și deciziile de selecție.

<a id="application-validation"></a>
## Validarea aplicației

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Scenario["Scenariu"] -->|cere| Action["Acțiune"]
    Action -->|dă| Observation["Rezultat"]
    Observation -->|intră| Validation["Validare"]
    Validation -->|dă| Verdict["Verdict"]
```

<details>
<summary><strong>Legendă — comportament și oracol independent</strong></summary>

- Scenariul numește intrarea și acțiunea. Fixture-ul deține resursele fiecărei invocări.
- O validare numită compară rezultatul cu așteptarea și păstrează eșecul original.

</details>

- **TEST-DESIGN-001** · Arată intrarea, acțiunea și verdictul. Eliberează resursele după fiecare invocare.
- **TEST-DESIGN-002** · Păstrează oracolele de aserțiuni, HTTP și schemă în validări numite. Păstrează contraexemplele reale și eșecul original.

Fixture-ul acțiunii folosește `BeforeMethod` și `AfterMethod(alwaysRun=true)` cu închidere efectivă. Controlul respinge `AfterTest` în acest rol și curățarea duplicată.

**Exemplu de componentă** · [RegistrationValidationContractTest](../../../atf-tests/src/test/java/com/ui/tests/component/RegistrationValidationContractTest.java) trece o secvență de mesaje observate prin [RegistrationValidation](../../../atf-tests/src/main/java/com/ui/support/validation/RegistrationValidation.java). Verifică aserțiunea de expirare când eroarea așteptată pentru telefon nu apare.

Consultă [ghidul de proiectare](practices/Test_Design_Best_Practices.md), [regula subiectului aplicației](../../testing/Module_Test_Ownership.md#application-test-subjects) și [contractul validărilor](practices/Test_Design_Best_Practices.md#application-validation-layer) pentru amplasarea sursei, legăturile cu auditul și integrarea raportării. Indiciul `APPLICATION-VALIDATION-LAYER` trimite la regula responsabilă.
