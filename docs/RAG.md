# RAG și revizia dovezilor

## Pe scurt

Folosește retrieval-ul pentru fragmente exacte din surse și guvernanța pentru a verifica dovezile originale ale unei afirmații. Operatorul consultă ambele rezultate când decide ce publică.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Sources["Surse"] -->|extrage| Cite["Citări"] -->|informează| Review["Revizie"]
    Proof["Dovadă nativă"] -->|validează| Verdict["Verdict"] -->|informează| Review
    Review -->|sprijină| Human["Decizie umană"]
```

<details>
<summary><strong>Legendă — dovezi și autoritate</strong></summary>

- Citările păstrează calea, SHA-256, intervalul inclusiv și fragmentul original. Potrivirea lexicală ajută la găsirea materialului relevant.
- Runnerul nativ furnizează rezultatul. Verificatorul stabilește dacă dovada originală aparține rulării selectate.
- Operatorul verifică sensul și prezentarea înainte de publicare.

</details>

<details>
<summary><strong>Referințe — surse, revizie și publicare</strong></summary>

- [Extragerea citărilor](../atf-rag/README.md)
- [Guvernanța dovezilor](../atf-governance/README.md)
- [Catalogul de rapoarte](../artifacts/README.md)
- [Politica dovezilor Shop](../atf-governance/contracts/shop/evidence-contract.json)

</details>

## Etapele reviziei

| Etapă | Ce folosești | Rezultat |
|---|---|---|
| Extragere | O întrebare precisă și inventarul surselor publice | Citări UTF-8 exacte |
| Aliniere | Contractul cazului Shop și modul său de dovadă | Scenariu clar și așteptări independente |
| Admitere | Surefire XML, Extent, audit și duratele originale | Verdict pentru metoda, motorul și comparațiile proprii cazului |
| Inspecție | Raportul original în TAB MCP la 1100 px | Acoperirea completă a acțiunilor și geometrie măsurată |
| Păstrare | Dovezile revizuite și decizia operatorului | HTML acceptat în catalogul publicat |

<details>
<summary><strong>Ce se califică drept dovadă</strong></summary>

- Păstrează HTML-ul original acceptat în catalog. Rulările locale folosesc directorul de dovezi generate.
- Păstrează `release.json`, HTML-ul, auditul, XML-ul și capturile originale în directorul extern al livrării. Salvează dovezile de intrare, paritate și calitate în directorul de revizie indicat.
- Leagă fiecare caz nativ original de metoda și motorul selectate. Păstrează totalurile și cantitățile când normalizezi identificatorii generați.
- Leagă dovada `UI_ONLY` sau `UI_API` de cazul ei. Fiecare caz furnizează comparațiile și traficul browserului care îi aparțin.
- Revizuiește cele șase coloane Actions, capturile și geometria măsurată. Folosește duratele pentru a investiga achiziția, pregătirea, eliberarea și publicarea.
- Folosește `verify-captured` pentru octeții istorici, identitățile native și paritate. Rezultatul este `CAPTURED_EVIDENCE_ONLY`. Revizia curentă fixează selectorul, politica și intrările din Git.
- Păstrează rezultatul în JSON UTF-8 exact. Rulează verificările CLI existente când modifici codarea ieșirii.

</details>

Pentru un scor de revizie, consemnează verdictul, motivarea și limitele alături de citări. Reverifică octeții fișierului și intervalul înainte de a folosi o citare dintr-o revizie anterioară.

[Feedback activ](feedback/README.md)

<a id="report-evidence"></a>

## Înainte și după o refactorizare

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Before["Rulare inițială"] -->|admite| Compare["Compară dovezile"]
    After["Rulare după schimbare"] -->|admite| Compare
    Compare -->|corespund| Retain["Păstrează originalele"]
    Compare -->|diferă| Review["Revizuiește diferența"]
```

<details>
<summary><strong>Legendă — echivalență și originale</strong></summary>

- Cele două execuții folosesc revizii distincte, același selector nativ și același browser. Păstrează ambele originale dacă rezultatele coincid.
- Verificatorul confruntă fiecare rulare cu propriile originale Surefire, audit și Extent, apoi compară rulările.
- Comparația urmărește ordinea etapelor, așteptările, rutele și statusurile HTTP observate. Identitățile generate urmează politica de normalizare Shop.
- **Admitere.** `verify-captured --execution <id>` verifică recipisa înainte de publicarea în `artifacts/runs/<id>`. O captură eșuată păstrează diagnosticul în `.partial`.
- **Windows.** Curățarea urmează publicării. Dacă logul rămâne deschis după reîncercări, lansatorul avertizează, îl păstrează în `.partial` și returnează arhiva. Închide logul înainte de ștergere.

</details>

<details>
<summary><strong>Referințe — sursele dovezilor</strong></summary>

