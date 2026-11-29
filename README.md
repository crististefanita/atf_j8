# ATF — un test UI, două motoare de browser

Java 21 și TestNG execută același test business prin Selenium sau Playwright.
Browser-ul este selectat înainte de inițializare; testul își păstrează paginile,
așteptările și comparațiile auditabile. Extent este randat de biblioteca Reporting publicată exactă.

## Fluxul dovezilor

```mermaid
flowchart LR
    Test["Același test TestNG"] --> UI["Contract UI neutru"]
    UI --> Select{"ui.engine"}
    Select --> PW["Playwright"]
    Select --> SE["Selenium"]
    PW --> Browser["Browser desktop"]
    SE --> Browser
    UI --> Audit["Dovezi așteptat / observat"]
    Audit --> Report["Reporting publicat → Extent"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

Săgețile continue arată apelurile și publicarea dovezilor. Furnizorii execută mecanica; comparațiile consumatorului decid acceptanța business. Un clic încheiat este o observație, iar o comparație trecută este un verdict explicit.

</details>

## Responsabilitatea modulelor

| Modul | Deține | Punct de pornire |
|---|---|---|
| atf-core | Configurare imuabilă, comparații și dovezi neutre | [Core](atf-core/README.md) |
| atf-ui | SPI, selecția furnizorului și acțiuni auditate | [UI](atf-ui/README.md) |
| atf-playwright | Ciclul browser-ului Playwright și mecanica | [Playwright](atf-playwright/README.md) |
| atf-selenium | Ciclul browser-ului WebDriver și mecanica | [Selenium](atf-selenium/README.md) |
| atf-reporting | Adaptorul consumator către renderer-ul publicat | [Raportare](atf-reporting/README.md) |
| atf-testng | Invocări TestNG, rezultate și curățare | [TestNG](atf-testng/README.md) |
| atf-tests | Paginile aplicației și exemplul comun de catalog | [Verificări ale aplicației](atf-tests/README.md) |
| atf-governance | Controale pentru surse, artefacte și documentație | [Guvernanță](atf-governance/README.md) |

## Executarea aceluiași scenariu

Exemplul de catalog deschide un produs și îi verifică identitatea și acțiunea de detaliu.
Citește demo-ul public fără conturi noi sau schimbarea datelor produsului.
Aceeași metodă sursă rulează cu oricare motor configurat.

<details>
<summary>Verificări implicite și execuții explicite în browser</summary>

Rulează din rădăcina unei copii izolate a reactorului:

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

Verificările implicite acoperă componente și guvernanță. Profilul ui adaugă
exemplul în browser real. [Testarea](docs/Testing.md) explică pregătirea și limitele dovezilor.

</details>

Vezi [configurarea](docs/Configuration.md) pentru executabile și rezultat portabil,
[arhitectura](docs/Architecture.md) pentru limitele ciclului de viață și
[feedback-ul](docs/feedback/README.md) pentru lucrările acceptate.

Citește [contractul de raportare](docs/Reporting.md) pentru dovezi și rezultate auditabile.

## Biblioteca partajată

[Catalogul local](lib/README.md) leagă coordonatele, octeții și proveniența.
ATF adaugă adaptoare proprii și consumă renderer-ul fără o copie a implementării.
