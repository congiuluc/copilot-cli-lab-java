---
name: verifica-manuale-j7
description: Prepara i passi di verifica manuale in debug locale per una modifica al modulo legacy java7-rad (in un progetto legacy come questo non ci sono test automatici). Usala quando ti chiedono come provare a mano una modifica, la checklist di collaudo o i passi di verifica da scrivere nel documento di sviluppo.
---

# Verifica manuale in debug locale (modulo java7-rad)

In un progetto legacy come questo non esistono test automatici: ogni modifica si prova a mano, in debug locale, prima del rilascio in sviluppo e collaudo. Questa skill produce i passi da eseguire. **Non scrivere test JUnit e non modificare codice.**

1. **Capisci la modifica.** Leggi il documento di sviluppo indicato dall'utente (nella cartella privata, `docs/AAAAMMGG_*.md`) e le modifiche in corso (`git status` e `git diff` su `java7-rad/`). Elenca i componenti toccati per livello: interfaccia EJB, Bean, BO, DAO/RowMapper, DTO, controller REST, configurazione, script SQL.
2. **Prepara l'avvio.** La prova in locale usa `it.workshop.hb.bo.DebugLocaleFeedback` (in RAD: Run › Debug Configurations › Java Application › "Debug locale feedback (config local)"), con il VM argument `-Dhb.config.dir=config/local`. Se la modifica richiede dati diversi (per esempio una campagna attiva), indica quale riga dei DAO in memoria della prova va adattata e con quali valori.
3. **Scrivi i passi.** Per ogni comportamento nuovo o modificato: dove mettere il breakpoint (classe e metodo), cosa eseguire, il valore atteso delle variabili o dell'output in Console, e almeno un caso negativo (dato mancante, valore non ammesso, errore del database simulato).
4. **Controlla gli ambienti.** Per ogni chiave di `config.properties`, logger di `log4j.properties` o cache di `ehcache.xml` toccata, verifica con una ricerca che sia presente in tutte le cartelle `java7-rad/config/*` e riporta una tabella ambiente × presente/assente. Proponi la prova con `-Dhb.config.dir=config/<ambiente>` per almeno un ambiente diverso da `local`.
5. **Controlla il database.** Se ci sono tabelle o colonne nuove, verifica che esista lo script in `java7-rad/sql/dba/` e scrivi le query di controllo da far eseguire ai DBA dopo il rilascio (solo `SELECT`).
6. **Consegna il risultato** in questo formato, pronto da incollare nella sezione "Passi di verifica manuale" del documento di sviluppo:

```
| # | Passo | Dove (breakpoint / file) | Atteso | Esito |
|---|---|---|---|---|
```

Lascia vuota la colonna "Esito": la compila chi esegue la prova. Se l'utente lo chiede esplicitamente, aggiorna tu il documento di sviluppo nella cartella privata; non creare mai file di documentazione dentro il repository.
