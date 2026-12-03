/**
 * @file ArchivioFile.java
 * @brief Implementazione della persistenza su file binario locale tramite serializzazione Java.
 */
package it.unisa.diem.oop.progetto.persistenza;

import java.io.File;
import java.io.IOException;

/**
 * @class ArchivioFile
 * @brief Gestisce la lettura e la scrittura di DatiArchivio su un file locale.
 */
public class ArchivioFile implements InterfacciaArchivio {

    private final String percorsoFile;

    /**
     * @brief Costruisce un gestore di persistenza associato al file indicato.
     *
     * @pre percorsoFile != null e non composto da soli spazi.
     * @param percorsoFile percorso o nome del file binario (es. "archivio.obj")
     * @throws IllegalArgumentException se il percorso e' nullo o vuoto
     */
    public ArchivioFile(String percorsoFile) {
        this.percorsoFile = percorsoFile;
    }

    /**
     * @brief Restituisce il percorso del file associato a questo archivio.
     *
     * @return percorso del file
     */
    public String getPercorsoFile() {
        return null;
    }

    /**
     * @brief Serializza l'oggetto DatiArchivio sul file configurato.
     *
     * @pre dati != null
     * @param dati contenitore dei dati da salvare
     * @throws IOException in caso di errore di I/O su file
     * @throws IllegalArgumentException se dati e' nullo
     */
    @Override
    public void salva(DatiArchivio dati) throws IOException {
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
        return null;
    }

    /**
     * @brief Legge e valida un archivio da un file locale che deve gia' esistere sul disco.
     *
     * @pre file != null && file.exists() && file.isFile()
     * @param file file locale da caricare
     * @return oggetto DatiArchivio deserializzato
     * @throws IOException se il file non esiste, non e' leggibile o non contiene un archivio valido
     * @throws ClassNotFoundException se la classe deserializzata non e' compatibile
     */
    public static DatiArchivio leggiDaFileEsistente(File file) throws IOException, ClassNotFoundException {
        return null;
    }
}