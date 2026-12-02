# Governance library qualification

The receipt records native shared-governance controls and their existing reactor dependencies. Read status together with the selected scope and edition.

```mermaid
flowchart LR
    Inputs["Source and pinned pair"] --> Engine["Shared algorithms"]
    Engine --> Wrapper["Native policies"]
    Wrapper --> Proof["Scoped qualification"]
```

<details>
<summary>Legend — ownership and boundary</summary>

- Arrows connect selected inputs to algorithms, local policies and native results.
- Component qualification does not approve application behavior or a changed historical execution.

</details>

<details>
<summary>References — implementation and authority</summary>

[Native module](../../../../atf-governance/README.md); [Library contract](../../../../docs/ATF_Governance_Library.md).

</details>

| Evidence | What it establishes | Limit |
|---|---|---|
| [Qualification result](results.json) | Selection, native outcomes and library identity | Scope is explicit; this is neither a complete reactor nor a browser execution |
| [Current-source admission](../current-admission.json) | Actual CLI result and changed inputs | BLOCKED retains the original evidence boundary |
| [Retained admission](../retained-admission.json) | Original verdict and source baseline | Previous bytes remain intact |

<details>
<summary>Commands — the same owner with an owned cache</summary>

```powershell
$ownedMavenCache = Join-Path .. ('m2-' + (Split-Path $PWD.Path -Leaf))
mvn -B -ntp "-Dmaven.repo.local=$ownedMavenCache" -pl atf-governance -am test
```

Use a distinct cache for parallel consumers. Retain the native result with its actual selection; do not extend it to tests that did not execute.

</details>

## Refresh after live-source advancement

The current result qualifies the shared wrappers on the declaration-readability baseline. Native discovery retains all 78 original governance identities plus four adoption controls. Physical separation remains a local AST rule with the six original refusal and repair methods.

The [previous result](prior-results.json), original native XML and prior input snapshots preserve their captured source bases. The `prior-` admission files retain the earlier shared-library review; they do not establish freshness after this rebase. Current admission and documentation receipts are rerun after the updated source and prose are fixed.
