# Strategia de testare

Păstrează așteptările business independente de motorul browser-ului. Folosește
verificări de componentă pentru erori și acceptanță în browser real pentru aplicație.

```mermaid
flowchart LR
    Case["Test business comun"] --> Choice{"ui.engine"}
    Choice --> PW["Playwright"]
    Choice --> SE["Selenium"]
    PW --> Site["Demo Practice Shop"]
    SE --> Site
    Site --> Facts["Stare observată"]
    Facts --> Verdict["Așteptat / observat"]
    Verdict --> Report["Dovezi Extent"]
```

<details>
<summary>Legendă — selecție și dovezi</summary>

Săgețile arată execuția și fluxul dovezilor. Schimbarea furnizorului păstrează
testul și valorile așteptate. Observarea paginii sau încheierea unui clic nu decide
verdictul business; o comparație explicită îl decide.

</details>

<details>
<summary>Referințe — sursă și limita reviziei</summary>

[Scenariul aplicației](../atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java); [Controalele native](../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java).

</details>

## Alege nivelul care poate observa defectul

| Nivel | Decizie | Dovezi |
|---|---|---|
| Componente | Configurare, maparea evenimentelor și ciclul de viață | Rezultate native JUnit și controale negative |
| Guvernanță | Identități generice, dependențe și structura documentelor | Constatări cu sursă și indicație de reparare |
| Aplicație | Produsul selectat își păstrează identitatea | Aceeași metodă prin fiecare furnizor de browser real |
| Artefact | Dovezile publicate rămân lizibile și corecte | DOM original, PNG-uri complete și interacțiune în browser |

## Catalog și cumpărare

[CatalogUiIT](../atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java) nu are
ramificații după motor. [Ajutoarele de pagină](../atf-tests/src/main/java/com/atf/tests/ui)
folosesc doar contractul UI comun.

| Comparație | Stare observată |
|---|---|
| Un produs din catalog are nume | Numele primului produs vizibil |
| Detaliile produsului au fost accesate | Ruta curentă începe cu /product/ |
| Numele selectat este păstrat | Numele din detaliu coincide cu cel capturat din catalog |
| Acțiunea de cumpărare este vizibilă | Textul afișat al acțiunii este Add to cart |

Scenariul citește catalogul public. Nu dovedește acoperirea întregii aplicații.
Porturile de componentă izolează comportamentul framework-ului; nu înlocuiesc
aplicația publicată.

Comparația acțiunii de cumpărare verifică textul afișat. Nu stabilește
disponibilitatea stocului, un control activ sau o cumpărare încheiată.

## Validare înaintea achiziției browser-ului

Componentele configurării resping atât construcția directă invalidă, cât și
proprietățile incorecte. Extensia Jupiter respinge paralelismul global sau modul
CONCURRENT înaintea deschiderii unui raport sau browser. Probele prin launcher
păstrează cauza originală și disting succesul, abandonul și eșecul.

| Eveniment nativ | Rezultat în raport | Acceptanță |
|---|---|---|
| Comparație și curățare reușite | PASS | Invocarea nativă reușește |
| Abandon Jupiter intenționat după inițializarea browser-ului | SKIP | Invocarea nativă este abandonată |
| Inițializare browser abandonată | FAIL | Cauza originală rămâne; nicio sesiune validă nu a fost achiziționată |
| Eroare setup/body, lipsă comparație sau eroare cleanup | FAIL | Invocarea nativă eșuează |
| Test dezactivat | Fără artefact | Jupiter îl omite înaintea alocării resurselor |

JUnit Jupiter 5.13.4 și Platform 1.13.4 sunt aliniate prin JUnit BOM.
Surefire 3.5.3 selectează furnizorul JUnit Platform. Controalele componentei folosesc
launcher-ul real cu porturi de înregistrare; observațiile descriu comportamentul
framework-ului și nu stabilesc acceptanța aplicației.

