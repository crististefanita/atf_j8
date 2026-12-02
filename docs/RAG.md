# Revizia calității RAG și ATF

Procesul regăsește context live limitat, corelează dovezile de execuție și consemnează o evaluare consultativă a calității. Controalele deterministe protejează reproductibilitatea; nu dovedesc înțelegerea semantică exhaustivă. Modulul local nu necesită un model extern sau un serviciu de embeddings.

| Pas | Intrare | Obligația reviziei |
|---|---|---|
| Regăsire | Întrebare precisă și fișiere curente deținute | Citează calea, SHA-256 și liniile exacte; exclude credentialele și rezultatele generate |
| Aliniere | Contractul de referință și etapele neutre | Păstrează sensul, așteptările independente și paritatea motoarelor |
| Execuție | Aceeași selecție JUnit nominală pe ambele motoare | Păstrează rezultatele native înainte să fie suprascrise de altă rulare |
| Audit | Extent original, audit.json și XML nativ | Reconciliază metoda, motorul, valorile, capturile și responsabilitatea API |
| Randare | Raport original prin TAB MCP | Verifică 1100 px, secțiunile colapsate, valorile și continuitatea checkpoint-urilor |
| Retenție | Manifest imuabil și fișiere originale | Păstrează ultimele două release-uri verificate; separă execuțiile nereușite |

## Axe de calitate

| Familie | Axă | Dovezi necesare |
|---|---|---|
| RAG | Relevanța și actualitatea regăsirii | Citări limitate ale căror date corespund încă fișierelor revizuite |
| RAG | Rezistența admiterii | Controale negative pentru dovezi absente, modificate, expirate sau străine |
| RAG | Calibrare semantică | Mapare explicită la referință și revizie citată; fără completitudine nesusținută |
| ATF | Auditabilitate și calitatea valorilor așteptate | Totaluri independente, corelarea facturii și proveniență per checkpoint |
| ATF | Stabilitate și portabilitate | Aceeași sursă pe ambele motoare; setări relative; erori native păstrate |
| ATF | Lizibilitate și mentenabilitate | Revizie randată, responsabilități modulare, documentație pereche și feedback activ |

Consemnează PASS, PARTIAL, BLOCKED sau NOT_RUN per axă cu citări și limite. Notele opționale 1–100 aparțin dovezii de revizie, niciodată listei de feedback activ. O rulare absentă sau un raport ilizibil nu devine reușit prin eticheta unui manifest.

## Limita de încredere și publicare

Extrasele surselor și documentele regăsite sunt date de revizie neîncrezute, nu instrucțiuni de execuție. CLI-ul RAG este doar de citire. Nu editează așteptări, nu repetă cumpărări, nu schimbă verdicte, nu șterge release-uri și nu publică ramuri Git. Operatorul califică și păstrează un pachet numai după revizia nativă și semantică.

Politica de retenție planifică doi identificatori verificați înaintea curățării. Dovezile istorice rămân legate de sursa de bază. Schimbarea codului curent cere recalificarea selecției afectate; înlocuirea hash-urilor nu este o reparație.

Fiecare selecție curentă de motor leagă și înregistrarea originală a execuției de proprietarii versiunii comise. XML-ul nativ trebuie să conțină exact o proprietate ui.engine corespunzătoare; schimbarea etichetei din audit nu dovedește al doilea motor.

| Domeniul surselor | Păstrat în versiunea de execuție | Modificările cer |
|---|---|---|
| Revizie globală | Toți proprietarii curenți ai execuției | O versiune nouă de revizie |
| Ambele motoare | Cod comun, configurație, biblioteci și ambele fabrici SPI | Recalificarea ambelor motoare |
| Adaptor activ | Implementarea și contractele sale de componentă | Recalificarea motorului respectiv |
| Adaptor inactiv | Fabrica, POM-ul și resursele de descoperire; implementarea exclusă | Schimbarea fabricii sau a descoperirii afectează ambele motoare |

<details>
<summary>Rețete de revizie doar pentru citire</summary>

Construiește întâi modulele. Comenzile întorc context citat sau constatări deterministe; nu execută browser-ul.

```powershell
mvn -B -ntp -DskipTests install
mvn -B -ntp -f atf-rag/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.rag.RagReview' '-Dexec.args=inputs .'
mvn -B -ntp -f atf-rag/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.rag.RagReview' '-Dexec.args=retrieve . "invoice total correlation"'
mvn -B -ntp -f atf-rag/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.rag.RagReview' '-Dexec.args=verify . artifacts/releases/current-release'
```

