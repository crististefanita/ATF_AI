<a id="published-governance"></a>
# Published governance libraries

## At a glance

This directory contains immutable inputs for governance. The framework keeps its application modules and TestNG runner. The shared producer owns portable validation mechanisms; local adapters declare ATF policies and preserve native acceptance tests.

| Publication | Responsibility | Runtime |
| --- | --- | --- |
| Governance Kit `1.0.0-g20` | Source, documentation, Git admission and native evidence | Java 21 |
| Neutral Core `1.0.0-c6` | Lexical facts used by Governance Kit | Java 21 |
| Governance tools `1.0.0-g2-t6` | Reusable Node engines and verified runtime assets | Node.js `>=24.22.3 <25` |

The application modules continue to target Java 11. Only `atf-governance` uses Java 21. Neutral `atf.api:atf-core` and the application's `com.ai:atf-core` are distinct dependencies.

## Distribution and verification

- Keep each JAR with its exact published POM. Root Maven `validate` installs those pairs before compiling local adapters.
- The tools loader verifies the pinned archive, manifest and runtime assets. It uses the explicit local project profile and a generated cache under `target/`.
- [Provenance](library-provenance.json) records active coordinates, hashes and qualification scope. Producer evidence does not replace consumer acceptance. [Producer qualification](https://github.com/crististefanita/atf_j0/blob/main/release/governance-legend-markup/README.md).
- Previous releases remain in Git history. Active files contain one selected pair per role; do not overwrite immutable coordinates with different bytes.

## Ownership

[Local test-change controls](../docs/governance/ATF_Test_Changes_Baseline.md) use the published gate with this consumer’s TestNG selections.

See [shared governance](../docs/governance/shared/README.md) for rule ownership, negative controls and repair hints. The producer's [reuse map](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/Shared_Governance_Reuse_Map.md) describes the common mechanisms. Project-specific policies remain documented in this repository.
