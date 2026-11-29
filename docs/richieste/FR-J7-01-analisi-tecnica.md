# FR-J7-01 · Analisi tecnica: feedback distinta guidato da campagne (solo App)

**Banca Demo Home Banking · integrazione applicativa** · v1.1 del 15/01/2026 · revisione: perimetro ristretto al solo canale App
Requisiti utente: [FR-J7-01-campagne-feedback.md](FR-J7-01-campagne-feedback.md) · Codice: [`java7-rad`](../../java7-rad/README.md)

> [!NOTE]
> Documento di esercizio del percorso B, Scenario di fantasia creato per il workshop: azienda, persone, codici e dati sono inventati.

## Introduzione

Si analizzano gli sviluppi per raccogliere il feedback del cliente sulle disposizioni di pagamento eseguite dall'**App** Banca Demo.

- Il servizio REST è esposto **solo dal modulo mobile** (contesto `/appws`). Il canale Web (contesto `/hbreactws`) non espone la funzionalità ed è **fuori perimetro**.
- La richiesta di feedback non è generalizzata: l'App la propone solo per le tipologie di disposizione coperte da almeno una **campagna di rilevazione attiva** alla data corrente.
- Una campagna ha un periodo di validità (data inizio, data fine) e una o più tipologie di operazione abilitate.

La funzione "feedback distinta" esiste già (EJB `FeedbackService`, controller `/feedback`, tabella `HB_FEEDBACK_OPERAZIONE`): lo sviluppo la **estende** con le campagne. Non si riusano componenti di altri domini né controller REST condivisi.

## Legenda dei valori

### Voto (`rating`)

| Valore | Descrizione |
|---|---|
| 1 | Pessimo |
| 2 | Scarso |
| 3 | Sufficiente |
| 4 | Buono |
| 5 | Ottimo |

### Canale di provenienza (`tipoCanale`)

| Valore | Descrizione |
|---|---|
| A | App mobile: **unico valore ammesso** |

Il valore `W` (Web) non è previsto: il servizio non è esposto sul canale Web.

### Tipologie di operazione abilitabili in una campagna (`tipoDisposizione`)

| Valore | Descrizione |
|---|---|
| BONIFICI | Bonifico SEPA / ordinario |
| BONIFICI_RICORRENTI | Bonifico ricorrente / permanente |
| GIROCONTO | Giroconto tra rapporti dello stesso cliente |
| F24 | Pagamento modello F24 |
| RICARICHE | Ricariche telefoniche / prepagate |

L'elenco si valorizza nella tabella `HB_CAMPAGNA_FEEDBACK` e si può estendere senza rilascio applicativo (righe gestite dai DBA su richiesta).

### Tag predefiniti (`tags`)

| Valore | Descrizione |
|---|---|
| INTUITIVA | Operazione percepita come semplice |
| RAPIDA | Operazione percepita come veloce |
| LENTO | Operazione percepita come lenta |
| DA_CHIARIRE | Passaggi poco chiari |

## Componenti applicativi

Pattern della piattaforma: **Interfaccia → Bean → BO → DAO** (con DTO e RowMapper).

