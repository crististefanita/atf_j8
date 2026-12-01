# Feedback de mentenanță

Acceptanța inițială este încheiată. Feedback-ul nou trebuie să identifice sursa
responsabilă, un defect reproductibil și o corecție observabilă. Separă constatările
despre biblioteca producătorului de comportamentul integrării ATF.

| ID | Lucrare acceptată | Stare | Limita dovezii |
|---|---|---|---|
| F-001 | Adoptarea exactă a Reporting publicat | ÎNCHIS | Hash-uri JAR/POM publicate și originea JAR-ului încărcat; fără copierea renderer-ului |
| F-002 | Un scenariu business TestNG configurabil | ÎNCHIS | Aceeași clasă/metodă de catalog trecută în Chrome real prin ambii furnizori |
| F-003 | Comparații auditabile și rezultate corecte | ÎNCHIS | Patru comparații per rulare UI, PNG-uri cu întregul viewport, faze extensibile și controale negative native ale ciclului de viață |
| F-004 | Module cu responsabilitate și utilizare portabilă | ÎNCHIS | Verificări de componentă/guvernanță, rădăcini de calificare cu spații/Unicode, valori implicite relative și ghiduri proprii |

Înregistrările inițiale închise descriu acceptanța istorică TestNG.
Runner-ul curent este JUnit Jupiter; dovezile migrării apar mai jos.

Renderer-ul comun păstrează previzualizarea de 240 de caractere a celulelor.
Înregistrările native istorice TestNG identifică metoda; categoriile compacte identifică UI,
JUnit și motorul. Rapoartele locale selectate și dovezile de execuție aparțin
[rapoartelor](../../artifacts/reports/README.md).
Testele istorice ale producătorului sunt proveniență, nu o execuție ATF nouă.

## Revizia curentă

| ID | Constatare și corecție | Stare | Acceptanță |
|---|---|---|---|
| F-005 | Pachete, servicii și coordonate Maven generice | ÎNCHIS | Scanare namespace, descoperire reală a furnizorilor și surse comune identice |
| F-006 | Acțiuni încheiate lipsă din dovezile checkpoint-ului | ÎNCHIS | Control original eșuat, rânduri Actions proprii și fără aserțiuni business duplicate |
| F-007 | Guvernanța documentelor și dependențelor cere refuzuri utile | ÎNCHIS | Controale negative, linkuri relative curente și audit efectiv EN/RO |

## Îmbunătățirea calității

| ID | Constatare și corecție | Stare | Acceptanță |
|---|---|---|---|
| F-008 | Rolurile și selecțiile tehnice cer un rezumat public legat de sursă | ÎNCHIS | Tabelul README urmează ambele POM-uri; mutațiile resping deriva |
| F-009 | Legendele globale și markup-ul literal pot ascunde defecte | ÎNCHIS | Fiecare diagramă are legendă și noduri utile; exemplele nu ocolesc regulile comenzilor |
| F-010 | Construcția directă ocolește validarea URL-urilor și căilor | ÎNCHIS | Control negativ original, validare comună în constructor și căi relative la proiect |
| F-011 | Paralelismul XML de pe test ocolește validarea secvențială | ÎNCHIS | Control negativ original; setările suitei și testului sunt respinse înaintea resurselor |

## Increment de auditabilitate Extent

| ID | Constatare și corecție | Stare | Acceptanță |
|---|---|---|---|
| F-012 | Raportul generat folosea un nume generic, iar numele configurat nu era explicit | ÎNCHIS | `ReportRun`, `atf.yaml` și ghidul artefactelor folosesc `extent-report.html`; testul de componentă refuză un `index.html` generic |
| F-013 | Dovada de componentă a fluxului trecut nu verifica lanțul complet de audit în HTML-ul generat | ÎNCHIS | Testul existent verifică `GIVEN/WHEN/THEN`, valorile așteptat/observat, `UI validation`, verdictul final și numărul acțiunilor |
| F-014 | Contractul de audit al publicației Reporting era implicit în documentația consumatorului | ÎNCHIS | Documentele Architecture și Reporting definesc lanțul `GIVEN → WHEN → THEN → RESULT`, păstrând JAR/POM-ul publicat exact |
| F-015 | O schimbare viitoare putea elimina numele explicit al raportului sau markerii de audit, deși testele de componentă încă se compilau | ÎNCHIS | Guvernanța verifică acum `atf.yaml`, `ReportRun` și aserțiunile componentei existente, cu hint-uri de reparare legate de sursă |
| F-016 | Contractul de audit era verificat în output-ul generat, dar nu era păstrat ca artefact de revizuire în repository | ÎNCHIS | Un singur snapshot doar de componentă `accepted/reporting-component/extent-report.html` este legat de nota sa EN/RO; nu reprezintă acceptanța aplicației |
| F-017 | Scanarea identității generice trata HTML-ul generat încorporat ca text de sursă reutilizabil | ÎNCHIS | HTML-ul generat este exclus din scanarea identităților sursă și este acoperit de un control dedicat al conținutului artefactului, cu hint-uri pentru markerii de audit |

