<a id="local-test-change-register"></a>
# Registrul local al modificărilor testelor

<a id="at-a-glance"></a>
## Pe scurt

Registrul identifică verificările deținute de proiect. [Registrul bibliotecilor comune](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md) consemnează controalele producătorului.

<a id="local-checks"></a>
## Controale locale

- [Guvernanța modulelor Java și a documentației](../../atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java).
  Păstrează granițele modulelor, adaptoarele motoarelor și dovezile ATF AI la responsabilii locali.
  Consemnează comportamentul reutilizabil în proiectul bibliotecii.
- [Contractul documentelor](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationStructureGovernanceTest.java). Verificările păstrează dovezile de respingere și de remediere.

<a id="native-admission"></a>
## Admitere nativă

[TestChangeGovernanceTest](../../atf-governance/src/test/java/com/atf/governance/TestChangeGovernanceTest.java) rulează în suita TestNG de guvernanță. Apelează poarta publicată în Governance Kit.

[Profilul de căi](../../config/test-change-paths.txt) protejează sursele și resursele de test din cele șapte module Maven, POM-urile selecțiilor și configurația locală a dovezilor.
Fiecare control activ declară căi exacte și o bază Git imuabilă.

<details>
<summary><strong>Rulare locală a verificării de admitere</strong></summary>

```powershell
mvn -B -pl atf-governance -am "-Dtest=TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.governance.testChanges.baseRef=$reviewBase" test
```

Setează `$reviewBase` la commitul complet al reviziei. CI acceptă același commit imuabil prin `ATF_TEST_CHANGE_BASE_REF`. Folosește aceeași selecție TestNG pentru admitere și pentru refuz.

</details>

<a id="evidence-for-a-change"></a>
## Dovada unei modificări

1. Identifică exact calea, responsabilul și baza Git revizuită.
2. Consemnează selecția nativă, oracolul și un caz relevant de refuz. Înregistrează metodele noi și responsabilitatea claselor în [inventarele revizuite](Code_And_Documentation_Policy.md#existing-test-quality).
3. Păstrează în TMP fișierele XML Surefire originale pentru succes și refuz. Poarta comună asociază selecția, amprenta rulării și identitatea sursei.
4. Păstrează controalele ACTIVE în [feedback](../feedback/README.md). Mută controlul la VERIFIED după admiterea dovezilor originale și obținerea digestului SHA-256 al recipisei.
5. Setează `atf.governance.testChanges.evidenceDirectory` la arhiva externă a recipiselor când verifici un control VERIFIED.

[Feedback activ](../feedback/README.md) · [Guvernanța bibliotecilor comune](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md).
