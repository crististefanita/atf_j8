# Arhitectură și ciclu de viață

Shop apelează contractul UI neutru. Motorul configurat deține browserul, iar JUnit deține invocarea și rezultatul nativ.

[Module](#architecture-modules) · [Ciclul de viață](#architecture-lifecycle) · [Revizia LangGraph](../RAG.md#langgraph-review)

<a id="architecture-modules"></a>

## Responsabilitatea modulelor

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Shop["Shop"] -->|folosește| UI["Contract UI"]
    Shop -->|verifică| Contracts["Contracte Shop"]
    Shop -.->|la testare| JUnit["Adaptor JUnit"]
    Shop -.->|la testare| Providers["Furnizori UI"]
    Providers -->|implementează| UI
    JUnit -->|publică| Reporting["Raportare"]
    UI -->|înregistrează| API["Dovezi HTTP"]
    UI -->|folosește| Core["Core"]
```

<details>
<summary><strong>Legendă — responsabilitate și direcția dependențelor</strong></summary>

- Săgețile continue merg de la consumator la dependența de compilare; cele punctate arată compoziția în scope test.
- Furnizorii depind de contractul UI neutru. Core nu depinde de UI sau de un furnizor.
- Vederea arată compoziția runtime și a aplicației; catalogul rădăcină acoperă și RAG și guvernanța.

</details>

<details>
<summary><strong>Referințe — sursă și limita reviziei</strong></summary>

[Regulile modulelor](../../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Ciclul Jupiter](../../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

## Structura surselor Java

- [POM-ul rădăcină](../../pom.xml) declară modulele de la rădăcina proiectului.
- Fiecare modul își păstrează sursele Java în `src/main/java` și testele în `src/test/java`.
- Controlul de responsabilitate verifică sursele Java din proiect. Directoarele Maven `target` conțin ieșiri generate. [Controale de responsabilitate](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java)

<a id="architecture-lifecycle"></a>

## Ciclul de viață al selecției și invocării

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Config["Setări"] -->|deschid| Session["Raport de rulare"]
    Session -->|cuprinde| Invocation["Invocare UI"]
    Invocation -->|salvează| Evidence["Comparații"]
    Invocation -->|eliberează| Cleanup["Închidere browser"]
    Cleanup -->|următorul caz| Invocation
    Cleanup -->|ultimul caz| Close["Închide raportul"]
```

<details>
<summary><strong>Legendă — responsabilitate și dovezi</strong></summary>

- Săgețile deschid un raport al selecției, repetă lucrul invocărilor și închid raportul după ultima invocare.
- Configurația invalidă eșuează înaintea alocării browser-ului; fiecare invocare deține achiziția și eliberarea.
- Curățarea păstrează eroarea primară. O eroare exclusiv de curățare respinge totuși invocarea.
- Dacă o citire expirată rămâne activă, ciclul de viață consemnează eliberarea amânată și închide browserul după citire.

</details>

<details>
<summary><strong>Referințe — sursă și limita reviziei</strong></summary>

[Regulile modulelor](../../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Ciclul Jupiter](../../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

## Sensul dovezilor

| Element | Semnificație |
|---|---|
| ACTION | Operația browser-ului s-a încheiat; nu dovedește o cerință business |
| VALIDATION | Valori așteptate/observate complete și rezultat calculat independent |
| FAILURE | Cauza originală a operației sau ciclului de viață, cu dovezi proprii |
| Rezultatul scenariului | Rezultatul JUnit reconciliat cu eșecurile comparațiilor înregistrate |

Lanțul de audit urmează o singură succesiune vizibilă în raportul generat:

| Unitate de audit | Dovadă în raport | Responsabilul deciziei |
|---|---|---|
| GIVEN | Motorul configurat și faza de inițializare | Adaptorul JUnit |
| WHEN | Acțiune încheiată, cu țintă și durată | Furnizorul UI selectat |
| THEN | Checkpoint cu așteptat, observat și viewport capturat | Comparația consumatorului |
| RESULT | PASS, FAIL sau SKIP după teardown | Adaptorul JUnit și Reporting |

## Ce aparține rulării și ce aparține invocării?

| Domeniu | Responsabil | Regulă |
|---|---|---|
| Selecția motorului | Stocul rădăcină Jupiter | Admite execuția secvențială înaintea alocării. Deschide un raport și îl închide după toate invocările, inclusiv când o clasă eșuează |
| Invocarea testului | Adaptorul JUnit și furnizorul selectat | Fiecare invocare deține browserul propriu, starea mutabilă a scenariului și verdictul propriu |
| Eliberarea resurselor | Adaptorul JUnit | Păstrează eșecul original. Cronometrarea capturii și a publicării rămâne separată de curățare |
| Publicarea raportului | Biblioteca Reporting | Păstrează întregul viewport și proporțiile. Reconciliază HTML-ul cu fazele și comparațiile din sursă după închiderea tuturor invocărilor |
| Acceptanța UI | Comparația consumatorului | Un scenariu UI trecut cere o comparație auditabilă. Scenariile strict UI folosesc observațiile UI proprii |

## Unde stau regulile aplicației?

| Responsabilitate | Sursă |
|---|---|
| Pagini și acțiuni de browser | [Shop](../../atf-shop/README.md) apelează [contractul UI neutru](../../atf-ui/README.md#ui-interactions) |
| Așteptări de business și verificări API | [Contractele Shop](../../atf-shop-contracts/README.md) |
| Compoziția testelor | Shop compune JUnit și ambii furnizori de browser în domeniul testelor. Fiecare adaptor deține verificările sale de componentă |
| Admiterea dovezilor | [Politica Shop](../../atf-governance/contracts/shop/evidence-contract.json) stabilește cerințele. [Revizia RAG](../RAG.md#langgraph-review) pornește de la un rezultat existent |
