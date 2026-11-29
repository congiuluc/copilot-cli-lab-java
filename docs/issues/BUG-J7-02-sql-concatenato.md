# BUG-J7-02 · Feedback distinta: query costruita per concatenazione

**Segnalato da:** revisione di sicurezza del codice · **Priorità:** alta · **Modulo:** `java7-rad` · **Classificazione:** CWE-89 (SQL injection)

## Passi per riprodurre
1. Aprire `java7-rad/src/main/java/it/workshop/hb/feedback/dao/FeedbackDistintaDAO.java`, metodo `contaFeedbackUtente(String codUtente, Date dal)`.
2. Il metodo è chiamato da `FeedbackBO.inserisciFeedback` con il `codUtente` che arriva nel corpo JSON di `POST /appws/rest/feedback/inserisci`.
3. Inviare un feedback con `"codUtente": "UTENTE.DEMO.01' OR '1'='1"`.

## Risultato atteso
Lo SQL è una costante `private static final String SQL_*` con **soli parametri `?`**; il codice utente viene passato come parametro a `eseguiConteggio(...)`, come la data. Il conteggio riguarda solo l'utente indicato.

## Risultato ottenuto
Il codice utente viene **concatenato** nella stringa SQL (`... AND COD_UTENTE = '` + codUtente + `'`): con il valore del passo 3 la condizione diventa sempre vera e la query conta i feedback di tutti gli utenti. Un valore costruito ad arte può alterare la query.

## Note
Regola del progetto: SQL scritto a mano in costanti, **sempre parametri `?`, mai concatenazione di valori**. La correzione non deve cambiare la firma del metodo né introdurre librerie nuove, e deve restare compatibile con **Java 7**.

## Test che fallisce
`FeedbackDistintaDAOTest.contaFeedbackUtentePassaIlCodiceUtenteComeParametro`
