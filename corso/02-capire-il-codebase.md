# Modulo 2 · Capire il codebase

**Orario:** 0:20 – 0:45 · **Formato:** demo · **Laboratori:** [Lab 1 · Capire il codebase](../labs/01-capire-il-codebase.md) (percorso A) · [Lab J7-1 · Capire il codice legacy e dare il contesto](../labs/java7-rad/01-capire-e-dare-contesto.md) (percorso B) · [Lab R-1 · Capire il codebase React](../labs/react/01-capire-il-codebase.md) (percorso C)

## Obiettivi

- Dare a Copilot il contesto giusto con `@file`, `#issue` e `!comando`.
- Esplorare un progetto **in sola lettura**, senza rischiare modifiche.
- Scrivere prompt efficaci: **compito + vincoli + criterio di verifica**.
- Scegliere il modello in modo consapevole (qualità, costo, policy).

## Parole nuove

| Parola | In una frase |
|---|---|
| contesto | tutto ciò che il modello "vede" mentre risponde: il tuo prompt, i file citati, le istruzioni, l'output dei tool |
| tool | un'azione che l'agente può compiere: leggere (`view`), cercare (`grep`, `glob`), modificare (`edit`, `create`), eseguire comandi (`bash`/`powershell`) |
| modello | il modello di linguaggio che genera le risposte; si sceglie con `/model` |
| finestra di contesto | quanto contesto il modello può tenere insieme; `/context` mostra quanto ne state usando |

## Quale strumento per quale compito

| Voglio… | Uso | Come inizio |
|---|---|---|
| capire un file o un flusso | prompt + `@file` | `Spiega come @src/.../BonificoService.java calcola la commissione` |
| collegare issue o PR | `#numero` | `Riassumi #3 e indica i moduli coinvolti` |
| guardare senza toccare | avvio in sola lettura | `copilot --available-tools='view,grep,glob'` |
| pianificare senza modificare | `/plan` | `/plan Aggiungi l'estratto conto per periodo` |
| implementare e verificare | modalità standard | `Implementa il piano, esegui i test e riassumi` |
| rivedere le modifiche | `/diff` · `/review` | prima di commit o PR |
| annullare un passo | `/rewind` | torna indietro di un turno e ripristina i file |
| automatizzare uno step | `copilot -p` | `-s` o `--output-format json` in uno script |

Regola d'oro: **concedete solo i tool e i permessi necessari al compito**.

## Contesto: tre simboli da ricordare

- `@percorso/file` aggiunge il contenuto di un file alla richiesta; potete citarne più di uno.
- `#123` porta nel contesto una issue o una pull request del repository su GitHub.
- `!comando` esegue un comando nella shell **senza** passare dal modello: l'output lo vedete voi, Copilot no.

```text
> Spiega cosa fa @src/main/java/it/workshop/banca/servizi/CalcolatoreCommissioni.java e quali test lo coprono. Non modificare file.
> !git log --oneline -5
```

## Esplorare in sola lettura

Per i primi passi in un codebase sconosciuto (o di produzione) togliete al modello gli strumenti di modifica: con `--available-tools` vede **solo** i tool elencati.

**Windows (PowerShell)**

```powershell
PS> copilot --available-tools='view,grep,glob'
```

**Codespaces / Linux / macOS (bash)**

```bash
$ copilot --available-tools='view,grep,glob'
```

Anche senza questa opzione, scrivere "Non modificare file" nel prompt aiuta; ma è una richiesta, non una garanzia.

## Dal prompt vago al prompt efficace

| Obiettivo | Prompt debole | Prompt efficace |
|---|---|---|
| Capire il codice | "Spiegami questo" | "Traccia come un bonifico arriva al repository partendo da @BonificoService.java. Non modificare file." |
| Test | "Scrivi i test" | "Copri importo zero, soglia 5.000,00 inclusa ed esclusa; usa i dati di DatiDiProva; esegui il test" |
| Correggere | "Correggi il bug" | "Il test X fallisce: trova la causa, correggi l'implementazione senza cambiare il test, esegui il test" |
| Refactoring | "Sistema questo codice" | "Estrai la validazione in un metodo, API pubblica invariata, aggiorna i chiamanti, esegui i test" |

