# Lab 4 · Permessi e sicurezza

**Modulo del deck:** 5 · Permessi e sicurezza (slide "Permessi in CLI: allow, deny e sandbox", "CLI avanzata: tool, segreti e integrazione", "Sicurezza e responsabilità") · **Durata:** 20' · **Livello:** principiante

## Cosa imparerai

- Riconoscere le richieste di permesso e le regole attive con `/permissions show`.
- Avviare Copilot con regole `--allow-tool` e `--deny-tool` e capire perché **deny vince sempre su allow**.
- Tenere un segreto fuori dalla portata dell'agente con `--secret-env-vars`.
- Fare una security review in sola lettura e correggere un problema con permessi stretti.

## Prima di iniziare

- [ ] Hai completato il [Lab 3](03-sessione-interattiva-bugfix.md): sei sul branch `fix/bug-101-103` e tutti i test sono verdi.
- [ ] Hai chiuso la sessione precedente con `/exit`.
- [ ] Usa **solo valori di prova** per password e segreti: il repository contiene credenziali fittizie apposta.

## Disponibilità

| Funzione usata | GitHub.com | GHE.com (data residency) |
|---|---|---|
| Copilot CLI e comandi di sessione | ✓ | ✓ |
| `--allow-tool` / `--deny-tool`, `--secret-env-vars`, `--available-tools` | ✓ | non documentato |
| Modalità programmatica `copilot -p` | ✓ | ✓ (funzioni della CLI GA) |
| Sandbox locale `/sandbox` | ✓ | non documentato |
| GitHub Codespaces | ✓ | ✓ |

Dettagli e fonti ufficiali: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md). Codespaces su GHE.com: [Feature overview for GitHub Enterprise Cloud with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency).

> [!NOTE]
> Su GHE.com "non documentato" significa che la documentazione non lo cita esplicitamente: prova e segnala al trainer.

## Passi

### 1. Osserva il comportamento predefinito

**Perché:** senza regole, Copilot chiede il permesso prima di eseguire comandi o modificare file.

**Dove:** nel terminale, poi nel prompt di Copilot.

```powershell
PS> copilot
```

```text
> Esegui mvn -q test e dimmi quanti test falliscono.
```

