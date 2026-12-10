package it.unisa.diem.oop.progetto.persistenza;

import it.unisa.diem.oop.progetto.model.Aula;
import it.unisa.diem.oop.progetto.model.Docente;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class ArchivioFileTest {

    @TempDir
    Path tempDir;

    @Test
    void testPercorsoNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new ArchivioFile(null));
        assertThrows(IllegalArgumentException.class, () -> new ArchivioFile("   "));
    }

    @Test
    void testCaricaFileInesistenteRestituisceArchivioVuoto() throws Exception {
        File target = tempDir.resolve("non_esiste.obj").toFile();
        ArchivioFile archivio = new ArchivioFile(target.getAbsolutePath());
        DatiArchivio dati = archivio.carica();
        assertNotNull(dati);
        assertTrue(dati.getAule().isEmpty());
        assertTrue(dati.getDocenti().isEmpty());
        assertTrue(dati.getPrenotazioni().isEmpty());
    }

    @Test
    void testSalvaECaricaRoundTrip() throws Exception {
        File target = tempDir.resolve("archivio_test.obj").toFile();
        ArchivioFile archivio = new ArchivioFile(target.getAbsolutePath());

        Aula aula = new Aula("A1", "Aula 1", "F2", 1, 60);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        DatiArchivio daSalvare = new DatiArchivio(
                Collections.singletonList(aula),
                Collections.singletonList(docente),
                Collections.emptyList()
        );

        archivio.salva(daSalvare);
        DatiArchivio caricati = archivio.carica();

        assertEquals(1, caricati.getAule().size());
        assertEquals("A1", caricati.getAule().get(0).getCodice());
        assertEquals(1, caricati.getDocenti().size());
        assertEquals("m.rossi@unisa.it", caricati.getDocenti().get(0).getEmail());
    }

    @Test
    void testSalvaDatiNullLanciaEccezione() {
        File target = tempDir.resolve("null_test.obj").toFile();
        ArchivioFile archivio = new ArchivioFile(target.getAbsolutePath());
        assertThrows(IllegalArgumentException.class, () -> archivio.salva(null));
    }

    @Test
    void testCaricaFileCorrottoLanciaIOException() throws Exception {
        File corrotto = tempDir.resolve("corrotto.obj").toFile();
        Files.write(corrotto.toPath(), "contenuto non serializzato".getBytes(StandardCharsets.UTF_8));

        ArchivioFile archivio = new ArchivioFile(corrotto.getAbsolutePath());
        assertThrows(IOException.class, archivio::carica);
        assertThrows(IOException.class, () -> ArchivioFile.leggiDaFileEsistente(corrotto));
    }

    @Test
    void testLeggiDaFileEsistenteNonValido() {
        File inesistente = tempDir.resolve("mancante.obj").toFile();
        assertThrows(IOException.class, () -> ArchivioFile.leggiDaFileEsistente(inesistente));
        assertThrows(IOException.class, () -> ArchivioFile.leggiDaFileEsistente(null));
    }

    @Test
    void testLeggiDaFileEsistenteValido() throws Exception {
        File target = tempDir.resolve("esterno_valido.obj").toFile();
        ArchivioFile archivio = new ArchivioFile(target.getAbsolutePath());
        Aula aula = new Aula("B2", "Aula 2", "F3", 0, 80);
        archivio.salva(new DatiArchivio(
                Collections.singletonList(aula),
                Collections.emptyList(),
                Collections.emptyList()
        ));

        DatiArchivio letto = ArchivioFile.leggiDaFileEsistente(target);
        assertNotNull(letto);
        assertEquals(1, letto.getAule().size());
        assertEquals("B2", letto.getAule().get(0).getCodice());
    }
}