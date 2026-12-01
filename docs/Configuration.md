# Configuration contract

[config/atf.properties](../config/atf.properties) is captured once per JUnit test class.
JVM properties override its supported keys. Invalid values fail before acquiring
a browser; an unknown ui-prefixed property identifies the misspelled setting.

| Key | Default | Admission |
|---|---|---|
| ui.engine | playwright | playwright / selenium |
| ui.headless | true | true / false |
| ui.timeout.seconds | 20 | 1..300 seconds |
| ui.viewport.width | 1440 | 320..3840 CSS pixels |
| ui.viewport.height | 900 | 200..2160 CSS pixels |
| ui.browser.binary | blank | Optional existing browser file |
| ui.driver.binary | blank | Optional Selenium driver file |
| app.base.url | https://practicesoftwaretesting.com | HTTP(S), without embedded credentials |
| reports.directory | artifacts/runs | Project-relative or explicitly absolute output |

Relative paths resolve from the captured project root. Relative output cannot
escape it through parent traversal. The optional atf.project.root JVM property
selects that root explicitly when launching outside its hierarchy.

Browser SDK calls and navigation observations have bounded per-call waits; this
is not a whole-suite deadline. Each validation captures a complete viewport PNG.
The [Reporting configuration](../atf.yaml) preserves the 240-character preview;
full comparisons reach the library before presentation.

## One admission boundary

Both property loading and direct RunConfiguration construction validate the
same URL, binary files and output paths. Relative paths resolve from the captured
project root; direct callers receive the same admission checks before allocation.

<details>
<summary>Override the engine and existing executables</summary>

```powershell
mvn -B -ntp -Pui '-Dui.engine=selenium' '-Dui.browser.binary=<browser-file>' '-Dui.driver.binary=<driver-file>' verify
```

Keep machine-specific paths in local overrides, never in maintained defaults.

When reusing an existing Chromium binary, skip automatic SDK downloads in that
shell and pass the binary explicitly. Browser preparation precedes the UI
operation timeout; that timeout does not bound SDK installation.

```powershell
$env:PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD='1'
mvn -B -ntp -Pui '-Dui.engine=playwright' '-Dui.browser.binary=<browser-file>' verify
```

</details>
