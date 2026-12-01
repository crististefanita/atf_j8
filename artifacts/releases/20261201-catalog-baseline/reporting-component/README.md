# Accepted component report

`extent-report.html` is a retained snapshot produced by `ReportAdapterTest`.
It demonstrates the consumer contract only: `GIVEN` setup, `WHEN` actions,
`THEN` expected/actual checkpoints and the terminal Extent verdict.

This is not a new application scenario or browser acceptance. The test uses a
recording component port and the published `atf.api:atf-reporting:1.0.0-j27`
JAR. The source test, native receipt and independent artifact inspection remain
the authority; this HTML is a readable evidence copy.

Authoritative references are the [component test](../../../../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java)
and the [reporting contract](../../../../docs/Reporting.md). The original
[native XML](native-results.xml) is retained alongside the selected HTML.

The [verification receipt](verification.json) binds the HTML, native XML, test
and owned runtime sources to the Jupiter component results. Governance rejects
stale digests. Successful cleanup is visible as an explicit release step.
This snapshot was regenerated with Reporting 1.0.0-j27 on 2026-12-01.

The current bundle comes from qualification of the configuration layout.
The [input policy](../../../../docs/Governance.md) binds source, YAML under
config and provenance under lib. HTML/XML are original outputs of the execution
identified by the receipt, not copies of an earlier run.
