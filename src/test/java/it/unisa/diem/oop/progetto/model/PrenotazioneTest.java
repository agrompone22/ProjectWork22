package it.unisa.diem.oop.progetto.model;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneTest {

    private final Aula aula = new Aula("A1", "Aula 1", "F2", 0, 100);
    private final Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

    @Test
    void testCostruttoreSingolaERicorrente() {
        LocalDate data = LocalDate.of(2026, 12, 10);
        Prenotazione singola = new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE, "  Ingegneria del Software  ",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        assertFalse(singola.isRicorrente());
        assertNull(singola.getDataFineRicorrenza());
        assertEquals("Ingegneria del Software", singola.getDenominazione());

        Prenotazione ricorrente = new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), data.plusWeeks(3)
        );
        assertTrue(ricorrente.isRicorrente());
        assertEquals(data.plusWeeks(3), ricorrente.getDataFineRicorrenza());
    }

    @Test
    void testCostruttoreParametriNulliOVuoti() {
        LocalDate data = LocalDate.of(2026, 12, 10);
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(null, docente, TipoAttivita.LEZIONE, "IS", data, inizio, fine));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(aula, null, TipoAttivita.LEZIONE, "IS", data, inizio, fine));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(aula, docente, null, "IS", data, inizio, fine));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "   ", data, inizio, fine));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", null, inizio, fine));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", data, null, fine));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", data, inizio, null));
    }

    @Test
    void testIntervalliNonValidi() {
        LocalDate data = LocalDate.of(2026, 12, 10);
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                aula, docente, TipoAttivita.ESAME, "Esame",
                data, LocalTime.of(11, 0), LocalTime.of(9, 0)
        ));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                aula, docente, TipoAttivita.ESAME, "Esame",
                data, LocalTime.of(9, 0), LocalTime.of(9, 0)
        ));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE, "Corso",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), data.minusDays(1)
        ));
    }

    @Test
    void testSiSovrapponeAEFasceAdiacenti() {
        LocalDate data = LocalDate.of(2026, 12, 10);
        Prenotazione p = new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE, "Corso",
                data, LocalTime.of(8, 30), LocalTime.of(10, 30)
        );

        assertFalse(p.siSovrapponeA(data, LocalTime.of(10, 30), LocalTime.of(12, 30)));
        assertFalse(p.siSovrapponeA(data, LocalTime.of(7, 0), LocalTime.of(8, 30)));
        assertFalse(p.siSovrapponeA(data.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0)));

        assertTrue(p.siSovrapponeA(data, LocalTime.of(10, 29), LocalTime.of(12, 30)));
        assertTrue(p.siSovrapponeA(data, LocalTime.of(9, 0), LocalTime.of(10, 0)));

        assertThrows(IllegalArgumentException.class, () -> p.siSovrapponeA(null, LocalTime.of(9, 0), LocalTime.of(10, 0)));
        assertThrows(IllegalArgumentException.class, () -> p.siSovrapponeA(data, LocalTime.of(10, 0), LocalTime.of(9, 0)));
    }

    @Test
    void testStessaSerieDi() {
        LocalDate d1 = LocalDate.of(2026, 12, 10);
        LocalDate d2 = d1.plusWeeks(1);
        LocalDate fine = d1.plusWeeks(4);

        Prenotazione p1 = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", d1, LocalTime.of(9, 0), LocalTime.of(11, 0), fine);
        Prenotazione p2 = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", d2, LocalTime.of(9, 0), LocalTime.of(11, 0), fine);
        Prenotazione diversa = new Prenotazione(aula, docente, TipoAttivita.ESAME, "IS", d2, LocalTime.of(9, 0), LocalTime.of(11, 0), fine);
        Prenotazione giornoDiverso = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", d1.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0), fine);
        Prenotazione singola = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", d1, LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertTrue(p1.stessaSerieDi(p2));
        assertFalse(p1.stessaSerieDi(diversa));
        assertFalse(p1.stessaSerieDi(giornoDiverso));
        assertFalse(p1.stessaSerieDi(singola));
        assertFalse(p1.stessaSerieDi(null));
    }

    @Test
    void testSetterValidazione() {
        LocalDate data = LocalDate.of(2026, 12, 10);
        Prenotazione p = new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE, "IS",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), data.plusWeeks(2)
        );

        assertThrows(IllegalArgumentException.class, () -> p.setAula(null));
        assertThrows(IllegalArgumentException.class, () -> p.setDocente(null));
        assertThrows(IllegalArgumentException.class, () -> p.setTipoAttivita(null));
        assertThrows(IllegalArgumentException.class, () -> p.setDenominazione(""));
        assertThrows(IllegalArgumentException.class, () -> p.setData(data.plusWeeks(3)));
        assertThrows(IllegalArgumentException.class, () -> p.setDataFineRicorrenza(data.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> p.setOraInizio(LocalTime.of(11, 0)));
        assertThrows(IllegalArgumentException.class, () -> p.setOraFine(LocalTime.of(9, 0)));
    }

    @Test
    void testEqualsEHashCode() {
        LocalDate data = LocalDate.of(2026, 12, 10);
        Docente altroDocente = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");

        Prenotazione p1 = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p2 = new Prenotazione(aula, altroDocente, TipoAttivita.ESAME, "Altro", data, LocalTime.of(9, 0), LocalTime.of(12, 0));
        Prenotazione p3 = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", data, LocalTime.of(11, 0), LocalTime.of(13, 0));

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);
    }
}