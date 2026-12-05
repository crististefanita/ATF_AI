<a id="readable-test-design"></a>
# Proiectarea unor teste ușor de citit

Un test explică intrarea, acțiunea și criteriul de acceptare. Fixture-ul gestionează
contextul; serviciile și fluxurile exprimă operațiile produsului; validările
explică rezultatul observat. Folosește numai straturile necesare subiectului.
[Strategia de testare](../../../testing/Testing.md) alege nivelul de dovadă, iar
[responsabilitatea modulelor](../../../testing/Module_Test_Ownership.md) alege proprietarul.

<a id="purpose-before-mechanics"></a>
## Scopul înaintea mecanicii

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Fixture["Context"] -->|pregătește| Test["Test"]
    Test -->|apelează| Flow["Acțiune"]
    Flow -->|observă| State["Rezultat"]
    State -->|oferă| Validate["Validare"]
    Validate -->|înregistrează| Verdict["Dovadă"]
```

<details>
<summary><strong>Legendă: responsabilitate și dovadă</strong></summary>

- Săgețile arată ordinea verificării.
- Acțiunea poate fi un apel direct, o operație de serviciu sau un flux; rezultatul observat rămâne separat de valoarea așteptată.
- Fixture-ul precede acțiunea și eliberează contextul la sfârșitul invocării.
- Fluxul oferă observații; validarea compară cu un rezultat așteptat independent.
- Raportarea păstrează verdictul și limitele, fără a înlocui oracolul.

</details>

<a id="layers-with-a-reason"></a>
## Straturi cu un rol clar

| Strat | Responsabilitate | Exemplu din proiect |
|---|---|---|
| Test | Scop, date și oracol vizibil | [Contractul acțiunilor](../../../../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java) |
| Fixture / date | Context, colaboratori și eliberare | [Fixture de audit](../../../../atf-core/src/test/java/com/ui/contract/support/UiActionAuditFixture.java) |
| Serviciu / acțiuni | Operații ale aplicației | [Serviciu de înregistrare](../../../../atf-tests/src/main/java/com/ui/support/service/RegistrationService.java) |
| Flux / componentă | Compune pași care au sens împreună | [Fluxul profilului](../../../../atf-tests/src/main/java/com/ui/support/component/ProfileAccountComponent.java) |
| Pagină | Localizează și descrie interacțiuni | [Pagina contului](../../../../atf-tests/src/main/java/com/ui/support/pages/AccountPage.java) |
| Validare | Așteptat/observat și diagnostic util | [Validări ale auditului](../../../../atf-core/src/test/java/com/ui/contract/support/UiActionAuditAssertions.java) |

Paginile păstrează locatori și operații; testele sau validările dețin verdictul
de business. Această separare urmează [recomandările Selenium pentru pagini](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/).
Un contract mic de bibliotecă poate folosi direct fixture și validări; o clasă
de flux suplimentară este utilă numai când exprimă o compoziție reală.

<a id="invocation-lifecycle"></a>
## Ciclul de viață al invocării

Folosește `@BeforeMethod` pentru contextul fiecărei invocări și
`@AfterMethod(alwaysRun = true)` pentru eliberare, inclusiv după eșecuri sau skip.
`@AfterTest` acoperă blocul XML `<test>`, nu o singură invocare. Vezi
[semantica TestNG](https://testng.org/annotations.html).

Exemplul este extras din [contractul executabil](../../../../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java):

```java
@BeforeMethod(alwaysRun = true)
public void prepareActionContext() { fixture = new UiActionAuditFixture(); }

