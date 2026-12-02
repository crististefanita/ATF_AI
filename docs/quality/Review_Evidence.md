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

- Arhivați octeții originali, revizia sursei, selecția executată și limitele verdictului.
- Păstrați dovezile EN/RO și de guvernanță în istoricul extern, fără a le traduce retroactiv.
- Mutați doar după verificarea hash-urilor și păstrați legăturile relative ale capturii originale.
- Un istoric copiat nu devine evaluare curentă sau dovadă pentru altă revizie.

<a id="verification"></a>
## Verificare

FeedbackGovernanceTest păstrează controalele cu arhive locale de test: octeți
modificați, înregistrări lipsă sau nedeclarate și limbă nesusținută. Validatorul
poate verifica perechea istorică history.xml/history.zip dintr-o captură externă;
checkout-ul curat nu depinde de existența acelei capturi.

[Politica documentației](../governance/Code_And_Documentation_Policy.md#document-roles)
delimitează ghidurile, feedback-ul și dovezile; [rapoartele](../../artifacts/reports/README.md)
dețin selecția cititoarelor Extent.
