# Citirea rapoartelor Extent

Deschide HTML-ul original din [release-ul selectat](../releases/README.md). Urmărește GIVEN, WHEN, THEN și RESULT; compară așteptat, observat și verdictul înaintea capturii de ecran.

| Întrebare | Dovadă | Limită |
|---|---|---|
| Ce s-a executat? | Clasa și metoda din XML-ul nominal | Raportul singur nu demonstrează selecția |
| De ce a trecut? | Comparații și captură în checkpoint | Un clic finalizat nu este aserțiune |
| UI și API corespund? | Schimburi pasive imbricate și valori independente | Doar scenariile UI+API au această dovadă |
| Este actual? | Sursa, intrările și hash-urile din manifest | Dovezile istorice nu devin acceptanță curentă |

[Baza istorică](../releases/20261201-catalog-baseline/README.md) păstrează verificarea de catalog și componenta originală. Nu acoperă cumpărările adăugate ulterior. Revizia la 1100 px rămâne delimitată de constatările active din [feedback](../../docs/feedback/README.md).

[Recepția verificării finale](current-review.json) leagă manifestul păstrat de verificările native ale guvernanței după asamblarea dovezilor. Rezultatele complete ale reactorului și rapoartele controlate ale componentelor rămân în release; această recepție nu le înlocuiește.
