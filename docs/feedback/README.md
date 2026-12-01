# Maintenance feedback

Keep active findings and the current review evidence here. Accepted rules
belong to [governance](../Governance.md) and the [reporting contract](../Reporting.md).
[Previously reviewed history](https://github.com/crististefanita/atf_j8/blob/c09cd145a755215e704bebdfcd99075423448ce4/docs/feedback/README.md)
remains in Git; historical results do not become current executions.

## Active finding

| ID | Finding | Status | Acceptance |
|---|---|---|---|
| F-035 | At 1100 px the 456 px Actions table exceeds its approximately 440 px container | OPEN — PRODUCER | [Reporting](../../atf-reporting/README.md): the producer owns responsive table repair; TAB MCP review does not accept shortened evidence |

| Priority /100 | Observed quality /100 |
|---|---|
| 95 | 88 |

The page fits the viewport; scrolling is inside the table. Selected HTML stays
original, without a CSS fork. Functional acceptance does not qualify the entire
renderer. The most recent visual inspection remains the previous run's review.

## Comparative review — 2026-12-01

| ID | Verified gap | Status | Acceptance |
|---|---|---|---|
| F-039 | Partial inventories could miss Core, SPI, descriptor or Maven-model changes | CLOSED | [Evidence inventory](../../atf-governance/src/main/java/com/atf/governance/evidence/EvidenceInputRules.java): complete selected owners and omission/alteration probes |
| F-040 | Parity could accept changed Java recipes, Mermaid relationships or numeric claims | CLOSED | [Parity](../../atf-governance/src/main/java/com/atf/governance/documentation/EditionParityRules.java): corresponding executable material, topology, tables and numbers |
| F-041 | Feedback identities, owners and comparative scores had no owned validation | CLOSED | [Feedback](../../atf-governance/src/main/java/com/atf/governance/documentation/FeedbackRules.java): unique identities, active ownership and source-pinned scores of 1–100 |
| F-042 | An existing file could hide a missing Markdown anchor | CLOSED | [Navigation](../../atf-governance/src/main/java/com/atf/governance/documentation/MarkdownAnchors.java): real targets; examples, comments and data-id are not anchors |

<a id="comparison-baselines"></a>

### Comparison baselines

| Reference | Revision | Inspected contracts |
|---|---|---|
| Library consumer | a55f1ce | [Contract](https://github.com/crististefanita/atf_j1/blob/a55f1ce6b0b89f1b7447f439b39d002074455690/atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java); [Practice](https://github.com/crististefanita/atf_j1/blob/a55f1ce6b0b89f1b7447f439b39d002074455690/docs/README_Atf_DocumentationBestPractices.md) |
| UI/API reference | 7267aac | [Contract](https://github.com/crististefanita/ATF_AI/blob/7267aac23aa42b6e03787eb87d033f4d444bb289/atf-governance/src/test/java/com/atf/governance/FeedbackGovernanceTest.java); [Practice](https://github.com/crististefanita/ATF_AI/blob/7267aac23aa42b6e03787eb87d033f4d444bb289/atf-governance/src/test/java/com/atf/governance/DocumentationPublicationGovernanceTest.java) |
| Whist | 1ba559a | [Contract](https://github.com/crististefanita/whist/blob/1ba559a4bc772b39292196de98930526eed171fa/atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ReleaseIntegrity.java); [Practice](https://github.com/crististefanita/whist/blob/1ba559a4bc772b39292196de98930526eed171fa/atf-tests/src/test/java/atf/tests/governance/documentation/feedback/FeedbackIndexGovernanceTest.java) |

References were read at committed revisions. Local changes in progress in the
consumer and Whist are excluded. Their tests were not run during this review.
The comparison covers source contracts and control design, not performance,
complete product coverage or comparative operational qualification.

<a id="comparison-scorecard"></a>

### Ratings for the inspected scope

| Axis | Current | Consumer | UI/API | Whist |
|---|---|---|---|---|
| Verdict ownership | 98 | 98 | 98 | 98 |
| Source and evidence provenance | 97 | 98 | 97 | 98 |
| Module cohesion and reuse | 96 | 97 | 96 | 96 |
| Documentation and navigation | 97 | 98 | 98 | 97 |
| Governance negative controls | 98 | 98 | 98 | 98 |
| Configuration and portability | 96 | 97 | 96 | 96 |
| Feedback maintainability | 97 | 98 | 98 | 98 |

Scores are engineering judgments with uncertainty of a few points. A rating
of 95–97 indicates a strong baseline with explicit limits; 98–99 requires broad
negative controls and mature traceability. No rating certifies the whole project.

### Adopted lessons and retained boundaries

- The consumer protects published pairs and CodeSource; we adopt selected-owner inventories, not its application architecture.
- The UI/API reference binds document review to source and protects navigation; we strengthen edition parity and local anchors.
- Whist checks exact inventories, native JUnit results and payloads; we adopt the distinction between execution, retention and history.
- The neutral scenario and small modules remain local strengths. No release framework or business scenarios are added.

### Current review evidence

Retained inventories have 89 input bindings: 33 per engine and 23 for the
component. They include runtime source, descriptors, POMs, configuration and
the selected Reporting pair. This is a declared owner closure; it does not
claim every class executed or qualify the entire supply chain.

Additional inputs were compared as raw Git blobs with revision
89a29d001a427dd5afece2207325846fd4531db1. HTML/XML and original execution
identity stayed unchanged. Extending metadata is retrospective review, not
a fresh E2E run. Runtime and application sources were not changed.

Verification: 76 local component/governance tests, including 47 governance
checks, and 21 paired documents. Fourteen new controls include negative probes
and repairs. Historical TestSuite XML under target is excluded from current
execution counts. No E2E or reference-repository tests were run.
