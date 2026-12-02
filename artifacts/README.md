# Artefacte și responsabilitate

Artefactele păstrează dovezile originale, separate de surse și rețete. [Catalogul rapoartelor](reports/README.md) oferă ruta de citire; [release-urile](releases/README.md) păstrează cel mult ultimele două calificări identificate.

| Zonă | Conținut | Retenție |
|---|---|---|
| runs | Rezultate brute și diagnostic local | Ignorate de Git; păstrează erorile până la rezolvarea lor |
| releases | Extent original, XML nominal, audit și manifeste | Ultimele două release-uri verificate |
| reports | Revizie curentă, rezultate native și rapoarte originale de componentă | HTML-ul aplicației rămâne în releases |

Fiecare HTML se numește extent-report.html. Un rezultat pe un motor nu dovedește celălalt. Un raport de componentă nu certifică aplicația reală.

Califică noul pachet înainte să planifici curățarea. [RAG](../docs/RAG.md) verifică sursa, selecția și integritatea; revizia semantică și randarea în TAB MCP rămân obligații distincte.
