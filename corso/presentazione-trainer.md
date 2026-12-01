<!-- slide: titolo -->
# GitHub Copilot CLI per sviluppatori Java e React

Corso pratico di 4 ore · tre percorsi: **Java 8 dal terminale**, **Java 7 legacy con RAD** e **React dal terminale**

Presentazione per il trainer · usa <kbd>N</kbd> per le note, <kbd>S</kbd> per la vista relatore, <kbd>?</kbd> per i comandi

Note:
**Prima di iniziare (15 minuti prima):**

- controlla che i partecipanti abbiano accesso al repository e la policy Copilot CLI abilitata;
- apri la vista relatore (tasto **S**) sul tuo schermo e lascia questa finestra sul proiettore;
- tieni aperta la [guida del trainer](../TRAINER.md) con tempi e soluzioni (non è pubblicata sul sito).

Presentati e chiedi chi usa RAD e chi lavora già da terminale: ti serve per bilanciare i percorsi; chiedi anche chi lavora sul front-end React.

---

## Agenda

| Ora | Modulo | Formato |
|---|---|---|
| 0:00 | 1 · Fondamenti e setup | teoria + demo |
| 0:20 | 2 · Capire il codebase | demo |
| 0:45 | 3 · Metodo di lavoro | demo + esercizio |
| 1:20 | *Pausa* | 10 minuti |
| 1:30 | 4 · Sessione interattiva | demo + lab |
| 2:10 | 5 · Permessi e sicurezza | demo + lab |
| 2:40 | *Pausa* | 10 minuti |
| 2:50 | 6 · Automazione e personalizzazione | demo + lab |
| 3:25 | 7 · Lab integrato e chiusura | pratica |

Note:
Il ritmo è teoria breve → demo → lab. Se un modulo sfora, recupera accorciando la demo del modulo successivo, **non** il lab: i partecipanti imparano facendo.

---

## Tre percorsi, stesso metodo

<div class="schede">
<a class="scheda" href="../labs/README.md"><span class="icona">☕</span><strong>Percorso A · Java 8</strong><span>Progetto Maven "Banca Demo" dal terminale: codice, piano, bug, permessi, automazione, pull request.</span></a>
<a class="scheda" href="../labs/java7-rad/README.md"><span class="icona">🏛️</span><strong>Percorso B · Java 7 con RAD</strong><span>Modulo legacy Java EE 6 "Feedback distinta": pattern Bean → BO → DAO, configurazione per ambiente.</span></a>
<a class="scheda" href="../labs/react/README.md"><span class="icona">⚛️</span><strong>Percorso C · React</strong><span>Front-end "Banca Demo Web" in React + TypeScript: bug di React, accessibilità, sicurezza del front-end, verifica nel browser.</span></a>
</div>

- Ogni modulo ha **un lab per percorso**: stesso tema, codice diverso.
- Ambiente: Windows con la CLI installata **oppure** GitHub Codespaces già pronto.

Note:
Fai scegliere il percorso adesso e annotalo. Il percorso B è pensato per chi usa IBM RAD ogni giorno: Copilot lavora sugli stessi file del disco, RAD resta l'IDE. Il percorso C serve a chi lavora sul front-end: serve Node 22 (o Codespaces) e i comandi sono `npm`.

Chi non ha l'ambiente pronto usa Codespaces: niente da installare.

---

## Che cosa porterete a casa

- Usare Copilot CLI **accanto** all'IDE, sul codice vero.
- Un metodo ripetibile: **Plan → Implement → Verify → Review**.
- Il controllo dell'agente: permessi, sola lettura, hook, rewind.
- Automazione e personalizzazione per il team.

> Scegliete sempre **lo strumento meno autonomo che basta** per il compito.

Note:
Questa è la frase che deve restare. Tornaci in ogni modulo: sola lettura quando basta, plan prima di modificare, autopilot solo con permessi limitati e tetto di crediti.

---

## Prima di partire

- Account GitHub con licenza Copilot e policy **Copilot CLI** abilitata dall'organizzazione.
- Windows: PowerShell, JDK, Maven, Git e la CLI installata; **oppure** un codespace del repository.
- Percorso B: IBM RAD con il workspace del modulo `java7-rad`.
- Il sito del corso aperto: moduli, lab e [cheatsheet](cheatsheet-copilot-cli.md).