Fiecare fork Surefire are heap maxim 512 MiB, metaspace maxim 192 MiB și un
singur fork reutilizat per modul. Guvernanța verifică politica POM și memoria
nativă. Califică motoarele secvențial; inițializarea și curățarea rămân vizibile
independent de comparațiile din corp.

## Interpretarea rezultatului

- Verify implicit selectează componente și guvernanță. Profilul ui adaugă
  toate cele șase metode ale aplicației prin motorul configurat.
- Controalele negative pot genera diagnosticări interne FAIL. Testele exterioare
  verifică atât cauza originală, cât și rezultatul nativ JUnit.
- O invocare omisă rămâne distinctă de eroare. Eroarea exclusivă la curățare sau
  un corp trecut fără comparații raportate respinge rularea.
- XML-ul nativ și codul de ieșire identifică selecția executată. Copiile
  rapoartelor sunt artefacte de prezentare, nu execuții suplimentare.

[Contractul de raportare](Reporting.md) explică responsabilitatea checkpoint-urilor,
previzualizarea comună de 240 de caractere și capturile complete ale viewport-ului.

[Bunele practici](BestPractices.md) acoperă intenția lizibilă, valorile așteptate
independente și controalele negative constructive. Responsabilii modulelor păstrează
testele de componentă; modulul aplicației păstrează scenariul business comun și helperele de pagină.

<details>
<summary>Pregătire și comenzi de execuție</summary>

Rulează din rădăcina unei copii izolate a reactorului. Prima comandă pregătește
artefactele locale și nu execută teste:

```powershell
mvn -B -ntp -DskipTests install
```

Instalează Chromium desktop gestionat de SDK când nu configurezi un executabil explicit:

```powershell
mvn -B -ntp -f atf-playwright/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.microsoft.playwright.CLI' '-Dexec.args=install chromium'
```

Păstrează Node-ul selectat de SDK. Selenium Manager rezolvă Chrome și driverul
normal; executabilele explicite compatibile sunt descrise în [configurare](Configuration.md).

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

Rulează motoarele separat. Compară aceeași clasă, metodă și identitate a sursei în
ambele înregistrări native. Indisponibilitatea demo-ului este acceptanță eșuată;
păstrează dovezile și așteptarea originală.

</details>

## Selecția completă a aplicației

Verificarea de catalog rămâne doar de citire. Cele cinci [scenarii de cumpărare](PracticeShop.md) adaugă comenzi sintetice în demo și păstrează variantele UI-only și UI+API distincte. Fiecare metodă este comună ambelor motoare; nicio ramificare după motor nu intră în etapele business.

| Grup | Responsabilitate | Limită |
|---|---|---|
| Catalog | Identitatea produsului și acțiunea vizibilă | Nu dovedește o cumpărare |
| Vizitator | UI+API, checkpoint-uri UI sau un flux consolidat | Aceeași intenție, politici de dovezi distincte |
| Conturi | Cont nou și cont existent, cu autentificare în SETUP | Pregătirea explicită a contului existent precedă rularea |
| RAG | Context citat, selecție și calitate RAG/ATF | Revizie consultativă; fără schimbarea verdictelor |

Rularea ambelor motoare cere același produs, cantitate, metodă de plată și total independent. Identificatorii generați și duratele pot diferi. XML-ul nativ nominal, audit.json și HTML-ul original se păstrează împreună; numărul de teste singur nu demonstrează paritatea.

Pregătește contul conform [contractului aplicației](PracticeShop.md) înainte de profilul ui. [Procesul RAG](RAG.md) verifică sursele și dovezile înaintea retenției.

La calificare, contul existent poate fi executat primul, imediat după pregătirea explicită. Metodele rămân independente; colectează toate cele șase selecții nominale pe fiecare motor, pe aceleași surse. După schimbări runtime, califică modulele responsabile și actualizează pachetul de dovezi înaintea verificării complete, care respinge rapoartele expirate.
