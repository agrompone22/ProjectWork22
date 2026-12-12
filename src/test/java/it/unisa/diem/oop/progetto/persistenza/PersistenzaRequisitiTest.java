package it.unisa.diem.oop.progetto.persistenza;

import it.unisa.diem.oop.progetto.model.*;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class PersistenzaRequisitiTest {
    @TempDir Path dir;
    @Test public void rf310PercorsoNormalizzato() {
        String path = dir.resolve("archivio.obj").toString();
        assertEquals(path, new ArchivioFile("  " + path + "  ").getPercorsoFile());
    }
    @Test public void rf310TipoSerializzatoErratoRifiutato() throws Exception {
        Path file = dir.resolve("errato.obj");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) { out.writeObject("non e un archivio"); }
        assertThrows(IOException.class, () -> ArchivioFile.leggiDaFileEsistente(file.toFile()));
    }
    @Test public void rf310RoundTripCompletoConRicorrenza() throws Exception {
        ArchivioFile archivio = new ArchivioFile(dir.resolve("archivio.obj").toString());
        Aula a = new Aula("A1", "Aula", "F2", -1, 120); Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        LocalDate data = LocalDate.of(2026, 12, 10); LocalTime i = LocalTime.of(9, 0), f = LocalTime.of(11, 0);
        Prenotazione p = new Prenotazione(a, d, TipoAttivita.LEZIONE, "IS", data, i, f, data.plusWeeks(2));
        archivio.salva(new DatiArchivio(Collections.singletonList(a), Collections.singletonList(d), Collections.singletonList(p)));
        DatiArchivio letto = archivio.carica(); assertEquals(1, letto.getAule().size()); assertEquals(1, letto.getDocenti().size()); assertEquals(1, letto.getPrenotazioni().size());
        Prenotazione q = letto.getPrenotazioni().get(0); assertEquals(data, q.getData()); assertEquals(i, q.getOraInizio()); assertEquals(f, q.getOraFine());
        assertEquals(data.plusWeeks(2), q.getDataFineRicorrenza()); assertEquals("IS", q.getDenominazione()); assertEquals(TipoAttivita.LEZIONE, q.getTipoAttivita());
        assertSame(letto.getAule().get(0), q.getAula()); assertSame(letto.getDocenti().get(0), q.getDocente());
        assertEquals(120, q.getAula().getCapienza()); assertEquals(-1, q.getAula().getPiano()); assertEquals("F2", q.getAula().getEdificio()); assertEquals("Aula", q.getAula().getNome());
        assertEquals("Mario", q.getDocente().getNome()); assertEquals("Rossi", q.getDocente().getCognome()); assertEquals("m.rossi@unisa.it", q.getDocente().getEmail());
    }
    @Test public void nf4CopieSuperficialiDiTutteLeListe() {
        Aula a = new Aula("A1", "Aula", "F2", 0, 20); Docente d = new Docente("x@unisa.it", "X", "Y");
        Prenotazione p = new Prenotazione(a, d, TipoAttivita.LEZIONE, "IS", LocalDate.of(2026,12,10), LocalTime.of(9,0), LocalTime.of(11,0));
        List<Aula> aa = new ArrayList<>(Collections.singletonList(a)); List<Docente> dd = new ArrayList<>(Collections.singletonList(d)); List<Prenotazione> pp = new ArrayList<>(Collections.singletonList(p));
        DatiArchivio archivio = new DatiArchivio(aa, dd, pp); aa.clear(); dd.clear(); pp.clear();
        archivio.getAule().clear(); archivio.getDocenti().clear(); archivio.getPrenotazioni().clear();
        assertSame(a, archivio.getAule().get(0)); assertSame(d, archivio.getDocenti().get(0)); assertSame(p, archivio.getPrenotazioni().get(0));
    }
}
