<a id="module-test-ownership-and-package-migration"></a>
# Responsabilitatea testelor pe module și migrarea pachetelor

<a id="responsibilities"></a>
## Responsabilități

- **Bibliotecile.** Își verifică propriile contracte în suitele lor.
- **Aplicația (`atf-tests`).** Deține utilitarele produsului, parcursurile
  existente și verificările selectorilor din paginile produsului.
- **Guvernanța.** Inspectează întregul reactor și deține verificarea registrului
  și comparațiile dintre furnizorii instalați.

În `main` și în `test`, codul aplicației aparține familiilor `com.api` sau
`com.ui`. [Harta pachetelor aplicației](../../atf-tests/README.md#package-map)
separă verificările produsului, parcursurile live existente și verificările selectorilor.

Pentru comparații, guvernanța încarcă ambele adaptoare, chiar dacă
verificările importă doar interfețe Core. Suita nativă a fiecărui furnizor
încarcă doar adaptorul propriu.

<a id="detailed-module--test-level-matrix"></a>
## Matrice detaliată modul × nivel de test

[Profilul local](../../config/atf-native-test-matrix.json) definește cazurile executabile marcate cu ✅. Citește rezultatele rulărilor în recipisele native.

| Modul Maven | Unitar | Componentă | Integrare | E2E | Limită principală de verificare |
|---|---|---|---|---|---|
| [`atf-core`](../../atf-core/pom.xml) | ✅ | ✅ | — | — | Registrul furnizorilor și ciclul de viață independent de randare. |
| [`atf-api`](../../atf-api/pom.xml) | — | ✅ | — | — | Contracte de transport și execuție locală prin suita API nativă. |
| [`atf-playwright`](../../atf-playwright/pom.xml) | — | ✅ | ✅ | — | Contractele furnizorului și trafic real în browser pe pagini locale. |
| [`atf-selenium`](../../atf-selenium/pom.xml) | — | ✅ | ✅ | — | Contractele furnizorului și trafic real în browser pe pagini locale. |
| [`atf-reporting`](../../atf-reporting/pom.xml) | — | ✅ | ✅ | — | Ajustarea Extent și auditul execuției față de inventarul nativ TestNG. |
| [`atf-governance`](../../atf-governance/pom.xml) | — | ✅ | — | — | Limitele surselor și decizii de guvernanță verificate independent. |
| [`atf-tests`](../../atf-tests/pom.xml) | — | ✅ | ✅ | ✅ | Contracte ale produsului, selectori în browser pe pagini locale și înregistrare explicită în aplicația publicată. |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Libraries["Contractele bibliotecilor"] -->|verifică| Owned["Suite deținute de module"]
    Application["Aplicație și verificări ale selectorilor produsului"] -->|verifică| Product["Selecții atf-tests"]
    Governance["Guvernanța reactorului"] -->|inspectează| Sources["Toate sursele și documentele"]
```

<details>
<summary><strong>Legendă: responsabilitatea verificării și dovada</strong></summary>

- Săgețile arată responsabilitatea verificării.
- Fiecare suită de bibliotecă protejează contractele declarate. Verificările de componentă ale produsului și cele ale selectorilor din pagini au subiecte distincte.
- Scenariile existente ale aplicației rămân selecții opționale explicite.

</details>

<a id="evidence-by-selection"></a>
## Dovezi pentru fiecare selecție

| Selecție | Unde o rulezi | Ce inspectezi |
|---|---|---|
| Unitar sau componentă | [Profilul local](Testing.md#standalone-selection-and-receipts) sau suita nativă a modulului | Cazul și verdictul din XML-ul Surefire original. Inspectează Extent dacă suita selectată publică un contract de raportare. |
| Integrare în browser | [Comenzile pentru browser](execution/Testing_Commands.md#selective-checks) ale modulului | Rezultatele native și orice raport produs de selecție. Asociază dovezile din browser cu același caz. |
| Parcurs în aplicația publicată | [Acceptanța aplicației](Testing.md#application-acceptance) cu o țintă explicită | Cazul, ținta și verdictul nativ. Consultă dovezile parcursului dacă au fost publicate. |
| Guvernanță bilingvă | [Calificarea perechii](../governance/Readme_Editions.md#paired-edition-qualification) | Cele două commituri, inventarul claselor și XML-ul original din recipisa de calificare. |

<a id="source-and-artifact-boundaries"></a>
## Limitele surselor și artefactelor

- **Modulele de execuție.** Pune codul de producție în `main` și verificările
  private în `test`. Ține fixture-urile lângă testele lor, în afara JAR-urilor de producție.
- **Aplicația.** Împachetează utilitarele produsului din `main`. Păstrează
  testele adnotate în `test`.
- **Guvernanța.** Împachetează regulile reutilizabile din `main`. Păstrează
  testele acestor reguli în `test`.

Raportarea folosește [fixture-uri care conțin doar metadate](#verification-package-map)
pentru gruparea pe pachete și etichetele semantice. La verificările Core,
etichetele de raport și de fixture aplică aceleași excluderi exacte pentru
spațiile de nume UI, API, raportare și guvernanță.

Core atașează clasificatorul `tests` la `process-test-classes`. Folosește
acest JAR doar ca `test-jar`, în scopul `test`. Păstrează Mockito în scopul `test`.

JAR-ul partajat oferă utilitare pentru căile către surse și pentru observații.
Core le partajează fără o dependență de guvernanță sau de aplicație.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Core["JAR-ul de producție Core"] -->|furnizează| Consumer["Consumator runtime"]
    Fixtures["Clasificatorul tests din Core"] -. scop test .-> Checks["Verificări deținute de module"]
    Checks -->|înregistrează| Results["Rezultate native originale"]
```

<details>
<summary><strong>Legendă: classpath pentru execuție și verificare</strong></summary>

- Săgeata continuă de execuție reprezintă o dependență normală de bibliotecă.
- Săgeata punctată există numai la verificare.
- JAR-ul de test partajat conține atât clasele de test Core, cât și fixture-uri; suitele explicite ale proprietarilor împiedică executarea implicită a acelor clase dependente în alt modul.

</details>

<a id="selection-and-reporting"></a>
## Selecție și raportare

**Alege suita.** Fiecare modul declară suita implicită și propria proprietate de
selecție. Rulează subseturile API și de raportare în modulele care le dețin.
Alege verificările în browser la nivelul adaptorului, al raportării sau al
selectorilor produsului.

**Citește rezultatul.** Buildul implicit din rădăcină rulează o singură dată
selecția locală a fiecărui proprietar și păstrează rezultatele pe module.
Profilul `aggregate` aparține raportării și publică Extent doar pentru selecția
locală a acestui modul. Pentru verdictul celorlalte module, citește rapoartele
Surefire originale.

Folosește [rețetele de execuție](execution/Testing_Commands.md) pentru selecțiile exacte.

<a id="verification-package-map"></a>
## Harta pachetelor de verificare

Numele pachetului descrie responsabilitatea. Setul de surse stabilește ce se publică și
ce se execută. Păstrează verificările private în familia de pachete a bibliotecii.

Testele furnizorilor pot rămâne în pachetul exact al implementării pentru
accesul `package-private`, fără să extindă API-ul.

| Proprietar | Pachete de verificare privată | Sursă reprezentativă |
|---|---|---|
| atf-core | com.support, com.ui neutru, com.reporting | [Contractul configurării](../../atf-core/src/test/java/com/support/config/ConfigManagerFileContractTest.java) |
| atf-api | com.api.contract | [Contractul execuției API](../../atf-api/src/test/java/com/api/contract/ApiCoreExecutionArchitectureContractTest.java) |
| atf-playwright | com.ui.engine.playwright | [Contractul furnizorului](../../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightProviderTest.java) |
| atf-selenium | com.ui.engine.selenium | [Contractul motorului intern](../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumEngineInternalContractTest.java) |
| atf-reporting | com.reporting.contract; com.reporting nativ | [Contractul publicării](../../atf-reporting/src/test/java/com/reporting/contract/regression/RuntimeAuditPublisherCoordinatorContractTest.java) |
| atf-governance | com.atf.governance și subgrupul ui | [Regula limitei UI](../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineBoundaryContractTest.java) |
| atf-tests | com.api.tests și com.ui.tests | [Harta pachetelor aplicației](../../atf-tests/README.md#package-map) |

**Fixture-urile raportării.** Raportarea deține subiecte API și UI care conțin
doar metadate. Ele permit verificarea grupării și a etichetelor fără importul
claselor de test adnotate din aplicație sau din API.

[UiReportSubject](../../atf-reporting/src/test/java/com/ui/tests/reporting/UiReportSubject.java)
este singura excepție UI din raportare. Reprezintă ciclul de viață UI și
păstrează spațiul de nume folosit la gruparea pe pachete. Nu conține teste
executabile. Excepția exclude alte clase UI și metodele adnotate.

**Fixture-urile Core.** O dependență de execuție obișnuită aduce JAR-ul de
producție. Fixture-urile private Core se livrează în clasificatorul `tests`.

- `VERIFICATION-NAMESPACE` verifică familia de pachete a modulului și respinge
  prefixele care doar seamănă cu cele permise.
- `TESTS-NAMESPACE` impune cele două familii ale aplicației.

Ambele diagnostice trimit aici pentru remediere. În timpul revizuirii,
verifică și proprietarul modulului, selecția suitei și clasele efectiv împachetate.

**Identitățile din rapoarte.** Etichetele curente recunosc subiectele API, UI, de
raportare și de suport aliniate. Acceptă și spațiile de nume istorice.
Metadatele sintetice au o identitate explicită în sursă. Păstrează înregistrările
native așa cum au fost capturate. Verificarea sursei rezolvă identitățile exacte
ale claselor, inclusiv când un prefix este vechi.

<a id="application-test-subjects"></a>
## Subiectele testelor aplicației

Conform `TEST-OWNER-001`, `atf-tests` deține verificările comportamentului
produsului. Un test adnotat trebuie să folosească un tip de model, pagină,
serviciu sau suport din setul de surse `main` al aplicației.

- Guvernanța respinge contractele care verifică doar frameworkul, chiar și după redenumire.
- Importurile nefolosite, comentariile și șirurile demonstrative nu stabilesc subiectul testului.
- Revizuiește ce demonstrează aserțiunile, pe lângă folosirea tipului din aplicație.

| Subiect | Proprietar | Verificare existentă |
|---|---|---|
| Acțiuni și audit neutru | Core | [Acțiuni](../../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java) |
| Locatori și răspunsuri Selenium | Selenium | [Browser](../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java) |
| Locatori și răspunsuri Playwright | Playwright | [Browser](../../atf-playwright/src/test/java/com/ui/engine/playwright/PlaywrightBrowserContractTest.java) |
| Compatibilitate și descoperire | Guvernanță | [Registru](../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineRegistryContractTest.java) |
| Selectori ai paginilor produsului | atf-tests | [Facturi](../../atf-tests/src/test/java/com/ui/tests/component/InvoiceSelectorContractTest.java) |

**Ciclul de viață API.** Păstrează aceste metode în `atf-tests`. Ele folosesc
GoRest și tipuri ale produsului.

**Inventarul browserului.** Din cele 11 invocări existente, 5 aparțin Selenium,
4 aparțin Playwright și 2 verifică selectorii produsului. Cele două metode
parametrizate au puncte de intrare în fiecare adaptor pentru aceleași scenarii.

**Inventarul curent.** 631 de metode la 122 de proprietari, inclusiv două
verificări noi de guvernanță și două privind durata de viață a fixture-urilor.

<a id="java-package-migration"></a>
## Migrarea pachetelor Java

| Spațiu de nume anterior | Spațiu de nume curent |
|---|---|
| com.ai.api.core | com.api |
| com.ai.ui.core | com.ui |
| com.ai.core.reporting | com.reporting |
| com.ai.core.support | com.support |
| com.ai.atf.core | com.atf |
| com.ai.atf.governance | com.atf.governance |

1. Folosește harta de mai sus pentru a elimina segmentele exacte `ai` și
   `core` din pachetele Java proprii, inclusiv din cele de suport imbricate.
2. Actualizează împreună importurile, numele de clase folosite prin reflecție,
   descriptorii de servicii și selecțiile explicite de teste. Păstrează numele
   simple publice ale claselor și comportamentul.
3. Recompilează consumatorii pentru noile nume complet calificate. Când
   actualizezi depozitul local al unui consumator extern, construiește și
   instalează Core și API din același reper calificat.

Folosește coordonatele Maven existente `com.ai:artifact:1.0.0` și contractele
existente ale cheilor de configurare.

**Reperul anterior de migrare.** Inventarul a înregistrat 585 de metode
existente. A preluat toate cele 561 de metode din inventarul precedent, cu
numele migrate, și a adăugat 24 de metode native existente. Cifrele descriu
inventarul. Funcționalitatea nouă de test și execuția E2E cer dovezi proprii.

**Rapoartele istorice.** Păstrează înregistrările originale așa cum au fost
capturate, inclusiv numele claselor și amprentele surselor. Componentele de
audit acceptă subiecte istorice sau curente coerente și resping identitățile amestecate.

<a id="coherent-artifact-versions"></a>
## Versiuni coerente ale artefactelor

- **Părintele și modulele.** Fiecare modul moștenește `com.ai:atf-parent` la
  versiunea declarată a reactorului. O versiune explicită a modulului trebuie
  să coincidă cu aceasta.
- **Dependențele interne.** Folosește versiunea gestionată, versiunea literală a
  reactorului, `project.version` sau `pom.version`. Aplică aceeași aliniere
  în gestionarea dependențelor și în profilurile inactive.
- **Fixture-urile Core.** Folosește clasificatorul `tests` din același reper
  cel mult o dată în fiecare context de dependențe. Verifică proprietarul și
  versiunea, inclusiv în scopul `test`.

| Verificare | Dovadă și limită |
|---|---|
| Guvernanța surselor | Respinge părinți/versiuni declarate nealiniate, inclusiv profiluri și dependențe gestionate |
| Împachetare | Inspectează JAR-urile reale de producție și test, inclusiv resursele împachetate |
| Consumator extern | Rezolvă fără părintele ATF și exercită conținutul efectiv Core/API |

**Verifică octeții rezolvați de un consumator extern.** Reconstruiește părintele,
Core și API dintr-un singur reper calificat. Compară conținutul rezolvat cu
pachetele acceptate, inclusiv când versiunile Maven coincid. Împachetarea cu
`skipTests` pregătește producătorul. Numără doar rulările de teste ca dovezi de execuție.

**Reperul stratului de validare.** Păstrează toate metodele anterioare și
adaugă patru metode API locale pentru contraexemple și o metodă de guvernanță.

Validatorii produsului și oracolele contractelor aparțin utilitarelor
aplicației din `main`. Cazurile adnotate dețin orchestrarea și dublurile
private ale motorului.
Vezi [limitele validării](../governance/guides/practices/Test_Design_Best_Practices.md#application-validation-layer).
