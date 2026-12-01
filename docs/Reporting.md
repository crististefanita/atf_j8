# Dovezi Extent auditabile

Consumatorul furnizează observațiile și comparațiile evaluate. Biblioteca
Reporting publicată deține HTML-ul, stilul, redactarea și interacțiunea.

```mermaid
flowchart LR
    Setup["GIVEN inițializare"] --> Mechanics["WHEN acțiune"]
    Mechanics --> Checkpoint["THEN checkpoint"]
    Observation["Stare capturată"] --> Comparison["Așteptat / observat"]
    Comparison --> Checkpoint
    Checkpoint --> Actions["Tabel Actions colapsat"]
    Checkpoint --> Assertions["Tabel Assert"]
    Checkpoint --> Image["PNG cu întregul viewport"]
    Assertions --> Verdict["RESULT verdict"]
```

<details>
<summary>Legendă — responsabilități independente ale dovezilor</summary>

Săgețile arată responsabilitatea publicării. `GIVEN` stabilește contextul configurat,
`WHEN` înregistrează mecanica încheiată, iar `THEN` leagă observația de comparația
așteptat/observat. Captura oferă context și nu decide dacă așteptarea a fost
îndeplinită; `RESULT` este verdictul explicit. Fiecare acțiune încheiată este
atașată o singură dată.

</details>

<details>
<summary>Referințe — sursă și limita reviziei</summary>

[Maparea evenimentelor](../atf-reporting/src/main/java/com/atf/reporting/ReportCase.java); [Dovada componentei](../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java).

</details>

## Citirea unui scenariu

| Zonă | Interpretare |
|---|---|
| SETUP | Achiziția browser-ului și rezultatul inițializării |
| TEST BODY | Operațiuni executate și comparații business explicite |
| UI validation | Un checkpoint cu propriile comparații și viewport capturat |
| Actions | Mecanică încheiată înaintea checkpoint-ului; colapsată implicit |
| Assert | ASSERTION, EXPECTED, ACTUAL și RESULT aparțin aceleiași observații |
| TEARDOWN | Eliberarea efectivă a resurselor, cu rezultat propriu |

## Contractul dovezilor

| Eveniment sursă | Dovadă HTML | Responsabil | Limita dovezii |
|---|---|---|---|
| `GIVEN` | Faza de inițializare și motorul configurat | Adaptorul JUnit | Stabilește contextul; nu dovedește acceptanța business |
| `WHEN` | Acțiune încheiată, țintă și durată | Furnizorul UI selectat | Dovedește doar mecanica; un clic nu este verdict de cerință |
| `THEN` | Checkpoint cu valori așteptate și observate | Comparația consumatorului | Deține decizia semantică și dovezile erorii |
| `RESULT` | PASS, FAIL sau SKIP final după teardown | Adaptoarele JUnit și Reporting | Reconciliază rezultatul ciclului cu responsabilitatea comparației |

Tabelul este cea mai scurtă rută de revizuire de la evenimentul din sursă la
afirmația randată. Dacă un rând nu are responsabil și limită, raportul este
descriptiv, dar nu auditabil.

Operațiunile încheiate înaintea unui checkpoint sunt atașate acestuia și apoi
eliminate din lista în așteptare. Checkpoint-urile ulterioare nu moștenesc acțiuni.
Acțiunile finale fără validare rămân pași executați și nu devin dovezi business.

Artefactul generat se numește întotdeauna `extent-report.html` în directorul
izolat motor/timestamp. Numele stabil face raportul păstrat recognoscibil fără
modificarea bibliotecii Reporting sau copierea renderer-ului. Contractul de
componentă verifică etichetele sursă, valorile așteptat/observat, verdictul final
și HTML-ul inspectat independent.

Adaptorul păstrează eroarea originală. Comparația respinsă rămâne FAIL chiar dacă
apelantul cere PASS; curățarea reușită nu ascunde eroarea corpului. Invocarea
neîncheiată sau corpul trecut fără comparații este respins.

## Contractul de prezentare

- Celulele folosesc previzualizarea comună de 240 de caractere. Comparația neutră
  păstrează valorile complete; previzualizarea singură nu reprezintă întregul lor audit.
- Fiecare checkpoint al aplicației deține un PNG inclus al întregului viewport
  configurat. Afișarea păstrează proporțiile imaginii și contextul paginii.
- Evenimentele exclusiv UI nu fabrică dovezi HTTP cerere/răspuns.
- Tests, Category, Fails și Overview sunt vederi ale acelorași dovezi publicate.
  Copiile secundare nu pot satisface aserțiunile despre responsabilul original.

Controalele de componentă inspectează DOM-ul original, resping verdictele alterate
și verifică numărul acțiunilor și starea colapsată. Auditul în browser verifică și
interacțiunea, așezarea și independența față de resurse externe.

Vezi [strategia de testare](Testing.md), [arhitectura](Architecture.md) și
[catalogul rapoartelor](../artifacts/reports/README.md) pentru selecție și dovezi.
