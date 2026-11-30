# Lab 1 · Capire il codebase

**Modulo del deck:** 2 · Capire il codebase (slide "Quale comando CLI per quale compito", "Nella sessione: contesto, modalità e comandi", "Modelli in Copilot") · **Durata:** 15' · **Livello:** principiante

## Cosa imparerai

- Dare a Copilot il contesto giusto con `@file` e `#numero`.
- Capire la differenza tra `!comando` (lo esegui tu) e un comando eseguito da Copilot (l'output entra nel contesto).
- Scegliere il modello e controllare quanto contesto stai usando.
- Creare le istruzioni del repository con `/init` e documentare l'architettura, rivedendo il diff prima del commit.

## Prima di iniziare

- [ ] Hai completato il [Lab 0](00-setup.md): la build mostra 5 test falliti e `/user` mostra il tuo account.
- [ ] Il terminale è aperto nella root del repository, sul branch `main` (`git status` lo conferma).
- [ ] Hai sotto mano la [cheatsheet](../corso/cheatsheet-copilot-cli.md) per scorciatoie e slash command.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione (`@file`, `!comando`, `/init`, `/diff`) | ✓ | ✓ |
| Selezione del modello `/model` | ✓ | ✓ solo modelli della regione con la policy di data residency |
| `#numero` per issue e PR | ✓ | non documentato |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md). Codespaces su GHE.com: [Feature overview for GitHub Enterprise Cloud with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency).

## Passi

### 1. Avvia la sessione

**Perché:** tutti i prompt di questo lab si scrivono dentro Copilot.

**Dove:** nel terminale, nella root del repository.

```powershell
PS> copilot
```

**Cosa dovresti vedere:** il prompt di Copilot pronto a ricevere testo. Se chiede di nuovo la fiducia nella cartella, scegli di procedere e ricordarla.

### 2. Porta un file nel contesto con `@`

**Perché:** con `@` seguito da un percorso Copilot legge proprio quel file prima di rispondere, invece di cercarlo da solo.

**Dove:** nel prompt di Copilot. Mentre scrivi dopo `@` compare un elenco di file: puoi sceglierlo con le frecce e `Invio`.

```text
> Spiega il flusso di un bonifico partendo da @src/main/java/it/workshop/banca/servizi/BonificoService.java:
  validazioni, calcolo della commissione, movimenti registrati. Usa un elenco numerato e cita i metodi.
```

Per andare a capo senza inviare usa `Shift+Enter` o `Alt+Enter`; se incolli il blocco intero va bene così. Poi prova con una cartella:

```text
> Quali dati dimostrativi carica l'applicazione? Guarda @src/main/resources/dati e riassumili in una tabella.
```

**Cosa dovresti vedere:** un elenco numerato che cita metodi di `BonificoService` e `CalcolatoreCommissioni`; poi una tabella con i conti e i movimenti dei file `conti.csv` e `movimenti.csv`.

### 3. Esegui i test con `!`

**Perché:** con `!` esegui un comando nella shell del tuo computer senza passare da Copilot. È veloce, ma Copilot non vede l'output.

**Dove:** nel prompt di Copilot.

```text
> !mvn -q test
```

**Cosa dovresti vedere:** l'output di Maven con i 5 test falliti del Lab 0, stampato direttamente nel terminale. Nessuna richiesta di permesso: il comando lo hai lanciato tu.

### 4. Fai eseguire i test a Copilot

**Perché:** quando è Copilot a eseguire un comando, l'output entra nel contesto e lui può ragionarci sopra.

**Dove:** nel prompt di Copilot.

```text
> Ci sono test che falliscono. Senza modificare file, esegui tu i test e per ciascun test fallito
  spiega quale regola di @docs/dominio.md viene violata.
```

**Cosa dovresti vedere:** una **richiesta di permesso** per eseguire `mvn`. Le opzioni sono: sì solo questa volta, sì per il resto della sessione, no (con la possibilità di dire a Copilot cosa fare). Scegli sì solo questa volta. Poi Copilot collega i 5 test falliti alle regole su soglia GIOVANI, arrotondamento `HALF_UP` e normalizzazione dell'IBAN.

> [!TIP]
> Se Copilot propone di correggere il codice, rispondi no alla richiesta di modifica oppure premi `Esc`, e ripeti: `Non modificare file: voglio solo la spiegazione.`

### 5. Porta una issue nel contesto con `#`

**Perché:** con `#` e un numero Copilot legge una issue o una pull request del tuo repository su GitHub.

**Dove:** nel prompt di Copilot. Usa `#` e il numero effettivo annotato nel Lab 0. Nell'esempio è #3 (vale se il trainer ha creato le issue nell'ordine convenzionale):

```text
> Riassumi #3 e indica i file da modificare per risolverla. Non modificare file.
```

Senza issue su GitHub usa il file equivalente:

```text
> Riassumi @docs/issues/BUG-103-iban-formattato.md e indica i file da modificare per risolverla. Non modificare file.
```

**Cosa dovresti vedere:** un riassunto del bug sull'IBAN con spazi o minuscole e almeno due file indicati: `IbanValidator.java` e `BonificoService.java`.

### 6. Controlla modello e contesto

**Perché:** il modello cambia qualità, velocità e costo; il contesto ha un limite.

**Dove:** nel prompt di Copilot.

```text
> /model
```

**Cosa dovresti vedere:** l'elenco dei modelli disponibili con il tuo piano e la policy della tua organizzazione. Scegli `auto` con le frecce e `Invio`, oppure `Esc` per lasciare il modello attuale. Poi:

