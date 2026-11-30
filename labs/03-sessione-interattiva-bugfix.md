# Lab 3 · Sessione interattiva: bug, diff, rewind, resume

**Modulo del deck:** 4 · Sessione interattiva (slide "Nella sessione: contesto, modalità e comandi", "Esempio: una sessione di lavoro nel terminale", "Sessioni, worktree e collegamento con VS Code") · **Durata:** 25' · **Livello:** principiante

Bug: [BUG-101](../docs/issues/BUG-101-soglia-giovani.md) · [BUG-102](../docs/issues/BUG-102-arrotondamento-istantaneo.md) · [BUG-103](../docs/issues/BUG-103-iban-formattato.md)

## Cosa imparerai

- Correggere un bug partendo dal test che fallisce, senza modificare il test.
- Annullare una modifica indesiderata con `/rewind` e controllare il risultato con `git diff`.
- Fare domande a lato con `/ask`, uscire e riprendere una sessione con `--resume`.
- Usare il piano per una correzione che tocca più file.

## Prima di iniziare

- [ ] Hai completato il [Lab 2](02-plan-implement-verify-review.md) (o sei passato a `checkpoint/lab2`) e hai fatto il commit.
- [ ] Hai chiuso la sessione precedente con `/exit`.
- [ ] Ricordi i 5 test falliti del [Lab 0](00-setup.md): sono i bug di oggi.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| `/rewind`, `/ask`, `--resume`, `/compact` | ✓ | ✓ (funzioni della CLI GA) |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md). Codespaces su GHE.com: [Feature overview for GitHub Enterprise Cloud with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency).

## Passi

### 1. Crea il branch dei bug

**Perché:** i bug si correggono partendo da `main`, indipendentemente da FR-001.

**Dove:** nel terminale.

```powershell
PS> git switch main
PS> git switch -c fix/bug-101-103
```

**Cosa dovresti vedere:** `Switched to a new branch 'fix/bug-101-103'`.

### 2. Avvia la sessione `bugfix`

**Perché:** le darai un nome per riprenderla al passo 8.

**Dove:** nel terminale.

```powershell
PS> copilot -n bugfix
```

**Cosa dovresti vedere:** il prompt di Copilot. Comandi e scorciatoie di questo lab sono nella [cheatsheet](../corso/cheatsheet-copilot-cli.md).

### 3. Correggi BUG-101 partendo dal test

**Perché:** il test descrive il comportamento giusto; il codice deve adeguarsi, non il contrario.

**Dove:** nel prompt di Copilot.

```text
> Il test CalcolatoreCommissioniTest.ordinarioGiovaniGratuitoEsattamenteAllaSoglia fallisce
  (vedi @docs/issues/BUG-101-soglia-giovani.md). Trova la causa, correggi l'implementazione
  senza modificare il test, esegui solo CalcolatoreCommissioniTest e riassumi la modifica in 2 righe.
```

**Cosa dovresti vedere:** una richiesta di permesso per modificare `CalcolatoreCommissioni.java` (rispondi sì), poi una per eseguire `mvn` (sì per la sessione va bene). Il test di BUG-101 diventa verde; i due di BUG-102 falliscono ancora.

### 4. Controlla il diff

**Perché:** una correzione piccola deve avere un diff piccolo.

**Dove:** nel prompt di Copilot.

```text
> /diff
```

**Cosa dovresti vedere:** una sola riga cambiata in `CalcolatoreCommissioni.java`: il confronto con la soglia GIOVANI passa da `< 0` a `<= 0` (o equivalente). `Esc` per uscire. Se Copilot ha toccato il test, usa `/rewind` e ripeti il passo 3 ricordando il vincolo.

### 5. Torna indietro con `/rewind`

**Perché:** impari ad annullare un turno che non ti piace, file compresi.

**Dove:** nel prompt di Copilot. Chiedi apposta una modifica che non vuoi tenere:

```text
> Rinomina in inglese tutte le costanti di CalcolatoreCommissioni.
```

Rispondi sì alla richiesta di modifica, guarda il risultato con `/diff`, poi annulla:

```text
> /rewind
```

**Cosa dovresti vedere:** Copilot annulla l'ultimo turno e ripristina i file che quel turno aveva modificato. Se ti chiede cosa ripristinare, scegli conversazione **e** file. Controlla:

```text
> !git diff --stat
```

Il risultato deve essere simile a questo:

```text
 src/main/java/it/workshop/banca/servizi/CalcolatoreCommissioni.java | 2 +-
 1 file changed, 1 insertion(+), 1 deletion(-)
```

Deve restare solo la correzione di BUG-101.

> [!WARNING]
> `/rewind` ripristina i file, ma non annulla comandi già eseguiti (per esempio un commit). Se il file non è tornato com'era, `!git restore src/main/java/it/workshop/banca/servizi/CalcolatoreCommissioni.java` lo riporta all'ultimo commit: in quel caso perdi anche la correzione di BUG-101 e devi ripetere il passo 3.

### 6. Fai una domanda a lato con `/ask`

**Perché:** una domanda veloce che non entra nella cronologia della sessione e non la "sporca".

**Dove:** nel prompt di Copilot.

```text
> /ask Perché in Java non si usano i double per gli importi? Rispondi in 3 righe.
```

**Cosa dovresti vedere:** tre righe sugli errori di rappresentazione dei numeri binari in virgola mobile. La risposta non entra nella conversazione.

### 7. Correggi BUG-102

**Perché:** un bug di arrotondamento: serve una regola precisa nel prompt.

**Dove:** nel prompt di Copilot.

