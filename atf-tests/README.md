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

Arrows describe this owner’s calls or evidence. Native component checks protect its local contract; real browser acceptance is selected independently.

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/test/java/com/atf/tests/ui/CatalogUiIT.java) | Keeps one business scenario independent of the selected engine |
| src/test | Private component checks and negative controls |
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
