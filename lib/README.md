# Biblioteca Reporting publicată

Perechea selectată este atf.api:atf-reporting:1.0.0-j27 și cere Java 21.
Este publicarea J0 consumată și de J1; ATF păstrează ambele fișiere originale.

| Fișier | Semnificație |
|---|---|
| [JAR](atf-reporting-1.0.0-j27.jar) | Renderer autonom, contracte și resurse încorporate |
| [POM](atf-reporting-1.0.0-j27.pom) | Declarația exactă a dependențelor tranzitive |
| [Proveniență](library-provenance.json) | Coordonate, SHA-256 și dovezile originale ale pachetului producător |

Faza validate a rădăcinii pregătește perechea în target/published-reporting. Un depozit local al proiectului rezolvă publicația fără a înlocui un JAR deja folosit de alt consumator.
Modulul local com.atf:atf-reporting este adaptorul consumator, nu alt renderer.
Contractul autonom de raportare nu cere J0 Core sau Test Kit.

Consumatorul păstrează contractul de audit aliniat cu J1 (`GIVEN`/`WHEN`/`THEN`/`RESULT`)
în adaptorul și testele sale de componentă. Nu copiază surse ale producătorului;
JAR-ul publicat rămâne perechea verificată byte cu byte.

Numerele istorice ale producătorului sunt proveniență; acceptanța ATF are rezultate
native separate. Copierea sau redenumirea unui director nu este release nou sau test executat.

Git păstrează POM-ul publicat ca octeți exacți prin atributul explicit -text. Guvernanța provenienței verifică și hash-ul JAR-ului încărcat efectiv de Maven; potrivirea unei intrări din catalog nu este suficientă.

Descoperirea automată Reporting verifică `atf.yaml/yml` și `config/atf.yaml/yml` la fiecare strămoș; calea explicită are prioritate. Cu YAML în `config`, `reporting.extent.outputDirectoryBase: project` păstrează rezultatul în proiect.

J0 deține codul bibliotecii, testele și [feedback-ul](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Reporting_Feedback.md).

Manifestul stă doar în lib/library-provenance.json. Căile jar/pom din înregistrări
rămân relative la rădăcina proiectului; mutarea păstrează octeții originali.
