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

## Cum citești duratele

| Durată | Cum o interpretezi |
|---|---|
| `acquireMillis` | Timpul de achiziție a resurselor browserului pentru furnizorul ales |
| `prepareMillis` | Pregătirea scenariului, inclusiv datele și operațiile de configurare |
| `releaseMillis` | Timpul de eliberare a resurselor deținute de invocare |
| `reportOpenMillis` și `reportCloseMillis` | Costul publicării pentru întreaga selecție |

## Cum compari eșantioanele

- Grupează rulările după motor, gazdă, versiunea SDK și cazurile selectate.
- Citește prima invocare ca rulare la rece în proces și următoarele ca rulări la cald. Fiecare invocare are propriile resurse de browser.
- Consemnează starea cache-ului. Un cache pregătit măsoară pornirea cu browserul deja instalat.
- Păstrează duratele originale alături de audit. Compară aceleași faze între eșantioane repetate.

Consultă [ghidul rezultatelor](Results.md) pentru deciziile de admitere și [strategia de testare](README.md) pentru selecție.
