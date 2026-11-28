# atf-api

<a id="overview"></a>
## Prezentare generală

Bibliotecă REST API reutilizabilă: execuția cererilor, reîncercări limitate, aserțiuni
asupra răspunsurilor și ciclul de viață API. Coordonate: `com.ai:atf-api:1.0.0`;
pachetele sunt acum `com.api`. Comportamentul și numele simple ale claselor publice sunt păstrate.

```mermaid
flowchart LR
    Consumer["Verificări API ale consumatorului"] --> API["atf-api"]
    API --> HTTP["REST Assured"]
    API --> Core["Configurare Core și raportare neutră"]
```

<details>
<summary>Legendă: dependențe și limita reutilizării</summary>

Săgețile continue arată utilizarea bibliotecilor. API deține execuția HTTP și
contractele răspunsurilor; Core oferă configurarea și raportarea neutră. Adaptoarele
de browser și Extent sunt opțiuni independente. Endpoint-urile și datele de produs aparțin consumatorului.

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
<summary>Coordonatele dependenței</summary>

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

<a id="verification"></a>
## Verificare

[Subsetul API existent](src/test/resources/suites/framework-api.xml) și contractele API locale implicite rulează în acest modul. Scenariile API ale aplicației rămân în atf-tests; [atf-governance](../atf-governance/README.md) verifică responsabilitatea surselor.

<details>
<summary>Rulează împachetarea modulului și verificările API locale existente</summary>

```powershell
mvn -B -ntp -pl atf-api -am -DskipTests package
mvn -B -ntp -pl atf-api -am "-Datf.api.suite=src/test/resources/suites/framework-api.xml" test
```

</details>

Contractele locale nu stabilesc autorizarea API la distanță sau scrierea în aplicație.
Vezi [Testare](../docs/Testing.md) pentru selecție și limitele dovezilor.

Numele complet calificate se schimbă: actualizează importurile și recompilează consumatorul conform [migrării](../docs/Module_Test_Ownership.md#java-package-migration). Construiește Core/API din același checkpoint validat; vezi [coerența artefactelor](../docs/Module_Test_Ownership.md#coherent-artifact-versions).
