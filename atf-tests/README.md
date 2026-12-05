# atf-tests

Acest modul deține helperele API/UI și verificările aplicației. Contractele
bibliotecilor stau la proprietarii lor; comparațiile structurale dintre adaptoare
aparțin [guvernanței](../atf-governance/README.md).

<a id="overview"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Contract |
|---|---|
| Rezultat | Suport de produs și verificări ale aplicației |
| Limita integrării | Componentele bibliotecilor rămân la responsabili; scenariile cer selecție explicită |
| Verificare | [Suita locală](src/test/resources/suites/framework-local.xml): Componente ale produsului |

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
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Helpere private partajate pentru verificare | `test` |
| Mockito | Înlocuirea izolată a colaboratorilor în testele proprii | `test` |

`compile` oferă API-uri de compilare și execuție; `runtime` adaugă implementarea la execuție. `provided` este suport de compilare, iar `test` rămâne în verificarea privată a modulului. [POM-ul modulului](pom.xml) deține declarațiile directe și versiunile moștenite; dependențele tranzitive nu sunt duplicate în tabel.

Coordonate: `com.ai:atf-tests:1.0.0`. [Părintele](../pom.xml) stabilește ținta Java 11.

</details>

<a id="module-boundary"></a>
### Granița modulului

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Local["Componente aplicație"] -->|verifică| Product["Helpere de produs"]
    Journeys["Scenarii existente"] -->|exersează| Product
    Selectors["Selectori facturi"] -->|localizează| Pages["Pagini produs"]
```

<details>
<summary><strong>Legendă: responsabilitate și limita execuției</strong></summary>

- Săgețile pleacă din verificări către colaboratorii folosiți.
- Componentele și scenariile aplicației folosesc helperele de produs; selectorii protejează paginile aplicației.
- Intrările locale verifică componentele, iar scenariile aplicației cer mediul și identitățile proprii și rămân selecții explicite.

</details>


<a id="ownership"></a>
## Responsabilități

| Rădăcină de surse | Responsabilitate |
|---|---|
| [Suport API](src/main/java/com/api/support) | Endpoint-uri, modele, fabrici și pași ai produsului |
| [Suport UI](src/main/java/com/ui/support) | Pagini, fluxuri, dovezi și aserțiuni ale produsului |
| [Resurse main](src/main/resources/tests) | Date JSON și scheme ale produsului |
| [Teste adnotate](../docs/testing/Module_Test_Ownership.md#responsibilities) | Verificări existente ale aplicației |
| [Selecții](src/test/resources/suites) | Componente ale produsului, selectori browser și subset UI |

Helperele se împachetează din main; clasele TestNG adnotate rulează din test.
Core/API sunt dependențe de compilare. Adaptoarele browser/raportare, Mockito și
JAR-ul de test Core sunt dependențe de test și nu intră în JAR-ul helperelor produsului.

Vezi [responsabilitatea testelor](../docs/testing/Module_Test_Ownership.md) pentru harta completă.

<a id="package-map"></a>
## Harta pachetelor

Ambele seturi de surse Java au numai două familii sub com: api și ui.
Pachetele descriu responsabilitatea aplicației, nu faza de compilare a modulului.

| Pachet | Surse main | Surse test |
|---|---|---|
| com.api.support | Endpoint-uri, date, pași și validări ale produsului | Niciuna |
| com.api.tests | Suport de ciclu de viață în lifecycle | Scenarii API existente și demonstrații de ciclu de viață |
| com.api.tests.component | Niciuna | Contraexemple locale pentru validare, fără cereri HTTP |
| com.ui.support | Pagini, acțiuni, dovezi și validări ale produsului | Niciuna |
| com.ui.tests | Suport partajat pentru testele aplicației | Scenarii UI existente |
| com.ui.tests.component | Niciuna | Verificări de componentă ale produsului cu intrări locale |

[Regula subiectului aplicației](../docs/testing/Module_Test_Ownership.md#application-test-subjects)
respinge testele care folosesc numai tipuri ale framework-ului.
[Selectorii facturilor](src/test/java/com/ui/tests/component/InvoiceSelectorContractTest.java)
folosesc paginile produsului și rămân aici, cu ambii furnizori pe classpath.


<a id="validation-boundaries"></a>
## Limitele validării

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Test["Intenția testului"] -->|apelează| Act["Acțiuni / serviciu"]
    Act -->|observă| Observe["Observație"]
    Observe -->|verifică| Validate["Validare"]
```

<details>
<summary><strong>Legendă: scenariu și responsabilitatea validării</strong></summary>

- Săgețile arată intenția scenariului, execuția, starea observată și validarea deținută.
- Helperele validării produsului rămân în main; cazurile adnotate și dublurile private ale motorului rămân în test.

</details>

Cazurile API apelează UserValidation; cazurile UI folosesc validatorii produsului și contractelor. ValidationAudit înregistrează dovada subiectului și restituie reporterul invocării. Vezi [ghidul proiectării testelor](../docs/governance/guides/practices/Test_Design_Best_Practices.md#application-validation-layer) pentru proprietari și ciclul de viață.

<a id="execution"></a>
## Execuție

<details>
<summary><strong>Rulează selecțiile existente dintr-o copie izolată a reactorului</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am test
mvn -B -ntp -Pbrowser test
mvn -B -ntp -pl atf-tests -am "-Datf.test.suite=src/test/resources/suites/framework-ui.xml" test
```

</details>

Selecția implicită conține patru clase pentru componentele produsului. Selecția
browser păstrează cele două verificări existente ale selectorilor facturilor.
Verificările bibliotecilor rulează în modulele lor din amonte.

Scenariile aplicației rămân selecții explicite de clase. Cer URL-uri/conturi
configurate și pot crea date; rezultatele locale nu stabilesc acceptanța aplicației.
[Auditul UI păstrat](../docs/testing/Testing.md#retained-product-ui-audit) menține subiectele
existente și identitățile originale ale dovezilor.

<a id="evidence-and-maintenance"></a>
## Dovezi și mentenanță

Acțiunile înregistrează finalizarea; validările furnizează dovezi business
așteptat/observat și verdict terminal. Un scenariu negativ trece numai dacă
oracolul respingerii reușește. [Principiile vii](../docs/Living_Architecture_UI_API_doc_v1_0.md#retained-principles)
păstrează limita explicită a curățării datelor aplicației.

Păstrează sursa exactă, selecția, rezultatele native și artefactele fiecărei rulări
în afara surselor. [Testare](../docs/testing/Testing.md) deține strategia;
[feedback-ul](../docs/feedback/README.md) înregistrează lucrul acceptat și închiderea delimitată.
