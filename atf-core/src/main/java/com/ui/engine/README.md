<a id="neutral-ui-engine-contracts"></a>
# Contractele neutre ale motorului UI

<a id="overview"></a>
## Prezentare generală

Acest pachet aparține [atf-core](../../../../../../README.md).
Gestionează API-ul UI stabil, SPI-ul furnizorilor, selecția motorului și vocabularul
comun pentru selectori, temporizare și zoom.

<a id="composition"></a>
## Compoziție

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Runtime["Ciclu de viață UI Core"] -->|solicită| Factory["UIEngineFactory"]
    Factory -->|selectează| Registry["UiEngineRegistry"]
    Registry -->|furnizează| SPI["UiEngineProvider"]
    SPI -. furnizor de serviciu .-> PW["atf-playwright"]
    SPI -. furnizor de serviciu .-> SE["atf-selenium"]
```

<details>
<summary><strong>Legendă: relații și limita dovezii</strong></summary>

- Săgețile continue arată apelurile Core.
- Cele punctate identifică implementările furnizorilor descoperite prin ServiceLoader; nu sunt dependențe ale modulului Core.

</details>

| Contract | Responsabilitate |
|---|---|
| [UIEngine](UIEngine.java) | Acțiuni și capabilități independente de browser |
| [UiEngineProvider](UiEngineProvider.java) | Identitatea furnizorului și crearea motorului |
| [UiEngineRegistry](UiEngineRegistry.java) | Înregistrarea și selectarea furnizorilor disponibili |
| [UIEngineFactory](UIEngineFactory.java) | Creare pe baza configurației |
| [syntax](syntax) | Normalizarea comună a textelor selectorilor și opțiunilor |
| [timing](timing) | Conversia duratelor și utilitare de temporizare |
| [zoom](zoom) | Vocabularul comun al etapelor de zoom |

<a id="adapter-ownership"></a>
## Responsabilitățile adaptoarelor

[atf-playwright](../../../../../../../atf-playwright/README.md) gestionează sesiunile,
locatorii, acțiunile elementelor, capturile și dovezile de rețea/zoom Playwright.
[atf-selenium](../../../../../../../atf-selenium/README.md) gestionează implementarea
Selenium corespunzătoare și rezolvarea driverului.

Importurile furnizorilor aparțin adaptorului corespunzător, chiar dacă numele
pachetelor Java păstrează prefixul com.ui.engine. Suportul produsului apelează
API-ul neutru. Motoarele publică metadate prin contractele Core; redarea rapoartelor
aparține atf-reporting.

<a id="verification"></a>
## Verificare

[Verificările registrului](../../../../../test/java/com/ui/engine/UiEngineRegistryTest.java),
[verificările limitelor](../../../../../../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineBoundaryContractTest.java)
și [paritatea browserelor](../../../../../../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java)
protejează compoziția și comportamentul. Rulează verificările focalizate și acceptanța
completă de browser potrivită schimbării, conform
[Testare](../../../../../../../docs/testing/Testing.md).
