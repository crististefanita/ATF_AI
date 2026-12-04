<a id="aggregate-reporting"></a>
# Raportare agregată

<a id="overview"></a>
## Prezentare generală

Publicarea agregată din [atf-reporting](../../../../../../README.md)
construiește un raport din înregistrările cazurilor executate, numărători,
temporizări și un descriptor gestionat de apelant.

<a id="entry-points"></a>
## Puncte de intrare

- [AggregateReportDescriptor](AggregateReportDescriptor.java): identitatea și metadatele raportului furnizate de apelant.
- [AggregateExtentReportWriter](AggregateExtentReportWriter.java): punctul de intrare pentru agregarea Extent.
- [AggregateExtentPublicationPipeline](AggregateExtentPublicationPipeline.java): publicarea ordonată a secțiunilor raportului și a dovezilor.

Biblioteca publică înregistrările observate.
[Infrastructura de agregare a testelor](../../../../../test/java/com/reporting/contract/aggregate)
colectează cazurile framework-ului prin ascultătorul său TestNG și furnizează descriptorul.
Publicarea păstrează dovezile rezultatelor și temporizării; nu deduce acceptanța
din rapoarte istorice.

<a id="verification"></a>
## Verificare

Profilul aggregate selectează suita din [atf-reporting](../../../../../../pom.xml), cu rezultatele native în modulul responsabil. Directorul implicit al raportului este
atf-reporting/target/atf-core-aggregate-report.

<details>
<summary><strong>Comanda de publicare agregată</strong></summary>

```powershell
mvn -B -ntp -Paggregate test
```

</details>

Verifică numărătorile, stările, temporizările și atașamentele generate. Comenzile complete,
locațiile artefactelor și regulile pentru dovezi aparțin ghidului
[Testare](../../../../../../../docs/testing/Testing.md).
