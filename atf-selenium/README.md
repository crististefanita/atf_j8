# Selenium

Furnizorul deține ChromeDriver și sesiunea browser-ului. Selenium Manager rezolvă driver-ul când nu este furnizat un executabil explicit.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Click și completare în Selenium
    accDescr: Selenium găsește prima potrivire CSS și îi verifică starea înainte de acțiune în Chrome.
    Action["Click sau scriere"] -->|localizează| Match["Prima potrivire CSS"]
    Match -->|verifică| Ready["Așteptare explicită"]
    Ready -->|execută în| Browser["Chrome"]
```

<details>
<summary><strong>Legendă — responsabilitate și dovezi</strong></summary>

- WebDriver folosește prima potrivire CSS. Așteptarea verifică vizibilitatea și starea activă. Completarea cere și un câmp editabil.
- Adaptorul deține driverul și profilul temporar.
- La eliberare, `webdriver-quit` măsoară eliberarea sesiunii și a serviciului. `profile-cleanup` măsoară ștergerea profilului.
- Limita acțiunii UI este separată de transportul driverului.
- După acțiune, scenariul așteaptă starea aplicației și face comparația.

</details>

<details>
<summary><strong>Referințe — sursă și limita verificării</strong></summary>

[Implementare](src/main/java/com/atf/selenium/SeleniumProvider.java) · [Testul furnizorului](src/test/java/com/atf/selenium/ProviderTest.java) · [Dovezi de componentă](../artifacts/README.md#browser-release-component)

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

Pe Windows, furnizorul transmite explicit către ChromeDriver calea profilului din spațiul privat al sesiunii. Furnizorul activează închiderea controlată a browserului printr-un canal local de depanare.

Închiderea controlată cere [ChromeDriver 136 sau ulterior](https://developer.chrome.com/docs/chromedriver/downloads).

Pe Windows, Chrome în mod headless primește direct prin CDP viewportul desktop configurat.

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/selenium/SeleniumProvider.java) | Deține pornirea WebDriver, așteptările explicite și eliberarea browser-ului |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/architecture/Architecture.md) | Compoziția modulelor și ciclul de viață |

<a id="verification"></a>

## Verificare

Pe Windows, [testul profilului blocat din main](https://github.com/crististefanita/atf_j8/blob/main/atf-selenium/src/test/java/com/atf/selenium/SeleniumProfileTest.java) verifică ștergerea profilului Selenium sub blocaj de partajare. Consultă [măsurătorile pe faze](../docs/testing/Performance.md#read-the-timing-record).

Pentru o selecție Selenium pe Windows, [limitele de calificare](../docs/testing/Performance.md#qualification-limits) disting durata publicării raportului de durata eliberării browserului. [Regula de admitere](../atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java) verifică motorul și timpii invocării din raportul original.

[Testul de eliberare](src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java) verifică ambele faze și păstrarea măsurătorilor la a doua închidere. Consultă [dovezile originale](../artifacts/README.md#browser-release-component).

<details>
<summary><strong>Rulează responsabilul cu dependențele necesare din reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-selenium -am test
```

Vezi [Testare](../docs/testing/README.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

### Captură pasivă

- **Sursă.** Jurnalul de performanță și comenzile CDP generice citesc sesiunea Chrome. Duratele din CDP urmează [contractul comun API](../atf-api/README.md).
- **Pornire.** Adaptorul golește jurnalul înainte de captură. Dacă citirea eșuează, dezactivează captura și păstrează cauza.
- **Corp.** [Bufferul limitat CDP](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable) supraviețuiește navigării. Păstrează răspunsul original și raportează corpurile indisponibile.
