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

## Citește contextul sursei

Proza și linkurile unui README arată unde se află contractul, implementarea, testul și dovada. Regăsirea citează un pasaj relevant și destinațiile lui din inventarul admis.

Când o singură întrebare este urmată de un comentariu, întrebarea și introducerea ei ghidează ruta prin README. Interogarea completă furnizează citările lexicale și este folosită ca rezervă pentru alegerea rutei.

De la patru citări în sus, două întrebări marcate cu `?` primesc rute README în ordinea lor. A doua are loc pentru README și prima destinație. Scorurile folosesc interogarea completă.

Fragmentele legate pot avea zero potriviri directe. [README-ul Shop](../atf-shop/README.md#find-a-check) arată cum susțin linkurile o revizie.

Un link la `#L2-L4` citează intervalul inclusiv. În Markdown, o ancoră proprie sau un titlu neambiguu deschide un fragment limitat din acea secțiune.

Un fragment nerezolvat păstrează fișierul disponibil pentru căutarea lexicală. Exemplele de cod indentate rămân căutabile ca text.

[Vocabularul local](src/main/resources/com/atf/rag/romanian-terms.properties) mapează termeni românești la engleză. Formele echivalente contează o dată. Conectorii uzuali sunt omiși. Citările păstrează sursa originală.

Într-o consolă veche, trimite întrebarea UTF-8 la intrarea standard prin `GovernanceReview retrieve <root> --stdin`.

După ruta README, regăsirea oferă pasajul cel mai potrivit din fiecare sursă rămasă înainte de alte fragmente din același fișier.

UTF-8 invalid într-un fișier descoperit produce un diagnostic cu calea și păstrează celelalte citări. O sursă declarată trebuie să fie lizibilă în UTF-8.

[Controalele de regăsire](src/test/java/com/atf/rag/SourceRetrievalTest.java) verifică sursele descoperite și declarate. [Testele rutelor bilingve](src/test/java/com/atf/rag/BilingualReadmeRoutesTest.java) verifică linkurile din README-ul proprietarului.

[Controlul CLI nativ](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) verifică citările și diagnosticele în JVM-uri cu ieșire UTF-8 și codări vechi.

Doar testele de componentă pentru regăsire rămân aici în src/test. Testele politicilor, retenției, admiterii randării și evaluării calității aparțin modulului atf-governance.