> [!TIP]
> Nel percorso B il **vincolo** più importante è la versione di Java: "solo Java 7: niente lambda, `java.time`, stream". Senza questo vincolo Copilot scrive Java moderno. Il secondo vincolo è il pattern del progetto: Interfaccia → Bean → BO → DAO, con SQL solo nei DAO e con parametri `?`.

## Percorso B: la mappa del modulo legacy

Nel Lab J7-1 chiedete a Copilot di ricostruire, in sola lettura, la mappa della funzione "feedback sulle distinte":

| Livello | Ruolo | Esempio |
|---|---|---|
| Interfaccia (view) | contratto dell'EJB | `it.workshop.hb.ejb.view.FeedbackService` |
| Bean | guscio sottile: transazione e gestione delle eccezioni | `it.workshop.hb.ejb.FeedbackServiceBean` |
| BO | logica applicativa | `it.workshop.hb.bo.FeedbackBO` |
| DAO + DTO + RowMapper | accesso al database con SQL in costanti | `it.workshop.hb.feedback.dao.*` |
| REST | servizio `/feedback` (`/parametri`, `/inserisci`) | `it.workshop.hb.rest.ws.Feedback` |
| Configurazione | un file per ambiente in `java7-rad/config/<ambiente>/` | `config.properties`, `log4j.properties`, `ehcache.xml` |

```text
> Ricostruisci il flusso di POST /feedback/inserisci dal controller REST al DAO: per ogni livello indica classe, metodo e responsabilità.
  Non modificare file.
```

## Modelli

- Il modello si sceglie con `/model` o `copilot --model MODELLO`; `auto` lascia scegliere a Copilot. Il livello di ragionamento si imposta con `--reasoning-effort`. I modelli che vedete dipendono dal piano, dalle policy dell'organizzazione e, su GHE.com, dalla regione.
- Contesto esteso e ragionamento elevato consumano più AI credits: usateli sui compiti complessi.
- Il catalogo cambia spesso: un agente o uno script che fissa un modello ritirato va aggiornato.

## Disponibilità

| Funzione | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| `@file`, `!comando`, `/plan`, `/diff`, `/review`, `/context` | ✓ | ✓ (funzioni della CLI GA) | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| `#numero` (issue e PR nel contesto) | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| `--available-tools` (sola lettura) | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| Selezione del modello `/model`, `--model` | ✓ | ✓ solo modelli della regione se è attiva la policy di data residency | [Copilot with data residency](https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency/github-copilot-with-data-residency) |

## Verifica rapida

<details>
<summary>Che differenza c'è tra <code>!mvn test</code> e "esegui i test"?</summary>

Con `!` il comando lo eseguite voi e l'output non entra nel contesto del modello. Chiedendo "esegui i test" è l'agente a eseguire Maven (con il vostro permesso) e a leggere il risultato per decidere il passo successivo.

</details>

<details>
<summary>Come siete sicuri che Copilot non modifichi nulla mentre esplorate?</summary>

Avviando la CLI con `--available-tools='view,grep,glob'`: il modello vede solo strumenti di lettura e ricerca. "Non modificare file" nel prompt è utile ma resta una richiesta.

</details>

<details>
<summary>Quali sono le tre parti di un prompt efficace?</summary>

Compito (cosa fare), vincoli (cosa non toccare, versione di Java, pattern del progetto), criterio di verifica (quale test o comando dimostra che è fatto).

</details>

## Fonti ufficiali

- [Command reference di Copilot CLI](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [GitHub Copilot CLI (concetti, modelli)](https://docs.github.com/en/copilot/concepts/copilot-surfaces/copilot-cli)
- Microsoft Learn: [Introduction to prompt engineering with GitHub Copilot (percorso GitHub Copilot Fundamentals)](https://learn.microsoft.com/en-us/training/paths/copilot/)

Comandi del modulo: [cheatsheet · Scorciatoie](cheatsheet-copilot-cli.md#3-scorciatoie-da-tastiera) e [Ricette](cheatsheet-copilot-cli.md#9-ricette-per-il-workshop).
