<a id="reporting-contract-tests"></a>
# Testele contractelor de raportare

<a id="overview"></a>
## Prezentare generală

Aceste controale protejează [comportamentul raportării](../../../../../../README.md) la limitele de sesiune, adaptor, atașare și agregare. Când un contract cere ambele dovezi, deschide rezultatul nativ împreună cu raportul emis.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Case["Contract"] -->|produce| Native["XML TestNG"]
    Case -->|emite| Reader["HTML Extent"]
    Native -->|delimitează| Review["Revizie"]
    Reader -->|susține| Review
```

<details>
<summary><strong>Legendă — verdict și dovezile raportului</strong></summary>

- XML-ul nativ consemnează execuția și verdictul. Controalele raportului inspectează observațiile lui.
- Un contract poate inspecta HTML-ul cu date controlate. Captura în browser real folosește selecția explicită.

</details>

<a id="test-ownership"></a>
## Responsabilitățile testelor

| Contract | Dovadă existentă |
|---|---|
| Izolarea sesiunii | [ReportingManagerSessionContractTest](regression/ReportingManagerSessionContractTest.java) |
| Păstrarea eșecului original | [TestListenerFailureContractTest](lifecycle/TestListenerFailureContractTest.java) |
| Conversia și normalizarea raportului | [Contractele adaptorului Extent](adapters/ExtentAdapterTest.java) și [fluxul transformărilor](adapters/ExtentHtmlPatchPipelineContractTest.java) |
| Reconcilierea cazurilor și duratelor agregate | [Contractul Extent agregat](aggregate/AtfCoreAggregateExtentContractTest.java) |
| Captura atașamentelor eligibile | [Contractele de captură](screenshot), cu selecție separată pentru browser |

Contractele neutre ale pașilor rămân în [Core](../../../../../../../atf-core/src/test/java/com/reporting/step/StepLoggerContractTest.java). Marchează explicit eșecurile așteptate și păstrează rezultatul original când diagnosticul de raportare eșuează. Verifică observația și așteptarea independentă.

<a id="execution"></a>
## Execuție

| Selecție | Ce verifici |
|---|---|
| [Locală](../../../../resources/suites/framework-local.xml) | Comportamentul de bază al raportării și contractele componentelor proprii |
| [Raportare](../../../../resources/suites/framework-reporting.xml) | Contracte specifice ascultătorului, Extent și auditului |
| [Agregare](../../../../resources/suites/framework-aggregate.xml) | Dovezile agregate și selecția nativă |
| [Browser](../../../../resources/suites/framework-browser.xml) | Randarea și capturile în browser după pregătire |

<details>
<summary><strong>Rulează selecțiile de raportare și agregare</strong></summary>

Rulează dintr-o copie izolată a reactorului.

```powershell
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" test
mvn -B -ntp -pl atf-reporting -am "-Datf.reporting.suite=src/test/resources/suites/framework-reporting.xml" "-Dreporting.engine=extent" test
mvn -B -ntp -Paggregate test
```

</details>

[Strategia de testare](../../../../../../../docs/testing/Testing.md) definește pregătirea browserului și acceptanța artefactelor. Păstrează fiecare rulare separat, cu rapoartele și verdictele native originale.
