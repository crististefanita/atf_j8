# Feedback activ

Doar lucrări rămase, ordonate P1, P2, P3. Responsabilul și criteriul verificabil stabilesc când se elimină rândul.

Contractele stabile aparțin [guvernanței](../governance/Governance.md). Folosește [registrul schimbărilor de teste](../governance/ATF_Test_Changes_Baseline.md) pentru modificările protejate.

Trimite verificările reutilizabile prin [contractul bibliotecii](../governance/ATF_Governance_Library.md). [Inventarul de transfer](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) consemnează înlocuirile calificate de producător.

| ID | Prioritate | Responsabil | ToDo și criteriu de închidere |
|---|---|---|---|
| F-078 | P2 | [Guvernanță](../governance/Governance.md) | Califică pe ambele motoare cele șase cazuri existente cu XML, audit și Extent legate de aceeași rulare. Respinge XML-ul unei alte rulări și comparațiile lipsă dintr-un raport trecut |
| F-081 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru matrice și verificările de profil. [Domeniul reviziei](Testing_Selection_Review.md) |
| F-082 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru profilul comun al selectorilor RAG. [Domeniul reviziei](Testing_Selection_Review.md#rag-selection-scope) |
| F-069 | P3 | [Adaptor de raportare](../../atf-reporting/README.md) | Corelează rapoartele Extent originale cu dovezile de execuție salvate. Verifică dacă raportul Selenium se închide în cel mult 60 de secunde. Trimite producătorului defectele de randare |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Indică fișierul cu UTF-8 invalid. Un test cu surse mixte trebuie să păstreze citările valide și să respingă sursele invalide selectate explicit |

<details>
<summary><strong>Dovezi de închidere pentru responsabilitatea și schimbarea testelor</strong></summary>

- **F-078.** Păstrează XML-ul original al fiecărui caz, auditul cu amprenta HTML și raportul Extent. Folosește aceeași probă pentru refuz și remediere.

</details>

<details>
<summary><strong>Revizia diagramelor de intrare</strong></summary>

```yaml
testChanges:
  - id: DOC-DIAGRAM-RO
    status: ACTIVE
    base: 1f476faae880d81aca732f94ec69d4dd1ed63158
    expires: 2027-01-03
    reason: "Păstrează diagrama de intrare orientată pe o singură întrebare și explică remedierea."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
```

</details>
