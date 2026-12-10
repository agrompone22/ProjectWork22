package it.unisa.diem.oop.progetto.persistenza;

import it.unisa.diem.oop.progetto.model.Aula;
import it.unisa.diem.oop.progetto.model.Docente;
import it.unisa.diem.oop.progetto.model.Prenotazione;
import it.unisa.diem.oop.progetto.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DatiArchivioTest {

    @Test
    void testCostruttoreVuoto() {
        DatiArchivio dati = new DatiArchivio();
        assertTrue(dati.getAule().isEmpty());
        assertTrue(dati.getDocenti().isEmpty());
        assertTrue(dati.getPrenotazioni().isEmpty());
    }

    @Test
    void testCopiaDifensivaListe() {
        List<Aula> aule = new ArrayList<>();
        Aula a = new Aula("A1", "Aula 1", "F2", 0, 50);
        aule.add(a);

        List<Docente> docenti = new ArrayList<>();
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docenti.add(d);

        List<Prenotazione> prenotazioni = new ArrayList<>();
        prenotazioni.add(new Prenotazione(a, d, TipoAttivita.LEZIONE, "IS",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        DatiArchivio dati = new DatiArchivio(aule, docenti, prenotazioni);
        aule.clear();
        dati.getDocenti().clear();

        assertEquals(1, dati.getAule().size());
        assertEquals(1, dati.getDocenti().size());
        assertEquals(1, dati.getPrenotazioni().size());
    }
    @Test
    void testCostruttoreConListeNull() {
        DatiArchivio dati = new DatiArchivio(null, null, null);
        assertNotNull(dati.getAule());
        assertNotNull(dati.getDocenti());
        assertNotNull(dati.getPrenotazioni());
        assertTrue(dati.getAule().isEmpty());
        assertTrue(dati.getDocenti().isEmpty());
        assertTrue(dati.getPrenotazioni().isEmpty());
    }
}
