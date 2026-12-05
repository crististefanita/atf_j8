# Read outcomes and evidence

A result answers a declared question within a proof boundary. Read the original cause, comparisons and observed context before deciding whether a change is acceptable.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Question["Business question"] -->|sets| Oracle["Expected value"]
    Question -->|directs| Observation["UI / API evidence"]
    Oracle -->|informs| Verdict["Native outcome"]
    Observation -->|informs| Verdict
    Verdict -->|links| Review["Original Extent"]
    Review -->|supports| Decision["Review decision"]
```

<details>
<summary><strong>Legend — meaning and limits</strong></summary>

- An action shows what happened; a comparison decides whether the expectation was satisfied.
- UI-only evidence establishes a UI claim. Passive API evidence adds correlated exchanges without replaying mutations.
- A passed framework control does not establish that the deployed application passed.
- A native result and its original report describe the same invocation; another run cannot fill an evidence gap.

</details>

<details>
<summary><strong>References — result ownership</strong></summary>

[Strategy](README.md); [reporting contract](../Reporting.md); [native lifecycle](../../atf-junit/README.md); [accepted originals](../../artifacts/README.md).

</details>

## Interpret the result

| Observation | Meaning | Next decision |
|---|---|---|
| PASS | Owned comparisons and lifecycle completed successfully | Check the scope and original expected/observed values |
| FAIL | A comparison, operation, setup or cleanup failed | Preserve the first cause and supporting diagnostics before repair |
| SKIP | Explicit disabling or a native abort prevented acceptance | Explain the missing proof; do not promote it to a pass |
| Governance refusal | Evidence, ownership or documentation violates a contract | Follow the rule's owner, repair hint and recheck command |
| Native PASS · budget overrun | The functional verdict remains; measured acquisition, release or publication exceeded its declared ceiling | Keep the cohort unadmitted; preserve timings and diagnose before another qualification |
| Negative component control | The expected defect was rejected and a real repair accepted | Read the enclosing native result, not an inner diagnostic badge |

## Read one engine report

| Reading step | What to establish |
|---|---|
| Choose the scenario | Business intent and the named native method |
| Read GIVEN and WHEN | Setup context and actions performed by this invocation |
| Read a failed `await` | Named expectation, safely retained last observation, elapsed time and original cause |
| Inspect THEN | Independent expectations, observed values and comparison verdicts |
| Open evidence | Complete targets, captures, correlated API comparisons and explicit capture gaps where applicable |
| Check RESULT and cleanup | Terminal outcome, owned release result and separate timing; cleanup cannot erase a body failure |

`await` uses one monotonic deadline for polling, reading and evaluating readiness. On expiry, the audit records one failed observation.

If a browser read is still active, the lifecycle receipt records deferred release.

One original Extent report groups the existing scenarios for each configured engine. This groups publication only: every invocation keeps its own browser, data, comparisons and terminal outcome.

Both engines must support the same business propositions.


Current acceptance requires lifecycle schema `2` and `releaseStatus: RELEASED` for every invocation. Older-schema receipts retain historical value only.

Selenium lets the SDK close the session and verifies that the owned driver service has stopped. The lifecycle receipt measures the complete release separately against the 90-second qualification ceiling.

For current acceptance, audit schema `2` stores the run ID and the original HTML SHA-256.

Each Surefire testcase must contain exactly one matching `ATF_REPORT_RUN` line.

Historical evidence retains its original schema.

## Keep claims current

The [release catalog](../../artifacts/reports/README.md) owns the accepted reports. Source identities, native XML, lifecycle measurements and rendered-review receipts remain external.

Counts and timings are run facts, not a permanent strategy: retrieve them from the qualified evidence when investigating a result.

Compare engine selections by named methods and authored contracts. A new source digest, a clean document or an attractive report cannot replace a fresh execution when executable owners change.
