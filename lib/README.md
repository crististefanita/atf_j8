# Published Reporting library

The selected pair is atf.api:atf-reporting:1.0.0-j31. Java 21 is required.
It is a new J0 publication of the reporting library used by J1; ATF preserves the complete original pair.

| File | Meaning |
|---|---|
| [JAR](atf-reporting-1.0.0-j31.jar) | Standalone renderer, contracts and embedded assets |
| [POM](atf-reporting-1.0.0-j31.pom) | Exact transitive dependency declaration |
| [Provenance](library-provenance.json) | Coordinates, SHA-256 and original producer package evidence |

The root validate phase prepares this pair in target/published-reporting. A project-local file repository resolves that publication without replacing a JAR already in use by another consumer.

The local com.atf:atf-reporting module is the consumer adapter, not another renderer. No J0 Core or Test Kit dependency is needed by the standalone reporting contract.

The consumer keeps the J1-aligned audit contract (`GIVEN`/`WHEN`/`THEN`/`RESULT`) in its own adapter and component checks.

It does not copy producer sources; the published JAR remains the exact byte-qualified pair.

Historical producer counts are provenance; ATF acceptance has separate native
results. A file copy or directory rename is neither a new release nor a test run.

Git preserves the published POM as exact bytes through an explicit -text attribute. Runtime-origin governance also hashes the JAR actually loaded by Maven; matching a catalog entry alone is insufficient.

An explicit Reporting configuration path takes priority.

| Case | Resolution |
|---|---|
| No explicit path | Check `atf.yaml/yml` and `config/atf.yaml/yml` at each ancestor |
| YAML inside `config` | `reporting.extent.outputDirectoryBase: project` keeps output under the project |

J0 owns library code, tests and [feedback](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Reporting_Feedback.md).

The manifest belongs only at lib/library-provenance.json. Recorded jar/pom
paths stay relative to the project root; relocation preserves original bytes.

## Shared governance

[Governance Kit](README.Governance.md) supplies portable algorithms; the [contract](../docs/governance/ATF_Governance_Library.md) describes distribution and local acceptance.

## Derived publication source

The current renderer is derived from the recorded producer baseline. Its compact navigation and evidence insets are library changes, not consumer overrides.

The [published source archive](atf-reporting-1.0.0-j31-sources.jar) contains the actual Java/resources and versioned POM; provenance identifies changed producer inputs and the archive digest.

The upstream commit identifies the base, not an unmodified publication. Native producer controls and consumer acceptance remain separate.
