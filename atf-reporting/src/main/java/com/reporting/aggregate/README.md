<a id="aggregate-reporting"></a>
# Raportare agregată

<a id="overview"></a>
## Prezentare generală

[Suita agregată](../../../../../test/resources/suites/framework-aggregate.xml) furnizează rezultatele consemnate ale cazurilor de raportare, inclusiv omiterile. Începe cu rezultatele native ca să verifici ce s-a rulat. Consultă raportul Extent pentru cazuri, durate și dovezi.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Results["TestNG"] -->|produce| Cases["Cazuri"]
    Cases -->|intră în| Writer["Generator"]
    Descriptor["Descriptor"] -->|setează| Writer
    Writer -->|scrie| Reader["HTML Extent"]
```

<details>
<summary><strong>Legendă — cazurile observate și identitatea raportului</strong></summary>

- Apelantul colectează rezultatele cazurilor și furnizează identitatea raportului.
- Generatorul reconciliază și prezintă rezultatele, duratele și dovezile primite.

</details>

<a id="entry-points"></a>
## Puncte de intrare

| Sursă | Rol |
|---|---|
| [Ascultătorul suitei agregate](../../../../../test/java/com/reporting/contract/aggregate/AtfCoreAggregateReportListener.java) | Colectează cazurile TestNG ale selecției de raportare menținute |
| [AggregateReportDescriptor](AggregateReportDescriptor.java) | Păstrează identitatea și metadatele raportului furnizate de apelant |
| [AggregateExtentReportWriter](AggregateExtentReportWriter.java) | Scrie prezentarea Extent și nodurile cazurilor |
| [Fluxul publicării](AggregateExtentPublicationPipeline.java) | Adaugă auditul necesar, standardizează raportul și reconciliază duratele |

Colectorul folosește rezultatele suitei TestNG. Când acestea lipsesc, folosește înregistrările ascultătorului.

Generatorul agregat publică acele înregistrări. Celelalte module își păstrează rezultatele native. Înregistrările istorice păstrează domeniul rulării originale.

<a id="verification"></a>
## Verificare

[POM-ul modulului](../../../../../../pom.xml) activează generatorul în profilul `aggregate`. [Configurația agregării](../../../../../test/java/com/reporting/contract/config/AtfCoreAggregateConfig.java) salvează manifestul și raportul sub `atf-reporting/target/atf-core-aggregate-report/`. [Căile artefactelor](artifact/AggregateReportFiles.java) definesc raportul nativ ca `extent/ATFCoreAggregateExtentReport.html`.

- **Cazuri** · Compară subiecții selectați și stările originale cu rezultatele native TestNG.
- **Raport** · Compară contoarele, duratele și atașamentele cu înregistrările cazurilor furnizate.
- **Publicare** · Urmează [controlul Extent local](../../../../../../../artifacts/reports/README.md#publish-local-extent) pentru a selecta un raport urmărit dintr-o rulare verificată.

<details>
<summary><strong>Rulează suita de raportare agregată</strong></summary>

Rulează de la rădăcina unei copii izolate a reactorului.

```powershell
mvn -B -ntp -pl atf-reporting -am -Paggregate test
```

</details>

Consultă [strategia de testare](../../../../../../../docs/testing/Testing.md) pentru limitele dovezii și [ghidul modulului](../../../../../../README.md#module-boundary) pentru raportul de execuție.
