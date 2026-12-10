/**
 * @file InterfacciaArchivio.java
 * @brief Interfaccia di astrazione per le operazioni di persistenza dell'archivio.
 */
package it.unisa.diem.oop.progetto.persistenza;

import java.io.IOException;

/**
 * @interface InterfacciaArchivio
 * @brief Definisce il contratto per il salvataggio e il caricamento dei dati del sistema.
 */
public interface InterfacciaArchivio {

    /**
     * @brief Salva l'intero stato dell'archivio sul supporto persistente.
     *
     * @param dati contenitore con le collezioni di aule, docenti e prenotazioni
     * @pre dati != null
     * @post Lo stato dell'archivio è persistito sul supporto configurato.
     * @throws IOException se si verifica un errore durante la scrittura
     */
    void salva(DatiArchivio dati) throws IOException;

    /**
     * @brief Carica l'intero stato dell'archivio dal supporto persistente.
     *
     * @return oggetto DatiArchivio contenente i dati caricati (o vuoto al primo avvio)
     * @post Restituisce un oggetto DatiArchivio non nullo.
     * @throws IOException se si verifica un errore durante la lettura
     * @throws ClassNotFoundException se la classe serializzata non è compatibile
     */
    DatiArchivio carica() throws IOException, ClassNotFoundException;
}
