<a id="living-architecture"></a>
<a id="living-architecture-ui-and-api-contracts"></a>
# Arhitectura vie: contracte UI și API

Acest ghid păstrează principiile utile ale arhitecturii v1.0 și le raportează
la codul modular actual: configurație, observații, validări și dovezi.
[Versiunea HTML](Living_Architecture_UI_API_doc_v1_0.html) are același conținut;
Markdown este sursa canonică, identificată în HTML prin amprenta SHA-256.

<a id="1-responsibilities-and-owner-guides"></a>
## 1) Responsabilități și ghiduri

Șapte module Maven separă contractele comune, execuția REST, cele două adaptoare
UI, raportarea, guvernanța și testele aplicației. Pachetele publice urmează
responsabilitățile: `com.support`, `com.ui`, `com.api`, `com.reporting` și
`com.atf.governance`. [Arhitectura](architecture/Architecture.md) deține harta dependențelor.

| Întrebarea cititorului | Ghid responsabil |
|---|---|
| Ce bibliotecă pot reutiliza? | [Module și limite](architecture/Architecture.md) |
| Ce dovedește o selecție de teste? | [Strategia de testare](testing/Testing.md) |
| Unde găsesc comenzile și pregătirea browserului? | [Rețete de execuție](testing/execution/Testing_Commands.md) |
| Cum separ fluxurile de validări? | [Proiectarea testelor](governance/guides/practices/Test_Design_Best_Practices.md) |
| Cine păstrează rapoartele și rezultatele? | [Publicarea rapoartelor](../artifacts/reports/README.md) |
| Ce obligații rămân neînchise? | [Feedback](feedback/README.md) și matricea de principii de mai jos |

Ghidurile modulelor dețin detaliile implementării. Atlasul documentar rămâne
în afara reactorului Maven; acest document nu este Atlas și nu atestă o execuție nouă.

<a id="configuration"></a>
<a id="2-configuration-before-resource-acquisition"></a>
## 2) Configurație înainte de alocarea resurselor

- [ConfigManager](../atf-core/src/main/java/com/support/config/ConfigManager.java)
  încarcă `framework.properties` din classpath sau fișierul explicit selectat
  prin proprietatea JVM cu același nume. Proprietățile JVM individuale au precedență.
- Accesul obligatoriu folosește `require(key)`; accesul opțional folosește
  `get(key, default)`. Opțiunile tipizate dețin parsarea și validarea.
