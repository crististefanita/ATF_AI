# atf-governance

<a id="overview"></a>
## Prezentare generală

Guvernanța codului, dependențelor, selecțiilor și documentației are proprietar
propriu: com.ai:atf-governance:1.0.0. Regulile reutilizabile se împachetează din
main; contractele adnotate existente și controalele lor negative rulează din test.

```mermaid
flowchart LR
    Source["Toate rădăcinile de surse proprii"] --> Rules["Reguli și limite explicite"]
    Rules --> Finding["Constatare observată și indiciu de reparare"]
    Cases["Controale negative deținute"] --> Rules
```

<details>
<summary>Legendă: inspecție și controale independente</summary>

Săgețile arată inspecția și invocarea regulilor. O constatare identifică regula
observată, proprietarul și reverificarea. Testele păstrează încălcarea și repararea
reală; inspecția nu stabilește comportamentul unei aplicații la distanță.

</details>

<a id="ownership"></a>
## Responsabilități

| Rădăcină de surse | Responsabilitate |
|---|---|
| [Reguli main](src/main/java/com/atf/governance) | Inspecția arhitecturii, surselor, documentației și traducerilor |
| [Contracte adnotate](src/test/java) | Verificări existente de guvernanță, disciplină a surselor și fixture-uri negative |
| [Inventar de metode](src/test/resources/governance) | Toate cele 585 de metode existente din cele șapte rădăcini de test |
| [Suită implicită](src/test/resources/suites/framework-governance.xml) | Selecție explicită a claselor proprii |

Bibliotecile runtime sunt dependențe de test pentru descoperirea furnizorilor și
compilarea exemplelor documentate. Helperele pentru surse vin din clasificatorul
tests al Core, în scop test. Niciuna dintre aceste categorii nu devine dependență
runtime pentru consumatorii JAR-ului cu reguli.

<a id="verification-packages"></a>
## Pachete de verificare

Regulile și controalele private folosesc com.atf.governance. Verificările limitelor sursei UI stau în subgrupul ui: inspectează arhitectura, fără a deține comportamentul browser-ului. Aceeași familie de reguli guvernează namespace-urile de test ale tuturor modulelor.

Vezi [harta pachetelor de verificare](../docs/Module_Test_Ownership.md#verification-package-map) pentru reguli, excepții exacte și obligațiile migrării.

<a id="execution"></a>
## Execuție

<details>
<summary>Rulează verificarea proprie sau întregul reactor</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
mvn -B -ntp verify
```

</details>

Testele bibliotecilor rulează la proprietar înaintea guvernanței. Profilele browser
și aggregate păstrează selecții independente. Un rezultat focalizat furnizează
dovada sa și nu înlocuiește validarea completă a reactorului.

Folosește [politica](../docs/governance/Code_And_Documentation_Policy.md),
[responsabilitatea modulelor](../docs/Module_Test_Ownership.md) și
[fluxul de diagnostic](../docs/governance/Failure_Diagnostics.md) pentru a inspecta
un eșec. Păstrează rezultatele originale, verifică repararea și explică limita dovezii.
