# Pubblica questo repository (tutti i branch) su GitHub.com o GHE.com e lo rende un template.
# Predefinito: repository PUBBLICO su GitHub.com (tutti i contenuti sono di fantasia).
# Su GHE.com, e in generale nelle enterprise con Enterprise Managed Users, esistono solo
# repository privati e interni: usare -Visibilita internal (o private).
# Con -AbilitaPages attiva GitHub Pages (sorgente: GitHub Actions) per il sito del corso;
# con -PagesPrivato il sito e' visibile solo a chi ha accesso al repository (solo repository non pubblici, piani Enterprise).
# Richiede GitHub CLI 'gh' autenticata con un account che puo' creare repository nell'organizzazione.
# Esempi:
#   ./scripts/trainer/pubblica-repository.ps1 -Organizzazione formazione-copilot -AbilitaPages
#   ./scripts/trainer/pubblica-repository.ps1 -Organizzazione formazione -GheHost contoso.ghe.com -Visibilita internal -AbilitaPages -PagesPrivato
param(
    [Parameter(Mandatory = $true)][string]$Organizzazione,
    [string]$Nome = 'copilot-cli-lab-java',
    [string]$GheHost = '',
    [ValidateSet('public', 'private', 'internal')][string]$Visibilita = 'public',
    [switch]$AbilitaPages,
    [switch]$PagesPrivato
)
if ($GheHost -and $Visibilita -eq 'public') {
    Write-Host "Su GHE.com i repository possono essere solo private o internal: usa -Visibilita internal" -ForegroundColor Yellow; exit 1
}
if ($PagesPrivato -and $Visibilita -eq 'public') {
    Write-Host "-PagesPrivato vale solo per repository private o internal" -ForegroundColor Yellow; exit 1
}
if ($GheHost) { $env:GH_HOST = $GheHost }
gh auth status
if ($LASTEXITCODE -ne 0) { Write-Host "Esegui prima: gh auth login (su GHE.com: gh auth login --hostname <host>)" -ForegroundColor Yellow; exit 1 }

git switch main
gh repo create "$Organizzazione/$Nome" "--$Visibilita" --source . --remote origin `
    --description "Laboratori del workshop GitHub Copilot CLI (progetto Java Banca Demo, scenari di fantasia)"
if ($LASTEXITCODE -ne 0) { exit 1 }
git push origin --all
gh repo edit "$Organizzazione/$Nome" --template
Write-Host "Repository pubblicato come template ($Visibilita). 'Use this template' copia solo main, se non si sceglie 'Include all branches'." -ForegroundColor Green

if ($AbilitaPages) {
    # Sito del corso: pubblicato dal workflow .github/workflows/pages.yml
    gh api --method POST "repos/$Organizzazione/$Nome/pages" -f build_type=workflow | Out-Null
    if ($LASTEXITCODE -ne 0) { Write-Host "Attivazione di GitHub Pages non riuscita: Settings > Pages > Source = GitHub Actions" -ForegroundColor Yellow; exit 1 }
    if ($PagesPrivato) {
        gh api --method PUT "repos/$Organizzazione/$Nome/pages" -F public=false | Out-Null
        if ($LASTEXITCODE -ne 0) { Write-Host "Visibilita' privata non impostata: controllare Settings > Pages" -ForegroundColor Yellow }
    }
    gh workflow run pages.yml --repo "$Organizzazione/$Nome" --ref main
    Write-Host "GitHub Pages attivo. Indirizzo del sito (dopo il primo workflow):" -ForegroundColor Green
    gh api "repos/$Organizzazione/$Nome/pages" --jq .html_url
}
