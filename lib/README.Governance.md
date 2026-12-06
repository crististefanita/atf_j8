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

- Coordinate: `atf.api:atf-governance-kit:1.0.0-g19`; Java 21, with no JUnit runtime dependency.
- Neutral dependency `atf.api:atf-core:1.0.0-c6` supplies the existing lexical analysis. It is separate from any consumer-defined Core module.
- Declare the library in `test` scope. Use `compile` only for `src/main` adapters in a test-support module; do not ship it with the application.
- Keep the JAR/POM pair in `lib/`. Maven `validate` installs the actual POM with its dependencies; do not generate an empty POM.

## Publication evidence

| Scope | Current evidence |
|---|---|
| Selected pair | [JAR g19](atf-governance-kit-1.0.0-g19.jar) · [POM g19](atf-governance-kit-1.0.0-g19.pom) |
| Producer native qualification | 198 tests; 0 failures/errors/skipped |
| Consumer acceptance | Original wrappers, profile and oracles execute separately |

<details>
<summary><strong>Identity — publication hashes and source seal</strong></summary>

```text
JAR SHA-256: 1cfe8f7ed00d95f2b7c7774777999b4352700ebd5081dc2089a7c3dfa7ffd380
POM SHA-256: 132016d169c57809219e34af18238e2319101f752e68c92140a274dd1de0f25f
Source seal: 3fccaf7e3ddd67f94bd0a7b302a476b41c40531572c0c1c31801f6c3e5c27c8a
```

</details>

## Verifiable contract

A wrong root, empty required inventory or unexecuted mandatory rule ID must stop verification. Findings retain the rule code, path, line, observation, requirement and repair hint.

Producer tests cover reusable algorithms. Local tests invoke shared rules and retain fixtures for project policy and integration.

Add a project-specific rule explicitly; it must not replace the required shared rule set.

## Maintenance

See the [distribution and acceptance contract](../docs/governance/ATF_Governance_Library.md) for ownership, loaded-binary verification and evidence limits.

Maintain algorithm changes and their regressions at the producer; product policies remain local.
