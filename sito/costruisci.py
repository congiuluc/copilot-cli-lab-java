#!/usr/bin/env python3
"""Costruisce il sito del corso (GitHub Pages) dai file Markdown del repository.

Le pagine e l'ordine di navigazione sono in sito/struttura.json: i Markdown restano
la fonte unica (si leggono anche su GitHub), il sito li impagina con navigazione,
ricerca, avanzamento dei passi dei laboratori e link ai file del repository.

Uso:
  python sito/costruisci.py                  # genera _site/
  python sito/costruisci.py --uscita cartella
  python sito/costruisci.py --controlla      # fallisce se trova link interni rotti

Una cartella di uscita esistente viene sostituita solo se vuota o riconosciuta come sito
generato da questo script; la radice del repository e le sue cartelle superiori sono vietate.

Anteprima locale:
  python -m http.server 8000 --directory _site   # poi apri http://localhost:8000

Dipendenze: sito/requirements.txt (markdown-it-py e Pygments).
"""
from __future__ import annotations

import argparse
import datetime
import html
import json
import os
import posixpath
import re
import shutil
import subprocess
import sys
from string import Template
from urllib.parse import unquote

from markdown_it import MarkdownIt
from pygments import highlight
from pygments.formatters import HtmlFormatter
from pygments.lexers import get_lexer_by_name
from pygments.util import ClassNotFound

QUI = os.path.dirname(os.path.abspath(__file__))
RADICE = os.path.dirname(QUI)
MARCATORE_SITO = "generato da sito/costruisci.py\n"
VOCI_SITO_GENERATO = {".nojekyll", "404.html", "assets", "corso", "docs", "index.html", "labs"}

ALIAS_LINGUAGGI = {"ps1": "powershell", "pwsh": "powershell", "sh": "bash", "shell": "bash",
                   "yml": "yaml", "md": "markdown", "text": "text", "": "text"}
TITOLI_AVVISI = {"NOTE": "Nota", "TIP": "Suggerimento", "IMPORTANT": "Importante",
                 "WARNING": "Attenzione", "CAUTION": "Cautela"}


# ---------------------------------------------------------------------------
# Struttura del sito
# ---------------------------------------------------------------------------

def carica_struttura():
    with open(os.path.join(QUI, "struttura.json"), encoding="utf-8") as f:
        struttura = json.load(f)
    pagine = []
    for sezione in struttura["sezioni"]:
        for pagina in sezione["pagine"]:
            pagina["sezione"] = sezione["titolo"]
            pagina.setdefault("tipo", sezione.get("tipo", "pagina"))
            pagina["url"] = url_di(pagina["file"])
            pagine.append(pagina)
    return struttura, pagine


def url_di(file_md):
    """Percorso di uscita (relativo alla radice del sito) di un file Markdown."""
    if file_md == "sito/home.md":
        return "index.html"
    cartella, nome = posixpath.split(file_md)
    if nome.lower() == "readme.md":
        return posixpath.join(cartella, "index.html") if cartella else "index.html"
    return posixpath.join(cartella, nome[:-3] + ".html")


def relativo(destinazione, pagina_corrente):
    """Link relativo da una pagina del sito a un'altra (funziona anche in sottocartelle)."""
    partenza = posixpath.dirname(pagina_corrente) or "."
    return posixpath.relpath(destinazione, partenza)


def base_di(pagina_corrente):
    profondita = pagina_corrente.count("/")
    return "../" * profondita if profondita else "./"


def url_repository():
    """URL del repository su GitHub.com o GHE.com, se si conosce (in GitHub Actions sempre)."""
    esplicito = os.environ.get("SITO_REPO_URL")
    if esplicito:
        return esplicito.rstrip("/")
    server, repo = os.environ.get("GITHUB_SERVER_URL"), os.environ.get("GITHUB_REPOSITORY")
    if server and repo:
        return f"{server}/{repo}"
    try:
        origine = subprocess.run(["git", "-C", RADICE, "config", "--get", "remote.origin.url"],
                                 capture_output=True, text=True, timeout=10).stdout.strip()
    except (OSError, subprocess.SubprocessError):
        origine = ""
    if origine.startswith("git@"):
        host, percorso = origine[4:].split(":", 1)
        origine = f"https://{host}/{percorso}"
    return origine[:-4] if origine.endswith(".git") else origine


def ramo_repository():
    return os.environ.get("SITO_RAMO") or os.environ.get("GITHUB_REF_NAME") or "main"


# ---------------------------------------------------------------------------
# Markdown
# ---------------------------------------------------------------------------

