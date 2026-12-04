# Ghid de testare

Matricea urmărește modulele declarate în [pom.xml](../../pom.xml). [Strategia de testare](README.md) · [Dovezi păstrate](../../artifacts/reports/README.md).

## Matrice detaliată module × niveluri de testare

| Modul | Niveluri implicite | Niveluri la cerere | Granița verificată |
|---|---|---|---|
| [atf-core](../../atf-core/README.md) | Unitar, Componentă | — | Configurație, căi relative la rădăcină și păstrarea cauzelor |
| [atf-api](../../atf-api/README.md) | Unitar, Componentă, Integrare | — | Termene HTTP, anonimizare și dovezi pasive |
| [atf-ui](../../atf-ui/README.md) | Componentă | — | Observări, validare și diagnosticarea traficului pasiv |
| [atf-playwright](../../atf-playwright/README.md) | Componentă | Integrare · browser local | Captură Playwright, eliberarea resurselor și operații în browser |
| [atf-selenium](../../atf-selenium/README.md) | Componentă | Integrare · browser local | Captură Selenium, responsabilitatea driverului și operații în browser |
| [atf-reporting](../../atf-reporting/README.md) | Componentă, Integrare | — | Publicare Extent, valori de audit și rezultate terminale |
| [atf-junit](../../atf-junit/README.md) | Unitar, Componentă, Integrare | — | Runner nativ, pregătire, omitere și eliberare amânată |
| [atf-shop-contracts](../../atf-shop-contracts/README.md) | Unitar | — | Așteptări pentru comandă, totaluri și reguli pentru dovezi API |
| [atf-shop](../../atf-shop/README.md) | Componentă | E2E · Shop | Componente de cont și checkout, parcursuri de cumpărare în aplicație |
| [atf-rag](../../atf-rag/README.md) | Componentă | — | Domeniul surselor, identitatea octeților și intervalele citărilor |
| [atf-governance](../../atf-governance/README.md) | Unitar, Componentă, Integrare | — | Responsabilități, documentație și admiterea dovezilor păstrate |

<details>
<summary>Legendă — niveluri și selecții</summary>

- `—` — modulul nu declară o verificare pentru acea selecție.
- Unitar — o regulă izolată. Componentă — granița publică a modulului cu date și colaboratori controlați.
- Integrare — colaborare reală, cum ar fi runnerul nativ, biblioteca de raportare sau browserul. Probele în browserul local se selectează explicit.
- `Shop` — selecție E2E explicită pe aplicația demonstrativă. Aceleași metode rulează cu Playwright sau Selenium.

</details>

Catalogul precizează revizia, cele șase metode și limitele rulării acceptate pentru ambele motoare. [Catalogul dovezilor](../../artifacts/reports/README.md).