## Increment de eleganță și aliniere live

| ID | Constatare și corecție | Stare | Acceptanță |
|---|---|---|---|
| F-018 | Ramura live rămânea în urma copiei revizuite și păstra nume generice de raport | ÎNCHIS | Live main/main_RO conțin migrarea Jupiter, artefactele calificate și dovezile cu octeți sursă/HTML/XML verificați |
| F-019 | README-ul principal începea cu detalii de implementare în locul unei orientări concise business/runtime/raportare | ÎNCHIS | `Privire de ansamblu` numește cele trei limite ale dovezii înaintea rețetelor tehnice |
| F-020 | Contractul raportului nu avea o hartă compactă eveniment-sursă → dovadă-HTML → responsabil → limită | ÎNCHIS | `docs/Reporting.md` conține contractul în patru rânduri și indică aceiași markeri verificați de testele de componentă |
| F-021 | Contractul numelui era duplicat ca literal Java neexplicat și valoare YAML | ÎNCHIS | `ReportRun.REPORT_FILE_NAME` este constanta Java; `atf.yaml` consemnează contractul extern, iar guvernanța le verifică pe ambele |
| F-022 | Arhitectura arăta ciclul de viață, dar nu și vederea separată a responsabilității modulelor | ÎNCHIS | `docs/Architecture.md` are diagrame distincte pentru ownership și runtime, fiecare cu legendă și limită a dovezii |
| F-023 | HTML-ul de componentă păstrat era util, dar limita lui putea fi confundată cu acceptanța aplicației | ÎNCHIS | README-ul artefactului, documentația Reporting și testul de guvernanță afirmă limita component-only și indică sursa autoritară |
| F-024 | Documentația putea reveni la nume de raport generic fără un refuz focalizat | ÎNCHIS | Guvernanța respinge `index.html` în documentația activă și cere numele explicit plus tabelul contractului |

## Migrarea JUnit

| ID | Constatare și corecție | Stare | Acceptanță |
|---|---|---|---|
| F-025 | Schimbarea adnotărilor ar fi lăsat lifecycle-ul și rezultatele native dependente de runner-ul retras | ÎNCHIS | Înlocuiește modulul cu atf-junit; probele native verifică setup/body/cleanup, cauza originală, abandonul și admiterea secvențială |
| F-026 | Aserțiunile runner-ului anterior folosesc ordinea observat/așteptat | ÎNCHIS | Convertește verificările la ordinea Jupiter așteptat/observat; păstrează metoda aplicației și comparațiile sale |
| F-027 | Importurile SDK din runtime, wildcard-urile și motoarele vechi puteau reveni după migrare | ÎNCHIS | Regulile AST și scope-urile Maven resping declarațiile reale și acceptă exemplele reparate cu indicații specifice sursei |
| F-028 | Afirmațiile diagramelor și documentelor trebuie să urmeze codul live | ÎNCHIS | Adaptează legendele/referințele din ATF_AI/main_mcp; actualizează rutele EN/RO și tehnologiile selectate |
| F-029 | Live selecta deja Reporting 1.0.0-j27, dar copia revizuită încă fixa 1.0.0-j26 | ÎNCHIS | Păstrează JAR/POM/proveniența exacte din live; califică integrarea cu 1.0.0-j27 și regenerează dovezile păstrate |

Verificare la 2026-12-01: 46 de teste de componentă/guvernanță și un scenariu
existent al aplicației au trecut în fiecare rulare selectată (47 de teste,
fără eșecuri, erori sau omiteri). Auditul documentelor pereche a trecut.
Pachetele ambelor motoare leagă aceeași metodă de XML-ul și HTML-ul originale.

Încercarea inițială de descărcare SDK a fost întreruptă și nu este dovadă
acceptată. Rularea Playwright calificată a reutilizat Chromium pregătit; Selenium
a folosit o pereche Chrome/driver existentă și compatibilă. Duratele native de
257.169 s și 80.232 s includ inițializarea și nu sunt ținte de performanță.

## Revizie inginerească — 2026-12-01

Revizia de mai jos descrie incrementul anterior; noua revizie a stabilității
urmează cu timpi observați separat și limite de randare.

