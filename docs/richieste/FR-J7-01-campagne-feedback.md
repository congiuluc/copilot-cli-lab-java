# FR-J7-01 · Campagne di rilevazione del feedback

**Requisiti utente** · Banca Demo Home Banking · Ufficio Prodotto (fittizio) · 15/01/2026 · rev. 1
Analisi tecnica collegata: [FR-J7-01-analisi-tecnica.md](FR-J7-01-analisi-tecnica.md) · Modulo: [`java7-rad`](../../java7-rad/README.md) (Java 7, vedi [vincoli Java 7](../java7-vincoli.md))

> [!NOTE]
> Documento di esercizio del percorso B, Scenario di fantasia creato per il workshop: azienda, persone, codici e dati sono inventati.

## 1. Premessa e contesto

La funzione "feedback distinta" è già in produzione: dopo una disposizione di pagamento l'App di Banca Demo Home Banking può chiedere al cliente un voto, alcune etichette e un commento.

Oggi la richiesta può essere proposta su tutte le operazioni abilitate. Il Business vuole invece raccogliere il feedback **in modo mirato e non invasivo**: solo per periodi e tipologie di operazione definiti, chiamati **campagne di rilevazione**, così da ascoltare il cliente dove serve senza affaticarlo con richieste ripetute.

## 2. Obiettivi e benefici attesi

Obiettivo: raccolta strutturata del feedback del cliente su specifiche disposizioni di pagamento, attivabile per periodi e tipologie di operazione (campagne).

- Un indicatore di soddisfazione del cliente sulle disposizioni di pagamento.
- Rilevazioni mirate su tipologie di operazione e periodi, senza richieste continue allo stesso cliente.
- Una base dati per decidere le priorità di miglioramento del processo di disposizione.

## 3. Requisiti utente

| ID | Requisito | Obbligatorio | Priorità |
|---|---|---|---|
| 1.1 | Perimetro di applicazione | Sì | 1 (alta) |
| 1.2 | Richiesta di feedback dopo una disposizione | Sì | 1 (alta) |
| 1.3 | Gestione delle campagne di rilevazione | Sì | 1 (alta) |
| 1.4 | Contenuto del feedback | Sì | 1 (alta) |
| 1.5 | Frequenza e non invasività | Sì | 1 (alta) |
| 1.6 | Promozione della funzionalità | No | 2 (media) |
| 1.7 | Tracciamenti analytics | Sì | 2 (media) |

### 1.1 Perimetro di applicazione

Tutti i clienti con un contratto di home banking abilitato alle disposizioni di pagamento. Restano esclusi gli altri canali (filiale, contact center).

> [!IMPORTANT]
> L'analisi tecnica (v1.1) restringe il perimetro di questa fase al **solo canale App** (modulo mobile, contesto `/appws`). Il canale Web è fuori perimetro e non va toccato.

### 1.2 Richiesta di feedback dopo una disposizione

Al termine di una disposizione di pagamento l'App propone una richiesta di feedback rapida (voto sintetico, commento libero facoltativo, etichette predefinite) **solo se** l'operazione appena eseguita rientra in una campagna di rilevazione attiva in quel momento.

Se nessuna campagna attiva copre quella tipologia di operazione, la richiesta non viene proposta.

Clientela: Retail e Corporate.

### 1.3 Gestione delle campagne di rilevazione

Le campagne sono definite dal Business e individuano:

- il periodo di validità (data inizio e data fine);
- le tipologie di operazione oggetto della rilevazione (per esempio bonifici, bonifici ricorrenti).

Più campagne possono essere attive contemporaneamente, anche su tipologie diverse.

Creazione, modifica e disattivazione delle campagne sono gestite centralmente su richiesta: in questa fase **non** è previsto un cruscotto di autogestione per il Business.

### 1.4 Contenuto del feedback

Per l'operazione appena eseguita il cliente può esprimere:

- un voto sintetico sull'esperienza;
- un commento libero facoltativo;
- una o più etichette predefinite (per esempio "operazione semplice", "lenta", "poco chiara").

Il feedback deve essere sempre riconducibile all'operazione a cui si riferisce **e alla campagna** nel cui ambito è stato raccolto.

### 1.5 Frequenza e non invasività

La richiesta rispetta una frequenza minima, espressa in numero di giorni e in numero di operazioni dall'ultima richiesta. I valori sono decisi dal Business e devono essere **configurabili senza rilascio applicativo**.

### 1.6 Promozione della funzionalità

Valutare in fase di design un badge "Novità" al primo utilizzo, come per le altre novità dell'App.

### 1.7 Tracciamenti analytics

Tracciare apertura della richiesta di feedback, invio ed eventuale abbandono. La specifica di dettaglio dei tracciamenti arriverà in seguito (fuori dal perimetro del back end).

## 4. Requisiti non funzionali

| ID | Requisito | Obbligatorio | Priorità |
|---|---|---|---|
| RNF 1.1 | Tempestività: il cliente vede la richiesta di feedback senza percepire ritardi rispetto alla fine dell'operazione di pagamento | Sì | Alta |
| RNF 1.2 | Continuità: l'eventuale indisponibilità del servizio di feedback non deve bloccare, rallentare o compromettere la disposizione di pagamento | Sì | Alta |

## 5. Impatti su altri uffici

| Ufficio | Impatto |
|---|---|
| Contact Center | gestione delle segnalazioni dei clienti sulla nuova richiesta di feedback, FAQ dedicate |
| Marketing / Analytics | criteri di analisi periodica dei feedback raccolti nelle campagne e soglie di attenzione |

## 6. Test e rilascio

- Test funzionale end-to-end sul flusso di disposizione con richiesta di feedback, sia con **campagna attiva** sia con **campagna assente o scaduta** per la tipologia di operazione provata.
- In collaudo serve almeno una disposizione di prova per ogni tipologia di operazione coperta da una campagna.

## 7. Vincoli

- Nessuna nuova dipendenza esterna.
- Nessun rallentamento percepibile nel flusso di disposizione.
- Dati: si introduce un nuovo dato raccolto dal cliente e un criterio di idoneità basato su campagne a tempo; nessun impatto sui sistemi sorgente esistenti.

## Verifica nel workshop

Il requisito si implementa nel [Lab J7-6](../../labs/java7-rad/06-lab-integrato-campagne.md). I test di accettazione sono descritti nella sezione "Contratto per i test di accettazione" dell'[analisi tecnica](FR-J7-01-analisi-tecnica.md).

**Windows (PowerShell)**

```powershell
PS> ./scripts/verifica-lab-j7.ps1 6
```

**Codespaces / Linux / macOS (bash)**

```bash
$ ./scripts/verifica-lab-j7.sh 6
```
