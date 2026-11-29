# Lab 5 - Output strutturato: JSONL (un oggetto JSON per riga) da usare in script e CI.
# Il modello vede solo i tool di lettura e ricerca: per questo --allow-all-tools
# (obbligatorio in modalita' non interattiva) non concede altro.
$file = 'report-todo.jsonl'
copilot -p "Elenca i commenti TODO presenti in src/ indicando file, riga e testo. Non modificare file." `
    --available-tools='view,grep,glob' --allow-all-tools --output-format json -s | Out-File -Encoding utf8 $file
$record = Get-Content $file | Where-Object { $_.Trim() } | ForEach-Object { $_ | ConvertFrom-Json }
Write-Host "Record JSON in ${file}: $(@($record).Count)" -ForegroundColor Cyan
$record | Select-Object -First 3 | ConvertTo-Json -Depth 5
