# Biblioteca Reporting publicată

## Pe scurt

J8 folosește `atf.api:atf-reporting:1.0.0-j35` pe Java 21. Faza `validate` a rădăcinii pregătește perechea exactă în `target/published-reporting`.

Adaptorul local `com.atf:atf-reporting` furnizează observațiile Shop și păstrează contractul de audit `GIVEN` / `WHEN` / `THEN` / `RESULT`.

| Fișier | Rol |
|---|---|
| [JAR](atf-reporting-1.0.0-j35.jar) | Renderer, contracte și resurse încorporate |
| [POM](atf-reporting-1.0.0-j35.pom) | Declarația exactă a dependențelor |
| [Proveniență](library-provenance.json) | Identitatea perechii publicate și a sursei |

## Pachetul Reporting adoptat

Reporting păstrează un PNG furnizat explicit la un punct de pregătire, inclusiv un punct fără acțiuni sau comparații.

Producătorul leagă perechea fizică de sursă și de testele native. J8 verifică JAR-ul încărcat și adaptorul local prin propria selecție Maven.

[Calificarea producătorului](https://github.com/crististefanita/atf_j0/blob/main_RO/release/reporting/1.0.0-j35/README.md) · [Verificarea consumatorului](reporting-verification.json)

## Arhiva de surse

Arhiva reproductibilă păstrează sursele Java, resursele și POM-ul versionat din arborele sigilat al producătorului. J8 compară octet cu octet fișierele CSS din sursă și din JAR.
[Arhiva surselor](atf-reporting-1.0.0-j35-sources.jar)

## Configurare

| Caz | Rezolvare |
|---|---|
| Cale Reporting explicită | Folosește configurația selectată |
| Descoperire implicită | Caută `atf.yaml/yml` și `config/atf.yaml/yml` la fiecare director părinte |
| Rezultate relative la proiect | Setează `reporting.extent.outputDirectoryBase: project` |

## Guvernanță comună

Governance Kit furnizează verificările portabile. J8 deține selecția și acceptanța pachetului.
[Governance Kit](README.Governance.md) · [Contract de distribuție](../docs/governance/ATF_Governance_Library.md)
