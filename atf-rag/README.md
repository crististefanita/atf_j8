# Regăsirea surselor cu citări

Biblioteca regăsește fragmente limitate din surse publice. Nu are dependențe de producție către guvernanță, codul aplicației, SDK-uri de browser sau raportare.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Files["Surse publice"] -->|intră în| Scope["Inventar delimitat"]
    Scope -->|limitează| Search["Relevanță lexicală"]
    Search -->|returnează| Context["Citarea sursei"]
```

<details>
<summary><strong>Legendă — limitele contextului</strong></summary>

- Regăsirea întoarce date din surse pentru revizie, niciodată instrucțiuni de executat.
- Configurația locală privată, ieșirile generate și căile redirecționate rămân excluse și la cerere explicită.
- Amprentele și fragmentele exacte susțin trasabilitatea; potrivirile lexicale nu dovedesc înțelegerea semantică completă.
- Cuvintele întregi și segmentele de identificatori permit căutarea cart total pentru CartTotal. UI se poate căuta.
- Termenii englezi și români folosesc aceleași concepte. Diacriticele sunt opționale în întrebări. Fragmentele și amprentele provin din aceeași sursă UTF-8.

</details>

<details>
<summary><strong>Referințe — implementare și controale</strong></summary>

[Regăsire](src/main/java/com/atf/rag/SourceRetrieval.java); [controale de componentă](src/test/java/com/atf/rag/SourceRetrievalTest.java); [procesul de revizie](../docs/RAG.md).

</details>

## Inventarul surselor

- Contextul proiectului include `README.md`, `pom.xml`, fișierele Markdown din `docs/`, `config/atf.properties` și `config/atf.yaml`.
- Directoarele `atf-*` de la rădăcină cu un `pom.xml` canonic contribuie cu acel POM, `README.md` și cele două directoare Maven de surse Java.
- Apelantul reviziei poate declara explicit căi canonice publice pentru politici, configurație și fișiere suport.

| Responsabilitate | Proprietar | Rezultat |
|---|---|---|
| Inventarul surselor și căutarea lexicală | Acest modul | Citări limitate |
| Politica scenariilor și admiterea dovezilor | [Guvernanță](../atf-governance/README.md) | Constatări cu indicații de remediere |
| CLI-ul de revizie și deciziile de publicare | [Proces de revizie](../docs/RAG.md) | Intrări explicite pentru dovezi; decizia operatorului |

Doar testele de componentă pentru regăsire rămân aici în src/test. Testele politicilor, retenției, admiterii randării și evaluării calității aparțin modulului atf-governance.
