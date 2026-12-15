# API observations and explicit fixture preparation

This reusable module owns bounded JSON, redaction, request-start fences and an HTTPS client for explicit fixture preparation. It does not own application routes or assertions.

| Contract | Guarantee | Limit |
|---|---|---|
| TrafficJournal | Exact origin; immutable sanitized exchanges; bounded retention | Passive observations only; never dispatches a request |
| JsonEvidence | Reject duplicate keys, trailing content and excessive nesting | Redaction is a declared field policy, not arbitrary secret detection |
| ApiClient | One explicit HTTPS POST with a deadline through body reading | Response body capped at `262144` bytes |

Both adapters use the [Chromium capture profile](src/main/java/com/atf/api/ChromiumNetwork.java) for event names and buffer limits. The journal keeps only observations tied to the original request.

Both providers feed the same neutral exchange record. A late response from a request started before a fence remains outside that operation. Lost windows fail closed instead of silently omitting evidence.

Only the issuing journal can settle a request token. Settlement happens once, even after its exchange or diagnostic leaves the bounded history.

The HTTPS budget starts before dispatch and covers the complete response body. Expiry requests transport cancellation and may leave the POST outcome uncertain.

The client follows no redirects and does not replay the operation. A preparation POST remains separate from browser evidence.

[HTTPS component checks](src/test/java/com/atf/api/ApiClientTest.java) use a local TLS connection to verify a stalled body, the byte boundary and one received POST.

[Component controls](src/test/java/com/atf/api/ApiEvidenceTest.java) reject malformed JSON, unsafe destinations, stale windows and leaked private fields. [Application ownership](../atf-shop/README.md) keeps business routes separate.
