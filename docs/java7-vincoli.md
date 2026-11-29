# Java 7: cosa si può usare nel modulo `java7-rad`

Il modulo `java7-rad` (progetto RAD `hb-feedback-j7`) gira su **WebSphere 8.5.5 con Java 7** (Java EE 6). GitHub Copilot, se non glielo si dice, scrive Java moderno (lambda, `java.time`, stream): questa pagina è il riferimento per i lab del percorso B, per le istruzioni del repository (`.github/instructions/java7.instructions.md`), per l'AGENTS.md privato e per l'hook `guardia-java7`.

## Due controlli diversi: linguaggio e API

| Controllo | Cosa blocca | Dove |
|---|---|---|
| **Livello di linguaggio 1.7** (`source`/`target` in Maven, *compliance* in RAD) | sintassi di Java 8+: lambda, method reference, metodi `default` | compilatore |
| **API di Java 7** | classi e metodi di Java 8+: `java.time`, `Optional`, `Comparator.comparing`… | Animal Sniffer in Maven; `--release 7` con JDK 9–19; in RAD solo se il progetto usa un **JRE 7** |

Con un JDK 8 e il solo livello 1.7, `LocalDate.now()` **compila** ma fallisce in produzione su Java 7 con `NoClassDefFoundError`. Per questo la build Maven del modulo esegue Animal Sniffer ([documentazione](https://www.mojohaus.org/animal-sniffer/)).

> [!NOTE]
> In RAD (Eclipse) l'ambiente di esecuzione `JavaSE-1.7` senza un JRE 7 installato si appoggia al JDK disponibile: la sintassi viene controllata, le API no. Se avete un JRE 7 (per esempio quello del vostro WebSphere), associatelo in **Window > Preferences > Java > Installed JREs > Execution Environments > JavaSE-1.7**.

## Non disponibile in Java 7 → alternativa

| Java 8 e successivi | Alternativa in Java 7 |
|---|---|
| Lambda `x -> ...`, method reference `Classe::metodo` | classe anonima (`new CaricatoreLista<String>() { ... }`, `new Comparator<CampagnaRilevazioneDTO>() { ... }`) |
| Variabili locali *effectively final* catturate da classi anonime | dichiarare la variabile `final` |
| `stream()`, `Collectors`, `IntStream` | ciclo `for` o `Iterator` |
| `Optional<T>` | `null` controllato esplicitamente, eccezione o valore di default |
| `java.time` (`LocalDate`, `ChronoUnit`, `DateTimeFormatter`) | `java.util.Date`, `Calendar`, `SimpleDateFormat` (per JDBC: `java.sql.Date`, `java.sql.Timestamp`) |
| `list.forEach`, `removeIf`, `List.sort`, `Map.getOrDefault`, `computeIfAbsent` | `for` con `Iterator`, `Collections.sort`, `containsKey` + `get`/`put` |
| `Comparator.comparing(...).thenComparing(...)`, `reversed()` | `Comparator` anonimo; `Collections.reverseOrder(c)` |
| `String.join` | `StringBuilder` in un ciclo |
| `ThreadLocal.withInitial(...)` | `new ThreadLocal<T>() { protected T initialValue() { ... } }` |
| Metodi `default` e `static` nelle interfacce, `@FunctionalInterface` | classe astratta o classe di utilità con metodi statici |
| `java.util.Base64` | `javax.xml.bind.DatatypeConverter` |
| `Math.floorMod`, `Math.addExact`, `Math.toIntExact` | calcolo esplicito con controllo dei limiti |
| `Files.lines` | `Files.readAllLines(path, charset)` o `BufferedReader` |
| `var`, `List.of`, `Map.of` (Java 9+) | tipo esplicito, `Arrays.asList`, `Collections.unmodifiableList` |

## Disponibile da Java 7: usatelo

| Funzione | Esempio |
|---|---|
| Operatore diamante | `List<String> tag = new ArrayList<>();` |
| try-with-resources | `try (BufferedReader r = new BufferedReader(...)) { ... }` (nei DAO esistenti si usa `try`/`finally`: seguite lo stile del file) |
| multi-catch | `catch (IOException \| ParseException e)` |
| `switch` su `String` | `switch (tipoDisposizione) { case "BONIFICI": ... }` |
| `java.nio.file` | `Files.readAllLines(Paths.get(f), StandardCharsets.UTF_8)` |
| `StandardCharsets`, `java.util.Objects` | `Objects.equals(a, b)`, `Objects.requireNonNull(x)` |
| Letterali con underscore | `long MILLIS_GIORNO = 86_400_000L;` |

## Date senza `java.time`: le trappole

- **Solo la data**: per confrontare giorni (per esempio "campagna attiva oggi, estremi inclusi") azzerate ora, minuti, secondi e millisecondi con `Calendar` e passate al database un `java.sql.Date`; in SQL confrontate con `<= ?` e `>= ?` (o `BETWEEN`), mai con la data concatenata nella stringa.
- **Ora legale**: un giorno non dura sempre 86.400.000 ms (il 29/03/2026 a Roma dura 23 ore). Per sommare o sottrarre giorni usate `Calendar.add(Calendar.DAY_OF_MONTH, n)`.
- **Date "aggiustate"**: `SimpleDateFormat` per default trasforma 31/02 in 03/03. Usate `setLenient(false)` e verificate anche il formato.
- **Thread-safety**: `SimpleDateFormat` non è thread-safe; create un'istanza dove serve oppure usate un `ThreadLocal` (senza `ThreadLocal.withInitial`, che è Java 8).
- **Date mutabili**: `Date` è modificabile; restituite e memorizzate copie (`new Date(d.getTime())`).

## Le regole del progetto, oltre al linguaggio

Il codice legacy ha convenzioni proprie che Copilot deve rispettare quanto la versione di Java:

| Regola | Esempio nel modulo |
|---|---|
| Pattern Interfaccia → Bean → BO → DAO (+ DTO, RowMapper) | `FeedbackService` → `FeedbackServiceBean` → `FeedbackBO` → `FeedbackDistintaDAO` |
| SQL in costanti `private static final String SQL_*`, **solo parametri `?`** | `FeedbackDistintaDAO.SQL_INSERISCI` |
| Risorse JDBC chiuse nel `finally` | `AbstractHbDAO.eseguiQuery` con `JdbcRisorse.chiudi` |
| Logger log4j 1.x per funzionalità, costante statica | `LogManager.getLogger("FeedbackDistinta")` |
| Chiavi, logger e cache in **tutte** le cartelle di `config/` | `config/*/config.properties`, `log4j.properties`, `ehcache.xml` |
| Modifiche di schema con script per i DBA | `sql/dba/AAAAMMGG_<descrizione>.sql` |
| Nomi e Javadoc in italiano, indentazione con tab | `leggiCampagneAttive`, `dividiOperazioni` |
| Nessuna nuova dipendenza, nessun refactoring non richiesto | |

## Fonti

- [JEP 182 e rimozione di `--release 7` da JDK 20 (JDK-8173605)](https://bugs.openjdk.org/browse/JDK-8173605)
- [Animal Sniffer Maven Plugin](https://www.mojohaus.org/animal-sniffer/animal-sniffer-maven-plugin/usage.html)
- [Microsoft Build of OpenJDK: installazione (JDK 11, 17, 21, 25)](https://learn.microsoft.com/en-us/java/openjdk/install)