```text
> /context
```

**Cosa dovresti vedere:** quanta parte della finestra di contesto stai usando.

**Parametri e alternative:** `/model` cambia modello nella conversazione corrente; `copilot --model auto` lo sceglie all'avvio di una nuova sessione. `@file` restringe il contesto a un riferimento preciso; `@cartella` è utile per esplorare, ma può portare più materiale. `/context` misura lo spazio usato, `/usage` il consumo: non sono la stessa cosa.

**Prova tu:** fai la stessa domanda prima senza riferimenti e poi con `@src/main/java/it/workshop/banca/servizi/BonificoService.java`. Confronta metodi e file citati, non solo la lunghezza della risposta.

### 7. Genera le istruzioni con `/init`

**Perché:** le istruzioni del repository sono regole che Copilot legge a ogni prompt.

**Dove:** nel prompt di Copilot.

```text
> /init
```

**Cosa dovresti vedere:** Copilot analizza il progetto e chiede il permesso di creare `.github/copilot-instructions.md`. Accetta. Il file contiene istruzioni generiche su build e struttura.

### 8. Completa le istruzioni con le regole del team

**Perché:** `/init` scrive istruzioni generiche; il valore sta nelle regole che aggiungi tu.

**Dove:** nel prompt di Copilot.

```text
> Aggiorna .github/copilot-instructions.md con queste regole: Java 8 (niente var, List.of, Optional.isEmpty),
  importi sempre BigDecimal con RoundingMode.HALF_UP, test JUnit 4 con nomi in italiano,
  dopo ogni modifica eseguire mvn -q test, non modificare il package legacy senza richiesta esplicita.
```

**Cosa dovresti vedere:** una richiesta di permesso per modificare il file e, dopo il sì, le cinque regole nel file. Aprilo e leggilo: deve essere corto e senza contraddizioni.

### 9. Documenta l'architettura

**Perché:** Copilot è utile anche per documentare codice esistente senza toccarlo.

**Dove:** nel prompt di Copilot.

```text
> Crea docs/ARCHITETTURA.md (massimo 60 righe): package e responsabilità, flusso del bonifico
  come diagramma Mermaid, dove sono le regole di dominio. Non modificare il codice.
```

**Cosa dovresti vedere:** il nuovo file `docs/ARCHITETTURA.md` con i package `model`, `repository`, `servizi`, `export`, `legacy` e `errori` e un blocco `mermaid`.

> [!NOTE]
> Le istruzioni del passo 8 chiedono di eseguire `mvn -q test` dopo ogni modifica: se Copilot chiede il permesso di lanciarlo, è il segno che le sta seguendo. Puoi accettare.

### 10. Rivedi il diff e fai il commit

**Perché:** prima di salvare controlli esattamente cosa è cambiato.

**Dove:** nel prompt di Copilot.

```text
> /diff
```

**Cosa dovresti vedere:** solo `.github/copilot-instructions.md` e `docs/ARCHITETTURA.md`. Scorri con le frecce, premi `c` per commentare una riga, `Esc` per uscire. Se un file `.java` risulta modificato, scrivi `/rewind` per annullare l'ultimo turno, oppure ripristina quel file con `!git restore PERCORSO-DEL-FILE`.

```text
> !git add -A && git commit -m "Istruzioni Copilot e documentazione architettura"
```

**Cosa dovresti vedere:** git conferma un commit con 2 file.

## Verifica finale

- [ ] `.github/copilot-instructions.md` contiene le regole su Java 8, BigDecimal, JUnit 4 e package legacy.
- [ ] `docs/ARCHITETTURA.md` esiste, è sotto le 60 righe e l'hai letto.
- [ ] Il commit c'è:
- [ ] Sai scegliere fra `@file`, `#numero`, `!comando` e una richiesta di esecuzione a Copilot.

```text
> !git log --oneline -1 --stat
```

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `#3` non trovato | issue non create o numerate diversamente | usa `@docs/issues/BUG-103-iban-formattato.md` |
| Copilot inizia a modificare codice | il prompt non vietava le modifiche | `Esc`, poi `/rewind`; ripeti il prompt con "Non modificare file" |
| `/init` dice che le istruzioni esistono già | file creato in un tentativo precedente | chiedi direttamente l'aggiornamento del passo 8 |
| `/model` non mostra il modello di un collega | piano o policy diversi (su GHE.com solo modelli della regione) | usa `auto` o un modello dell'elenco |
| `git commit` fallisce con "Please tell me who you are" | git senza nome ed email | `!git config --global user.name "Nome Cognome"` e `!git config --global user.email "tu@azienda.it"` |

## Se sei rimasto indietro

Il branch `soluzioni` contiene un esempio dei due file. Esci da Copilot con `/exit` e copiali:

```powershell
PS> git fetch origin
PS> git checkout origin/soluzioni -- .github/copilot-instructions.md docs/ARCHITETTURA.md
PS> git commit -m "Istruzioni Copilot e documentazione architettura (da soluzioni)"
```

## Per approfondire

- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Microsoft Learn: GitHub Copilot](https://learn.microsoft.com/en-us/training/paths/copilot/)
- [Microsoft Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

- Fai una domanda al volo che non entra nella cronologia: `/ask cosa fa Character.digit con radice 36?`
- Chiedi di aggiungere Javadoc a `CalcolatoreCommissioni` **senza cambiare il codice** e verifica con `/diff` che siano cambiati solo i commenti. Poi annulla con `/rewind` se non vuoi tenerli.
