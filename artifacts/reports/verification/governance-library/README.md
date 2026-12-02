# Calificarea bibliotecii de guvernanță

Recepția înregistrează controalele native ale guvernanței comune și dependențele lor existente din reactor. Citește rezultatul împreună cu domeniul selectat și ediția.

```mermaid
flowchart LR
    Inputs["Sursă și pereche fixată"] --> Engine["Algoritmi comuni"]
    Engine --> Wrapper["Politici native"]
    Wrapper --> Proof["Calificare cu domeniu declarat"]
```

<details>
<summary>Legendă — responsabilitate și limită</summary>

- Săgețile leagă intrările selectate de algoritmi, politicile locale și rezultatele native.
- Calificarea componentei nu aprobă comportamentul aplicației sau o execuție istorică schimbată.

</details>

<details>
<summary>Referințe — implementare și autoritate</summary>

[Modulul nativ](../../../../atf-governance/README.md); [Contractul bibliotecii](../../../../docs/ATF_Governance_Library.md).

</details>

| Dovadă | Ce stabilește | Limită |
|---|---|---|
| [Rezultatul calificării](results.json) | Selecție, rezultate native și identitatea bibliotecii | Domeniul este explicit; nu reprezintă un reactor complet sau o execuție browser |
| [Admiterea sursei curente](../current-admission.json) | Rezultatul real al CLI-ului și intrările schimbate | BLOCKED păstrează limita dovezilor originale |
| [Admiterea păstrată](../retained-admission.json) | Verdictul și baza sursă originale | Octeții anteriori rămân intacți |

<details>
<summary>Comenzi — același responsabil într-un cache propriu</summary>

```powershell
$ownedMavenCache = Join-Path .. ('m2-' + (Split-Path $PWD.Path -Leaf))
mvn -B -ntp "-Dmaven.repo.local=$ownedMavenCache" -pl atf-governance -am test
```

Folosește câte un cache distinct pentru consumatorii paraleli. Rezultatul nativ trebuie păstrat cu selecția efectivă; nu îl extinde la teste care nu au fost executate.

</details>

## Recalificare după avansarea sursei live

Rezultatul curent califică wrapper-ele comune pe baza regulii de lizibilitate a declarațiilor. Descoperirea nativă păstrează toate cele 78 de identități originale de guvernanță și patru controale de adoptare. Separarea fizică rămâne o regulă AST locală cu cele șase metode originale de refuz și reparare.

[Rezultatul anterior](prior-results.json), XML-urile native originale și inventarele anterioare păstrează bazele sursei capturate. Fișierele de admitere `prior-` rețin revizia precedentă a bibliotecii comune; nu stabilesc actualitatea după acest rebase. Recepțiile curente de admitere și documentație sunt rerulate după fixarea sursei și a textelor actualizate.
