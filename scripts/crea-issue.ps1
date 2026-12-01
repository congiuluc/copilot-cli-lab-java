# Crea nel TUO repository GitHub le issue #1-#13 usate nei lab (richiede GitHub CLI 'gh' autenticata).
# #1-#5 percorso A, #6-#8 percorso B (Java 7 con RAD, caso Feedback distinta),
# #9-#13 percorso C (React, Banca Demo Web).
# Uso: ./scripts/crea-issue.ps1                            (GitHub.com)
#      ./scripts/crea-issue.ps1 -GheHost contoso.ghe.com   (GHE.com)
# Eseguire una sola volta, nel repository appena creato: l'ordine determina i numeri #1-#13.
param([string]$GheHost = '')
if ($GheHost) { $env:GH_HOST = $GheHost }
if (-not (Get-Command gh -ErrorAction SilentlyContinue)) { Write-Host "GitHub CLI (gh) non trovata: nei lab usa i file in docs/ con @" -ForegroundColor Yellow; exit 1 }
$issue = @(
    @{ Titolo = "BUG-101 Bonifico GIOVANI da 5.000 euro addebitato 0,50 euro"; File = "docs/issues/BUG-101-soglia-giovani.md" },
    @{ Titolo = "BUG-102 Commissione del bonifico istantaneo arrotondata male"; File = "docs/issues/BUG-102-arrotondamento-istantaneo.md" },
    @{ Titolo = "BUG-103 IBAN con spazi o in minuscolo rifiutato"; File = "docs/issues/BUG-103-iban-formattato.md" },
    @{ Titolo = "FR-001 Estratto conto per periodo"; File = "docs/richieste/FR-001-estratto-conto.md" },
    @{ Titolo = "FR-002 Esportazione dell'estratto conto in CSV"; File = "docs/richieste/FR-002-export-csv.md" },
    @{ Titolo = "BUG-J7-01 Feedback distinta: funziona in locale, non in collaudo parallelo"; File = "docs/issues/BUG-J7-01-config-ambiente-mancante.md" },
    @{ Titolo = "BUG-J7-02 Feedback distinta: query costruita per concatenazione"; File = "docs/issues/BUG-J7-02-sql-concatenato.md" },
    @{ Titolo = "FR-J7-01 Campagne di rilevazione del feedback"; File = "docs/richieste/FR-J7-01-campagne-feedback.md" }
)
foreach ($i in $issue) {
    gh issue create --title $i.Titolo --body-file $i.File
    if ($LASTEXITCODE -ne 0) { Write-Host "Creazione non riuscita: $($i.Titolo)" -ForegroundColor Red; exit 1 }
}
Write-Host "Issue create: #1 BUG-101, #2 BUG-102, #3 BUG-103, #4 FR-001, #5 FR-002, #6 BUG-J7-01, #7 BUG-J7-02, #8 FR-J7-01, #9 BUG-R-01, #10 BUG-R-02, #11 BUG-R-03, #12 FR-R-01, #13 FR-R-02" -ForegroundColor Green
