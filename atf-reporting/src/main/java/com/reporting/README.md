<a id="reporting-implementation-packages"></a>
# Pachetele implementării de raportare

<a id="overview"></a>
## Prezentare generală

Core definește contractele neutre de jurnalizare, rezultate și ciclu de viață. [Modulul de raportare](../../../../../README.md) furnizează implementarea prin `ServiceLoader`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Core["SPI Core"] -->|încarcă| Backend["Backend"]
    Backend -->|furnizează| Adapter["Adaptor Extent"]
    Backend -->|furnizează| Listener["Ascultător"]
```

<details>
<summary><strong>Legendă — responsabilitatea implementării</strong></summary>

- Backend-ul leagă contractele Core pentru jurnal și ascultător de acest modul.
- Adaptorul deține nodurile Extent, iar ascultătorul gestionează evenimentele invocării.

</details>

<a id="entry-points"></a>
## Puncte de intrare

| Nevoie | Începe aici | Responsabil în cod |
|---|---|---|
| Convertești pașii și atașamentele | [Adaptoare](adapters/README.md) | [ExtentAdapter](adapters/ExtentAdapter.java) |
| Urmărești rezultatul unei invocări | [Ascultător](listener/README.md) | [ReportingTestListener](listener/ReportingTestListener.java) |
| Publici cazurile colectate | [Raportare agregată](aggregate/README.md) | [AggregateExtentReportWriter](aggregate/AggregateExtentReportWriter.java) |

[DefaultReportingBackend](DefaultReportingBackend.java) furnizează adaptorul și ascultătorul de execuție. Publicarea agregată pornește de la cazurile apelantului. Păstrează identitatea testului și starea originală împreună cu dovezile sale.

<a id="verification"></a>
## Verificare

Începe cu [suita locală de contracte](../../../../test/resources/suites/framework-local.xml) pentru ciclul de viață și prezentare. [Strategia de testare](../../../../../../docs/testing/Testing.md) indică selecțiile distincte pentru agregare și artefactele din browser real. Deschide [indexul rapoartelor Extent](../../../../../../artifacts/reports/README.md#extent-readers) pentru o rulare păstrată.
