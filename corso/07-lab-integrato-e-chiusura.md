# Modulo 7 · Lab integrato, best practice e chiusura

**Orario:** 3:25 – 4:00 · **Formato:** pratica · **Laboratori:** [Lab 6 · Lab integrato: FR-002 dal piano alla pull request](../labs/06-lab-integrato.md) (percorso A) · [Lab J7-6 · Lab integrato: campagne di rilevazione](../labs/java7-rad/06-lab-integrato-campagne.md) (percorso B) · [Lab R-6 · Lab integrato: FR-R-02 dal piano alla pull request](../labs/react/06-lab-integrato.md) (percorso C)

## Obiettivi

- Portare un compito reale dal piano alla pull request con tutto ciò che avete visto.
- Gestire autonomia e costi: autopilot con un tetto di AI credits.
- Fissare le buone pratiche per il team.

## Parole nuove

| Parola | In una frase |
|---|---|
| autopilot | modalità in cui l'agente continua da solo fino al completamento del compito |
| AI credits | l'unità con cui si misura il consumo di Copilot; dipende da token e modello |
| subagente | un agente secondario, con il proprio contesto, a cui l'agente principale affida una parte del lavoro |
| pull request | la proposta di unire un branch, che i colleghi rivedono prima del merge |

## Più autonomia, più controllo

| Modalità | Come | Quando |
|---|---|---|
| Plan | `/plan`, `Shift+Tab` o `copilot --plan` | sempre, prima di modifiche su più file |
| Standard | `copilot` | implementazione passo per passo, con i permessi richiesti di volta in volta |
| Autopilot | `Shift+Tab`, `/autopilot` o `copilot --autopilot` | compito ben delimitato, permessi già limitati |
| Obiettivo e budget | `/autopilot OBIETTIVO --max-ai-credits N` | autopilot che si ferma al tetto di crediti |
| Fleet | `/fleet PROMPT` | parti indipendenti del compito in parallelo con subagenti |

```text
> /autopilot Implementa il piano approvato e fai passare i test di accettazione --max-ai-credits 20
```

Prima di dare autonomia, limitate i permessi all'avvio (per esempio `--allow-tool='shell(mvn:*)' --deny-tool='shell(git push)'`). Con `--plan --mode autopilot` la CLI passa dal piano all'implementazione senza attendere la vostra approvazione: usatelo solo per compiti piccoli.

## Percorso B: il lab integrato

Nel Lab J7-6 implementate le campagne di rilevazione seguendo il piano del Lab J7-2, un livello alla volta, sul branch `feature/20260115_feedback_campagne`:

1. script SQL per i DBA (nuova tabella e nuova colonna);
2. DTO, RowMapper e DAO con SQL in costanti e parametri `?`;
3. cache ehcache con chiave per giorno, a "miglior sforzo" (se fallisce, la configurazione resta valida);
4. BO, Bean e interfaccia;
5. servizio REST `/feedback/configurazione`;
6. cache in `ehcache.xml` di **tutti** gli ambienti;
7. documento di sviluppo privato aggiornato con i passi di verifica manuale.

Poi revisione con l'agente `revisore-java7` e commit **senza** file privati.

```powershell
PS> mvn -f java7-rad/pom.xml clean verify "-Dj7lab6=true"
```

Lo stesso comando funziona in bash: `clean` evita risultati residui, `verify` include Animal Sniffer, `-Dj7lab6=true` aggiunge i test di accettazione. Attesi 29 test eseguiti e nessun fallimento: una build verde senza il profilo non dimostra l'implementazione della richiesta.

## Prompt efficaci

- **Siate specifici**: linguaggio e versione (Java 7!), librerie, input e output attesi, vincoli.
- **Scomponete**: passi piccoli invece di un'intera funzionalità in un colpo.
- **Date un criterio di verifica**: test, risultati attesi, criteri di accettazione.
- **Iterate e correggete presto**: reindirizzate appena l'agente sbanda (`Ctrl+Q` per accodare, `Esc` per fermare).
- **Fatevi fare domande** sui compiti ambigui: in modalità plan Copilot le fa da solo.

## Sessioni, contesto e AI credits

- Una sessione per compito, con un nome (`copilot -n NOME`); `/compact` quando il contesto si riempie; `/context` per vedere quanto ne usate.
- Modello adeguato al compito (`/model`, o `auto`); pianificate prima di implementare; pochi tool attivi.
- Istruzioni concise e limitate con `applyTo`; `/usage` mostra il consumo della sessione.
- In Codespaces: fermate il codespace nelle pause e eliminatelo a fine corso ([come fare](codespaces.md#fermare-riprendere-ed-eliminare-il-codespace)).

## Percorso di adozione del team

1. Un `copilot-instructions.md` condiviso e, per i moduli legacy, istruzioni per percorso come `java7.instructions.md`.
2. Agenti di sola lettura per revisione e analisi.
3. Hook per le regole che non si negoziano (comandi distruttivi, versione di Java, file privati).
4. Governance centrale di server MCP, hook e permessi.
5. Misurare qualità, tempo risparmiato e difetti intercettati.

## Disponibilità

| Funzione | GitHub.com | GHE.com (data residency) | Fonte |
|---|---|---|---|
| Autopilot, `/autopilot --max-ai-credits`, `/fleet` | ✓ | ✓ (funzioni della CLI GA) | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| `/pr create` | ✓ | non documentato | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |
| `/delegate` (Copilot cloud agent) | ✓ | ✓ cloud agent supportato con la data residency | [Changelog data residency](https://github.blog/changelog/2026-04-13-copilot-data-residency-in-us-eu-and-fedramp-compliance-now-available/) |
| `/usage` | ✓ | ✓ (funzioni della CLI GA) | [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) |

## Verifica rapida

<details>
<summary>Quando conviene l'autopilot e quando no?</summary>

Conviene per compiti piccoli, ben definiti e con un criterio di verifica chiaro, con permessi già limitati e un tetto di crediti. Non conviene per modifiche ampie o ambigue: lì serve prima il piano e la vostra revisione passo per passo.

</details>

<details>
<summary>Nel percorso B, perché la cache va aggiunta in tutti gli <code>ehcache.xml</code>?</summary>

Perché la configurazione è per ambiente: se manca in un ambiente, il codice funziona in locale e fallisce in collaudo o in produzione (lo stesso tipo di errore di BUG-J7-01).

</details>

<details>
<summary>Che cosa controllate prima di aprire la pull request?</summary>

Il diff (`/diff`), la revisione (`/review` o l'agente revisore), l'esito del comando Maven del lab (test eseguiti, falliti e saltati) e, nel percorso B, che nel commit non ci siano `AGENTS.md` né documenti privati.

</details>

## Per continuare

- Documentazione: [Copilot CLI](https://docs.github.com/copilot/how-tos/copilot-cli) · [Command reference](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [Custom instructions](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions) · [Hooks](https://docs.github.com/en/copilot/reference/hooks-reference)
- Microsoft Learn: [GitHub Copilot Fundamentals, parte 1](https://learn.microsoft.com/en-us/training/paths/copilot/) e [parte 2](https://learn.microsoft.com/en-us/training/paths/gh-copilot-2/)
- Il vostro riferimento rapido: [cheatsheet di Copilot CLI](cheatsheet-copilot-cli.md).
- Pratica: un progetto Java non produttivo, un bug, un test che fallisce, una piccola funzionalità; ripetete il ciclo plan, implement, verify, review e salvate nel repository i prompt e le istruzioni che funzionano.
