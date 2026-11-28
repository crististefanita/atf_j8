# Testing strategy

Use the smallest layer that observes the contract. Component ports isolate
lifecycle and failure behavior; they are not evidence of a deployed application.
The public catalog example supplies independent real-browser acceptance.

| Selection | Observes | Requires |
|---|---|---|
| Default verify | Configuration, provider admission, reporting mapping, native TestNG and governance | JDK 21, Maven and the pinned library |
| ui profile | The same catalog method through the configured provider | A browser, network access and compatible application selectors |
| Artifact audit | Published inventory, outcomes, embedded resources and rendered disclosures | The exact generated HTML and a browser |

## Two engines, one test

[CatalogUiIT](../atf-tests/src/test/java/atf/j8/tests/ui/CatalogUiIT.java) contains no
engine branch. It observes the first product, opens it and checks route, name and
the detail action. Selecting an engine changes implementation, not the expectation.

<details>
<summary>Preparation and execution recipes</summary>

Prepare the local artifacts; this command is not a test execution:

```powershell
mvn -B -ntp -DskipTests install
```

For the SDK-managed Playwright browser, install its desktop Chromium:

```powershell
mvn -B -ntp -f atf-playwright/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.microsoft.playwright.CLI '-Dexec.args=install chromium'
```

Use the SDK-selected Node runtime. Selenium Manager resolves the normal Chrome
driver, or supply compatible explicit browser/driver paths as JVM properties.

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

</details>

## Outcome and evidence

Expected negative controls may emit FAIL diagnostics while the enclosing
component contract passes. The native Surefire XML and process exit describe the
actual selected result; copied reports are not another execution.

Keep browser runs separate, preserve source identity and verify the same class
and method in both native records. Inspect Extent only after suite closure;
check comparisons, failure ownership, screenshots and disclosure behavior.
An unavailable public deployment is recorded as an acceptance failure, not
replaced by an emulated application.

Expected/actual cells use the shared 240-character preview. The neutral comparison retains the supplied value; a truncated HTML cell alone cannot establish its complete content. Native XML preserves the class/method identity, while compact report categories identify TestNG, UI and the selected engine.
