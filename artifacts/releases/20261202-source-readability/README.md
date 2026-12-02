# Calificarea separării declarațiilor Java

Aceleași șase metode JUnit au fost executate pe fiecare motor real după formatarea declarațiilor. Fiecare legătură deschide HTML-ul original; audit.json și native-results.xml din același director păstrează comparațiile și identitatea execuției.

| Scenariu | Playwright | Selenium |
|---|---|---|
| Identitatea catalogului | [HTML](playwright/CatalogUiIT/extent-report.html) | [HTML](selenium/CatalogUiIT/extent-report.html) |
| Vizitator · UI + API | [HTML](playwright/ShopPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopPurchaseUiIT/extent-report.html) |
| Vizitator · doar UI | [HTML](playwright/ShopUiOnlyPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopUiOnlyPurchaseUiIT/extent-report.html) |
| Vizitator · un checkpoint UI | [HTML](playwright/ShopSingleFlowUiIT/extent-report.html) | [HTML](selenium/ShopSingleFlowUiIT/extent-report.html) |
| Client nou · UI + API | [HTML](playwright/ShopNewAccountUiIT/extent-report.html) | [HTML](selenium/ShopNewAccountUiIT/extent-report.html) |
| Client existent · UI + API | [HTML](playwright/ShopAuthenticatedUiIT/extent-report.html) | [HTML](selenium/ShopAuthenticatedUiIT/extent-report.html) |

În Tests, deschide scenariul și nodurile THEN. Compară Expected, Actual și Result; deschide acțiunile, captura și schimburile API din același checkpoint.

Revizia TAB MCP la 1100 px acoperă toate acțiunile și comparațiile din cele 12 originale. Cele șase coloane Actions încap fără scroll orizontal; indentarea repetată rămâne o limită distinctă de lizibilitate.

<details>
<summary>Limitele calificării</summary>

- Ambele motoare folosesc un buget explicit de observație de 60 de secunde.
- Formatarea păstrează structura AST; schimbarea octeților sursei cere totuși o calificare nouă.
- După un timeout de pregătire și un 401, fixture-ul expirat a fost păstrat privat și înlocuit explicit o singură dată înaintea calificării.
- Demo-ul public poate reseta datele. Rezultatele descriu execuția păstrată.
- Indentarea și costurile de pornire/eliberare rămân lucrări active, separate de verdictul funcțional.

</details>

[Manifestul](release.json) și [revizia de randare](render-review.json) identifică execuția. [Catalogul de rapoarte](../../reports/README.md) conduce la verificarea curentă, auditul EN/RO și evaluarea citată.
