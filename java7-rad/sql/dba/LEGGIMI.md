# Script SQL da consegnare ai DBA

In un progetto legacy come questo gli script DDL e DML **non li esegue l'applicazione** e non c'è uno strumento di migrazione automatica: li scrive il team a mano e li consegna ai **DBA**, che li eseguono ambiente per ambiente (sviluppo, sviluppo parallelo, collaudo, collaudo parallelo, produzione).

## Convenzione

| Regola | Esempio |
|---|---|
| Un file per modifica di schema, in questa cartella | `sql/dba/20260115_campagna_feedback.sql` |
| Nome `AAAAMMGG_<descrizione>.sql`, con la stessa data e descrizione del branch `feature/<data>_<descrizione>` | branch `feature/20260115_feedback_campagne` |
| Sintassi **Oracle**; in testa una nota con le differenze per **DB2** se ce ne sono | `VARCHAR2` → `VARCHAR` |
| Intestazione con: scopo, richiesta collegata, ambienti, ordine di esecuzione | `-- Richiesta: FR-J7-01` |
| `COMMENT ON` per ogni tabella e colonna nuova | |
| In fondo lo **script di rollback, commentato**: il DBA lo usa solo se serve tornare indietro | `-- DROP TABLE ...` |
| Mai dare per scontato che una colonna nuova esista già in tutti gli ambienti | il codice deve funzionare anche con la colonna vuota (`NULL`) |

Lo schema attuale delle tabelle della funzionalità è in [`../ddl/feedback_operazione.sql`](../ddl/feedback_operazione.sql) (solo riferimento: non si riesegue).

> [!NOTE]
> Nel workshop non c'è un database: gli script si scrivono e si rivedono, non si eseguono. Il test di accettazione del Lab J7-6 controlla solo che lo script esista e contenga le istruzioni attese.
