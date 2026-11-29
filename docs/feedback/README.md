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

Renderer-ul comun păstrează previzualizarea de 240 de caractere a celulelor.
Înregistrările native TestNG identifică metoda; categoriile compacte identifică UI,
TestNG și motorul. Rapoartele locale selectate și dovezile de execuție aparțin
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
