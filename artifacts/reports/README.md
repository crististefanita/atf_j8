# Citirea dovezilor Extent și de verificare

Începe cu întrebarea la care trebuie să răspunzi. Dovezile aplicației înregistrează
o execuție; verificarea framework-ului curent și recepțiile reviziei au responsabili separați.

| Întrebarea cititorului | Dovada originală | Limită |
|---|---|---|
| Ce a făcut aplicația? | [Release-uri păstrate](../releases/README.md) | Fiecare motor cere propriul XML nominal și Extent original |
| De ce a trecut un checkpoint? | Așteptat/observat, verdict și viewport în raportul său | Mecanica finalizată nu este o aserțiune business |
| Ce a trecut framework-ul reținut? | [Rezultate native ale framework-ului](verification/framework/results.json) | Sursa capturată și domeniul nativ; fără o execuție nouă a aplicației |
| Rezultatul RAG comun este curat? | [Calificarea modulului curat](verification/rag-packaging/results.json) | Componente native și inventarul observat al pachetului |
| Dovezile reținute au fost admise? | [Revizia reținută](verification/retained-admission.json) | Manifestul original și controalele native ale artefactelor |
| Sursa curentă a aplicației este admisă? | [Revizia curentă](current-review.json) | Modificările POM-ului rădăcină și ale catalogului rămân BLOCKED |
| Ce susține aprecierea calității? | [Evaluare citată](quality-review.json) și [context recuperat](retrieved-context.json) | Interpretare consultativă, cu ediția sursă și limite explicite |

## Citește raportul aplicației

- Urmărește GIVEN, WHEN, THEN și RESULT în ordine.
- Compară așteptarea, observația reală și verdictul înainte de interpretarea capturii de ecran.
- Scenariile UI+API corelează schimburi pasive; scenariile UI-only nu oferă o concluzie API.
- Reconciliază clasa, metoda și motorul cu XML-ul nominal.

[Calificarea precedentă](../releases/20261202-shop-owned/README.md) păstrează
revizia originală a randării. Calificarea curentă verifică Actions la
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

[Calificarea guvernanței comune](../../atf-governance/README.md) verifică biblioteca încărcată, domeniul local și identitățile native. Admiterea aplicației curente rămâne BLOCKED după modificarea POM-ului rădăcină și a catalogului; versiunea reținută pentru lizibilitate păstrează acceptarea originală.
