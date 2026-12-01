# Accepted playwright report

The existing catalog scenario passed through JUnit Jupiter on 2026-12-01.
It ran in a real headless desktop browser with four business comparisons.

The observed native duration is 114.47 s, including lifecycle overhead. Phase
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

The current bundle comes from qualification of the configuration layout.
The [input policy](../../../../docs/Governance.md) binds source, YAML under
config and provenance under lib. HTML/XML are original outputs of the execution
identified by the receipt, not copies of an earlier run.

Historical evidence: current purchase sources require separate qualification.