Note:
Se qualcuno non ha la policy abilitata non si risolve in aula: fallo lavorare in coppia con un collega. Proxy e installazioni seguono le procedure IT del cliente.

---

<!-- slide: sezione -->
# 1 · Fondamenti e setup

0:00 – 0:20 · teoria + demo

---

## Che cos'è Copilot CLI

| Caratteristica | Che cosa significa per voi |
|---|---|
| **Accanto al vostro IDE** | lavora nel terminale; RAD resta l'ambiente di sviluppo |
| **Agente nel repository** | legge il codice, modifica file, esegue build e test |
| **Automazione** | `copilot -p` per script, CI e strumenti esterni dell'IDE |
| **Controllo esplicito** | permessi, regole allow/deny, `/diff`, `/review`, `/rewind` |

Note:
Differenza chiave rispetto alla chat nell'IDE: è un **agente**. Non si limita a rispondere: cerca, modifica, esegue comandi e verifica, chiedendo il permesso. Per questo metà del corso parla di controllo.

---

## Parole nuove

- **Agente**: legge, modifica ed esegue comandi, chiedendo il permesso.
- **Sessione**: la conversazione nel terminale; ha una cronologia e si può riprendere.
- **Cartella attendibile**: al primo avvio la CLI chiede se vi fidate dei file; serve per istruzioni, hook, skill e MCP.
- **Policy Copilot CLI**: l'organizzazione consente (o no) l'uso della CLI.

---

## Setup in 4 passi

1. **Ambiente**: `winget install GitHub.Copilot` oppure Codespaces (niente da installare).
2. **Accesso**: `copilot login`; in Codespaces flusso *device code*; GHE.com con `--host https://SUBDOMAIN.ghe.com`.
3. **Avvio dalla root del repository**: `copilot`, poi rispondete sulla fiducia nella cartella.
4. **Verifica**: descrizione del progetto senza modificare file, poi `/user` e `/version`.

```text
> Descrivi in 5 righe a cosa serve questo progetto, come si compila e come si lanciano i test. Non modificare file.
```

Note:
**Demo (3 minuti):** avvia `copilot` dalla root, rispondi alla domanda sulla fiducia, esegui il prompt e mostra `/user`.

Evidenzia "Non modificare file": è una richiesta, non una garanzia. La garanzia arriva nel modulo 2 con `--available-tools`.

---

## Da quale cartella si parte

- **Root del repository**: istruzioni, agenti, skill e hook caricati; tutto il codice è leggibile.
- **Sottocartella**: istruzioni trovate, ma accesso ai file limitato alla sottocartella.
- **Cartella contenitore non Git**: si carica solo il suo `AGENTS.md`, niente `.github/instructions`, hook, agenti e skill.

> [!NOTE]
> Percorso B: le istruzioni private stanno **fuori** dal repository, caricate con `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` e `--add-dir`.

Note:
Errore tipico in RAD: aprire il terminale nella cartella del workspace invece che nella root del repository. Lo strumento esterno del Lab J7-5 lo evita.

---

## Prima di inviare codice di lavoro a un modello

- **Policy aziendali**: l'organizzazione può limitare agenti, modelli, MCP e strumenti; si rispettano le esclusioni di contenuto.
- **Uso e costi**: ogni interazione consuma AI credits in base a token e modello.
- **Data residency** (GHE.com): solo modelli certificati per la regione, +10% di AI credits.

> [!IMPORTANT]
> Installazione, aggiornamenti e accesso seguono le procedure IT, incluso il proxy.

---

<!-- slide: lab -->
## Lab 0 · Setup e primo avvio

<div class="schede">
<a class="scheda" href="../labs/00-setup.md"><span class="icona">☕</span><strong>A · Setup e primo avvio</strong><span>10 minuti</span></a>
<a class="scheda" href="../labs/java7-rad/00-ambiente-rad.md"><span class="icona">🏛️</span><strong>B · J7-0 Ambiente: RAD, Copilot CLI e cartella privata</strong><span>15 minuti</span></a>
<a class="scheda" href="../labs/react/00-setup.md"><span class="icona">⚛️</span><strong>C · R-0 Setup e primo avvio</strong><span>15 minuti</span></a>
</div>

Obiettivo: CLI avviata dalla root, accesso verificato, primo prompt in sola lettura.

