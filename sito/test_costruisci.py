import os
import tempfile
import unittest

from costruisci import (Costruttore, MARCATORE_SITO, RADICE, TIPO_PRESENTAZIONE, PercorsoUscitaNonSicuro,
                        dividi_slide)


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


class PresentazioneTest(unittest.TestCase):
    def test_dividi_slide_ignora_separatori_e_note_nei_blocchi_di_codice(self):
        sorgente = "\n".join([
            "<!-- slide: titolo -->", "# Copertina", "Note:", "Saluta l'aula", "---",
            "## Agente", "````markdown", "---", "name: revisore", "Note: non è una nota", "---", "````", "",
            "---", "", "---",
        ])
        slide = dividi_slide(sorgente)

        self.assertEqual(2, len(slide))
        self.assertEqual(["titolo"], slide[0]["classi"])
        self.assertEqual("# Copertina", slide[0]["markdown"])
        self.assertEqual("Saluta l'aula", slide[0]["note"])
        self.assertIn("Note: non è una nota", slide[1]["markdown"])
        self.assertEqual("", slide[1]["note"])

    def test_costruisce_la_presentazione_fuori_dalla_sequenza_delle_pagine(self):
        with tempfile.TemporaryDirectory() as temporanea:
            uscita = os.path.join(temporanea, "sito")
            costruttore = Costruttore(uscita)
            costruttore.costruisci()

            deck = next(p for p in costruttore.pagine if p["tipo"] == TIPO_PRESENTAZIONE)
            with open(os.path.join(uscita, *deck["url"].split("/")), encoding="utf-8") as file:
                contenuto = file.read()
            self.assertEqual(deck["totale_slide"], contenuto.count('<section class="slide'))
            self.assertIn('href="../labs/00-setup.html"', contenuto)
            self.assertNotIn('href="../labs/00-setup.md"', contenuto)
            self.assertEqual([], costruttore.link_rotti)

            ultima_pagina = [p for p in costruttore.pagine if p["tipo"] != TIPO_PRESENTAZIONE][-1]
            with open(os.path.join(uscita, *ultima_pagina["url"].split("/")), encoding="utf-8") as file:
                self.assertNotIn('class="successiva"', file.read())


if __name__ == "__main__":
    unittest.main()
