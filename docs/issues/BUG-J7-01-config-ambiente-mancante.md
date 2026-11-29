# BUG-J7-01 · Feedback distinta: funziona in locale, non in collaudo parallelo

**Segnalato da:** collaudo funzionale (ambiente di collaudo parallelo B) · **Priorità:** alta · **Modulo:** `java7-rad`

## Passi per riprodurre
1. Nell'ambiente di collaudo parallelo (cartella di configurazione `java7-rad/config/coll-b`) chiamare `GET /appws/rest/feedback/configurazione` dall'App di collaudo.
2. Eseguire due bonifici di prova con l'utente `UTENTE.DEMO.01` e inviare il feedback dall'App.
3. Cercare le righe del feedback nel log `feedback-distinta.log` del server.

## Risultato atteso
Come in locale e in collaudo: `operazioniMinimeTraRichieste` = **5** (l'App propone il feedback al massimo ogni 5 operazioni) e nel log `feedback-distinta.log` una riga `Inserimento feedback` per ogni invio.

## Risultato ottenuto
- `configurazione` restituisce `operazioniMinimeTraRichieste` = **0**: l'App propone il feedback dopo ogni operazione.
- Il file `feedback-distinta.log` non esiste e i messaggi della funzione non compaiono in nessun log.
- In locale (cartella `config/local`) tutto funziona.

## Note
La configurazione non sta nell'EAR: ogni ambiente ha la sua cartella in `java7-rad/config/` (`local`, `svil`, `svil-b`, `coll`, `coll-b`, `prod`). Regola del progetto: **chiavi di configurazione, logger e cache vanno replicati in TUTTE le cartelle ambiente**. Quando una chiave manca, `ConfigurazioneHb` usa il valore predefinito (0) e scrive un avviso nel log.

Per riprodurre in locale senza server: eseguire `it.workshop.hb.bo.DebugLocaleFeedback` con `-Dhb.config.dir=config/coll-b` (in RAD: configurazione "Debug locale feedback (config local)", cambiando il VM argument).

## Test che fallisce
`ConfigurazioneAmbientiTest.ogniAmbienteHaLeChiaviDiLocalEIlLoggerFeedbackDistinta`
