# Evidence releases

Each identifier owns original files and an exact release.json. Keep at most the latest two verified releases; index.json declares the current and previous selection. Unsuccessful bundles remain local diagnostics and are not promoted as acceptance.

| Bundle | Scope | Interpretation |
|---|---|---|
| [20261201-practice-shop](20261201-practice-shop/README.md) | Six methods per engine | Native and UI/API evidence; partial 1100 px rendering |
| [20261201-catalog-baseline](20261201-catalog-baseline/README.md) | Both-engine catalog and Reporting component | Historical, bound to its pinned source |

Before rotation verify integrity, named selection and evidence limits. The [retention policy](../../atf-rag/src/main/java/com/atf/rag/ReleasePolicy.java) plans without automatic deletion; the [RAG process](../../docs/RAG.md) requires qualification before cleanup.
