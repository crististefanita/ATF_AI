# atf-tests

Acest modul deține helperele API/UI ale produsului și verificările existente ale
aplicației. Testele de componentă ale bibliotecilor stau în bibliotecile lor;
[guvernanța](../atf-governance/README.md) are proprietar separat. Verificările de
integrare rămase compun ambii furnizori de browser.

<a id="overview"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Contract |
|---|---|
| Rezultat | Suport de produs, verificări ale aplicației și integrarea furnizorilor |
| Limita integrării | Componentele bibliotecilor rămân la responsabili; scenariile cer selecție explicită |
| Verificare | [Suita locală](src/test/resources/suites/framework-local.xml): Componente de produs și integrarea furnizorilor |

<a id="module-technologies"></a>
<details>
<summary><strong>Tehnologii — roluri și scopuri Maven</strong></summary>

| Tehnologie | Rol în modul | Scop Maven |
|---|---|---|
| [Core](../atf-core/README.md) | Contracte neutre, configurare și ciclu de viață | `compile` |
| [API](../atf-api/README.md) | Execuție HTTP reutilizabilă și aserțiuni asupra răspunsului | `compile` |
| [Playwright adapter](../atf-playwright/README.md) | Compoziția furnizorilor și verificarea browserului | `test` |
| [Selenium adapter](../atf-selenium/README.md) | Compoziția furnizorilor și verificarea browserului | `test` |
| [Reporting backend](../atf-reporting/README.md) | Verificări ale integrării opționale Extent | `test` |
| Lombok | Generarea accesorilor și jurnalizării la compilare | `provided` |
| [Core fixtures](../docs/Module_Test_Ownership.md) | Helpere private partajate pentru verificare | `test` |
| Mockito | Înlocuirea izolată a colaboratorilor în testele proprii | `test` |

`compile` oferă API-uri de compilare și execuție; `runtime` adaugă implementarea la execuție. `provided` este suport de compilare, iar `test` rămâne în verificarea privată a modulului. [POM-ul modulului](pom.xml) deține declarațiile directe și versiunile moștenite; dependențele tranzitive nu sunt duplicate în tabel.

Coordonate: `com.ai:atf-tests:1.0.0`. [Părintele](../pom.xml) stabilește ținta Java 11.

</details>

<a id="module-boundary"></a>
### Granița modulului

```mermaid
flowchart LR
    Local["Componente aplicație"] --> Product["Helpere de produs"]
    Journeys["Scenarii existente"] --> Product
    Integration["Integrarea furnizorilor"] --> Providers["Adaptoare de browser"]
```

<details>
<summary>Legendă: responsabilitate și limita execuției</summary>

Săgețile pleacă din verificări către colaboratorii folosiți. Componentele și
scenariile aplicației folosesc helperele de produs; integrarea compune adaptoarele
de browser. Intrările locale verifică componentele, iar scenariile aplicației
cer mediul și identitățile proprii și rămân selecții explicite.

</details>


<a id="ownership"></a>
## Responsabilități

| Rădăcină de surse | Responsabilitate |
|---|---|
| [Suport API](src/main/java/com/api/support) | Endpoint-uri, modele, fabrici și pași ai produsului |
| [Suport UI](src/main/java/com/ui/support) | Pagini, fluxuri, dovezi și aserțiuni ale produsului |
| [Resurse main](src/main/resources/tests) | Date JSON și scheme ale produsului |
| [Teste adnotate](../docs/Module_Test_Ownership.md#responsibilities) | Verificări existente ale aplicației și între furnizori |
| [Selecții](src/test/resources/suites) | Componente/integrare locală, paritate browser și subset UI |

Helperele se împachetează din main; clasele TestNG adnotate rulează din test.
Core/API sunt dependențe de compilare. Adaptoarele browser/raportare, Mockito și
JAR-ul de test Core sunt dependențe de test și nu intră în JAR-ul helperelor produsului.

Vezi [responsabilitatea testelor](../docs/Module_Test_Ownership.md) pentru harta completă.

<a id="package-map"></a>
## Harta pachetelor

Ambele seturi de surse Java au numai două familii sub com: api și ui.
Pachetele descriu responsabilitatea aplicației, nu faza de compilare a modulului.

| Pachet | Surse main | Surse test |
|---|---|---|
| com.api.support | Endpoint-uri, date și pași ai produsului | Niciuna |
| com.api.tests | Suport de ciclu de viață în lifecycle | Scenarii API existente și demonstrații de ciclu de viață |
| com.ui.support | Pagini, acțiuni, dovezi și validări ale produsului | Niciuna |
| com.ui.tests | Suport partajat pentru testele aplicației | Scenarii UI existente |
| com.ui.tests.component | Niciuna | Verificări de componentă ale produsului cu intrări locale |
| com.ui.tests.integration | Niciuna | Verificări existente între furnizori și ale registrului instalat |

Integrarea registrului cere ambii furnizori ServiceLoader, deși importă interfețe
Core. Verificările neutre ale registrului din Core folosesc fixture-uri locale
pentru furnizori. Păstrează vizibilă dependența runtime când atribui proprietari.

<a id="execution"></a>
## Execuție

<details>
<summary>Rulează selecțiile existente dintr-o copie izolată a reactorului</summary>

```powershell
mvn -B -ntp -pl atf-tests -am test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -pl atf-tests -am "-Datf.test.suite=src/test/resources/suites/framework-ui.xml" test
```

</details>

Selecția implicită conține trei clase pentru componentele produsului și trei
clase de integrare între furnizori. Selecția browser păstrează clasa de paritate
locator/rețea. Verificările bibliotecilor rulează în modulele lor din amonte.

Scenariile aplicației rămân selecții explicite de clase. Cer URL-uri/conturi
configurate și pot crea date; rezultatele locale nu stabilesc acceptanța aplicației.
[Auditul UI păstrat](../docs/Testing.md#retained-product-ui-audit) menține subiectele
existente și identitățile originale ale dovezilor.

<a id="evidence-and-maintenance"></a>
## Dovezi și mentenanță

Acțiunile înregistrează finalizarea; validările furnizează dovezi business
așteptat/observat și verdict terminal. Un scenariu negativ trece numai dacă
oracolul respingerii reușește. [Principiile vii](../docs/Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
păstrează limita explicită a curățării datelor aplicației.

Păstrează sursa exactă, selecția, rezultatele native și artefactele fiecărei rulări
în afara surselor. [Testare](../docs/Testing.md) deține strategia;
[feedback-ul](../docs/feedback/README.md) înregistrează lucrul acceptat și închiderea delimitată.
