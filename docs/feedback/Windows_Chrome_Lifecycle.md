# Revizia ciclului de viață Chrome pe Windows

Proba nativă verifică pixelii viewportului, răspunsul local original și ambele faze de eliberare măsurate cu browserul Chrome complet.

<details>
<summary><strong>Admitere nativă și domeniul reviziei</strong></summary>

```yaml
testChanges:
  - id: F-094-CHROME-WINDOWS-LIFECYCLE
    status: ACTIVE
    base: 7d3fe0e48dc7bea963bac087e7770e029afc1671
    expires: 2027-01-03
    reason: Verify the full Chrome viewport, passive traffic and removal of the owned Windows workspace with a locked nested journal.
    proof: 'mvn -B -ntp -pl atf-governance,atf-selenium -Dtest=ProtectedTestChangesIT,ProviderTest,SeleniumTrafficTest,SeleniumProfileTest,SeleniumBrowserComponentIT,SeleniumReleaseBrowserComponentIT -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumProfileTest.java
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java
```

</details>
