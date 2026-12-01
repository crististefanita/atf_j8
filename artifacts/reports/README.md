# Selected reports

The local current directory holds only qualified copies selected from isolated
browser runs. Keep Playwright and Selenium in separate subdirectories with their
native execution receipt. Every retained Extent artifact is named
`extent-report.html`; a report from one engine does not prove the other.

Read [artifact ownership](../README.md) before publishing. Preserve existing
reports until their replacement is verified; never overwrite an open report as
an intermediate build step.

The retained [component report](accepted/reporting-component/extent-report.html)
is a readable proof of the adapter contract, not application acceptance. Its
source test and native receipt remain the authority.

Current JUnit acceptance is retained separately for [Playwright](accepted/playwright/README.md)
and [Selenium](accepted/selenium/README.md). Each bundle contains the original
Extent HTML, native XML and a source-bound receipt. Both ran the same existing
catalog method with four comparisons; slow startup remains visible in native
timing and does not become a performance acceptance claim.
