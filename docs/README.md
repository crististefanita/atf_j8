# Documentation map

Choose the decision you need to make. The root README explains the project; this
map routes deeper questions without repeating module catalogs or technology tables.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Question["Reader question"] -->|explore| Design["Architecture & settings"]
    Question -->|verify| Proof["Testing and reporting"]
    Question -->|maintain| Change["Governance and authoring"]
```

<details>
<summary><strong>Legend — reading routes</strong></summary>

- Arrows route a reader's question to its stable documentation owner.
- The routes describe reading order, not software dependencies or execution order.

</details>

<details>
<summary><strong>References — project and authoring owners</strong></summary>

[Project overview](../README.md); [Authoring contract](architecture/BestPractices.md); [Executable rules](../atf-governance/README.md).

</details>

| Reader decision | Owner | What it explains |
|---|---|---|
| Understand composition | [Architecture](architecture/Architecture.md) | Dependency direction, lifecycle and evidence ownership |
| Configure the framework | [Configuration](architecture/Configuration.md) | Public settings, validation and portable paths |
| Select verification | [Testing](testing/README.md) | Layers, existing scenarios and proof limits |
| Understand the application | [Practice Shop](PracticeShop.md) | Shared journeys, fixture preparation and UI/API scope |
| Read an original Shop outcome | [Results](testing/Results.md#match-original-shop-run) | Receipt, native result, audit and report from the same execution |
| Understand the reporting model | [Reporting](Reporting.md) | Checkpoints and rendered evidence |
| Review with source context | [RAG](RAG.md) | Cited context, policy authority and evidence admission |
| Review a change | [Governance](governance/Governance.md) | Executable rules, negative controls and repair hints |
| Reuse governance | [Shared library](governance/ATF_Governance_Library.md) | Pinned publication, local policy and adoption evidence |
| Write a useful document or test | [Best practices](architecture/BestPractices.md) | Concise structure, ownership and independent proof |
| Find pending work | [Active feedback](feedback/README.md) | Current local ToDos and observable closure criteria |

Module READMEs own their entry points, boundaries and component verification. [Artifacts](../artifacts/README.md) owns the published Extent catalog; auxiliary review evidence stays outside the project.

Commands remain in labeled closed disclosures.

## Indexes by responsibility

- [Architecture](architecture/README.md)
- [Governance](governance/README.md)
