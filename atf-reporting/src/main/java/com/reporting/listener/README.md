<a id="reporting-listener"></a>
# Ascultătorul de raportare

<a id="overview"></a>
## Prezentare generală

Ascultătorul transformă evenimentele TestNG și pașii Core în dovezi Extent de execuție. Urmărește o invocare de la identitatea testului până la rezultat și atașamente.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Facade["Core"] -->|apelează| Listener["Ascultător"]
    Listener -->|leagă| Session["Invocare"]
    Session -->|produce| Runtime["HTML Extent"]
```

<details>
<summary><strong>Legendă — identitate și dovezi</strong></summary>

- Ascultătorul leagă pașii și atașamentele eligibile de invocarea responsabilă.
- Raportul de execuție prezintă rezultatele consemnate. Rezultatul nativ TestNG rămâne dovada execuției.

</details>

<a id="entry-points"></a>
## Puncte de intrare

[Fațada TestListener](../../../../../../../atf-core/src/main/java/com/reporting/listener/TestListener.java) din Core transmite prin SPI-ul de raportare. [ReportingTestListener](ReportingTestListener.java) coordonează execuția.

Compoziția suitei sau testului deține înregistrarea ascultătorului. Clasele de bază Core expun contracte neutre.

| Moment | Responsabilitatea ascultătorului |
|---|---|
| Pornește suita | Deschide raportarea și resetează starea pașilor, invocărilor și auditului |
| Pornește testul | Leagă jurnalul activ și păstrează identitatea testului în contextul propriu |
| Sosește rezultatul | Consemnează PASS, FAIL sau SKIP și asociază dovezile eligibile |
| Se încheie suita | Încheie ciclul testelor, publică auditul de execuție și închide raportarea |

- **Eșec** · Păstrează excepția originală și invocarea. [Responsabilul rezultatelor](internal/lifecycle/TestResultOutcomeHandler.java) distribuie atașamentele de eșec și închide grupurile de pași.
- **Stare finală** · Hook-ul de succes rulează după o metodă de test trecută. Captura depinde de contextul UI eligibil și de politica înregistrată.
- **Curățare** · [Sesiunile de invocare](internal/lifecycle/TestInvocationSession.java) păstrează starea pe fir. Inițializarea, corpul testului și închiderea păstrează identitatea responsabilă. Leagă diagnosticele de raportare de rezultatul TestNG original.

<a id="verification"></a>
## Verificare

| Control | Contract existent |
|---|---|
| Dovezi pentru eșec, omitere și pași | [Ciclul de viață la eșec](../../../../../test/java/com/reporting/contract/lifecycle/TestListenerFailureContractTest.java) |
| Izolarea stării și a jurnalului | [Sesiunea de raportare](../../../../../test/java/com/reporting/contract/regression/ReportingManagerSessionContractTest.java) |

Aceste controale rulează în [suita locală](../../../../../test/resources/suites/framework-local.xml). Verificările atașamentelor în browser real folosesc profilul explicit de browser. Consultă [strategia de testare](../../../../../../../docs/testing/Testing.md).

Consultă [locațiile rapoartelor Extent](../../../../../../../artifacts/reports/README.md#extent-readers) pentru un raport păstrat. Corelează invocarea, rezultatul și atașamentele din raport cu execuția originală.
