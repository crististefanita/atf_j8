# Ghid de testare

## Pe scurt

Matricea urmărește modulele declarate în [pom.xml](../../pom.xml). [Strategia de testare](README.md) · [Dovezi păstrate](../../artifacts/reports/README.md).

## Matrice detaliată module × niveluri de testare

✅ marchează acoperirea implicită a modulului. Linia marchează lipsa unei verificări declarate la acel nivel.
Consultă [selecțiile native](#native-selections) pentru a alege dovada necesară.

| Modul | Unitar | Componentă | Integrare | E2E | Granița verificată |
|---|:---:|:---:|:---:|:---:|---|
| [atf-core](../../atf-core/README.md) | ✅ | ✅ | — | — | Configurație, căi relative la rădăcină și păstrarea cauzelor |
| [atf-api](../../atf-api/README.md) | ✅ | ✅ | ✅ | — | Termene HTTP, anonimizare și dovezi pasive |
| [atf-ui](../../atf-ui/README.md) | — | ✅ | — | — | Observări, validare și diagnosticarea traficului pasiv |
| [atf-playwright](../../atf-playwright/README.md) | — | ✅ | [Local](#native-selections) | — | Captură Playwright, eliberarea resurselor și operații în browser |
| [atf-selenium](../../atf-selenium/README.md) | — | ✅ | [Local](#native-selections) | — | Captură Selenium, responsabilitatea driverului și operații în browser |
| [atf-reporting](../../atf-reporting/README.md) | — | ✅ | ✅ | — | Publicare Extent, valori de audit și rezultate terminale |
| [atf-junit](../../atf-junit/README.md) | ✅ | ✅ | ✅ | — | Runner nativ, pregătire, omitere și eliberare amânată |
| [atf-shop-contracts](../../atf-shop-contracts/README.md) | ✅ | — | — | — | Așteptări pentru comandă, totaluri și reguli pentru dovezi API |
| [atf-shop](../../atf-shop/README.md) | — | ✅ | — | [Shop](#native-selections) | Componente de cont și checkout, parcursuri de cumpărare în aplicație |
| [atf-rag](../../atf-rag/README.md) | — | ✅ | — | — | Domeniul surselor, identitatea octeților și intervalele citărilor |
| [atf-governance](../../atf-governance/README.md) | ✅ | ✅ | ✅ | — | Responsabilități, documentație și admiterea dovezilor păstrate |

- `Local` selectează proba de integrare în browser pe o pagină controlată.
- `Shop` selectează scenariile aplicației pe unul dintre cele două motoare.
- Verificările parametrizate și fișierele ajutătoare rămân în responsabilitatea modulului. Selecția de rulare stabilește cazurile executate.

<a id="native-selections"></a>

## Selecții existente

| Scop | Selecție | Dovadă |
|---|---|---|
| Contracte locale | [Selecția Maven implicită](../../pom.xml) | Rezultate native pentru module |
| Integrare browser | `*BrowserComponentIT` | [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) · [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) |
| Aplicația Shop | [Profilul `ui`](../../atf-shop/pom.xml) | Rezultatul nativ, auditul și raportul Extent al motorului |

[Verificarea selecțiilor](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) controlează inventarul modulelor și trimiterile către aceste declarații.

[Strategia de testare](README.md) · [Admiterea dovezilor](Results.md) · [Registrul testelor](../governance/ATF_Test_Changes_Baseline.md).
