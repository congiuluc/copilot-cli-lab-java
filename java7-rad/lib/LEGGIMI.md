# Librerie del progetto RAD `hb-feedback-j7`

Questa cartella contiene i jar che RAD (o Eclipse) usa per compilare il progetto e per eseguire i test JUnit. I jar **non sono nel repository** (vedi `java7-rad/.gitignore`): si scaricano con Maven, una volta sola, dalla root del repository.

**PowerShell e bash**

```powershell
PS> mvn -f java7-rad/pom.xml dependency:copy-dependencies "-DoutputDirectory=lib" "-DincludeScope=test"
```

`-f` seleziona il POM del modulo; `outputDirectory=lib` indica la cartella di destinazione relativa al modulo; `includeScope=test` include le librerie della prova locale. Gli helper `scripts/j7/scarica-librerie.ps1` e `.sh` eseguono lo stesso comando e restano facoltativi.

Dopo lo scaricamento la cartella contiene (sono i jar indicati in `java7-rad/.classpath`):

| Jar | A cosa serve |
|---|---|
| `javaee-api-6.0.jar` | API Java EE 6 (EJB, JAX-RS): in produzione le fornisce WebSphere 8.5.5 |
| `log4j-1.2.17.jar` | log4j 1.x, logger nominati per funzionalità |
| `ehcache-core-2.6.11.jar` | cache delle liste di configurazione |
| `slf4j-api-1.6.6.jar`, `slf4j-nop-1.6.6.jar` | dipendenza di ehcache (la seconda zittisce i log di ehcache nei test) |
| `junit-4.13.2.jar`, `hamcrest-core-1.3.jar` | test JUnit 4 |

In RAD, dopo lo scaricamento: tasto destro sul progetto › **Refresh** (F5). Gli errori *Project 'hb-feedback-j7' is missing required library* spariscono.

> [!NOTE]
> Il jar `javaee-api-6.0.jar` contiene solo le firme delle API, senza implementazione: basta per compilare, non per eseguire un EJB. Per questo i test del modulo provano il BO, i DAO e la configurazione, mai il Bean o il controller REST.
