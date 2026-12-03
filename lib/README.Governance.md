<a id="governance-kit"></a>
# Governance Kit — shared rules, local policies

## At a glance

Governance Kit provides one implementation of portable documentation and source checks. The consuming project retains its inventory, explicit profile and JUnit tests that decide acceptance.

| Responsibility | Owner | Boundary |
|---|---|---|
| Algorithms, diagnostics and negative regressions | Library | No application rules |
| Modules, exceptions and additional requirements | Consumer | No copied algorithms |
| JUnit selection and execution evidence | Local wrapper | No implicit test discovery from a JAR |

## Integration

- Coordinate: `atf.api:atf-governance-kit:1.0.0-g2`; Java 21, with no JUnit runtime dependency.
- Neutral dependency `atf.api:atf-core:1.0.0-c6` supplies the existing lexical analysis. It is separate from any consumer-defined Core module.
- Declare the library in `test` scope. Use `compile` only for `src/main` adapters in a test-support module; do not ship it with the application.
- Keep the JAR/POM pair in `lib/`. Maven `validate` installs the actual POM with its dependencies; do not generate an empty POM.

## Publication evidence

| Scope | Current evidence |
|---|---|
| Selected pair | [JAR g2](atf-governance-kit-1.0.0-g2.jar) · [POM g2](atf-governance-kit-1.0.0-g2.pom) |
| Producer native qualification | 127 tests; 0 failures/errors/skipped |
| Consumer acceptance | Original wrappers, profile and oracles execute separately |

<details>
<summary>Identity — publication hashes and source seal</summary>

```text
JAR SHA-256: 46aac3806af4afc3f545a5951753aef1e9d363744456caabba82086d8209c882
POM SHA-256: 4a634a4b74bbc2949ad4aac21fc3a9687ec713321b4e4f90cf4e0459101615ba
Source seal: 38d7005538cf4c00a1a025cb8e1f6d5695830d4176395544983ba1a350c5f9f2
```

</details>

## Verifiable contract

A wrong root, empty required inventory or unexecuted mandatory rule ID must stop verification. Findings retain the rule code, path, line, observation, requirement and repair hint.

Local tests invoke shared rules and retain their negative fixtures. Add a project-specific rule explicitly; it must not replace the required shared rule set.

## Maintenance

See the [distribution and acceptance contract](../docs/ATF_Governance_Library.md) for ownership, loaded-binary verification and evidence limits. Maintain algorithm changes and their regressions at the producer; product policies remain local.
