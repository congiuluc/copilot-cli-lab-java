# Generatore del sito del corso (GitHub Pages)

Il sito non ha contenuti propri: impagina i Markdown del repository (`corso/`, `labs/`, `docs/` e `sito/home.md`) aggiungendo navigazione, ricerca, copia dei comandi e avanzamento dei passi dei laboratori.

| File | A cosa serve |
|---|---|
| `struttura.json` | sezioni del menu, ordine delle pagine, titoli brevi; `"tipo": "lab"` attiva la spunta dei passi, `"tipo": "presentazione"` genera una presentazione a slide |
| `costruisci.py` | genera `_site/`: converte i Markdown, riscrive i link (`.md` → pagina del sito, altri file → repository su GitHub), crea l'indice di ricerca |
| `modello.html` | struttura comune delle pagine |
| `presentazione.html` · `assets/presentazione.css` · `assets/presentazione.js` | modello e motore delle presentazioni (JavaScript interno, nessuna dipendenza esterna) |
| `assets/stile.css` · `assets/sito.js` | tema GitHub scuro/chiaro con elementi Fluent 2; passi, copia, ricerca, menu |
| `home.md` | pagina iniziale del sito |
| `requirements.txt` | dipendenze Python: `markdown-it-py` e `Pygments` |

## Anteprima locale

```powershell
PS> py -m pip install -r sito/requirements.txt
PS> py sito/costruisci.py --controlla
PS> py -m http.server 8000 --directory _site      # apri http://localhost:8000
```

Su macOS/Linux usate `python3` al posto di `py`. Per avere nell'anteprima anche i link ai file del repository: `$env:SITO_REPO_URL = "https://github.com/ORG/copilot-cli-lab-java"`.

## Regole per chi scrive i Markdown

- Nei lab ogni passo è un titolo `### N. Titolo`: sul sito diventa una voce con la spunta **Fatto**.
- I link relativi ad altri Markdown pubblicati diventano link tra pagine del sito; i link a file non pubblicati (codice, script) puntano al file sul repository.
- Gli avvisi in stile GitHub (`> [!NOTE]`, `> [!TIP]`, `> [!WARNING]`…) vengono resi come riquadri colorati, come su GitHub.
- `--controlla` fa fallire la build se un link interno non porta a nulla: lo esegue anche la CI.
- `--uscita` può indicare una cartella nuova o vuota; una cartella esistente non vuota viene sostituita solo se riconosciuta come sito generato. La radice del repository e le sue cartelle superiori non sono destinazioni valide.
- Una nuova pagina va aggiunta in `struttura.json`, altrimenti non compare nel sito (e i link verso di essa puntano al repository).

## Presentazioni

Una pagina con `"tipo": "presentazione"` (per esempio [`corso/presentazione-trainer.md`](../corso/presentazione-trainer.md)) diventa una presentazione a schermo intero, fuori dalla sequenza "Precedente / Successiva".

- Una riga con solo `---` separa le slide (non si possono usare righe orizzontali dentro una slide); dentro i blocchi di codice resta testo.
- Da una riga che inizia con `Note:` fino alla fine della slide ci sono le **note del trainer**: non compaiono sulla slide, solo nel pannello note e nella vista relatore.
- `<!-- slide: classe -->` aggiunge una classe alla slide: `titolo` (copertina), `sezione` (inizio modulo), `lab` (consegna di un laboratorio), `pausa`, `densa` (testo più piccolo).
- Le slide sono progettate a 1280×720 e scalate sulla finestra: se una slide trabocca, dividetela o usate `densa`.
- Comandi: frecce, `Spazio` e `PagSu/PagGiù` per muoversi, numero + `Invio` per saltare, `O` panoramica, `N` note, `S` vista relatore in una nuova finestra (sincronizzata, richiede `http://`), `F` schermo intero, `T` tema, `?` aiuto. Il pulsante stampa produce un PDF con una slide per pagina.

Pubblicazione: [`.github/workflows/pages.yml`](../.github/workflows/pages.yml) · documentazione: [Using custom workflows with GitHub Pages](https://docs.github.com/en/pages/getting-started-with-github-pages/using-custom-workflows-with-github-pages).
