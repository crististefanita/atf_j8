# Feedback activ

Doar lucrări rămase, ordonate P1, P2, P3. Responsabilul și criteriul verificabil
stabilesc când se elimină rândul. Contractele stabile aparțin
[guvernanței](../governance/Governance.md). Folosește [registrul schimbărilor de teste](../governance/ATF_Test_Changes_Baseline.md)
pentru modificările protejate.

Trimite verificările reutilizabile prin [contractul bibliotecii](../governance/ATF_Governance_Library.md). [Inventarul de transfer](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) consemnează înlocuirile calificate de producător.

| ID | Prioritate | Responsabil | ToDo și criteriu de închidere |
|---|---|---|---|
| F-078 | P2 | [Guvernanță](../governance/Governance.md) | Folosește [verificatorul raportului](../../atf-reporting/src/main/java/com/atf/reporting/ReportEvidenceReview.java) pentru fiecare caz Shop selectat. Respinge comparațiile lipsă chiar dacă titlul și rezultatul cazului trec |
| F-080 | P2 | [Guvernanță](../governance/Governance.md) | Arhivează refuzul și remedierea Surefire pentru [controalele active](Test_Change_Controls.md). Continuă revizia probelor istorice care pot fi acoperite de cazuri calificate ale producătorului |
| F-069 | P3 | [Adaptor de raportare](../../atf-reporting/README.md) | Corelează rapoartele Extent originale cu dovezile de execuție salvate. Verifică dacă raportul Selenium se închide în cel mult 60 de secunde. Trimite producătorului defectele de randare |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Indică fișierul cu UTF-8 invalid. Un test cu surse mixte trebuie să păstreze citările valide și să respingă sursele invalide selectate explicit |

<details>
<summary><strong>Dovezi de închidere pentru responsabilitatea și schimbarea testelor</strong></summary>

- **F-078.** Leagă auditul original al fiecărui caz de fișierul HTML păstrat înainte de a folosi comparațiile sale. Folosește aceeași dovadă pentru respingere și remediere.
- **F-080.** Păstrează verificările locale pentru binarul încărcat, limitele modulelor și SDK-urilor, matricea portului UI real, cele șase cazuri Shop selectate și dovezile lor pe ambele motoare. Folosește producătorul pentru verificările generice de parsare, clasificare și rapoarte native. Păstrează identitatea locală originală în inventarul de transfer când un caz calificat al producătorului o înlocuiește.
- Începe revizuirea cu [testul pentru istoricul fixat în Git](../../atf-governance/src/test/java/com/atf/governance/evidence/HistoricalEvidenceRulesTest.java) și [testul de inventar al catalogului](../../atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java). Corelează-le cu cazurile producătorului indicate în [contractul bibliotecii](../governance/ATF_Governance_Library.md).
- Stabilește nevoia consumatorului pentru adaptorul istoric sau retrage-l cu testul și referința din ghid. Păstrează verificarea catalogului real de livrare, inclusiv constatarea pentru rezultatul Selenium lipsă și indiciul de remediere.

</details>