| Livello | Classe | Stato | Note |
|---|---|---|---|
| Interfaccia EJB | `it.workshop.hb.ejb.view.FeedbackService` | esistente | `inserisciFeedback(InserisciFeedbackRequestDTO)`, `recuperaConfig()` |
| Bean `@Stateless` | `it.workshop.hb.ejb.FeedbackServiceBean` | esistente | guscio sottile: CMT `REQUIRES_NEW`, errori avvolti in `ServizioEJBException("Errore in chiamata FeedbackBO.xxx")` |
| BO | `it.workshop.hb.bo.FeedbackBO` | **da modificare** | verifica distinta, configurazione, **campagne attive da cache**, inserimento con `idCampagna` |
| Controller REST | `it.workshop.hb.rest.ws.Feedback` (modulo mobile) | esistente | `@Path("/feedback")`; nessuna controparte nel modulo Web |
| DAO | `it.workshop.hb.feedback.dao.FeedbackDistintaDAO` | **da modificare** | `HB_FEEDBACK_OPERAZIONE`: nuova colonna `ID_CAMPAGNA` |
| DAO | `it.workshop.hb.feedback.dao.CampagnaRilevazioneDAO` | **nuovo** | lettura di `HB_CAMPAGNA_FEEDBACK` |
| RowMapper | `it.workshop.hb.feedback.dao.CampagnaRilevazioneRowMapper` | **nuovo** | riga → `CampagnaRilevazioneDTO`, divisione del CSV delle operazioni |
| DTO | `it.workshop.hb.feedback.dto.CampagnaRilevazioneDTO` | **nuovo** | una campagna |
| DTO | `ConfigFeedbackDTO`, `InserisciFeedbackRequestDTO`, `FeedbackDistintaDTO` | **da modificare** | campagne nella configurazione, `idCampagna` nella richiesta e nella riga |

## Servizi REST

Servizi del controller `/feedback`, esposti **solo** per il canale App.

### Endpoint: parametri

```bash
$ curl --location '{{URL}}/appws/rest/feedback/configurazione'
```

Restituisce la configurazione del servizio e l'elenco delle **campagne attive alla data odierna**. L'App usa l'elenco per decidere se, per l'operazione appena eseguita, proporre la richiesta di feedback (operazione presente in almeno una campagna attiva).

**Input:** nessuno.

**Output:**

```json
{
  "valido": true,
  "result": {
    "enabled": true,
    "giorniMinimiTraRichieste": 7,
    "operazioniMinimeTraRichieste": 5,
    "campagne": [
      {
        "idCampagna": 12,
        "descrizione": "Campagna novembre 2026 bonifici",
        "operazioniAbilitate": ["BONIFICI", "BONIFICI_RICORRENTI"],
        "dataInizio": "2026-11-01",
        "dataFine": "2026-11-30"
      }
    ]
  },
  "erroriGenerali": null,
  "erroriCampi": null,
  "transazione": {
    "token": null,
    "richiestaToken": false,
    "richiestaSca": false,
    "richiestaScaTimeout": false,
    "richiestaScaPending": false,
    "richiestaScaStop": false
  },
  "urlRedirect": null
}
```

`enabled`, `giorniMinimiTraRichieste` e `operazioniMinimeTraRichieste` arrivano da `config.properties` dell'ambiente (chiavi `feedback.enabled`, `feedback.giorniMinimiTraRichieste`, `feedback.operazioniMinimeTraRichieste`). Le date sono nel formato `yyyy-MM-dd` usato dagli altri servizi del modulo.

### Endpoint: inserisci

```bash
$ curl --location '{{URL}}/appws/rest/feedback/inserisci' \
    --header 'Content-Type: application/json' \
    --data '{ ... }'
```

Inserisce il feedback del cliente su una distinta. Il servizio verifica che la distinta (`codContratto` + `numDistinta`) esista: se non esiste non inserisce nulla e risponde con un errore generico.

**Input:**

```json
{
  "codContratto": "0000000DEMO",
  "numDistinta": 184562,
  "rating": 4,
  "tags": ["INTUITIVA", "RAPIDA"],
  "commento": "Operazione rapida, nessun problema riscontrato",
  "tipoCanale": "A",
  "codServizio": "BON",
  "tipoDisposizione": "BONIFICI",
  "codUtente": "UTENTE.DEMO.01",
  "tipoNdg": "PF",
  "userAgent": "BancaDemoApp/4.12.0 (iOS 18.1)",
  "idCampagna": 12
}
```

`tipoCanale` vale sempre `A`. `idCampagna` è **nuovo** e facoltativo: l'App lo valorizza con la campagna che ha fatto proporre la richiesta; se manca si salva `NULL`.

**Output (inserimento riuscito):**

