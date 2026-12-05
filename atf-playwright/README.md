# atf-playwright

Adaptorul Playwright implementează contractele UI din Core cu Playwright. Consumatorii păstrează UIActions neutre și aleg acest furnizor înaintea pornirii ciclului de viață al browserului.

<a id="overview"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Decizie | Contract |
|---|---|
| Rezultat | Sesiuni Playwright prin contractul UI neutru |
| Limita integrării | Selectează furnizorul înainte ca Core să pornească sesiunea clasei |
| Verificare | [Suita locală](src/test/resources/suites/framework-local.xml): Achiziție, eliberare și observații; fără pornirea browserului |

<a id="module-technologies"></a>
<details>
<summary><strong>Tehnologii — roluri și scopuri Maven</strong></summary>

| Tehnologie | Rol în modul | Scop Maven |
|---|---|---|
| [Core](../atf-core/README.md) | Contracte neutre, configurare și ciclu de viață | `compile` |
| Playwright | Sesiuni de browser, acțiuni și observații | `compile` |
| [Core fixtures](../docs/testing/Module_Test_Ownership.md) | Helpere private partajate pentru verificare | `test` |
| Mockito | Înlocuirea izolată a colaboratorilor în testele proprii | `test` |

`compile` oferă API-uri de compilare și execuție; `runtime` adaugă implementarea la execuție. `provided` este suport de compilare, iar `test` rămâne în verificarea privată a modulului. [POM-ul modulului](pom.xml) deține declarațiile directe și versiunile moștenite; dependențele tranzitive nu sunt duplicate în tabel.

Coordonate: `com.ai:atf-playwright:1.0.0`. [Părintele](../pom.xml) stabilește ținta Java 11.

</details>

<a id="module-boundary"></a>
### Granița modulului

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Lifecycle["Ciclu de viață Core UI"] -. descoperire .-> Provider["Furnizor"]
    Provider -->|furnizează| Engine["Motor"]
    Actions["UIActions neutre"] -->|deleagă| Engine
    Engine -->|deține| Session["Sesiune de browser"]
