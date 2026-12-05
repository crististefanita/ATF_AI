# atf-selenium

Adaptorul Selenium implementează contractele UI din Core cu WebDriver și deține achiziția sesiunii Chrome. Consumatorii păstrează UIActions neutre și aleg acest furnizor înaintea pornirii ciclului de viață al browserului.

<a id="overview"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Contract |
|---|---|
| Rezultat | Sesiuni Chrome prin contractul UI neutru |
| Limita integrării | Core selectează furnizorul; adaptorul deține resursele WebDriver |
| Verificare | [Suita locală](src/test/resources/suites/framework-local.xml): Componentele furnizorului, motorului și rețelei; fără pornirea browserului |

<a id="module-technologies"></a>
<details>
<summary><strong>Tehnologii — roluri și scopuri Maven</strong></summary>

| Tehnologie | Rol în modul | Scop Maven |
|---|---|---|
| [Core](../atf-core/README.md) | Contracte neutre, configurare și ciclu de viață | `compile` |
| Selenium Java | Implementarea WebDriver și a sesiunii Chrome | `compile` |
| Gson | JSON pentru dovezile de rețea | `compile` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Helpere private partajate pentru verificare | `test` |
| Mockito | Înlocuirea izolată a colaboratorilor în testele proprii | `test` |

`compile` oferă API-uri de compilare și execuție; `runtime` adaugă implementarea la execuție. `provided` este suport de compilare, iar `test` rămâne în verificarea privată a modulului. [POM-ul modulului](pom.xml) deține declarațiile directe și versiunile moștenite; dependențele tranzitive nu sunt duplicate în tabel.

Coordonate: `com.ai:atf-selenium:1.0.0`. [Părintele](../pom.xml) stabilește ținta Java 11.

</details>

<a id="module-boundary"></a>
### Granița modulului

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Lifecycle["Ciclu de viață Core UI"] -. descoperire .-> Provider["Furnizor"]
    Provider -->|furnizează| Engine["Motor"]
    Actions["UIActions neutre"] -->|deleagă| Engine
    Engine -->|deține| Session["Sesiune Chrome"]
