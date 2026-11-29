#!/usr/bin/env bash
# Lab 5 - Output strutturato: JSONL (un oggetto JSON per riga) da usare in script e CI.
# Solo strumenti di lettura e ricerca: --allow-all-tools (obbligatorio con -p) non concede altro.
file=report-todo.jsonl
copilot -p "Elenca i commenti TODO presenti in src/ indicando file, riga e testo. Non modificare file." \
  --available-tools='view,grep,glob' --allow-all-tools --output-format json -s > "$file"
echo "Record JSON in $file: $(grep -c . "$file")"
head -n 3 "$file"
