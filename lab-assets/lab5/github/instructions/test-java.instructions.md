---
applyTo: "src/test/**/*.java"
description: "Convenzioni per i test JUnit 4 della Banca Demo"
---

# Test della Banca Demo

- JUnit 4.13 e Java 8: niente `var`, `List.of`, `Optional.isEmpty`.
- Confronta gli importi con `AssertImporti.assertImporto("12.34", valore)`: non dipende dalla scala del `BigDecimal`.
- Usa gli IBAN di `DatiDiProva` e date fisse (`LocalDate.of`, `Clock.fixed`): niente `LocalDate.now()` nei test.
- Non modificare i test di accettazione dei lab (`EstrattoContoServiceTest`, `EsportatoreCsvEstrattoTest`) per farli passare.