```text
> Correggi BUG-102 (@docs/issues/BUG-102-arrotondamento-istantaneo.md): calcolo solo con BigDecimal,
  RoundingMode.HALF_UP come da @docs/dominio.md, nessun double. Esegui CalcolatoreCommissioniTest.
```

**Cosa dovresti vedere:** nel diff sparisce il `double` (anche la costante `PERCENTUALE_ISTANTANEO` diventa `BigDecimal`) e `RoundingMode.DOWN` diventa `HALF_UP`. Tutti i test di `CalcolatoreCommissioniTest` sono verdi: commissioni 2,47 € su 1.234,56 € e 2,01 € su 1.002,50 €.

> [!TIP]
> Prompt di riserva se restano dei `double`: `Nel calcolo dell'istantaneo c'è ancora un double: sostituiscilo con BigDecimal e arrotonda una sola volta, al centesimo, con HALF_UP.`

### 8. Esci e riprendi la sessione

**Perché:** puoi chiudere il terminale e ripartire più tardi con tutta la conversazione.

**Dove:** prima nel prompt di Copilot, poi nel terminale.

```text
> /exit
```

```powershell
PS> copilot --resume=bugfix
```

```text
> Riassumi cosa abbiamo corretto finora e cosa manca.
```

**Cosa dovresti vedere:** Copilot ricorda BUG-101 e BUG-102 e indica che manca BUG-103.

**Parametri e alternative:** `--resume=bugfix` sceglie la sessione per nome; `--resume` senza valore apre il selettore; `--continue` riprende la più recente, che potrebbe essere un'altra. Riprendere la conversazione non annulla modifiche Git e non equivale a cambiare branch: controlla sempre `!git status`.

### 9. Pianifica BUG-103 su più file

**Perché:** BUG-103 tocca due classi. Correggere solo la validazione lascia un test rosso: il piano serve a non dimenticare nulla.

**Dove:** nel prompt di Copilot.

```text
> /plan Risolvi BUG-103 (@docs/issues/BUG-103-iban-formattato.md, oppure #3).
  La normalizzazione deve valere sia nella validazione sia nella ricerca del conto in BonificoService.
  Verifica: mvn -q test.
```

**Cosa dovresti vedere:** un piano che modifica `IbanValidator` **e** `BonificoService` (normalizzare l'IBAN prima di validarlo e prima di cercare il conto). Se manca `BonificoService`, scrivi: `Il piano deve normalizzare l'IBAN anche prima di cercare il conto ordinante in BonificoService.` Poi accetta il piano e consenti l'esecuzione di `mvn`.

### 10. Fai la review

**Perché:** un secondo sguardo sulle modifiche di tutto il lab.

**Dove:** nel prompt di Copilot.

```text
> /review
```

**Cosa dovresti vedere:** osservazioni su `CalcolatoreCommissioni`, `IbanValidator` e `BonificoService`, oppure nessun problema rilevante.

### 11. Verifica e fai il commit

**Perché:** chiudi il lab solo con tutti i test verdi.

**Dove:** nel terminale, poi nel prompt di Copilot.

```powershell
PS> mvn test
```

**Cosa dovresti vedere:** `BUILD SUCCESS` e nessun fallimento; i test dei requisiti FR-001/FR-002 restano saltati senza i rispettivi flag. Per far leggere l'esito anche a Copilot, chiedi `Esegui mvn test e distingui test eseguiti, falliti e saltati` invece di usare `!`. Poi:

```text
> !git add -A && git commit -m "Fix BUG-101, BUG-102, BUG-103"
```

## Verifica finale

- [ ] `mvn test` non ha test falliti e sai spiegare quelli ancora saltati.
- [ ] Il diff tocca solo `CalcolatoreCommissioni`, `IbanValidator` e `BonificoService`.
- [ ] Il commit è sul branch `fix/bug-101-103`:
- [ ] Sai riprendere la sessione per nome e distinguere `/rewind` da un ripristino Git.

```text
> !git log --oneline -1 --stat
```

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| resta rosso `BonificoServiceTest.accettaIbanOrdinanteFormattato` | normalizzato solo `IbanValidator` | chiedi di normalizzare l'IBAN anche nella ricerca del conto in `BonificoService` |
| Copilot ha modificato un test | vincolo non rispettato | `/rewind`, poi ripeti il prompt con "senza modificare il test" |
| `--resume=bugfix` non trova la sessione | nome diverso o sessione non salvata | `copilot --resume` senza nome e scegli dall'elenco, oppure `copilot --continue` |
| `istantaneoArrotondaMetaCentesimoPerEccesso` ancora rosso | arrotondamento fatto due volte o con `DOWN` | prompt di riserva del passo 7 |
| la risposta è lunghissima o fuori strada | contesto confuso | `Esc` per fermarla; `/compact` per riassumere la cronologia |

## Se sei rimasto indietro

Il branch `soluzioni` contiene le tre classi corrette. Esci da Copilot con `/exit` e copiale:

```powershell
PS> git fetch origin
PS> git checkout origin/soluzioni -- src/main/java/it/workshop/banca/servizi/CalcolatoreCommissioni.java src/main/java/it/workshop/banca/servizi/IbanValidator.java src/main/java/it/workshop/banca/servizi/BonificoService.java
PS> git commit -m "Fix BUG-101, BUG-102, BUG-103 (da soluzioni)"
```

## Per approfondire

- [Riferimento comandi e scorciatoie della CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Microsoft Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

- `/compact focus sui bug corretti` e poi `/context`: confronta l'uso del contesto prima e dopo.
- Chiedi una review mirata: `Rivedi le modifiche del branch e controlla che nessun importo usi double.`
- Committa i bug separatamente: chiedi a Copilot di proporre 3 commit e di eseguirli con il tuo permesso.
