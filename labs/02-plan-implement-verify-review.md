# Lab 2 · Plan → Implement → Verify → Review (FR-001)

**Modulo del deck:** 3 · Metodo di lavoro (slide "Come lavora un agente", "Il workflow: Plan → Implement → Verify → Review", "Esempi: prompt per l'agente con verifica") · **Durata:** 20' · **Livello:** principiante

Requisito: [FR-001 · Estratto conto per periodo](../docs/richieste/FR-001-estratto-conto.md)

## Cosa imparerai

- Chiedere un piano con `/plan` e correggerlo **prima** che Copilot scriva codice.
- Far implementare il piano approvando le richieste di permesso una alla volta.
- Verificare il risultato con i test di accettazione e aggiungere due test JUnit tuoi.
- Rivedere le modifiche con `/diff` e `/review` prima del commit.

## Prima di iniziare

- [ ] Hai completato il [Lab 1](01-capire-il-codebase.md): il commit con le istruzioni è su `main`.
- [ ] Hai chiuso la sessione precedente con `/exit`.
- [ ] Il terminale è nella root del repository e `git status` non mostra modifiche in sospeso.
- [ ] Hai letto i criteri di accettazione di [FR-001](../docs/richieste/FR-001-estratto-conto.md), in particolare il 4 e il 5.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| `/plan`, `/diff`, `/review`, sessioni con nome | ✓ | ✓ (funzioni della CLI GA) |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md). Codespaces su GHE.com: [Feature overview for GitHub Enterprise Cloud with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency).

## Passi

### 1. Crea il branch

**Perché:** lavori su un ramo separato, così `main` resta pulito.

**Dove:** nel terminale.

```powershell
PS> git switch -c feature/fr-001-estratto
```

**Cosa dovresti vedere:** `Switched to a new branch 'feature/fr-001-estratto'`.

### 2. Avvia una sessione con nome

**Perché:** con un nome ritrovi facilmente la sessione più tardi (`copilot --resume=fr-001`).

**Dove:** nel terminale.

```powershell
PS> copilot -n fr-001
```

**Cosa dovresti vedere:** il prompt di Copilot, come nel Lab 0. Il nome ti servirà per riprendere la sessione se la chiudi.

**Parametri e alternative:** `-n` equivale a `--name`; il nome identifica la conversazione, **non** crea un branch Git. `copilot --plan -n fr-001` apre direttamente in plan mode; `/plan` permette invece di entrarci durante una conversazione già avviata.

### 3. Chiedi un piano con `/plan`

**Perché:** in **plan mode** Copilot analizza e propone i passi senza modificare file. Correggere un piano costa meno che correggere codice.

**Dove:** nel prompt di Copilot. Scorciatoie e comandi: [cheatsheet](../corso/cheatsheet-copilot-cli.md).

```text
> /plan Implementa FR-001 descritta in @docs/richieste/FR-001-estratto-conto.md nel metodo genera di
  @src/main/java/it/workshop/banca/servizi/EstrattoContoService.java.
  Vincoli: Java 8, solo BigDecimal, nessuna nuova dipendenza, non modificare EstrattoConto né i test esistenti.
  Verifica: mvn -q test "-Dlab2=true" "-Dtest=EstrattoContoServiceTest".
```

**Cosa dovresti vedere:** Copilot legge i file (può chiedere il permesso) e a volte ti fa una domanda di chiarimento: rispondi in una riga. Alla fine mostra un piano numerato e ti chiede come procedere, per esempio accettarlo e implementarlo oppure continuare a modificarlo. **Non accettare ancora.**

> [!TIP]
> Il plan mode si attiva anche con `Shift+Tab`, che cicla standard → plan → autopilot. La modalità corrente è indicata vicino al prompt.

### 4. Controlla il piano prima di approvarlo

**Perché:** è qui che si scoprono gli errori tipici del modello.

**Dove:** nel prompt di Copilot.

Il piano deve:

- ricostruire il **saldo iniziale a ritroso**: saldo attuale meno i movimenti con data ≥ `dal`, **compresi quelli successivi al periodo**;
- ordinare per **data e poi per id**;
- gestire il limite di **366 giorni**, il periodo invertito e il conto inesistente (`CONTO_NON_TROVATO`).

Se manca qualcosa, correggi il piano con un messaggio, non con il codice. Prompt di riserva:

```text
> Nel piano manca il criterio 5: il saldo iniziale è il saldo attuale meno la somma di TUTTI
  i movimenti con data >= dal, anche quelli successivi ad al. Aggiorna il piano.
```

```text
> Aggiungi al piano l'ordinamento per data crescente e, a parità di data, per id crescente.
```

**Cosa dovresti vedere:** un piano aggiornato che copre i tre punti.

### 5. Approva il piano e lascia implementare

**Perché:** ora Copilot scrive il codice seguendo il piano che hai controllato.

**Dove:** nel prompt di Copilot.

Accetta il piano dal menu. Se il menu non compare, premi `Shift+Tab` fino alla modalità standard e scrivi:

```text
> Implementa il piano.
```

**Cosa dovresti vedere:** una richiesta di permesso per modificare `EstrattoContoService.java` (rispondi sì) e poi una per eseguire `mvn` (puoi scegliere sì per la sessione). Copilot riporta l'esito dei test.