@AfterMethod(alwaysRun = true)
public void releaseActionContext() {
    UiActionAuditFixture owned = fixture;
    fixture = null;
    if (owned != null) owned.close();
}
```

Fixture-ul se închide idempotent și încearcă toate operațiile proprii de cleanup.
Prima acțiune salvează loggerul invocării după inițializarea listener-ului.
Limita validării restituie recorderul înaintea observațiilor publicate de listener,
inclusiv când o aserțiune eșuează; eșecul original este păstrat.

Cazul de respingere sintetică este confirmat după validare, înaintea verdictului
listener-ului; hook-ul rămâne protecția pentru eșecuri intermediare. Un eșec real
al aserțiunii rămâne eșec nativ. Nu goli oracolul ca să obții un rezultat verde.

Selecțiile actuale sunt secvențiale. Un câmp de fixture nu certifică rulare
paralelă. Playwright Java recomandă contexte browser izolate și proprietate
clară pe thread; vezi [integrarea cu runner-ele Java](https://playwright.dev/java/docs/test-runners).
Selenium recomandă [izolarea stării și driver-e proprii](https://www.selenium.dev/documentation/test_practices/encouraged/avoid_sharing_state/).
Politica actuală de sesiune a adaptoarelor rămâne aceeași.

<a id="small-tests-explicit-oracles"></a>
## Teste scurte, oracole explicite

Corpul existent pentru auditul intrărilor exprimă pregătirea, acțiunea și validarea:

```java
UiActionInputCase input = new UiActionInputCase(caseId, selector, description, valueKind, sensitive, autoWait);
fixture.givenInput(input.autoWait, null);
fixture.type(input.selector, input.description, input.value);
fixture.validate(() -> UiActionAuditAssertions.acceptedInput(fixture, input));
```

- Compară valori, ordine, număr de evenimente și identitatea cauzei inițiale.
- Un caz negativ trece când respingerea corectă este observată; orice excepție nu este suficientă.
- Narațiunile raportului descriu subiectul executat. Verificările neutre folosesc metadatele delegării; selectorii produsului nu moștenesc afirmații despre reflecția adaptoarelor.
- Păstrează cazurile null, goale, sensibile și nesensibile; datele nu înlocuiesc aserțiunile.
- Mută mecanica de resurse în fixture-uri. Folosește try-with-resources sau try/finally acolo când durata lexicală o cere.
- O regulă de stil nu interzice testele dedicate comportamentului cleanup-ului.

<a id="verification-and-hints"></a>
## Verificare și indicii

Guvernanța verifică subiectul aplicației și ciclul contractului acțiunilor.
Respinge importuri de decor, lipsa cleanup-ului, AfterTest în rol per invocare
și finally duplicat în corpul contractului vizat. Controalele negative se repară
și se reverifică. Aceste reguli structurale completează analiza aserțiunilor
și rezultatele native; nu certifică singure sensul unui test.

<details>
<summary><strong>Rulează verificările existente relevante</strong></summary>

```powershell
mvn -B -ntp -pl atf-core -am "-Dtest=UiEngineActionContractTest,UiActionAuditFixtureTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-governance -am "-Dtest=FrameworkArchitectureGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

Ghidul calibrează sursele oficiale pe codul proiectului, fără a introduce
scenarii E2E, emulatoare sau convenții universale pentru toate formele de test.

<a id="application-validation-layer"></a>
## Stratul de validare al aplicației

Cerința TEST-DESIGN-002: clasele de test descriu intrări, acțiuni și validări
denumite. Aserțiunile TestNG, predicatele HTTP și schemele aparțin helperelor
de validare ale aplicației din main. Păstrează condițiile originale, identitatea
eșecului și contraexemplele când extragi aceste verificări.

| Responsabilitate | Proprietar menținut |
|---|---|
| Acceptanța produsului API | [UserValidation](../../../../atf-tests/src/main/java/com/api/support/user/validation/UserValidation.java) |
| Oracolele auditului înregistrării | [RegistrationContractValidation](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/RegistrationContractValidation.java) |
| Datele trimise și invariantele copiilor | [RegistrationSubmissionValidation](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/RegistrationSubmissionValidation.java) |
| Dovezile facturilor și selectorii exacți | [Dovezi](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/InvoiceContractValidation.java), [selectori](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/InvoiceSelectorValidation.java) |
| Auditul temporar al subiectului | [ValidationAudit](../../../../atf-tests/src/main/java/com/ui/support/validation/contract/ValidationAudit.java) |

Validatorul produsului este subiectul unui contract de componentă. Validatorul
contractului verifică independent observații, limitele polling-ului, identitatea
cauzei și verdictele înregistrate. Dublurile motorului rămân private clasei de
test executabile; helperele reutilizabile de validare stau în main, fără importuri
din clasificatorul Core tests sau dependențe Mockito.

De exemplu, contractul înregistrării furnizează operația și observația:

```java
audit.verify(() -> {
    validation.assertPasswordErrorContains("longer than 6");
    verify.passwordMessage(audit, engine);
});
```

ValidationAudit capturează loggerul invocării după inițializarea listener-ului.
Limita verify execută oracolele reale și restituie raportarea înaintea listener-elor
de rezultat, inclusiv la eșecul aserțiunii; AfterMethod rămâne protecția finală.
Listele de evenimente, detalii și eșecuri sunt copii imuabile, potrivite unui adaptor ulterior.

