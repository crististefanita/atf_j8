# UI

Contractul motorului și acțiunile auditate întorc observații. Comparațiile business dețin valorile așteptate/observate și păstrează respingerea originală.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Page["Obiect de pagină"] -->|apelează| Actions["UiActions"]
    Actions -->|delegă| Engine["Contract UI"]
    Engine -->|implementat de| Playwright["Playwright"]
    Engine -->|implementat de| Selenium["Selenium"]
    Actions -->|compară| Result["Așteptat și observat"]
```

<details>
<summary><strong>Legendă — responsabilitate și dovezi</strong></summary>

- Obiectul de pagină folosește operații comune și selectori CSS.
- Configurația selectează un singur adaptor pentru rulare. Săgețile spre motoare indică implementările disponibile.
- Ramura de comparație verifică valoarea observată față de așteptarea scenariului.

</details>

<details>
<summary><strong>Referințe — sursă și limita verificării</strong></summary>

[Implementare](src/main/java/com/atf/ui/UiActions.java); [Verificare](src/test/java/com/atf/ui/UiContractTest.java).

</details>

<a id="ui-interactions"></a>

## Interacțiuni UI

Folosește `UiActions` în obiectele de pagină. Alege motorul la pornire și păstrează aceleași acțiuni și așteptări în scenariu.

| Acțiune | UiActions | Când o folosești |
|---|---|---|
| Deschide pagina | `open` | Navighează la un URI. Verifică separat când pagina este pregătită pentru acțiune. |
| Apasă un control | `click` | Apasă prima potrivire CSS când permite interacțiunea. Alege un selector care identifică precis controlul. |
| Completează un câmp | `fill` | Înlocuiește valoarea într-un câmp vizibil, activ și editabil. |
| Alege o opțiune | `select` | Selectează o opțiune HTML nativă după eticheta vizibilă. |
| Citește textul vizibil | `readText` | Citește prima potrivire când devine vizibilă și elimină spațiile de la capete. |
| Inspectează starea DOM | `observe` | Citește prima potrivire și numărul total. Poți verifica vizibilitatea, starea activă, valoarea sau textul selectat. |
| Așteaptă starea dorită | `await` | Repetă citirea stării într-un singur termen până când condiția este îndeplinită. |
| Verifică textul exact | `expectText` | Compară textul observat cu valoarea așteptată. |
| Verifică prezența textului | `expectNonBlank` | Cere o valoare completată când textul concret poate varia. |
| Citește URL-ul curent | `currentUrl` | Obține adresa observată după navigare. |
| Verifică navigarea | `expectPathPrefix` | Compară calea URL curentă cu prefixul așteptat. |
| Verifică un rezultat de business | `checkpoint` | Evaluează comparațiile pregătite și, unde este cazul, rezultatele API capturate. |
| Pornește captura pasivă | `captureTraffic` | Observă schimburile browserului pentru originea configurată. |
| Marchează începutul acțiunii | `trafficMarker` | Ia un reper imediat înainte de acțiunea UI asociată cererii așteptate. |
| Citește schimburile capturate | `trafficSince` | Citește schimburile originale apărute după reper. |
| Inspectează lipsurile din captură | `trafficDiagnosticsSince` | Citește diagnosticul capturii pornind de la același reper. |

Disponibilitatea browserului, capturile de ecran și închiderea resurselor țin de ciclul de viață al rulării. Pentru trafic, consultă [contractul API](../atf-api/README.md).

<a id="ui-catalog-example"></a>

### Caută și verifică numele produsului

Primești `ui` pregătit, URI-ul catalogului, ID-ul produsului și numele așteptat din datele scenariului. Selectorul identifică produsul după ID. Comparația citește separat numele afișat.

```java
var resultCss = "a[data-test='product-" + productId + "'] [data-test='product-name']";
ui.open(catalogUri);
ui.fill("Enter product name", "input#search-query", expectedName);
ui.click("Submit product search", "button[data-test='search-submit']");
ui.await("Product result is ready", resultCss,
        () -> ui.observe(resultCss), state -> state.count() == 1 && state.visible());
ui.expectText("Check product name", resultCss, expectedName);
```

Așteptarea cere o singură potrivire vizibilă și repetă doar citirea. Exemplul verifică numele cardului vizibil. Dacă verifici filtrul, urmărește semnalul de actualizare al aplicației și verifică lista rezultată.

<a id="ui-select-example"></a>

### Alege o opțiune dintr-un control nativ

Pe formularul de înregistrare, `countryLabel` este eticheta vizibilă a țării. Alege opțiunea o dată și verifică textul selectat.

```java
var countryCss = "select#country";
ui.select("Select registration country", countryCss, countryLabel);
ui.await("Country option is selected", countryCss,
        () -> ui.observe(countryCss), state -> countryLabel.equals(state.selectedText()));
```

Verificarea de [guvernanță a exemplelor](../atf-governance/src/test/java/com/atf/governance/UiCatalogExamplesTest.java) compilează aceste fragmente cu sursele actuale ale modulului UI. Corectează apelurile aici când se schimbă API-ul.

Pentru diferențele de execuție, vezi [Playwright](../atf-playwright/README.md#ui-provider-behavior) și [Selenium](../atf-selenium/README.md#ui-provider-behavior).

## Termenul așteptării

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Wait["Readiness wait"] -->|shares| Deadline["One deadline"]
    Deadline -->|admits| Ready["Timely result"]
    Deadline -->|rejects| Failure["Failure evidence"]
    Failure -->|active read| Release["Deferred release"]
```

<details>
<summary><strong>Legendă — termen și eliberare</strong></summary>

- Același termen, calculat cu un ceas monoton, acoperă verificările, citirile și decizia de acceptare.
- Expirarea înregistrează un singur eșec. O observație întârziată nu poate valida așteptarea.
- Citirea activă păstrează sesiunea până la încheiere. Invocarea respinge operațiile noi în browser.

</details>

<details>
<summary><strong>Referințe — implementare și verificarea componentei</strong></summary>

[Implementarea așteptării](src/main/java/com/atf/ui/UiActions.java) · [Verificări de componentă](src/test/java/com/atf/ui/UiContractTest.java)

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/ui/UiActions.java) | Observă starea prin contractul comun al motorului și publică dovezi neutre |
| [Observare API din browser](src/main/java/com/atf/ui/api/BrowserApi.java) | Selectează schimburile capturate și păstrează cauza eșecului. [Probe de componentă](src/test/java/com/atf/ui/api/BrowserApiTest.java) |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/architecture/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary><strong>Rulează responsabilul cu dependențele necesare din reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-ui -am test
```

Vezi [Testare](../docs/testing/README.md) pentru selecția browser-ului, inițializare și dovezi.

</details>


Observarea DOM și capturarea pasivă a traficului sunt porturi neutre. Așteptările repetă doar citirea stării într-un buget limitat; nu repetă mutațiile. [API](../atf-api/README.md) deține jurnalul și redactarea.
