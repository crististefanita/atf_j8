# Application tests

JUnit entry points and simple catalog page helpers stay here. Reusable purchase stages, selectors and API validation belong to [Shop](../atf-shop/README.md). All six methods are engine-neutral.

```mermaid
flowchart LR
    Cases["Six shared methods"] --> Pages["Catalog pages"]
    Cases --> Shop["Shop stages"]
    Pages --> UI["Neutral UI actions"]
    Shop --> UI
    UI --> Verdict["Owned comparisons"]
```

<details>
<summary>Legend — ownership and proof</summary>

- Arrows show the catalog and purchase routes converging on the same neutral UI contract.
- Each of the six methods uses the configured provider and retains its explicit comparison owner.
- UI-only and UI+API modes have different evidence scope; provider selection cannot change their business intent.

</details>

<details>
<summary>References — source and proof boundary</summary>

[Implementation](src/main/java/com/atf/tests/ui/ProductPage.java); [Verification](src/test/java/com/atf/tests/ui/CatalogUiIT.java).

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/test/java/com/atf/tests/ui/CatalogUiIT.java) | Keeps one business scenario independent of the selected engine |
| src/test | Six application methods shared by both engines |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -Pui -pl atf-tests -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>

The ui profile selects the catalog check and all five purchase scenarios. Prepare the existing account using the [scenario contract](../docs/PracticeShop.md). The [RAG review](../docs/RAG.md) evaluates RAG and ATF quality independently of test verdicts.

The [evidence contract](governance/README.md) owns review selection and UI/API rules; these do not belong in the shared RAG algorithm.
