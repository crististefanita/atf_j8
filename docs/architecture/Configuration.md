# Contractul configurării

[config/atf.properties](../../config/atf.properties) furnizează configurația imuabilă capturată când prima invocare deschide raportul selecției de motor.

Adaptorul recitește setările înaintea fiecărei invocări și respinge schimbările din aceeași selecție.

Proprietățile JVM suprascriu cheile susținute. Valorile greșite eșuează înaintea achiziției browser-ului; o proprietate ui necunoscută identifică greșeala de scriere.

| Cheie | Implicit | Admitere |
|---|---|---|
| ui.engine | playwright | playwright / selenium |
| ui.headless | true | true / false |
| ui.timeout.seconds | 20 | 1..300 secunde |
| ui.viewport.width | 1440 | 320..3840 pixeli CSS |
| ui.viewport.height | 900 | 200..2160 pixeli CSS |
| ui.browser.binary | nesetat | Fișier browser existent, opțional |
| ui.driver.binary | nesetat | Fișier driver Selenium, opțional |
| app.base.url | https://practicesoftwaretesting.com | HTTP(S), fără credențiale în URL |
| reports.directory | target/atf-reports | Rezultat relativ la proiect sau explicit absolut |

Cheile binare opționale lipsesc din fișierul implicit. Suprascrierile JVM `-Dui.browser.binary` și `-Dui.driver.binary` rămân disponibile pentru executabile pregătite explicit.

O cheie absentă și o valoare goală au același sens.

Căile relative se rezolvă din rădăcina capturată a proiectului. Rezultatul relativ nu poate ieși prin directoare părinte.

Proprietatea JVM opțională atf.project.root selectează explicit rădăcina când lansarea are loc din afara ierarhiei sale.

| Limită | Buget |
|---|---|
| Lansare Playwright | Timeout-ul UI capturat |
| Pornire serviciu Selenium și stabilirea conexiunii | Timeout-ul UI capturat |
| Observări UI normale | Timeout-ul UI capturat |
| Citire transport Selenium, inclusiv creare sesiune și quit | Bugetul SDK de citire; independent de timeout-ul acțiunilor |
| Pregătirea contului Shop prin HTTPS | 30 de secunde pentru fiecare POST, inclusiv citirea corpului răspunsului |
| Întregul callback de inițializare sau oprirea proceselor OS | Nu se pretinde un termen pentru întregul callback |

Fiecare validare capturează PNG-ul întregului viewport.
[Configurarea Reporting](../../config/atf.yaml) păstrează previzualizarea de 240 de caractere;
comparațiile complete ajung la bibliotecă înainte de prezentare.

## O singură limită de validare

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    File["Proprietăți"] -->|intră în| Check["Validare comună"]
    Caller["Apel direct"] -->|intră în| Check
    Check -->|permite| Browser["Alocare browser"]
```

<details>
<summary><strong>Legendă — admiterea configurației</strong></summary>

- Ambele intrări validează URL-urile, binarele și căile de ieșire.
- Căile relative pornesc din rădăcina proiectului capturată. Alocarea începe după validare.

</details>

<details>
<summary><strong>Referințe — sursa validării</strong></summary>

[Implementarea configurării](../../atf-core/src/main/java/com/atf/core/RunConfiguration.java).

</details>

Apelurile CDP de capturare și actualizare a URL-ului folosesc același ui.timeout.seconds pozitiv.

SDK-ul Playwright și browser-ul instalat prin CLI trebuie să aparțină aceleiași versiuni; [contractul CDP](https://playwright.dev/java/docs/api/class-cdpsession#cdp-session-send) documentează limita explicită.

<details>
<summary><strong>Suprascrierea motorului și executabilelor existente</strong></summary>

```powershell
mvn -B -ntp -Pui '-Dui.engine=selenium' '-Dui.browser.binary=<browser-file>' '-Dui.driver.binary=<driver-file>' verify
```

Păstrează căile specifice mașinii în suprascrieri locale, nu în valorile menținute.

Testele Playwright cer executabile de browser pregătite. Furnizorul oprește instalarea automată doar în procesul driver pe care îl deține; nu schimbă mediul shell-ului.

Pregătește Chromium prin comanda din [pregătirea furnizorului](../../atf-playwright/README.md#browser-preparation) sau transmite explicit un executabil existent.

```powershell
mvn -B -ntp -Pui '-Dui.engine=playwright' '-Dui.browser.binary=<browser-file>' verify
```

</details>

## Date ale aplicației

[practice-shop.properties](../../config/practice-shop.properties) separă datele aplicației de configurarea browser-ului. Lipsa sau necunoașterea unei chei respinge pregătirea înaintea navigării.

| Familie | Valori | Contract |
|---|---|---|
| shop.api.url | Originea API HTTPS | Fără credentiale, query, fragment sau cale de serviciu |
| shop.product.name / shop.quantity | Combination Pliers / 2 | Produs explicit și cantitate 1..99 |
| shop.payment.method | Cash on Delivery | Doar metoda demo selectată |
| shop.guest.* | Email și nume sintetice | Date de test configurate, fără identități reale |
| shop.billing.* | Țară, cod poștal, număr, stradă, oraș și stat | Completare după stabilizarea căutării asincrone |
| shop.account.file | config/practice-shop-account.local.properties | Relativ la proiect, ignorat de Git; fără dependență de ordinea testelor |

[Pregătirea explicită](../PracticeShop.md) creează contul existent o singură dată. Înregistrarea contului nou rămâne acțiune UI a scenariului său. Nicio cale de workspace nu aparține setărilor păstrate.

Demo-ul public își poate reseta datele și invalida contul local.

Rulează pregătirea explicită înainte de calificare. Verifică autentificarea și păstrează fișierul expirat în afara proiectului înainte să creezi un înlocuitor.

Testele nu recreează contul în tăcere și nu repetă mutațiile.
