# Arhitectură și ciclu de viață

Core deține setările imuabile și valorile dovezilor. UI deține contractul neutru;
furnizorul selectat deține toate resursele browser-ului. JUnit și Reporting sunt
adaptoare consumatoare, astfel încât o pagină nu importă WebDriver sau Playwright.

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

## Ciclul de viață al selecției și invocării

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Config["Setări de selecție"] -->|deschide| Session["Raport unic"]
    Session -->|alocă| Browser["Browser alocat"]
    Browser -->|rulează| Test["Execuție caz"]
    Test -->|publică| Evidence["Comparații"]
    Evidence -->|declanșează| Cleanup["Eliberare browser"]
    Cleanup -->|decide| More{"Mai sunt cazuri?"}
    More -->|da| Browser
    More -->|nu| Close["Închide raportul"]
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

Adaptorul respinge un scenariu UI trecut fără comparație auditabilă.
Cronometrarea fazelor separă captura și publicarea de execuție. Un test eșuat
nu transformă automat eliberarea reușită a resurselor într-o curățare eșuată.

Capturile păstrează întregul viewport configurat. Biblioteca încadrează imaginea
și îi păstrează proporțiile; adaptorul nu decupează pagina și nu copiază renderer-ul.
Raportul este publicat după închiderea tuturor invocărilor.

Callback-urile Jupiter admit execuția secvențială înaintea alocării. Stocul rădăcină
deține o sesiune de raportare pentru întreaga selecție a motorului și o închide după
toate invocările, inclusiv când o clasă eșuează. Inspectarea HTML verifică inventarul
fazelor și comparațiilor din sursă. Fiecare invocare deține un browser nou, starea
mutabilă a scenariului și verdictul propriu; raportul comun nu le partajează.
Cardurile UI nu cer dovezi HTTP inventate.

Ajutoarele de pagină ale aplicației depind doar de modulul UI neutru. Compoziția JUnit și ambii furnizori de browser sunt dependențe de test ale modulului aplicației; fiecare furnizor și adaptorul de raportare își păstrează propriile verificări de componentă.

Etapele Shop compun operațiile aplicației cu [valorile așteptate și regulile API](../../atf-shop-contracts/README.md). Furnizorii observă traficul browserului prin jurnalul neutru. RAG și guvernanța verifică dovezile separat de execuție.

Scenariile de aplicație și probele de compunere aparțin modulului Shop. Probele pentru regulile API și așteptările de comandă sunt lângă implementare, în biblioteca de contracte. Politica executabilă a dovezilor aparține [guvernanței](../../atf-governance/contracts/shop/evidence-contract.json).
