# Strategia de testare ATF

[Ghidul de testare](ATF_TestingGuide.md) conține matricea pe module și selectorii nativi.

## Perimetru

Același contract Practice Shop este verificat cu Playwright și Selenium.

Aplicația deține valorile așteptate pentru produs, comandă și factură. Runnerul de teste și biblioteca de raportare transmit observațiile și verdictul.

## Alege cel mai mic nivel util

| Nivel | Ce verifică |
| --- | --- |
| Unitar | Configurarea și comparațiile de domeniu independente, pe intrări fixe. |
| Componentă | Pregătirea contului, refuzurile la checkout și adaptoarele browser cu intrări controlate. |
| Integrare | Lansatorul Jupiter real și ciclul raportării prin porturi care înregistrează apelurile. |
| E2E | Identitatea din catalog și fluxurile de achiziție existente pe Shop-ul configurat. |

Consultă [harta verificărilor](README.md) pentru cazurile existente. Aplică aceleași așteptări ambilor furnizori de browser.

## Interpretează și păstrează dovezile

`UI_ONLY` compară starea vizibilă a aplicației. `UI_API` corelează și schimburile selectate din browser cu așteptările independente.

La calificarea Shop, păstrează verdictul nativ, raportul Extent original și auditul aceleiași rulări. Un fixture local sau un raport izolat nu califică Shop-ul public.

[Interpretarea rezultatelor](Results.md) · [Rapoartele păstrate](../../artifacts/README.md)
