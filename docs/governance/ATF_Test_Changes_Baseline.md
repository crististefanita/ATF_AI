# Local test change register

## At a glance

This register identifies the project-owned checks. The [shared library register](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md) records controls held by the producer.

## Local checks

- [Java module and documentation governance](../../atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java).
  Keep module boundaries, engine adapters, and ATF AI evidence with the local owners. Record reusable library behavior in the source project.
- [Documentation contract](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationStructureGovernanceTest.java). The checks retain refusal and repair evidence.

## Native admission

[TestChangeGovernanceTest](../../atf-governance/src/test/java/com/atf/governance/TestChangeGovernanceTest.java) runs from the TestNG governance suite. It calls the published Governance Kit gate.

The [path profile](../../config/test-change-paths.txt) protects the seven Maven modules’ test sources and resources, selection POMs and local proof configuration. Each active control names exact paths and an immutable Git base.

<details>
<summary><strong>Run the local admission check</strong></summary>

```powershell
mvn -B -pl atf-governance -am "-Dtest=TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.governance.testChanges.baseRef=$reviewBase" test
```

Set `$reviewBase` to the complete review commit. CI accepts the same immutable commit through `ATF_TEST_CHANGE_BASE_REF`. Use the same TestNG selection for the admitted change and the refusal.

</details>

## Evidence for a change

1. Identify the exact path, responsible owner and reviewed Git base.
2. Record the native selection, oracle and a relevant refusal case. Register new methods and class ownership in the [reviewed inventories](Code_And_Documentation_Policy.md#existing-test-quality).
3. Keep the original passing and refusal Surefire XML in TMP. The shared gate binds their test selection, stamp and source identity.
4. Keep ACTIVE controls in [feedback](../feedback/README.md). Move to VERIFIED after the original evidence is admitted and the receipt SHA-256 is available.
5. Set `atf.governance.testChanges.evidenceDirectory` to the external receipt archive when checking a VERIFIED control.

[Active feedback](../feedback/README.md) · [Shared library governance](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md).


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