Note:
Gira tra i banchi: i problemi tipici sono policy non abilitata, proxy e avvio dalla cartella sbagliata. Nel percorso B controlla che la cartella privata sia fuori dal repository e che RAD aggiorni i file (F5 o *Refresh using native hooks or polling*).

---

<!-- slide: sezione -->
# 2 · Capire il codebase

0:20 – 0:45 · demo

---

## Contesto: tre simboli da ricordare

| Simbolo | Effetto | Esempio |
|---|---|---|
| `@file` | aggiunge un file alla richiesta | `Spiega @src/.../BonificoService.java` |
| `#123` | porta nel contesto issue o PR | `Riassumi #3` |
| `!comando` | esegue nella shell **senza** il modello | `!git log --oneline -5` |

Con `!` l'output lo vedete voi, Copilot no.

Note:
Domanda all'aula: "che differenza c'è tra `!mvn test` e chiedere *esegui i test*?" Risposta: con `!` il modello non vede l'output; chiedendolo, l'agente esegue Maven e usa il risultato per decidere.

---

## Esplorare in sola lettura

```powershell
PS> copilot --available-tools='view,grep,glob'
```

- Il modello vede **solo** gli strumenti di lettura e ricerca.
- "Non modificare file" nel prompt aiuta, ma è una **richiesta**.
- Ideale per codebase sconosciuti o di produzione.

Note:
**Demo:** avvia con `--available-tools`, chiedi di modificare un file e mostra che l'agente non può: non ha lo strumento.

---

## Dal prompt vago al prompt efficace

<!-- slide: densa -->

| Obiettivo | Prompt debole | Prompt efficace |
|---|---|---|
| Capire | "Spiegami questo" | "Traccia come un bonifico arriva al repository partendo da @BonificoService.java. Non modificare file." |
| Test | "Scrivi i test" | "Copri importo zero, soglia 5.000,00 inclusa ed esclusa; usa DatiDiProva; esegui il test" |
| Correggere | "Correggi il bug" | "Il test X fallisce: trova la causa, correggi l'implementazione senza cambiare il test, esegui il test" |
| Refactoring | "Sistema questo codice" | "Estrai la validazione in un metodo, API invariata, aggiorna i chiamanti, esegui i test" |

**Compito + vincoli + criterio di verifica**

Note:
Fai notare la struttura in tre parti in ogni prompt efficace. Nel percorso B il vincolo più importante è "solo Java 7: niente lambda, `java.time`, stream".

---

## Percorso B: la mappa del modulo legacy

<!-- slide: densa -->

| Livello | Ruolo | Esempio |
|---|---|---|
| Interfaccia | contratto dell'EJB | `FeedbackService` |
| Bean | transazione ed eccezioni | `FeedbackServiceBean` |
| BO | logica applicativa | `FeedbackBO` |
| DAO + DTO + RowMapper | SQL in costanti, parametri `?` | `it.workshop.hb.feedback.dao.*` |
| REST | `/feedback/parametri`, `/feedback/inserisci` | `it.workshop.hb.rest.ws.Feedback` |
| Configurazione | un file per ambiente | `java7-rad/config/<ambiente>/` |

```text
> Ricostruisci il flusso di POST /feedback/inserisci dal controller REST al DAO:
  per ogni livello indica classe, metodo e responsabilità. Non modificare file.
```

---

## Modelli

- Si scelgono con `/model` o `copilot --model`; `auto` lascia scegliere a Copilot.
- `--reasoning-effort` regola il ragionamento.
- Contesto esteso e ragionamento elevato **consumano più AI credits**: usateli sui compiti complessi.
- I modelli disponibili dipendono da piano, policy e regione; il catalogo cambia spesso.

Note:
Non dedicare troppo tempo ai modelli: il messaggio è "modello adeguato al compito". `/context` mostra quanto contesto si sta usando.

---

<!-- slide: lab -->
## Lab 1 · Capire il codebase

<div class="schede">
<a class="scheda" href="../labs/01-capire-il-codebase.md"><span class="icona">☕</span><strong>A · Capire il codebase</strong><span>15 minuti</span></a>
<a class="scheda" href="../labs/java7-rad/01-capire-e-dare-contesto.md"><span class="icona">🏛️</span><strong>B · J7-1 Capire il codice legacy e dare il contesto</strong><span>25 minuti</span></a>
<a class="scheda" href="../labs/react/01-capire-il-codebase.md"><span class="icona">⚛️</span><strong>C · R-1 Capire il codebase React</strong><span>20 minuti</span></a>
</div>

