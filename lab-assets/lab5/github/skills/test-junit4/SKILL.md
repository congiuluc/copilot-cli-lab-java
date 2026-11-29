---
name: test-junit4
description: Scrive o aggiorna test JUnit 4 per le classi della Banca Demo seguendo le convenzioni del progetto. Usala quando ti viene chiesto di aggiungere, completare o correggere test.
---

# Test JUnit 4 per la Banca Demo

1. Leggi la classe da testare e le regole in `docs/dominio.md`; non modificare il codice di produzione.
2. Crea il test nello stesso package sotto `src/test/java`, con nome `<Classe>Test` (o `<Classe><Tema>Test` se il file esiste già).
3. Convenzioni:
   - JUnit 4.13 (`org.junit.Test`, `assertThrows` per le eccezioni), Java 8: niente `var`, `List.of`, `Optional.isEmpty`;
   - nomi dei metodi in italiano che descrivono il comportamento (es. `rifiutaImportiNegativi`);
   - importi con `new BigDecimal("...")` e confronto con `AssertImporti.assertImporto`;
   - IBAN da `DatiDiProva`; date fisse con `LocalDate.of` o `Clock.fixed`;
   - un comportamento per test, struttura prepara / esegui / verifica.
4. Copri: caso normale, casi limite (soglie incluse ed escluse), errori attesi.
5. Esegui `mvn -q test "-Dtest=<NomeTest>"` e riporta il risultato; se un test fallisce, spiega se il problema è nel test o nel codice.
