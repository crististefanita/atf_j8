# Arhitectură și ciclu de viață

Core deține setările imuabile și valorile dovezilor. UI deține contractul neutru;
furnizorul selectat deține toate resursele browser-ului. JUnit și Reporting sunt
adaptoare consumatoare, astfel încât o pagină nu importă WebDriver sau Playwright.

## Responsabilitatea modulelor

```mermaid
flowchart LR
    Shop["atf-shop"] --> UI["atf-ui"]
    Shop -. test .-> JUnit["atf-junit"]
    Shop -. test .-> PW["atf-playwright"]
    Shop -. test .-> SE["atf-selenium"]
    PW --> UI
    SE --> UI
    JUnit --> UI
    JUnit --> Reporting["atf-reporting"]
    Reporting --> Core["atf-core"]
    UI --> Core
    UI --> API["atf-api"]
    API --> Core
```

<details>
<summary>Legendă — responsabilitate și direcția dependențelor</summary>

- Săgețile continue merg de la consumator la dependența de compilare; cele punctate arată compoziția în scope test.
- Furnizorii depind de contractul UI neutru. Core nu depinde de UI sau de un furnizor.
- Vederea arată compoziția runtime și a aplicației; catalogul rădăcină acoperă și RAG și guvernanța.

</details>

<details>
<summary>Referințe — sursă și limita reviziei</summary>

[Regulile modulelor](../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Ciclul Jupiter](../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

## Ciclul de viață al invocării

```mermaid
flowchart LR
    Config["Capturare setări"] --> Provider["Selecție furnizor"]
    Provider --> Browser["Achiziție browser"]
    Browser --> Test["Execuție test"]
    Test --> Evidence["Publicare comparații"]
    Evidence --> Cleanup["Eliberare resurse"]
    Cleanup --> Close["Închidere Extent după selecție"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

- Săgețile arată ordinea execuției, separat de direcția dependențelor Maven.
- Configurația invalidă eșuează înaintea alocării browser-ului; fiecare invocare deține achiziția și eliberarea.
- Curățarea păstrează eroarea primară. O eroare exclusiv de curățare respinge totuși invocarea.

</details>

<details>
<summary>Referințe — sursă și limita reviziei</summary>

[Regulile modulelor](../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Ciclul Jupiter](../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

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

Callback-urile Jupiter admit execuția secvențială înaintea alocării. Fiecare
invocare primește un browser nou; clasa deține sesiunea de raportare. Ultimul
callback închide și inspectează HTML-ul față de inventarul fazelor și
comparațiilor din sursă. Cardurile UI nu cer dovezi HTTP inventate.

Ajutoarele de pagină ale aplicației depind doar de modulul UI neutru. Compoziția JUnit și ambii furnizori de browser sunt dependențe de test ale modulului aplicației; fiecare furnizor și adaptorul de raportare își păstrează propriile verificări de componentă.

Etapele Shop dețin rutele aplicației și valorile independente. Furnizorii observă traficul aceluiași browser printr-un jurnal neutru; nu repetă mutațiile. RAG regăsește contextul citat din surse; guvernanța verifică dovezile de execuție. Niciunul nu este o dependență de execuție a testelor aplicației.

Shop deține în același modul paginile reutilizabile și validarea din src/main, controalele de componentă și cele șase scenarii din src/test, iar contractul de revizie și toate controalele de guvernanță aparțin atf-governance/contracts/shop. JUnit și furnizorii sunt dependențe în scope test; pachetul reutilizabil nu exportă scenarii executabile.

Durata de viață a browser-ului aparține invocării; durata raportului aparține selecției complete a motorului. Raportul comun nu partajează starea browser-ului sau verdictele de business. Raportul deținut de rădăcină se închide și când unele clase eșuează.
