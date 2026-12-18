# Selenium

Furnizorul deține ChromeDriver și sesiunea browser-ului. Selenium Manager rezolvă driver-ul când nu este furnizat un executabil explicit.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Action["Click sau scriere"] -->|localizează| Match["Prima potrivire CSS"]
    Match -->|verifică| Ready["Așteptare explicită"]
    Ready -->|execută în| Browser["Chrome"]
```

<details>
<summary><strong>Legendă — responsabilitate și dovezi</strong></summary>

- WebDriver folosește prima potrivire CSS. Așteptarea verifică vizibilitatea și starea activă. Completarea cere și un câmp editabil.
- Adaptorul deține driverul și profilul temporar al browserului. La eliberare măsoară `webdriver-quit` pentru sesiune și serviciu, apoi `profile-cleanup` pentru profil. [Dovezi de componentă](../artifacts/README.md#browser-release-component)
- Limita acțiunii UI este separată de transportul driverului.
- După acțiune, scenariul așteaptă starea aplicației și face comparația.

</details>

<details>
<summary><strong>Referințe — sursă și limita verificării</strong></summary>

[Implementare](src/main/java/com/atf/selenium/SeleniumProvider.java); [Verificare](src/test/java/com/atf/selenium/ProviderTest.java).

</details>

<a id="ui-provider-behavior"></a>

## Comportamentul adaptorului UI

Pornește din [catalogul comun](../atf-ui/README.md#ui-interactions). Urmărește [căutarea unui produs](../atf-ui/README.md#ui-catalog-example) pentru click și verificarea rezultatului sau [selecția nativă](../atf-ui/README.md#ui-select-example) pentru alegerea după etichetă.

| Operație | Comportament în browser |
|---|---|
| Navigare | WebDriver deschide URI-ul. Folosește o observație DOM ca să verifici când aplicația este pregătită. |
| Click și scriere | Așteptările explicite verifică vizibilitatea și starea activă. Completarea cere și un câmp editabil. |
| Citire și selecție | Citirea textului așteaptă vizibilitatea. Selecția nativă folosește eticheta opțiunii. Observația DOM inspectează prima potrivire. |

Când elementul rămâne ascuns sau inactiv, verifică starea pe care o așteaptă scenariul. Dacă WebDriver a găsit elementul, dar clickul eșuează, inspectează ce se află deasupra țintei.

[Implementarea adaptorului](src/main/java/com/atf/selenium/SeleniumEngine.java).

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/selenium/SeleniumProvider.java) | Deține pornirea WebDriver, așteptările explicite și eliberarea browser-ului |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/architecture/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary><strong>Rulează responsabilul cu dependențele necesare din reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-selenium -am test
```

Vezi [Testare](../docs/testing/README.md) pentru selecția browser-ului, inițializare și dovezi.

</details>


Jurnalul performance și comenzile CDP generice citesc traficul sesiunii Chrome. Nu se folosesc clase CDP generate pentru o versiune fixă și nu se repetă cereri.

Duratele provin din timestamp-urile CDP. [Contractul API](../atf-api/README.md) păstrează aceeași semantică precum Playwright.

Inițializarea golește jurnalul performance înainte de a activa captura. Dacă citirea eșuează, adaptorul dezactivează captura și păstrează cauza inițială.

Bufferul pasiv Network este limitat și păstrat în afara renderer-ului pentru a supraviețui navigării. Dovada rămâne răspunsul original al browser-ului; autentificarea nu este repetată pentru a reconstrui un corp pierdut.

[Contractul CDP](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable) explică această conservare.
