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

### Verifică rezultatul publicat

| Decizie | Dovada de verificat |
|---|---|
| Atașarea acțiunilor | Atașează operațiile încheiate punctului de control următor și golește lista în așteptare. |
| Acțiuni rămase | Păstrează acțiunile fără comparație drept pași executați. |
| Păstrarea originalului | Adaptorul scrie `extent-report.html` în directorul izolat al motorului și al rulării. |
| Corelarea cu sursa | Verifică etichetele, valorile așteptate și observate și verdictul terminal în HTML-ul original. |
| Admiterea rezultatului | Refuză invocările neîncheiate și testele trecute fără comparații. |
| Păstrarea cauzei | O comparație respinsă rămâne FAIL. Eliberarea reușită păstrează cauza eșecului din corpul testului. |

- **Eliberarea resurselor.** Succesul consemnează `AND Release configured browser` în TEARDOWN. Un eșec păstrează cauza și omite marcajul de succes.
- **Eroarea de publicare.** Raportează separat eroarea de publicare apărută după închidere. Operația în browser își păstrează rezultatul observat.

## Contractul de prezentare

[Catalogul comparației](../artifacts/README.md) conduce la HTML-ul original, auditul, XML-ul nativ și recipisele celor două execuții.

- `sourceInputs` leagă rularea de pagini, ciclu de viață, acțiuni și furnizorul selectat. Admiterea respinge sursele învechite și artefactele alterate.
- Celulele afișează o previzualizare de 240 de caractere. Comparația neutră păstrează valorile primite integral.
- Fiecare punct de control deține un PNG cu întregul viewport configurat. Afișarea păstrează proporțiile imaginii și contextul paginii.
- Dovezile HTTP apar când browserul observă un schimb real.
- Tests, Category, Fails și Overview arată aceleași dovezi. Verifică apartenența la scenariu în raportul original.
- Probele de componentă inspectează DOM-ul original, verdictele, numărul acțiunilor și starea detaliilor.
- Revizia randată verifică interacțiunea, așezarea și funcționarea fără resurse externe.

Consultă [strategia de testare](testing/README.md), [arhitectura](architecture/Architecture.md) și [catalogul rapoartelor](../artifacts/README.md) pentru selecție și dovezi.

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

1. Rulează `ShopPurchaseUiIT` pentru cumpărarea cu dovezi UI și API observate în browser.
2. Deschide **Network Inspector** la finalul corpului testului. Verifică metodele, rutele, statusurile și asocierea cu punctele de control.
3. Deschide **API validation** la punctul de control pentru schimbul original redactat. Consultă-l și când observația UI eșuează.

| Dovadă | Responsabilitate | Control |
|---|---|---|
| UI | Valori așteptate/observate și captură completă | Comparație în ordinea checkpoint-urilor |
| API | Schimburi pasive cu câmpuri private redactate | Origine exactă și delimitare la începutul cererii |
| Network Inspector | Un index al schimburilor observate în fiecare fază | Auditul confruntă semnăturile, răspunsurile și numărul lor cu evenimentele sursă |
| audit.json | Proiecție a evenimentelor sursă, metodă, motor și hash-uri PNG | Reconciliere cu XML-ul nominal și HTML-ul original |
| Release | Fișiere originale și intrări de execuție fixate | Admitere prin guvernanță înaintea retenției |

| Control | Domeniu |
|---|---|
| Inspectorul publicat | Structura comună și dovezile UI simple. |
| UI + API în același punct de control | Verifică sursa, numărul de observații, celulele și capturile. Un total greșit respinge comparația chiar dacă UI a trecut. |
| Răspuns indisponibil | Păstrează lipsa explicită a capturii, verdictul comparației și cauza principală lângă diagnosticul bibliotecii. |
| Valoare observată absentă | Păstrează celula Actual goală și verdictul în coloana lui. Auditul verifică pozițiile celulelor. |

[Revizia RAG](RAG.md) cere verificarea randării și interacțiunii la 1100 px în TAB MCP.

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