- [Core](../atf-core/README.md#validated-ui-configuration-and-cleanup) validează
  opțiunile UI înainte de achiziția furnizorului. Selecția invalidă sau ambiguă
  nu autorizează schimbarea tacită a motorului.
- Căile provin din rădăcina reactorului, resursele împachetate sau intrările
  explicite ale apelantului; exemplele nu presupun o locație de pe calculatorul autorului.

Valorile efective aparțin [fișierului de configurație](../atf-core/src/main/resources/framework.properties).
[Ghidul API](../atf-api/README.md) explică autentificarea, interogarea repetată și
reîncercările; [ghidul raportării](../atf-reporting/README.md) explică Extent opțional.
Nu duplicăm aceste cataloage aici. `BaseTestAPI` sare pregătirea pentru scrieri
când tokenul lipsește; un SKIP nu dovedește acceptanța aplicației.

<details>
<summary><strong>Valori implicite selectate, verificate față de configurația împachetată</strong></summary>

Fișierul complet și responsabilii opțiunilor tipizate definesc contractul.
Aceste valori literale sunt un eșantion verificat în sursă, nu dovezi de execuție.

```properties defaults
ui.engine=playwright
ui.headless=true
ui.wait.timeout.seconds=20
api.wait.timeout.seconds=10
api.rate.limit.max.retries=2
auth.token=
reporting.engine=extent
reports.dir=target/reports
```

</details>

<a id="ui-execution"></a>
<a id="3-ui-action-observation-validation"></a>
## 3) UI: acțiune, observație, validare

Fluxurile aplicației folosesc UIActions. Furnizorul selectat execută operația;
validarea compară starea observată cu o așteptare independentă.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Flow["Flux"] -->|apelează| Actions["UIActions"]
    Actions -->|deleagă| Engine["UIEngine"]
    Engine -->|citește| State["Stare"]
    State -->|intră în| Validate["Validare"]
```

<details>
<summary><strong>Legendă: apeluri UI și responsabilitatea verdictului</strong></summary>

- Săgețile arată delegarea și trecerea observației către validare, nu dependențele Maven.
- UIEngine reprezintă furnizorul Playwright sau Selenium; paginile și regulile aplicației rămân la consumator.
- UIActions înregistrează acțiunea; validarea deține comparația așteptat/observat și verdictul de afaceri.
- Configurația, pregătirea și raportarea sunt omise pentru a păstra întrebarea diagramei clară.

</details>

| Decizie | Contract actual |
|---|---|
| Așteptare UI | Selenium folosește așteptarea fațadei; Playwright declară auto-wait nativ |
| Observarea unei condiții | WaitUtils delimitează așteptarea; acțiunea sau validarea deține FAIL |
| Respingere așteptată | Testul trece numai dacă respingerea este observată independent |
| Ciclul browserului | BaseTestUI deține motorul pe clasă și închiderea always-run |
| Paritate între motoare | Aceleași 16 metode sunt selectate; fiecare motor necesită rezultate native proprii |

Locatorii descriu elemente observabile; un ID construit nu dovedește o stare
persistată. Valorile etichetate parolă/secret se raportează ca `[REDACTED]`,
dar valoarea originală ajunge la browser. Clasificarea nu curăță câmpuri arbitrare
sau textul excepțiilor SDK; revizuiți dovezile generate.

<a id="api-execution"></a>
<a id="4-api-transport-separate-from-acceptance"></a>
## 4) API: transport separat de acceptanță

Serviciul deține calea relativă; ApiActions încadrează apelul, politica de
reîncercare și detaliile, iar ApiClient execută cererea. Validatorul primește
răspunsul real, fără să derive rezultatul așteptat din cererea trimisă.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Steps["Pași"] -->|coordonează| Service["Serviciu"]
    Service -->|apelează| HTTP["Apel HTTP"]
    HTTP -->|returnează| Response["Răspuns"]
    Response -->|intră în| Validate["Validator"]
```

<details>
<summary><strong>Legendă: răspuns HTTP și acceptanța aplicației</strong></summary>

- Săgețile urmăresc coordonarea și răspunsul observat; execuția HTTP grupează ApiActions și ApiClient.
- Serviciile și modelele aplicației aparțin consumatorului; atf-api rămâne reutilizabil fără un browser.
- Sosirea răspunsului nu dovedește conținutul corect: validatorul compară statusul, schema sau valorile așteptate.
- Autentificarea, interogarea repetată și curățarea au limite proprii și nu sunt ramuri ascunse în această diagramă.

</details>

- Interogarea repetată și reîncercarea după limitarea ratei au politici distincte;
  expirarea nu este succes, iar repetarea unei scrieri nu dovedește siguranța sa.
- Contraexemplele de autentificare și payload rămân explicite; nu le înlocuiți
  cu date valide doar pentru a obține un rezultat verde.
- Fabricile de date evită coliziunile; fixture-urile declară durata de viață și
  curățarea. Înregistrarea reușită nu dovedește ștergerea ulterioară.

<a id="reporting"></a>
<a id="5-auditable-steps-and-outcome-truth"></a>
## 5) Pași auditabili și adevărul rezultatului

TestNG deține rezultatul testului. Ascultătorul Core deleagă ciclul raportării
către backend; atf-reporting deține implementarea Extent, sesiunile, atașamentele
și finalizarea. Pașii aplicației nu controlează start/end/flush.

- StepLogger cere un pas activ pentru detalii și verdict; domeniile imbricate
  revin la părintele lor. Închiderea unui StepScope nefinalizat nu implică PASS.
- Acțiunea înregistrează intenția și observația tehnică; pasul Validate explică
  așteptarea, valoarea observată și aserțiunea. Nu deduceți succesul dintr-o captură.
- Eșecul original rămâne vizibil; capturile la eșec și cele ale stării finale
  au roluri distincte. Absența unui atașament nu schimbă verdictul.
- Core poate funcționa fără backend. Un furnizor absent, o configurație invalidă
  și un diagnostic de adaptor nu reprezintă aceeași situație.

[Raportarea](../atf-reporting/README.md) deține contractul de publicare;
[rapoartele păstrate](../artifacts/reports/README.md) leagă cititorul Extent de
sursele executate, selecție și XML-ul nativ. Inspecția sursei nu este acceptanță live.

<a id="canonical-rules"></a>
<a id="6-retained-principles-and-explicit-limits"></a>
## 6) Principii păstrate și limite explicite

`MAINTAINED` identifică un responsabil actual și o verificare existentă;
nu declară execuție sau acoperire completă. `PARTIAL` păstrează o obligație neîndeplinită.
**LD-11 rămâne PARTIAL:** `ACCOUNT_DELETION_NOT_IMPLEMENTED`; testele demo
creează conturi fără ștergere. Reorganizarea documentației nu închide această limită.

<a id="retained-principles"></a>
<a id="the-twelve-principles-and-their-checks"></a>
### Cele douăsprezece principii și verificările lor

<details>
<summary><strong>Matricea principiilor: implementare, verificare și limita dovezii</strong></summary>

| ID | Intenție păstrată | Implementare | Verificări existente | Stare | Limitele dovezii |
|---|---|---|---|---|---|
| LD-01 | Un singur responsabil al configurației; acces tipizat obligatoriu/opțional. | [ConfigManager](../atf-core/src/main/java/com/support/config/ConfigManager.java) | [Încărcarea configurației](../atf-core/src/test/java/com/support/config/ConfigManagerFileContractTest.java) | MAINTAINED | Precedența și validarea aparțin sursei; acreditările apelantului și disponibilitatea mediului rămân separate. |
| LD-02 | Aplicația folosește UIActions; motoarele furnizorilor dețin capabilități, nu decizii de afaceri. | [UIActions](../atf-core/src/main/java/com/ui/support/actions/UIActions.java) | [Delegarea motorului](../atf-core/src/test/java/com/ui/contract/UiEngineDelegationContractTest.java) | MAINTAINED | Testele tehnice ale motorului pot apela direct interfața; scenariile aplicației nu se pot ramifica după SDK-ul furnizorului. |
| LD-03 | Selenium folosește așteptări prin fațadă; Playwright oferă așteptare automată nativă. | [UiActionWait](../atf-core/src/main/java/com/ui/support/actions/UiActionWait.java) | [Paritatea acțiunilor și intrărilor](../atf-core/src/test/java/com/ui/contract/UiEngineActionContractTest.java) | MAINTAINED | Ambele căi de așteptare au contracte de componentă; browserul și produsul necesită execuție separată. |
| LD-04 | WaitUtils observă condiții delimitate și nu emite independent FAIL. | [WaitUtils](../atf-core/src/main/java/com/ui/support/wait/WaitUtils.java) | [Regresii ale așteptărilor delimitate](../atf-core/src/test/java/com/ui/contract/WaitUtilsContractTest.java) | MAINTAINED | WaitUtils nu emite FAIL; acțiunea/validarea deține verdictul. Expirarea interogării repetate nu este succes. |
| LD-05 | Validările compară valori reale independente cu condiții de afaceri așteptate, în pași Validate expliciți. | [Validarea înregistrării](../atf-tests/src/main/java/com/ui/support/validation/RegistrationValidation.java) și [validarea profilului](../atf-tests/src/main/java/com/ui/support/validation/ProfileAccountValidation.java) | [Contractele validării înregistrării](../atf-tests/src/test/java/com/ui/tests/component/RegistrationValidationContractTest.java) | MAINTAINED | Detaliile așteptat/observat și un verdict final explică aserțiunea; finalizarea acțiunii nu stabilește singură succesul de afaceri. |
| LD-06 | Ascultătorul deține ciclul testului și păstrează eșecul real din afara unui pas de acțiune. | [Ascultător raportare](../atf-reporting/src/main/java/com/reporting/listener/ReportingTestListener.java) și [BaseTestUI](../atf-core/src/main/java/com/ui/runtime/BaseTestUI.java) | [Eșecurile ascultătorului](../atf-reporting/src/test/java/com/reporting/contract/lifecycle/TestListenerFailureContractTest.java) | MAINTAINED | Inițializarea/închiderea clasei sunt dovezi de configurație, nu teste de produs; păstrați domeniul original al eșecului. |
| LD-07 | Detaliile cer un pas activ, un verdict final și suport pentru adâncime imbricată. | [StepLogger](../atf-core/src/main/java/com/reporting/StepLogger.java) și [StepScope](../atf-core/src/main/java/com/reporting/step/StepScope.java) | [Regresiile ciclului pașilor](../atf-core/src/test/java/com/reporting/step/StepLoggerContractTest.java) | MAINTAINED | Acțiunile imbricate trebuie să revină în domeniul validării; închiderea unui domeniu nefinalizat nu este PASS implicit. |
| LD-08 | O urmă a pasului eșuat și atașamente de eșec la nivel de test, deținute de ascultător. | [Gestionarul capturilor UI](../atf-core/src/main/java/com/ui/reporting/UiScreenshotFailureHandler.java) și [registrul atașamentelor de eșec](../atf-core/src/main/java/com/reporting/attachment/FailureAttachmentRegistry.java) | [Contractele atașamentelor de eșec](../atf-reporting/src/test/java/com/reporting/contract/attachment/FailureAttachmentRegistryTest.java) | MAINTAINED | Captura configurată a stării finale este distinctă de captura la eșec; lipsa atașamentelor nu transformă eșecul în succes. |
| LD-09 | Fațadă neutră pentru dovezi; Reporting deține adaptoarele și ciclul de viață. | [ReportingManager](../atf-core/src/main/java/com/reporting/ReportingManager.java) și [Backend implicit](../atf-reporting/src/main/java/com/reporting/DefaultReportingBackend.java) | [Contractele gestionarului raportării](../atf-reporting/src/test/java/com/reporting/contract/regression/ReportingManagerSessionContractTest.java) | MAINTAINED | Absența backend-ului, configurația invalidă și diagnosticele adaptorului rămân distincte; fără alternativă tacită universală. |
| LD-10 | Date unice din fabrici, independență de ordinea metodelor și ciclu explicit al fixture-ului comun. | [UserDataFactory](../atf-tests/src/main/java/com/ui/support/factory/UserDataFactory.java) și [Componentă profil](../atf-tests/src/main/java/com/ui/support/component/ProfileAccountComponent.java) | [Contractele trimiterii înregistrării](../atf-tests/src/test/java/com/ui/tests/component/RegistrationSubmissionContractTest.java) | MAINTAINED | Contraexemplele cu date malformate rămân valide; fixture-urile cont/profil ale clasei doar citesc starea contului. |
| LD-11 | Curățarea datelor create în aplicație rămâne obligatorie și trebuie să aibă propriul contract observabil. | [RegistrationService](../atf-tests/src/main/java/com/ui/support/service/RegistrationService.java) și [Componentă profil](../atf-tests/src/main/java/com/ui/support/component/ProfileAccountComponent.java) | [Contractele trimiterii înregistrării](../atf-tests/src/test/java/com/ui/tests/component/RegistrationSubmissionContractTest.java) | PARTIAL | ACCOUNT_DELETION_NOT_IMPLEMENTED: demo-ul creează conturi fără ștergere; verificările trimiterii nu dovedesc curățarea. |
| LD-12 | Selectează aceleași scenarii păstrate prin configurație pentru Playwright și Selenium. | [UIEngineRegistry](../atf-core/src/main/java/com/ui/engine/UiEngineRegistry.java) | [Scenariile de înregistrare](../atf-tests/src/test/java/com/ui/tests/RegistrationTests.java), [scenariile de cont](../atf-tests/src/test/java/com/ui/tests/AccountAuthenticatedAreaTests.java) și [scenariile de profil](../atf-tests/src/test/java/com/ui/tests/ProfileContactAddressMemoryTests.java) | MAINTAINED | SAME_RETAINED_SCENARIOS: ambele motoare selectează aceleași 16 metode; doar rezultatele native și observațiile dovedesc execuția. |

</details>

[Guvernanța principiilor](../atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java)
verifică identitățile, sursele, stările și proiecția HTML. Nu certifică
exhaustivitatea semantică sau rezultatul unei aplicații externe.

<a id="living-refresh"></a>
<a id="7-maintaining-this-document"></a>
## 7) Întreținerea documentului

1. Verificați afirmația în sursă și în testul responsabil; păstrați contraexemplul.
2. Actualizați Markdown și ediția tradusă; explicați diagramele prin buleturi în legende închise.
3. Regenerați HTML din Markdown, verificați amprenta, secțiunile și matricea, apoi inspectați randarea.
4. Rulați selecțiile relevante și actualizați feedback-ul numai pentru criteriile demonstrate.

Fișierul păstrează numele istoric v1.0, nu versiunea unei biblioteci.
Regulile vechi despre o singură adâncime de pas, un backend obligatoriu și
interzicerea tuturor așteptărilor native sunt înlocuite de contractele actuale
de mai sus. Istoricul original rămâne în Git.

<details>
<summary><strong>Compatibilitate cu țintele istorice ale documentului</strong></summary>

<a id="approach"></a>
<a id="ownership-map"></a>
<a id="configuration-precedence"></a>
<a id="ui-configuration"></a>
<a id="api-report-configuration"></a>
<a id="architecture-diagrams"></a>
<a id="module-dependencies"></a>
<a id="configuration-boundary"></a>
<a id="ui-interactions"></a>
<a id="bounded-waits"></a>
<a id="validation-layer"></a>
<a id="api-orchestration"></a>
<a id="step-contract"></a>
<a id="module-constraints"></a>
<a id="reporting-ui-flow"></a>
<a id="reporting-api-flow"></a>
<a id="test-lifecycle"></a>
<a id="ui-screenshots"></a>
<a id="api-lifecycle"></a>
<a id="report-node-model"></a>
<a id="reporting-engines"></a>
<a id="console-and-details"></a>
<a id="test-organization"></a>
<a id="ui-scenarios"></a>
<a id="api-scenarios"></a>
<a id="test-data-and-auth"></a>
<a id="test-oracles"></a>
<a id="delivery"></a>
<a id="historical-reconciliation"></a>
<a id="verification-map"></a>

Țintele vechi rămân rezolvabile. Folosiți secțiunile actuale și ghidurile
responsabile de mai sus; nu păstrăm aici copii ale implementării depășite.

</details>
