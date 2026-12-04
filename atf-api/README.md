# atf-api

API oferă execuție HTTP reutilizabilă, reîncercări limitate, sondare și aserțiuni asupra răspunsurilor în `com.api`. Consumatorii dețin endpoint-urile și rezultatele de business așteptate; Core oferă configurarea partajată și raportarea neutră.

<a id="overview"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Contract |
|---|---|
| Rezultat | Observații HTTP, reîncercări limitate și aserțiuni ale răspunsului |
| Limita integrării | Consumatorii furnizează endpoint-uri, autorizare și așteptări de business |
| Verificare | [Suita locală](src/test/resources/suites/framework-local.xml): Responsabilități API/Core, ciclu de viață și contracte de consolă |

<a id="module-technologies"></a>
<details>
<summary><strong>Tehnologii — roluri și scopuri Maven</strong></summary>

| Tehnologie | Rol în modul | Scop Maven |
|---|---|---|
| [Core](../atf-core/README.md) | Contracte neutre, configurare și ciclu de viață | `compile` |
| REST Assured | Specificații de cerere și execuție HTTP | `compile` |
| JSON Schema validator | Aserțiuni asupra schemei răspunsului | `compile` |
| Gson | Serializarea și parsarea JSON | `compile` |
| Lombok | Generarea accesorilor și jurnalizării la compilare | `provided` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Helpere private partajate pentru verificare | `test` |
| Mockito | Înlocuirea izolată a colaboratorilor în testele proprii | `test` |

`compile` oferă API-uri de compilare și execuție; `runtime` adaugă implementarea la execuție. `provided` este suport de compilare, iar `test` rămâne în verificarea privată a modulului. [POM-ul modulului](pom.xml) deține declarațiile directe și versiunile moștenite; dependențele tranzitive nu sunt duplicate în tabel.

Coordonate: `com.ai:atf-api:1.0.0`. [Părintele](../pom.xml) stabilește ținta Java 11.

</details>

<a id="module-boundary"></a>
### Granița modulului

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Consumer["Verificări API"] -->|apelează| API["atf-api"]
    API -->|execută| HTTP["REST Assured"]
    API -->|folosește| Core["Contracte Core"]
```

<details>
<summary><strong>Legendă: dependențe și limita reutilizării</strong></summary>

- Săgețile continue arată utilizarea bibliotecilor.
- API deține execuția HTTP și contractele răspunsurilor;
- Core oferă configurarea și raportarea neutră.
- Adaptoarele de browser și Extent sunt opțiuni independente.
- Endpoint-urile și datele de produs aparțin consumatorului.

</details>


<a id="ownership"></a>
## Responsabilități

| Zonă | Punct de intrare existent |
|---|---|
| Execuția cererilor | [ApiClient](src/main/java/com/api/client/ApiClient.java), executor și opțiuni de execuție |
| Pași API observabili | [ApiActions](src/main/java/com/api/client/ApiActions.java), raportarea cererii și rezultatului |
| Aserțiuni | [validation](src/main/java/com/api/validation), status, corp, antete și schemă |
| Date și așteptări | [utils](src/main/java/com/api/utils), date JSON și verificare repetată limitată |
| Ciclul de viață TestNG | [BaseTestAPI](src/main/java/com/api/BaseTestAPI.java), precondiții explicite de acces |

REST Assured și validatorul său JSON Schema sunt declarate aici. Gson este o
dependență JSON directă; Selenium declară propria utilizare Gson în loc să o primească din Core.
JAR-ul API nu conține servicii de produs sau implementări Selenium, Playwright ori Extent.

<a id="consumer-integration"></a>
## Integrarea consumatorului

Asigură artefactele calificate pentru părinte, Core și API în depozitul Maven al consumatorului. Adaugă această dependență altui framework Java de testare; Maven include Core tranzitiv.
Alege separat `atf-reporting` când este necesară raportarea HTML.

<details>
<summary><strong>Coordonatele dependenței</strong></summary>

```xml
<dependency>
  <groupId>com.ai</groupId>
  <artifactId>atf-api</artifactId>
  <version>1.0.0</version>
