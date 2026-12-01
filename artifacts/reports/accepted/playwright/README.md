# Accepted playwright report

The existing catalog scenario passed through JUnit Jupiter on 2026-12-01.
It ran in a real headless desktop browser with four business comparisons.

| Evidence | Meaning |
|---|---|
| [Extent report](extent-report.html) | Setup, actions, expected/observed checkpoints, viewport PNGs and final verdict |
| [Native result](native-results.xml) | One existing method passed, with no error or skip |
| [Verification receipt](verification.json) | Runner, engine, source/report hashes, observed duration and scope |

The [source method](../../../../atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java)
is shared by both providers. This report belongs to playwright; its startup and
execution duration is retained without claiming a performance benchmark.
