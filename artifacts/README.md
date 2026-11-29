# Artifact ownership

Generated output belongs to the isolated run. Keep native Surefire XML, process
status, source identity and the final report together when qualifying a run.

| Area | Responsibility |
|---|---|
| runs | Unique working output; ignored by Git |
| reports/current | Selected verified browser reports, published locally |
| External review dossier | Original failures, repaired acceptance and source-bound receipts |

Publish a selected report only after session closure, static inspection and
browser rendering checks. Name the retained HTML `extent-report.html` and keep
the native receipt beside it. Copying it preserves evidence; it does not rerun tests.
The renderer embeds its required assets; screenshot context and comparison values
remain part of the delivered HTML.