Metodele denumite oferă punctul de integrare cu raportarea. Un adaptor poate decora
aceste intrări sau consuma observațiile; validările nu importă Extent, nu construiesc
HTML și nu pornesc fluxuri ale aplicației. Verificările existente ale răspunsurilor
API continuă prin ResponseValidator și fațada sa actuală de raportare.

Guvernanța respinge dependențele directe de aserțiuni în clasele atf-tests adnotate,
inclusiv importurile statice; comentariile și exemplele nu sunt verificări executabile.
Indiciul trimite aici și cere repararea contraexemplului. Separarea structurală nu
dovedește oracolul: verificările locale trebuie să respingă dovezile greșite.

<a id="small-boundaries-useful-failures"></a>
## Limite mici, eșecuri utile

Cerința TEST-DESIGN-003: extrage o responsabilitate păstrând limita de acceptanță
și dovada respingerii. Mai puține linii reprezintă un semnal de revizie, nu
permisiunea de a ascunde aserțiuni, uni instrucțiuni sau adăuga un execute gol.

| Decizie | Păstrează vizibil | Dovadă existentă |
|---|---|---|
| Orchestrarea testului | Intrare, acțiune și validare denumită | Regula stratului de validare al aplicației |
| Capacitate reutilizabilă | Apelanți reali și dependențe corecte | Responsabilitatea modulelor și compilarea |
| Observație invalidă | Condiția respinsă și valoarea utilă observată | Contraexemplele locale pentru identitate |

Validatorul identității atribuite cere un răspuns și un ID nenul; zero și valorile
negative rămân acceptate la această limită. Validatorul identității pozitive cere
și o valoare mai mare decât zero. Datele absente trebuie să producă o aserțiune
care explică observația, în locul unei excepții de dereferențiere.

[Contractul existent de identitate](../../../../atf-tests/src/test/java/com/api/tests/component/UserValidationContractTest.java)
verifică ID-uri atribuite, absente, zero și negative cu răspunsuri în memorie.
Verifică și limitele originale de acceptanță pentru răspuns, conținut și schemă.
Acestea sunt verificări de componentă, nu dovezi ale acceptanței API reale.

Regula surselor recunoaște Assert/Assertion/SoftAssert din TestNG, MatcherAssert
din Hamcrest, validatorii HTTP/schemă deținuți și instrucțiunile Java assert.
Numele calificate și importurile statice rămân dependențe și când includ spații;
comentariile și exemplele din șiruri rămân în afara regulii.

Păstrează colaboratorii artificiali privați lângă contract când cer dependențe
specifice testării. Introdu un serviciu sau flux pentru operații reale ori
compoziție; folosește un validator pentru comparația independentă așteptat/observat.
[Procesul de analiză statică](../../../quality/Static_Analysis.md) furnizează candidați
de revizie pentru dimensiune și duplicare, fără a trata numărul de linii drept corectitudine.

<a id="additional-e2e-decision"></a>
<a id="proof-before-an-additional-journey"></a>
## Dovadă înaintea unui traseu suplimentar

Un E2E suplimentar cere o lipsă business denumită pe care traseele existente și
verificările de nivel inferior nu o pot dovedi. Înregistrează ținta, identitățile,
rezultatul observabil și curățarea înaintea alegerii acestei limite de execuție.

Contractele existente ale trimiterii înregistrării verifică acum ambele fabrici
cu un eșec al unui câmp obligatoriu. Verifică aceeași cauză, absența scrierilor
ulterioare și zero trimiteri, fără browser. Aceasta dovedește oprirea locală;
traseele existente rămân responsabile pentru înregistrarea și profilul reale.

Păstrează lipsa și planul dovezii în [feedback](../../../feedback/README.md).
Adaugă un traseu după revizia lipsei și a mediului controlat, apoi actualizează
împreună inventarul executabil, suita responsabilă și ghidurile EN/RO.

[Validarea locală a colecțiilor API](../../../../atf-api/README.md#collection-validation)
exemplifică acest model: testul numește condiția, fixture-ul construiește răspunsul,
iar observatorul verifică diagnosticul, ordinea și închiderea pașilor. Cazul
negativ repară intrarea sau așteptarea și dovedește apoi acceptarea. Comparați
dimensiunile și valorile declarate cu rezultatul; nu calculați așteptarea prin
aceeași funcție verificată. Curățarea raportării aparține @AfterMethod(alwaysRun = true).