> [!IMPORTANT]
> Se Copilot vuole modificare `EstrattoConto.java` o un file di test, rispondi **no** e ricordagli il vincolo. Se una modifica è già stata applicata, `/rewind` annulla l'ultimo turno e ripristina i file.

### 6. Verifica con un comando Maven mirato

**Perché:** il giudizio finale lo danno i test, non la risposta di Copilot.

**Dove:** nel terminale (apri un secondo terminale oppure usa `!` dentro Copilot).

```powershell
PS> mvn test "-Dlab2=true" "-Dtest=EstrattoContoServiceTest"
```

**Cosa dovresti vedere:** **7 test eseguiti**, nessun fallimento e nessun test saltato in `EstrattoContoServiceTest`, con `BUILD SUCCESS`. Le virgolette funzionano anche in bash.

**Leggi i parametri:** `-Dlab2=true` attiva i test di questo requisito; `-Dtest=...` seleziona la classe. Senza il primo parametro una build verde può nascondere test saltati; senza il secondo ritrovi anche i bug non ancora corretti del Lab 3. `-q` è facoltativo: toglilo quando vuoi leggere il riepilogo.

Se qualcosa fallisce, dai a Copilot **il nome del test**:

```text
> Il test EstrattoContoServiceTest.estrattoDelMeseDiMarzo fallisce. Trova la causa confrontando
  il codice con i criteri di @docs/richieste/FR-001-estratto-conto.md. Non modificare il test.
```

### 7. Aggiungi due test tuoi

**Perché:** i test di accettazione non coprono tutto; Copilot ti aiuta a scrivere i casi limite.

**Dove:** nel prompt di Copilot.

```text
> Aggiungi src/test/java/it/workshop/banca/servizi/EstrattoContoServiceCasiLimiteTest.java con due casi
  non coperti: i movimenti di altri conti vengono ignorati; un movimento nel giorno "al" è incluso.
  Usa JUnit 4 e AssertImporti.assertImporto. Esegui i test e riporta il risultato.
```

**Cosa dovresti vedere:** il nuovo file con 2 metodi `@Test` dai nomi in italiano e l'esito dei test verde.

### 8. Rivedi con `/diff` e `/review`

**Perché:** leggi tu ogni riga, poi chiedi un secondo parere all'agente di code review.

**Dove:** nel prompt di Copilot.

```text
> /diff
```

**Cosa dovresti vedere:** solo `EstrattoContoService.java` e il nuovo `EstrattoContoServiceCasiLimiteTest.java`. Frecce per scorrere, `Esc` per uscire. Poi:

```text
> /review
```

**Cosa dovresti vedere:** un elenco di osservazioni, oppure nessun problema rilevante. Valuta tu cosa accettare.

### 9. Fai il commit

**Perché:** salvi FR-001 sul branch.

**Dove:** nel prompt di Copilot.

```text
> !git add -A && git commit -m "FR-001: estratto conto per periodo"
```

**Cosa dovresti vedere:** git conferma un commit con 2 file.

## Verifica finale

- [ ] Il comando del passo 6 mostra 7 test verdi, non saltati.
- [ ] `EstrattoContoServiceCasiLimiteTest` ha almeno 2 test verdi.
- [ ] Il diff tocca solo i file attesi ed è nel commit.

```powershell
PS> mvn test "-Dlab2=true" "-Dtest=EstrattoContoServiceTest,EstrattoContoServiceCasiLimiteTest"
```

**Prova tu:** spiega perché qui vengono selezionate **due** classi e perché il solo `BUILD SUCCESS` non dimostra che i test di accettazione siano stati eseguiti.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| falliscono `estrattoDelMeseDiMarzo` e `periodoSenzaMovimenti` | saldo iniziale calcolato senza i movimenti successivi al periodo | chiedi di applicare il criterio 5 di FR-001 |
| fallisce `movimentiOrdinatiPerDataEPoiPerId` | ordinamento solo per data | chiedi di ordinare per data e poi per id |
| i test risultano saltati | manca `-Dlab2=true` o le virgolette in PowerShell | ripeti il comando del passo 6 con entrambi gli argomenti `-D` tra virgolette |
| Copilot ha modificato un test o `EstrattoConto` | vincolo ignorato | `/rewind`, oppure `!git restore PERCORSO-DEL-FILE` |
| Copilot si blocca o va fuori strada | piano poco chiaro | `Esc` per fermarlo, poi riformula con compito, vincoli e verifica |

## Se sei rimasto indietro

Il branch `checkpoint/lab2` contiene `main` con FR-001 già pronta. Salva o scarta le modifiche in corso, poi:

```powershell
PS> git fetch origin
PS> git switch checkpoint/lab2
```

## Per approfondire

- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Microsoft Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

- Chiedi a Copilot di confrontare la sua implementazione con il criterio 5 di FR-001 e di spiegare perché il saldo iniziale non si calcola sommando dall'apertura del conto.
- Prova `copilot --plan --mode autopilot` su un compito piccolo, per esempio un `toString` più leggibile in `EstrattoConto` su un branch di prova, e confronta con il flusso guidato. In autopilot il piano viene approvato e implementato senza fermarsi.