</dependency>
```

</details>

Configurarea folosește în continuare [responsabilul comun](../atf-core/README.md#configuration).
Endpoint-urile și datele aparțin consumatorului; exemplele depozitului sunt în
[sursele main atf-tests](../atf-tests/src/main/java/com/api/support).
O cerere finalizată oferă o observație; aserțiunile răspunsului decid acceptanța.

Pentru un alt motor de testare, reutilizează clientul și validatorii cu un ciclu de viață definit de consumator. BaseTestAPI păstrează hook-urile TestNG existente.

ApiActions deține pasul de raportare al unui apel complet și înregistrează
încheierea transportului; validatorii răspunsului decid acceptanța. Folosirea
directă a ApiRequestExecutor cere un pas activ deținut de apelant: deschide-l
prin ApiExecutionReporter, apoi încheie-l sau marchează-l eșuat păstrând excepția
originală. Acest contract de nivel inferior nu cere execuție TestNG.

<a id="request-target-isolation"></a>
## Izolarea țintei cererii

ApiClient.init validează base.url.api fără să modifice RestAssured.baseURI.
Fiecare cerere citește ținta configurată actuală în propria specificație;
o specificație anterioară își păstrează ținta după o modificare a configurării.

| Stare | Proprietar și limită |
|---|---|
| URI-ul de bază API | Selectat explicit pe cerere; URI-ul global al consumatorului este păstrat |
| Configurare și token | Configurare Core comună; coordonează modificările concurente |
| Alte valori implicite REST Assured | Moștenite în continuare de la consumator, inclusiv calea de bază și autentificarea implicită |

requestWithoutAuth omite token-ul bearer configurat în ATF. Nu elimină
autentificarea sau antetele furnizate prin valorile implicite REST Assured ale consumatorului.
Construiește cererile după modificări deliberate ale configurării; această limită
nu oferă configurare izolată pe fir de execuție.

<a id="api-settings-and-wait-boundaries"></a>
## Setări API și limitele așteptării

Polling-ul citește timeout-ul efectiv la fiecare invocare. Timeout-urile invalide,
intervalele nepozitive și callback-urile nule sunt respinse înaintea observațiilor.
Somnul folosește bugetul monoton rămas; nu prelungește așteptarea cu intervalul complet.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Admit["Intrări"] -->|apelează| Observe["Răspuns"]
    Observe -->|compară| Match{"Potrivire?"}
    Match -->|da| Result["Observație"]
    Match -->|nu| Budget{"Timp rămas?"}
    Budget -->|nu| Result
    Budget -->|pauză limitată| Observe
```

<details>
<summary><strong>Legendă: observație, programare și acceptanță</strong></summary>

- Săgețile arată o invocare de polling.
- Helper-ul returnează ultima observație la expirarea bugetului; validatorul decide acceptanța.
- Un callback poate bloca, deci consumatorul limitează separat cererea de rețea sau procesul.

</details>

<details>
<summary><strong>Valori implicite din classpath și setări admise</strong></summary>

| Setare | Implicit | Admitere | Proprietar |
|---|---:|---|---|
| `api.wait.timeout.seconds` | `10` | `> 0` | [Polling](src/main/java/com/api/utils/WaitUtils.java) |
| `api.rate.limit.max.retries` | `2` | `>= 0` | [Reîncercări](src/main/java/com/api/client/ApiConfigKeys.java) |
| `api.rate.limit.retry.default.delay.seconds` | `5` | `> 0` | [Reîncercări](src/main/java/com/api/client/ApiConfigKeys.java) |
| `api.rate.limit.retry.max.delay.seconds` | `65` | `> 0` | [Reîncercări](src/main/java/com/api/client/ApiConfigKeys.java) |
| `console.details.enabled` | `true` | `true / false` | [Diagnostic](src/main/java/com/api/client/ApiConfigKeys.java) |

Tabelul este verificat față de cheile declarate în sursă și framework.properties
din Core. Proprietățile de sistem suprascriu configurarea comună. Când cheia API
de polling lipsește sau este goală, explicit.wait.seconds rămâne alias de
compatibilitate; fără ambele valori helper-ul folosește 10 secunde.

Duratele configurate pentru reîncercări sunt pozitive. Fabrica programatică de
opțiuni păstrează durata zero, dar respinge duratele nule și negative. Opțiunile
booleene acceptă true/false indiferent de majuscule; valorile greșite eșuează explicit.

</details>

<a id="retry-delay-contract"></a>
## Contractul întârzierii de reîncercare

[RetryAfterParser](src/main/java/com/api/client/RetryAfterParser.java) păstrează contractul numeric existent. Primul antet acceptat
nevid este autoritar; o valoare greșită folosește întârzierea implicită, fără
alegerea unui alias ulterior.

Secundele întregi pozitive sunt plafonate prin
maxRateLimitDelay. Valorile absente, nepozitive, prea mari numeric sau HTTP-date
folosesc defaultRateLimitDelay neschimbat, chiar dacă depășește plafonul antetului pozitiv.

