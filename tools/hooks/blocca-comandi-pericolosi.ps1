# Hook preToolUse di GitHub Copilot CLI (Windows): nega i comandi distruttivi.
# Riceve il payload JSON su stdin e, se serve, risponde con una decisione JSON su stdout.
# Termina SEMPRE con exit 0: per preToolUse un errore dell'hook nega OGNI comando (fail-closed).
$ErrorActionPreference = 'SilentlyContinue'
$payload = [Console]::In.ReadToEnd()
$regole = @(
    @{ Pattern = 'git\s+push[^"]*(--force|\s-f\b)'; Motivo = "git push --force non e' consentito: usa una pull request" },
    @{ Pattern = 'git\s+reset\s+--hard';           Motivo = "git reset --hard cancella il lavoro non salvato: chiedi conferma al trainer" },
    @{ Pattern = '\brm\s+-[a-z]*(rf|fr)';           Motivo = "rm -rf non e' consentito in questo repository" },
    @{ Pattern = 'Remove-Item[^"]*-Recurse';        Motivo = "Remove-Item -Recurse non e' consentito in questo repository" },
    @{ Pattern = '\bmvn[^"]*\sdeploy\b';            Motivo = "mvn deploy non e' consentito nei laboratori" }
)
foreach ($regola in $regole) {
    if ($payload -match $regola.Pattern) {
        @{ permissionDecision = 'deny'; permissionDecisionReason = $regola.Motivo } | ConvertTo-Json -Compress
        exit 0
    }
}
exit 0
