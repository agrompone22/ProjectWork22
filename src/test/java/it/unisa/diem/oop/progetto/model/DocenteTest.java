package it.unisa.diem.oop.progetto.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DocenteTest {

    @Test
    void testCostruttoreValidoETrim() {
        Docente d = new Docente("  m.rossi@unisa.it ", " Mario ", " Rossi ");
        assertEquals("m.rossi@unisa.it", d.getEmail());
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
    }

    @Test
    void testEmailDominioCaseInsensitiveValido() {
        Docente d = new Docente("l.verdi@UNISA.IT", "Luigi", "Verdi");
        assertEquals("l.verdi@UNISA.IT", d.getEmail());
    }

    @Test
    void testEmailNonValida() {
        assertThrows(IllegalArgumentException.class, () -> new Docente(null, "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("   ", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("m.rossi@gmail.com", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente(".rossi@unisa.it", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("m..rossi@unisa.it", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("m.rossi.@unisa.it", "Mario", "Rossi"));
    }

    @Test
    void testNomeECognomeNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> new Docente("m.rossi@unisa.it", "", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("m.rossi@unisa.it", "Mario", null));
    }

    @Test
    void testEqualsEHashCodeCaseInsensitive() {
        Docente d1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("M.ROSSI@UNISA.IT", "M.", "Rossi");
        Docente d3 = new Docente("g.bianchi@unisa.it", "Mario", "Rossi");

        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);
    }
    @Test
    void testSetEmail() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        d.setEmail("  m.bianchi@unisa.it  ");

        assertEquals("m.bianchi@unisa.it", d.getEmail());
    }

    @Test
    void testSetEmailNonValida() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        assertThrows(IllegalArgumentException.class,
                () -> d.setEmail(null));
        assertThrows(IllegalArgumentException.class,
                () -> d.setEmail("   "));
        assertThrows(IllegalArgumentException.class,
                () -> d.setEmail("m.rossi@gmail.com"));

        assertEquals("m.rossi@unisa.it", d.getEmail());
    }

    @Test
    void testSetNome() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        d.setNome("  Luigi  ");

        assertEquals("Luigi", d.getNome());
    }

    @Test
    void testSetNomeNonValido() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        assertThrows(IllegalArgumentException.class,
                () -> d.setNome(null));
        assertThrows(IllegalArgumentException.class,
                () -> d.setNome("   "));

        assertEquals("Mario", d.getNome());
    }

    @Test
    void testSetCognome() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        d.setCognome("  Bianchi  ");

        assertEquals("Bianchi", d.getCognome());
    }

    @Test
    void testSetCognomeNonValido() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        assertThrows(IllegalArgumentException.class,
                () -> d.setCognome(null));
        assertThrows(IllegalArgumentException.class,
                () -> d.setCognome("   "));

        assertEquals("Rossi", d.getCognome());
    }

    @Test
    void testToString() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        String risultato = d.toString();

        assertTrue(risultato.contains("Mario"));
        assertTrue(risultato.contains("Rossi"));
        assertTrue(risultato.contains("m.rossi@unisa.it"));
    }    
}