# Artifacts and ownership

Artifacts preserve original evidence separately from sources and recipes. The [report catalog](reports/README.md) provides the reading route; [releases](releases/README.md) retain at most the latest two identified qualifications.

| Area | Content | Retention |
|---|---|---|
| runs | Raw outputs and local diagnostics | Git-ignored; preserve failures until resolved |
| releases | Original Extent, named XML, audit and manifests | Latest two verified releases |
| reports | Reading guide and current review receipt | Maintained documentation, no duplicate HTML copies |

Every HTML is named extent-report.html. A result from one engine cannot prove the other. A component report does not certify the deployed application.

Qualify a new bundle before planning cleanup. [RAG](../docs/RAG.md) verifies source, selection and integrity; semantic and TAB MCP rendering reviews remain distinct obligations.
