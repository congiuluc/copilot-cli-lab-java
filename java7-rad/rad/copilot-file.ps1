# Chiede a GitHub Copilot CLI di spiegare o rivedere il file selezionato in RAD.
# La risposta compare nella Console di RAD. Copilot vede SOLO strumenti di lettura
# (view, grep, glob): non puo' modificare file ne' eseguire comandi.
# Se esiste la cartella privata (HB_PRIVATO o C:\progetti\hb-privato) ne carica anche l'AGENTS.md.
# Lanciato da RAD: Run > External Tools > "Copilot CLI - spiega il file selezionato"
#                                         "Copilot CLI - revisione Java 7 del file selezionato"
param(
    [ValidateSet('spiega', 'rivedi')][string]$Azione = 'spiega',
    [Parameter(Mandatory = $true)][string]$File
)
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
if (-not (Test-Path $File -PathType Leaf)) {
    Write-Host "Seleziona un file nel Project Explorer (o apri un file nell'editor) e rilancia lo strumento."
    exit 1
}
$progetto = Split-Path -Parent $PSScriptRoot
$relativo = $File
if ($File.StartsWith($progetto, [System.StringComparison]::OrdinalIgnoreCase)) {
    $relativo = 'java7-rad/' + $File.Substring($progetto.Length).TrimStart('\', '/').Replace('\', '/')
}
$privato = if ($env:HB_PRIVATO) { $env:HB_PRIVATO } else { 'C:\progetti\hb-privato' }
if (Test-Path (Join-Path $privato 'AGENTS.md')) { $env:COPILOT_CUSTOM_INSTRUCTIONS_DIRS = $privato }

if ($Azione -eq 'spiega') {
    $prompt = "Spiega in italiano il file $relativo del modulo Java 7 hb-feedback-j7: a quale livello appartiene " +
              "(interfaccia EJB, Bean, BO, DAO, DTO, RowMapper, controller REST, configurazione), responsabilita', " +
              "metodi principali, chi lo chiama e cosa chiama. Massimo 20 righe. Non modificare file."
} else {
    $prompt = "Fai una revisione del file $relativo. Elenca solo i problemi di: compatibilita' con Java 7 " +
              "(costrutti o API di Java 8 e successivi), SQL con valori concatenati invece di parametri ?, " +
              "risorse JDBC non chiuse nel finally, nomi o Javadoc non in italiano, indentazione non a tab, " +
              "chiavi di configurazione, logger o cache usati ma non presenti in tutte le cartelle di java7-rad/config. " +
              "Per ogni problema: riga, rischio e correzione compatibile con Java 7. Se non trovi problemi dillo. " +
              "Non proporre refactoring non richiesti ne' test automatici. Non modificare file."
}

Write-Host "Copilot CLI ($Azione): $relativo"
Write-Host "------------------------------------------------------------"
Set-Location (Split-Path -Parent $progetto)
copilot -p $prompt -s --no-color '--available-tools=view,grep,glob' --allow-all-tools
exit $LASTEXITCODE
