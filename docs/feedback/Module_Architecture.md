# Feedback pentru arhitectura modulară

Aici rămâne doar lucrul deschis pentru module. Responsabilitățile stabile sunt în
[harta modulelor](../Module_Test_Ownership.md), [responsabilii regulilor](../governance/Code_And_Documentation_Policy.md#documentation-rule-owners)
și [ghidul auditului](../quality/Static_Analysis.md). Reviziile originale încheiate rămân în Git.

<a id="m-014"></a>
<a id="m-014-calibrated-portable-review-adoption"></a>
## M-014: adoptarea calibrată a reviziei portabile

Status: TODO. Responsabil: guvernanță și documentație.
Prioritate 64 (impact 70 / expunere 60 / urgență 55).
Calitate inițială 86 (corectitudine 90 / verificare 85 / claritate 82).

Constatările portabile păstrează metrici explicite și identități structurate ale
surselor. Calibrarea J1 distinge stilul și coeziunea aprobate de recomandările
rămase de prezentare. [Contractul de adoptare](../governance/Portable_Review_Adoption.md)
separă deciziile țintei de verdictul reviziei surselor.

- Decideți recomandările J1 de prezentare rămase față de politica aprobată;
  adoptarea ca poartă cere teste deținute de țintă și decizii legate de surse exacte.
- Calificați alt OS și comportamentul de compilare/execuție al țintei înaintea
  afirmațiilor largi de portabilitate. Calificarea CLI între niveluri Java, doar pe
  surse, nu dovedește dependențele, compatibilitatea reactorului sau comportamentul aplicației.
- Calificați separat intrările Maven efective și randarea. Includeți rădăcinile
  moștenite sau adăugate de pluginuri și expresiile de profil la verificarea buildului țintă.
- Închideți constatarea după calificarea acestor limite și adoptarea regulilor
  de către responsabilul țintei, fără slăbirea controalelor existente.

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
- Califică împreună responsabilitatea surselor, limitele directoarelor și ghidurile
  EN/RO. Nu crește limitele și nu adăuga un router generic de reguli pentru mutare.
- Închide după ce fiecare responsabilitate păstrată are un proprietar denumit
  și dovadă independentă focalizată, cu acceptanța documentelor menținute neschimbată.

Dovezi: `${ATF_WORK_ROOT}/reviews/execution-owner-20261202`.

<a id="m-020"></a>
<a id="m-020-share-the-native-tap-reader"></a>
<a id="m-020-share-native-tap-and-surefire-readers"></a>
<a id="m-020-folosiți-un-cititor-comun-pentru-tap-nativ"></a>
## M-020: cititoare comune pentru TAP și Surefire native

[Runnerul](../../tools/testing/run.mjs) poate accepta un jurnal TAP cu cod zero,
un succes raportat și zero rezultate individuale. [Cititorul Surefire](../../tools/testing/evidence.mjs)
poate accepta `failures="0"` lângă un `<failure/>` real când totalurile claselor coincid.

- Trimite ambele cazuri către [feedback-ul Governance Kit din atf-j0](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Governance_Library_Feedback.md). Publică cititoare independente cu diagnostice neutre și păstrează adaptoarele de verificare existente.
- Respinge jurnalele TAP cu doar sumar și contoarele duplicate. Reconciliază contoarele Surefire cu rezultatele reale și păstrează fiecare invocare repetată a unui furnizor de date TestNG.
- Adoptă versiunea calificată în ATF_AI. Păstrează local selecția, cohortele și decizia despre starea rulării.

<details>
<summary>Legături păstrate pentru deciziile modulare încheiate</summary>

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
| Nivelurile și numărarea testelor locale | [Responsabilii testelor](../Module_Test_Ownership.md) · [Rulări guvernate](../testing/Testing.md#governed-test-runs) |
| Dovada validării colecțiilor | [Contractul API](../../atf-api/README.md#collection-validation) |
| Limitele modulelor și aplicației | [Harta responsabilităților](../Module_Test_Ownership.md) |
| Clientul API și validarea | [Contractul API](../../atf-api/README.md) |
| Extragerea evaluatorilor documentației | [Responsabilii regulilor](../governance/Code_And_Documentation_Policy.md#documentation-rule-owners) |
| Execuția auditului nativ | [Ghidul auditului](../quality/Static_Analysis.md) |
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
