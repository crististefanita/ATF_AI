<a id="framework-documentation"></a>
# Documentația frameworkului

Alege ghidul după decizia pe care trebuie să o iei. POM-ul părinte declară modulele și bibliotecile. Ghidurile explică ce contract implementează fiecare modul.

<a id="find-the-owner"></a>
<a id="at-a-glance"></a>
## Pe scurt

| Nevoie | Punct de plecare |
|---|---|
| Înțelege modulele, furnizorii și contractele UI/API | [Arhitectură](architecture/README.md) |
| Alege testul minim și interpretează dovada | [Testare](testing/README.md) |
| Rulează o selecție sau sincronizează o schimbare verificată | [Execuție](testing/execution/README.md#overview) |
| Califică ambele ediții sau verifică un verdict descărcat | [Calificarea perechii](governance/Readme_Editions.md#paired-edition-qualification) · [Audit](governance/Readme_Editions.md#audit-downloaded-evidence) |
| Proiectează un test lizibil sau revizuiește un document | [Practici de inginerie](governance/guides/practices/README.md) |
| Revizuiește o regulă, o ediție sau o schimbare protejată | [Guvernanță](governance/README.md) |
| Consultă dovezile de calitate și rapoartele Extent păstrate | [Calitate](quality/README.md) · [Artefacte](../artifacts/README.md) |
| Găsește lucrările deschise și criteriile de închidere | [Feedback](feedback/README.md) |

<a id="documentation-groups"></a>
## Grupe de documente

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Pom["POM părinte"] -->|declară| Module["Modul"]
    Module -->|deține| Check["Test selectat"]
    Check -->|înregistrează| Evidence["Dovezi"]
    Governance["Guvernanță"] -. verifică .-> Module
```

<details>
<summary><strong>Legendă — responsabilități și dovezi</strong></summary>

- Urmărește POM-ul părinte până la modul și testul selectat. Testul consemnează dovada.
- Guvernanța verifică responsabilitatea sursei și declarațiile. Selecția executată limitează verdictul.

</details>

<details>
<summary><strong>Referințe — surse de adevăr</strong></summary>

[POM părinte](../pom.xml) · [Responsabilii modulelor](architecture/Architecture.md#module-ownership) · [Responsabilii testelor](testing/Module_Test_Ownership.md).

</details>

<a id="module-owners"></a>
## Responsabilii modulelor

[Prezentarea frameworkului](../README.md) descrie reactorul. [Arhitectura](architecture/Architecture.md#module-ownership) explică dependențele. [Ghidul responsabilității testelor](testing/Module_Test_Ownership.md) identifică suitele native și limitele dovezilor.

<a id="documentation-boundaries"></a>
## Limitele documentației

- README-urile modulelor explică utilizarea și verificarea.
- Arhitectura Living păstrează contractele comune UI/API în [Markdown](Living_Architecture_UI_API_doc_v1_0.md) și [HTML](Living_Architecture_UI_API_doc_v1_0.html).
- [Atlasul](../atf-atlas/README.md) leagă capabilitățile de sursă, teste și limitele dovezilor.
