# Modulo 4 · Sessione interattiva: comandi, sessioni, diff, review e rewind

**Orario:** 1:30 – 2:10 · **Formato:** demo + lab · **Laboratori:** [Lab 3 · Sessione interattiva: bug, diff, rewind, resume](../labs/03-sessione-interattiva-bugfix.md) (percorso A) · [Lab J7-3 · Sessione interattiva: due bug realistici](../labs/java7-rad/03-sessione-interattiva-bug.md) (percorso B) · [Lab R-3 · Sessione interattiva: tre bug di React](../labs/react/03-sessione-interattiva-bugfix.md) (percorso C)

## Obiettivi

- Muoversi nella sessione con scorciatoie e slash command.
- Gestire più sessioni: nome, ripresa, copia (`/fork`).
- Rivedere le modifiche e tornare indietro con sicurezza (`/diff`, `/review`, `/rewind`).

## Parole nuove

| Parola | In una frase |
|---|---|
| slash command | comando di sessione che inizia con `/`: `/plan`, `/diff`, `/rewind`… |
| turno | un tuo messaggio più tutto il lavoro che l'agente fa per rispondere |
| diff | l'elenco delle righe aggiunte e tolte nei file |
| rewind | ritorno a un turno precedente, ripristinando i file modificati da Copilot |

## Nella sessione

| Voglio… | Digito | Esempio |
|---|---|---|
| dare contesto | `@FILE` · `#NUMERO` | `Correggi il bug in @IbanValidator.java descritto in #3` |
| eseguire la shell senza Copilot | `!COMANDO` | `!git status` |
| cambiare modalità | `Shift+Tab` | standard → plan → autopilot |
| pianificare prima di scrivere | `/plan PROMPT` | `/plan Correggi BUG-103` |
| scegliere modello e ragionamento | `/model` · `--reasoning-effort` | `copilot --model auto --reasoning-effort high` |
| controllare il contesto | `/context` · `/compact` | `/compact focus sui bug corretti` |
| rivedere | `/diff` · `/review` | rivedete il diff, chiedete la review |
| tornare indietro | `/rewind` | ultimo turno annullato, file ripristinati |
| domanda al volo | `/ask` | `/ask cosa fa il flag -q di Maven?` (fuori dalla cronologia) |
| scrivere mentre l'agente lavora | `Ctrl+Q` | il messaggio va in coda |
| fermare l'agente | `Esc` · `Esc Esc` | annulla l'operazione · interrompe il turno |

Elenco completo: [cheatsheet · Slash command](cheatsheet-copilot-cli.md#4-slash-command).

## Sessioni

| Comando | Effetto |
|---|---|
| `copilot -n NOME` | nuova sessione con nome |
| `copilot --resume=NOME` · `/resume` | riprende una sessione per nome, ID o dal selettore |
| `copilot --continue` | riprende la sessione più recente |
| `/rename NOME` | rinomina la sessione corrente |
| `/fork [NOME]` | copia la sessione in una nuova, per provare una variante senza perdere l'originale |
| `/new` | nuova conversazione |
| `/delegate` | passa il compito a Copilot in the cloud, che apre una pull request |

Quando riprendete una sessione, la CLI ripristina anche le approvazioni "per il resto della sessione" che avevate dato.

## Rivedere e annullare

- `/diff` mostra le modifiche nella cartella corrente: frecce per muoversi, `c` per commentare una riga, `Enter` per inviare i commenti a Copilot, `Esc` per uscire.
- `/review` chiede all'agente di code review una revisione delle modifiche, anche con un focus: `/review controlla che nessun importo usi double`.
- `/rewind` annulla l'ultimo turno e ripristina i file che Copilot ha modificato; il riferimento online descrive anche un selettore per scegliere il turno e se riavvolgere **solo la conversazione** o **conversazione e file**. Non esiste `/undo`: usate `/rewind`.
- Un rewind non si può annullare: i turni successivi spariscono. Se non siete sicuri, prima `/fork`.
- Il rewind riguarda i file: non annulla ciò che è già uscito dal vostro computer (un push, una chiamata a un servizio esterno). Per questo nei lab neghiamo `shell(git push)`.

```text
> /diff
> /review controlla che le modifiche rispettino Java 7
> /rewind
> !git diff --stat
```

> [!WARNING]
> Nel codice Java 7 attenzione alle "modernizzazioni": `ThreadLocal.withInitial`, `Comparator.comparing`, `List.sort`, `String.join` e `Map.getOrDefault` sono Java 8. Leggete il diff prima di accettare.

## Percorso B: due bug realistici

Nel Lab J7-3 correggete due difetti tipici di un progetto legacy:

| Bug | Sintomo | Cosa allenate |
|---|---|---|
| BUG-J7-01 | "funziona in locale, non in collaudo": nella cartella di configurazione di un ambiente mancano un logger e una chiave | confrontare file di configurazione con `@file` e `!` comandi, correggere **tutti** gli ambienti |
| BUG-J7-02 | una query SQL costruita concatenando un valore inserito dall'utente | riconoscere una SQL injection e passare ai parametri `?` |

Verifica:

```powershell
PS> mvn -f java7-rad/pom.xml verify
```

Lo stesso comando funziona in bash. `-f` seleziona il modulo e `verify` include il controllo API Java 7. Chiedetelo a Copilot per fargli leggere l'output; eseguitelo con `!` se volete controllarlo voi senza aggiungerlo al contesto.

## Disponibilità

| Funzione | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| `/rewind`, `/ask`, `--resume`, `/fork`, `/compact`, `/diff`, `/review` | ✓ | ✓ (funzioni della CLI GA) | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| `/delegate` (Copilot cloud agent) | ✓ | ✓ cloud agent supportato con la data residency | [Changelog data residency](https://github.blog/changelog/2026-04-13-copilot-data-residency-in-us-eu-and-fedramp-compliance-now-available/) |
| `/remote` (controllo remoto della sessione) | ✓ | non documentato | [Changelog remote control](https://github.blog/changelog/2026-05-18-remote-control-for-copilot-cli-sessions-now-generally-available-on-mobile-web-and-vs-code/) |
| `/share gist` | ✓ | ✗ i gist non sono disponibili su GHE.com | [Feature overview GHE.com](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/feature-overview-for-github-enterprise-cloud-with-data-residency) |

## Verifica rapida

<details>
<summary>Ho chiesto una modifica che non voglio tenere. Cosa faccio?</summary>

`/rewind`: torna indietro di un turno e ripristina i file modificati da Copilot. Poi `!git diff --stat` per controllare che sia rimasto solo ciò che volete. Il comando `/undo` non esiste.

</details>

<details>
<summary>Esco dal terminale a metà lavoro: perdo tutto?</summary>

No: con `copilot --resume=NOME` (o `copilot --continue`) riprendete la sessione con la sua cronologia. Le modifiche ai file sono comunque sul disco. In Codespaces ricordate di fermare il codespace se fate una pausa lunga.

</details>

<details>
<summary>Che differenza c'è tra <code>/ask</code> e un prompt normale?</summary>

`/ask` fa una domanda a lato: la risposta non entra nella cronologia della conversazione, quindi non distrae l'agente dal compito in corso.

</details>

## Fonti ufficiali

- [Command reference di Copilot CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [GitHub Copilot CLI (concetti)](https://docs.github.com/en/copilot/concepts/copilot-surfaces/copilot-cli)
- Microsoft Learn: [GitHub Copilot Fundamentals, parte 1](https://learn.microsoft.com/en-us/training/paths/copilot/)
