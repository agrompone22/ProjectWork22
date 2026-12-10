/**
 * @file DatiArchivio.java
 * @brief Contenitore serializzabile per il salvataggio dell'archivio su file.
 */
package it.unisa.diem.oop.progetto.persistenza;

import it.unisa.diem.oop.progetto.model.Aula;
import it.unisa.diem.oop.progetto.model.Docente;
import it.unisa.diem.oop.progetto.model.Prenotazione;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @class DatiArchivio
 * @brief Incapsula le collezioni di aule, docenti e prenotazioni in un unico oggetto serializzabile.
 *
 * @invariant aule != null && docenti != null && prenotazioni != null
 *
 */
public class DatiArchivio implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Aula> aule;
    private final List<Docente> docenti;
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Costruisce un contenitore archivio vuoto.
     */
    public DatiArchivio() {
        this.aule = new ArrayList<>();
        this.docenti = new ArrayList<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Costruisce un contenitore archivio popolato con le liste fornite.
     *
     * @param aule         lista delle aule da salvare
     * @param docenti      lista dei docenti da salvare
     * @param prenotazioni lista delle prenotazioni da salvare
     */
    public DatiArchivio(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
        this.aule = (aule != null) ? new ArrayList<>(aule) : new ArrayList<>();
        this.docenti = (docenti != null) ? new ArrayList<>(docenti) : new ArrayList<>();
        this.prenotazioni = (prenotazioni != null) ? new ArrayList<>(prenotazioni) : new ArrayList<>();
    }

    /**
     * @brief Restituisce una copia della lista delle aule salvate.
     *
     * @return lista di oggetti Aula
     */
    public List<Aula> getAule() {
        return new ArrayList<>(aule);
    }

    /**
     * @brief Restituisce una copia della lista dei docenti salvati.
     *
     * @return lista di oggetti Docente
     */
    public List<Docente> getDocenti() {
        return new ArrayList<>(docenti);
    }

    /**
     * @brief Restituisce una copia della lista delle prenotazioni salvate.
     *
     * @return lista di oggetti Prenotazione
     */
    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }
}