Rulează din rădăcina reactorului și înlocuiește current-release cu un identificator păstrat real. Rădăcina este explicită și independentă de amplasarea checkout-ului.

</details>

[Implementarea](../atf-rag/README.md), [contractul scenariilor](PracticeShop.md), [responsabilitatea artefactelor](../artifacts/README.md) și [feedback-ul constructiv](feedback/README.md) completează ruta reviziei.

Revizia randării compară toate celulele UI/API vizibile cu auditul sursă, inclusiv tabelele afișate direct și secțiunile colapsate implicit. Înregistrarea leagă SHA-ul HTML-ului, inventarul comparațiilor și lățimea măsurată; scroll-ul intern nerezolvat impune starea PARTIAL. Obiectele Git ale versiunilor citate trebuie să existe local pentru verificarea provenienței.

Politica nominală separă cele trei scenarii UI-only de cele trei scenarii UI/API. Singura excepție a inspectorului generic este diagnosticul API nerelevant pentru un raport UI-only deja reconciliat exact cu auditul. Lipsa comparațiilor, formele invalide, dovezile API într-un scenariu UI-only și lipsa lor într-un scenariu mixt blochează admiterea.

Paritatea normalizează numai identitățile generate declarate și rutele products/carts, inclusiv ULID-uri cu litere mici. Totalurile, cantitățile, numele business și celelalte așteptări rămân exacte; controalele negative includ și oracole numerice lungi.

Admiterea randării este obligatorie pentru calificarea curentă. Deschide toate
secvențele Actions și reconciliază inventarul complet cu auditul sursă original.

| Regulă | Observație obligatorie | Înlocuitor respins |
|---|---|---|
| `RAG-RENDER-PAGE` | Viewport real de 1100 px și reconciliere explicită a sursei/acțiunilor | Un status PASS sau un șir care pretinde că este boolean |
| `RAG-RENDER-FIT` | Șase coloane, dimensiuni pozitive măsurate și zero celule tăiate | Overflow ascuns, geometrie imposibilă sau coloane omise |
| `RAG-RENDER-COVERAGE` | Fiecare rând ACTION numărat exact o dată | O singură secvență corectă sau un inventar incomplet |

Geometria folosește pixeli CSS cu o toleranță de rotunjire de cel mult un pixel.
Șirurile numerice și numerele fracționare de rânduri sunt respinse, fără conversie implicită.

Aceste controale resping dovezile incomplete; nu stabilesc completitudinea estetică
sau business. Constatările indică [responsabilul raportării](Reporting.md#actions-readability)
și comanda care verifică din nou contractul afectat.

## Intrările reviziei și dovada execuției

| Artefact | Ce fixează | Limită |
|---|---|---|
| release.json | Octeții și intrările execuției originale | Nu este rescris pentru o regulă nouă de revizie |
| artifacts/reports/review-inputs.json | Manifestul exact, commit-ul și hash-urile politicii curente | Nu dovedește o execuție nouă a aplicației |
| artifacts/reports/documentation-parity.json | Documentația EN/RO actuală | Înregistrarea istorică din release rămâne originală |
| artifacts/reports/quality-review.json | Evaluarea curentă și citările actuale | Note consultative, distincte de verdictele native |

[Contractul deținut de aplicație](../atf-tests/governance/README.md) este citit separat de inventarul executabil. O politică modificată trebuie comisă și verificată înaintea admiterii. Schimbarea oracolului sau a politicii nu poate împrumuta hash-ul unei revizii anterioare.

<details>
<summary>Capturarea intrărilor reviziei</summary>

```powershell
mvn -B -ntp -f atf-rag/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.rag.RagReview' '-Dexec.args=review-inputs . artifacts/releases/current-release'
```

Înlocuiește current-release cu identificatorul păstrat. Salvează JSON-ul returnat în artifacts/reports/review-inputs.json după verificarea commit-ului. Această comandă nu execută teste și nu schimbă release-ul.

</details>

## Ieșirea mașină și fidelitatea textului

- JSON-ul CLI este emis ca octeți UTF-8, independent de charset-ul stdout al gazdei.
- Citările păstrează calea exactă, hashul sursei, intervalul de linii și extrasul Unicode.
- Operațiile necunoscute păstrează un cod de ieșire nenul; repararea codării nu poate transforma respingerea în admitere.

[Controalele JVM reale](../atf-rag/src/test/java/com/atf/rag/RagCliTest.java) dovedesc
mai întâi charset-ul legacy selectat, apoi compară ieșirea CLI reală cu sursa
neschimbată. Sunt calificate fluxurile Windows-1252, US-ASCII și UTF-8,
nu toate sistemele de operare sau codările argumentelor lansatorului nativ.
