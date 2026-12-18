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


Evenimentele reale de cerere și finalizare completează jurnalul neutru. Corpul indisponibil rămâne declarat astfel; nu este refăcut printr-o cerere separată. [Contractul API](../atf-api/README.md) separă capturarea de validarea aplicației.

Distribuirea evenimentelor pasive folosește o citire CDP la nivelul browser-ului, independentă de contextul JavaScript distrus la navigare.

Captura devine activă după ce ambele sesiuni CDP sunt disponibile. La o eroare de pornire, adaptorul detașează sesiunea paginii și permite reluarea inițializării.

Controlul de componentă respinge evaluarea paginii și verifică eliberarea unică a sesiunii.

Adaptorul citește răspunsurile finalizate dintr-un buffer CDP durabil și limitat prin [contractul Network](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable). Evită așteptarea sincronă a corpului în callback-urile de răspuns.

Buffer-ele lipsă rămân lacune explicite de captură; nicio autentificare repetată nu reconstruiește schimbul original. Controalele de componentă acoperă păstrarea, redactarea și citirile respinse.

Citirea URL-ului distribuie mai întâi evenimentele de navigare aflate în coadă.

Metadata memorată de SDK nu poate ține artificial o așteptare pe ruta veche; o probă de componentă verifică această tranziție fără evaluarea contextului JavaScript al paginii.

O citire DOM invalidată de navigare întoarce o observație absentă o singură dată. Bugetul existent al apelantului permite o citire ulterioară; nicio acțiune nu este repetată.

Închiderea browser-ului și celelalte erori de evaluare se propagă nemodificate, conform [controalelor de navigare](src/test/java/com/atf/playwright/NavigationTrafficTest.java).

JUnit consemnează `context-close`, `browser-close` și `playwright-stop`. Cu `DEBUG=pw:browser` urmărești cererea de închidere, ieșirea procesului și curățarea directoarelor temporare în faza browserului.

[Proba de închidere](src/test/java/com/atf/playwright/PlaywrightShutdownBrowserComponentIT.java) blochează oprirea normală în driverul livrat și verifică ieșirea forțată și curățarea profilului. [Dovezi de componentă](../artifacts/README.md#browser-release-component)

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
