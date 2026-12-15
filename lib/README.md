<a id="published-governance"></a>
<a id="published-governance-libraries"></a>
# Biblioteci publicate pentru guvernanță

<a id="at-a-glance"></a>
## Privire de ansamblu

Acest director conține intrări imuabile pentru guvernanță. Framework-ul păstrează modulele aplicației și executantul TestNG. Producătorul comun deține mecanismele portabile de validare; adaptoarele locale declară politicile ATF și păstrează testele native de acceptanță.

| Publicație | Responsabilitate | Mediu de execuție |
| --- | --- | --- |
| Governance Kit `1.0.0-g20` | Surse, documentație, admitere Git și dovezi native | Java 21 |
| Core neutru `1.0.0-c6` | Fapte lexicale folosite de Governance Kit | Java 21 |
| Instrumente de guvernanță `1.0.0-g2-t6` | Motoare Node reutilizabile și resurse de execuție verificate | Node.js `>=24.22.3 <25` |

Modulele aplicației continuă să țintească Java 11. Numai `atf-governance` folosește Java 21. Core-ul neutru `atf.api:atf-core` și modulul aplicației `com.ai:atf-core` sunt dependențe distincte.

<a id="distribution-and-verification"></a>
## Distribuție și verificare

- Păstrează fiecare JAR împreună cu POM-ul publicat exact. Faza Maven `validate` de la rădăcină instalează aceste perechi înainte de compilarea adaptoarelor locale.
- Încărcătorul instrumentelor verifică arhiva fixată, manifestul și resursele de execuție. Folosește profilul local explicit al proiectului și un cache generat sub `target/`.
- [Proveniența](library-provenance.json) înregistrează coordonatele active, hash-urile și limitele calificării. Dovezile producătorului nu înlocuiesc acceptanța consumatorului. [Calificarea producătorului](https://github.com/crististefanita/atf_j0/blob/main_RO/release/governance-legend-markup/README.md).
- Versiunile anterioare rămân în istoricul Git. Fișierele active conțin o singură pereche selectată pentru fiecare rol; nu suprascrie coordonate imuabile cu alți octeți.

<a id="ownership"></a>
## Responsabilități

[Controalele locale ale modificărilor testelor](../docs/governance/ATF_Test_Changes_Baseline.md) folosesc poarta publicată cu selecțiile TestNG ale proiectului.

Consultă [guvernanța comună](../docs/governance/shared/README.md) pentru responsabilitatea regulilor, controale negative și indicații de remediere. [Harta reutilizării](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/Shared_Governance_Reuse_Map.md) a producătorului descrie mecanismele comune. Politicile specifice proiectului rămân documentate în acest repository.