```json
{
  "valido": true,
  "result": null,
  "erroriGenerali": null,
  "erroriCampi": null,
  "transazione": { "token": null, "richiestaToken": false, "richiestaSca": false, "richiestaScaTimeout": false, "richiestaScaPending": false, "richiestaScaStop": false },
  "urlRedirect": null
}
```

**Output (distinta non trovata):**

```json
{
  "valido": false,
  "result": null,
  "erroriGenerali": [
    {
      "descrizione": "Distinta non trovata per codContratto/numDistinta indicati",
      "idCampo": null,
      "msgAV": null
    }
  ],
  "erroriCampi": null,
  "transazione": { "token": null, "richiestaToken": false, "richiestaSca": false, "richiestaScaTimeout": false, "richiestaScaPending": false, "richiestaScaStop": false },
  "urlRedirect": null
}
```

Gli errori di validazione di un campo (voto fuori da 1-5, `tipoCanale` diverso da `A`, tag non ammesso, tipo disposizione non abilitato) arrivano in `erroriCampi` con `idCampo` valorizzato. Comportamento esistente, invariato: un secondo feedback dello stesso utente entro `giorniMinimiTraRichieste` giorni viene rifiutato.

## Modello dati

### HB_FEEDBACK_OPERAZIONE (esistente, nuova colonna)

| Colonna | Descrizione |
|---|---|
| cod_contratto | contratto della distinta (chiave) |
| num_distinta | numero della distinta (chiave) |
| feedback | voto da 1 a 5 |
| note | commento libero facoltativo |
| tipo_distinta | tipo della distinta, copiato al momento dell'inserimento |
| totale_importo | importo della distinta, copiato al momento dell'inserimento |
| data_inserimento | data e ora del feedback |
| divisa | divisa della distinta |
| tipo_login | canale: sempre `A` |
| tags | tag scelti dal cliente (CSV) |
| cod_utente | utente che ha inserito il feedback |
| cod_servizio | servizio associato alla disposizione |
| tipo_disposizione | tipologia di operazione |
| user_agent | user agent dell'App |
| **id_campagna** | **nuova**: campagna nel cui ambito è stato raccolto il feedback; FK logica verso `HB_CAMPAGNA_FEEDBACK`, può essere `NULL` |

### HB_CAMPAGNA_FEEDBACK (nuova)

| Colonna | Descrizione |
|---|---|
| id_campagna | identificativo (chiave primaria, valorizzato a mano dai DBA) |
| descrizione | descrizione libera ad uso interno |
| operazioni_abilitate | tipologie di operazione coperte (CSV, vedi legenda) |
| data_inizio | primo giorno di validità |
| data_fine | ultimo giorno di validità |

Una campagna è **attiva** se la data odierna è compresa tra `data_inizio` e `data_fine`, **estremi inclusi**, confrontando solo la data. La gestione delle campagne è manuale, a cura dei DBA: non c'è alcun servizio applicativo di scrittura. La tabella non distingue per canale: la restrizione al solo App deriva dal fatto che il servizio non è esposto sul Web.

Le modifiche di schema si consegnano ai DBA con uno script `sql/dba/AAAAMMGG_<descrizione>.sql` (vedi [`java7-rad/sql/dba/LEGGIMI.md`](../../java7-rad/sql/dba/LEGGIMI.md)).

## Cache delle campagne

Per non interrogare `HB_CAMPAGNA_FEEDBACK` a ogni chiamata di `configurazione`, l'elenco delle campagne attive sta in una cache ehcache dedicata, con lo stesso schema già usato per le altre liste di configurazione (per esempio `TipiDisposizione`).

