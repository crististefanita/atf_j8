# Evidence releases

Each identifier owns original files and an exact release.json. Keep at most the latest two verified releases; index.json declares the current and previous selection. Unsuccessful bundles remain local diagnostics and are not promoted as acceptance.

| Bundle | Scope | Interpretation |
|---|---|---|
| [20261202-source-readability](20261202-source-readability/README.md) | Six methods per engine | Formatted sources; original evidence and 1100 px Actions |
| [20261202-shop-owned](20261202-shop-owned/README.md) | Six methods per engine | Shop ownership; complete comparisons and 1100 px Actions |

Before rotation verify integrity, named selection and evidence limits. The [retention policy](../../atf-rag/src/main/java/com/atf/rag/ReleasePolicy.java) plans without automatic deletion; the [RAG process](../../docs/RAG.md) requires qualification before cleanup.
