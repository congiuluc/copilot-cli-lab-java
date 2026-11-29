#!/usr/bin/env bash
# Prova automatica degli hook bash dei laboratori (usata dalla CI e utile al trainer).
# Ogni caso invia a uno script di tools/hooks un payload preToolUse come quello di Copilot CLI
# e controlla la decisione: "deny" oppure nessuna decisione (il comando prosegue normalmente).
set -u
cd "$(dirname "$0")/../.."
errori=0

prova() { # prova <descrizione> <script> <atteso: deny|ok> <payload>
  local uscita codice
  uscita="$(printf '%s' "$4" | bash "$2")"; codice=$?
  if [ $codice -ne 0 ]; then
    echo "KO  $1: exit $codice (un hook preToolUse deve uscire sempre con 0)"; errori=$((errori+1)); return
  fi
  if [ "$3" = deny ] && ! printf '%s' "$uscita" | grep -Eq '"permissionDecision"[[:space:]]*:[[:space:]]*"deny"'; then
    echo "KO  $1: atteso deny, ottenuto: ${uscita:-<nessuna decisione>}"; errori=$((errori+1)); return
  fi
  if [ "$3" = ok ] && printf '%s' "$uscita" | grep -q '"deny"'; then
    echo "KO  $1: atteso nessun blocco, ottenuto: $uscita"; errori=$((errori+1)); return
  fi
  echo "OK  $1"
}

H=tools/hooks
prova "comandi pericolosi: git push --force"      $H/blocca-comandi-pericolosi.sh deny '{"toolName":"bash","toolArgs":{"command":"git push --force origin main"}}'
prova "comandi pericolosi: git status"            $H/blocca-comandi-pericolosi.sh ok   '{"toolName":"bash","toolArgs":{"command":"git status"}}'
prova "guardia Java 7: lambda in java7-rad"       $H/guardia-java7.sh deny '{"toolName":"create","toolArgs":{"path":"java7-rad/src/main/java/it/workshop/hb/Prova.java","file_text":"class Prova { Runnable r = () -> {}; }"}}'
prova "guardia Java 7: java.time in java7-rad"    $H/guardia-java7.sh deny '{"toolName":"edit","toolArgs":{"path":"java7-rad/src/main/java/it/workshop/hb/Prova.java","old_str":"x","new_str":"java.time.LocalDate oggi = java.time.LocalDate.now();"}}'
prova "guardia Java 7: codice Java 7"             $H/guardia-java7.sh ok   '{"toolName":"create","toolArgs":{"path":"java7-rad/src/main/java/it/workshop/hb/Prova.java","file_text":"class Prova { java.util.List<String> l = new java.util.ArrayList<String>(); }"}}'
prova "guardia Java 7: lambda fuori dal modulo"   $H/guardia-java7.sh ok   '{"toolName":"create","toolArgs":{"path":"src/main/java/it/workshop/banca/Prova.java","file_text":"class Prova { Runnable r = () -> {}; }"}}'
prova "file privati: git add AGENTS.md"           $H/guardia-file-privati.sh deny '{"toolName":"bash","toolArgs":{"command":"git add AGENTS.md"}}'
prova "file privati: git add docs/20260115_x.md"  $H/guardia-file-privati.sh deny '{"toolName":"bash","toolArgs":{"command":"git add docs/20260115_feedback_campagne.md"}}'
prova "file privati: git add di un sorgente"      $H/guardia-file-privati.sh ok   '{"toolName":"bash","toolArgs":{"command":"git add java7-rad/src/main/java/it/workshop/hb/bo/FeedbackBO.java"}}'
prova "file privati: comando non git"             $H/guardia-file-privati.sh ok   '{"toolName":"bash","toolArgs":{"command":"mvn -q -f java7-rad/pom.xml test"}}'

if [ $errori -gt 0 ]; then echo "$errori prove fallite"; exit 1; fi
echo "Tutte le prove degli hook superate"
