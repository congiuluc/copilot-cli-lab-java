# Lab 6 · Lab integrato: FR-002 dal piano alla pull request

**Modulo del deck:** 7 · Lab integrato e chiusura (slide "Prompt efficaci", "Sessioni, contesto e AI credits", "Plan, Autopilot e Fleet") · **Durata:** 25' · **Livello:** principiante

Requisito: [FR-002 · Esportazione CSV](../docs/richieste/FR-002-export-csv.md). I test di accettazione non dipendono da FR-001.

## Cosa imparerai

- Mettere insieme tutto il metodo: piano, implementazione, verifica, review, consegna.
- Lasciare lavorare Copilot in **autopilot** con un tetto di AI credits.
- Fare una review a due livelli: `/review` e il custom agent del Lab 5.
- Consegnare con un commit o una pull request e rileggere la sessione.

## Prima di iniziare

- [ ] Hai completato il [Lab 5](05-automazione-e-personalizzazione.md): sei sul branch `fix/bug-101-103` con le correzioni del Lab 3 e le personalizzazioni in `.github/`.
- [ ] Nessuna sessione di Copilot è aperta (`/exit`) e `git status` non mostra modifiche in sospeso.
- [ ] Hai letto i 7 criteri di accettazione di [FR-002](../docs/richieste/FR-002-export-csv.md).

> [!NOTE]
> Puoi partire anche da `main`: i 4 test di FR-002 passano lo stesso, ma `mvn -q test` mostrerà ancora i 5 test falliti del Lab 3 e l'agente `revisore-sicurezza` non ci sarà.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| Istruzioni, agenti, skill, hook, MCP nella CLI | ✓ | ✓ (funzioni della CLI GA) |
| Autopilot e `/autopilot ... --max-ai-credits` | ✓ | ✓ (funzioni della CLI GA) |
| `/pr` (pull request dalla CLI) | ✓ | non documentato |
| `/delegate` (cloud agent) | ✓ | ✓ |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md). Codespaces su GHE.com: [Feature overview for GitHub Enterprise Cloud with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency).

## Passi

### 1. Crea il branch

**Perché:** FR-002 è una nuova funzione: lavori su un ramo dedicato.

**Dove:** nel terminale.

```powershell
PS> git switch -c feature/fr-002-export-csv
```

**Cosa dovresti vedere:** `Switched to a new branch 'feature/fr-002-export-csv'`.

### 2. Avvia la sessione `fr-002`

**Perché:** una sessione con nome si riprende con `copilot --resume=fr-002`.

**Dove:** nel terminale.

```powershell
PS> copilot -n fr-002 --allow-tool='shell(mvn:*)' --max-ai-credits 20
```

**Cosa dovresti vedere:** il prompt di Copilot. Comandi e scorciatoie: [cheatsheet](../corso/cheatsheet-copilot-cli.md).

