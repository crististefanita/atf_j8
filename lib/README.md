# Biblioteca Reporting publicată

Perechea selectată este atf.api:atf-reporting:1.0.0-j34 și cere Java 21.
Este o publicație J0 nouă a bibliotecii utilizate de J1; ATF păstrează perechea originală completă.

| Fișier | Semnificație |
|---|---|
| [JAR](atf-reporting-1.0.0-j34.jar) | Renderer autonom, contracte și resurse încorporate |
| [POM](atf-reporting-1.0.0-j34.pom) | Declarația exactă a dependențelor tranzitive |
| [Proveniență](library-provenance.json) | Coordonate, SHA-256 și dovezile originale ale pachetului producător |

Faza validate a rădăcinii pregătește perechea în target/published-reporting. Un depozit local al proiectului rezolvă publicația fără a înlocui un JAR deja folosit de alt consumator.

Modulul local com.atf:atf-reporting este adaptorul consumator, nu alt renderer. Contractul autonom de raportare nu cere J0 Core sau Test Kit.

Consumatorul păstrează contractul de audit aliniat cu J1 (`GIVEN`/`WHEN`/`THEN`/`RESULT`) în adaptorul și testele sale de componentă.

Nu copiază surse ale producătorului; JAR-ul publicat rămâne perechea verificată byte cu byte.

Numerele istorice ale producătorului sunt proveniență; acceptanța ATF are rezultate
native separate. Copierea sau redenumirea unui director nu este release nou sau test executat.

Git păstrează POM-ul publicat ca octeți exacți prin atributul explicit -text. Guvernanța provenienței verifică și hash-ul JAR-ului încărcat efectiv de Maven; potrivirea unei intrări din catalog nu este suficientă.

O cale explicită la configurația Reporting are prioritate.

| Caz | Rezolvare |
|---|---|
| Fără cale explicită | Verifică `atf.yaml/yml` și `config/atf.yaml/yml` la fiecare director părinte |
| YAML în `config` | `reporting.extent.outputDirectoryBase: project` păstrează rezultatul în proiect |

J0 deține codul bibliotecii, testele și [feedback-ul](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Reporting_Feedback.md).

Manifestul stă doar în lib/library-provenance.json. Căile jar/pom din înregistrări
rămân relative la rădăcina proiectului; mutarea păstrează octeții originali.

## Guvernanță comună

[Governance Kit](README.Governance.md) furnizează algoritmii portabili; [contractul](../docs/governance/ATF_Governance_Library.md) descrie distribuirea și acceptanța locală.

## Pachetul Reporting adoptat

[JAR-ul](atf-reporting-1.0.0-j34.jar) și [POM-ul](atf-reporting-1.0.0-j34.pom) se distribuie împreună. [Calificarea producătorului](https://github.com/crististefanita/atf_j0/blob/main_RO/release/reporting/1.0.0-j34/README.md) le leagă de sursă și de testele native.

În [verificarea consumatorului](reporting-verification.json) găsești testele Maven și proba pe JAR-ul publicat. Proba confirmă biblioteca încărcată, eticheta comparației și mascarea unei credențiale Basic sintetice.

## Sursa publicației derivate

Renderer-ul actual derivă din baza producătorului înregistrată. Navigarea compactă și spațiul dintre dovezi sunt schimbări ale bibliotecii, nu suprascrieri în consumator.

[Arhiva surselor publicate](atf-reporting-1.0.0-j34-sources.jar) conține Java/resursele reale și POM-ul versionat; proveniența identifică sursele modificate ale producătorului și digestul arhivei.

Commit-ul din amonte identifică baza, nu o publicație nemodificată. Controalele native ale producătorului și acceptarea consumatorului rămân separate.

Pentru comparațiile UI, adaptorul verifică previzualizarea și valoarea integrală față de înregistrarea de audit. Secvența de acțiuni păstrează ținta completă la punctul de verificare.