def evidenzia(codice, lingua, _attributi):
    lingua = (lingua or "").strip().lower()
    lingua = ALIAS_LINGUAGGI.get(lingua, lingua)
    try:
        lexer = get_lexer_by_name(lingua)
    except ClassNotFound:
        lexer = get_lexer_by_name("text")
        lingua = "text"
    corpo = highlight(codice, lexer, HtmlFormatter(nowrap=True))
    return f'<pre class="highlight" data-lingua="{html.escape(lingua)}"><code>{corpo}</code></pre>'


def testo_semplice(markdown_inline):
    testo = re.sub(r"!\[([^\]]*)\]\([^)]*\)", r"\1", markdown_inline)
    testo = re.sub(r"\[([^\]]*)\]\([^)]*\)", r"\1", testo)
    testo = re.sub(r"<[^>]+>", "", testo)
    return re.sub(r"[`*_]", "", testo).strip()


def slug(testo, usati):
    """Ancora compatibile con quelle generate da GitHub per i titoli."""
    base = re.sub(r"[^\w\- ]", "", testo.lower()).replace(" ", "-") or "sezione"
    candidato, n = base, 1
    while candidato in usati:
        candidato = f"{base}-{n}"
        n += 1
    usati.add(candidato)
    return candidato


class PercorsoUscitaNonSicuro(ValueError):
    pass


