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
    API -->|folosește| HTTP["REST Assured"]
    API -->|folosește| Core["Contracte Core"]
```

<details>
<summary><strong>Legendă — limita reutilizării API</strong></summary>

- Biblioteca execută HTTP prin REST Assured și folosește configurația și raportarea Core.
- Consumatorii definesc destinațiile, autorizarea și rezultatele așteptate.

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

Asigură artefactele calificate pentru părinte, Core și API în depozitul Maven
al consumatorului. Adaugă dependența de mai jos frameworkului Java de testare
al consumatorului. Maven rezolvă tranzitiv Core.

Adaugă `atf-reporting` pentru raportare HTML.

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

Folosește [configurația comună](../atf-core/README.md#configuration) cu
propriile endpoint-uri și date. Găsești exemple în
[sursele main din atf-tests](../atf-tests/src/main/java/com/api/support).
Trimite răspunsul final către validatori pentru a decide acceptanța de business.

Pentru TestNG, BaseTestAPI oferă hook-urile existente pentru ciclul de viață.
În alt mediu de testare, reutilizează clientul și validatorii și gestionează
acolo ciclul lor de viață.

- Folosește ApiActions pentru un apel HTTP complet, cu pas de raportare.
  Acesta consemnează încheierea transportului. Validatorii răspunsului decid
  acceptanța.
- Pentru a folosi direct ApiRequestExecutor, deschide un pas activ prin
  ApiExecutionReporter. Marchează pasul ca reușit sau eșuat și păstrează
  excepția originală în caz de eșec. Executorul poate rula și în afara TestNG.

<a id="request-target-isolation"></a>
## Izolarea țintei cererii

ApiClient.init validează base.url.api și lasă RestAssured.baseURI intact.
Fiecare specificație nouă de cerere citește ținta configurată la acel moment.
O specificație existentă păstrează ținta cu care a fost creată.

| Stare | Proprietar și limită |
|---|---|
| URI-ul de bază API | Selectat explicit pe cerere; URI-ul global al consumatorului este păstrat |
| Configurare și token | Configurare Core comună; coordonează modificările concurente |
| Alte valori implicite REST Assured | Moștenite în continuare de la consumator, inclusiv calea de bază și autentificarea implicită |

Construiește specificații noi după o modificare deliberată a configurației.
Configurația este comună firelor de execuție, așa că coordonează
actualizările.

Metoda requestWithoutAuth omite tokenul bearer al ATF.
Autentificarea și antetele implicite REST Assured ale consumatorului se aplică
în continuare.

<a id="api-settings-and-wait-boundaries"></a>
## Setări API și limitele așteptării

Polling-ul citește timeout-ul efectiv la fiecare invocare. Timeout-urile invalide,
intervalele nepozitive și callback-urile nule sunt respinse înaintea observațiilor.
Somnul folosește bugetul monoton rămas; nu prelungește așteptarea cu intervalul complet.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Observe["Citește răspunsul"] -->|compară| Match{"Corespunde?"}
    Match -->|da| Result["Ultimul răspuns"]
    Match -->|nu| Budget{"Timp rămas?"}
    Budget -->|nu| Result
    Budget -->|pauză limitată| Observe
```

<details>
<summary><strong>Legendă — interogare și acceptanță</strong></summary>

- Interogarea repetată întoarce ultima observație la potrivire sau epuizarea bugetului.
- Validatorul decide acceptanța. Apelantul configurează termenele operațiilor blocante.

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

[RetryAfterParser](src/main/java/com/api/client/retry/RetryAfterParser.java)
folosește primul antet acceptat cu o valoare care conține text. O valoare
invalidă în acel antet activează întârzierea de rezervă configurată și
încheie selecția.

- Pentru secunde întregi pozitive, limitează întârzierea la maxRateLimitDelay.
- Pentru o valoare absentă, nepozitivă, peste limita numerică sau în format
  HTTP-date, folosește defaultRateLimitDelay fără ajustare. Întârzierea de
  rezervă poate depăși plafonul aplicat valorii pozitive din antet.

Bugetul numără reîncercările după apelul inițial. La buget zero, apelul
rulează o dată. Folosește validatorii răspunsului pentru a stabili dacă
observația îndeplinește așteptarea de business la încheierea
transportului sau la expirarea bugetului.

<a id="collection-validation"></a>
## Validarea colecțiilor

[ResponseValidator](src/main/java/com/api/validation/ResponseValidator.java) compară
observațiile individuale. [ApiContractValidator](src/main/java/com/api/validation/ApiContractValidator.java)
compune verificările pentru paginare și filtrare; consumatorul deține schema și așteptările.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Response["Răspuns"] -->|furnizează| Check["Validator"]
    Check -->|compară| Body["Corp și antete"]
    Check -->|verifică| Schema["Schemă"]
    Body -->|contribuie| Verdict["Verdict"]
    Schema -->|contribuie| Verdict
```

<details>
<summary><strong>Legendă — dovada pentru colecții</strong></summary>

- Comparațiile folosesc așteptările apelantului. Schema verifică separat cerințele pentru câmpuri și tipuri.
- Validatorul verifică forma de tablou înaintea dimensiunii. Fiecare contract compus își păstrează ordinea verificată.
- Raportul păstrează cauza eșecului și închide fiecare pas deschis.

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

Folosește prima comandă pentru a împacheta modulul fără a rula teste.
Folosește-o pe a doua pentru a rula
[subsetul API existent](src/test/resources/suites/framework-api.xml).
Selecția implicită de testare a modulului rulează și contractele API locale.

<details>
<summary><strong>Rulează împachetarea modulului și verificările API locale existente</strong></summary>

```powershell
mvn -B -ntp -pl atf-api -am -DskipTests package
mvn -B -ntp -pl atf-api -am "-Datf.api.suite=src/test/resources/suites/framework-api.xml" test
```

</details>

Folosește contractele locale pentru a verifica biblioteca. Scenariile API
ale aplicației aparțin modulului atf-tests. Verifică autorizarea la distanță
și scrierile în aplicație în afara contractelor frameworkului.

[atf-governance](../atf-governance/README.md) verifică modulul responsabil
pentru fiecare sursă. Consultă [testarea](../docs/testing/Testing.md) pentru
selecție și limitele dovezilor.

Actualizează importurile la noile nume complet calificate și recompilează
consumatorul după [ghidul de migrare](../docs/testing/Module_Test_Ownership.md#java-package-migration).
Construiește Core și API din aceeași revizie calificată. Vezi
[coerența artefactelor](../docs/testing/Module_Test_Ownership.md#coherent-artifact-versions).
