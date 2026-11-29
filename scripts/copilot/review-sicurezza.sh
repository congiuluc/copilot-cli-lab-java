#!/usr/bin/env bash
# Lab 5/6 - Review con il custom agent in sola lettura; la sessione viene salvata in Markdown.
# L'agente ha solo strumenti di lettura e ricerca: --allow-all-tools (obbligatorio con -p) non concede scritture.
[ -f .github/agents/revisore-sicurezza.agent.md ] || { echo "Agente non trovato: copia lab-assets/lab5/github/agents/revisore-sicurezza.agent.md in .github/agents/"; exit 1; }
copilot --agent revisore-sicurezza \
  -p "Esegui una revisione di sicurezza del package src/main/java/it/workshop/banca/legacy e di src/main/resources/application.properties." \
  --share=review-sicurezza.md --allow-all-tools -s
echo; echo "Sessione completa salvata in review-sicurezza.md"
