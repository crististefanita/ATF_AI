<a id="captured-review-artifacts"></a>
# Artefacte cu revizii păstrate

<a id="overview"></a>
## Prezentare generală

Această zonă păstrează reviziile încheiate în afara ghidurilor curente ale proiectului.
Este un istoric delimitat, nu o notă actuală a framework-ului sau un rezultat de execuție.

| Nevoia cititorului | Responsabil |
|---|---|
| Înțelegerea framework-ului actual | [Prezentarea proiectului](../../README.md) |
| Lucrări deschise și criterii de închidere | [Feedback](../../docs/feedback/README.md) |
| Interpretarea dovezilor din teste executate | [Rapoartele testelor](../reports/README.md) |
| Identitățile reviziilor păstrate | [Manifestul istoricului](history.xml) și [originalele](history.zip) |

<a id="retained-snapshots"></a>
<a id="ownership"></a>
## Responsabilități

- Arhiva păstrează 17 documente de revizie încheiate, în fiecare ediție originală.
- Manifestul consemnează limba, calea originală, revizia sursei și amprenta conținutului.
- Textul și notele comparative rămân observații istorice; nu descriu proiectul curent.
- Legăturile relative originale descriu arborele sursă capturat. Folosiți revizia consemnată pentru interpretare.
- XML-ul nativ, jurnalele și manifestele execuțiilor rămân dovezi separate, cu identitatea rulării originale.

<a id="verification"></a>
## Verificare

FeedbackGovernanceTest verifică ZIP-ul, intrările declarate, octeții și metadatele.
Respinge modificări, intrări lipsă sau nedeclarate și declarații de limbă neacceptate.
Păstrarea nu certifică afirmațiile istorice și nu traduce dovezile capturate.

Folosiți [politica documentației](../../docs/governance/Code_And_Documentation_Policy.md#document-roles)
pentru separarea ghidurilor actuale, feedback-ului deschis și artefactelor de revizie.
