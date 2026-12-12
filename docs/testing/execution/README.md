<a id="test-execution-and-synchronization"></a>
# Execuția testelor și sincronizarea

<a id="overview"></a>
<a id="at-a-glance"></a>

## Pe scurt

Pornește de la comportamentul pe care vrei să îl verifici. Folosește comanda disponibilă și citește rezultatul în limitele selecției rulate.

| Vreau să | Deschid | Ce verific |
|---|---|---|
| Aleg testul minim și găsesc modulul responsabil | [Limita verificării](../ATF_TestingStrategy.md#choose-the-proof-boundary) · [Responsabilitatea testelor](../Module_Test_Ownership.md) | Testul poate observa comportamentul care mă interesează. |
| Rulez un profil, o verificare API sau un test în browser | [Profiluri de execuție](Testing_Commands.md#standalone-execution) · [Verificări selective](Testing_Commands.md#selective-checks) · [Pregătirea browserului](Testing_Commands.md#browser-preparation-and-checks) | Selecția și condițiile de rulare corespund mediului. |
| Pregătesc și sincronizez o copie de lucru | [Fluxul de dezvoltare](Development.md#checkpoint-workflow) | Notez revizia înainte de rulare și sincronizez schimbarea verificată. |
| Calific ambele ediții ale documentației | [Verificarea rapidă a perechii](../../governance/Readme_Editions.md#paired-edition-preflight) · [Calificarea perechii EN/RO](../../governance/Readme_Editions.md#paired-edition-qualification) | Fiecare revizie are rezultatele originale ale testelor sale. |
| Inspectez un verdict sau un raport Extent | [Rapoartele originale](../../quality/Review_Evidence.md#native-test-evidence) · [Acceptarea raportului în browser](Testing_Commands.md#reporting-acceptance) · [Auditul edițiilor](../../governance/Readme_Editions.md#audit-downloaded-evidence) | Rezultatele originale susțin concluzia. Pentru auditul edițiilor verific perechea de revizii și amprenta fișei de calificare. |

[Indexul documentației](../../README.md) · [Păstrarea artefactelor](../../../artifacts/README.md)
