# Servicii ale aplicației Practice Shop

Etapele aplicației exprimă intenția pentru catalog, identitate și checkout prin contractul UI neutru. Aceeași sursă rulează pe ambele motoare; selectorii, rutele API și valorile monetare așteptate rămân aici, fără să intre în furnizori.

| Responsabil | Scop | Dovadă |
|---|---|---|
| flow | Compune etapele de catalog, cont și checkout | Checkpoint-uri explicite și o singură încercare per mutație |
| pages | Controale CSS/XPath comune | Aceiași selectori pe Playwright și Selenium |
| validation | Preț × cantitate independent, identitatea facturii și corelare API | Cazurile negative resping observații străine sau inconsistente |
| service | Selecția pasivă a traficului și pregătirea explicită a contului | Delimitări la începutul cererilor; pregătirea este separată |
| config | Produs, adresă și cont local ignorat de Git | Respinge setări absente sau necunoscute |

Variantele UI-only nu publică aserțiuni API. Traficul pasiv poate sincroniza completarea asincronă a adresei; nu schimbă domeniul dovezilor. Înregistrarea contului nou și autentificarea celui existent se desfășoară în SETUP, înaintea checkpoint-urilor de cumpărare.

[Contractul scenariilor](../docs/PracticeShop.md), [setările](../config/practice-shop.properties), [controalele negative](src/test/java/com/atf/shop/ShopContractTest.java) și [testele business](../atf-tests/README.md) definesc limita transferului.