- [Comparația păstrată](../artifacts/README.md)
- [Lansatorul capturii](../scripts/Run-ReportEvidence.ps1)
- [Verificatorul recipisei](../atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java)
- [Politica de normalizare Shop](../atf-governance/contracts/shop/evidence-contract.json)

</details>

<details>
<summary><strong>Rulează aceeași selecție și compară</strong></summary>

Folosește checkout-uri curate pentru revizia inițială și a doua revizie. Păstrează calea primei dovezi. Inițializează `$review` din [comenzile de citire](#read-only-commands).

```powershell
# In the baseline checkout
$before = .\scripts\Run-ReportEvidence.ps1 -Kind e2e -Engine playwright
# In the refactored checkout
$after = .\scripts\Run-ReportEvidence.ps1 -Kind e2e -Engine playwright
mvn @review "-Dexec.args=compare-captured . `"$before`" `"$after`""
```

Selecția de componentă existentă folosește `-Kind component`. Proba nativă trece când Extent păstrează eșecul controlat.

</details>

## Rulează verificările potrivite

Alege rândul care acoperă comportamentul modificat. Revizuiește schimbările la testele protejate pe baza Git exactă și cu dovezile native originale.

[Registrul schimbărilor de teste](governance/ATF_Test_Changes_Baseline.md) · [Măsurătorile ciclului de viață](testing/Performance.md)

| Ce verifici | Selector nativ | Sursa testului |
|---|---|---|
| Schimbări în căutare, domeniu sau intervalele citărilor | `SourceRetrievalTest` | [Sursă](../atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java) |
| Schimbări în admitere, identitatea nativă sau comparații | `EvidenceAdmissionTest` | [Sursă](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) |
| Schimbări în ieșirea CLI ori în modul dovezilor capturate | `ReviewCliTest` | [Sursă](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) |
| Schimbări în ghid, legături sau diagrame | `ProjectGovernanceTest` | [Sursă](../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) |
| Schimbări în rutarea grafului, checkpoint sau paritatea nativă | `node --test pilot.test.mjs` | [Sursă](../atf-rag/pilot/pilot.test.mjs) |

<details>
<summary><strong>Selecții native de teste</strong></summary>

Instalează dependențele reactorului o singură dată într-un checkout nou. Verificarea documentației folosește aceeași pregătire ca revizia dovezilor.

```powershell
# Retrieval
mvn -B -ntp -pl atf-rag -am -DskipTests install
mvn -B -ntp -pl atf-rag '-Dtest=SourceRetrievalTest' test

# Evidence admission and review CLI
mvn -B -ntp -pl atf-governance -am -DskipTests install
mvn -B -ntp -pl atf-governance '-Dtest=EvidenceAdmissionTest,ReviewCliTest' test

# Documentation
mvn -B -ntp -pl atf-governance '-Dtest=ProjectGovernanceTest#documentationKeepsOwnerRoutesLegendsAndCollapsedCommands' test
```

</details>

<a id="read-only-commands"></a>

## Comenzi de citire

<details>
<summary><strong>Extrage context și verifică dovezi existente</strong></summary>

Pornește comenzile din rădăcina proiectului. Înlocuiește substituenții cu căi explicite către fișiere sau directoare existente. Salvează rezultatul reviziei în afara copiei de lucru.

```powershell
mvn -B -ntp -DskipTests install
$review = @('-B', '-ntp', '-f', 'atf-governance/pom.xml', 'org.codehaus.mojo:exec-maven-plugin:3.5.0:java', '-Dexec.mainClass=com.atf.governance.review.GovernanceReview')
mvn @review '-Dexec.args=inputs .'
mvn @review '-Dexec.args=retrieve . "invoice total correlation"'
mvn @review '-Dexec.args=review-inputs . "<evidence-directory>"'
mvn @review '-Dexec.args=verify . "<evidence-directory>" "<review-directory>"'
mvn @review '-Dexec.args=verify-captured . "<evidence-directory>"'
```

</details>

<a id="langgraph-review"></a>

## Pilot LangGraph

La pauză, LangGraph salvează citările. La reluare, un proces nou poate verifica aceleași dovezi.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Pauza și reluarea în LangGraph
    accDescr: Pilotul salvează citările și verifică intrările la reluare. Verificarea nativă furnizează verdictul pentru o revizie în așteptare.
    Retrieve["Căutare nativă"] -->|pauză| State["Checkpoint"]
    State -->|intrări diferite| Changed["Reluare oprită"]
    State -->|încheiată| Reuse["Rezultat păstrat"]
    State -->|în așteptare| Verify["Verificare nativă"]
```

<details>
<summary><strong>Legendă — pauză, reluare și verdict</strong></summary>

- **Pauză.** Checkpointul păstrează căile citărilor, amprentele și intervalele. Leagă commitul, selecția, politica, dovezile și executabilul pregătit.
- **Reluare.** Intrările schimbate opresc verificarea cu `PILOT-INPUT-CHANGED`. O revizie încheiată cu intrări identice returnează rezultatul păstrat.
- **Verdict.** Acceptarea duce la `HUMAN_REVIEW`. Refuzul rămâne `NATIVE_REFUSAL`. Dacă lipsește verdictul valid, același checkpoint poate fi refolosit.
- **Domeniul capturii.** `verify-captured` returnează `CAPTURED_EVIDENCE_ONLY` cu sau fără `--execution`.
- **Selecția execuției.** Omite `--execution` pentru arhivă. Pentru execuția cerută, dă același ID la pauză și la reluare. [Control nativ](../atf-governance/README.md#shop-receipt-admission).

</details>

<details>
<summary><strong>Referințe — implementare și modelul de checkpoint</strong></summary>

- [Implementarea pilotului](../atf-rag/pilot/pilot.mjs)
- [Adaptorul verificării native](../atf-rag/pilot/native-review.mjs)
- [Testele de reluare și refuz nativ](../atf-rag/pilot/pilot.test.mjs)
- [LangGraph](https://docs.langchain.com/oss/javascript/langgraph/persistence)

</details>

<a id="pilot-admission"></a>

### Cazuri de admitere ale pilotului

| Scenariu | Rezultat așteptat |
|---|---|
| Dovezi originale | Graful și comanda nativă dau același verdict și cod de ieșire |
| Dovezi sau selecție schimbate după pauză | Reluarea se oprește cu `PILOT-INPUT-CHANGED` înainte de verificarea nativă · [Testul schimbării dovezilor](../atf-rag/pilot/pilot.test.mjs#L118-L130) · [Testul schimbării selecției](../atf-rag/pilot/pilot.test.mjs#L65-L93) |
| Lotul salvat aparține altei execuții | [`RAG-RUN-EXECUTION`](../atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java#L59-L65) → `NATIVE_REFUSAL`, cu motivul [`EXECUTION_MISMATCH`](../atf-rag/pilot/native-review.mjs#L63-L69) din adaptor. Originalele rămân intacte. [Testul cu același JAR](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java#L43-L57) · [Testul originalelor](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java#L83-L109) |
| Lipsește un verdict nativ valid | `PILOT-NATIVE-NO-VERDICT` păstrează checkpointul intact. Reluarea îl refolosește și salvează verdictul nativ. [Testul reluării cu JVM real](../atf-rag/pilot/pilot.test.mjs#L191) |
| Proces întrerupt | Un proces nou refolosește referințele salvate. O reluare încheiată returnează rezultatul păstrat |

[Shop Quick](../.github/workflows/shop-quick.yml) păstrează în același artefact rezultatul TAP, recipisa reluării acceptate și checkpointul folosit la refuz. Proba de reluare verifică lotul Shop arhivat.

<details>
<summary><strong>Pregătește executabilul, rulează testele de componentă, apoi oprește și reia pilotul</strong></summary>

- Folosește Node.js 22 sau mai nou.
- Rulează comenzile dintr-un checkout Git curat.
- Folosește un director extern nou pentru copia pilotului, checkpoint și rezultat. Păstrează rapoartele originale separat.
- Pentru o execuție Shop precisă, adaugă `--execution <id>` în `$inputs` pentru ambele comenzi.

```powershell
$runDir = (Resolve-Path '<existing-external-work-directory>').Path
$pilot = Join-Path $runDir 'pilot'
Copy-Item 'atf-rag/pilot' -Destination $pilot -Recurse
npm --prefix $pilot ci --ignore-scripts
npm --prefix $pilot test

$checkpoint = Join-Path $runDir 'review.checkpoint.json'
mvn -B -ntp -pl atf-governance -am -DskipTests install
$cpFile = Join-Path $runDir 'runtime-classpath.txt'
mvn -B -ntp -pl atf-governance org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath '-DincludeScope=runtime' "-Dmdep.outputFile=$cpFile"
$runtime = (Get-Command java).Source
$inputs = @('--runtime', $runtime, '--classpath', $cpFile, '--evidence', '<original-capture-directory>', '--query', 'order total browser api')
node "$pilot/pilot.mjs" pause --checkpoint $checkpoint @inputs
node "$pilot/pilot.mjs" resume --checkpoint $checkpoint @inputs
```

</details>

<details>
<summary><strong>Reluare cu dovezile native originale</strong></summary>

Setează `ATF_PILOT_NATIVE_CASE` la un descriptor JSON din directorul extern de revizie. Rulează aceeași comandă de test cu variabila definită pentru a adăuga comparația nativă în procese separate.

- `root`, `runtime` și `nativeArgs` identifică proiectul și comanda nativă directă.
- `pilotArgs` cuprinde aceleași intrări de revizie. `expectedExitCode` consemnează rezultatul nativ așteptat.
- `checkpoint` și `changedCheckpoint` indică fișiere încă nefolosite. `changedFile` este calea relativă către un fișier original, modificat într-o copie de test.

</details>