Obiettivo: esplorare in sola lettura e scrivere prompt con compito, vincoli e verifica.

Note:
Il percorso B dura di più perché prepara anche le istruzioni private: è un investimento che si ripaga in tutti i lab successivi.

---

<!-- slide: sezione -->
# 3 · Metodo di lavoro

0:45 – 1:20 · agent loop e Plan → Implement → Verify → Review

---

## L'agent loop

| Fase | Che cosa fa l'agente |
|---|---|
| 1 · Trova | individua test e codice coinvolto |
| 2 · Modifica | cambia implementazione o test secondo i vincoli |
| 3 · Verifica | esegue i test, legge i risultati, corregge |
| 4 · **Voi decidete** | rivedete diff e verifiche, scegliete cosa tenere |

`Ctrl+Q` accoda un messaggio · `Esc` annulla · `Esc Esc` interrompe il turno · `/rewind` torna indietro

Note:
Fermare l'agente **non annulla** le azioni già completate: per quello serve `/rewind`. Ripetilo, è una domanda frequente.

---

## Plan → Implement → Verify → Review

1. **Plan**: `/plan`, `Shift+Tab` o `copilot --plan`; correggete il piano **prima** del codice.
2. **Implement**: approvate il piano; l'agente modifica e chiede i permessi.
3. **Verify**: il comando Maven del lab; controllate cosa è stato **davvero** verificato.
4. **Review**: `/diff` e `/review` prima del commit; `/rewind` se serve.

```text
> /plan Implementa FR-001 (@docs/richieste/FR-001-estratto-conto.md) in EstrattoContoService.
  Non modificare il modello né i test. Verifica: mvn -q test "-Dlab2=true" "-Dtest=EstrattoContoServiceTest".
```

Note:
**Demo (8 minuti):** esegui il `/plan`, mostra le domande dell'agente, correggi un punto del piano, poi fermati. L'implementazione la fanno loro nel lab.

---

## Istruzioni personalizzate

<!-- slide: densa -->

| File | Ambito |
|---|---|
| `.github/copilot-instructions.md` | tutto il repository (`/init`) |
| `.github/instructions/NOME.instructions.md` | file che corrispondono ad `applyTo` |
| `AGENTS.md` | root, cartella corrente e cartelle intermedie |
| `~/.copilot/copilot-instructions.md` | personali, tutti i repository |
| `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` | cartelle aggiuntive, anche fuori dal repository |

- Copilot le **combina**: niente precedenza, evitate conflitti.
- Valgono dalla **sessione successiva** (`/new` o `copilot --continue`); `/instructions` mostra cosa è caricato.

Note:
Percorso B: "solo Java 7" vive nell'`AGENTS.md` privato e in `java7.instructions.md` con `applyTo: "java7-rad/**"`. Le istruzioni sono una richiesta; Animal Sniffer e l'hook `guardia-java7` sono le verifiche.

---

<!-- slide: lab -->
## Lab 2 · Dal requisito al piano

<div class="schede">
<a class="scheda" href="../labs/02-plan-implement-verify-review.md"><span class="icona">☕</span><strong>A · Plan → Implement → Verify → Review (FR-001)</strong><span>20 minuti</span></a>
<a class="scheda" href="../labs/java7-rad/02-dal-requisito-al-piano.md"><span class="icona">🏛️</span><strong>B · J7-2 Dal requisito al piano</strong><span>20 minuti</span></a>
<a class="scheda" href="../labs/react/02-plan-implement-verify-review.md"><span class="icona">⚛️</span><strong>C · R-2 Filtro movimenti (FR-R-01)</strong><span>20 minuti</span></a>
</div>

Il percorso B si ferma al **piano**: il codice arriva nel Lab J7-6.

Note:
Checklist del piano nel percorso B: componenti per livello, script SQL per i DBA, cache con chiave per giorno, configurazione in **tutti** gli ambienti, nessun impatto sul canale Web, verifica manuale. Il piano va salvato nel documento di sviluppo privato.

---

<!-- slide: pausa -->
# ☕ Pausa

