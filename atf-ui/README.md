# UI

The engine contract and audited actions return observations. Business comparisons own expected/actual values and preserve the original rejection.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Test["Consumer test"] -->|calls| Actions["UiActions"]
    Actions -->|dispatches to| Engine["UiEngine"]
    Actions -->|emits| Evidence["Neutral audit events"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- One branch delegates mechanics to UiEngine; the other publishes neutral audit events.
- Consumer expectations remain separate from completed actions.
- Component controls prove event and failure ownership, not deployed application behavior.

</details>

<details>
<summary><strong>References — source and proof boundary</strong></summary>

[Implementation](src/main/java/com/atf/ui/UiActions.java); [Verification](src/test/java/com/atf/ui/UiContractTest.java).

</details>


## Readiness deadline

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Wait["Readiness wait"] -->|shares| Deadline["One deadline"]
    Deadline -->|admits| Ready["Timely result"]
    Deadline -->|rejects| Failure["Failure evidence"]
    Failure -->|active read| Release["Deferred release"]
```

<details>
<summary><strong>Legend — deadline and release</strong></summary>

- One monotonic deadline covers polling, each read and the readiness decision.
- Expiry records one failure. A late observation cannot satisfy the wait.
- An active read keeps browser ownership until it exits. The invocation rejects further browser work.

</details>

<details>
<summary><strong>References — implementation and component proof</strong></summary>

[Wait implementation](src/main/java/com/atf/ui/UiActions.java) · [Component checks](src/test/java/com/atf/ui/UiContractTest.java)

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/ui/UiActions.java) | Observes state through the shared engine contract and publishes neutral evidence |
| [Browser API observation](src/main/java/com/atf/ui/api/BrowserApi.java) | Selects captured exchanges and preserves the failure cause. [Component checks](src/test/java/com/atf/ui/api/BrowserApiTest.java) |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/architecture/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary><strong>Run the owner with its required reactor dependencies</strong></summary>

```powershell
mvn -B -ntp -pl atf-ui -am test
```

Use [Testing](../docs/testing/README.md) for browser opt-in, initialization and evidence.

</details>

DOM observation and passive traffic capture are neutral ports. Bounded waits repeat only state reads, never mutations. [API](../atf-api/README.md) owns the journal and redaction.
