# Calificarea scenariilor deținute de Shop

Aceleași șase metode JUnit au fost executate din atf-shop pe fiecare motor real. Fiecare legătură deschide HTML-ul original; audit.json și native-results.xml din același director păstrează comparațiile și identitatea execuției.

| Scenariu | Playwright | Selenium |
|---|---|---|
| Identitatea catalogului | [HTML](playwright/CatalogUiIT/extent-report.html) | [HTML](selenium/CatalogUiIT/extent-report.html) |
| Vizitator · UI + API | [HTML](playwright/ShopPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopPurchaseUiIT/extent-report.html) |
| Vizitator · doar UI | [HTML](playwright/ShopUiOnlyPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopUiOnlyPurchaseUiIT/extent-report.html) |
| Vizitator · un checkpoint UI | [HTML](playwright/ShopSingleFlowUiIT/extent-report.html) | [HTML](selenium/ShopSingleFlowUiIT/extent-report.html) |
| Client nou · UI + API | [HTML](playwright/ShopNewAccountUiIT/extent-report.html) | [HTML](selenium/ShopNewAccountUiIT/extent-report.html) |
| Client existent · UI + API | [HTML](playwright/ShopAuthenticatedUiIT/extent-report.html) | [HTML](selenium/ShopAuthenticatedUiIT/extent-report.html) |

În Tests, deschide scenariul și nodurile THEN. Compară Expected, Actual și Result; deschide acțiunile, captura și schimburile API din același checkpoint.

Revizia TAB MCP la 1100 px acoperă toate acțiunile și comparațiile din cele 12 rapoarte originale. Coloanele Actions încap fără scroll orizontal. Indentarea repetată rămâne o limită de lizibilitate; verdictul funcțional și calitatea randării sunt concluzii distincte.

<details>
<summary>Limitele calificării</summary>

- Ambele motoare folosesc un buget explicit de observație de 60 de secunde.
- Prima selecție Selenium s-a oprit înaintea trimiterii înregistrării: adresa nu s-a completat în 20 de secunde.
- Diagnosticul este păstrat separat și a fost verificat în TAB MCP înaintea unei singure reluări controlate; codul și aserțiunile nu s-au schimbat.
- Demo-ul public poate reseta datele. Aceste rezultate descriu execuția păstrată.

</details>

[Manifestul](release.json) și [revizia de randare](render-review.json) identifică execuția. [Catalogul de rapoarte](../../reports/README.md) conduce la verificarea curentă, auditul EN/RO și evaluarea citată. Acel review nu rescrie dovada istorică.