10 minuti · si riprende alle 1:30 con la sessione interattiva

---

<!-- slide: sezione -->
# 4 · Sessione interattiva

1:30 – 2:10 · comandi, sessioni, diff, review e rewind

---

## Nella sessione

<!-- slide: densa -->

| Voglio… | Digito |
|---|---|
| dare contesto | `@FILE` · `#NUMERO` |
| eseguire la shell senza Copilot | `!COMANDO` |
| cambiare modalità | `Shift+Tab` (standard → plan → autopilot) |
| pianificare | `/plan PROMPT` |
| controllare il contesto | `/context` · `/compact` |
| rivedere | `/diff` · `/review` |
| tornare indietro | `/rewind` |
| domanda al volo, fuori cronologia | `/ask` |
| scrivere mentre l'agente lavora | `Ctrl+Q` |
| fermare l'agente | `Esc` · `Esc Esc` |

Note:
Rimanda alla [cheatsheet](cheatsheet-copilot-cli.md): non serve memorizzare la tabella.

---

## Sessioni

| Comando | Effetto |
|---|---|
| `copilot -n NOME` | nuova sessione con nome |
| `copilot --resume=NOME` · `/resume` | riprende per nome, ID o dal selettore |
| `copilot --continue` | riprende la più recente |
| `/rename` · `/new` | rinomina · nuova conversazione |
| `/fork [NOME]` | copia la sessione per provare una variante |
| `/delegate` | passa il compito a Copilot in the cloud (pull request) |

Note:
Riprendendo una sessione tornano anche le approvazioni "per il resto della sessione".

---

## Rivedere e annullare

- `/diff`: frecce per muoversi, `c` per commentare una riga, `Enter` per inviare i commenti.
- `/review`: revisione con un focus, per esempio `/review controlla che nessun importo usi double`.
- `/rewind`: annulla l'ultimo turno e ripristina i file. Non esiste `/undo`.
- Un rewind **non si annulla**; se non siete sicuri, prima `/fork`.
- Non annulla ciò che è già uscito dal computer: per questo neghiamo `shell(git push)`.

> [!WARNING]
> Java 7: `ThreadLocal.withInitial`, `Comparator.comparing`, `List.sort`, `String.join` e `Map.getOrDefault` sono Java 8.

Note:
**Demo (5 minuti):** chiedi una modifica, mostra `/diff`, commenta una riga, poi `/rewind` e `!git diff --stat` per dimostrare che è tutto tornato com'era.

---

## Percorso B: due bug realistici

| Bug | Sintomo | Cosa allenate |
|---|---|---|
| BUG-J7-01 | "funziona in locale, non in collaudo" | confronto della configurazione tra ambienti, correzione di **tutti** gli ambienti |
| BUG-J7-02 | SQL concatenata con un valore dell'utente | riconoscere la SQL injection e passare ai parametri `?` |

```powershell
PS> mvn -f java7-rad/pom.xml verify
```

Note:
Non svelare dove sono i bug: li devono trovare con Copilot. Le soluzioni sono nella [guida del trainer](../TRAINER.md).

---

<!-- slide: lab -->
## Lab 3 · Sessione interattiva

<div class="schede">
<a class="scheda" href="../labs/03-sessione-interattiva-bugfix.md"><span class="icona">☕</span><strong>A · Bug, diff, rewind, resume</strong><span>25 minuti</span></a>
<a class="scheda" href="../labs/java7-rad/03-sessione-interattiva-bug.md"><span class="icona">🏛️</span><strong>B · J7-3 Due bug realistici</strong><span>20 minuti</span></a>
<a class="scheda" href="../labs/react/03-sessione-interattiva-bugfix.md"><span class="icona">⚛️</span><strong>C · R-3 Tre bug di React</strong><span>25 minuti</span></a>
</div>

Obiettivo: correggere, rivedere con `/diff` e `/review`, provare `/rewind` e riprendere la sessione.

---

<!-- slide: sezione -->
# 5 · Permessi e sicurezza

2:10 – 2:40 · demo + lab

---

## Rispondere a una richiesta di permesso

| Scelta | Tasto | Quando |
|---|---|---|
| Sì, una volta | `y` | modifiche, `git`, comandi che volete vedere |
| Sì per il resto della sessione | `!` | comandi innocui e ripetitivi (`mvn test`) |
| No, e spiega cosa fare | `n` / `Esc` | il comando non vi convince |
| Dettagli | `?` | vedere esattamente cosa verrebbe eseguito |

