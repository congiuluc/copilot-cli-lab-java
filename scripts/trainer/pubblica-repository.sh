#!/usr/bin/env bash
# Pubblica questo repository (tutti i branch) su GitHub.com o GHE.com e lo rende un template.
# Uso: ./scripts/trainer/pubblica-repository.sh ORGANIZZAZIONE [NOME] [HOST_GHE] [pages|pages-privato] [public|private|internal]
#   visibilita'    predefinita: public su GitHub.com; con HOST_GHE e' obbligatoria internal o private
#                  (nelle enterprise EMU, quindi su GHE.com, esistono solo repository privati e interni)
#   pages          attiva GitHub Pages (sorgente: GitHub Actions) per il sito del corso
#   pages-privato  come sopra, con sito visibile solo a chi ha accesso al repository (solo repository non pubblici)
set -e
org="${1:?Organizzazione obbligatoria}"
nome="${2:-copilot-cli-lab-java}"
host="${3:-}"
if [ -n "$host" ]; then vis="${5:-internal}"; else vis="${5:-public}"; fi
case "$vis" in public|private|internal) ;; *) echo "Visibilita' non valida: $vis"; exit 1 ;; esac
if [ -n "$host" ] && [ "$vis" = "public" ]; then echo "Su GHE.com i repository possono essere solo private o internal"; exit 1; fi
if [ "${4:-}" = "pages-privato" ] && [ "$vis" = "public" ]; then echo "pages-privato vale solo per repository private o internal"; exit 1; fi
if [ -n "$host" ]; then export GH_HOST="$host"; fi
gh auth status
git switch main
gh repo create "$org/$nome" "--$vis" --source . --remote origin \
  --description "Laboratori del workshop GitHub Copilot CLI (progetto Java Banca Demo, scenari di fantasia)"
git push origin --all
gh repo edit "$org/$nome" --template
echo "Repository pubblicato come template ($vis)."
case "${4:-}" in
  pages|pages-privato)
    gh api --method POST "repos/$org/$nome/pages" -f build_type=workflow >/dev/null
    if [ "$4" = "pages-privato" ]; then gh api --method PUT "repos/$org/$nome/pages" -F public=false >/dev/null || echo "Visibilita' privata non impostata: controllare Settings > Pages"; fi
    gh workflow run pages.yml --repo "$org/$nome" --ref main
    echo "GitHub Pages attivo. Indirizzo del sito (dopo il primo workflow):"
    gh api "repos/$org/$nome/pages" --jq .html_url ;;
esac
