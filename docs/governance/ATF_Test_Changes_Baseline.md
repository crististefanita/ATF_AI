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
