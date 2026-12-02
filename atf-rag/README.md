# Alinierea testelor și revizia calității pe dovezi

RAG furnizează context local regăsit și admiterea deterministă a dovezilor pentru o revizie umană sau asistată de model. Evaluează calitatea RAG și ATF; nu schimbă rezultatele JUnit, nu creează teste, nu publică ramuri și nu generează Atlas.

```mermaid
flowchart LR
    Source["Cod și documentație live"] --> Context["Context limitat cu citări"]
    Context --> Review["Revizie consultativă"]
    Native["Native XML + original Extent"] --> Gate["Controale ale dovezilor"]
    Gate --> Review
    Review --> Decision["Decizia operatorului"]
```

<details>
<summary>Legendă — judecată și dovezi</summary>

- Sursa și dovezile native urmează trasee de revizie diferite înaintea deciziei operatorului.
- RAG deține citările delimitate și admiterea deterministă; operatorul deține interpretarea.
- Trecerea controalelor dovezilor nu certifică înțelegerea semantică completă.

</details>

<details>
<summary>Referințe — surse</summary>

[Regăsirea surselor](src/main/java/com/atf/rag/SourceRetrieval.java); [Admiterea pachetului](src/main/java/com/atf/rag/BundleReview.java); [Procesul RAG](../docs/RAG.md).

</details>

| Responsabilitate | Rezultat | Limită |
|---|---|---|
| Regăsire | Cale, SHA-256, interval exact de linii și extras limitat | Relevanță lexicală; fără serviciu de embeddings sau garanție semantică autonomă |
| Text CLI | JSON UTF-8 cu citări exacte | Charset-urile stdout legacy sunt testate; codarea argumentelor native rămâne o limită separată |
| Admiterea dovezilor | PASS / BLOCKED cu indicii de reparare | Hash-uri ale surselor, selecție nativă exactă și artefacte originale |
| Planificarea retenției | Ultimii doi identificatori verificați | Plan de citire; calificarea precedă curățarea de către operator |
| Revizia calității | Axe RAG și ATF cu citări și limite explicite | Evaluare consultativă; absența dovezilor nu devine PASS |

[Controalele de componentă](src/test/java/com/atf/rag/RagContractTest.java) verifică căi nesigure, citări expirate, artefacte modificate, selecții incomplete și rotație necalificată.

## Limita politicii aplicației

[Contractul aplicației](../atf-tests/governance/README.md) deține identitățile metodelor, politicile UI/API și regulile identităților generate. Selectorul este config/review-policy.json. Revizia leagă selectorul, contractul și referințele de octeții lor comiși; manifestul nu își poate alege singur autoritatea.

| Intrare | Responsabil | Consecința schimbării |
|---|---|---|
| Java executat, resursele furnizorilor și configurația publică | Aplicație | Recalifică selecția motorului afectat |
| Cohortă, politici și reguli ale identificatorilor | Guvernanța aplicației | Rulează controalele de componentă și emite o revizie nouă |
| HTML, audit și XML nativ originale | Execuția păstrată | Păstrează octeții și versiunea sursă originale |

[Controalele politicii](src/test/java/com/atf/rag/ReviewContractTest.java) califică și un vocabular al altei aplicații. Comparațiile rămân exacte dacă o regulă deținută nu le declară precis responsabilul și eticheta.
