package it.unisa.diem.oop.progetto.persistenza;

import it.unisa.diem.oop.progetto.model.Aula;
import java.io.*;
import java.nio.file.*;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** UC17, flusso 3a.3: l'ultimo archivio valido deve sopravvivere a un errore di scrittura. */
public class BugSalvataggioTest {
    @TempDir Path dir;
    private static class AulaNonSerializzabile extends Aula {
        private static final long serialVersionUID = 1L;
        AulaNonSerializzabile() { super("B2", "Aula", "F2", 0, 20); }
        private void writeObject(ObjectOutputStream out) throws IOException {
            throw new IOException("Errore di serializzazione simulato");
        }
    }
    @Test public void rf310SalvataggioFallitoConservaUltimoFileValido() throws Exception {
        Path file = dir.resolve("archivio.obj"); ArchivioFile archivio = new ArchivioFile(file.toString());
        archivio.salva(new DatiArchivio(Collections.singletonList(new Aula("A1", "Aula", "F2", 0, 20)), null, null));
        byte[] prima = Files.readAllBytes(file);
        assertThrows(IOException.class, () -> archivio.salva(new DatiArchivio(Collections.singletonList(new AulaNonSerializzabile()), null, null)));
        assertArrayEquals(prima, Files.readAllBytes(file), "UC17: l'ultimo archivio salvato correttamente deve rimanere intatto");
        assertEquals("A1", archivio.carica().getAule().get(0).getCodice());
    }
}
