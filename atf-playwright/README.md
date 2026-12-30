# Playwright

Furnizorul deține resursele Playwright, Chromium, context și pagină. Tipurile SDK rămân în spatele UiEngine.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Action["Click sau scriere"] -->|localizează| Match["Prima potrivire CSS"]
    Match -->|verifică| Ready["Pregătire prin SDK"]
    Ready -->|execută în| Browser["Chromium"]
```

<details>
<summary><strong>Legendă — responsabilitate și dovezi</strong></summary>

- Playwright folosește prima potrivire CSS. SDK-ul așteaptă condițiile cerute de click sau de completarea câmpului.
- Adaptorul pregătește și eliberează runtime-ul, browserul, contextul și pagina.
- După acțiune, scenariul așteaptă starea aplicației și face comparația.

</details>

<details>
<summary><strong>Referințe — sursă și limita verificării</strong></summary>

[Implementare](src/main/java/com/atf/playwright/PlaywrightProvider.java); [Verificare](src/test/java/com/atf/playwright/ProviderTest.java).

</details>

<a id="ui-provider-behavior"></a>

## Comportamentul adaptorului UI

Pornește din [catalogul comun](../atf-ui/README.md#ui-interactions). Urmărește [căutarea unui produs](../atf-ui/README.md#ui-catalog-example) pentru click și verificarea rezultatului sau [selecția nativă](../atf-ui/README.md#ui-select-example) pentru alegerea după etichetă.

| Operație | Comportament în browser |
|---|---|
| Navigare | Așteaptă `DOMContentLoaded`. Folosește o observație DOM ca să verifici când aplicația este pregătită. |
| Click și scriere | Playwright așteaptă ca prima potrivire CSS să permită acțiunea cerută. |
| Citire și selecție | Citirea textului așteaptă vizibilitatea. Selecția folosește eticheta opțiunii. O observație DOM poate indica lipsa primei potriviri. |

Când acțiunea a reușit, dar interfața încă se actualizează, așteaptă o observație de stare. Pentru identificare ambiguă, verifică numărul de potriviri și restrânge selectorul.

[Implementarea adaptorului](src/main/java/com/atf/playwright/PlaywrightEngine.java).

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/playwright/PlaywrightProvider.java) | Deține runtime-ul Playwright, browser-ul, contextul, pagina și curățarea lor |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/architecture/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary><strong>Rulează responsabilul cu dependențele necesare din reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-playwright -am test
```

Vezi [Testare](../docs/testing/README.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

### Captură pasivă

- **Sursă.** Evenimentele reale de cerere și finalizare alimentează jurnalul neutru. [Contractul API](../atf-api/README.md) separă captura de validarea aplicației.
- **Pornire.** Captura începe după pregătirea ambelor sesiuni CDP. La eșec, adaptorul detașează sesiunea paginii și permite o inițializare ulterioară.
- **Finalizare.** Citirea CDP la nivelul browserului distribuie evenimentele independent de JavaScriptul paginii. [Bufferul durabil Network](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable) oferă corpul după callbackul răspunsului.
- **Lacune.** Corpurile indisponibile rămân explicite. Păstrarea, redactarea și citirile respinse au controale de componentă.
- **Control.** Proba de componentă refuză evaluarea paginii și verifică eliberarea unică a sesiunii.

### Navigare și eliberare

| Situație | Comportamentul furnizorului |
|---|---|
| Citirea URL-ului în timpul navigării | Distribuie evenimentele în așteptare înainte de a citi ruta. Proba de componentă acoperă tranziția cu metadate SDK memorate. |
| Citirea DOM întreruptă de navigare | Întoarce o observație absentă. Reia citirea în bugetul existent al apelantului. |
| Browser închis sau altă eroare de evaluare | Păstrează cauza. [Controale de navigare](src/test/java/com/atf/playwright/NavigationTrafficTest.java) |

- JUnit consemnează `context-close`, `browser-close` și `playwright-stop` pentru resursele deținute. Un motor inițializat parțial își eliberează resursele disponibile o singură dată și măsoară fazele pe care le-a încercat.
- Folosește `DEBUG=pw:browser` pentru cererea de oprire, ieșirea procesului și curățarea directoarelor temporare în faza browserului.
- [Proba de închidere](src/test/java/com/atf/playwright/PlaywrightShutdownBrowserComponentIT.java) blochează oprirea normală și verifică ieșirea forțată și curățarea profilului. [Dovezi originale](../artifacts/README.md#browser-release-component)

<a id="browser-preparation"></a>

## Pregătirea browser-ului gestionat

SDK-ul și Chromium instalat trebuie să aparțină aceleiași versiuni selectate.
Păstrează runtime-ul Node ales de SDK; folosește un executabil explicit doar
conform [configurației](../docs/architecture/Configuration.md).

<details>
<summary><strong>Pregătire o singură dată — artefacte locale și Chromium</strong></summary>

Prima comandă pregătește dependențele fără să execute teste; nu este o calificare.
A doua instalează browser-ul deținut de SDK. Execută din rădăcina reactorului.

```powershell
mvn -B -ntp -pl atf-playwright -am '-DskipTests' install
mvn -B -ntp -f atf-playwright/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.microsoft.playwright.CLI' '-Dexec.args=install chromium'
```

Rulează apoi verificarea nivelului ales din [strategia de testare](../docs/testing/README.md).

</details>