Bugetul numără reîncercările după apelul inițial. Bugetul zero execută totuși
o dată. Expirarea sau încheierea transportului nu reprezintă o aserțiune business;
validatorii răspunsului decid dacă observația respectă contractul așteptat.

<a id="collection-validation"></a>
## Validarea colecțiilor

[ResponseValidator](src/main/java/com/api/validation/ResponseValidator.java) compară
observațiile individuale. [ApiContractValidator](src/main/java/com/api/validation/ApiContractValidator.java)
compune verificările pentru paginare și filtrare; consumatorul deține schema și așteptările.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Response["Răspuns"] -->|aplică| Contract["Contract"]
    Contract -->|compară| Body["Corp + antete"]
    Contract -->|verifică| Schema["Schemă"]
    Body -->|susține| Verdict["Verdict"]
    Schema -->|susține| Verdict
```

<details>
<summary><strong>Legendă: condiții independente și verdict</strong></summary>

- Săgețile arată responsabilitățile dovezii; fiecare compoziție păstrează propria ordine verificată.
- Corpul trebuie să fie un tablou JSON înaintea verificării dimensiunii; null, obiectele și scalarii nu sunt colecții goale.
- Comparațiile folosesc limitele, antetele și valorile declarate de apelant; schema stabilește separat câmpurile și tipurile admise.
- Raportarea păstrează diagnosticul, eroarea originală și cauza; fiecare pas deschis se închide după acceptare sau respingere.

</details>

| Observație | Contract existent | Dovada locală |
|---|---|---|
| Tablou gol | Dimensiunea zero este validă; o colecție obligatoriu nevidă îl respinge | Caz pozitiv și respingere precisă |
| JSON null sau alt tip JSON | Respingere explicită a formei | Cele trei verificări de colecție resping intrarea |
| Dimensiune, antete sau câmpuri neconforme | Comparare cu așteptarea independentă | Respingere la etapa corectă și control reparat |
| JSON malformat sau schemă absentă | Propagarea erorii originale | Tip, cauză, identitate și pași închiși |

[Contractul executabil](src/test/java/com/api/contract/ApiCollectionValidationContractTest.java)
folosește răspunsuri REST Assured în memorie, un observator de raportare și o
[schemă privată de test](src/test/resources/schemas/collection-contract.json).
Nu execută cereri HTTP.

Fixture-urile și schema rămân în verificarea modulului,
în afara JAR-ului de producție. [Acoperirea Java](../docs/quality/Test_Coverage.md)
completează revizia acestor oracole.

Lipsa tipului de conținut sau a antetelor de paginare oprește validarea înaintea
parsării corpului. Proiecția poate întoarce null pentru un câmp absent. Folosiți
proprietățile obligatorii din schemă pentru a distinge absența de un null permis explicit.

Verificările API acoperă antete de rată absente sau goale, stare ori mesaj greșit
și obiecte de eroare absente. Respingerea corpului produce o aserțiune la pasul
relevant și închide pasul de raportare.
[Verificările de respingere](src/test/java/com/api/contract/ApiResponseRejectionContractTest.java)

<a id="verification-packages"></a>
<details>
<summary><strong>Pachete de verificare și fixture-uri private</strong></summary>

Contractele locale existente stau sub com.api.contract, în afara JAR-ului de producție. Helperele și scenariile produsului rămân în atf-tests. Un framework extern consumă artefactele Core/API normale, fără clasificatorul de test Core.

Vezi [harta pachetelor de verificare](../docs/testing/Module_Test_Ownership.md#verification-package-map) pentru reguli, excepții exacte și obligațiile migrării.

</details>

<a id="verification"></a>
## Verificare

[Subsetul API existent](src/test/resources/suites/framework-api.xml) și contractele API locale implicite rulează în acest modul. Scenariile API ale aplicației rămân în atf-tests; [atf-governance](../atf-governance/README.md) verifică responsabilitatea surselor.

<details>
<summary><strong>Rulează împachetarea modulului și verificările API locale existente</strong></summary>

```powershell
mvn -B -ntp -pl atf-api -am -DskipTests package
mvn -B -ntp -pl atf-api -am "-Datf.api.suite=src/test/resources/suites/framework-api.xml" test
```

</details>

Contractele locale nu stabilesc autorizarea API la distanță sau scrierea în aplicație.
Vezi [Testare](../docs/testing/Testing.md) pentru selecție și limitele dovezilor.

Numele complet calificate se schimbă: actualizează importurile și recompilează consumatorul conform [migrării](../docs/testing/Module_Test_Ownership.md#java-package-migration). Construiește Core/API din același checkpoint validat; vezi [coerența artefactelor](../docs/testing/Module_Test_Ownership.md#coherent-artifact-versions).
