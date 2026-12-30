# API observations and explicit fixture preparation

This reusable module owns bounded JSON, redaction, request-start fences and an HTTPS client for explicit fixture preparation. It does not own application routes or assertions.

| Contract | Guarantee | Limit |
|---|---|---|
| TrafficJournal | Exact origin; immutable sanitized exchanges; bounded retention | Passive observations only; never dispatches a request |
| JsonEvidence | Reject duplicate keys, trailing content and excessive nesting | Redaction is a declared field policy, not arbitrary secret detection |
| ApiClient | One explicit HTTPS POST with a deadline through body reading | Response body capped at `262144` bytes |

Both adapters use the [Chromium capture profile](src/main/java/com/atf/api/ChromiumNetwork.java) and feed the same neutral exchange record.

- **Passive capture.** The journal ties observations to the original request and excludes late responses whose requests started before the fence. Lost windows cause a refusal.
- **Settlement.** The issuing journal settles a request token once, even after its exchange or diagnostic leaves bounded history.
- **Pending capacity.** When 256 requests are pending, the next matching request records `pending-capture-overflow` and is refused before insertion. Existing requests can still settle and free capacity.
- **Explicit preparation.** One HTTPS POST has a deadline through the entire body read. Expiry requests cancellation and may leave the outcome uncertain. Redirects and replays are disabled.
- **Verification.** [HTTPS checks](src/test/java/com/atf/api/ApiClientTest.java) cover the body deadline, size limit and one received POST. [Evidence checks](src/test/java/com/atf/api/ApiEvidenceTest.java) cover malformed JSON, unsafe destinations, stale windows and redaction.

[Shop](../atf-shop/README.md) owns business routes and keeps preparation separate from browser observations.
