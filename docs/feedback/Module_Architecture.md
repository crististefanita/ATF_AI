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

<a id="m-016"></a>
<a id="m-016-separate-the-remaining-documentation-rule-responsibilities"></a>
## M-016: separarea responsabilităților rămase pentru regulile documentației

Status: TODO. Responsabil: guvernanța documentației.
Prioritate 63 (impact 70 / expunere 60 / urgență 50).
Calitate inițială 85 (corectitudine 92 / verificare 88 / claritate 72).

Limita rămasă: separați politica semantică Living HTML de orchestrarea locală
între documente. [Biblioteca comună](../governance/shared/README.md) furnizează deja
proiecția Markdown și verificările structurale.

- Separă orchestrarea locală de politica Living HTML când există o justificare
  independentă, păstrând apelanții, codurile, observațiile și indiciile de reverificare.
- Separă orchestrarea datelor de test de evaluator; păstrează identitățile
  executabile, cazurile negative și controalele reparate existente. Include proză
  formatată și contraexemple literale/comentate când schimbi regulile de interpretare.
- Compară pregătirea copiilor și colectarea dovezilor native cu un al doilea consumator înainte de a propune o unealtă comună. Politica edițiilor și selecția TestNG rămân locale.
- Izolează verificările locale care încă reunesc [responsabilitățile framework-ului și ale arhitecturii vii](../governance/Code_And_Documentation_Policy.md#documentation-rule-owners).
- Demonstrează separat respingerea și remedierea unei legături către alt responsabil și a unei ediții nealiniate. Păstrează dovezile existente ale platformei.
- Califică împreună responsabilitatea surselor, limitele directoarelor și ghidurile
  EN/RO. Nu crește limitele și nu adăuga un router generic de reguli pentru mutare.
- Evaluează un control opțional pentru aldine în sumar, bazat pe datele Markdown comune. Acoperă un titlu simplu, remedierea cu aldine și marcajul inert din exemple.
- Califică oprirea comună a proceselor copil cu o comandă nativă blocată, verificarea descendenților și păstrarea ieșirii. Păstrează fiecare comandă și limită la responsabilul ei.
- Închide după ce fiecare responsabilitate păstrată are un proprietar denumit
  și dovadă independentă focalizată, cu acceptanța documentelor menținute neschimbată.

Dovezi: `${ATF_WORK_ROOT}/reviews/execution-owner-20261202`.

<details>
<summary><strong>Legături păstrate pentru deciziile modulare încheiate</strong></summary>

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
| Nivelurile și numărarea testelor locale | [Responsabilii testelor](../testing/Module_Test_Ownership.md) · [Rulări guvernate](../testing/Testing.md#governed-test-runs) |
| Reconcilierea rezultatelor native TAP și Surefire | [Strategia de testare](../testing/Testing.md#native-test-evidence) |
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
