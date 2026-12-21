# Lifecycle measurements

## At a glance

Lifecycle timings help locate time spent in the browser provider, scenario setup and report publisher. Start with the original audit and match each timing to its test identity.

## Where time goes

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Acquire["Acquire"] -->|supplies| Setup["Set up"]
    Setup -->|enables| Checks["Checks"]
    Checks -->|then| Release["Release"]
```

<details>
<summary><strong>Legend — phases and measurement scope</strong></summary>

- Acquisition covers the browser provider and SDK startup. Preparation covers application fixture work.
- Checks cover the existing scenario and its comparisons. The lifecycle record tracks acquisition, preparation and release.
- Report open and close are measured for the whole selection. They have their own timing fields.

</details>

<details>
<summary><strong>References — timing and evidence owners</strong></summary>

- [JUnit timing capture](../../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java)
- [Report evidence review](../../atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java)

</details>

## Read the timing record

| Timing | How to read it |
|---|---|
| `acquireMillis` | Time to obtain the browser resources for the selected provider |
| `prepareMillis` | Scenario setup, including the fixture and its operations |
| `releaseMillis` | Time to release the resources owned by the invocation |
| `reportOpenMillis` and `reportCloseMillis` | Publication costs for the full selection |

## Qualification limits

The [selection evidence rule](../../atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java) owns the phase ceilings. Use them with the original measurements for the same engine and selection.

| Phase | Ceiling |
|---|---|
| Browser acquisition | 90 seconds for the first invocation and 60 seconds for subsequent invocations |
| Browser release | 90 seconds per invocation |
| Extent report open | 30 seconds for the selection |
| Extent report close | 60 seconds for the selection |

Preparation is measured separately from browser acquisition. Report publication measures the whole selection, while browser release belongs to each invocation.

The [Windows profile-lock test](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumProfileTest.java) exercises profile cleanup. The [JUnit lifecycle test](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java) checks one shared report with independent browser invocations.

The [selection evidence tests](../../atf-governance/src/test/java/com/atf/governance/review/SelectionEvidenceRulesTest.java) check how the recorded lifecycle is admitted.

## Compare samples

- Group runs by engine, host, SDK version and selected cases.
- Read the first invocation as process-cold and later invocations as process-warm. Each invocation has its own browser resources.
- Record the cache conditions. A prepared browser cache measures startup with the browser already installed.
- Keep the original timings with the audit. Compare matching phases across repeated samples.

Read the [result guide](Results.md) for admission decisions and the [test strategy](README.md) for selection.
