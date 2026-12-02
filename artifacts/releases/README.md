# Release-uri de dovezi

Fiecare identificator deține fișiere originale și un release.json exact. Păstrăm cel mult ultimele două release-uri verificate; index.json declară selecția curentă și precedenta. Pachetele nereușite rămân în diagnosticul local și nu sunt promovate ca acceptanță.

| Pachet | Domeniu | Interpretare |
|---|---|---|
| [20261202-source-readability](20261202-source-readability/README.md) | Șase metode pe fiecare motor | Surse formatate; dovezi originale și Actions la 1100 px |
| [20261202-shop-owned](20261202-shop-owned/README.md) | Șase metode pe fiecare motor | Proprietar Shop; comparații complete și Actions la 1100 px |

Înaintea rotației verifică integritatea, selecția nominală și limitele dovezilor. [Politica de retenție](../../atf-rag/src/main/java/com/atf/rag/ReleasePolicy.java) planifică fără ștergere automată; [procesul RAG](../../docs/RAG.md) cere calificare înainte de curățare.