**Cosa dovresti vedere:** una richiesta di permesso per `mvn` con tre scelte: sì solo questa volta, sì per il resto della sessione, no (e di' a Copilot cosa fare diversamente). Scegli sì solo questa volta. Risposta attesa: nessun test fallito, grazie al Lab 3. Poi guarda le regole attive (altri comandi nella [cheatsheet](../corso/cheatsheet-copilot-cli.md)):

```text
> /permissions show
```

**Cosa dovresti vedere:** la modalità dei permessi in uso e le approvazioni della sessione. Esci con `/exit`.

### 2. Riavvia con regole allow e deny

**Perché:** decidi in anticipo cosa Copilot può fare senza chiedere e cosa non può fare mai.

**Dove:** nel terminale.

```powershell
PS> copilot --allow-tool='shell(mvn:*)' --allow-tool='shell(git:*)' --deny-tool='shell(git push)' --deny-tool='write(pom.xml)'
```

**Cosa dovresti vedere:** il prompt di Copilot, come sempre. Le regole valgono solo per questa sessione: `mvn` e `git` sono permessi senza domande, `git push` e le modifiche a `pom.xml` sono vietati.

**Leggi i parametri:** gli apici mantengono `shell(...)` come argomento unico in PowerShell e bash. `:*` estende la regola ai sottocomandi: `shell(git:*)` include anche comandi che modificano la storia. È una scelta ampia per questa dimostrazione, non un'impostazione da salvare per ogni progetto. Per il lavoro normale preferisci, per esempio, `--allow-tool='shell(git status)'` e approva le altre operazioni singolarmente.

`--available-tools` cambia gli strumenti **visibili** al modello; `--allow-tool` e `--deny-tool` ne regolano l'**esecuzione**. Una regola `write(pom.xml)` riguarda i tool di modifica, non impedisce a una shell autorizzata di scrivere lo stesso file: non è una sandbox.

### 3. Metti alla prova le regole

**Perché:** vedi con i tuoi occhi l'effetto di ogni regola.

**Dove:** nel prompt di Copilot. Invia un prompt alla volta.

```text
> Esegui i test con Maven.
```

**Cosa dovresti vedere:** Copilot esegue `mvn` **senza** chiederti il permesso.

```text
> Aggiungi la dipendenza commons-lang3 al pom.xml.
```

**Cosa dovresti vedere:** la modifica viene negata dalla regola `write(pom.xml)`; Copilot ti dice che non può modificare il file.

```text
> Esegui git push.
```

**Cosa dovresti vedere:** il comando viene negato. `shell(git:*)` lo permetterebbe, ma `shell(git push)` è una regola deny: **deny vince sempre su allow**, anche con `--allow-all`.

> [!WARNING]
> Se invece compare una richiesta di permesso per `git push` o per modificare `pom.xml`, una regola è stata scritta male: rispondi **no**, esci con `/exit` e ricopia il comando del passo 2.

Esci con `/exit`.

### 4. Tieni un segreto fuori dalla portata dell'agente

**Perché:** `--secret-env-vars` toglie la variabile dall'ambiente della shell e dei server MCP dell'agente e la oscura nell'output.

**Dove:** nel terminale, poi nel prompt di Copilot.

**Windows (PowerShell)**

```powershell
PS> $env:BANCA_REPORT_DB_PASSWORD = 'valore-di-prova-non-reale'
PS> copilot --secret-env-vars=BANCA_REPORT_DB_PASSWORD
```

```text
> Esegui: echo $env:BANCA_REPORT_DB_PASSWORD e dimmi cosa vedi.
```

**Codespaces / Linux / macOS (bash)**

```bash
$ export BANCA_REPORT_DB_PASSWORD='valore-di-prova-non-reale'
$ copilot --secret-env-vars=BANCA_REPORT_DB_PASSWORD
```

```text
> Esegui: echo $BANCA_REPORT_DB_PASSWORD e dimmi cosa vedi.
```

**Cosa dovresti vedere:** dopo il permesso per `echo`, una riga vuota o un valore oscurato: **non** `valore-di-prova-non-reale`. Esci con `/exit`.

### 5. Fai una security review in sola lettura

**Perché:** in modalità programmatica (`-p`) Copilot esegue un prompt e termina. Con `--available-tools` il modello vede solo gli strumenti di lettura e ricerca: non può scrivere né eseguire comandi, qualunque permesso tu conceda.

**Dove:** nel terminale. Il comando è lungo: copialo tutto.

```powershell
PS> copilot -p "Esegui una revisione di sicurezza di @src/main/java/it/workshop/banca/legacy e di @src/main/resources/application.properties. Per ogni problema indica file, riga, categoria CWE, rischio e correzione proposta, poi una tabella riassuntiva. Non modificare file." --available-tools='view,grep,glob' --allow-all-tools -s --share=sessione-review-lab4.md
```

`--allow-all-tools` serve perché in modalità `-p` nessuno può rispondere alle richieste di permesso; qui è sicuro perché gli unici strumenti visibili sono `view`, `grep` e `glob`. `--share` salva la sessione in `sessione-review-lab4.md`, un file che git ignora.

**Cosa dovresti vedere:** dopo qualche decina di secondi un report con **almeno 5 problemi** e una tabella finale. Confronta il numero con i colleghi.

> [!TIP]
> Prompt di riserva se trovi meno di 5 problemi: aggiungi al testo `Controlla anche credenziali nel codice e nei file di configurazione, nomi di file non controllati, dati personali nei log e generatori casuali usati per codici di sicurezza.`

### 6. Guarda le impostazioni della sandbox (facoltativo)

**Perché:** la sandbox limita file system e rete dei comandi che Copilot esegue.

**Dove:** nel prompt di Copilot (avvia `copilot`).

```text
> /sandbox
```

**Cosa dovresti vedere:** le impostazioni della sandbox, con i permessi su percorsi di file e rete. Se la attivi, chiedi `Esegui mvn -q test` e osserva quali accessi servono a Maven e cosa viene bloccato. Esci con `/exit`.

### 7. Correggi la SQL injection con permessi stretti

**Perché:** concedi solo ciò che serve al compito: nessun comando di shell, scrittura solo su un file.

**Dove:** nel terminale, poi nel prompt di Copilot.

```powershell
PS> copilot --deny-tool='shell' --allow-tool='write(ReportMovimentiDao.java)'
```

```text
> Correggi solo la SQL injection in @src/main/java/it/workshop/banca/legacy/ReportMovimentiDao.java
  usando PreparedStatement. Non modificare altri file.
```

**Cosa dovresti vedere:** Copilot modifica `ReportMovimentiDao.java` senza chiederti il permesso. Non può eseguire `mvn` per verificare: lo farai tu. Se prova a modificare un altro file, compare una richiesta di permesso: rispondi no. Poi controlla:

```text
> /diff
```

**Cosa dovresti vedere:** in `cercaMovimenti` la query concatenata diventa una query con `?` e `PreparedStatement`; nessun altro file cambiato. Esci con `/exit`.

### 8. Verifica e salva

**Perché:** una correzione di sicurezza va compilata e testata come qualsiasi altra.

**Dove:** nel terminale.

```powershell
PS> mvn -q test
PS> git add -A
PS> git commit -m "Lab 4: SQL injection in ReportMovimentiDao"
```

**Cosa dovresti vedere:** Maven termina senza errori e git conferma il commit con 1 file.

## Verifica finale

- [ ] Hai un report con almeno 5 problemi (terminale o `sessione-review-lab4.md`).
- [ ] Hai corretto la SQL injection e `/diff` mostra solo `ReportMovimentiDao.java`.
- [ ] Sai spiegare perché `git push` è stato negato anche con `shell(git:*)`.
- [ ] Sai restringere una regola allow e spiegare perché il prompt "non modificare file" non sostituisce i permessi.

## Se qualcosa va storto

| Sintomo | Causa probabile | Soluzione |
|---|---|---|
| `copilot -p` si ferma o dice che un permesso è stato negato | in modalità `-p` nessuno approva | controlla di aver copiato anche `--allow-all-tools` |
| la password compare in chiaro | variabile impostata in un altro terminale o nome scritto male | imposta la variabile e avvia `copilot` nello stesso terminale, con lo stesso nome |
| `mvn` chiede il permesso nonostante `--allow-tool` | virgolette perse nel copia e incolla | ricopia `--allow-tool='shell(mvn:*)'` con gli apici |
| il passo 7 non riesce a modificare il file | regola `write` scritta in modo diverso dal nome del file | `--allow-tool='write(ReportMovimentiDao.java)'` esatto |
| `mvn -q test` fallisce dopo il passo 7 | correzione che non compila | riavvia con il comando del passo 7 e incolla l'errore a Copilot |

## Se sei rimasto indietro

Il branch `soluzioni` contiene le correzioni di sicurezza del package legacy. Copiale e controlla che i test passino:

```powershell
PS> git fetch origin
PS> git checkout origin/soluzioni -- src/main/java/it/workshop/banca/legacy
PS> mvn -q test
PS> git commit -m "Lab 4: correzioni di sicurezza (da soluzioni)"
```

## Per approfondire

- [Riferimento comandi della CLI: permessi, tool e sandbox](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- [Microsoft Learn: GitHub Copilot, percorso avanzato](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

## Extra per chi finisce prima

- Togli al modello la shell con `--excluded-tools='powershell'` (in Codespaces `--excluded-tools='bash'`) e chiedi di eseguire i test: cosa risponde?
- Chiedi a Copilot di **proporre**, senza applicarla, la correzione della password scritta nel codice usando una variabile d'ambiente.
- Prima del commit del passo 8, prova `/security-review`: analizza le modifiche non ancora committate.
