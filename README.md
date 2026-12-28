# ATF — automatizare UI reutilizabilă, rezultate auditabile

ATF păstrează așteptările business independente de mecanica browser-ului. Un
scenariu JUnit comun folosește contractul UI neutru; configurarea selectează
Playwright sau Selenium înaintea inițializării.

Fiecare invocare deține propriul browser. Comparațiile explicite și capturile
complete devin dovezi Extent prin biblioteca Reporting publicată.


[Harta documentației](docs/README.md) trimite fiecare întrebare la un responsabil.

## Privire de ansamblu

| Perspectivă | Ce deține ATF | Limita dovezii |
|---|---|---|
| Business | Șase scenarii neutre ale aplicației și comparații explicite așteptat/observat | Comparația consumatorului decide acceptanța |
| Runtime | Ciclul JUnit și furnizorul Playwright sau Selenium selectat | Mecanica furnizorului rămâne în spatele contractului UI neutru |
| Raportare | [Pachetul Reporting și recepția Shop](atf-reporting/README.md#reporting-to-shop) | `GIVEN → WHEN → THEN → RESULT` în raportul Extent HTML original |


## Fluxul dovezilor

Același caz Shop produce un verdict și o explicație în raport.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Runner["JUnit"] -->|rulează| Case["Caz Shop"]
    Case -->|colectează| Observed["Observații"]
    Observed -->|intră în| Check["Comparație"]
    Check -->|susține| Native["Verdict nativ"]
    Check -->|explică| Report["Extent HTML"]
```

<details>
<summary><strong>Legendă — responsabilitate și dovezi</strong></summary>

- JUnit pornește motorul Playwright sau Selenium din configurație. Cazul Shop folosește contractul UI comun.
- Cazul Shop deține valorile așteptate și adaugă dovezi API doar când scenariul le cere.
- Rezultatul nativ consemnează verdictul. Identificatorul rulării leagă auditul și HTML-ul Extent de aceeași selecție.

</details>

<details>
<summary><strong>Referințe — sursă și limita reviziei</strong></summary>

[Scenariul aplicației](atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java); [Ciclul Jupiter](atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

<details>
<summary><strong>Trasee în documentație</strong></summary>

| Următoarea întrebare | Traseu de lectură |
|---|---|
| Cum este compus ATF? | [Responsabilitatea modulelor](#module-ownership) și [arhitectura](docs/architecture/Architecture.md) |
| Ce verificări trebuie executate? | [Inventarul verificărilor](docs/testing/README.md) și [configurația](docs/architecture/Configuration.md) |
| De ce putem avea încredere în rezultat? | [Contractul de raportare](docs/Reporting.md) și [artefactele originale](artifacts/README.md) |
| Cum se revizuiește o schimbare? | [Bune practici](docs/architecture/BestPractices.md) și [guvernanță](docs/governance/Governance.md) |

</details>

[Inventarul verificărilor](docs/testing/README.md) prezintă selecțiile și limitele dovezilor.

<a id="technology-stack"></a>

## Tehnologii folosite

Stack-ul separă mecanica browser-ului, rezultatele native ale testelor și dovezile
publicate. Versiunile urmează POM-urile selectate ale proiectului și publicației.

<details>
<summary><strong>Tehnologii folosite — execuție, raportare și verificare</strong></summary>

| Tehnologie | Selecție | Rol | Declarație |
|---|---|---|---|
| Java | 21 | Contracte tipizate și analiză de sursă | [Build](pom.xml) |
| Maven | reactor | Construirea modulelor, dependențe și profiluri de test | [Build](pom.xml) |
| JUnit | 5.13.4 | Ciclul invocărilor și rezultate native | [JUnit](atf-junit/pom.xml) |
| Playwright | 1.65.1 | Furnizor de browser desktop prin SDK | [Playwright](atf-playwright/pom.xml) |
| Selenium | 4.54.0 | Furnizor de browser desktop prin WebDriver | [Selenium](atf-selenium/pom.xml) |
| Reporting | 1.0.0-j35 | API publicat pentru dovezi și compoziția renderer-ului | [Adaptor](atf-reporting/pom.xml) |
| ExtentReports | 5.1.2 | Randare HTML în publicația selectată | [POM publicat](lib/atf-reporting-1.0.0-j35.pom) |
| Jackson | 2.17.2 | YAML de raportare și JSON pentru dovezi | [POM publicat](lib/atf-reporting-1.0.0-j35.pom) |
| FreeMarker | 2.3.32 | Șabloane în renderer-ul publicat | [POM publicat](lib/atf-reporting-1.0.0-j35.pom) |
| Jsoup | 1.23.2 | Inspecția HTML-ului original și contracte de componentă | [POM publicat](lib/atf-reporting-1.0.0-j35.pom) |
| Mermaid | Markdown | Diagrame de arhitectură și flux al dovezilor | [Practici](docs/architecture/BestPractices.md) |

Runtime-ul Maven instalat depinde de mediu. Java 21 este ținta de compilare a proiectului.

Jackson este declarat și de atf-api; FreeMarker și Jsoup sunt consumate prin perechea Reporting publicată. Setările UI folosesc [properties](config/atf.properties); politica de raportare folosește [YAML](config/atf.yaml).

</details>

<a id="module-ownership"></a>

## Responsabilitatea modulelor

| Modul | Deține | Punct de pornire |
|---|---|---|
| atf-core | Configurare imuabilă, comparații și dovezi neutre | [Core](atf-core/README.md) |
| atf-api | JSON limitat, redactare și trafic pasiv | [API](atf-api/README.md) |
| atf-ui | SPI, selecția furnizorului și acțiuni auditate | [UI](atf-ui/README.md) |
| atf-playwright | Ciclul browser-ului Playwright și mecanica | [Playwright](atf-playwright/README.md) |
| atf-selenium | Ciclul browser-ului WebDriver și mecanica | [Selenium](atf-selenium/README.md) |
| atf-reporting | Adaptorul consumator către renderer-ul publicat | [Raportare](atf-reporting/README.md) |
| atf-junit | Invocări JUnit, rezultate și curățare | [JUnit](atf-junit/README.md) |
| atf-shop-contracts | Reguli API și așteptări independente pentru comenzi | [Contracte](atf-shop-contracts/README.md) |
| atf-shop | Scenarii Practice Shop, pagini și pregătirea datelor | [Shop](atf-shop/README.md) |
| atf-rag | Regăsirea surselor cu citări limitate | [RAG](atf-rag/README.md) |
| atf-governance | Controale pentru surse, artefacte și documentație | [Guvernanță](atf-governance/README.md) |

## Executarea aceluiași scenariu

Catalogul verifică identitatea produsului. Alte cinci scenarii de cumpărare
păstrează intenția de referință: vizitator UI+API, UI-only, flux UI consolidat,
cont nou și cont existent. Același cod rulează pe ambele motoare.

[Contractul aplicației](docs/PracticeShop.md) explică datele sintetice și pregătirea
contului. [Cazurile de admitere](docs/RAG.md#pilot-admission) leagă verdictele de testele lor.

<details>
<summary><strong>Verificări implicite și execuții explicite în browser</strong></summary>

Rulează din rădăcina unei copii izolate a reactorului:

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

Verificările implicite acoperă componente și guvernanță. Profilul ui adaugă
cele șase scenarii în browser real. [Testarea](docs/testing/README.md) explică pregătirea și limitele dovezilor.

</details>

Vezi [configurarea](docs/architecture/Configuration.md) pentru executabile și rezultat portabil,
[arhitectura](docs/architecture/Architecture.md) pentru limitele ciclului de viață și
[feedback-ul activ](docs/feedback/README.md) pentru lucrările rămase.

Citește [contractul de raportare](docs/Reporting.md) pentru dovezi și rezultate
auditabile, precum și [bunele practici](docs/architecture/BestPractices.md) pentru redactarea și
revizuirea testelor și documentației.

## Biblioteca partajată

[Catalogul local](lib/README.md) leagă coordonatele, octeții și proveniența.
ATF adaugă adaptoare proprii și consumă renderer-ul fără o copie a implementării.

## Guvernanță reutilizabilă

[Contractul bibliotecii](docs/governance/ATF_Governance_Library.md) și [ghidul de integrare](lib/README.Governance.md) separă regulile comune de politicile locale. Wrapper-ele JUnit ale proiectului păstrează selecția, fixture-urile negative și cerințele suplimentare.
