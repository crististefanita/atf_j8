# Bune practici — documentație și teste

Scrie pentru decizia cititorului, apoi dovedește contractul la responsabilul său.
Acest ghid deține practicile de redactare; [guvernanța](../governance/Governance.md) mapează regulile
executabile, [testarea](../testing/README.md) deține selecția și [raportarea](../Reporting.md) deține dovezile.

## Un prim ecran util

| Cititorul întreabă | Păstrează vizibil | Pune detaliul aici |
|---|---|---|
| Ce face proiectul? | Scopul, rezultatul și limita business | README-ul responsabilului |
| Cum este compus? | Relația principală și responsabilitățile modulelor | Arhitectură |
| Ce produce dovezi credibile? | Așteptări, observații și responsabilul verdictului | Contractul de raportare |
| Ce instrumente folosește? | O trimitere clară către tehnologii | Tabel colapsat cu legături spre declarații |
| Cum verific o schimbare? | Dovada necesară și limitele sale | Strategia de testare; rețete colapsate |

Rădăcina începe cu Privire de ansamblu. Secțiunea colapsată a tehnologiilor explică execuția, raportarea și verificarea prin versiuni selectate, roluri scurte și legături spre declarații.

O dependență de test a producătorului nu este runner-ul selectat al consumatorului.

## Diagrame, tabele și flux de lectură

- Atribuie fiecărei diagrame o întrebare: compoziție, ciclu de viață sau responsabilitatea dovezilor.
- Folosește un flux orizontal cu actori și relații semnificative. Etichetele scurte
  descriu rolul; textul apropiat explică limita.
- Pune propria secțiune Legendă, colapsată, imediat sub diagramă, urmată de o
  secțiune Referințe separată, colapsată, cu legături reale spre sursă.
- Scrie 2–5 bullet-uri Markdown neindentate în fiecare legendă, cu o singură idee:
  relație, responsabilitate sau limită a dovezii. Păstrează fiecare element în 200
  de caractere sursă; indentează doar liniile de continuare.
- Înlocuiește paragrafele explicative cu acele bullet-uri. Comentariile, exemplele
  în blocuri de cod, secțiunile imbricate și bullet-urile decorative nu pot furniza explicația reală.
- Folosește tabele pentru fapte paralele și liste pentru deciziile de revizie. Mută
  explicațiile lungi din celulele înguste, în loc să forțezi lățimea paginii sau fonturile.
- Folosește Markdown semantic și blocuri cu limbaj declarat. Prezentarea paginii aparține
  renderer-ului; exemplele și comentariile nu pot furniza structura operativă a documentului.
- Păstrează comenzile și detaliile secundare colapsate implicit. Păstrează vizibile
  scopul, responsabilitatea și diagrama principală.

Aplică regulile diagramelor în fiecare fișier Markdown întreținut. Folosește 3–8 concepte, etichete de 2–16 caractere pe săgeți și profilul compact de mai jos.

Păstrează etichetele nodurilor în 24 de caractere, sau 18 în README-ul principal.

- Verifică textul randat în coloane late și compacte. Scurtează etichetele sau grupează etapele de execuție când textul devine prea mic.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Claim["Comportament cerut"] -->|aparține| Owner["Responsabil live"]
    Owner -->|selectează| Proof["Verificare delimitată"]
    Proof -->|susține| Review["Revizia dovezilor"]
    Review -->|confirmă| Guide["Contract actual"]
    Review -->|înregistrează| Gap["Lipsă activă"]
    Gap -->|trimite către| Owner
