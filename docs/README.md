# Harta documentației

Alege decizia pe care trebuie să o iei. README-ul rădăcină explică proiectul;
această hartă trimite la detalii fără să repete cataloage de module sau tabele de tehnologii.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Question["Întrebarea cititorului"] -->|explorează| Design["Arhitectură și setări"]
    Question -->|verifică| Proof["Testare și raportare"]
    Question -->|întreține| Change["Guvernanță și redactare"]
```

<details>
<summary><strong>Legendă — trasee de lectură</strong></summary>

- Săgețile trimit întrebarea cititorului la responsabilul stabil al documentației.
- Traseele descriu ordinea lecturii, nu dependențe software sau ordinea execuției.

</details>

<details>
<summary><strong>Referințe — responsabilii proiectului și redactării</strong></summary>

[Prezentarea proiectului](../README.md); [Contractul de redactare](architecture/BestPractices.md); [Regulile executabile](../atf-governance/README.md).

</details>

| Decizia cititorului | Responsabil | Ce explică |
|---|---|---|
| Înțelegerea compoziției | [Arhitectură](architecture/Architecture.md) | Direcția dependențelor, ciclul de viață și responsabilitatea dovezilor |
| Configurarea framework-ului | [Configurație](architecture/Configuration.md) | Setări publice, validare și căi portabile |
| Alegerea verificării | [Testare](testing/README.md) | Niveluri, scenarii existente și limite ale dovezilor |
| Înțelegerea aplicației | [Practice Shop](PracticeShop.md) | Parcursuri comune, pregătirea datelor și limitele UI/API |
| Citirea rezultatului original Shop | [Rezultate](testing/Results.md#match-original-shop-run) | Recipisa, rezultatul nativ, auditul și raportul aceleiași execuții |
| Înțelegerea modelului de raportare | [Raportare](Reporting.md) | Puncte de control și dovezi randate |
| Revizia cu sursa în context | [RAG](RAG.md) | Context citat, autoritatea politicii și admiterea dovezilor |
| Revizia unei schimbări | [Guvernanță](governance/Governance.md) | Reguli executabile, controale negative și indicații de reparare |
| Reutilizarea guvernanței | [Biblioteca comună](governance/ATF_Governance_Library.md) | Publicație fixată, politici locale și dovezi de adoptare |
| Scrierea unui document sau test util | [Bune practici](architecture/BestPractices.md) | Structură concisă, responsabilitate și dovadă independentă |
| Găsirea lucrărilor rămase | [Feedback activ](feedback/README.md) | ToDo-uri locale actuale și criterii verificabile de închidere |

README-urile modulelor dețin punctele de intrare, limitele și verificarea componentelor. [Artefactele](../artifacts/README.md) dețin catalogul Extent publicat; dovezile auxiliare de revizie rămân în afara proiectului.

Comenzile rămân în secțiuni etichetate și colapsate.

## Indici pe responsabilități

- [Arhitectură](architecture/README.md)
- [Guvernanță](governance/README.md)
