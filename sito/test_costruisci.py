import os
import tempfile
import unittest

from costruisci import Costruttore, MARCATORE_SITO, RADICE, PercorsoUscitaNonSicuro


class ProtezioneCartellaUscitaTest(unittest.TestCase):
    def test_rifiuta_la_radice_del_repository_senza_cancellarla(self):
        for uscita in (RADICE, os.path.dirname(RADICE)):
            with self.subTest(uscita=uscita), self.assertRaises(PercorsoUscitaNonSicuro):
                Costruttore(uscita).costruisci()

        self.assertTrue(os.path.isfile(os.path.join(RADICE, "README.md")))

    def test_preserva_una_cartella_esistente_non_generata(self):
        with tempfile.TemporaryDirectory() as temporanea:
            uscita = os.path.join(temporanea, "esistente")
            os.makedirs(uscita)
            file_esistente = os.path.join(uscita, "non-cancellare.txt")
            with open(file_esistente, "w", encoding="utf-8") as file:
                file.write("contenuto")

            with self.assertRaises(PercorsoUscitaNonSicuro):
                Costruttore(uscita).costruisci()

            self.assertTrue(os.path.isfile(file_esistente))

    def test_consente_di_rigenerare_una_cartella_creata_dal_generatore(self):
        with tempfile.TemporaryDirectory() as temporanea:
            uscita = os.path.join(temporanea, "sito")

            Costruttore(uscita).costruisci()
            with open(os.path.join(uscita, ".nojekyll"), encoding="utf-8") as file:
                self.assertEqual(MARCATORE_SITO, file.read())

            Costruttore(uscita).costruisci()
            self.assertTrue(os.path.isfile(os.path.join(uscita, "index.html")))


if __name__ == "__main__":
    unittest.main()
