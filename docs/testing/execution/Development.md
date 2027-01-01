# Isolated development and synchronization

Verification uses a full JDK 21. Application modules retain their Java 11 target; the [governance library boundary](../../governance/shared/README.md) requires Java 21 only in governance.

## Working roles

| Location role | Purpose |
|---|---|
| Development checkout | Source and documentation edits on main |
| Live checkout | Separate synchronization target for verified checkpoints |
| External work root | Disposable validation copies, shared caches and preserved run evidence |
| main_mcp branch | Preserved original implementation |

Build in a disposable copy of the intended source checkpoint. Use a fresh
validation copy or a unique evidence location for each acceptance run.

- **Governed profile.** Start the [test runner](../Testing.md#governed-test-runs)
  from the clean checkout. It prepares the validation copies and indexes the
  results in the caller's ignored artifacts/runs directory.
- **Manual Maven run.** Resolve the external paths from the development reactor
  root before creating directories. Prepare a unique validation copy and run
  Maven from that copy's reactor root.

For the manual route, use `ATF_WORK_ROOT` or a sibling `.atf-work` directory
outside both source checkouts. Resolve the paths with the following recipe.

<details>
<summary><strong>Resolve the external validation paths</strong></summary>

```powershell
$projectRoot = (Get-Location).Path
$workRootInput = if ($env:ATF_WORK_ROOT) {
    $env:ATF_WORK_ROOT
} else {
    Join-Path (Split-Path -Parent $projectRoot) '.atf-work'
}
$workRoot = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($workRootInput)
$validationRoot = Join-Path $workRoot 'validation'
$mavenCache = Join-Path $workRoot 'cache/m2'
$evidenceRoot = Join-Path $workRoot 'runs'
```

</details>

In feedback, `${ATF_WORK_ROOT}/…` identifies a location under the resolved external root. Use the actual path in PowerShell.

<a id="checkpoint-workflow"></a>
## Checkpoint workflow

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 14px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Edit["Edit"] -->|freeze| Stage["Snapshot"]
    Stage -->|check| Verify["Verify"]
    Verify -->|publish| Sync["Sync"]
    Verify -. failure .-> Edit
    Sync -. drift .-> Stage
```

<details>
<summary><strong>Legend — checkpoint review</strong></summary>

- The solid path takes an isolated snapshot through verification to synchronization.
- A failed check returns to editing. Drift requires a new snapshot and renewed verification.

</details>

1. Inspect the development and live Git bases and pending changes. Record the
   observed gap and a checkable acceptance criterion in
   [feedback](../../feedback/README.md).
2. Edit only the development checkout. Keep library changes in their owning
   module and product support in atf-tests.
3. Prepare a separate snapshot containing the complete intended source state.
   Preserve its provenance, including the base commit and any uncommitted diff
   used for validation.
4. Run affected native checks, the local/governance suite and browser/reporting
   acceptance as appropriate. The [command cookbook](Testing_Commands.md) owns execution recipes.
5. Preserve failed observations and inspect artifacts. Review the source and
   documentation diff, then commit the verified checkpoint on main.
6. Reconcile and qualify the Romanian documentation against the chosen main
   checkpoint using
   the [edition workflow](../../governance/Readme_Editions.md#synchronization-and-review).
   Recheck both source branches, their remote refs and the live checkout for
   concurrent changes. If they have drifted, preserve those changes and verify
   the reconciled pair before publishing. Publish the verified main and main_RO
   checkpoints with normal fast-forward pushes.
7. Update each live checkout after publication. Fetch the published ref and
   merge the corresponding origin branch with `--ff-only`. For that branch,
   compare the exact commit in development, live and on the remote.

Git synchronization brings the tracked source and maintained documentation
into live. Use the following locations for the outputs.

- Keep build output, downloaded browser binaries, caches and intermediate logs
  in the external validation and evidence directories.
- When the owner explicitly selects proof, publish only the minimal set.
  Copy one audited Extent reader for retained UI per engine to
  artifacts/reports/current in live and one Atlas HTML per project to
  ${ATF_EVIDENCE_ROOT}/atlas/current. The [artifact publication contract](../../../artifacts/README.md)
  governs these ignored local destinations independently of Git and builds.
- Keep governed run bundles under the caller’s ignored artifacts/runs directory.
  Preserve selected checkpoints in external history when they require long-term retention.
- Keep temporary render controls and prior Atlas captures in external history.
- The publication inventory records captured source identities; selecting a
  snapshot does not make it the latest HEAD.

Do not run simultaneous builds in the same directory, stop unrelated processes,
overwrite previous evidence, use `reset --hard` or use `git clean` for synchronization.

## Module and documentation changes

Update a module's README when its public contract, dependencies, resources or
verification changes. Keep the [root overview](../../../README.md) concise.
Project rules belong in these owner guides; main does not carry `AGENTS.md`
or an active agent/skill instruction layer.
[Architecture](../../architecture/Architecture.md) owns cross-module boundaries; package READMEs
explain local implementation responsibilities. The canonical
[review policy](../../governance/Code_And_Documentation_Policy.md) owns the checklist;
module guides describe only its concrete application.

Governance in atf-governance checks module ownership, source boundaries and maintained
documentation. Changes to a guard should retain a useful failing fixture or
behavioral regression; a source move alone does not justify weakening a
boundary.

## Feedback and closure

Record what happened, what you expected, who owns the issue and how to
reproduce it. Close the feedback item after its stated checks pass. Record the
source checkpoint, exact command and retained external artifacts as closure
evidence.

Keep historical evidence at its original scope. Move durable rules into the
owning document and keep active work visible in the
[feedback register](../../feedback/README.md).