class Costruttore:
    def __init__(self, uscita):
        self.uscita = os.path.abspath(uscita)
        self.struttura, self.pagine = carica_struttura()
        self.per_file = {p["file"]: p for p in self.pagine}
        self.repo_url = url_repository()
        self.ramo = ramo_repository()
        self.link_rotti = []
        self.md = MarkdownIt("commonmark", {"html": True, "highlight": evidenzia})
        self.md.enable(["table", "strikethrough"])
        # Le regole di rendering ricevono il renderer come primo argomento: funzioni semplici, non metodi.
        costruttore = self
        def regola_link(renderer, tokens, idx, options, env):
            return costruttore._regola_link(renderer, tokens, idx, options, env)
        def regola_html(renderer, tokens, idx, options, env):
            return costruttore._regola_html(renderer, tokens, idx, options, env)
        self.md.add_render_rule("link_open", regola_link)
        self.md.add_render_rule("html_block", regola_html)
        self.md.add_render_rule("html_inline", regola_html)
        with open(os.path.join(QUI, "modello.html"), encoding="utf-8") as f:
            self.modello = Template(f.read())

    # -- link --------------------------------------------------------------
    def _regola_link(self, renderer, tokens, idx, options, env):
        token = tokens[idx]
        href = token.attrGet("href") or ""
        nuovo, esterno = self.risolvi(href, env["file"], env["url"])
        token.attrSet("href", nuovo)
        if esterno:
            token.attrSet("target", "_blank")
            token.attrSet("rel", "noopener")
        return renderer.renderToken(tokens, idx, options, env)

    def _regola_html(self, renderer, tokens, idx, options, env):
        """Riscrive anche i link dentro l'HTML scritto a mano nei Markdown (per esempio le schede)."""
        def sostituisci(m):
            nuovo, esterno = self.risolvi(html.unescape(m.group(1)), env["file"], env["url"])
            extra = ' target="_blank" rel="noopener"' if esterno else ""
            return f'href="{html.escape(nuovo)}"{extra}'
        return re.sub(r'href="([^"]*)"', sostituisci, tokens[idx].content)

    def risolvi(self, href, file_md, url_pagina):
        if re.match(r"^[a-z][a-z0-9+.-]*:", href, re.I):
            return href, href.startswith(("http://", "https://"))
        if href.startswith("#") or not href:
            return href, False
        percorso, _, ancora = href.partition("#")
        ancora = f"#{ancora}" if ancora else ""
        destinazione = posixpath.normpath(posixpath.join(posixpath.dirname(file_md), unquote(percorso)))
        if destinazione.startswith(".."):
            self.link_rotti.append((file_md, href))
            return href, False
        candidati = [destinazione, posixpath.join(destinazione, "README.md")]
        for candidato in candidati:
            if candidato in self.per_file:
                return relativo(url_di(candidato), url_pagina) + ancora, False
        assoluto = os.path.join(RADICE, *destinazione.split("/"))
        if os.path.exists(assoluto):
            if self.repo_url:
                tipo = "tree" if os.path.isdir(assoluto) else "blob"
                return f"{self.repo_url}/{tipo}/{self.ramo}/{destinazione}{ancora}", True
            return href, False
        self.link_rotti.append((file_md, href))
        return href, False

    # -- singola pagina ------------------------------------------------------
    def converti(self, pagina):
        with open(os.path.join(RADICE, *pagina["file"].split("/")), encoding="utf-8") as f:
            sorgente = f.read()
        env = {"file": pagina["file"], "url": pagina["url"]}
        tokens = self.md.parse(sorgente, env)
        usati, indice, titolo = set(), [], pagina.get("titolo")
        for i, token in enumerate(tokens):
            if token.type != "heading_open":
                continue
            testo = testo_semplice(tokens[i + 1].content)
            ancora = slug(testo, usati)
            token.attrSet("id", ancora)
            livello = int(token.tag[1])
            if livello == 1 and not titolo:
                titolo = testo
            if livello in (2, 3):
                indice.append((livello, testo, ancora))
        corpo = self.md.renderer.render(tokens, self.md.options, env)
        corpo = re.sub(r"<blockquote>\s*<p>\[!(NOTE|TIP|IMPORTANT|WARNING|CAUTION)\]\s*(.*?)</blockquote>",
                       self._avviso, corpo, flags=re.S)
        corpo = re.sub(r"<table>", '<div class="tabella"><table>', corpo).replace("</table>", "</table></div>")
        pagina["titolo_completo"] = titolo or pagina["file"]
        pagina["indice"] = indice
        pagina["html"] = corpo
        pagina["testo"] = re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", " ", corpo))).strip()

    @staticmethod
    def _avviso(m):
        tipo = m.group(1)
        return (f'<div class="avviso avviso-{tipo.lower()}"><p class="avviso-titolo">{TITOLI_AVVISI[tipo]}</p>'
                f"<p>{m.group(2).strip()}</div>")

    # -- impaginazione ---------------------------------------------------------
    def navigazione(self, corrente):
        parti = ['<nav class="menu" aria-label="Indice del corso">']
        for sezione in self.struttura["sezioni"]:
            aperta = any(p["url"] == corrente["url"] for p in sezione["pagine"])
            parti.append(f'<details class="menu-sezione"{" open" if aperta or sezione.get("aperta") else ""}>'
                         f'<summary>{html.escape(sezione["titolo"])}</summary><ul>')
            for p in sezione["pagine"]:
                attuale = ' aria-current="page"' if p["url"] == corrente["url"] else ""
                etichetta = html.escape(p.get("breve") or p["titolo_completo"])
                lab = f' data-lab="{p["url"]}"' if p["tipo"] == "lab" else ""
                parti.append(f'<li><a href="{relativo(p["url"], corrente["url"])}"{attuale}{lab}>'
                             f'<span class="menu-testo">{etichetta}</span><span class="menu-stato"></span></a></li>')
            parti.append("</ul></details>")
        parti.append("</nav>")
        return "".join(parti)

    def indice_pagina(self, pagina):
        if len(pagina["indice"]) < 2:
            return ""
        voci = "".join(f'<li class="livello-{l}"><a href="#{a}">{html.escape(t)}</a></li>'
                       for l, t, a in pagina["indice"])
        return f'<nav class="in-pagina" aria-label="In questa pagina"><p>In questa pagina</p><ul>{voci}</ul></nav>'

    def scrivi_pagina(self, pagina, precedente, successiva):
        url = pagina["url"]
        def freccia(p, classe, etichetta):
            if not p:
                return "<span></span>"
            return (f'<a class="{classe}" href="{relativo(p["url"], url)}"><small>{etichetta}</small>'
                    f'<span>{html.escape(p["titolo_completo"])}</span></a>')
        modifica = ""
        if self.repo_url and pagina["file"] in self.per_file:
            modifica = (f'<a class="modifica" href="{self.repo_url}/blob/{self.ramo}/{pagina["file"]}" '
                        f'target="_blank" rel="noopener">Vedi il file Markdown sul repository</a>')
        contenuto = self.modello.substitute(
            titolo_pagina=html.escape(pagina["titolo_completo"]),
            titolo_sito=html.escape(self.struttura["titolo"]),
            sottotitolo_sito=html.escape(self.struttura.get("sottotitolo", "")),
            base=base_di(url),
            home=relativo("index.html", url),
            nav=self.navigazione(pagina),
            indice=self.indice_pagina(pagina),
            sezione=html.escape(pagina["sezione"]),
            tipo=pagina["tipo"],
            url_pagina=url,
            contenuto=pagina["html"],
            precedente=freccia(precedente, "precedente", "← Precedente"),
            successiva=freccia(successiva, "successiva", "Successiva →"),
            modifica=modifica,
            repo=(f'<a href="{self.repo_url}" target="_blank" rel="noopener">Repository</a>'
                  if self.repo_url else ""),
            data=datetime.date.today().strftime("%d/%m/%Y"),
        )
        destinazione = os.path.join(self.uscita, *url.split("/"))
        os.makedirs(os.path.dirname(destinazione), exist_ok=True)
        with open(destinazione, "w", encoding="utf-8", newline="\n") as f:
            f.write(contenuto)

    def costruisci(self):
        self._prepara_uscita()
        for pagina in self.pagine:
            self.converti(pagina)
        for i, pagina in enumerate(self.pagine):
            precedente = self.pagine[i - 1] if i > 0 else None
            successiva = self.pagine[i + 1] if i + 1 < len(self.pagine) else None
            self.scrivi_pagina(pagina, precedente, successiva)
        self.risorse()
        self.pagina_404()
        with open(os.path.join(self.uscita, ".nojekyll"), "w", encoding="utf-8") as f:
            f.write(MARCATORE_SITO)
        return len(self.pagine)

    def _prepara_uscita(self):
        uscita_originale = self.uscita
        uscita = os.path.realpath(uscita_originale)
        radice = os.path.realpath(RADICE)
        try:
            comune = os.path.commonpath((radice, uscita))
        except ValueError:
            comune = ""
        if os.path.normcase(comune) == os.path.normcase(uscita):
            raise PercorsoUscitaNonSicuro(
                f"La cartella di uscita non puo' essere la radice del repository o una sua cartella superiore: {uscita}"
            )
        if os.path.islink(uscita_originale):
            raise PercorsoUscitaNonSicuro(f"La cartella di uscita non puo' essere un collegamento simbolico: {uscita_originale}")
        if os.path.exists(uscita):
            if not os.path.isdir(uscita):
                raise PercorsoUscitaNonSicuro(f"La cartella di uscita esiste ma non e' una directory: {uscita}")
            voci = set(os.listdir(uscita))
            if voci and not self._e_sito_generato(uscita, voci):
                raise PercorsoUscitaNonSicuro(
                    f"La cartella di uscita contiene file non riconosciuti come sito generato: {uscita}"
                )
            if voci:
                shutil.rmtree(uscita)
            else:
                os.rmdir(uscita)
        self.uscita = uscita
        os.makedirs(self.uscita)

    @staticmethod
    def _e_sito_generato(uscita, voci):
        if voci != VOCI_SITO_GENERATO:
            return False
        marcatore = os.path.join(uscita, ".nojekyll")
        try:
            with open(marcatore, encoding="utf-8") as file:
                contenuto = file.read()
        except OSError:
            return False
        if contenuto == MARCATORE_SITO:
            return True
        return (
            contenuto == ""
            and all(os.path.isfile(os.path.join(uscita, nome)) for nome in ("404.html", "index.html"))
            and all(os.path.isdir(os.path.join(uscita, nome)) for nome in ("assets", "corso", "docs", "labs"))
        )

    def risorse(self):
        cartella = os.path.join(self.uscita, "assets")
        shutil.copytree(os.path.join(QUI, "assets"), cartella)
        with open(os.path.join(cartella, "codice.css"), "w", encoding="utf-8") as f:
            f.write(HtmlFormatter(style="github-dark").get_style_defs(".tema-scuro .highlight"))
            f.write("\n")
            f.write(HtmlFormatter(style="default").get_style_defs(".tema-chiaro .highlight"))
        indice = [{"t": p["titolo_completo"], "u": p["url"], "s": p["sezione"],
                   "h": [t for _, t, _ in p["indice"]], "x": p["testo"][:6000]} for p in self.pagine]
        with open(os.path.join(cartella, "indice-ricerca.js"), "w", encoding="utf-8") as f:
            f.write("window.INDICE_RICERCA = ")
            json.dump(indice, f, ensure_ascii=False, separators=(",", ":"))
            f.write(";\n")
        open(os.path.join(self.uscita, ".nojekyll"), "w").close()

    def pagina_404(self):
        pagina = {"file": "404", "url": "404.html", "titolo_completo": "Pagina non trovata", "sezione": "",
                  "tipo": "pagina", "indice": [],
                  "html": '<h1>Pagina non trovata</h1><p>La pagina cercata non esiste. '
                          'Torna alla <a href="./index.html">pagina iniziale del corso</a>.</p>'}
        self.scrivi_pagina(pagina, None, None)


def main():
    parser = argparse.ArgumentParser(description="Genera il sito del corso per GitHub Pages")
    parser.add_argument("--uscita", default=os.path.join(RADICE, "_site"))
    parser.add_argument("--controlla", action="store_true", help="errore se ci sono link interni rotti")
    argomenti = parser.parse_args()
    costruttore = Costruttore(os.path.abspath(argomenti.uscita))
    try:
        totale = costruttore.costruisci()
    except PercorsoUscitaNonSicuro as errore:
        parser.error(str(errore))
    print(f"Sito generato in {argomenti.uscita}: {totale} pagine")
    if not costruttore.repo_url:
        print("Nota: URL del repository sconosciuto, i link ai file del repository restano relativi "
              "(imposta SITO_REPO_URL per l'anteprima locale).")
    for file_md, href in costruttore.link_rotti:
        print(f"Link non risolto in {file_md}: {href}", file=sys.stderr)
    if argomenti.controlla and costruttore.link_rotti:
        sys.exit(1)


if __name__ == "__main__":
    main()
