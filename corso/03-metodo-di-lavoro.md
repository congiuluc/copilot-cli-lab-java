# Modulo 3 · Metodo di lavoro: agent loop e Plan → Implement → Verify → Review

**Orario:** 0:45 – 1:20 · **Formato:** demo + esercizio · **Laboratori:** [Lab 2 · Plan → Implement → Verify → Review (FR-001)](../labs/02-plan-implement-verify-review.md) (percorso A) · [Lab J7-2 · Dal requisito al piano](../labs/java7-rad/02-dal-requisito-al-piano.md) (percorso B) · [Lab R-2 · Plan → Implement → Verify → Review (FR-R-01)](../labs/react/02-plan-implement-verify-review.md) (percorso C)

## Obiettivi

- Capire come lavora un agente: ragiona con un modello e agisce con dei tool.
- Applicare il ciclo **Plan → Implement → Verify → Review** a una modifica su più file.
- Usare le istruzioni personalizzate per dare all'agente regole sempre valide.

## Parole nuove

| Parola | In una frase |
|---|---|
| agent loop | il ciclo con cui l'agente lavora: cerca, modifica, verifica, ripete finché il compito è fatto |
| modalità plan | modalità in cui Copilot analizza, fa domande e scrive un piano senza modificare i file del progetto |
| criterio di verifica | il comando o il test che dimostra che il lavoro è finito |
| istruzioni personalizzate | file Markdown che Copilot riceve sempre, senza doverli ripetere nel prompt |

## L'agent loop

| Fase | Cosa fa l'agente |
|---|---|
| 1. Trova | individua il test o il codice coinvolto e legge i file correlati |
| 2. Modifica | cambia implementazione o test secondo il compito e i vostri vincoli |
| 3. Verifica | esegue i test, legge i risultati e corregge se serve |
| 4. Voi decidete | rivedete diff e verifiche, scegliete cosa tenere |

Potete aggiungere contesto, reindirizzare o fermare l'agente in qualsiasi momento: `Ctrl+Q` mette in coda un messaggio, `Esc` annulla, `Esc` due volte interrompe il turno. Fermarlo **non annulla** le azioni già completate: per quello c'è `/rewind`.

## Il workflow

1. **Plan**: `/plan PROMPT`, oppure `Shift+Tab` fino alla modalità plan, oppure `copilot --plan`. L'agente studia il cambiamento, fa domande e scrive il piano; voi lo correggete **prima** che scriva codice. In modalità plan le modifiche ai file del progetto sono bloccate.
2. **Implement**: approvate il piano o descrivete comportamento atteso e vincoli; l'agente cerca nel codice, modifica i file e usa i tool chiedendo i permessi.
3. **Verify**: chiedete di eseguire il comando Maven del lab, indicando proprietà e classi selezionate. Controllate che cosa ha **davvero** verificato, compresi i test saltati.
4. **Review**: `/diff` e `/review` prima di commit o merge; `/rewind` se è andato fuori strada.

Esempio di prompt con verifica (percorso A):

```text
> /plan Implementa FR-001 (@docs/richieste/FR-001-estratto-conto.md) in EstrattoContoService.
  Non modificare il modello EstrattoConto né i test. Verifica: mvn -q test "-Dlab2=true" "-Dtest=EstrattoContoServiceTest".
```

Nel percorso B il Lab J7-2 si ferma al **piano**: si parte dai requisiti utente e dall'analisi tecnica delle campagne di rilevazione (`docs/richieste/FR-J7-01-*.md`), si valuta il piano con una checklist (componenti per livello, script SQL per i DBA, cache con chiave per giorno, configurazione in **tutti** gli ambienti, nessun impatto sul canale Web, verifica manuale) e lo si salva nel documento di sviluppo privato. Il codice arriva nel Lab J7-6.

## Istruzioni personalizzate

Le istruzioni sono contesto che Copilot riceve sempre, senza ripeterlo in ogni prompt.

| File | Ambito |
|---|---|
| `.github/copilot-instructions.md` | tutto il repository (si genera con `/init` o `copilot init`) |
| `.github/instructions/NOME.instructions.md` con `applyTo` | solo i file che corrispondono al pattern, per esempio `applyTo: "java7-rad/**"` |
| `AGENTS.md` | root del repository, cartella corrente, cartelle intermedie e cartelle dei file su cui Copilot lavora |
| `~/.copilot/copilot-instructions.md` | personali, per tutti i repository |
| cartelle in `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` | `AGENTS.md` e `*.instructions.md` aggiuntivi, anche fuori dal repository |

Quando più file valgono insieme, Copilot li **combina**: non c'è un ordine di precedenza, quindi evitate regole in conflitto.

Consigli: istruzioni brevi, spiegate il perché delle regole, mostrate esempi di codice preferito ed evitato. Le modifiche valgono dalla **sessione successiva**: `/new`, oppure uscite e riprendete con `copilot --continue`. Per controllare che cosa è caricato:

```text
> /instructions
```

Da terminale, senza aprire una sessione (stesso comando su Windows e in Codespaces):

```powershell
PS> copilot instruction list
```

> [!NOTE]
> Nel percorso B la regola "solo Java 7" vive in due posti: nell'`AGENTS.md` **privato** (fuori dal repository, caricato impostando `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` prima di avviare `copilot`) e in `.github/instructions/java7.instructions.md` con `applyTo: "java7-rad/**"`. `--add-dir` rende accessibile la cartella privata. Le istruzioni sono una **richiesta** al modello: la build con Animal Sniffer (`mvn -f java7-rad/pom.xml verify`) e l'hook `guardia-java7` del Lab J7-4 sono le **verifiche**.

## Disponibilità

| Funzione | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| `/plan`, modalità, `/diff`, `/review`, `/rewind` | ✓ | ✓ (funzioni della CLI GA) | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Istruzioni del repository, per percorso e `AGENTS.md` | ✓ | ✓ (personalizzazioni della CLI GA) | [Custom instructions per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions) · [Changelog CLI GA](https://github.blog/changelog/2026-02-25-github-copilot-cli-is-now-generally-available/) |
| `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` | ✓ | non documentato | [Custom instructions per Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions) |

## Verifica rapida

<details>
<summary>Perché il criterio di verifica va scritto nel prompt del piano?</summary>

Perché l'agente lo usa per chiudere il proprio ciclo: esegue il comando indicato e corregge finché non passa. Senza criterio si ferma quando "sembra" finito.

</details>

<details>
<summary>Ho modificato <code>.github/instructions/java7.instructions.md</code> ma Copilot lo ignora. Perché?</summary>

Le istruzioni si caricano all'avvio della sessione: usate `/new`, oppure uscite e riprendete con `copilot --continue`. Inoltre un file con `applyTo` vale solo quando Copilot lavora su file che corrispondono al pattern.

</details>

<details>
<summary>La modalità plan garantisce che nessun file cambi?</summary>

Blocca le modifiche dirette ai file del progetto, ma la documentazione la descrive come una rete di sicurezza, non come una garanzia assoluta. Per avere la certezza della sola lettura usate `--available-tools='view,grep,glob'`.

</details>

## Fonti ufficiali

- [Adding custom instructions for GitHub Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions) · [Command reference (modalità plan, sicurezza)](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference)
- Microsoft Learn: [GitHub Copilot Fundamentals, parte 2 (agent mode e Copilot in the cloud)](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)

Comandi del modulo: [cheatsheet · Modalità](cheatsheet-copilot-cli.md#5-modalità) e [File di personalizzazione](cheatsheet-copilot-cli.md#7-file-di-personalizzazione).
