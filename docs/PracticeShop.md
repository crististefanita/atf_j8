# Contractul scenariilor Practice Shop

Cinci scenarii de cumpărare sunt transferate din [sursa de referință fixată](https://github.com/crististefanita/atf_j1/tree/472f077ff69ee2ae1fe8d457a24f8d1fce9b2441/atf-test-practice-shop). Este un transfer semantic în teste JUnit neutre, nu copierea runner-ului sau serviciilor sale.

Verificarea originală de catalog rămâne a șasea metodă.

| Scenariu de referință | Test local | Politica dovezilor |
|---|---|---|
| ShopPurchaseE2eTest | ShopPurchaseUiIT | Cumpărare ca vizitator, UI + API pasiv |
| ShopUiOnlyPurchaseE2eTest | ShopUiOnlyPurchaseUiIT | Cumpărare ca vizitator, dovezi UI per checkpoint |
| ShopUiOnlySingleFlowPurchaseE2eTest | ShopSingleFlowUiIT | Cumpărare ca vizitator, un checkpoint UI consolidat |
| ShopNewAccountPurchaseE2eTest | ShopNewAccountUiIT | Înregistrare UI și autentificare în SETUP, cumpărare UI + API |
| ShopAuthenticatedPurchaseE2eTest | ShopAuthenticatedUiIT | Autentificare cu un cont local existent în SETUP, cumpărare UI + API |

| Etapă | Acoperire comună |
|---|---|
| Catalog | Structură, filtre, grilă și selecția exactă a produsului |
| Achiziție | Cantitate, coș, identitate, adresă, plată și confirmarea facturii |
| Verificări UI | Controalele randate și câmpurile active însoțesc verificările de valori |

Prețul capturat înainte de checkout determină independent totalurile prin BigDecimal.

| Limită | Concordanță necesară | Control negativ |
|---|---|---|
| Căutare → produs | Numele configurat, apartenență la rezultate, rută și id API | Răspuns de căutare sau detaliu străin |
| Produs → coș | Id produs, cantitate, preț unitar, total de linie și general | Produs sau cantitate greșită în cerere |
| Plată → comandă | O verificare de plată reușită, o singură confirmare | Fără repetarea automată a mutațiilor |
| UI → factură API | Coș activ, ID de comandă textual și nevid, o factură corelată și total numeric exact | ID boolean sau numeric, factură ambiguă ori total neconcordant |

Se capturează doar traficul originii API configurate. Delimitările urmăresc începutul cererii, astfel încât un răspuns vechi întârziat nu satisface o operație nouă.

Câmpurile JSON private sunt redactate înainte de stocare. Parolele browser-ului, token-urile și antetele brute nu sunt exportate.

Demo-ul creează conturi și comenzi sintetice. Nu sunt incluse scenarii de administrare sau editare a facturilor.

Porturile de înregistrare și intrările pure sunt controale de componentă; niciun emulator al aplicației nu înlocuiește implementarea publică.

<details>
<summary><strong>Pregătirea unică a contului existent</strong></summary>

Comanda explicită creează un cont sintetic în demo când lipsește fișierul local ignorat. Nu afișează credentialele și nu repetă automat înregistrarea.

Păstrează fișierul local pentru rulările următoare; ordinea testelor nu trebuie să creeze dependențe între ele.

- Înaintea unei selecții complete, verifică stocul produsului configurat în demo-ul public.
- Folosește același produs pe ambele motoare și păstrează dovezile dacă fixture-ul este indisponibil.

```powershell
mvn -B -ntp -DskipTests install
mvn -B -ntp -f atf-shop/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.shop.service.ShopFixtureBootstrap'
```

Setează `ATF_SHOP_PRODUCT_NAME` la numele exact al unui produs în stoc înainte de calificare. Păstrează produsul și cantitatea pe ambele motoare și consemnează identitatea în dovada rulării.

Titlul produsului și eticheta ECO sunt citite separat. Numele rămâne o comparație exactă, iar ruta și identitatea din API se verifică în continuare.

Setările aplicației sunt [relative la proiect](../config/practice-shop.properties). Contul generat aparține fișierului config/practice-shop-account.local.properties și rămâne în afara controlului versiunilor.

Pentru o instanță ToolShop izolată, setează `ATF_SHOP_API_URL` la adresa HTTPS a API-ului înainte de a pregăti contul. Transmite adresa interfeței prin `-Dapp.base.url` la rularea Maven.

</details>

[Etapele și controalele](../atf-shop/README.md), [sursele comune de test](../atf-shop/src/test/java/com/atf/shop/ui) și [strategia de testare](testing/README.md) oferă rutele de implementare.

Demo-ul public își poate reseta datele și invalida contul local.

Rulează pregătirea explicită înainte de calificare. Verifică autentificarea și păstrează fișierul expirat în afara proiectului înainte să creezi un înlocuitor.

Testele nu recreează contul în tăcere și nu repetă mutațiile.

Dacă înregistrarea sau autentificarea nu ajunge în starea UI cerută, raportul păstrează răspunsul original al browser-ului și observația UI în contextul eșecului.

Cauza UI inițială rămâne principală; nicio autentificare repetată nu reconstruiește dovezile.

Cele două rulări folosesc Pliers la același preț și aceeași cantitate. După resetarea catalogului, fiecare fișă păstrează ID-ul observat în propria rulare. [Dovezi calificate pentru Shop](https://github.com/crististefanita/atf_j8/blob/8b0018e6fd7a3e272d93e34e28bc2a1950176c5f/manifest.json)
