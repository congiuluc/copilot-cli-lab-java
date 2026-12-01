# Guida ai laboratori · percorso A (Java 8 dal terminale)

Lavori sul progetto Maven "Banca Demo", nella root del repository: un piccolo sistema bancario in Java 8 con test JUnit 4. In sette laboratori impari a usare GitHub Copilot CLI per capire il codice, implementare richieste, correggere bug, controllare i permessi e automatizzare il lavoro.

Il tuo codice deve girare su **Java 7** con IBM RAD? Segui il [percorso B](java7-rad/README.md): stesso metodo, progetto diverso. Lavori sul front-end con **React** e TypeScript? Segui il [percorso C](react/README.md).

## Prima volta con Copilot? Parti da qui

Ti bastano sei concetti. Li ritrovi spiegati con esempi nella [cheatsheet di Copilot CLI](../corso/cheatsheet-copilot-cli.md).

- **Sessione**: la conversazione che si apre quando scrivi `copilot` nel terminale; resta attiva finché non esci con `/exit` e puoi riprenderla più tardi.
- **Prompt**: la richiesta che scrivi a Copilot in linguaggio naturale; funziona meglio se contiene compito, vincoli e modo di verificare il risultato.
- **`@file`**: scrivi `@` seguito da un percorso per mettere quel file nel contesto, cioè fra le cose che Copilot legge prima di rispondere.
- **`!comando`**: un comando che inizia con `!` va diretto alla shell del tuo computer, senza passare da Copilot; Copilot non ne vede l'output.
- **Slash command**: comandi della sessione che iniziano con `/`, come `/plan` (piano prima del codice), `/diff` (modifiche fatte), `/rewind` (torna indietro di un turno).
- **Permessi**: prima di eseguire un comando o modificare un file Copilot ti chiede il permesso; puoi rispondere sì una volta, sì per tutta la sessione oppure no.

Non hai Java, Maven o Copilot sul tuo PC? Lavora nel browser con GitHub Codespaces: segui la [guida a Codespaces](../corso/codespaces.md) e poi il [Lab 0](00-setup.md).

