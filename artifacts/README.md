<a id="atf-artifacts"></a>
# Artefacte ATF

<a id="overview"></a>
## Prezentare generală

Acest director publică doar rapoartele Extent selectate și resursele necesare lor.
Dovezile complete, inclusiv XML, JSON, TAP, reviziile EN/RO și Atlasurile, rămân
în rădăcina externă configurată ATF_EVIDENCE_ROOT.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
Source["Rulare originală"] -->|păstrează| Archive["Dovezi externe"]
Archive -->|selectează| Extent["Raport Extent"]
Extent -->|afișează| Reader["Index în proiect"]
```

<details>
<summary>Legendă: păstrare și selecție</summary>

- Săgețile arată păstrarea rulării originale și selecția unui raport pentru citire.
- Raportul păstrează verdictul original; copierea lui nu execută teste și nu actualizează revizia capturată.
- Dovezile native și analiza rămân externe; indexul proiectului arată doar rapoartele disponibile.

</details>

<a id="ownership"></a>
## Responsabilități

| Conținut | Locație |
|---|---|
| Rapoarte Extent și resurse necesare | [Rapoarte](reports/README.md) și reports/current |
| XML nativ, JSON, TAP și audit EN/RO | Istoric extern, sub identitatea rulării |
| Înțelegerea proiectelor | [Modulul Atlas](../atf-atlas/README.md), cu rezultate externe |
| Contextul reviziilor finalizate | [Dovezi de revizie](../docs/quality/Review_Evidence.md) |

```text
artifacts/
  README.md
  reports/
    README.md
    current/
      index.html
      e2e/playwright/ExtentReport.html
      e2e/selenium/ExtentReport.html
      governance/atlas-construction/ExtentReport.html
```

Un checkout curat conține doar cele două ghiduri README. Rapoartele sunt rezultate
selectate, ignorate de Git; absența lor nu se înlocuiește cu rapoarte fabricate.

<a id="verification"></a>
## Verificare

<details>
<summary>Verificați structura și controalele negative ale publicării</summary>

```powershell
node tools/collect-artifacts.mjs --check-layout artifacts
node --test tools/publication/extent-publication.test.mjs
```

</details>

Controlul verifică domeniul publicării, HTML-ul Extent, indexul și resursele locale.
Respinge fișierele străine, legăturile simbolice și datele native rămase aici;
[contractul rapoartelor](reports/README.md) cere separat reconcilierea cu dovezile externe.
