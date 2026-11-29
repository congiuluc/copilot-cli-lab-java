# Lab 5 - Modalita' programmatica: un prompt, una risposta, poi la CLI termina.
# Permessi minimi: solo comandi git, nessuna scrittura, niente push.
param([int]$Numero = 5)
copilot -p "Riassumi in italiano gli ultimi $Numero commit di questo repository: per ciascuno una riga con hash breve, autore e cosa cambia. Non modificare file." `
    --allow-tool='shell(git:*)' --deny-tool='shell(git push)' --deny-tool='write' -s