[![Open in GitHub Codespaces · percorso A](https://github.com/codespaces/badge.svg)](https://codespaces.new/congiuluc/copilot-cli-lab-java?quickstart=1&devcontainer_path=.devcontainer%2Fpercorso-a%2Fdevcontainer.json)

## Come si impara: prima la CLI, poi l'automazione

Il percorso principale usa **comandi espliciti**, non script di avvio o verifica del workshop. Per ogni comando importante trovi lo scopo, i parametri e un'alternativa: prova a cambiare un'opzione e osserva cosa cambia. Gli script restano disponibili come comodità per il trainer, non sono un prerequisito per i partecipanti.

| Dove scrivi | Esempio | Chi lavora |
|---|---|---|
| Terminale | `copilot -n bugfix` | la CLI apre una sessione con nome |
| Dentro Copilot | `/plan Correggi il bug...` | Copilot analizza prima di implementare |
| Dentro Copilot | `Esegui mvn test e spiega i fallimenti` | l'agente esegue il comando e legge l'output, previa eventuale approvazione |
| Dentro Copilot | `!mvn test` | esegui tu: l'output non entra nel contesto dell'agente |
| Terminale | `mvn test` | Maven verifica il codice; non è un'opzione di Copilot |

Quando incontri un'opzione nuova, usa `copilot --help`, `copilot help permissions` o `/help`: imparare a trovare una variante è parte del lab.

## I laboratori

| Lab | Modulo del deck | Durata | Cosa produci | Verifica |
|---|---|---|---|---|
| [0 · Setup e primo avvio](00-setup.md) | 1 · Fondamenti e setup | 10' | ambiente pronto, prima build con 5 test falliti attesi, primo dialogo con Copilot | `mvn test`, `/user`, `--help` |
| [1 · Capire il codebase](01-capire-il-codebase.md) | 2 · Capire il codebase | 15' | `.github/copilot-instructions.md` e `docs/ARCHITETTURA.md` rivisti e committati | `git log` |
| [2 · Plan → Implement → Verify → Review](02-plan-implement-verify-review.md) | 3 · Metodo di lavoro | 20' | FR-001 implementata: 7 test di accettazione verdi + 2 test tuoi | Maven con `-Dlab2=true` e selezione delle classi |
| [3 · Sessione interattiva: bug, diff, rewind](03-sessione-interattiva-bugfix.md) | 4 · Sessione interattiva | 25' | BUG-101, BUG-102 e BUG-103 corretti, nessun test fallito | `mvn test`, `--resume` |
| [4 · Permessi e sicurezza](04-permessi-e-sicurezza.md) | 5 · Permessi e sicurezza | 20' | report di sicurezza con almeno 5 problemi, 1 corretto | report + `/diff` |
| [5 · Automazione e personalizzazione](05-automazione-e-personalizzazione.md) | 6 · Automazione e personalizzazione | 20' | `-p` rispetto a `-i`, JSONL, agente e skill; hook e MCP facoltativi | comandi diretti, `/env` |
| [6 · Lab integrato](06-lab-integrato.md) | 7 · Lab integrato e chiusura | 25' | FR-002 verde, review fatta, pull request o commit | Maven con `-Dlab6=true`, `/review`, `/usage` |

I comandi Maven completi e i conteggi attesi sono nei singoli lab. Gli helper `scripts/verifica-lab.ps1` e `.sh` restano facoltativi: non confondere il loro messaggio `Lab N OK` con il risultato nativo di Maven. Controlla sempre anche i test saltati.

## Dove lavori: Windows o Codespaces

- **Windows locale**: terminale PowerShell 7, JDK 8 o successivo, Maven 3, Git e Copilot CLI installati sul tuo PC.
- **GitHub Codespaces**: terminale bash nel browser o in VS Code; il dev container del percorso A (`.devcontainer/percorso-a`) installa già JDK 17, Maven e Copilot CLI.

I risultati attesi sono gli stessi nei due ambienti.

## Come leggere le pagine dei lab

- Ogni passo inizia con **Perché** (lo scopo) e **Dove** (terminale o prompt di Copilot), poi il blocco da copiare e **Cosa dovresti vedere**.
- Blocco `powershell` con `PS>`: comando per il terminale di Windows. Blocco `bash` con `$`: comando per Codespaces, Linux o macOS. Il prefisso non va copiato: il pulsante "Copia" del sito lo toglie da solo.
- Quando un comando è identico nei due ambienti trovi un solo blocco (con `PS>`): in Codespaces copialo così com'è.
- Blocco `text` con `>`: prompt o slash command da scrivere **dentro** Copilot, dopo averlo avviato. Le righe che iniziano con due spazi sono la continuazione dello stesso prompt.
- I prompt sono in italiano; Copilot capisce anche l'inglese, usa la lingua del tuo team.
- Le risposte di un modello variano da una persona all'altra: conta l'esito verificabile (test verdi, file creati, diff), non il testo esatto.
- Ogni lab ha una parte base e, in fondo, un "Extra per chi finisce prima".

## Regole d'oro (dal deck)

1. Prompt = **compito + vincoli + criterio di verifica**.
2. Prima il piano, poi il codice; leggi sempre il diff.
3. Concedi solo i tool e i permessi che servono al compito.

## Se resti indietro

- Ogni lab ha una sezione "Se sei rimasto indietro" con il comando git per recuperare.
- Il branch `checkpoint/lab2` contiene FR-001 già pronta; il branch `soluzioni` contiene tutte le soluzioni.
- Disponibilità delle funzioni su GitHub.com e GHE.com: [docs/disponibilita-piattaforme.md](../docs/disponibilita-piattaforme.md).
