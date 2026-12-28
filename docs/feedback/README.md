# Feedback și TODO-uri pentru framework

Registrul urmărește lucrările deschise. Regulile stabile aparțin ghidurilor; reviziile
încheiate aparțin [artefactelor păstrate](../quality/Review_Evidence.md).
[Ghidul rapoartelor](../../artifacts/reports/README.md) deține păstrarea rezultatelor de execuție.

<a id="active-todos"></a>
## TODO-uri active

| ID | Constatare | Responsabil | Prioritate (1-100) | Calitate (1-100) | Stare | Dovada închiderii |
|---|---|---|---:|---:|---|---|
| M-014 | Califică revizia portabilă pe alt sistem și rezolvă intrările efective ale compilării | Guvernanță | 64 | 94 | TODO | [Criterii observabile](Module_Architecture.md#m-014) |

Registrul urmărește problemele de guvernanță, stabilitate și documentație ale framework-ului.
Fiecare element deschis are un responsabil și criterii observabile de închidere.

<details>
<summary><strong>Revizie activă pentru admiterea comună TestNG</strong></summary>

```yaml
testChanges:
  - id: AI-SHARED-TEST-GOVERNANCE
    status: ACTIVE
    base: 90c0c6c1322ce2927929aed604e02b09dd74d839
    expires: 2027-01-04
    reason: Bind native admission, localized matrix labels, documentation groups and retirement of producer-qualified fixtures.
    proof: mvn -B -pl atf-governance -am "-Dtest=TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-governance/src/test/java/com/atf/governance/TestChangeGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationEditionGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/layout/DirectoryLayoutGovernanceTest.java
      - atf-governance/src/test/resources/governance/test-class-owners.txt
      - atf-governance/src/test/resources/governance/test-method-inventory.txt
      - atf-governance/src/test/resources/suites/framework-governance.xml
      - config/atf-documentation-tools.json
      - config/atf-native-test-matrix.json
      - config/test-change-paths.txt
  - id: AI-SHARED-TEST-GOVERNANCE-RO
    status: ACTIVE
    base: e1608158387a14bb18400cd4c4e4f1210e711e89
    expires: 2027-01-04
    reason: Bind native admission, localized matrix labels, documentation groups and retirement of producer-qualified fixtures.
    proof: mvn -B -pl atf-governance -am "-Dtest=TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-governance/src/test/java/com/atf/governance/TestChangeGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationEditionGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/layout/DirectoryLayoutGovernanceTest.java
      - atf-governance/src/test/resources/governance/test-class-owners.txt
      - atf-governance/src/test/resources/governance/test-method-inventory.txt
      - atf-governance/src/test/resources/suites/framework-governance.xml
      - config/atf-documentation-tools.json
      - config/atf-native-test-matrix.json
      - config/test-change-paths.txt
  - id: AI-TESTNG-PROJECTION
    status: ACTIVE
    base: aa97f90fff9dda472b62112ea4a6140cf60f9dcc
    expires: 2027-01-04
    reason: Prove TestNG identity under conflicting imports and retain the local enabled rule and method inventory.
    proof: mvn -B -pl atf-governance test
    paths:
      - atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java
  - id: AI-TESTNG-PROJECTION-RO
    status: ACTIVE
    base: 6348ea6ae8bd64461fa57bfe144d4bcf65105542
    expires: 2027-01-04
    reason: Prove TestNG identity under conflicting imports and retain the local enabled rule and method inventory.
    proof: mvn -B -pl atf-governance test
    paths:
      - atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java
  - id: AI-TESTNG-LIFECYCLE-LOADER
    status: ACTIVE
    base: e18ca71f5b0042f2ba271b8127b1845b06a9092f
    expires: 2027-01-04
    reason: Prove qualified TestNG lifecycle hooks, the owned teardown body and pinned native loader selection.
    proof: mvn -B -pl atf-governance test
    paths:
      - atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
  - id: AI-TESTNG-LIFECYCLE-LOADER-RO
    status: ACTIVE
    base: 3a74b8f7c78cf244b55147dd05f9a4beb462fadf
    expires: 2027-01-04
    reason: Prove qualified TestNG lifecycle hooks, the owned teardown body and pinned native loader selection.
    proof: mvn -B -pl atf-governance test
    paths:
      - atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
  - id: AI-POLICY-REVIEW-FLOW
    status: ACTIVE
    base: 558eb841740b66b5f59a4b3dce5c8d8242e93a70
    expires: 2027-01-04
    reason: Qualify the policy decision graph, adjacent owner references and refusal controls.
    proof: mvn -B -pl atf-governance -am "-Dtest=DocumentationReadabilityRulesTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-POLICY-REVIEW-FLOW-RO
    status: ACTIVE
    base: b836e856b46eb2a4b2db6f4ae38c3fdef9ba772e
    expires: 2027-01-04
    reason: Qualify the policy decision graph, adjacent owner references and refusal controls.
    proof: mvn -B -pl atf-governance -am "-Dtest=DocumentationReadabilityRulesTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-REPORTING-ADAPTER-GUIDES-EN
    status: ACTIVE
    base: fe8b0e449e6f943732fe18547a0fd2620ad27d70
    expires: 2027-01-05
    reason: Protect the adapter emission path and the four distinct reporting contract selections.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-reporting/src/test/java/com/reporting/contract/README.md
  - id: AI-REPORTING-ADAPTER-GUIDES-RO
    status: ACTIVE
    base: 5274241e9e24339c11f9c09eb281d4fed86fa345
    expires: 2027-01-05
    reason: Protect the adapter emission path and the four distinct reporting contract selections.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-reporting/src/test/java/com/reporting/contract/README.md
  - id: AI-REPORTING-READER-GUIDES-EN
    status: ACTIVE
    base: a9665eccc2a5fb5709efdd312f5d6d48381ef4f9
    expires: 2027-01-05
    reason: Protect the documented runtime and aggregate Extent paths and the collapsed aggregate recipe.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-REPORTING-READER-GUIDES-RO
    status: ACTIVE
    base: 922d37916c943ee032726adca0b0c11b6caa3ec6
    expires: 2027-01-05
    reason: Protect the documented runtime and aggregate Extent paths and the collapsed aggregate recipe.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-EXTENT-CONTRACT-GUIDES-EN
    status: ACTIVE
    base: 125f83b6a33ea08f0c27b67a8e8e0e1bc5ba0c68
    expires: 2027-01-05
    reason: Protect the Extent publication gate and the source-to-validation proof route with maintained guide checks.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-EXTENT-CONTRACT-GUIDES-RO
    status: ACTIVE
    base: e7a0398145cf68f99782d80d14c565e49f6b342d
    expires: 2027-01-05
    reason: Protect the Extent publication gate and the source-to-validation proof route with maintained guide checks.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-QUALITY-GUIDES-EN
    status: ACTIVE
    base: 787f1e7239fecc17aeb955cd6a0386439c619f1c
    expires: 2027-01-05
    reason: Reject hidden quality guidance, exposed recipes and conflation of coverage counters with native verdicts.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-QUALITY-GUIDES-RO
    status: ACTIVE
    base: 834525031beda80771eb618dbe694b3468e11f69
    expires: 2027-01-05
    reason: Reject hidden quality guidance, exposed recipes and conflation of coverage counters with native verdicts.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-MAINTAINER-GUIDES-EN
    status: ACTIVE
    base: f7929bfeb3bb83380947343874fd8e62a2672362
    expires: 2027-01-05
    reason: Reject hidden or misstated portable exit states and changed maintainer diagram responsibilities.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-MAINTAINER-GUIDES-RO
    status: ACTIVE
    base: f5d263b585ec4888375dfa2b186161c9cfa6d3f3
    expires: 2027-01-05
    reason: Reject hidden or misstated portable exit states and changed maintainer diagram responsibilities.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-EXECUTION-GUIDES-EN
    status: ACTIVE
    base: d85dbfa91d39a025ddd721ac8aaa12930cee180e
    expires: 2027-01-05
    reason: Reject exposed recipes and incorrect execution, evidence and verification relationships.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-EXECUTION-GUIDES-RO
    status: ACTIVE
    base: 752f20e78fbe5ad0fbb4bb8b0718cfd5cd620e1d
    expires: 2027-01-05
    reason: Reject exposed recipes and incorrect execution, evidence and verification relationships.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-READER-GUIDES-EN
    status: ACTIVE
    base: e68c569e8f98c8f33272dd5c91b372b41b5da13a
    expires: 2027-01-05
    reason: Reject hidden guide sections, incorrect relationships, long legends and missing policy owner routes.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-READER-GUIDES-RO
    status: ACTIVE
    base: 23ea75e39422afa6ad22c31917580f48ca364bd0
    expires: 2027-01-05
    reason: Reject hidden guide sections, incorrect relationships, long legends and missing policy owner routes.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationReadabilityRulesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
  - id: AI-README-DIAGRAMS-EN
    status: ACTIVE
    base: 4e79763fe7d2c4c7df3fd131e2192418ade96675
    expires: 2027-01-05
    reason: Reject collapsed root maps and long README legends while qualifying both documentation editions.
    proof: mvn -B -ntp -pl atf-governance -am "-Dtest=DocumentationReadabilityRulesTest,DocumentationRootGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
  - id: AI-README-DIAGRAMS-RO
    status: ACTIVE
    base: b85b22c9b9bf8312298864b54012a0d8c67e4e33
    expires: 2027-01-05
    reason: Reject collapsed root maps and long README legends while qualifying both documentation editions.
    proof: mvn -B -ntp -pl atf-governance -am "-Dtest=DocumentationReadabilityRulesTest,DocumentationRootGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationReadabilityRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
  - id: AI-TESTNG-SOURCE-OWNERSHIP
    status: ACTIVE
    base: e78453116fc01d88f492c2f329d4c47630627cd0
    expires: 2027-01-04
    reason: Prove source ownership with TestNG homonyms, qualified controls and exact admission for the published Living evaluators.
    proof: mvn -B -pl atf-governance test
    paths:
      - atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java
  - id: AI-TESTNG-SOURCE-OWNERSHIP-RO
    status: ACTIVE
    base: 974e30268694f03b79a1e4cf3494787efad41ae2
    expires: 2027-01-04
    reason: Prove source ownership with TestNG homonyms, qualified controls and exact admission for the published Living evaluators.
    proof: mvn -B -pl atf-governance test
    paths:
      - atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java
```

</details>

<details>
<summary><strong>Revizuire activă · responsabilitatea evaluatorilor Living</strong></summary>

```yaml
testChanges:
  - id: AI-LIVING-EVALUATORS-EN
    status: ACTIVE
    base: 51243542f11b0c37353cb9ce84566ecbdcc596f8
    expires: 2027-01-03
    reason: Preserve independent Living Markdown and HTML diagnostics through the maintained facade.
    proof: mvn -o -B -ntp -pl atf-governance -am -Dtest=LivingPrinciplesGovernanceTest,DocumentationPublicationGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java
  - id: AI-LIVING-EVALUATORS-RO
    status: ACTIVE
    base: be2bf6308218c133e50950653e6fa8135663b198
    expires: 2027-01-03
    reason: Preserve independent Living Markdown and HTML diagnostics through the maintained facade.
    proof: mvn -o -B -ntp -pl atf-governance -am -Dtest=LivingPrinciplesGovernanceTest,DocumentationPublicationGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/LivingPrinciplesGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationPublicationGovernanceTest.java
```

</details>

<details>
<summary><strong>Revizie activă · oprirea probelor native</strong></summary>

```yaml
testChanges:
  - id: AI-M016-PROBE-EN
    status: ACTIVE
    base: f0d6d6770b8512745b55d13f259cebbd41e74089
    expires: 2027-01-03
    reason: Exercise a hanging documentation command through the pinned J0 cleanup and retain stdout in its failure.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationRootGovernanceTest,SharedGovernanceAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - pom.xml
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
      - atf-governance/src/test/resources/governance/test-method-inventory.txt
  - id: AI-M016-PROBE-RO
    status: ACTIVE
    base: 418cbfd61276ae53b0f00b5f233c05924c35dd2b
    expires: 2027-01-03
    reason: Exercise a hanging documentation command through the pinned J0 cleanup and retain stdout in its failure.
    proof: mvn -B -ntp -pl atf-governance -am -Dtest=DocumentationRootGovernanceTest,SharedGovernanceAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - pom.xml
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRootGovernanceTest.java
      - atf-governance/src/test/resources/governance/test-method-inventory.txt
```

</details>

<a id="verified-corrections"></a>
## Corecții verificate

Regulile stabile aparțin ghidurilor responsabile. [Reviziile păstrate](../quality/Review_Evidence.md)
conțin istoricul încheiat; aici rămân doar lucrările deschise și criteriile lor.

Respingerea răspunsurilor și clasificarea rapoartelor sunt verificate în ghidurile responsabile.
[Validarea API](../../atf-api/README.md#collection-validation) · [Raportarea Extent](../../artifacts/reports/README.md)

[Strategia de testare](../testing/Testing.md#governed-test-runs) definește execuția guvernată și păstrarea rulărilor.

Responsabilitatea claselor și reconcilierea cu numărul de teste din rezultatele
native urmează [decizia M-018](Module_Architecture.md#m-018).
Reconcilierea rezultatelor native urmează [decizia M-020](Module_Architecture.md#m-020).

<a id="recording-and-closing-feedback"></a>
## Înregistrarea și închiderea feedback-ului

1. Înregistrați un reproducer mic, comportamentul așteptat, observația și responsabilul.
2. Separați prioritatea de calitate prin [rubrica evaluării](../governance/Code_And_Documentation_Policy.md#feedback-assessment).
3. Păstrați eșecul original, calificați repararea și precizați limita dovezii.
4. Promovați regulile stabile în documentația responsabilului și retrageți ToDo-ul încheiat.
5. Păstrați legăturile și dovezile legate de sursă înainte de eliminarea prozei vechi.

Registrul activ gol păstrează antetul și exact o declarație de stare goală,
separată, în afara exemplelor. Înseamnă că nu există lucru acceptat deschis;
nu certifică absența defectelor și nu închide un principiu living PARTIAL.

<details>
<summary><strong>Legături compatibile pentru secțiunile vechi de feedback</strong></summary>

<a id="assessment-rubric-and-evidence-locations"></a>
<a id="criterii-de-evaluare-și-locațiile-dovezilor"></a>
<a id="current-maintenance-scope"></a>
<a id="feedback-și-todo-uri-pentru-framework"></a>
<a id="framework-feedback-and-todos"></a>
<a id="limitele-mentenanței-curente"></a>

Folosiți [responsabilul evaluării și ciclului](../governance/Code_And_Documentation_Policy.md#feedback-assessment)
pentru regulile stabile. Notele și jurnalele originale rămân în istoricul Git.

</details>

<details>
<summary><strong>Controlul publicării Governance Kit</strong></summary>
```yaml
testChanges:
  - id: AI-GOVERNANCE-KIT-G19
    status: ACTIVE
    base: edff91b9d9f643280ebdcf37a819def1eb5607fe
    expires: 2027-01-03
    reason: Select the qualified producer pair and retain the local governance and binary admission.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,SharedGovernanceAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
  - id: AI-GOVERNANCE-KIT-G19-RO
    status: ACTIVE
    base: 267b4c551e07177fdf0f8d95e91ece3bb1151321
    expires: 2027-01-03
    reason: Select the qualified producer pair and retain the local governance and binary admission.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,SharedGovernanceAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml

```

</details>

<details>
<summary><strong>Revizie activă · proprietarii etichetelor din diagrame</strong></summary>

```yaml
testChanges:
  - id: AI-DOC-LABEL-OWNERS-EN
    status: ACTIVE
    allowDelete: false
    base: f9218c8564299ebe347f2a9eb901b0c22de61f75
    expires: 2027-03-12
    reason: Register the exact diagram label data owners while retaining the English rule for authored diagnostics.
    proof: 'mvn -B -ntp -pl atf-governance -am "-Dtest=JavaSourceScannerTest,DocumentationReadabilityRulesTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java
  - id: AI-DOC-LABEL-OWNERS-RO
    status: ACTIVE
    allowDelete: false
    base: 54f9aba03a2cf83f2e9b8714b4bfb6e6d9341226
    expires: 2027-03-12
    reason: Verifică proprietarii datelor pentru etichetele diagramelor și păstrează regula de limbă pentru mesajele scrise în Java.
    proof: 'mvn -B -ntp -pl atf-governance -am "-Dtest=JavaSourceScannerTest,DocumentationReadabilityRulesTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/JavaSourceScannerTest.java
```

</details>

<details>
<summary><strong>Revizie activă · selecția instrumentelor producătorului</strong></summary>

```yaml
testChanges:
  - id: AI-PRODUCER-TOOLS-PIN-EN
    status: ACTIVE
    base: 5d5ec6a32b243221ef4d1690dc675265b019cf70
    expires: 2026-12-30
    reason: Bind the selected toolkit descriptor to the qualified producer archive and native documentation selectors.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,DocumentationRootGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/atf-documentation-tools.json
  - id: AI-PRODUCER-TOOLS-PIN-RO
    status: ACTIVE
    base: 689cc141b6f160ca329fc25d7b1929d2d69bcb81
    expires: 2026-12-30
    reason: Bind the selected toolkit descriptor to the qualified producer archive and native documentation selectors.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,DocumentationRootGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/atf-documentation-tools.json
  - id: AI-MATRIX-WITNESS-DIAGNOSTICS-EN
    status: ACTIVE
    base: ad2df09bce6664508be77b2d42e2cbd323905149
    expires: 2027-01-09
    reason: Select the archive whose native matrix preserves the JVM exit result and stderr and reports a timeout separately.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,DocumentationRootGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/atf-documentation-tools.json
  - id: AI-MATRIX-WITNESS-DIAGNOSTICS-RO
    status: ACTIVE
    base: 50dffd908ea59db0fb9c7471276f5113975356a3
    expires: 2027-01-09
    reason: Selectează arhiva a cărei matrice nativă păstrează codul JVM și stderr și raportează separat expirarea timpului.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,DocumentationRootGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/atf-documentation-tools.json
```

</details>

<details>
<summary><strong>Revizie activă pentru curățarea procesului Git al auditului</strong></summary>

```yaml
testChanges:
  - id: AI-QUALITY-GIT-OUTPUT-CLEANUP-EN
    status: ACTIVE
    base: 399becb5ae665baabbd8bfc00c4bce81f9652a8a
    expires: 2027-01-10
    reason: Verify that a timed-out Git process releases its redirected output and that an output cleanup failure preserves the original Git error.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,QualityAuditGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java
      - atf-governance/src/test/resources/governance/test-method-inventory.txt
  - id: AI-QUALITY-GIT-OUTPUT-CLEANUP-RO
    status: ACTIVE
    base: 0ba990c0ed33b4fd36a6d2e2241776f86910a092
    expires: 2027-01-10
    reason: Verifică eliberarea fișierului după expirarea procesului Git și păstrarea erorii Git inițiale când ștergerea eșuează.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,QualityAuditGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java
      - atf-governance/src/test/resources/governance/test-method-inventory.txt
  - id: AI-QUALITY-GIT-SECONDARY-DIAGNOSTIC-EN
    status: ACTIVE
    base: 651d4a95320cbce500d02098072d4163e7a1ac00
    expires: 2027-01-10
    reason: Show the type and message of any secondary Git timeout failure while retaining the zero-exception oracle.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,QualityAuditGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java
  - id: AI-QUALITY-GIT-SECONDARY-DIAGNOSTIC-RO
    status: ACTIVE
    base: a2139234ae7e38ec6d9ae6523d937797566fb04b
    expires: 2027-01-10
    reason: Afișează tipul și mesajul oricărei excepții secundare la expirarea Git și păstrează aserțiunea care cere zero excepții.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,QualityAuditGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java
  - id: AI-QUALITY-GIT-WITNESS-IDENTITY-EN
    status: ACTIVE
    base: f8d4e226f6ffc6b7d99dece38976acf7e6b93dc9
    expires: 2027-01-10
    reason: Retain the timeout witness process markers and UTC at failure while preserving the original exception oracle.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,QualityAuditGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java
  - id: AI-QUALITY-GIT-WITNESS-IDENTITY-RO
    status: ACTIVE
    base: 677fc887eaf03d724fec9e63e3ab2421b72ca5c2
    expires: 2027-01-10
    reason: Păstrează markerii proceselor martor și ora UTC la eșec, cu aceeași aserțiune asupra excepțiilor.
    proof: 'mvn -B -ntp -pl atf-governance -am -Dtest=TestChangeGovernanceTest,QualityAuditGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/QualityAuditGovernanceTest.java
```

</details>
