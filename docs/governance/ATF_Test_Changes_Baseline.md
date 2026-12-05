<a id="local-test-change-register"></a>
# Registrul local al modificărilor testelor

<a id="at-a-glance"></a>
## Pe scurt

Registrul identifică verificările deținute de proiect. [Registrul bibliotecilor comune](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md) stabilește controalele la producător.

<a id="local-checks"></a>
## Controale locale

- [Guvernanța modulelor Java și a documentației](../../atf-governance/src/test/java/com/atf/governance/FrameworkArchitectureGovernanceTest.java). Păstrați granițele modulelor, adaptoarele motoarelor și dovezile ATF AI la responsabilii locali. Înregistrați comportamentul reutilizabil în proiectul bibliotecii.
- [Contractul documentelor](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationStructureGovernanceTest.java). Controlul păstrează probele de respingere și de remediere.

<a id="evidence-for-a-change"></a>
## Dovada unei modificări

1. Identificați calea exactă, responsabilul și baza Git revizuită.
2. Înregistrați selecția nativă, oracolul și un caz de respingere relevant.
3. Păstrați dovada execuției în TMP și legați rezultatul validat de diff-ul verificat.

[Feedback activ](../feedback/README.md) · [Guvernanța bibliotecilor](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md).