```

<details>
<summary><strong>Legendă: selecție și responsabilitatea sesiunii</strong></summary>

- Ciclul de viață Core folosește UIEngineFactory și registrul pentru selecția prin ServiceLoader; săgeata punctată comprimă această descoperire.
- Furnizorul creează motorul Selenium, iar UIActions îl folosește prin contractul neutru.
- Motorul deține sesiunea; tipurile SDK rămân în adaptor.

</details>

<a id="ownership-and-entry-points"></a>
## Responsabilități și puncte de intrare

[Pachetul motorului Selenium](src/main/java/com/ui/engine/selenium)
gestionează ciclul de viață WebDriver, acțiunile și citirile elementelor, traducerea
selectorilor, capturile de ecran, zoomul și dovezile de rețea. Modulul înregistrează
UiEngineProvider prin ServiceLoader.

[Furnizorul](src/main/java/com/ui/engine/selenium/SeleniumProvider.java)
creează [motorul](src/main/java/com/ui/engine/selenium/SeleniumEngine.java);
[sesiunea de browser](src/main/java/com/ui/engine/selenium/SeleniumBrowserSession.java)
deleagă crearea ChromeDriver către fabrica de drivere a adaptorului.


<a id="dependencies-and-configuration"></a>
## Dependențe și configurație

[Setările Core](../atf-core/src/main/resources/framework.properties) comune controlează
execuția fără interfață vizibilă, dimensiunea ferestrei, zoomul, așteptările și capturile.
[SeleniumChromeDriverFactory](src/main/java/com/ui/engine/selenium/SeleniumChromeDriverFactory.java)
preferă un `webdriver.chrome.driver` explicit, apoi o cale utilizabilă către driverul din
cache, apoi Selenium Manager. Leagă dovezile de acceptanță browser/driver de
versiunile instalate efectiv.

<a id="consumer-example"></a>
## Exemplu pentru consumator

Instalează `com.ai:atf-selenium:1.0.0` în proiectul consumator; Core este tranzitiv.
Adaugă `com.ai:atf-reporting:1.0.0` când sunt necesare dovezi publicate în rapoarte.
Configurează consumatorul înainte de pornirea TestNG:

<details>
<summary><strong>Configurația completă și exemplul de consumator</strong></summary>

```properties example
ui.engine=selenium
ui.headless=true
ui.wait.timeout.seconds=8
```

Aceasta este o clasă ilustrativă completă pentru consumator, nu o selecție de teste din depozit.
Folosește acțiunile neutre Core și un fixture local de date:

```java compile
import com.ui.runtime.BaseTestUI;
import com.ui.runtime.DriverManager;
import com.ui.support.actions.UIActions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class SeleniumUiExampleTest extends BaseTestUI {
    @Test
    public void displaysTheEnteredName() {
        String html = "<!doctype html><html lang='en'><body>"
                + "<label for='name'>Name</label><input id='name'>"
                + "<button id='show' onclick=\"document.getElementById('result').textContent="
                + "document.getElementById('name').value\">Show name</button>"
                + "<p id='result' aria-live='polite'></p></body></html>";
        String page = "data:text/html;charset=UTF-8,"
                + URLEncoder.encode(html, StandardCharsets.UTF_8).replace("+", "%20");
        DriverManager.getEngine().open(page);
        UIActions.type("#name", "Name input", "Reader");
        UIActions.click("#show", "Show name");
        Assert.assertEquals(UIActions.getText("#result", "Displayed name"), "Reader");
    }
}
```

Metodele moștenite creează și închid sesiunea de browser asociată firului de execuție.
Codul de acțiuni și aserțiuni este comun cu [exemplul Playwright](../atf-playwright/README.md#consumer-example);
furnizorul instalat și setarea `ui.engine` de dinaintea inițializării selectează adaptorul.

</details>

<a id="acquisition-failure-and-cleanup"></a>
## Eșecul achiziției și curățarea

După achiziția driverului, orice eșec al timeout-urilor, ferestrei sau verificării
ferestrelor inițiale închide exact acel driver. Un factory eșuat nu furnizează un
driver de închis. Păstrează RuntimeException sau Error original și atașează eșecul
distinct al închiderii ca dovadă suprimată; un eșec nu se poate suprima pe sine.

[Testul existent al furnizorului](src/test/java/com/ui/engine/selenium/SeleniumProviderTest.java)
injectează factory-ul și colaboratorii driverului fără pornirea Chrome. Succesul
folosește și închide același driver deținut. Compatibilitatea browser/driver reală
își păstrează limita separată de acceptanță nativă.

<a id="verification-packages"></a>
<details>
<summary><strong>Pachete de verificare și fixture-uri private</strong></summary>

Contractele furnizorului, observațiilor, rețelei și motorului intern folosesc com.ui.engine.selenium și subpachetele sale. Rămân teste private; comparațiile între furnizori aparțin guvernanței.

Vezi [harta pachetelor de verificare](../docs/testing/Module_Test_Ownership.md#verification-package-map) pentru reguli, excepții exacte și obligațiile migrării.

</details>

<a id="verification"></a>
## Verificare

Dintr-o copie izolată a reactorului:

<details>
<summary><strong>Rulează comenzile: Verificare</strong></summary>

```powershell
mvn -B -ntp -pl atf-selenium -am test
mvn -B -ntp -pl atf-selenium -am "-Dtest=SeleniumBrowserContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

Selecția implicită verifică furnizorul fără pornirea browser-ului.

Clasa browser proprie păstrează verificările existente de locatori și răspunsuri
reale pentru Selenium. Celălalt adaptor are clasa și selecția sa.
Urmează [pregătirea browser-ului](../docs/testing/execution/Testing_Commands.md#browser-preparation-and-checks).

Verificările de capturi și publicare rămân la Reporting.

| Comportament | Sursă executabilă existentă |
|---|---|
| Locatori, metodă/stare/corp din răspunsul local real și nepotriviri cu așteptare limitată | [Contracte de paritate pentru locatori și rețea](src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java) |
| Capturi de browser și setări ale ferestrei | [Contracte de verificare rapidă a capturilor](../atf-reporting/src/test/java/com/reporting/contract/screenshot/UiEngineScreenshotSmokeTest.java) |
| Ciclul capturii finale și al atașamentelor din rapoarte | [Contractele capturii finale](../atf-reporting/src/test/java/com/reporting/contract/screenshot/FinalUiScreenshotContractTest.java) |

Identificatorii din surse, comentariile, jurnalele și mesajele aserțiunilor **TREBUIE să fie în engleză**.
Documentația canonică este în engleză; traducerile README în română urmează
[contractul edițiilor](../docs/governance/Readme_Editions.md). Urmează [politica pentru cod și documentație](../docs/governance/Code_And_Documentation_Policy.md)
și [cazurile de regresie ale scanerului de surse](../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java).

[Matricea menținută browser/driver/CDP](../docs/testing/execution/Testing_Commands.md#selenium-pinned-manager-route)
definește versiunile exacte și pregătirea portabilă. Folosește ruta Manager existentă,
cu un browser selectat explicit și un cache ATF de rezervă, separat și gol;
un driver explicit sau din cache poate ocoli altfel selecția browserului făcută de Manager.
Calificarea istorică rămâne în [artefactele de revizie](../docs/quality/Review_Evidence.md#retained-snapshots);
pregătirea și alegerea versiunilor aparțin matricei de mai sus.
