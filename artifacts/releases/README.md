# Evidence releases

Each identifier owns original files and an exact release.json. Keep at most the latest two verified releases; index.json declares the current and previous selection. Unsuccessful bundles remain local diagnostics and are not promoted as acceptance.

| Bundle | Scope | Interpretation |
|---|---|---|
| [20261202-shop-owned](20261202-shop-owned/README.md) | Six methods per engine | Shop ownership; complete comparisons and 1100 px Actions |
| [20261202-actions-fit](20261202-actions-fit/README.md) | Six methods per engine | Native and UI/API evidence; Actions verified at 1100 px |

Before rotation verify integrity, named selection and evidence limits. The [retention policy](../../atf-rag/src/main/java/com/atf/rag/ReleasePolicy.java) plans without automatic deletion; the [RAG process](../../docs/RAG.md) requires qualification before cleanup.
