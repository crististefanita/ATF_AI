<a id="readable-test-design"></a>
# Proiectarea unor teste ușor de citit

Un test explică intrarea, acțiunea și criteriul de acceptare. Fixture-ul gestionează
contextul; serviciile și fluxurile exprimă operațiile produsului; validările
explică rezultatul observat. Folosește numai straturile necesare subiectului.
[Strategia de testare](Testing.md) alege nivelul de dovadă, iar
[responsabilitatea modulelor](Module_Test_Ownership.md) alege proprietarul.

<a id="purpose-before-mechanics"></a>
## Scopul înaintea mecanicii

```mermaid
flowchart LR
    Fixture["Context"] --> Test["Test"]
    Test --> Flow["Acțiuni sau flux"]
    Flow --> State["Observație"]
    State --> Validate["Validare"]
    Validate --> Verdict["Dovadă"]
```

<details>
<summary>Legendă: responsabilitate și dovadă</summary>

Săgețile arată ordinea verificării. Fixture-ul precede acțiunea și eliberează contextul
la sfârșitul invocării. Fluxul oferă observații; validarea compară cu un rezultat
așteptat independent. Raportarea păstrează verdictul și limitele, fără a înlocui oracolul.

</details>

<a id="layers-with-a-reason"></a>
## Straturi cu un rol clar

| Strat | Responsabilitate | Exemplu din proiect |
|---|---|---|
| Test | Scop, date și oracol vizibil | [Contractul acțiunilor](../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java) |
| Fixture / date | Context, colaboratori și eliberare | [Fixture de audit](../atf-core/src/test/java/com/ui/contract/support/UiActionAuditFixture.java) |
| Serviciu / acțiuni | Operații ale aplicației | [Serviciu de înregistrare](../atf-tests/src/main/java/com/ui/support/service/RegistrationService.java) |
| Flux / componentă | Compune pași care au sens împreună | [Fluxul profilului](../atf-tests/src/main/java/com/ui/support/component/ProfileAccountComponent.java) |
| Pagină | Localizează și descrie interacțiuni | [Pagina contului](../atf-tests/src/main/java/com/ui/support/pages/AccountPage.java) |
| Validare | Așteptat/observat și diagnostic util | [Validări ale auditului](../atf-core/src/test/java/com/ui/contract/support/UiActionAuditAssertions.java) |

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

Exemplul este extras din [contractul executabil](../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java):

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
<summary>Rulează verificările existente relevante</summary>

```powershell
mvn -B -ntp -pl atf-core -am "-Dtest=UiEngineActionContractTest,UiActionAuditFixtureTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -B -ntp -pl atf-governance -am "-Dtest=FrameworkArchitectureGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

Ghidul calibrează sursele oficiale pe codul proiectului, fără a introduce
scenarii E2E, emulatoare sau convenții universale pentru toate formele de test.
