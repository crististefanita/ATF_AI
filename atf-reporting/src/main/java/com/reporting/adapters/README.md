<a id="reporting-adapters"></a>
# Adaptoare de raportare

<a id="overview"></a>
## Prezentare generală

[Modulul de raportare](../../../../../../README.md) leagă `ReportLogger` din Core de Extent. Urmărește pașii și atașamentele invocării, de la apelurile neutre la raportul Spark.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Calls["ReportLogger"] -->|apelează| Adapter["Adaptor Extent"]
    Adapter -->|folosește| Context["Context test"]
    Adapter -->|scrie| Spark["HTML Spark"]
```

<details>
<summary><strong>Legendă — invocarea și HTML-ul emis</strong></summary>

- Contextul testului leagă stiva de pași și atașamentele de invocarea responsabilă.
- Salvarea scrie HTML-ul Spark brut înainte de normalizare. Publicarea verifică prezentarea pentru modul ales.

</details>

<a id="entry-points"></a>
## Puncte de intrare

| Responsabilitate | Responsabil |
|---|---|
| Convertește stările și gestionează ierarhia pașilor | [ExtentAdapter](ExtentAdapter.java) |
| Păstrează testul activ și gruparea pe clase | [ExtentTestContext](extent/ExtentTestContext.java) |
| Leagă setările fișierului și salvează raportul | [ExtentReportSession](extent/ExtentReportSession.java) |
| Normalizează și verifică prezentarea publicată | [Finalizatorul Spark](extent/spark/ExtentSparkReportFinalizer.java) |

<a id="what-the-adapter-preserves"></a>
### Ce păstrează adaptorul

- **Rezultat** · Păstrează stările de eșec și de omitere la nodul testului. Aserțiunile furnizează verdictul original.
- **Pași** · Atașează detaliile nodului activ. Protejează textul simplu în HTML și închide pașii deschiși la limita invocării.
- **Dovezi** · Atașează datele capturii eligibile la nodul testului responsabil. [Ascultătorul](../listener/README.md) și contractele Core pentru atașamente stabilesc când se furnizează dovada.

<a id="output-location"></a>
### Locația raportului

[Valorile implicite Core](../../../../../../../atf-core/src/main/resources/framework.properties) selectează `extent` și `target/reports`. [Politica numelui de fișier](extent/config/ExtentReportFiles.java) rezolvă numele stabil, cu marcaj temporal sau configurat explicit.

Sesiunea de execuție păstrează raportul brut dacă normalizarea eșuează. Finalizatorul verifică prezentarea conform politicii de publicare când publicatorul validează raportul.

Consultă [ghidul agregării](../aggregate/README.md) pentru traseul separat al înregistrărilor de caz.

<a id="verification"></a>
## Verificare

| Afirmație | Control existent |
|---|---|
| Păstrezi calea raportului și conținutul HTML | [Contractele adaptorului](../../../../../test/java/com/reporting/contract/adapters/ExtentAdapterTest.java) |
| Creezi un director de rezultate imbricat | [Contractul directorului](../../../../../test/java/com/reporting/contract/adapters/ExtentAdapterDirectoryContractTest.java) |
| Reaplici normalizarea păstrând același raport | [Fluxul transformărilor](../../../../../test/java/com/reporting/contract/adapters/ExtentHtmlPatchPipelineContractTest.java) |
| Aplici prezentarea potrivită pentru componentă sau execuție | [Modul raportului](../../../../../test/java/com/reporting/contract/adapters/spark/ExtentSparkReportModeContractTest.java) |

Folosește [ghidul testelor de raportare](../../../../../test/java/com/reporting/contract/README.md#execution) ca să alegi suita și [dovezile Extent](../../../../../../../artifacts/reports/README.md#how-to-read-the-evidence) ca să inspectezi raportul.
