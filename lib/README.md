# Published Reporting library

## At a glance

J8 uses `atf.api:atf-reporting:1.0.0-j35` on Java 21. The root `validate` phase prepares the exact pair in `target/published-reporting`.

The local `com.atf:atf-reporting` adapter supplies the Shop observations and keeps the `GIVEN` / `WHEN` / `THEN` / `RESULT` audit contract.

| File | Purpose |
|---|---|
| [JAR](atf-reporting-1.0.0-j35.jar) | Renderer, contracts and embedded assets |
| [POM](atf-reporting-1.0.0-j35.pom) | Exact dependency declaration |
| [Provenance](library-provenance.json) | Published pair and source identities |

## Reporting package adopted here

Reporting preserves an explicitly supplied PNG at a setup checkpoint, including a checkpoint without actions or comparisons.

The producer binds the physical pair to source and native tests. J8 verifies the loaded JAR and its local adapter through its own Maven selection.

[Producer qualification](https://github.com/crististefanita/atf_j0/blob/main/release/reporting/1.0.0-j35/README.md) · [Consumer verification](reporting-verification.json)

## Source companion

The reproducible companion preserves Java sources, resources and the versioned POM from the sealed producer tree. J8 checks the source and runtime CSS byte for byte.
[Source archive](atf-reporting-1.0.0-j35-sources.jar)

## Configuration

| Case | Resolution |
|---|---|
| Explicit Reporting path | Use the selected configuration |
| Default discovery | Check `atf.yaml/yml` and `config/atf.yaml/yml` at each ancestor |
| Project-relative output | Set `reporting.extent.outputDirectoryBase: project` |

## Shared governance

Governance Kit supplies portable checks. J8 owns its selection and package acceptance.
[Governance Kit](README.Governance.md) · [Distribution contract](../docs/governance/ATF_Governance_Library.md)
