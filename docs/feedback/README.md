# Active feedback

Only pending work, ordered P1, P2, P3. The owner and observable closure criterion
determine when the row is removed. Stable contracts belong in
[governance](../Governance.md).

Route shared Java source admission defects through the [library contract](../ATF_Governance_Library.md).

| ID | Priority | Owner | ToDo and closure criterion |
|---|---|---|---|
| F-074 | P2 | [API](../../atf-api/README.md) | Reject foreign and duplicate traffic settlements, even after eviction. A component check must confirm the exchange and diagnostic histories stay bounded and ordered |
| F-075 | P2 | [API](../../atf-api/README.md) | Apply the request deadline to response body reads. Prove a stalled body times out, the byte limit holds and the client sends only one request |
| F-076 | P2 | [UI](../../atf-ui/README.md) | Apply one deadline to readiness polling and each read. Prove a stalled read and a late success both emit one failure. UI mutations still execute at most once |
| F-078 | P2 | [Governance](../Governance.md) | Check the required Extent comparisons per scenario. The gate must reject a report whose case headers and outcomes pass while one case has lost its comparisons |
| F-069 | P3 | [Reporting](../../atf-reporting/README.md) | Match the original Extent reports to their saved execution evidence. Verify that Selenium report closure stays within 60 seconds. Route renderer defects to the library owner |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Add a path-specific diagnostic for malformed UTF-8. A mixed-corpus check must preserve valid citations and reject malformed sources selected explicitly |
