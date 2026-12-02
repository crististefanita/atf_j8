# Citirea dovezilor Extent și de verificare

Începe cu întrebarea la care trebuie să răspunzi. Dovezile aplicației înregistrează
o execuție; verificarea framework-ului curent și recepțiile reviziei au responsabili separați.

| Întrebarea cititorului | Dovada originală | Limită |
|---|---|---|
| Ce a făcut aplicația? | [Release-uri păstrate](../releases/README.md) | Fiecare motor cere propriul XML nominal și Extent original |
| De ce a trecut un checkpoint? | Așteptat/observat, verdict și viewport în raportul său | Mecanica finalizată nu este o aserțiune business |
| Framework-ul curent trece? | [Rezultate native ale framework-ului](verification/framework/results.json) | Componente și guvernanță; nu o execuție nouă a aplicației |
| Rezultatul RAG comun este curat? | [Calificarea modulului curat](verification/rag-packaging/results.json) | Componente native și inventarul observat al pachetului |
| Dovezile asamblate au fost admise? | [Revizia finală](current-review.json) | Manifest legat și controale native ale artefactelor |
| Ce susține aprecierea calității? | [Evaluare citată](quality-review.json) și [context recuperat](retrieved-context.json) | Interpretare consultativă, cu ediția sursă și limite explicite |

## Citește raportul aplicației

- Urmărește GIVEN, WHEN, THEN și RESULT în ordine.
- Compară așteptarea, observația reală și verdictul înainte de interpretarea capturii de ecran.
- Scenariile UI+API corelează schimburi pasive; scenariile UI-only nu oferă o concluzie API.
- Reconciliază clasa, metoda și motorul cu XML-ul nominal.

[Calificarea precedentă](../releases/20261201-practice-shop/README.md) păstrează
revizia originală parțială a randării. Calificarea curentă verifică Actions la
1100 px prin biblioteca publicată. Indentarea repetată și lizibilitatea țintelor
deschise rămân active în [feedback](../../docs/feedback/README.md).

## Separă revizia curentă de execuția capturată

| Locație | Rol | Regula păstrării |
|---|---|---|
| releases | HTML original, audituri, rezultate native și revizia de la capturare | Păstrează octeții și baza originală a sursei |
| reports/verification | Dovezi curente pentru framework, modul curat și admitere finală | Păstrează explicite domeniul nativ și ediția |
| review-inputs.json | Manifest, politică comisă și hashuri ale sursei | O revizie nouă nu poate reseta identitatea unei execuții vechi |
| documentation-parity.json | Documentele EN/RO întreținute în prezent | Reauditează textul schimbat înaintea publicării |

Pachetul recuperat indică ediția sursă. Ambele ramuri păstrează acel context original;
explicațiile traduse se află în Markdown-ul pereche. HTML-ul de componentă controlat
rămâne separat de rapoartele aplicației și nu califică comportamentul publicat.
