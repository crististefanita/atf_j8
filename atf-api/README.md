# API observations and explicit fixture preparation

This reusable module owns bounded JSON, redaction, request-start fences and an HTTPS client for explicit fixture preparation. It does not own application routes or assertions.

| Contract | Guarantee | Limit |
|---|---|---|
| TrafficJournal | Exact origin; immutable sanitized exchanges; bounded retention | Passive observations only; never dispatches a request |
| JsonEvidence | Reject duplicate keys, trailing content and excessive nesting | Redaction is a declared field policy, not arbitrary secret detection |
| ApiClient | One explicit HTTPS POST; no redirects or automatic retry | Preparation cannot become evidence of a browser request |

Both providers feed the same neutral exchange record. A late response from a request started before a fence remains outside that operation. Lost windows fail closed instead of silently omitting evidence.

Only the issuing journal can settle a request token. Settlement happens once, even after its exchange or diagnostic leaves the bounded history.

[Component controls](src/test/java/com/atf/api/ApiEvidenceTest.java) reject malformed JSON, unsafe destinations, stale windows and leaked private fields. [Application ownership](../atf-shop/README.md) keeps business routes separate.
