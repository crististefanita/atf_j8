# Framework verification

| Scope | Evidence | Boundary |
|---|---|---|
| Retained framework | [Native summary](framework/results.json) | Fresh components and governance for both editions |
| Shared governance | [Separate qualification](governance-library/README.md) | Loaded library, local policy and native identities |
| Clean RAG package | [Module qualification](rag-packaging/results.json) | Eighteen native RAG controls; retired application policy absent from reusable output |
| Retained admission | en and ro native-results.xml and verification.log | Checks after assembling the review packet |
| Deployed application | [Current qualification](../../releases/20261202-source-readability/README.md) | Six existing Shop-owned methods on each engine; original HTML, audit and native identity |

The current application qualification follows the Java declaration readability repair.
Its guide records execution budgets and review limits. Earlier captures keep
their original source baselines in the [release catalog](../../releases/README.md).

Framework controls do not certify deployed behavior. Their original component
Extent reports stay under framework, separate from the application reports.
Native XML is retained once there; the clean-package receipt links to those
originals without duplicating them.

The [retained document audit](retained-documentation-parity.json) preserves the bytes bound by the previous admission's original `documentation-parity.json` entry. Every other bound file remains at its original path.

## Current-source admission

The [CLI receipt](current-admission.json) binds the [BLOCKED result](../current-review.json) to its manifest and current inputs. The [previous admission](retained-admission.json) remains intact; shared component controls have their own scope.

<details>
<summary>Commands — reproduce the review without browser execution</summary>

```powershell
$ragNative = [xml](Get-Content atf-rag/target/surefire-reports/TEST-com.atf.rag.RagCliTest.xml -Raw)
$ragClasspath = ($ragNative.testsuite.properties.property | Where-Object name -eq 'java.class.path').value
$currentRelease = (Get-Content artifacts/releases/index.json -Raw | ConvertFrom-Json).current
java -Xmx512m -cp $ragClasspath com.atf.rag.RagReview verify . "artifacts/releases/$currentRelease"
```

Run after native qualification of the RAG owner. BLOCKED emits structured findings and exit code 1; it changes neither manifests nor original execution bytes.

</details>
