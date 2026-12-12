/**
 * @file ArchivioFile.java
 * @brief Implementazione della persistenza su file binario locale tramite serializzazione Java.
 */
package it.unisa.diem.oop.progetto.persistenza;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * @class ArchivioFile
 * @brief Gestisce la lettura e la scrittura di DatiArchivio su un file locale.
 *
 * @invariant percorsoFile != null && !percorsoFile.trim().isEmpty()
 */
public class ArchivioFile implements InterfacciaArchivio {

    private final String percorsoFile;

    /**
     * @brief Costruisce un gestore di persistenza associato al file indicato.
     *
     * @param percorsoFile percorso o nome del file binario (es. "archivio.obj")
     * @pre percorsoFile != null && !percorsoFile.trim().isEmpty()
     * @post getPercorsoFile().equals(percorsoFile.trim())
     * @throws IllegalArgumentException se il percorso è nullo o vuoto
     */
    public ArchivioFile(String percorsoFile) {
        if (percorsoFile == null || percorsoFile.trim().isEmpty()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }
        this.percorsoFile = percorsoFile.trim();
    }

    /**
     * @brief Restituisce il percorso del file associato a questo archivio.
     *
     * @return percorso del file
     */
    public String getPercorsoFile() {
        return percorsoFile;
    }


/**
 * @brief Salva i dati dell'archivio mediante scrittura atomica.
 *
 * @param dati contenitore dei dati da salvare
 * @pre dati != null
 * @post In caso di successo, il file contiene i nuovi dati.
 * @post In caso di errore durante la scrittura, l'archivio
 * precedente rimane invariato.
 * @throws IOException in caso di errore di I/O
 * @throws IllegalArgumentException se dati è nullo
 */
@Override
public void salva(DatiArchivio dati) throws IOException {
    if (dati == null) {
        throw new IllegalArgumentException(
                "I dati dell'archivio non possono essere nulli.");
    }

    Path destinazione = new File(percorsoFile)
            .toPath().toAbsolutePath();

    if (destinazione.getParent() == null) {
        throw new IOException("Percorso di archivio non valido.");
    }

    Path temporaneo = Files.createTempFile(
            destinazione.getParent(), "archivio-", ".tmp");

    try {
        try (FileOutputStream fos =
                     new FileOutputStream(temporaneo.toFile());
             BufferedOutputStream bos =
                     new BufferedOutputStream(fos);
             ObjectOutputStream oos =
                     new ObjectOutputStream(bos)) {

            oos.writeObject(dati);
        }

        Files.move(temporaneo, destinazione,
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING);

    } catch (IOException | RuntimeException | Error e) {
        try {
            Files.deleteIfExists(temporaneo);
        } catch (IOException errorePulizia) {
            e.addSuppressed(errorePulizia);
        }
        throw e;
    }
}


    /**
     * @brief Deserializza l'oggetto DatiArchivio dal file configurato.
     *
     * @return DatiArchivio letto dal disco, oppure un archivio vuoto se il file non esiste ancora
     * @throws IOException in caso di errore di I/O o formato file non valido
     * @throws ClassNotFoundException se la classe deserializzata non viene trovata
     */
    @Override
    public DatiArchivio carica() throws IOException, ClassNotFoundException {
        File file = new File(percorsoFile);
        if (!file.exists()) {
            return new DatiArchivio();
        }
        return leggiDaFileEsistente(file);
    }

    /**
     * @brief Legge e valida un archivio da un file locale che deve già esistere sul disco.
     *
     * @param file file locale da caricare
     * @return oggetto DatiArchivio deserializzato
     * @pre file != null && file.exists() && file.isFile()
     * @post Restituisce un'istanza valida di DatiArchivio letta dal file.
     * @throws IOException se il file non esiste, non è leggibile o non contiene un archivio valido
     * @throws ClassNotFoundException se la classe deserializzata non è compatibile
     */
    public static DatiArchivio leggiDaFileEsistente(File file) throws IOException, ClassNotFoundException {
        if (file == null || !file.exists() || !file.isFile()) {
            throw new IOException("Il file selezionato non esiste o non è valido.");
        }
        try (FileInputStream fis = new FileInputStream(file);
             BufferedInputStream bis = new BufferedInputStream(fis);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            Object letto = ois.readObject();
            if (letto instanceof DatiArchivio) {
                return (DatiArchivio) letto;
            }
            throw new IOException("Il contenuto del file non corrisponde a un archivio valido.");
        }
    }
}