```

<details>
<summary><strong>Legendă — decizii de revizie</strong></summary>

- Săgețile arată succesiunea reviziei și bucla de corectare.
- Un rezultat acceptat actualizează contractul stabil al responsabilului. Un criteriu
  neîndeplinit rămâne feedback activ cu responsabil local și condiție verificabilă de închidere.
- Controalele statice stabilesc structura. Revizia umană a sursei și randării stabilește
  sensul și lizibilitatea observată în limita inspectată.

</details>

<details>
<summary><strong>Referințe — controale executabile de redactare</strong></summary>

[Prezentare și tehnologii](../../atf-governance/src/main/java/com/atf/governance/TechnologyRules.java);
[Contracte Markdown](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java);
[Controale negative](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java).

</details>

## Intenția și responsabilitatea testelor

| Practică | Întrebare de revizie | Responsabilul dovezii |
|---|---|---|
| O intenție business lizibilă | Explică metoda rezultatul fără ramificație pe motor? | Testul aplicației |
| Helpere neutre | Păstrează paginile selectorii și folosesc contractul UI comun? | Helperele aplicației și limitele de sursă |
| Oracol explicit | Este valoarea așteptată independentă de observația verificată? | Comparația consumatorului |
| Mecanică delimitată | Rămân tipurile SDK în furnizorul selectat? | Componentele furnizorului |
| Ciclu de viață fidel | Se disting inițializarea, abandonul, corpul și curățarea? | Componentele adaptorului JUnit |
| Dovezi auditabile | Poate un checkpoint explica împreună așteptat, observat și rezultat? | Adaptorul Reporting și HTML-ul original |

Păstrează testele adnotate în `src/test`; helperele reutilizabile de pagină rămân în `src/main` al responsabilului lor. Scrie codul, comentariile și diagnosticele în engleză.

Valorile localizate ale produsului rămân date de test. Așteptările delimitate observă condiția cerută; pauzele fixe și slăbirea așteptărilor nu repară un test instabil.

Separă declarațiile consecutive de metode și constructori printr-o linie fizică goală, inclusiv metodele de interfață fără corp. Păstrează documentația și anotările la metoda lor.

Liniile doar cu comentarii și liniile goale din comentarii nu înlocuiesc separatorul; regula folosește arborele sintactic, nu potrivirea textului care seamănă cu Java.

Alege cel mai mic nivel care poate observa defectul. Un control negativ trebuie să respingă defectul vizat prin regulă, sursă și indiciu de corectare, apoi să accepte reparația reală.

Porturile de înregistrare califică componentele, nu acceptanța aplicației.

## Revizia dovezilor și întreținerea ambelor ediții

- Compară sursa live, POM-urile selectate și documentația responsabilului înainte de a formula o afirmație.
- Inspectează artefactul Extent original, extinde Actions și Assert și corelează
  rândurile afișate cu checkpoint-ul declarat în sursă.
- Verifică în TAB MCP încadrarea textului, echilibrul tabelelor, contextul imaginilor și interacțiunea.
  Un marcaj DOM sau o pagină încadrată nu demonstrează că tabelul interior se încadrează.
- Păstrează HTML-ul original, rezultatele native și identitatea intrărilor. Intrările de execuție
  schimbate cer o rulare calificată; înlocuirea unui hash nu reprezintă o rulare nouă.
- Păstrează corespondente căile EN/RO, faptele tehnice, rețetele, legăturile și relațiile
  diagramelor. Tradu explicația și revizuiește sensul său.
- Elimină ToDo-urile încheiate. Păstrează regulile stabile la responsabil, HTML-ul original
  acceptat în artefacte și dovezile auxiliare de rulare în afara proiectului. Indexul
  de feedback îndrumă doar spre lucrările rămase.

[Controalele de sursă](../../atf-governance/README.md),
[auditul edițiilor](../../atf-governance/src/main/java/com/atf/governance/TranslationRules.java)
și [componentele de raportare](../../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java)
protejează limite diferite. Niciunul singur nu certifică întregul proiect.

## Transferul testelor și revizia fundamentată

- Transferă sensul checkpoint-urilor și oracolele independente înaintea sintaxei runner-ului.
- Păstrează același test și aceleași etape pe ambele motoare; izolează mecanica în furnizori.
- Separă pregătirea explicită a datelor de dovezile cererilor observate în browser.
- Nu repeta mutații pentru a obține un răspuns mai convenabil. Păstrează cauza și dovada nereușită.
- Citează sursa live prin cale, hash și linii; reevaluează după schimbarea datelor consultate.
- Verifică referințele externe în sursa primară comisă. Controlul local al linkurilor verifică țintele relative la proiect, nu disponibilitatea căilor externe.
- Evaluează calitatea RAG și ATF cu limite explicite. O notă nu înlocuiește dovada sau un ToDo activ.

[Contractul aplicației](../PracticeShop.md) și [procesul RAG](../RAG.md) definesc responsabilitățile concrete.

Pentru rapoarte, măsoară conținutul deschis în fereastra reală și păstrează inventarul sursă. Refuzul trebuie să indice regula exactă, fișierul, responsabilul și comanda de reverificare.

Un control negativ trebuie să respingă defectul vizat și să accepte corecția reală; un eșec fără legătură nu este dovadă.

[Harta documentației](../README.md) trimite fiecare ghid la responsabilul său. Controalele legendelor impun o structură de lectură delimitată; autorii verifică în continuare că fiecare bullet explică diagrama reală și sursa live.

## Intenția de business și granițele OOP

| Proprietar | Contract | Dovadă independentă |
|---|---|---|
| Scenariul JUnit | O propoziție nominală de business, independentă de motor | Selecția fixată de șase metode și identitatea nativă |
| ShopJourney și etapele | Compun responsabilitățile pentru cont, catalog și checkout | Pregătirea repetată și substituirea scenariului sunt respinse înaintea acțiunilor browserului |
| Paginile și UI-ul neutru | Întorc observații prin portul selectat | Controalele de componentă ale furnizorilor și UI-ului |
| Validarea domeniului | Decide valorile independente pentru sume, produse și facturi | Controale negative pentru comenzi și dovezi |
| Adaptorul de raportare | Păstrează acțiunile și comparațiile scrise în sursă | Reconcilierea HTML/audit originală și revizia reală în TAB MCP |

[Controalele de componentă ale fluxului](../../atf-shop/src/test/java/com/atf/shop/flow/ShopJourneyTest.java) verifică ciclul existent al obiectului fără browser. [Intenția comună de cumpărare](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) rămâne scurtă deoarece paginile, etapele și regulile domeniului dețin detaliile.

Păstrează fluxul mutabil al fiecărei invocări privat acelei invocări. Nu repara un eșec schimbând valorile așteptate, înlocuind scenariul pregătit sau repetând o mutație.

Mecanica raportului nu decide acceptarea de business.

## Documentează operațiile din UI

Păstrează câte un rând pentru fiecare operație publică din `UiActions` în [catalogul UI](../../atf-ui/README.md#ui-interactions). Notează scopul și păstrează mecanica specifică în README-ul adaptorului.

`DOC-UI-OPERATIONS` semnalează metodele lipsă, duplicate sau fără corespondent în cod.

## Păstrează proza ușor de parcurs

`DOC-READING` semnalează paragrafele care depășesc 224 de caractere după eliminarea destinațiilor din linkuri.

- Folosește un tabel pentru comparații și responsabilități.
- Scrie pașii într-o listă.
- Arată fluxul într-o diagramă orizontală cu legendă.

## Harta de la intrare

Harta principală din README răspunde unei singure întrebări. Folosește maximum șase concepte și cinci etape de la stânga la dreapta.

- Grupează observațiile în diagramă și detaliază sursele în legendă.
- După diagramă, închide legenda și referințele în secțiuni separate.
- Mută inventarul detaliat în pagina responsabilă și verifică randarea în lățimea folosită de cititori.
