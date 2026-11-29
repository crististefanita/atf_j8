# Constructive governance

Every finding names a rule, source and repair hint. Negative controls must
reject an altered input and accept its actual repair.

| Rule | Protected contract | Repair direction |
|---|---|---|
| GENERIC-IDENTITY | Reusable source identities | Use com.atf packages, generic coordinates and project-relative links |
| PACKAGE-OWNER / PACKAGE-PATH | Each Java source belongs to its module | Keep main and test sources in the owner namespace |
| SDK-OWNER | Vendor APIs remain in providers | Use the neutral UI API in pages and business tests |
| MAVEN-OWNER | Dependency declarations respect scopes | Keep application composition and TestNG in test scope outside their owners |
| LIBRARY-SOURCE / LIBRARY-ORIGIN | The actual published renderer is consumed | Restore the exact pair and verify the loaded JAR hash |
| CODE-ENGLISH | English code, comments and diagnostics | Keep localized product values as data; review prose meaning manually |
| DOC-COMMAND / DOC-DISCLOSURE | Operations do not obscure strategy | Use balanced, closed disclosures for execution recipes |
| DOC-DIRECTION / DOC-LEGEND / DOC-READING | Documents explain the flow concisely | Use horizontal diagrams, legends, balanced tables and focused paragraphs |
| DOC-LINK | Source links follow refactoring | Repair the target relative to this project |
| DOC-TECHNOLOGY | Public technology claims follow selected models | Read versions from project and published POMs; retain a role and owner link |
| DOC-DIAGRAM-SIZE | Flow diagrams explain a meaningful relationship | Use at least three named nodes and a legend for each diagram |
| REPORT-AUDIT / REPORT-NAME | Extent evidence remains traceable from source event to retained HTML | Keep `GIVEN → WHEN → THEN → RESULT`, expected/actual values and the explicit `extent-report.html` name; repair the adapter and component proof together |
| DOC-FENCE | Examples remain distinct from operative markup | Close code fences; literal disclosure tags cannot hide an uncollapsed recipe |
| DOC-PAIR / DOC-TRANSLATION | EN/RO document correspondence | Preserve paths, commands and link targets while translating narrative |

## Source and artifact ownership

Generic packages are `com.atf.<owner>`; local Maven coordinates use com.atf.
The numbered checkout identity stays outside reusable source and document titles.
Third-party versions and historical publication provenance remain intact.

The producer owns renderer implementation and native tests. The consumer owns
event mapping, TestNG lifecycle, adapter tests and its actual browser acceptance.
An action completion cannot substitute for a business comparison.

## Translation and language limits

The paired audit checks every maintained Markdown path, narrative presence,
commands, fence languages and relative link targets. Shared runtime files remain
identical. Native mutation tests reject untranslated English and altered recipes.

Character checks do not prove complete English or Romanian meaning. Review the
whole explanation against the live code, including diagrams and evidence limits.
The source scanner also checks English comments outside data literals.

<details>
<summary>Run owner checks and the actual paired document audit</summary>

```powershell
mvn -B -ntp -pl atf-governance -am verify
java -cp atf-governance/target/classes com.atf.governance.TranslationRules '<english-root>' '<romanian-root>'
```

Use existing source roots for the two editions. The pair audit rejects missing
paths and prints actionable findings; it does not regenerate translations.

</details>
