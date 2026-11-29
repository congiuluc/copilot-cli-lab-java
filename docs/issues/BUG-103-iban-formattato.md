# BUG-103 · IBAN con spazi o in minuscolo rifiutato

**Segnalato da:** app mobile · **Priorità:** alta

## Passi per riprodurre
1. Copiare l'IBAN dall'home banking: `IT60 X054 2811 1010 0000 0123 456`.
2. Incollarlo nel bonifico (anche come ordinante, ad esempio `it69 x999 9901 6001 0000 0000 001`).

## Risultato atteso
L'IBAN viene accettato, **normalizzato** (niente spazi, maiuscolo) e il bonifico va a buon fine; i movimenti sono registrati sull'IBAN normalizzato.

## Risultato ottenuto
Errore `IBAN_NON_VALIDO`.

## Attenzione
Correggere solo la validazione non basta: anche la ricerca del conto deve usare l'IBAN normalizzato.

## Test che falliscono
`IbanValidatorTest.accettaIbanConSpaziEMinuscole`, `BonificoServiceTest.accettaIbanOrdinanteFormattato`
