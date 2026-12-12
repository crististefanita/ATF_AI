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


## AI-REACTOR-PACKAGES-20261210

```yaml
testChanges:
  - id: AI-REACTOR-PACKAGES-20261210-EN
    status: VERIFIED
    evidenceSha256: c8d1c0fd7a0da30f5baf9e2b143c4123b263d31dea43c98f6f5d13a21110edd9
    allowDelete: false
    base: a8029082e1a312c2fbf9af2211e1adfb84e3adfc
    expires: 2027-03-09
    reason: Group the production Java owners and extend the existing TestNG budget to production, tests and documentation.
    proof: 'mvn -o -pl atf-governance "-Dtest=DirectoryLayoutGovernanceTest,TestChangeGovernanceTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-api/src/test/java/com/api/contract/ApiCoreExecutionArchitectureContractTest.java
      - atf-api/src/test/java/com/api/contract/ConsoleSignatureContractTest.java
      - atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationEditionGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationStructureGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/FeedbackGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/layout/DirectoryLayoutGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/ui/UiCoreConfigOverrideDisciplineTest.java
      - atf-reporting/src/test/java/com/reporting/contract/adapters/css/ExtentSparkThemeCompositionContractTest.java
  - id: AI-REACTOR-PACKAGES-20261210-RO
    status: VERIFIED
    evidenceSha256: 8d11e3cdfe7fbd66a66862aa0525115f2be85ebbfcd513feddc76df096aab9dd
    allowDelete: false
    base: cd9aa8f564982f9c365c2fe1fcfa4ce4bb6c24ae
    expires: 2027-03-09
    reason: Grupează sursele de producție și extinde verificarea nativă TestNG la producție, teste și documentație.
    proof: 'mvn -o -pl atf-governance "-Dtest=DirectoryLayoutGovernanceTest,TestChangeGovernanceTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-api/src/test/java/com/api/contract/ApiCoreExecutionArchitectureContractTest.java
      - atf-api/src/test/java/com/api/contract/ConsoleSignatureContractTest.java
      - atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationEditionGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationStructureGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/FeedbackGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/layout/DirectoryLayoutGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/ui/UiCoreConfigOverrideDisciplineTest.java
      - atf-reporting/src/test/java/com/reporting/contract/adapters/css/ExtentSparkThemeCompositionContractTest.java
```

## AI-DOC-LABEL-OWNERS

```yaml
testChanges:
  - id: AI-DOC-LABEL-OWNERS-EN
    status: VERIFIED
    evidenceSha256: 71eb9fa635bbc760ea1ef375f1d90a4538a07c1a3ad5576038e98981bade3910
    allowDelete: false
    base: f9218c8564299ebe347f2a9eb901b0c22de61f75
    expires: 2027-03-12
    reason: Register the exact diagram label data owners while retaining the English rule for authored diagnostics.
    proof: 'mvn -B -ntp -pl atf-governance -am "-Dtest=JavaSourceScannerTest,DocumentationReadabilityRulesTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java
  - id: AI-DOC-LABEL-OWNERS-RO
    status: VERIFIED
    evidenceSha256: 71eb9fa635bbc760ea1ef375f1d90a4538a07c1a3ad5576038e98981bade3910
    allowDelete: false
    base: 54f9aba03a2cf83f2e9b8714b4bfb6e6d9341226
    expires: 2027-03-12
    reason: Verifică proprietarii datelor pentru etichetele diagramelor și păstrează regula de limbă pentru mesajele scrise în Java.
    proof: 'mvn -B -ntp -pl atf-governance -am "-Dtest=JavaSourceScannerTest,DocumentationReadabilityRulesTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java
```
