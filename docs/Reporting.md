# Dovezi Extent auditabile

Consumatorul furnizează observațiile și comparațiile evaluate. Biblioteca
Reporting publicată deține HTML-ul, stilul, redactarea și interacțiunea.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Setup["GIVEN inițializare"] -->|pregătește| Mechanics["WHEN acțiune"]
    Mechanics -->|atinge| Checkpoint["THEN checkpoint"]
    Observation["Stare capturată"] -->|alimentează| Comparison["Așteptat / observat"]
    Comparison -->|susține| Checkpoint
    Checkpoint -->|păstrează| Actions["Acțiuni și captură"]
    Checkpoint -->|păstrează| Assertions["Tabel Assert"]
    Assertions -->|determină| Verdict["RESULT verdict"]
```

<details>
<summary><strong>Legendă — responsabilități independente ale dovezilor</strong></summary>

- Săgețile leagă evenimentele scrise în sursă de dovezile checkpoint-ului și de verdictul explicit.
- GIVEN stabilește contextul; WHEN înregistrează mecanica; THEN deține comparațiile așteptat/observat.
- Viewport-ul complet oferă contextul paginii, nu un verdict. Fiecare acțiune finalizată aparține unui singur checkpoint.

</details>

<details>
<summary><strong>Referințe — sursă și limita reviziei</strong></summary>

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

Operațiunile încheiate înaintea unui checkpoint sunt atașate acestuia și apoi eliminate din lista în așteptare. Checkpoint-urile ulterioare nu moștenesc acțiuni.

Acțiunile finale fără validare rămân pași executați și nu devin dovezi business.

Artefactul generat se numește întotdeauna `extent-report.html` în directorul izolat motor/timestamp.

Numele stabil face raportul păstrat recognoscibil fără modificarea bibliotecii Reporting sau copierea renderer-ului.

Contractul de componentă verifică etichetele sursă, valorile așteptat/observat, verdictul final și HTML-ul inspectat independent.

Adaptorul păstrează eroarea originală. Comparația respinsă rămâne FAIL chiar dacă apelantul cere PASS; curățarea reușită nu ascunde eroarea corpului.

Invocarea neîncheiată sau corpul trecut fără comparații este respins.

Închiderea reușită publică `AND Release configured browser` în TEARDOWN. O eroare de închidere își păstrează cauza și nu publică un succes fals.

Erorile de raportare apărute după închidere rămân diagnosticări și nu schimbă sensul operației de browser încheiate.

## Contractul de prezentare

Pachetele externe de dovezi păstrează HTML-ul și XML-ul nativ originale împreună cu dovada verificării.

Catalogul păstrează perechea stabilă Extent și [dosarul calificat Pliers](../artifacts/reports/shop-pliers-20261209/manifest.json), cu rezultatele native, auditul, măsurătorile și datele de intrare.

Hash-urile `sourceInputs` leagă testul de helper-ele paginilor, lifecycle, acțiuni și furnizorul selectat care au produs dovezile.

Guvernanța respinge surse învechite sau artefacte alterate; chitanța trecută nu certifică așezarea.

- Celulele folosesc previzualizarea comună de 240 de caractere. Comparația neutră
  păstrează valorile complete; previzualizarea singură nu reprezintă întregul lor audit.
- Fiecare checkpoint al aplicației deține un PNG inclus al întregului viewport
  configurat. Afișarea păstrează proporțiile imaginii și contextul paginii.
- Evenimentele exclusiv UI nu fabrică dovezi HTTP cerere/răspuns.
- Tests, Category, Fails și Overview sunt vederi ale acelorași dovezi publicate.
  Copiile secundare nu pot satisface aserțiunile despre responsabilul original.

Controalele de componentă inspectează DOM-ul original, resping verdictele alterate și verifică numărul acțiunilor și starea colapsată.

Auditul în browser verifică și interacțiunea, așezarea și independența față de resurse externe.

Vezi [strategia de testare](testing/README.md), [arhitectura](architecture/Architecture.md) și
[catalogul rapoartelor](../artifacts/README.md) pentru selecție și dovezi.

<details>
<summary><strong>Revizia randării și limita renderer-ului partajat</strong></summary>

Folosește inspectorul separat `atf-debug-ui` prin loopback doar în citire și deschide URL-ul HTTP afișat în TAB MCP. Browser-ul Windows nu face parte din acest flux.

Inspectorul rămâne în afara dependențelor runtime ATF.

[Contractul de afișare de referință](https://github.com/crististefanita/atf_j1/blob/bddf953c0fd35cd3d48fc6e07f938c9c353b293f/docs/reporting/ATF_Reporting_Display_Contract.md)
cere dovezi semantice înaintea verificării DOM, stilului calculat și interacțiunii.
Prezența markerilor HTML nu stabilește singură lizibilitatea.

Revizia la 1100 px deschide toate secvențele Actions și compară inventarul cu auditul sursă. Verifică lățimea reală, toate cele șase coloane și celulele tăiate.

Doar o publicație calificată a bibliotecii poate închide constatarea; octeții HTML generați rămân originali.

</details>

## Corelarea pasivă UI și API

Checkpoint-urile UI+API atașează cererile și răspunsurile observate în același browser. Validările păstrează statusul, identitatea produsului și coșului, cantitatea, factura și totalul independent.

Scenariul existent `ShopPurchaseUiIT` parcurge cumpărarea cu validări UI și API observate în browser. În raportul Extent, **Network Inspector**, la finalul corpului testului, arată metodele, rutele, statusurile HTTP și checkpoint-urile asociate. Cererea și răspunsul original redactat se deschid în **API validation**, inclusiv când observația UI eșuează.

| Dovadă | Responsabilitate | Control |
|---|---|---|
| UI | Valori așteptate/observate și captură completă | Comparație în ordinea checkpoint-urilor |
| API | Schimburi pasive cu câmpuri private redactate | Origine exactă și delimitare la începutul cererii |
| Network Inspector | Un index al schimburilor observate în fiecare fază | Auditul confruntă semnăturile, răspunsurile și numărul lor cu evenimentele sursă |
| audit.json | Proiecție a evenimentelor sursă, metodă, motor și hash-uri PNG | Reconciliere cu XML-ul nominal și HTML-ul original |
| Release | Fișiere originale și intrări de execuție fixate | Admitere prin guvernanță înaintea retenției |

Inspectorul publicat verifică structura comună și profilul UI simplu.

Pentru UI+API imbricat, adaptorul verifică în HTML-ul original responsabilitatea checkpoint-ului, cardinalitatea, celulele și amprentele PNG.

Testul negativ respinge un total API greșit chiar dacă UI trece.

[Revizia RAG](RAG.md) păstrează această limită explicită. Inspectarea DOM nu înlocuiește revizia vizuală la 1100 px în TAB MCP.

Un corp API indisponibil rămâne o lipsă de captură. Comparația își păstrează verdictul inițial de respingere.

Adaptorul recunoaște constatarea secundară a bibliotecii pentru acea lipsă și păstrează eșecul principal.

Observațiile absente păstrează celulele goale și verdictul respins în raport. Auditul compară poziția fiecărei celule; o valoare absentă nu poate elimina coloana Actual sau muta verdictul în locul ei.

<a id="actions-readability"></a>
## Lizibilitatea acțiunilor la 1100 px

Biblioteca Reporting publicată încadrează coloanele flexibile în spațiul gazdei și păstrează timpul, rezultatul și antetele. Țintele de peste 64 de caractere au detalii colapsate cu textul complet, redactat și escapetat.

- Deschide detaliile fiecărui selector lung. Verifică fiecare rând ACTION și toate cele șase coloane.
- Respinge celulele tăiate sau depășirea orizontală după deschidere. Ascunderea depășirii prin stil lasă defectul prezent.

Guvernanța verifică geometria reală din TAB MCP, hash-ul HTML-ului selectat și inventarul acțiunilor din audit.

[RenderingReview](../atf-governance/src/main/java/com/atf/governance/review/presentation/RenderingReview.java) refuză un badge PASS cu scroll sau acoperire incompletă și indică responsabilul și comanda de reverificare.

La 1100 px, folosește aceste limite când verifici aspectul original.

| Zonă | Lățime sau retragere |
|---|---|
| Listă de scenarii | 240 px |
| Suprafață de detaliu | Cel puțin 760 px |
| Tabelul Actions | Cel puțin 600 px |
| Retragere cumulată a dovezilor | Cel mult 100 px |

Măsurătorile completează reconcilierea tuturor rândurilor; nu justifică ascunderea conținutului.

Un raport original acoperă întreaga selecție a motorului. Alege fiecare scenariu nominal din lista de navigare; punctele de control, comparațiile și rezultatul său rămân independente.

[Interpretarea rezultatelor](testing/Results.md) explică ordinea citirii.
