package it.unisa.diem.oop.progetto.service;

import it.unisa.diem.oop.progetto.model.Aula;
import it.unisa.diem.oop.progetto.model.Docente;
import it.unisa.diem.oop.progetto.model.Prenotazione;
import it.unisa.diem.oop.progetto.model.TipoAttivita;
import it.unisa.diem.oop.progetto.persistenza.ArchivioFile;
import it.unisa.diem.oop.progetto.persistenza.DatiArchivio;
import it.unisa.diem.oop.progetto.persistenza.InterfacciaArchivio;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class GestorePrenotazioniTest {

    private static class ArchivioInMemoria implements InterfacciaArchivio {
        private DatiArchivio dati = new DatiArchivio();

        @Override
        public void salva(DatiArchivio dati) {
            this.dati = dati;
        }

        @Override
        public DatiArchivio carica() {
            return dati;
        }
    }

    private GestorePrenotazioni gestore;
    private Aula aula1;
    private Aula aula2;
    private Docente doc1;
    private Docente doc2;
    private final LocalDateTime adesso = LocalDateTime.of(2026, 12, 6, 10, 0);

    @BeforeEach
    void setUp() {
        gestore = new GestorePrenotazioni(new ArchivioInMemoria());
        aula1 = new Aula("A1", "Aula Magna", "F2", 0, 120);
        aula2 = new Aula("B2", "Lab Info", "F3", 1, 40);
        doc1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        doc2 = new Docente("l.verdi@unisa.it", "Luigi", "Verdi");
        gestore.aggiungiAula(aula1);
        gestore.aggiungiAula(aula2);
        gestore.aggiungiDocente(doc1);
        gestore.aggiungiDocente(doc2);
    }

    @Test
    void testCostruttoreNullEParametriNulli() {
        assertThrows(IllegalArgumentException.class, () -> new GestorePrenotazioni(null));
        assertThrows(IllegalArgumentException.class, () -> gestore.aggiungiAula(null));
        assertThrows(IllegalArgumentException.class, () -> gestore.aggiungiDocente(null));
        assertThrows(IllegalArgumentException.class, () -> gestore.aggiungiPrenotazione(null, adesso));
        assertThrows(IllegalArgumentException.class, () -> gestore.rimuoviSerieRicorrente(null));
    }

    @Test
    void testAggiungiERimuoviAulaConVincoli() {
        assertThrows(IllegalArgumentException.class,
                () -> gestore.aggiungiAula(new Aula("a1", "Duplicata", "F2", 0, 10)));

        Prenotazione p = new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "IS",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestore.aggiungiPrenotazione(p, adesso);

        assertThrows(IllegalStateException.class, () -> gestore.rimuoviAula("A1"));
        gestore.rimuoviAula("B2");
        assertEquals(1, gestore.getElencoAule().size());
    }

    @Test
    void testModificaCodiceAulaAggiornaPrenotazioniERicercaAule() {
        Prenotazione p = new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "IS",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestore.aggiungiPrenotazione(p, adesso);

        gestore.modificaAula("A1", "A1-NEW", "Aula Magna", "F2", 0, 150);
        assertEquals("A1-NEW", gestore.getElencoPrenotazioni().get(0).getAula().getCodice());
        assertEquals(150, gestore.getElencoPrenotazioni().get(0).getAula().getCapienza());

        assertEquals(1, gestore.cercaAule("magna", null, 100).size());
        assertEquals(0, gestore.cercaAule("magna", null, 200).size());
        assertThrows(IllegalArgumentException.class, () -> gestore.cercaAule(null, null, -1));
    }

    @Test
    void testGestioneDocentiDuplicatiModificaERicerca() {
        assertThrows(IllegalArgumentException.class,
                () -> gestore.aggiungiDocente(new Docente("M.ROSSI@UNISA.IT", "Mario", "Rossi")));

        Prenotazione p = new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "IS",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestore.aggiungiPrenotazione(p, adesso);

        gestore.modificaDocente("m.rossi@unisa.it", "mario.rossi@unisa.it", "Mario", "Rossi");
        assertEquals("mario.rossi@unisa.it",
                gestore.getElencoPrenotazioni().get(0).getDocente().getEmail());

        assertEquals(1, gestore.cercaDocenti("Rossi", null).size());
        assertEquals(1, gestore.cercaDocenti(null, "mario.rossi@unisa.it").size());
    }

    @Test
    void testRimozioneDocenteACascata() {
        Prenotazione p = new Prenotazione(aula1, doc1, TipoAttivita.ESAME, "Esame IS",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestore.aggiungiPrenotazione(p, adesso);
        assertEquals(1, gestore.contaPrenotazioniDocente(doc1));

        gestore.rimuoviDocente("m.rossi@unisa.it");
        assertTrue(gestore.getElencoPrenotazioni().isEmpty());
        assertEquals(1, gestore.getElencoDocenti().size());
    }

    @Test
    void testPrenotazionePassataEFasciaAdiacente() {
        LocalDate data = LocalDate.of(2026, 12, 10);

        Prenotazione passata = new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "Passata",
                LocalDate.of(2026, 12, 5), LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertThrows(IllegalArgumentException.class, () -> gestore.aggiungiPrenotazione(passata, adesso));

        Prenotazione p1 = new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "IS",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione adiacente = new Prenotazione(aula1, doc2, TipoAttivita.ESAME, "SO",
                data, LocalTime.of(11, 0), LocalTime.of(13, 0));

        gestore.aggiungiPrenotazione(p1, adesso);
        gestore.aggiungiPrenotazione(adiacente, adesso);
        assertEquals(2, gestore.getElencoPrenotazioni().size());
    }

    @Test
    void testConflittoAulaEDocente() {
        LocalDate data = LocalDate.of(2026, 12, 10);
        Prenotazione p1 = new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "IS",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestore.aggiungiPrenotazione(p1, adesso);

        // Stessa aula, docente diverso, fascia sovrapposta -> conflitto aula
        Prenotazione conflittoAula = new Prenotazione(aula1, doc2, TipoAttivita.SEMINARIO, "Seminario",
                data, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertThrows(IllegalStateException.class, () -> gestore.aggiungiPrenotazione(conflittoAula, adesso));

        // Aula diversa, stesso docente, fascia sovrapposta -> conflitto docente
        Prenotazione conflittoDoc = new Prenotazione(aula2, doc1, TipoAttivita.LEZIONE, "Altro",
                data, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertThrows(IllegalStateException.class, () -> gestore.aggiungiPrenotazione(conflittoDoc, adesso));
    }

    @Test
    void testPrenotazioneRicorrenteECancellazioneSerieFutura() {
        LocalDate inizio = LocalDate.of(2026, 12, 10);
        LocalDate fine = inizio.plusWeeks(3); // 4 occorrenze
        Prenotazione serie = new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "IS",
                inizio, LocalTime.of(9, 0), LocalTime.of(11, 0), fine);
        gestore.aggiungiPrenotazione(serie, adesso);
        assertEquals(4, gestore.getElencoPrenotazioni().size());

        int rimosse = gestore.rimuoviSerieRicorrenteDaData(
                gestore.getElencoPrenotazioni().get(0), inizio.plusWeeks(2), adesso);
        assertEquals(2, rimosse);
        assertEquals(2, gestore.getElencoPrenotazioni().size());
    }

    @Test
    void testRimozioneSingolaPrenotazione() {
        LocalDate data = LocalDate.of(2026, 12, 10);
        Prenotazione p = new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "IS",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestore.aggiungiPrenotazione(p, adesso);

        gestore.rimuoviPrenotazione(p);
        assertTrue(gestore.getElencoPrenotazioni().isEmpty());
        assertEquals(2, gestore.cercaAuleDisponibili(data, LocalTime.of(9, 0), LocalTime.of(11, 0)).size());
    }

    @Test
    void testCercaAuleDisponibiliEFiltraPrenotazioni() {
        LocalDate data = LocalDate.of(2026, 12, 10);
        Prenotazione p = new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "IS",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestore.aggiungiPrenotazione(p, adesso);

        List<Aula> libere = gestore.cercaAuleDisponibili(data, LocalTime.of(9, 30), LocalTime.of(10, 30));
        assertEquals(1, libere.size());
        assertEquals("B2", libere.get(0).getCodice());

        assertEquals(1, gestore.filtraPrenotazioni(aula1, doc1).size());
        assertEquals(0, gestore.filtraPrenotazioni(aula2, doc1).size());
        assertEquals(1, gestore.filtraPrenotazioni(aula1, null).size());
        assertEquals(1, gestore.filtraPrenotazioni(null, doc1).size());
    }

    @Test
    void testPersistenzaEFlagModificato(@TempDir Path tempDir) throws Exception {
        assertTrue(gestore.isModificato());
        gestore.salvaArchivio();
        assertFalse(gestore.isModificato());

        File fileArchivio = tempDir.resolve("archivio_gestore_test.dat").toFile();
        GestorePrenotazioni g1 = new GestorePrenotazioni(new ArchivioFile(fileArchivio.getAbsolutePath()));
        g1.aggiungiAula(aula1);
        g1.aggiungiDocente(doc1);
        g1.aggiungiPrenotazione(new Prenotazione(aula1, doc1, TipoAttivita.LEZIONE, "IS",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0)), adesso);
        g1.salvaArchivio();
        assertFalse(g1.isModificato());

        GestorePrenotazioni g2 = new GestorePrenotazioni(new ArchivioFile(fileArchivio.getAbsolutePath()));
        g2.caricaArchivio();
        assertFalse(g2.isModificato());
        assertEquals(1, g2.getElencoAule().size());
        assertEquals(1, g2.getElencoDocenti().size());
        assertEquals(1, g2.getElencoPrenotazioni().size());

        // Verifica riallineamento riferimenti canonici dopo caricamento da disco
        g2.modificaAula("A1", "A1-MOD", "Aula Magna", "F2", 0, 150);
        assertEquals("A1-MOD", g2.getElencoPrenotazioni().get(0).getAula().getCodice());

        // Verifica caricamento da file esterno con segnaModificato = true
        GestorePrenotazioni g3 = new GestorePrenotazioni(new ArchivioInMemoria());
        g3.caricaArchivioDaFile(fileArchivio, true);
        assertTrue(g3.isModificato());
        assertEquals(1, g3.getElencoPrenotazioni().size());
    }
}