```

<details>
<summary><strong>Legendă: selecție și responsabilitatea sesiunii</strong></summary>

- Ciclul de viață Core folosește UIEngineFactory și registrul pentru selecția prin ServiceLoader; săgeata punctată comprimă această descoperire.
- Furnizorul creează motorul Playwright, iar UIActions îl folosește prin contractul neutru.
- Motorul deține sesiunea; tipurile SDK rămân în adaptor.

</details>

<a id="ownership-and-entry-points"></a>
## Responsabilități și puncte de intrare

[Pachetul motorului Playwright](src/main/java/com/ui/engine/playwright)
gestionează ciclul de viață browser/context/pagină, acțiunile și citirile elementelor,
traducerea locatorilor, capturile de ecran, zoomul și dovezile de rețea. Modulul
înregistrează UiEngineProvider prin ServiceLoader.

[Furnizorul](src/main/java/com/ui/engine/playwright/PlaywrightProvider.java)
creează [motorul](src/main/java/com/ui/engine/playwright/PlaywrightEngine.java);
[sesiunea de browser](src/main/java/com/ui/engine/playwright/PlaywrightBrowserSession.java)
gestionează crearea și închiderea browserului, contextului și paginii Playwright.


<a id="dependencies-and-configuration"></a>
## Dependențe și configurație

[Valorile implicite Core](../atf-core/src/main/resources/framework.properties) selectează Playwright cu execuție fără interfață vizibilă.

- Cheile UI comune controlează dimensiunea ferestrei, zoomul, așteptările și capturile.
- PLAYWRIGHT_BROWSERS_PATH poate selecta un cache extern pentru browsere.
- Pentru pregătirea menținută, folosește Node inclus în SDK.

<a id="consumer-example"></a>
## Exemplu pentru consumator

Instalează `com.ai:atf-playwright:1.0.0` în proiectul consumator; acesta aduce Core
tranzitiv. Raportarea este opțională și provine din `com.ai:atf-reporting:1.0.0`.
Configurează consumatorul înainte de pornirea TestNG, prin fișierul său de configurație
sau prin proprietăți JVM echivalente:

<details>
<summary><strong>Configurația completă și exemplul de consumator</strong></summary>

```properties example
ui.engine=playwright
ui.headless=true
ui.wait.timeout.seconds=8
```

Această clasă ilustrativă completă aparține proiectului consumator. Nu reprezintă
o selecție de teste din depozit. Folosește API-ul neutru și o pagină locală de date,
fără dependență de o aplicație publică:

```java compile
import com.ui.runtime.BaseTestUI;
import com.ui.runtime.DriverManager;
import com.ui.support.actions.UIActions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class PlaywrightUiExampleTest extends BaseTestUI {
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

BaseTestUI gestionează metodele sesiunii la nivel de clasă. Setează motorul înainte
de inițializare, nu după pornirea unei metode de test. Același cod de acțiuni și
aserțiuni funcționează și cu [configurația Selenium](../atf-selenium/README.md#consumer-example).

</details>

<a id="acquisition-failure-and-cleanup"></a>
## Eșecul achiziției și curățarea

Dacă lansarea, crearea contextului/paginii sau configurarea ferestrei eșuează,
eliberează numai resursele achiziționate, în ordine inversă. Contextul persistent
deține browserul; închide contextul și Playwright, apoi elimină profilul temporar.
Păstrează eșecul original și cauzele distincte de curățare ca excepții suprimate.

[Testul existent al furnizorului](src/test/java/com/ui/engine/playwright/PlaywrightProviderTest.java)
folosește o injecție de achiziție locală pachetului pentru succes, RuntimeException,
Error și eșecuri de curățare, fără pornirea browserului. Închiderea normală păstrează
primul eșec și continuă eliberarea celorlalte resurse. Terminarea proceselor reale
își păstrează limita separată de dovezi native de browser.

<a id="verification-packages"></a>
<details>
<summary><strong>Pachete de verificare și fixture-uri private</strong></summary>

Contractele furnizorului rămân sub com.ui.engine.playwright, lângă namespace-ul implementării. Accesul actual în pachet este intenționat; fixture-urile nu lărgesc API-ul runtime public.

Vezi [harta pachetelor de verificare](../docs/testing/Module_Test_Ownership.md#verification-package-map) pentru reguli, excepții exacte și obligațiile migrării.

</details>

<a id="verification"></a>
## Verificare

Dintr-o copie izolată a reactorului:

<details>
<summary><strong>Rulează comenzile: Verificare</strong></summary>

```powershell
mvn -B -ntp -pl atf-playwright -am test
mvn -B -ntp -pl atf-playwright -am "-Dtest=PlaywrightBrowserContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

Selecția implicită verifică furnizorul fără pornirea browser-ului.

Clasa browser proprie păstrează verificările existente de locatori și răspunsuri
reale pentru Playwright. Celălalt adaptor are clasa și selecția sa.
Urmează [pregătirea browser-ului](../docs/testing/execution/Testing_Commands.md#browser-preparation-and-checks).

Verificările de capturi și publicare rămân la Reporting.

| Comportament | Sursă executabilă existentă |
|---|---|
| Locatori, cerere/răspuns local observat și potrivirea negativă a răspunsurilor | [Contracte de paritate pentru locatori și rețea](src/test/java/com/ui/engine/playwright/PlaywrightBrowserContractTest.java) |
| Capturi de browser și comportamentul ferestrei configurate | [Contracte de verificare rapidă a capturilor](../atf-reporting/src/test/java/com/reporting/contract/screenshot/UiEngineScreenshotSmokeTest.java) |
| Ciclul capturilor și al atașamentelor din rapoarte | [Contractele capturii finale](../atf-reporting/src/test/java/com/reporting/contract/screenshot/FinalUiScreenshotContractTest.java) |

Identificatorii, comentariile, jurnalele și mesajele aserțiunilor **TREBUIE să fie în engleză**.
Documentația canonică este în engleză; traducerile README în română urmează
[contractul edițiilor](../docs/governance/Readme_Editions.md). Aplică [politica pentru cod și documentație](../docs/governance/Code_And_Documentation_Policy.md)
și păstrează [fixture-uri relevante ale scanerului](../atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java).