"Per il resto della sessione" vale per **tutto** quel comando, con qualsiasi argomento.

Note:
Domanda all'aula: "ho risposto *sì per la sessione* a `rm ./file.txt`, che cosa ho concesso?" Qualsiasi `rm`, anche `rm -rf`. Per i comandi distruttivi: sempre "sì una volta" o una regola deny.

---

## Regole da riga di comando

```powershell
PS> copilot --allow-tool='shell(git:*)' --deny-tool='shell(git push)'
PS> copilot --allow-tool='shell(mvn:*)' --deny-tool='write(pom.xml)'
PS> copilot --allow-url=learn.microsoft.com
```

- Forma `tipo(argomento)`: `shell(...)`, `write(...)`, `url(...)`, server MCP.
- Le regole **deny vincono sempre**, anche con `--allow-all-tools`.
- `:*` indica il prefisso: `shell(git:*)` vale per `git push`, non per `gitea`.

---

## Ridurre ciò che il modello vede

| Opzione | Effetto |
|---|---|
| `--available-tools='view,grep,glob'` | il modello vede **solo** questi tool |
| `--excluded-tools='bash,powershell'` | toglie questi tool, gli altri restano |
| `--secret-env-vars=NOME` | nasconde la variabile a shell e MCP e la oscura nell'output |

> [!WARNING]
> Non incollate credenziali o dati personali nei prompt. Un segreto nel codice si toglie dal codice.

---

## Hook: la regola garantita

- Un'istruzione è una **richiesta**; un hook è un **controllo** che la CLI esegue sempre.
- `preToolUse` riceve `toolName` e `toolArgs` e può rispondere `"permissionDecision": "deny"` con un motivo.
- File in `.github/hooks/*.json`, caricati solo se la cartella è attendibile.

| Hook (percorso B) | Che cosa nega |
|---|---|
| `guardia-java7` | costrutti Java 8+ nei `.java` di `java7-rad/` |
| `guardia-file-privati` | `git add`/`git commit` di `AGENTS.md` e documenti privati |

Note:
Dettaglio importante: se l'hook termina con codice diverso da 0 il tool viene negato, ma un **timeout** lo lascia passare. Per questo gli script del corso escono sempre con 0 e decidono tramite il JSON.

---

## Sicurezza e responsabilità

- **Rivedete sempre**: siete responsabili di ciò che entra nel codebase.
- **Testate**: la verifica va nel prompt; se l'agente non la esegue, eseguitela voi.
- **Cercate vulnerabilità**: injection, segreti, validazione mancante; usate `/security-review`.
- **Riducete i privilegi**: root del repository (mai la home), permessi manuali, sola lettura quando basta, `/sandbox enable` quando concedete molto.

---

<!-- slide: lab -->
## Lab 4 · Permessi e sicurezza

<div class="schede">
<a class="scheda" href="../labs/04-permessi-e-sicurezza.md"><span class="icona">☕</span><strong>A · Permessi e sicurezza</strong><span>20 minuti</span></a>
<a class="scheda" href="../labs/java7-rad/04-permessi-e-sicurezza.md"><span class="icona">🏛️</span><strong>B · J7-4 Permessi, sicurezza e guardrail</strong><span>20 minuti</span></a>
<a class="scheda" href="../labs/react/04-permessi-e-sicurezza.md"><span class="icona">⚛️</span><strong>C · R-4 Permessi e sicurezza nel front-end</strong><span>20 minuti</span></a>
</div>

Obiettivo: regole allow/deny, sola lettura, hook che negano, `/security-review`.

---

<!-- slide: pausa -->
# ☕ Pausa

10 minuti · si riprende alle 2:50 con automazione e personalizzazione

---

<!-- slide: sezione -->
# 6 · Automazione e personalizzazione

2:50 – 3:25 · demo + lab

---

## Modalità non interattiva: `copilot -p`

<!-- slide: densa -->

| Opzione | A cosa serve |
|---|---|
| `-p "PROMPT"` | un prompt, una risposta, poi la CLI termina |
| `-s` | solo la risposta, senza statistiche |
| `--output-format json` | eventi della CLI in JSONL |
| `--share=FILE.md` | salva la sessione in Markdown |
| `--agent NOME` | usa un agente personalizzato |
| `--no-color` · `--no-ask-user` | console di RAD · niente domande |
| `--max-ai-credits N` | tetto ai crediti AI |

