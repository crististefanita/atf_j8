# Arhitectură și ciclu de viață

Core deține setările imuabile și valorile dovezilor. UI deține contractul neutru;
furnizorul selectat deține toate resursele browser-ului. JUnit și Reporting sunt
adaptoare consumatoare, astfel încât o pagină nu importă WebDriver sau Playwright.

## Responsabilitatea modulelor

```mermaid
flowchart LR
    Core["atf-core\nsetări și comparații"] --> UI["atf-ui\ncontract neutru"]
    UI --> Providers["Playwright / Selenium\nmecanica furnizorului"]
    Tests["atf-tests\nverificări aplicație"] --> UI
    Tests --> Shop["atf-shop"]
    Shop --> UI
    UI --> API["atf-api"]
    RAG["atf-rag"] --> API
    JUnit["atf-junit\nadaptor ciclu de viață"]
    Reporting["atf-reporting\nadaptor consumator"]
    Tests --> JUnit
    JUnit --> Reporting
    Governance["atf-governance\ncontroale sursă și documente"] -. inspectează .-> Core
    Governance -. inspectează .-> Reporting
```

<details>
<summary>Legendă — responsabilitate și direcția dependențelor</summary>

Săgețile continue arată compoziția runtime. Săgețile punctate arată doar
inspecția de guvernanță; guvernanța nu devine dependență runtime a scenariului
aplicației. Testele aplicației dețin așteptările business, furnizorii dețin
mecanica browser-ului, iar Reporting deține limita renderer-ului publicat.

</details>

<details>
<summary>Referințe — sursă și limita reviziei</summary>

[Regulile modulelor](../atf-governance/src/main/java/com/atf/governance/MavenRules.java); [Ciclul Jupiter](../atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

```mermaid
flowchart LR
    Config["Capturare setări"] --> Provider["Selecție furnizor"]
    Provider --> Browser["Achiziție browser"]
    Browser --> Test["Execuție test"]
    Test --> Evidence["Publicare comparații"]
    Evidence --> Cleanup["Eliberare resurse"]
    Cleanup --> Close["Închidere Extent"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

Diagrama arată ordinea execuției, nu dependențele Maven. Configurarea greșită precede alocarea browser-ului. O eroare ulterioară de curățare este suprimată pe cauza primară existentă; o eroare exclusiv de curățare respinge totuși execuția.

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

Etapele Shop dețin rutele aplicației și valorile independente. Furnizorii observă traficul aceluiași browser printr-un jurnal neutru; nu repetă mutațiile. RAG citește contextul și dovezile, fără să devină o dependență de execuție a testelor.
