# Application tests

JUnit entry points and simple catalog page helpers stay here. Reusable purchase stages, selectors and API validation belong to [Shop](../atf-shop/README.md). All six methods are engine-neutral.

```mermaid
flowchart LR
    Intent["Catalog intent"] --> Pages["Application pages"]
    Pages --> UI["Shared UI actions"]
    UI --> Verdict["Auditable comparisons"]
```

<details>
<summary>Legend — ownership and proof</summary>

- Arrows trace catalog intent through page helpers and neutral actions to explicit comparisons.
- The same method reads the deployed catalog through either configured provider.
- Purchase-action text is observed; stock, enablement and purchasing are outside this scenario.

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