```powershell
PS> copilot -p "Elenca i TODO del progetto con file e riga" -s --available-tools='view,grep,glob' --allow-all-tools
```

Note:
In `-p` **nessuno può approvare i permessi**: si concedono in anticipo, oppure si limitano i tool visibili e si aggiunge `--allow-all-tools`. Fai provare prima `-p` e poi `-i` con una domanda di approfondimento.

---

## Le leve di personalizzazione

<!-- slide: densa -->

| Funzione | Dove vive | Ideale per |
|---|---|---|
| Istruzioni | `.github/copilot-instructions.md`, `AGENTS.md` | convenzioni sempre valide |
| Agente | `.github/agents/NOME.agent.md` | ruoli con istruzioni e tool propri |
| Skill | `.github/skills/NOME/SKILL.md` | procedure a più passi con script |
| Hook | `.github/hooks/*.json` | controlli sugli eventi |
| Server MCP | `.mcp.json`, `~/.copilot/mcp-config.json` | sistemi e dati esterni |
| Plugin | cartella con `plugin.json` | insiemi di personalizzazioni |

`/env` mostra cosa è caricato · `copilot skill list` · `copilot mcp list`

Note:
Agente = **ruolo**; skill = **procedura**. Il plugin di esempio si prova senza installarlo: `copilot --plugin-dir ./lab-assets/esempi/plugin-banca-demo`.

---

## Un agente revisore in sola lettura

```markdown
---
name: revisore-java7
description: Rivede le modifiche al modulo java7-rad rispetto alle regole del progetto. Non modifica file.
tools: ["view", "grep", "glob"]
---
Controlla: solo Java 7, SQL solo nei DAO con parametri ?, nomi e Javadoc in italiano,
configurazione aggiornata in tutti gli ambienti, script SQL per i DBA presente.
```

- `description` è obbligatoria; `tools` limita gli strumenti.
- Visibile dopo il riavvio della CLI; si usa con `/agent` o `--agent`.

---

## Percorso B: revisore, skill e RAD

| Artefatto (Lab J7-5) | Che cosa fa |
|---|---|
| agente `revisore-java7` | revisione in sola lettura con la checklist del progetto |
| skill `verifica-manuale-j7` | passi di verifica manuale in debug locale |
| strumenti esterni di RAD | terminale con Copilot nella root, o spiegazione/revisione del file selezionato con `copilot -p` |

Note:
Mostra il file `.launch` in `java7-rad/rad/`: usa `--available-tools='view,grep,glob' --allow-all-tools`, quindi lo strumento esterno non può modificare nulla.

---

<!-- slide: lab -->
## Lab 5 · Automazione e personalizzazione

<div class="schede">
<a class="scheda" href="../labs/05-automazione-e-personalizzazione.md"><span class="icona">☕</span><strong>A · Automazione e personalizzazione</strong><span>20 minuti</span></a>
<a class="scheda" href="../labs/java7-rad/05-agenti-skill-e-rad.md"><span class="icona">🏛️</span><strong>B · J7-5 Agente revisore, skill e Copilot dentro RAD</strong><span>20 minuti</span></a>
<a class="scheda" href="../labs/react/05-automazione-e-personalizzazione.md"><span class="icona">⚛️</span><strong>C · R-5 Agente, skill e MCP Playwright</strong><span>20 minuti</span></a>
</div>

Obiettivo: `copilot -p` usato a mano, poi un agente e una skill del team.

---

<!-- slide: sezione -->
# 7 · Lab integrato e chiusura

3:25 – 4:00 · pratica

---

## Più autonomia, più controllo

| Modalità | Come | Quando |
|---|---|---|
| Plan | `/plan` · `copilot --plan` | sempre, prima di modifiche su più file |
| Standard | `copilot` | passo per passo, con i permessi |
| Autopilot | `/autopilot` · `copilot --autopilot` | compito delimitato, permessi limitati |
| Budget | `/autopilot OBIETTIVO --max-ai-credits N` | autopilot con tetto di crediti |
| Fleet | `/fleet PROMPT` | parti indipendenti in parallelo |