**Leggi i parametri:** `-n` dà un nome alla sessione; `--allow-tool='shell(mvn:*)'` autorizza Maven (compresa l'esecuzione di plugin del progetto, quindi solo su un repository fidato); `--max-ai-credits 20` imposta un limite morbido, non un budget economico rigido. Concorda il valore con il trainer. Se preferisci approvare ogni azione, ometti la regola allow e resta in modalità guidata al passo 4.

### 3. Chiedi un piano con il criterio di verifica

**Perché:** prompt = compito + vincoli + verifica. Il piano lo controlli tu prima di dare autonomia a Copilot.

**Dove:** nel prompt di Copilot.

```text
> /plan Implementa FR-002 (@docs/richieste/FR-002-export-csv.md) in
  @src/main/java/it/workshop/banca/export/EsportatoreCsvEstratto.java.
  Rispetta le istruzioni del repository. Verifica: mvn -q test "-Dlab6=true" "-Dtest=EsportatoreCsvEstrattoTest", poi mvn -q test.
```

**Cosa dovresti vedere:** un piano che copre virgola decimale, **nessun separatore delle migliaia**, virgolette per descrizioni con `;`, `"` o a capo (RFC 4180), `\n` anche dopo l'ultima riga, `IllegalArgumentException` per `esporta(null)`. Se manca un punto, scrivilo in un messaggio:

```text
> Nel piano manca il criterio 3: importi con virgola decimale e senza separatore delle migliaia,
  per esempio 1234567,80. Aggiorna il piano.
```

Non accettare ancora il piano: passa al passo 4.

### 4. Lascia lavorare l'autopilot con un tetto di spesa

**Perché:** in **autopilot** Copilot continua da solo fino all'obiettivo; il tetto di AI credits limita il costo.

**Dove:** nel prompt di Copilot.

```text
> /autopilot Implementa il piano e fai passare i test di FR-002 --max-ai-credits 20
```

**Cosa dovresti vedere:** Copilot modifica `EsportatoreCsvEstratto.java`, esegue i test autorizzati e prova a correggere i fallimenti. In autopilot le richieste di tool che richiederebbero approvazione possono essere negate: se manca un permesso, torna in standard e approva solo l'azione necessaria. Non aggiungere `--allow-all` per sbloccare tutto.

**Alternativa guidata:** accetta il piano scegliendo l'implementazione in modalità standard, oppure torna in standard con `Shift+Tab` e scrivi `Implementa il piano, fermati dopo i test e mostrami il diff`. L'obiettivo e i criteri di verifica restano gli stessi; cambia il controllo sui turni, non la responsabilità della review.

> [!TIP]
> Vuoi fermarlo? Premi `Esc` (due volte interrompe il turno). Per tornare alla modalità guidata premi `Shift+Tab` fino alla modalità standard. Se il risultato non ti piace, `/rewind` annulla l'ultimo turno e ripristina i file.

### 5. Verifica con i test

**Perché:** decidono i test, non l'autopilot.

**Dove:** nel terminale (apri un secondo terminale nella stessa cartella).

```powershell
PS> mvn test "-Dlab6=true" "-Dtest=EsportatoreCsvEstrattoTest"
PS> mvn -q test
```

**Cosa dovresti vedere:** i **4 test** di `EsportatoreCsvEstrattoTest` eseguiti e verdi; poi `mvn -q test` senza test falliti. `-Dlab6=true` abilita l'accettazione di FR-002, `-Dtest=...` seleziona la classe; il secondo comando controlla le regressioni nella suite base.

Se un test fallisce, dai a Copilot il nome:

```text
> Il test EsportatoreCsvEstrattoTest.importiSenzaSeparatoreDelleMigliaia fallisce. Trova la causa
  confrontando il codice con @docs/richieste/FR-002-export-csv.md. Non modificare il test.
```

### 6. Fai la review a due livelli

**Perché:** prima l'agente di code review generico, poi il tuo agente di sicurezza in sola lettura.

**Dove:** nel prompt di Copilot, poi nel secondo terminale.

```text
> /review
```

**Cosa dovresti vedere:** osservazioni su `EsportatoreCsvEstratto`, oppure nessun problema rilevante. Poi nel secondo terminale:

```powershell
PS> copilot --agent revisore-sicurezza -p "Rivedi src/main/java/it/workshop/banca/export/EsportatoreCsvEstratto.java e segnala solo problemi reali." --allow-all-tools -s
```

**Cosa dovresti vedere:** un breve report con tabella finale. L'agente può solo leggere e cercare (`tools: ["read", "search"]`), per questo `--allow-all-tools` non gli permette di modificare file.

### 7. Consegna: commit e pull request

**Perché:** il lavoro è finito solo quando è condiviso.

**Dove:** nel prompt di Copilot.

```text
> !git add -A && git commit -m "FR-002: esportazione CSV dell'estratto conto"
```

**Cosa dovresti vedere:** git conferma il commit. Senza repository su GitHub **fermati qui**. Con GitHub, pubblica il branch e apri la pull request:

```text
> !git push -u origin feature/fr-002-export-csv
```

```text
> /pr
```

**Cosa dovresti vedere:** Copilot lavora sulle pull request del branch corrente; se propone di crearne una, conferma e controlla che la descrizione segua `.github/pull_request_template.md`. In alternativa apri la pull request dalla pagina del repository su GitHub.

### 8. Salva e rileggi la sessione

**Perché:** rileggere la sessione ti mostra dove hai perso tempo e crediti.

**Dove:** nel prompt di Copilot.

```text
> /usage
```

```text
> /share
```

**Cosa dovresti vedere:** con `/usage` le statistiche della sessione; con `/share` la scelta del formato: scegli il file Markdown e, se chiede un nome, usa `sessione-fr-002.md` (git lo ignora). Rileggi: quanti turni, quante correzioni, quanti crediti?

## Verifica finale

- [ ] Il comando mirato mostra 4 test verdi, non saltati.
- [ ] `mvn -q test` non ha test falliti.
- [ ] Hai fatto `/review` e la review con `revisore-sicurezza`.
- [ ] Hai una pull request oppure un commit su `feature/fr-002-export-csv`.

```powershell
PS> mvn test "-Dlab6=true" "-Dtest=EsportatoreCsvEstrattoTest"
```

**Prova tu:** spiega quando preferiresti il flusso guidato all'autopilot e confronta `/usage` con un collega. Non avviare una seconda implementazione sullo stesso file solo per misurare il consumo.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| fallisce `importiSenzaSeparatoreDelleMigliaia` | importi formattati con il punto delle migliaia | chiedi di applicare il criterio 3 di FR-002 |
| fallisce `esportaLEstrattoNelFormatoConcordato` | virgolette RFC 4180 o `\n` finale mancanti | chiedi di applicare i criteri 4 e 6 |
| `mvn -q test` mostra 5 test falliti | branch creato da `main` senza le correzioni del Lab 3 | segui "Se sei rimasto indietro" del [Lab 3](03-sessione-interattiva-bugfix.md) |
| `--agent revisore-sicurezza` non trovato | manca `.github/agents/revisore-sicurezza.agent.md` | rifai il passo 4 del [Lab 5](05-automazione-e-personalizzazione.md) |
| `git push` o `/pr` falliscono | repository non su GitHub o permessi mancanti | fermati al commit |
| l'autopilot si ferma prima della fine | tetto di AI credits raggiunto | controlla con `/usage`, poi continua in modalità standard |

## Se sei rimasto indietro

Il branch `soluzioni` contiene FR-002 completa. Copia la classe e verifica:

```powershell
PS> git fetch origin
PS> git checkout origin/soluzioni -- src/main/java/it/workshop/banca/export/EsportatoreCsvEstratto.java
PS> git commit -m "FR-002 (da soluzioni)"
```

Poi esegui il comando Maven mirato del passo 5.

## Per approfondire

- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Microsoft Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

- `/delegate Aggiungi alla CLI demo il comando "estratto <iban> <dal> <al>" che stampa il CSV usando EstrattoContoService ed EsportatoreCsvEstratto`: Copilot cloud agent apre una pull request. Serve il repository su GitHub con la policy "Copilot in the cloud". Il comando usa FR-001, che su questo branch non c'è: il cloud agent dovrà tenerne conto.
- `/fleet` su due attività indipendenti: Javadoc del package `export` e test per `CaricatoreDatiCsv`.
