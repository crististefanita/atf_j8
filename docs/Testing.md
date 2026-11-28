# Strategia de testare

Folosește nivelul minim care observă contractul. Porturile de componentă izolează
ciclul de viață și eșecurile; nu dovedesc o aplicație instalată. Exemplul public
de catalog furnizează acceptanță independentă în browser real.

| Selecție | Observă | Necesită |
|---|---|---|
| verify implicit | Configurare, admiterea furnizorilor, maparea raportării, TestNG nativ și guvernanță | JDK 21, Maven și biblioteca fixată |
| Profil ui | Aceeași metodă de catalog prin furnizorul configurat | Browser, rețea și selectori compatibili ai aplicației |
| Auditul artefactului | Inventar publicat, rezultate, resurse încorporate și controale randate | HTML-ul exact generat și un browser |

## Două motoare, un test

[CatalogUiIT](../atf-tests/src/test/java/atf/j8/tests/ui/CatalogUiIT.java) nu conține
ramuri după motor. Observă primul produs, îl deschide și verifică ruta, numele și
acțiunea de detaliu. Alegerea motorului schimbă implementarea, nu așteptarea.

<details>
<summary>Pregătire și comenzi de execuție</summary>

Pregătește artefactele locale; comanda nu reprezintă execuție de teste:

```powershell
mvn -B -ntp -DskipTests install
```

Pentru browser-ul Playwright gestionat de SDK, instalează Chromium desktop:

```powershell
mvn -B -ntp -f atf-playwright/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.microsoft.playwright.CLI '-Dexec.args=install chromium'
```

Păstrează runtime-ul Node ales de SDK. Selenium Manager rezolvă driver-ul Chrome
obișnuit; alternativ, furnizează executabile compatibile prin proprietăți JVM.

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

</details>

## Rezultat și dovezi

Controalele negative așteptate pot emite diagnosticări FAIL, în timp ce contractul
componentei trece. XML-ul Surefire nativ și codul procesului descriu rezultatul
selecției; copierea unui raport nu reprezintă altă execuție.

Păstrează separat rulările browser-elor, identitatea sursei și aceeași clasă/metodă
în ambele rezultate native. Inspectează Extent după închiderea suitei și verifică
comparațiile, cauzele, capturile și controalele de dezvăluire. O aplicație publică
indisponibilă este consemnată ca eșec de acceptanță, fără înlocuire prin emulator.

Celulele așteptat/observat folosesc previzualizarea comună de 240 de caractere. Comparația neutră păstrează valoarea primită; o celulă HTML trunchiată nu dovedește singură conținutul complet. XML-ul nativ păstrează identitatea clasei/metodei, iar categoriile compacte ale raportului identifică TestNG, UI și motorul selectat.
