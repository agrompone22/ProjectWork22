package it.unisa.diem.oop.progetto.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AulaTest {

    @Test
    void testCostruttoreValidoETrim() {
        Aula aula = new Aula("  A1  ", "  Aula Magna  ", "  Edificio F2  ", 0, 120);
        assertEquals("A1", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio F2", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(120, aula.getCapienza());
    }

    @Test
    void testPianoNegativoValido() {
        Aula aula = new Aula("S1", "Laboratorio", "Edificio E", -1, 30);
        assertEquals(-1, aula.getPiano());
    }

    @Test
    void testCodiceNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new Aula(null, "Nome", "Edificio", 1, 20));
        assertThrows(IllegalArgumentException.class, () -> new Aula("   ", "Nome", "Edificio", 1, 20));
    }

    @Test
    void testNomeEdificioNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "", "Edificio", 1, 20));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Nome", null, 1, 20));
    }

    @Test
    void testCapienzaNonValida() {
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Nome", "Edificio", 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Nome", "Edificio", 1, -10));
    }

    @Test
    void testSetterValidazione() {
        Aula aula = new Aula("A1", "Nome", "Edificio", 1, 50);
        aula.setCodice("B2");
        aula.setNome("Lab 2");
        aula.setEdificio("F3");
        aula.setPiano(2);
        aula.setCapienza(80);
        assertEquals("B2", aula.getCodice());
        assertEquals("Lab 2", aula.getNome());
        assertEquals("F3", aula.getEdificio());
        assertEquals(2, aula.getPiano());
        assertEquals(80, aula.getCapienza());
        assertThrows(IllegalArgumentException.class, () -> aula.setCapienza(0));
    }

    @Test
    void testEqualsEHashCodeCaseInsensitive() {
        Aula a1 = new Aula("a10", "Aula 10", "F2", 1, 40);
        Aula a2 = new Aula("A10", "Altro Nome", "F3", 2, 90);
        Aula a3 = new Aula("A11", "Aula 10", "F2", 1, 40);

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
        assertNotEquals(a1, a3);
        assertNotEquals(a1, null);
    }
}