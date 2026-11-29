---
applyTo: "java7-rad/**"
description: "Vincoli Java 7 e regole del progetto legacy hb-feedback-j7 (WebSphere 8.5.5, RAD)"
---

# Modulo java7-rad: Java 7 e regole del progetto legacy

Il codice di `java7-rad/` gira su **WebSphere 8.5.5 con Java 7** (Java EE 6): deve compilare con livello 1.7 e usare solo API di Java 7.

## Java 7

Non usare (Java 8 o successivi):
- lambda e method reference (`->`, `::`): usa classi anonime; le variabili locali usate in una classe anonima vanno dichiarate `final`;
- Stream API, `Optional`, `java.time` (`LocalDate`, `ChronoUnit`, `DateTimeFormatter`…);
- metodi default delle collezioni: `forEach`, `removeIf`, `getOrDefault`, `computeIfAbsent`, `List.sort`;
- `Comparator.comparing`, `thenComparing`, `reversed()`: scrivi un `Comparator` anonimo;
- `String.join`, `ThreadLocal.withInitial`, `java.util.Base64`, `Math.floorMod`, `Files.lines`;
- metodi `default` o `static` nelle interfacce, `@FunctionalInterface`, `var`, `List.of`.

Puoi usare (Java 7): diamond `<>`, multi-catch, `switch` su `String`, `java.nio.file`, `StandardCharsets`, `java.util.Objects`. Date con `java.util.Date`/`Calendar`; per sommare giorni `Calendar.add`, mai millisecondi.

## Regole del progetto

- Pattern **Interfaccia (view) → Bean `@Stateless` → BO → DAO** con DTO e RowMapper. Il Bean è un guscio sottile (CMT `REQUIRES_NEW`, errori avvolti in `ServizioEJBException("Errore in chiamata FeedbackBO.xxx")`); la logica sta nel BO.
- DAO che estendono `AbstractHbDAO`; SQL in costanti `private static final String SQL_*` con **soli parametri `?`**: mai valori concatenati nella stringa SQL. Risorse JDBC chiuse nel `finally`.
- Logger log4j 1.x nominati per funzionalità (`LogManager.getLogger("FeedbackDistinta")`); liste di configurazione con `CacheHb.leggiLista` (best-effort).
- Ogni chiave in `config.properties`, logger in `log4j.properties` o cache in `ehcache.xml` va aggiunta in **tutte** le cartelle `java7-rad/config/*` (local, svil, svil-b, coll, coll-b, prod).
- Ogni modifica di schema ha uno script per i DBA in `java7-rad/sql/dba/AAAAMMGG_<descrizione>.sql` (Oracle, note DB2, rollback commentato).
- Nomi e Javadoc in **italiano**, indentazione con **tab**, nessuna nuova dipendenza, nessun refactoring non richiesto.
- In un progetto legacy come questo non ci sono test automatici: non aggiungere test nuovi; indica sempre i passi di verifica manuale in debug locale (`DebugLocaleFeedback`). I test JUnit del workshop si eseguono con `./scripts/verifica-lab-j7.sh` (o `.ps1`) e non si modificano per farli passare.
- Mai creare o committare `AGENTS.md` o documenti `docs/AAAAMMGG_*.md` dentro il repository: sono privati.
