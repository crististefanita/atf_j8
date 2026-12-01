# Accepted playwright report

The existing catalog scenario passed through JUnit Jupiter on 2026-12-01.
It ran in a real headless desktop browser with four business comparisons.

The observed native duration is 59.975 s, including lifecycle overhead. Phase
timings distinguish setup, body and teardown; they have different measurement
scopes from the native suite and are not a performance benchmark.

| Evidence | Meaning |
|---|---|
| [Extent report](extent-report.html) | Setup, actions, expected/observed checkpoints, viewport PNGs and final verdict |
| [Native result](native-results.xml) | One existing method passed, with no error or skip |
| [Verification receipt](verification.json) | Runner, engine, source/report hashes, observed duration and scope |

The [source method](../../../../atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java)
is shared by both providers. This report belongs to playwright; its startup and
execution duration is retained without claiming a performance benchmark.

The receipt binds the owned runtime sources as well as the test and artifacts.
The 1100 px MCP review found inner Actions-table scrolling in the shared
renderer. Functional acceptance does not close F-035 in
[feedback](../../../../docs/feedback/README.md).

The receipt inventory follows the selected-owner policy in
[governance](../../../../docs/Governance.md). Its metadata extension verified
byte identity with the recorded source baseline; original HTML/XML and the
execution date were not replaced by a claim of fresh acceptance.