| Parametro | Valore |
|---|---|
| Nome cache | `CampagneFeedback` |
| maxElementsInMemory | 10 |
| timeToIdleSeconds / timeToLiveSeconds | 3600 (un'ora) |
| Chiave | contiene la data del giorno (`yyyyMMdd`): dopo mezzanotte si usa una chiave nuova e non si servono campagne scadute |
| Popolamento | on-demand, alla prima richiesta dopo la scadenza o l'avvio |

La cache va definita in `ehcache.xml` di **tutte** le cartelle ambiente (`local`, `svil`, `svil-b`, `coll`, `coll-b`, `prod`).

In caso di errore nella lettura della cache o della tabella il servizio **non fallisce**: restituisce la configurazione con una lista di campagne vuota (comportamento best-effort, requisito RNF 1.2).

## Contratto per i test di accettazione

I test di accettazione del [Lab J7-6](../../labs/java7-rad/06-lab-integrato-campagne.md) stanno in `java7-rad/src/test-accettazione/java` e si eseguono con `-Dj7lab6=true`. Per farli compilare e passare l'implementazione deve rispettare **esattamente** questi nomi:

| Elemento | Firma richiesta |
|---|---|
| DTO della campagna | `it.workshop.hb.feedback.dto.CampagnaRilevazioneDTO` con `Long idCampagna`, `String descrizione`, `List<String> operazioniAbilitate`, `Date dataInizio`, `Date dataFine` (getter e setter) |
| DAO | `it.workshop.hb.feedback.dao.CampagnaRilevazioneDAO extends AbstractHbDAO`, costruttore pubblico senza argomenti, `public List<CampagnaRilevazioneDTO> leggiCampagneAttive(Date oggi)`; lo SQL passa da `eseguiQuery(...)` con soli parametri `?` |
| Regola di attività | attiva se `oggi` è tra `data_inizio` e `data_fine`, **estremi inclusi**, confronto sulla sola data (`BETWEEN` oppure `<= ?` e `>= ?`); la data di oggi è un parametro, mai concatenata |
| RowMapper | `it.workshop.hb.feedback.dao.CampagnaRilevazioneRowMapper` con `public static List<String> dividiOperazioni(String csv)`: `null` o vuoto → lista vuota, spazi tolti, elementi vuoti ignorati |
| Configurazione | `ConfigFeedbackDTO.getCampagne()` / `setCampagne(List<CampagnaRilevazioneDTO>)` |
| Richiesta e riga | `InserisciFeedbackRequestDTO.getIdCampagna()` / `setIdCampagna(Long)`; `FeedbackDistintaDTO.getIdCampagna()` / `setIdCampagna(Long)` |
| BO | costruttore package-private `FeedbackBO(FeedbackDistintaDAO, DistintaDAO, TipoDisposizioneDAO, CampagnaRilevazioneDAO, ConfigurazioneHb, CacheHb)` (il costruttore esistente a cinque argomenti resta) |
| Costante | `Costanti.CACHE_CAMPAGNE_FEEDBACK = "CampagneFeedback"` |
| Cache | chiave con la data del giorno `yyyyMMdd`; due chiamate a `recuperaConfig()` nello stesso giorno = una sola lettura del DAO; errore del DAO → campagne vuote, configurazione valida |
| Ambienti | in **tutte** le cartelle `java7-rad/config/*/ehcache.xml` la cache `CampagneFeedback` con `maxElementsInMemory="10"`, `timeToIdleSeconds="3600"`, `timeToLiveSeconds="3600"` |
| Script DBA | un file `java7-rad/sql/dba/*campagna_feedback*.sql` con `CREATE TABLE HB_CAMPAGNA_FEEDBACK` e `ALTER TABLE HB_FEEDBACK_OPERAZIONE ADD ... ID_CAMPAGNA` |

Test: `FeedbackBOCampagneTest` (6), `CampagnaRilevazioneDAOTest` (3), `ConfigurazioneCampagneTest` (2). **Non modificarli per farli passare.**

> [!NOTE]
> In un progetto legacy come questo non esistono test automatici: la verifica si fa a mano, in debug locale. Nel workshop questi test sostituiscono il collaudo del trainer; la verifica manuale resta obbligatoria (passi nel documento di sviluppo privato).
