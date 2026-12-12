package it.unisa.diem.oop.progetto.model;

import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Test dei contratti pubblici non completamente verificati dai test originali. */
public class ContrattiModelTest {
    private final Aula a = new Aula("A1", "Aula 1", "F2", 0, 100);
    private final Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
    private final LocalDate data = LocalDate.of(2026, 12, 10);
    private final LocalTime inizio = LocalTime.of(9, 0), fine = LocalTime.of(11, 0);
    private Prenotazione nuova() {
        return new Prenotazione(a, d, TipoAttivita.LEZIONE, "IS", data, inizio, fine, data.plusWeeks(3));
    }

    @Test public void rf17SetterAulaInvalidiPreservanoValori() {
        assertThrows(IllegalArgumentException.class, () -> a.setCodice(null));
        assertThrows(IllegalArgumentException.class, () -> a.setCodice(" "));
        assertThrows(IllegalArgumentException.class, () -> a.setNome(null));
        assertThrows(IllegalArgumentException.class, () -> a.setNome(" "));
        assertThrows(IllegalArgumentException.class, () -> a.setEdificio(null));
        assertThrows(IllegalArgumentException.class, () -> a.setEdificio(" "));
        assertThrows(IllegalArgumentException.class, () -> a.setCapienza(-1));
        assertEquals("A1", a.getCodice()); assertEquals("Aula 1", a.getNome());
        assertEquals("F2", a.getEdificio()); assertEquals(100, a.getCapienza());
        a.setCapienza(1); assertEquals(1, a.getCapienza());
    }
    @Test public void rf17SetterAulaTrimEToString() {
        a.setCodice(" B2 "); a.setNome(" Laboratorio "); a.setEdificio(" F3 "); a.setPiano(-1); a.setCapienza(30);
        assertEquals("B2", a.getCodice()); assertEquals("Laboratorio", a.getNome()); assertEquals("F3", a.getEdificio());
        String s = a.toString(); assertTrue(s.contains("B2")); assertTrue(s.contains("Laboratorio"));
        assertTrue(s.contains("F3")); assertTrue(s.contains("-1")); assertTrue(s.contains("30"));
        assertFalse(a.equals("B2")); assertTrue(a.equals(a));
    }
    @Test public void rf31SetterPrenotazioneValidiRispettanoPostcondizioni() {
        Prenotazione p = nuova(); Aula altra = new Aula("B2", "Aula 2", "F3", 1, 50);
        Docente altro = new Docente("l.verdi@unisa.it", "Luigi", "Verdi");
        p.setAula(altra); p.setDocente(altro); p.setTipoAttivita(TipoAttivita.ESAME); p.setDenominazione(" Esame ");
        p.setData(data.plusWeeks(1)); p.setOraInizio(inizio.plusMinutes(30)); p.setOraFine(fine.plusHours(1));
        p.setDataFineRicorrenza(data.plusWeeks(4));
        assertSame(altra, p.getAula()); assertSame(altro, p.getDocente()); assertEquals(TipoAttivita.ESAME, p.getTipoAttivita());
        assertEquals("Esame", p.getDenominazione()); assertEquals(data.plusWeeks(1), p.getData());
        assertEquals(inizio.plusMinutes(30), p.getOraInizio()); assertEquals(fine.plusHours(1), p.getOraFine());
        assertEquals(data.plusWeeks(4), p.getDataFineRicorrenza()); assertTrue(p.isRicorrente());
        p.setDataFineRicorrenza(null); assertFalse(p.isRicorrente()); assertNull(p.getDataFineRicorrenza());
    }
    @Test public void rf35SetterTemporaliInvalidiPreservanoStato() {
        Prenotazione p = nuova();
        assertThrows(IllegalArgumentException.class, () -> p.setData(null));
        assertThrows(IllegalArgumentException.class, () -> p.setOraInizio(null));
        assertThrows(IllegalArgumentException.class, () -> p.setOraFine(null));
        assertThrows(IllegalArgumentException.class, () -> p.setOraInizio(fine));
        assertThrows(IllegalArgumentException.class, () -> p.setOraFine(inizio));
        assertThrows(IllegalArgumentException.class, () -> p.setDataFineRicorrenza(data.minusDays(1)));
        assertEquals(data, p.getData()); assertEquals(inizio, p.getOraInizio()); assertEquals(fine, p.getOraFine());
        assertEquals(data.plusWeeks(3), p.getDataFineRicorrenza());
    }
    @Test public void rf33SovrapposizioniCoincidentiEIntervalloContenente() {
        Prenotazione p = nuova();
        assertTrue(p.siSovrapponeA(data, inizio, fine));
        assertTrue(p.siSovrapponeA(data, inizio.minusMinutes(1), fine.plusMinutes(1)));
        assertFalse(p.siSovrapponeA(data, fine, fine.plusMinutes(1)));
        assertThrows(IllegalArgumentException.class, () -> p.siSovrapponeA(data, null, fine));
        assertThrows(IllegalArgumentException.class, () -> p.siSovrapponeA(data, inizio, null));
        assertThrows(IllegalArgumentException.class, () -> p.siSovrapponeA(data, inizio, inizio));
    }
    @Test public void rf32StessaSerieDistingueAulaDocenteDenominazioneOrarioTermine() {
        Prenotazione p = nuova(); LocalDate altraData = data.plusWeeks(1), termine = data.plusWeeks(3);
        assertFalse(p.stessaSerieDi(new Prenotazione(new Aula("B2", "B", "F2", 0, 20), d, TipoAttivita.LEZIONE, "IS", altraData, inizio, fine, termine)));
        assertFalse(p.stessaSerieDi(new Prenotazione(a, new Docente("x@unisa.it", "X", "Y"), TipoAttivita.LEZIONE, "IS", altraData, inizio, fine, termine)));
        assertFalse(p.stessaSerieDi(new Prenotazione(a, d, TipoAttivita.LEZIONE, "Altro", altraData, inizio, fine, termine)));
        assertFalse(p.stessaSerieDi(new Prenotazione(a, d, TipoAttivita.LEZIONE, "IS", altraData, inizio.plusMinutes(1), fine, termine)));
        assertFalse(p.stessaSerieDi(new Prenotazione(a, d, TipoAttivita.LEZIONE, "IS", altraData, inizio, fine, termine.plusWeeks(1))));
    }
    @Test public void nf4RappresentazionePrenotazioneEUguaglianza() {
        Prenotazione p = nuova(); String s = p.toString();
        assertTrue(s.contains("10/12/2026")); assertTrue(s.contains("09:00")); assertTrue(s.contains("11:00"));
        assertTrue(s.contains("A1")); assertTrue(s.contains("IS")); assertTrue(s.contains("Rossi"));
        assertFalse(p.equals(null)); assertFalse(p.equals("IS")); assertTrue(p.equals(p));
        assertNotEquals(p, new Prenotazione(a, d, TipoAttivita.LEZIONE, "IS", data.plusDays(1), inizio, fine));
    }
}
