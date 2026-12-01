# Release-uri de dovezi

Fiecare identificator deține fișiere originale și un release.json exact. Păstrăm cel mult ultimele două release-uri verificate; index.json declară selecția curentă și precedenta. Pachetele nereușite rămân în diagnosticul local și nu sunt promovate ca acceptanță.

| Pachet | Domeniu | Interpretare |
|---|---|---|
| [20261201-practice-shop](20261201-practice-shop/README.md) | Șase metode pe fiecare motor | Dovezi native și UI/API; randare parțială la 1100 px |
| [20261201-catalog-baseline](20261201-catalog-baseline/README.md) | Catalog pe ambele motoare și componentă Reporting | Istoric, legat de sursa sa fixată |

Înaintea rotației verifică integritatea, selecția nominală și limitele dovezilor. [Politica de retenție](../../atf-rag/src/main/java/com/atf/rag/ReleasePolicy.java) planifică fără ștergere automată; [procesul RAG](../../docs/RAG.md) cere calificare înainte de curățare.
