---
name: diagnosi-test
description: Analizza test JUnit della Banca Demo che falliscono, danno errori o risultano saltati. Usala per spiegare un risultato Maven e proporre una verifica mirata senza modificare file.
---

# Diagnosi di un test JUnit

1. Identifica il test e leggi il risultato Maven, se disponibile. Se il test non è identificabile, chiedi il nome e fermati; se manca il log, dichiara che l'esito non è verificato e procedi con l'analisi statica possibile. Non inventare un fallimento.
2. Leggi il test, il codice interessato e il `pom.xml` del modulo. Distingui un'asserzione fallita da un'eccezione inattesa nel test; un test saltato da uno non incluso; e un errore della build, per esempio di compilazione o dipendenza, che impedisce ai test di partire.
3. Confronta le evidenze con il requisito pertinente in `docs/`. Nel percorso A verifica se servono `-Dlab2=true` o `-Dlab6=true`; nel percorso B verifica il profilo `-Dj7lab6=true` e i vincoli Java 7.
4. Non modificare codice o test durante la diagnosi. Non affermare che un comando è stato eseguito se non ne hai visto il risultato.
5. Proponi un comando Maven mirato, citando la classe di test effettiva. Usa `-f java7-rad/pom.xml` per il percorso B; per controllare anche le API Java 7 suggerisci `verify`, non il solo `test`.

Rispondi in italiano con:

- **Esito osservato:** asserzione fallita, errore nel test, saltato, non incluso, errore della build oppure non verificato.
- **Evidenze:** file e righe rilevanti e regola o messaggio corrispondente.
- **Causa o ipotesi:** distingui ciò che è dimostrato da ciò che richiede una prova.
- **Verifica successiva:** comando mirato e risultato atteso. Eseguilo solo se richiesto e autorizzato.
