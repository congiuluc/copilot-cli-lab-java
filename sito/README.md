# Generatore del sito del corso (GitHub Pages)

Il sito non ha contenuti propri: impagina i Markdown del repository (`corso/`, `labs/`, `docs/` e `sito/home.md`) aggiungendo navigazione, ricerca, copia dei comandi e avanzamento dei passi dei laboratori.

| File | A cosa serve |
|---|---|
| `struttura.json` | sezioni del menu, ordine delle pagine, titoli brevi; `"tipo": "lab"` attiva la spunta dei passi |
| `costruisci.py` | genera `_site/`: converte i Markdown, riscrive i link (`.md` → pagina del sito, altri file → repository su GitHub), crea l'indice di ricerca |
| `modello.html` | struttura comune delle pagine |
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

Pubblicazione: [`.github/workflows/pages.yml`](../.github/workflows/pages.yml) · documentazione: [Using custom workflows with GitHub Pages](https://docs.github.com/en/pages/getting-started-with-github-pages/using-custom-workflows-with-github-pages).
