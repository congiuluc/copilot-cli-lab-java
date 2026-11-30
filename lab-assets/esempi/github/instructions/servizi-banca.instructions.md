---
description: Regole di dominio per i servizi Java della Banca Demo.
applyTo: "src/main/java/it/workshop/banca/servizi/**/*.java"
---

# Servizi della Banca Demo

- Mantieni la compatibilità con Java 8 e le convenzioni dei servizi esistenti.
- Per gli importi usa `BigDecimal`; per le commissioni applica `RoundingMode.HALF_UP` come descritto in `docs/dominio.md`.
- Prima di cambiare validazioni o commissioni, confronta il comportamento con `docs/dominio.md` e con i test pertinenti.
- Non modificare i test di accettazione per nascondere un errore; indica eventuali regole non verificabili.
