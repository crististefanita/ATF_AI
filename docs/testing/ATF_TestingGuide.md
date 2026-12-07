<a id="atf-ai-testing-guide"></a>

# Ghid de testare ATF AI

<a id="at-a-glance"></a>

## Pe scurt

Folosește [strategia de testare](ATF_TestingStrategy.md) pentru a alege ce trebuie demonstrat. Ghidul leagă acea decizie de selecția de rulat și de dovezile ei.

<a id="test-matrix"></a>

## Matricea testelor

| Perimetru | Niveluri | Selecție | Dovezi |
| --- | --- | --- | --- |
| `atf-core` | Unitar și componentă | `local` sau `unit` pentru reguli directe | Aserțiuni native pentru politici, configurare și ciclu de viață |
| `atf-governance` | Guvernanță | Selecția Maven de mai jos | Diagnosticul regulilor de arhitectură, sursă și documentație |
| `atf-tests`, `atf-api` | Componentă | `component` sau suita nativă TestNG | Comportament pe date controlate și erori așteptate |
| `atf-playwright`, `atf-selenium` | Componentă și integrare în browser | `component` sau `browser` | Contracte ale adaptoarelor sau observații native în browser |
| `atf-reporting` | Componentă și integrare | Selecția Extent nativă de mai jos | Rezultate TestNG, recepție și pași HTML |
| Aplicație configurată | Acceptanță E2E | [Scenarii de aplicație](execution/Testing_Commands.md#application-journeys) | Aserțiuni de business prin API-ul sau interfața configurată |

Vezi [responsabilitatea testelor pe module](Module_Test_Ownership.md) pentru clase și colaboratorii lor.

<a id="run-the-checks"></a>

## Rularea verificărilor

Previzualizează comenzile din rădăcina proiectului. Pentru rularea independentă folosește un checkout Git curat. Pregătește utilitarele conform [ghidului comenzilor](execution/Testing_Commands.md#standalone-execution).

<details>
<summary>Selecția locală și verificarea rulării</summary>

```powershell
node tools/testing/run.mjs local --plan
node tools/testing/run.mjs local
node tools/testing/run.mjs component
node tools/testing/run.mjs --verify $runId
```

</details>

Atribuie lui `$runId` identificatorul afișat la rulare înainte de a verifica dovezile. Pentru o schimbare izolată de guvernanță sau raportare, rulează comanda Maven potrivită din rădăcina reactorului unei copii de validare.

<details>
<summary>Comenzi Maven pentru guvernanță și Extent</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" "-Dreporting.engine=extent" test
```

</details>

Pregătește browserul selectat și fixează versiunea runtime-ului înainte de `node tools/testing/run.mjs browser`. [Ghidul comenzilor](execution/Testing_Commands.md) descrie selecțiile native API și UI, precondițiile browserelor și acceptanța aplicației.

<a id="read-the-evidence"></a>

## Citirea dovezilor

- Verifică în rezultatul nativ ID-ul, perimetrul și aserțiunile. Consultă [contractul artefactelor](../../artifacts/README.md) înainte de a citi HTML-ul.
- Datele controlate din browser dovedesc comportamentul furnizorului. Acceptanța aplicației cere selecția de business și rezultatul ei nativ.
- Marchează `NOT RUN` și notează precondiția lipsă. [Rapoartele publicate](../../artifacts/reports/README.md) indică perimetrul și proveniența.
