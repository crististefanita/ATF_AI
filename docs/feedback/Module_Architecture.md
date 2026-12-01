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

Admiterea surselor are controale pentru pachete și resurse cu nume de ieșiri,
sintaxă invalidă, relocare și dovezi păstrate. Parserii de sintaxă izolează căile
de căutare ale apelantului. [Contractul de adoptare](../governance/Portable_Review_Adoption.md)
separă invarianții de preferințe; reviziile J0/J1/J4 rămân consultative.

- Responsabilii țintelor trebuie să accepte sau să respingă candidații individuali
  față de regulile aprobate; revizia externă nu promovează automat o regulă.
- Calificați alt OS și alt nivel Java înaintea afirmațiilor largi de portabilitate.
  Două distribuții JDK din aceeași familie nu dovedesc aceste limite.
- Rădăcinile Maven din afara src și randarea au nevoie de calificare separată;
  inspecția sintaxei nu dovedește dependențele sau comportamentul aplicației.
- Închideți constatarea după calificarea acestor limite și adoptarea regulilor
  de către responsabilul țintei, fără slăbirea controalelor existente.

Dovezi: `${ATF_WORK_ROOT}/reviews/portable-adoption-m014-20261201`.

<details>
<summary>Legături păstrate pentru deciziile modulare încheiate</summary>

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

</details>