| Axă | Notă / 100 | Baza revizuită |
|---|---|---|
| Migrare JUnit | 97 | Controale native pentru eșec/abandon/dezactivare/repetare și metoda existentă pe ambele motoare |
| Auditabilitatea raportării | 97 | Patru comparații per motor; HTML/XML originale și hash-uri legate de sursă |
| Guvernanța codului | 96 | Importuri/runner verificate AST, scope-uri și exemple negative reparate |
| Documentație | 96 | 21 de documente pereche, tehnologii legate de sursă, legende/referințe locale |
| Portabilitate | 96 | Valori relative, octeți publicați exacți și suprascrieri locale pentru executabile |
| Stabilitate operațională | 92 | Ambele rulări au trecut; duratele cu inițializare rămân mari și nu califică performanța |

Notele sunt aprecieri inginerești bazate pe dovezile revizuite. Verificările
structurale trecute nu certifică lizibilitatea fiecărei diagrame randate sau întregul comportament business.

## Revizia pornirii, lifecycle-ului și auditului

| ID | Constatare și corecție | Stare | Acceptanță |
|---|---|---|---|
| F-030 | Durata nativă ascundea costurile setup/body/teardown; fork-urile implicite puteau avea fiecare heap maxim de 2.24 GiB | ÎNCHIS | Păstrează timpii fazelor; limitează fiecare fork la 512 MiB și un singur proces, cu verificare nativă și controale negative |
| F-031 | Achiziția browser-ului putea instala browsere SDK și ignora bugetul acțiunilor la lansare/transport | ÎNCHIS | Cere browsere Playwright pregătite; limitează lansarea, serviciul driver și conectarea; păstrează bugetul SDK de citire pentru crearea/închiderea sesiunii |
| F-032 | Abandonul inițializării putea deveni SKIP nativ, deși raportul arăta inițializare eșuată | ÎNCHIS | Launcher-ul respinge inițializarea abandonată și păstrează cauza; presupunerile consumatorului după inițializare rămân abandonuri |
| F-033 | Numele helper-ului de produs sugera o singură verificare, dar valida și ruta și acțiunea disponibilă | ÎNCHIS | Numește clar contractul detaliilor; păstrează metoda, cele patru comparații, neutralitatea și testul concis |
| F-034 | Teardown-ul reușit avea timp măsurat, dar nu și observația explicită a eliberării browser-ului | ÎNCHIS | Publică eliberarea doar după închiderea efectivă; păstrează erorile originale și diagnosticările de raportare distincte |
| F-035 | La 1100 px tabelul intern Actions are scroll orizontal în renderer-ul selectat | DESCHIS — PRODUCĂTOR | Reprodus prin Debug UI doar în citire, în TAB MCP; păstrează dovezile complete și repară tabelul la responsabilul renderer-ului publicat |

Baza observată în raportul Playwright acceptat: SETUP 107.511 s,
TEST BODY 13.464 s și TEARDOWN 116.329 s. Captura/publicarea corpului erau
raportate separat ca 5.711 s/6.925 s. Valorile stabilesc unde s-a consumat timpul;
nu demonstrează că doar dimensionarea heap-ului a cauzat întârzierea.

La 1100 px pagina încape, dar tabelul acțiunilor are 456 px într-o secțiune mai
îngustă și afișează scrollbar. Consola nu avea erori. Nu acceptăm o copie CSS,
ascunderea comparațiilor sau scurtarea valorilor ca reparație. Revizia afișării
este independentă de acceptanța funcțională trecută.

## Dovezile incrementului anterior

Verificarea acoperă 51 de teste distincte de componentă/guvernanță și metoda
existentă a aplicației per motor. Cele 22 de verificări de guvernanță rulează în
ambele ediții; auditul pereche păstrează aceleași 21 de căi Markdown menținute.

| Motor | Durată nativă anterioară | Durată nativă nouă | SETUP / BODY / TEARDOWN noi |
|---|---|---|---|
| Playwright | 257.169 s | 59.975 s | 36.909 / 3.244 / 20.922 s |
| Selenium | 80.232 s | 58.119 s | 12.498 / 9.022 / 31.189 s |

Fiecare motor a executat aceeași metodă existentă cu patru comparații trecute,
fără omiteri. Duratele native și cele de fază au limite de măsurare diferite;
o rulare observată nu demonstrează performanță repetabilă sau o cauză unică.
Închiderea Selenium rămâne aproximativ 31 s și trebuie păstrată vizibilă.

O rulare intermediară Selenium a eșuat la quit când bugetul de acțiune de 20 s
a fost aplicat și citirii transportului. Corecția păstrează bugetul SDK de citire,
separat de observarea UI. Proba de componentă împiedică reapariția acestei
cuplări; eșecul nu a fost transformat în PASS, omitere sau retry automat.

Pachetele acceptate păstrează HTML/XML originale și hash-urile surselor runtime.
Revizia vizuală folosește exclusiv TAB MCP și inspectorul separat doar în citire.
La 1100 px, tabelul de 456 px depășește containerul de aproximativ 440 px.
F-035 rămâne deschis; verdictul funcțional nu califică întregul renderer.

