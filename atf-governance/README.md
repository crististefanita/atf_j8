# Guvernanță

Modulul deține politica proiectului și testele de guvernanță. Governance Kit furnizează verificările reutilizabile.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la materialul revizuit la constatare
    accDescr: Proiectul aplică regulile Governance Kit materialului revizuit. Constatarea ghidează verificarea remedierii.
    Input["Material de revizie"] -->|intră în| Rules["Verificări locale"]
    Kit["Governance Kit"] -->|furnizează| Rules
    Rules -->|raportează| Finding["Constatare atribuită"]
    Finding -->|ghidează| Decision["Remediere verificată"]
```

<details>
<summary><strong>Legendă — responsabilitate și limite</strong></summary>

- Revizia folosește codul, documentația și dovezile originale de execuție. RAG indică sursele de consultat.
- Proiectul deține politica și controalele ei negative. Modulele de execuție sunt independente de guvernanță.
- Revizia sursei verifică sensul. Revizia randată verifică dovezile din browser, inclusiv lizibilitatea.

</details>

<details>
<summary><strong>Referințe — reguli și proces</strong></summary>

- [Granițele modulelor](src/main/java/com/atf/governance/BoundaryRules.java)
- [Testele de responsabilitate](src/test/java/com/atf/governance/OwnershipRulesTest.java)
- [Procesul de revizie](../docs/RAG.md)

</details>

## Găsește componenta responsabilă

| Ce cauți | Unde începi |
|---|---|
| Dependențe, proprietatea SDK-urilor și limitele surselor | [Politica de consum](src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) |
| Structura documentelor, legende și feedback | [Profilurile de guvernanță](src/main/java/com/atf/governance/GovernanceProfiles.java) |
| Rute către strategia de testare și audit pe ambele motoare | [Regulile documentației de testare](src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java) |
| Rădăcinile Java și SPI obligatorii | [Profilul responsabililor surselor](src/main/java/com/atf/governance/evidence/SourceOwnerProfile.java) |
| Admitere, paritate, retenție și randare | [CLI-ul de revizie](src/main/java/com/atf/governance/review/GovernanceReview.java) |
| Revizia modificărilor protejate | [Registrul controalelor](../docs/governance/ATF_Test_Changes_Baseline.md) · [Comanda de calificare](src/main/java/com/atf/governance/changes/TestChangeReceipt.java) |
| Selecția Shop și politica dovezilor | [Contractul Shop](contracts/shop/evidence-contract.json) |

- [Reporting](../atf-reporting/README.md) deține autoverificările de execuție apelate la închiderea raportului.
- [Shop](../atf-shop/README.md) deține testele de componentă pentru sume, conturi și comenzi.

<a id="shop-receipt-admission"></a>

### Admite o captură Shop

- Găsește raportul original Shop în [catalogul de rezultate](../docs/testing/Results.md#match-original-shop-run). [Verificatorul recipisei](src/main/java/com/atf/governance/review/receipts/ReportRunReview.java#L59-L65) leagă JAR-ul Reporting observat și raportul nativ de execuția cerută.
- Apelantul furnizează ID-ul așteptat prin `verify-captured <root> <bundle> --execution <id>`. [CLI-ul de revizie](src/main/java/com/atf/governance/review/GovernanceReview.java) îl transmite verificatorului.
- [`shopCaptureAdmitsOnlyItsObservedOriginAndItsRequestedExecution`](src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java#L43-L57) admite fiecare dovadă originală cu ID-ul rulării Shop cerute și respinge recipisa dintr-o altă rulare, cu ID diferit, chiar dacă provine din aceeași bibliotecă Reporting (același JAR de origine).

## Biblioteca comună și politica locală

[Ghidul bibliotecii](../docs/governance/ATF_Governance_Library.md) identifică publicația selectată și verificările de integrare.

<details>
<summary><strong>Verificările consumatorului și acoperirea producătorului</strong></summary>

- [Testele de adoptare](src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) verifică proprietarul, linia și remedierea indicată pentru un antet de tabel gol.
- [Granițele surselor](src/main/java/com/atf/governance/BoundaryRules.java) indică fișierul, linia și remedierea când lipsește spațiul dintre declarații.
- [Testele proiectului](src/test/java/com/atf/governance/ProjectGovernanceTest.java) trimit ordinea modulelor și directoarele excluse către inventarul comun. Sursele Java admise sunt analizate într-un singur lot.
- [Alinierea Shop](src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java) verifică punctele de intrare declarate, titlurile scenariilor și sursa comună celor două motoare.
- Verificarea documentației, auditul edițiilor pereche și validarea recepției folosesc același inventar Markdown. [Revizia recepției](src/main/java/com/atf/governance/review/receipts/DocumentationReceiptReview.java)
- [Inventarul de transfer](src/test/resources/governance/producer-owned-tests.tsv) indică verificările producătorului pentru sintaxa tabelelor, legendele decorative și spațierea declarațiilor.

</details>

## Limita acceptanței

Editarea unui ghid Shop păstrează [intrările de execuție](src/main/java/com/atf/governance/review/ExecutionInputs.java) ale raportului existent.
Schimbarea unei surse Java dintr-un modul responsabil declarat invalidează raportul pentru execuția curentă.

- Revizia istorică folosește intrările consemnate la captură.
- Acceptarea sursei curente cere o execuție nouă a selecției, dovezi native legate de sursă și revizie randată. Lotul final are propria admitere.
- Modificările protejate ale Shop, testelor și compilării folosesc registrul proiectului și dovezile Surefire originale. [Revizia schimbărilor de test](../docs/governance/ATF_Test_Changes_Baseline.md#test-change-review)

## Verificare

<details>
<summary><strong>Rulează modulul și dependențele necesare din reactor</strong></summary>

```powershell
$workspace = Split-Path -Parent (Get-Location).Path
$runId = [DateTime]::UtcNow.ToString('yyyyMMdd-HHmmssfff') + '-' + [Guid]::NewGuid().ToString('N').Substring(0, 8)
$native = Join-Path $workspace ('artifacts/test-results/governance/' + $runId)
mvn -B -ntp -pl atf-governance -am "-Datf.governance.reportsDirectory=$native" verify
```

Folosește [Testare](../docs/testing/README.md) pentru selecția existentă a aplicației și [Bune practici](../docs/architecture/BestPractices.md) pentru redactare.

</details>
