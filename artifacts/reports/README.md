# Citirea rapoartelor Extent

Deschide HTML-ul original din [release-ul selectat](../releases/README.md). Urmărește GIVEN, WHEN, THEN și RESULT; compară așteptat, observat și verdictul înaintea capturii de ecran.

| Întrebare | Dovadă | Limită |
|---|---|---|
| Ce s-a executat? | Clasa și metoda din XML-ul nominal | Raportul singur nu demonstrează selecția |
| De ce a trecut? | Comparații și captură în checkpoint | Un clic finalizat nu este aserțiune |
| UI și API corespund? | Schimburi pasive imbricate și valori independente | Doar scenariile UI+API au această dovadă |
| Este actual? | Sursa, intrările și hash-urile din manifest | Dovezile istorice nu devin acceptanță curentă |

[Calificarea precedentă](../releases/20261201-practice-shop/README.md) își păstrează
revizia originală parțială a randării. Release-ul curent califică Actions la
1100 px prin biblioteca publicată. Indentarea repetată UI/API și lizibilitatea
țintelor deschise rămân elemente distincte în [feedback](../../docs/feedback/README.md).

[Recepția verificării finale](current-review.json) leagă manifestul păstrat de verificările native ale guvernanței după asamblarea dovezilor. Rezultatele complete ale reactorului și rapoartele controlate ale componentelor rămân în release; această recepție nu le înlocuiește.

Revizia curentă păstrează review-inputs.json, documentation-parity.json și quality-review.json în acest director. Rezultatele complete ale framework-ului sunt în verification/framework. Rapoartele aplicației și manifestul lor original rămân în release; o revizie nouă nu pretinde o execuție nouă.

Pachetul de citări indică ediția sursă. Ambele ramuri păstrează acel context original; explicațiile traduse se află în documentele Markdown pereche.
