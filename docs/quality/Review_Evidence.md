<a id="captured-review-artifacts"></a>
<a id="review-evidence"></a>
# Dovezi de revizie

<a id="overview"></a>
## Prezentare generală

Reviziile finalizate, comparațiile și rapoartele de execuție aparțin istoricului
extern configurat prin ATF_EVIDENCE_ROOT. Documentația proiectului păstrează doar
contractele curente; [feedback-ul](../feedback/README.md) păstrează criteriile încă deschise.

<a id="retained-snapshots"></a>
<a id="ownership"></a>
## Responsabilități

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Capture["Captură"] -->|identifică| Manifest
    Manifest["Manifest"] -->|leagă| Archive
    Archive["Arhivă"] -->|susține| Review["Revizie"]
```

<details>
<summary><strong>Legendă — integritate și domeniul dovezii</strong></summary>

- Manifestul leagă octeții originali de revizia sursei, selecție și amprentă.
- Controalele arhivei verifică integritatea. Revizuiește domeniul dovezii originale înainte de a cita din nou captura.

</details>

| Înregistrare | Ce păstrezi |
|---|---|
| Sursă și selecție | Revizia originală, selecția executată și limitele verdictului |
| Rezultate native | Octeții originali și legăturile relative |
| Revizii EN/RO și de guvernanță | Limba originală și amprentele dovezilor |
| Istoric extern | Locația sub ATF_EVIDENCE_ROOT și amprentele verificate înainte de mutare |

Citează dovezile arhivate pentru revizia și selecția originale. Califică o revizie ulterioară cu propria captură.

<a id="native-test-evidence"></a>
<a id="read-native-test-results"></a>
## Interpretarea rezultatelor native

- **Node TAP** · Compară punctele individuale ale testelor cu planul și toate contoarele de rezultate.
- **Surefire** · Compară totalurile suitei cu rezultatele individuale. Numără fiecare invocare TestNG, inclusiv atunci când se repetă clasa și metoda.
- **Dovezi incomplete** · Runnerul independent marchează etapa afectată `INCOMPLETE` și păstrează fișierul TAP sau XML original.

Pentru punctul de pornire și locația rezultatelor native, consultă [contractul artefactelor](../../artifacts/README.md#governed-test-runs).

<a id="verification"></a>
## Verificare

[FeedbackGovernanceTest](../../atf-governance/src/test/java/com/atf/governance/documentation/FeedbackGovernanceTest.java) verifică perechea history.xml/history.zip. Respinge octeții modificați, intrările nedeclarate sau absente și limbile neacceptate. Checkout-ul curat poate rula controalele cu fixture-urile locale.

[Politica documentației](../governance/Code_And_Documentation_Policy.md#document-roles)
delimitează ghidurile, feedback-ul și dovezile; [rapoartele](../../artifacts/reports/README.md)
dețin selecția cititoarelor Extent.
