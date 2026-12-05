<a id="project-tool-wrappers"></a>
# Wrapper-ele instrumentelor proiectului

<a id="at-a-glance"></a>
## Privire de ansamblu

Algoritmii Node reutilizabili provin din arhiva tools ZIP fixată a Governance Kit. Directorul deține punctele de intrare stabile, fixture-urile native de componentă și politica explicită. JAR-ul Java nu conține surse Node.

| Responsabil | Atribuție |
|---|---|
| [Profil](governance/governance-profile.mjs) | Subiecți existenți, responsabilii validărilor, module și lățimi desktop |
| [Punte](governance/common-tools.mjs) | Verifică identitatea loader-ului înaintea importării instrumentelor comune |
| [Calificarea perechii](../docs/governance/Readme_Editions.md#paired-edition-qualification) | Pregătirea reactorului TestNG, ediția pereche și dovezile legate de sursă |
| [Cititoare pentru rezultate native](evidence/native-test-reports.mjs) | Validează TAP și Surefire prin biblioteca fixată |
| [Publicarea uneltelor Node](../config/atf-documentation-tools.json) | Identitățile fixate ale încărcătorului, arhivei și manifestului |
| Testele native de componentă | Păstrează intrările negative originale, reparările și contractele CLI |

<a id="execution-and-authority"></a>
## Execuție și autoritate

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Pin["Distribuție fixată"] -->|verifică| Loader["Loader comun"]
    Loader -->|admite| Engine["Algoritmi comuni"]
    Profile["Politica proiectului"] -->|configurează| Engine
    Engine -->|returnează| Finding["Constatare și remediere"]
    Native["Fixture-uri existente"] -->|testează| Engine
```

<details>
<summary><strong>Legendă — implementare, politică și limite</strong></summary>

- Loader-ul validează fiecare fișier arhivat și extras înaintea importării unui punct de intrare aprobat.
- Proiectul păstrează subiecții sursei și autoritatea dovezilor; mecanismele comune nu pot inventa acceptanța.
- Fixture-urile verifică contracte declarate. Nu execută aplicația și nu certifică o captură de browser.

</details>

<details>
<summary><strong>Referințe — responsabili întreținuți</strong></summary>

[Guvernanță](../atf-governance/README.md), [strategia de testare](../docs/testing/Testing.md), [profil](governance/governance-profile.mjs) și [puntea loader-ului](governance/common-tools.mjs).

</details>

<a id="portability-and-evidence"></a>
## Portabilitate și dovezi

Loader-ul independent cere Node în intervalul declarat; calificarea înregistrează runtime-ul exact. Căile se rezolvă din acest proiect, inclusiv dintr-un checkout cu spații. Cache-ul ignorat target/govtools este identificat prin versiune și digestul arhivei.

Arhiva comună furnizează propriile stiluri și resurse de cunoaștere canonice. Wrapper-ul proiectului selectează explicit contractul local întreținut. Proiectul analizat de motor rămâne o intrare separată.

Un loader schimbat, o arhivă lipsă, un membru extern, un fișier cache suplimentar sau un profil obligatoriu gol este refuzat cu indicații GOV-TOOLS. Restaurează octeții publicați și repetă fixture-ul original. Dovezile existente se păstrează; un hash actualizat nu reexecută sursa.

Revizia opțională tools este fixată separat de biblioteca Java neschimbată. Verificările native de adoptare compară legăturile exportate efectiv de fiecare fațadă întreținută cu modulul comun încărcat, inclusiv refuzul unei funcții copiate și controlul reparat. Acoperă exporturile declarate; echivalența JavaScript arbitrară și efectele CLI fără legătură rămân în afara verificării.

<details>
<summary><strong>Comenzi — verificări existente de componentă</strong></summary>

```powershell
node --test tools/governance/common-tools.test.mjs tools/testing/catalog.test.mjs tools/testing/run.test.mjs
node --test tools/verify-ui-e2e-audit.test.mjs atf-governance/tools/readme-rendering.test.mjs
```

Prima comandă verifică legăturile publicate, planul de execuție și recipisele rulărilor.
A doua folosește intrări sintetice de componentă și structuri de dovezi păstrate.
Ghidul de testare stabilește selecția E2E a aplicației.

</details>
