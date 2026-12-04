# Feedback activ

Doar lucrări rămase, ordonate P1, P2, P3. Responsabilul și criteriul verificabil
stabilesc când se elimină rândul. Contractele stabile aparțin
[guvernanței](../governance/Governance.md).

Trimite verificările reutilizabile prin [contractul bibliotecii](../governance/ATF_Governance_Library.md). [Inventarul de transfer](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) consemnează înlocuirile calificate de producător.

| ID | Prioritate | Responsabil | ToDo și criteriu de închidere |
|---|---|---|---|
| F-079 | P1 | [Guvernanță](../governance/Governance.md) | Adoptă mecanismul comun de control al schimbărilor de teste, cu registru local. Verifică baza Git exactă, calea protejată și dovada nativă printr-o respingere reală și remedierea ei |
| F-078 | P2 | [Guvernanță](../governance/Governance.md) | Folosește [verificatorul raportului](../../atf-reporting/src/main/java/com/atf/reporting/ReportEvidenceReview.java) pentru fiecare caz Shop selectat. Respinge comparațiile lipsă chiar dacă titlul și rezultatul cazului trec |
| F-080 | P2 | [Guvernanță](../governance/Governance.md) | Revizuiește testele rămase după responsabilitate. Transferă un caz generic după ce un test calificat al producătorului demonstrează comportamentul și inventarul consemnează înlocuirea |
| F-069 | P3 | [Adaptor de raportare](../../atf-reporting/README.md) | Corelează rapoartele Extent originale cu dovezile de execuție salvate. Verifică dacă raportul Selenium se închide în cel mult 60 de secunde. Trimite producătorului defectele de randare |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Indică fișierul cu UTF-8 invalid. Un test cu surse mixte trebuie să păstreze citările valide și să respingă sursele invalide selectate explicit |

<details>
<summary><strong>Dovezi de închidere pentru responsabilitatea și schimbarea testelor</strong></summary>

- **F-079.** Urmează registrul de referință indicat în [contractul bibliotecii](../governance/ATF_Governance_Library.md) după ce producătorul livrează `GOV-010`. Acest proiect declară căile protejate Shop și de guvernanță, selecțiile native și un adaptor JUnit care apelează JAR-ul fixat.
- Păstrează fiecare control `ACTIVE` în feedbackul responsabilului. Mută același ID în registrul local `VERIFIED` după ce rularea Maven selectată leagă rezultatul de baza Git, căile exacte și starea surselor. Păstrează dovezile Surefire originale în afara copiei de lucru.
- Demonstrează că o cale protejată modificată este respinsă cu un indiciu concret dacă lipsește controlul, a expirat, are altă bază sau lipsește aprobarea ștergerii. Rulează din nou după remediere. Verifică registrul în ambele ediții.
- **F-078.** Leagă auditul original al fiecărui caz de fișierul HTML păstrat înainte de a folosi comparațiile sale. Folosește aceeași dovadă pentru respingere și remediere.
- **F-080.** Păstrează verificările locale pentru binarul încărcat, limitele modulelor și SDK-urilor, matricea portului UI real, cele șase cazuri Shop selectate și dovezile lor pe ambele motoare. Folosește producătorul pentru verificările generice de parsare, clasificare și rapoarte native. Păstrează identitatea locală originală în inventarul de transfer când un caz calificat al producătorului o înlocuiește.
- Începe revizuirea cu [testul pentru istoricul fixat în Git](../../atf-governance/src/test/java/com/atf/governance/evidence/HistoricalEvidenceRulesTest.java) și [testul de inventar al catalogului](../../atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java). Corelează-le cu cazurile producătorului indicate în [contractul bibliotecii](../governance/ATF_Governance_Library.md).
- Stabilește nevoia consumatorului pentru adaptorul istoric sau retrage-l cu testul și referința din ghid. Păstrează verificarea catalogului real de livrare, inclusiv constatarea pentru rezultatul Selenium lipsă și indiciul de remediere.

</details>