| Axă | Notă / 100 | Baza și limita |
|---|---|---|
| Lifecycle JUnit | 98 | Cauza nativă, abandonul inițializării și eliberarea sunt verificate prin launcher |
| Auditabilitatea raportării | 98 | Oracol independent, patru comparații, eliberare reală și surse runtime legate de dovezi |
| Guvernanța codului | 97 | Controale negative pentru memorie, runner, responsabilități și dovezi învechite |
| Documentație EN/RO | 96 | 21 de căi pereche, limite explicite și contractul de afișare de referință |
| Portabilitate | 96 | Valori relative, browsere pregătite și inspector extern fără dependență runtime |
| Stabilitate operațională | 94 | Ambele motoare trec; o singură observație mai rapidă și închidere Selenium încă de circa 31 s |
| Lizibilitate Extent la 1100 px | 88 | Ierarhie și comparații clare; scroll intern Actions încă prezent |

Notele descriu domeniul revizuit, nu certifică întreaga aplicație sau biblioteca
partajată. Creșterea următoare de lizibilitate depinde de remedierea F-035 la
producător și de o nouă inspecție vizuală a artefactului original.

## Revizie curentă — guvernanță fără extinderea scenariilor

| ID | Constatare | Stare | Acceptanță |
|---|---|---|---|
| F-036 | Referințele complete pot ocoli regulile runner-ului; erorile de parsare Java nu au diagnostic propriu | ÎNCHIS | Respinge cazul exact cu regulă, sursă, linie și indicație; acceptă codul reparat și exemplele literale |
| F-037 | Comentariile HTML pot imita structură; rețetele Maven alternative și tabelele nealiniate nu sunt controlate suficient | ÎNCHIS | Verifică structura vizibilă, comenzile și tabelele; probe negative plus reparații fără schimbarea politicii |
| F-038 | Dimensiunea codului nu are un prag executabil pentru responsabilități mici | ÎNCHIS | Adaptează bugetele main_mcp prin AST: maximum 100 de linii per metodă și 320 per clasă; fără excepții pentru incrementul curent |

Domeniul este guvernanța și explicația codului existent. Păstrăm neschimbate
scenariul aplicației, furnizorii și biblioteca de raportare. F-035 rămâne separat,
deschis la producător; controalele de structură nu îl declară remediat.

Verificarea curentă acoperă 62 de teste locale de componentă/guvernanță,
dintre care 33 de guvernanță, și auditul celor 21 de documente pereche.
Nu adăugăm și nu rerulăm scenarii E2E în acest increment: sursele runtime și
cele ale aplicației sunt identice cu cele legate de rapoartele acceptate.

Cele opt README-uri de module au acum legende specifice și referințe locale
la implementare și verificări. F-037 corectează și descrierea src/test din
modulul aplicației: conține scenariul existent, nu probe private de componentă.
Parserul documentației este unic; verificarea live nu mai dublează o euristică
mai slabă pentru aceleași secțiuni colapsate.

Probele resping runner-e complete nepermise, parsare incompletă, metode de 101
linii, clase prea mari, structură ascunsă în comentarii, rețete necolapsate,
tabele nealiniate și relații false din diagrame. Reparațiile trec păstrând
exemplele literale și barele din cod. Bugetele AST măsoară linii fizice,
nu complexitate sau adevăr business.

| Axă | Anterior /100 | Curent /100 | Motivul reviziei |
|---|---|---|---|
| Guvernanța codului | 97 | 98 | Parsare sigură, responsabilități JUnit fără ocolire prin nume complet și praguri AST cu probe de limită |
| Documentație EN/RO | 96 | 97 | Legende specifice modulelor, referințe locale și o singură regulă pentru structura vizibilă |
| Auditabilitate | 98 | 98 | Dovezile originale rămân legate de surse; nu pretindem acoperire business nouă |
| Portabilitate | 96 | 96 | Nicio schimbare runtime; căile și versiunile selectate rămân aceleași |
| Stabilitate operațională | 94 | 94 | Controalele locale trec; nu există observații E2E sau benchmark-uri noi |
| Extent la 1100 px | 88 | 88 | F-035 rămâne deschis la producător; acest increment nu modifică renderer-ul |

Creșterile reflectă controale verificate, nu simplul număr de teste. Lățimea
vizuală a tabelelor, sensul traducerilor și corectitudinea diagramelor față de
arhitectură necesită în continuare revizie umană. Vezi
[politica implementată](../Governance.md) pentru praguri și limite.

Numărul testelor provine din execuția selectată curentă și dovezile claselor
numite. Un XML TestSuite istoric, ignorat, conține încă 18 teste mai vechi;
adunarea tuturor XML-urilor de pe disc ar indica fals 80. Nu este dovadă curentă
și nu este publicat ca parte a acestei verificări.
