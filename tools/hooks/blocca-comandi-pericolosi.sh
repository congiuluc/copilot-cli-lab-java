#!/usr/bin/env bash
# Hook preToolUse di GitHub Copilot CLI (macOS/Linux): nega i comandi distruttivi.
# Riceve il payload JSON su stdin e, se serve, risponde con una decisione JSON su stdout.
# Termina SEMPRE con exit 0: per preToolUse un errore dell'hook nega OGNI comando (fail-closed).
payload="$(cat)"
motivo=""
if printf '%s' "$payload" | grep -Eqi 'git[[:space:]]+push[^"]*(--force|[[:space:]]-f([[:space:]]|$))'; then
  motivo="git push --force non e' consentito: usa una pull request"
elif printf '%s' "$payload" | grep -Eqi 'git[[:space:]]+reset[[:space:]]+--hard'; then
  motivo="git reset --hard cancella il lavoro non salvato: chiedi conferma al trainer"
elif printf '%s' "$payload" | grep -Eqi '(^|[^a-z])rm[[:space:]]+-[a-z]*(rf|fr)'; then
  motivo="rm -rf non e' consentito in questo repository"
elif printf '%s' "$payload" | grep -Eqi 'Remove-Item[^"]*-Recurse'; then
  motivo="Remove-Item -Recurse non e' consentito in questo repository"
elif printf '%s' "$payload" | grep -Eqi '(^|[^a-z])mvn[^"]*[[:space:]]deploy'; then
  motivo="mvn deploy non e' consentito nei laboratori"
fi
if [ -n "$motivo" ]; then
  printf '{"permissionDecision":"deny","permissionDecisionReason":"%s"}\n' "$motivo"
fi
exit 0