```text
> /autopilot Implementa il piano approvato e fai passare i test di accettazione --max-ai-credits 20
```

Note:
Ricollega alla frase d'apertura: lo strumento meno autonomo che basta. Prima di dare autonomia si limitano i permessi all'avvio.

---

## Percorso B: le campagne di rilevazione

<!-- slide: densa -->

Sul branch `feature/20260115_feedback_campagne`, un livello alla volta:

1. script SQL per i DBA;
2. DTO, RowMapper e DAO con parametri `?`;
3. cache ehcache con chiave per giorno, a "miglior sforzo";
4. BO, Bean e interfaccia;
5. servizio REST `/feedback/configurazione`;
6. cache in `ehcache.xml` di **tutti** gli ambienti;
7. documento di sviluppo privato con la verifica manuale.

```powershell
PS> mvn -f java7-rad/pom.xml clean verify "-Dj7lab6=true"
```

Note:
Attesi 29 test eseguiti e nessun fallimento. Una build verde **senza** il profilo `-Dj7lab6=true` non dimostra nulla. Poi revisione con `revisore-java7` e commit senza file privati.

---

<!-- slide: lab -->
## Lab 6 · Lab integrato

<div class="schede">
<a class="scheda" href="../labs/06-lab-integrato.md"><span class="icona">☕</span><strong>A · FR-002 dal piano alla pull request</strong><span>25 minuti</span></a>
<a class="scheda" href="../labs/java7-rad/06-lab-integrato-campagne.md"><span class="icona">🏛️</span><strong>B · J7-6 Campagne di rilevazione</strong><span>40 minuti</span></a>
<a class="scheda" href="../labs/react/06-lab-integrato.md"><span class="icona">⚛️</span><strong>C · R-6 Form del bonifico (FR-R-02)</strong><span>30 minuti</span></a>
</div>

Tutto insieme: piano, implementazione, verifica, revisione, pull request.

Note:
Prima della pull request controlla con loro: `/diff`, revisione, esito del comando Maven (eseguiti, falliti, saltati) e, nel percorso B, niente `AGENTS.md` né documenti privati nel commit.

---

## Prompt efficaci: le regole del team

- **Siate specifici**: linguaggio e versione (Java 7!), librerie, input e output, vincoli.
- **Scomponete**: passi piccoli, non un'intera funzionalità in un colpo.
- **Date un criterio di verifica**: test, risultati attesi, criteri di accettazione.
- **Correggete presto**: `Ctrl+Q` per accodare, `Esc` per fermare.
- **Fatevi fare domande** sui compiti ambigui: in modalità plan Copilot le fa da solo.

---

## Sessioni, contesto e AI credits

- Una sessione per compito, con un nome: `copilot -n NOME`.
- `/context` per vedere il contesto, `/compact` quando si riempie, `/usage` per il consumo.
- Modello adeguato al compito; pianificate prima di implementare; pochi tool attivi.
- Istruzioni concise e limitate con `applyTo`.
- Codespaces: fermatelo nelle pause ed eliminatelo a fine corso.

---

## Percorso di adozione del team

1. Un `copilot-instructions.md` condiviso e istruzioni per percorso per i moduli legacy.
2. Agenti di sola lettura per revisione e analisi.
3. Hook per le regole che non si negoziano.
4. Governance centrale di server MCP, hook e permessi.
5. Misurare qualità, tempo risparmiato e difetti intercettati.

Note:
Chiedi a ogni partecipante quale dei cinque passi può portare nel proprio team già la prossima settimana.

---

## Per continuare

- Il riferimento rapido: la [cheatsheet di Copilot CLI](cheatsheet-copilot-cli.md).
- Documentazione: [Copilot CLI](https://docs.github.com/copilot/how-tos/copilot-cli) · [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [Hooks](https://docs.github.com/en/copilot/reference/hooks-reference)
- Microsoft Learn: [GitHub Copilot Fundamentals](https://learn.microsoft.com/en-us/training/paths/copilot/)
- Pratica: un progetto non produttivo, un bug, un test che fallisce; ripetete **plan, implement, verify, review**.

---

<!-- slide: titolo -->
# Grazie!

Domande e confronto

Il materiale del corso resta disponibile su questo sito.

Note:
Raccogli il feedback e ricorda di eliminare i codespace creati per il corso.
