# Neutral UI engine contracts

## Overview

This package belongs to [atf-core](../../../../../../README.md).
It owns the stable UI API, provider SPI, engine selection and shared selector,
timing and zoom vocabulary.

## Composition

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Runtime["Core UI lifecycle"] -->|requests| Factory["UIEngineFactory"]
    Factory -->|selects| Registry["UiEngineRegistry"]
    Registry -->|provides| SPI["UiEngineProvider"]
    SPI -. service provider .-> PW["atf-playwright"]
    SPI -. service provider .-> SE["atf-selenium"]
```

<details>
<summary><strong>Legend: relationships and proof boundary</strong></summary>

- Solid arrows show Core calls.
- Dotted arrows identify provider implementations discovered through ServiceLoader; they are not Core module dependencies.

</details>

| Contract | Responsibility |
|---|---|
| [UIEngine](UIEngine.java) | Browser-neutral actions and capabilities |
| [UiEngineProvider](UiEngineProvider.java) | Provider identity and engine creation |
| [UiEngineRegistry](UiEngineRegistry.java) | Available provider registration and selection |
| [UIEngineFactory](UIEngineFactory.java) | Configuration-driven creation |
| [syntax](syntax) | Shared selector and option text normalization |
| [timing](timing) | Duration conversion and timing helpers |
| [zoom](zoom) | Shared zoom phase vocabulary |

## Adapter ownership

[atf-playwright](../../../../../../../atf-playwright/README.md) owns Playwright
sessions, locators, element actions, screenshots and network/zoom evidence.
[atf-selenium](../../../../../../../atf-selenium/README.md) owns the corresponding
Selenium implementation and driver resolution.

Vendor imports belong to the matching adapter module, even though Java package
names retain the com.ui.engine prefix. Product support calls the neutral
API. Engines publish runtime metadata through Core contracts; report rendering
belongs to atf-reporting.

## Verification

[Registry checks](../../../../../test/java/com/ui/engine/UiEngineRegistryTest.java),
[boundary checks](../../../../../../../atf-governance/src/test/java/com/atf/governance/ui/UiEngineBoundaryContractTest.java)
and [browser parity](../../../../../../../atf-selenium/src/test/java/com/ui/engine/selenium/SeleniumBrowserContractTest.java)
protect composition and behavior. Run the focused checks and complete browser
acceptance appropriate to the change, following
[Testing](../../../../../../../docs/testing/Testing.md).
