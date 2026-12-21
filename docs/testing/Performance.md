# Măsurători ale ciclului de viață

## Pe scurt

Duratele ajută să localizezi timpul consumat de furnizorul browserului, pregătirea scenariului și publicarea raportului. Pornește de la auditul original și asociază fiecare măsurătoare cu testul corespunzător.

## Unde se consumă timpul

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Acquire["Achiziție"] -->|oferă resurse| Setup["Pregătire"]
    Setup -->|permite| Checks["Verificări"]
    Checks -->|urmate de| Release["Eliberare"]
```

<details>
<summary><strong>Legendă — faze și domeniul măsurătorilor</strong></summary>

- Achiziția acoperă furnizorul browserului și pornirea SDK-ului. Pregătirea acoperă datele și operațiile de configurare ale scenariului.
- Verificările acoperă scenariul existent și comparațiile sale. Înregistrarea urmărește achiziția, pregătirea și eliberarea.
- Deschiderea și închiderea raportului se măsoară pentru întreaga selecție. Au câmpuri de timp proprii.

</details>

<details>
<summary><strong>Referințe — sursa măsurătorilor și a dovezilor</strong></summary>

- [Colectarea duratelor în JUnit](../../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java)
- [Revizia dovezilor din raport](../../atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java)

</details>

<a id="read-the-timing-record"></a>

## Cum citești duratele

| Durată | Cum o interpretezi |
|---|---|
| `acquireMillis` | Timpul de achiziție a resurselor browserului pentru furnizorul ales |
| `prepareMillis` | Pregătirea scenariului, inclusiv datele și operațiile de configurare |
| `releaseMillis` | Timpul de eliberare a resurselor deținute de invocare |
| `reportOpenMillis` și `reportCloseMillis` | Costul publicării pentru întreaga selecție |

<a id="qualification-limits"></a>

## Limite de calificare

[Regula selecției](../../atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java) stabilește plafoanele. Aplică-le măsurătorilor originale pentru același motor și aceeași selecție.

| Fază | Plafon |
|---|---|
| Achiziția browserului | 90 de secunde pentru prima invocare și 60 pentru cele următoare |
| Eliberarea browserului | 90 de secunde per invocare |
| Deschiderea raportului Extent | 30 de secunde pentru selecție |
| Închiderea raportului Extent | 60 de secunde pentru selecție |

Pregătirea se măsoară separat de achiziția browserului. Publicarea se măsoară pentru întreaga selecție, iar eliberarea pentru fiecare invocare.

[Ghidul Selenium](../../atf-selenium/README.md) indică proba de curățare disponibilă în ediție. [Testul de lifecycle JUnit](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java) verifică un raport comun cu invocări independente.

[Testele de admitere](../../atf-governance/src/test/java/com/atf/governance/review/SelectionEvidenceRulesTest.java) verifică măsurătorile înregistrate.

## Cum compari eșantioanele

- Grupează rulările după motor, gazdă, versiunea SDK și cazurile selectate.
- Citește prima invocare ca rulare la rece în proces și următoarele ca rulări la cald. Fiecare invocare are propriile resurse de browser.
- Consemnează starea cache-ului. Un cache pregătit măsoară pornirea cu browserul deja instalat.
- Păstrează duratele originale alături de audit. Compară aceleași faze între eșantioane repetate.

Consultă [ghidul rezultatelor](Results.md) pentru deciziile de admitere și [strategia de testare](README.md) pentru selecție.
