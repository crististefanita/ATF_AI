# Feedback pentru arhitectura modulară

Aici rămâne doar lucrul deschis pentru module. Responsabilitățile stabile sunt în
[harta modulelor](../testing/Module_Test_Ownership.md), [responsabilii regulilor](../governance/Code_And_Documentation_Policy.md#documentation-rule-owners)
și [ghidul auditului](../quality/Static_Analysis.md). Reviziile originale încheiate rămân în Git.

<a id="m-014"></a>
<a id="m-014-calibrated-portable-review-adoption"></a>
<a id="m-014-qualify-portable-review-on-another-os"></a>
## M-014: calificarea reviziei portabile pe alt sistem de operare

Status: TODO. Responsabil: guvernanță și documentație.
Prioritate 64 (impact 70 / expunere 60 / urgență 55).
Calitate inițială 86 (corectitudine 90 / verificare 85 / claritate 82).

Constatările portabile păstrează metrici explicite și identități structurate ale surselor.
[Contractul de adoptare](../governance/guides/Portable_Review_Adoption.md) leagă verdictul țintei și dovezile de această copie de lucru.

- Califică alt sistem de operare și comportamentul de compilare și execuție al țintei înainte de afirmații generale de portabilitate.
  Verificarea CLI a surselor la niveluri Java diferite nu dovedește rezoluția dependențelor, compatibilitatea reactorului sau comportamentul aplicației.
- Califică separat intrările Maven efective și randarea.
  Include rădăcinile moștenite sau adăugate de pluginuri și expresiile de profil în verificarea compilării țintei.
- Închide constatarea după calificarea acestor limite și a execuției de către responsabilul țintei,
  cu controalele existente respectate.

Dovezi: `${ATF_WORK_ROOT}/reviews/execution-owner-20261202`.

<details>
<summary><strong>Revizie activă · diagramele din README și strategie</strong></summary>

```yaml
testChanges:
  - id: AI-M016-OWNER-ROUTES-EN
    status: ACTIVE
    base: 7cecf30eb83726ca1d40253094d70eff8d8c5f95
    expires: 2027-01-05
    reason: Both diagram summary styles require the declared owner links outside literal examples.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-M016-OWNER-ROUTES-RO
    status: ACTIVE
    base: 8797f17c7ffdb7b19d871ed1e38331615b3b3477
    expires: 2027-01-05
    reason: Both diagram summary styles require the declared owner links outside literal examples.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-README-PROOF-FLOW-EN
    status: ACTIVE
    base: 079bf76164e5de95fc315c202f7f39b0b00b7d79
    expires: 2027-01-05
    reason: Reject changed test-to-verdict relationships, hidden diagrams and missing report ownership.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest,DocumentationRootGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
  - id: AI-README-PROOF-FLOW-RO
    status: ACTIVE
    base: b647c16091ba9707971c54710eb5b86117ff48ec
    expires: 2027-01-05
    reason: Reject changed test-to-verdict relationships, hidden diagrams and missing report ownership.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest,DocumentationRootGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
```

</details>

<details>
<summary><strong>Legături păstrate pentru deciziile modulare încheiate</strong></summary>

<a id="m-016"></a>
<a id="m-016-separarea-responsabilităților-rămase-pentru-regulile-documentației"></a>
<a id="m-016-qualify-optional-documentation-rule-reuse"></a>
<a id="m-016-calificarea-reutilizării-opționale-a-regulilor-documentației"></a>
<a id="m-016-separate-the-remaining-documentation-rule-responsibilities"></a>

<a id="m-020"></a>
<a id="m-020-share-the-native-tap-reader"></a>
<a id="m-020-share-native-tap-and-surefire-readers"></a>
<a id="m-020-folosiți-un-cititor-comun-pentru-tap-nativ"></a>
<a id="m-020-cititoare-comune-pentru-tap-și-surefire-native"></a>

<a id="m-018"></a>
<a id="m-018-classify-the-remaining-local-test-inventory"></a>
<a id="m-017"></a>
<a id="m-017-local-api-collection-validation-oracles"></a>


<a id="acceptance-evidence"></a>
<a id="artifact-inspection"></a>
<a id="criterii-pentru-mentenanță-focalizată"></a>
<a id="dovezi-de-acceptanță"></a>
<a id="feedback-privind-arhitectura-modulară"></a>
<a id="focused-maintenance-acceptance"></a>
<a id="inspectarea-artefactelor"></a>
<a id="m-001-extract-independent-runtime-artifacts"></a>
<a id="m-001-extragerea-artefactelor-de-execuție-independente"></a>
<a id="m-002"></a>
<a id="m-002-explicit-api-and-verification-module-ownership"></a>
<a id="m-002-responsabilități-explicite-pentru-modulele-api-și-de-verificare"></a>
<a id="m-003"></a>
<a id="m-003-owned-module-tests-and-concise-java-namespaces"></a>
<a id="m-003-teste-deținute-de-module-și-pachete-java-concise"></a>
<a id="m-004"></a>
<a id="m-004-consumer-target-isolation-and-coherent-module-artifacts"></a>
<a id="m-004-izolarea-țintei-consumatorului-și-artefacte-de-module-coerente"></a>
<a id="m-005"></a>
<a id="m-005-bounded-api-polling-and-source-backed-configuration-guidance"></a>
<a id="m-005-polling-api-limitat-și-ghid-de-configurare-bazat-pe-sursă"></a>
<a id="m-006"></a>
<a id="m-006-două-familii-de-pachete-ale-aplicației-în-atf-tests"></a>
<a id="m-006-two-application-package-families-in-atf-tests"></a>
<a id="m-007"></a>
<a id="m-007-library-owned-verification-packages-and-api-reuse-boundaries"></a>
<a id="m-007-pachete-de-verificare-ale-bibliotecilor-și-limitele-reutilizării-api"></a>
<a id="m-008"></a>
<a id="m-008-eliminarea-rezultatului-regenerabil-după-păstrarea-dovezilor"></a>
<a id="m-008-remove-disposable-workspace-output-after-preserving-proof"></a>
<a id="m-009"></a>
<a id="m-009-application-subjects-and-owned-framework-contracts"></a>
<a id="m-009-subiecte-ale-aplicației-și-contracte-de-framework-cu-proprietari-clari"></a>
<a id="m-010"></a>
<a id="m-010-explicit-application-validation-boundaries"></a>
<a id="m-010-limite-explicite-pentru-validarea-aplicației"></a>
<a id="m-011"></a>
<a id="m-011-analiză-statică-gratuită-și-triere-pe-codul-real"></a>
<a id="m-011-free-static-analysis-and-source-grounded-triage"></a>
<a id="m-012"></a>
<a id="m-012-focused-documentation-governance-responsibilities"></a>
<a id="m-012-responsabilități-clare-în-guvernanța-documentației"></a>
<a id="m-013"></a>
<a id="m-013-execuție-menținută-a-auditului-și-contracte-pentru-dovezile-native"></a>
<a id="m-013-maintained-audit-execution-and-native-evidence-contracts"></a>
<a id="modular-architecture-feedback"></a>
<a id="revizuirea-surselor-atf-j4whist"></a>
<a id="source-review-of-atf-j4whist"></a>

| Domeniul deciziei | Responsabil stabil |
|---|---|
| Runner-ul edițiilor și sumarele diagramelor | [Contractele documentației](../governance/guides/Documentation_Contracts.md#reader-orientation-and-diagrams) · [Dovezile pentru M-016](../../release/evidence/M-016.md) |
| Nivelurile și numărarea testelor locale | [Responsabilii testelor](../testing/Module_Test_Ownership.md) · [Rulări guvernate](../testing/Testing.md#governed-test-runs) |
| Reconcilierea rezultatelor native TAP și Surefire | [Dovezi de revizie](../quality/Review_Evidence.md#native-test-evidence) |
| Reverificarea verdictului Node salvat | [Cititorul comun și jurnalul original](../governance/shared/README.md) |
| Dovada validării colecțiilor | [Contractul API](../../atf-api/README.md#collection-validation) |
| Limitele modulelor și aplicației | [Harta responsabilităților](../testing/Module_Test_Ownership.md) |
| Clientul API și validarea | [Contractul API](../../atf-api/README.md) |
| Extragerea evaluatorilor documentației | [Responsabilii regulilor](../governance/Code_And_Documentation_Policy.md#documentation-rule-owners) |
| Execuția auditului nativ | [Ghidul auditului](../quality/Static_Analysis.md) |
| Profilul Checkstyle și PMD | [Reguli comune și pachetul local](../quality/Static_Analysis.md#shared-quality-profile) |
| Retenția feedback-ului | [Politica ciclului](../governance/Code_And_Documentation_Policy.md#feedback-assessment) |

Țintele de compatibilitate păstrează legăturile existente. Trimit la contractele
întreținute; nu prezintă o execuție istorică drept acceptanță curentă.

<a id="m-015"></a>
<a id="m-015-governed-story-directories-and-diagrams"></a>
<a id="m-015-poveste-directoare-și-diagrame-guvernate"></a>

<a id="m-019"></a>
<a id="m-019--shared-governance-acceptance"></a>
<a id="m-019--acceptanța-guvernanței-comune"></a>
[Guvernanța comună](../governance/shared/README.md) descrie responsabilitatea implementării și acceptanța nativă.

</details>

<details>
<summary><strong>Control de revizuire pentru strategia canonică de testare</strong></summary>

```yaml
testChanges:
  - id: AI-ATLAS-TESTING-STRATEGY-EN
    status: ACTIVE
    base: b94122ae08d581c7d50760ce5fee1f2f351cfbf3
    expires: 2027-01-03
    reason: Verify the canonical testing strategy and preserve existing documentation routes.
    proof: mvn -o -B -ntp -pl atf-governance -am "-Dtest=DocumentationStructureGovernanceTest,DocumentationGovernanceTest,DocumentationEditionGovernanceTest,DocumentationPublicationGovernanceTest,DocumentationReadabilityRulesTest,DocumentationRootGovernanceTest,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=b94122ae08d581c7d50760ce5fee1f2f351cfbf3" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationEditionGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationStructureGovernanceTest.java
  - id: AI-ATLAS-TESTING-STRATEGY-RO
    status: ACTIVE
    base: eda8e0b1d5b41254023f2a02fbfe7f2d7eaab04a
    expires: 2027-01-03
    reason: Verify the canonical testing strategy and preserve existing documentation routes.
    proof: mvn -o -B -ntp -pl atf-governance -am "-Dtest=DocumentationStructureGovernanceTest,DocumentationGovernanceTest,DocumentationEditionGovernanceTest,DocumentationPublicationGovernanceTest,DocumentationReadabilityRulesTest,DocumentationRootGovernanceTest,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=eda8e0b1d5b41254023f2a02fbfe7f2d7eaab04a" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationEditionGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationStructureGovernanceTest.java
```

</details>

<details>
<summary><strong>Control tehnic pentru perechea Governance Kit selectată</strong></summary>

```yaml
testChanges:
  - id: AI-GOV-PUBLICATION-EN
    status: ACTIVE
    base: 99ca68586414e3d9fb42d10bf6e6fe9b3c5e0f91
    expires: 2027-01-05
    reason: Bind the managed Governance Kit version to the exact producer pair and local native controls.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=SharedGovernanceAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - pom.xml
  - id: AI-GOV-PUBLICATION-RO
    status: ACTIVE
    base: 156fd84b7925d090e20594ac6365210ade0f39c1
    expires: 2027-01-05
    reason: Bind the managed Governance Kit version to the exact producer pair and local native controls.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=SharedGovernanceAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - pom.xml
```

</details>
