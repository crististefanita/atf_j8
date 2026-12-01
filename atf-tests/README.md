# Application tests

Pages and application expectations stay here. Main contains helpers; test contains annotated checks. CatalogUiIT has no engine branch or vendor import.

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
| src/test | The existing application scenario shared by both engines |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-tests -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>

The ui profile selects the catalog example. Its page selectors describe the configured Practice Software Testing deployment; another application supplies its own pages.
