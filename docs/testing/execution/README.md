# Test execution and synchronization

<a id="overview"></a>

## At a glance

Start with the behavior you want to verify. Use the supported command, then read the result at the scope of the selection.

| I want to | Open | What to check |
|---|---|---|
| Choose the smallest test and find its owner | [Proof boundary](../ATF_TestingStrategy.md#choose-the-proof-boundary) · [Test ownership](../Module_Test_Ownership.md) | The check can observe the behavior in question. |
| Run a profile, API check or real browser probe | [Standalone profiles](Testing_Commands.md#standalone-execution) · [Selective checks](Testing_Commands.md#selective-checks) · [Browser preparation](Testing_Commands.md#browser-preparation-and-checks) | The selection and prerequisites match the environment. |
| Prepare and synchronize a work copy | [Development workflow](Development.md#checkpoint-workflow) | Record the source revision before running and synchronize the verified change. |
| Qualify both documentation editions | [Quick peer checks](../../governance/Readme_Editions.md#paired-edition-preflight) · [Paired edition qualification](../../governance/Readme_Editions.md#paired-edition-qualification) | Both revisions have their own native results. |
| Inspect a verdict or an Extent report | [Native reports](../../quality/Review_Evidence.md#native-test-evidence) · [Rendered report acceptance](Testing_Commands.md#reporting-acceptance) · [Edition audit](../../governance/Readme_Editions.md#audit-downloaded-evidence) | The original results support the stated scope. For an edition audit, confirm the revision pair and the receipt hash. |

[Documentation index](../../README.md) · [Artifact retention](../../../artifacts/README.md)
