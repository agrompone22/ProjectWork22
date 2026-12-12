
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
 * @brief Incapsula le collezioni di aule, docenti e prenotazioni
 * in un unico oggetto serializzabile.
 *
 * @details Rappresenta un contenitore utilizzato per trasferire
 * i dati tra il servizio applicativo e lo strato di persistenza.
 *
 * Le liste ricevute dai costruttori e quelle restituite dai getter
 * vengono copiate per evitare modifiche dirette alla struttura
 * delle collezioni interne.
 *
 * @invariant aule != null
 * @invariant docenti != null
 * @invariant prenotazioni != null
 *
 * @note Le copie delle liste sono superficiali: gli oggetti
 * contenuti nelle collezioni non vengono duplicati.
 *
 * @author Gruppo 22
 */
public class DatiArchivio implements Serializable {

    /** @brief Identificativo della versione per la serializzazione. */
    private static final long serialVersionUID = 1L;

    /** @brief Collezione delle aule contenute nell'archivio. */
    private final List<Aula> aule;

    /** @brief Collezione dei docenti contenuti nell'archivio. */
    private final List<Docente> docenti;

    /** @brief Collezione delle prenotazioni contenute nell'archivio. */
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Costruisce un contenitore archivio vuoto.
     *
     * @details Inizializza le tre collezioni interne
     * mediante nuove istanze di ArrayList.
     *
     * @post getAule().isEmpty()
     * @post getDocenti().isEmpty()
     * @post getPrenotazioni().isEmpty()
     * @post Tutte le invarianti della classe sono soddisfatte.
     */
    public DatiArchivio() {
        this.aule = new ArrayList<>();
        this.docenti = new ArrayList<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Costruisce un contenitore archivio popolato
     * con le liste fornite.
     *
     * @details Crea una copia superficiale di ciascuna lista
     * ricevuta come parametro.
     *
     * Se una lista ricevuta e' nulla, viene sostituita
     * con una nuova lista vuota.
     *
     * @param aule lista delle aule da salvare, eventualmente nulla
     * @param docenti lista dei docenti da salvare, eventualmente nulla
     * @param prenotazioni lista delle prenotazioni da salvare,
     * eventualmente nulla
     *
     * @post Tutte le collezioni interne sono non nulle.
     * @post Le liste interne contengono gli elementi delle
     * rispettive liste ricevute, nello stesso ordine.
     * @post Per ogni parametro nullo, la corrispondente
     * lista interna e' vuota.
     * @post Le liste ricevute come parametri rimangono invariate.
     *
     * @note Le modifiche strutturali alle liste originali
     * non si riflettono sulle collezioni interne.
     * @note Gli elementi delle liste non vengono clonati.
     */
    public DatiArchivio(List<Aula> aule, List<Docente> docenti,
                        List<Prenotazione> prenotazioni) {
        this.aule = (aule != null) ? new ArrayList<>(aule) : new ArrayList<>();
        this.docenti = (docenti != null) ? new ArrayList<>(docenti) : new ArrayList<>();
        this.prenotazioni = (prenotazioni != null) ? new ArrayList<>(prenotazioni) : new ArrayList<>();
    }

    /**
     * @brief Restituisce una copia della lista delle aule salvate.
     *
     * @return nuova lista contenente le aule dell'archivio,
     * eventualmente vuota ma mai nulla
     * @post La collezione interna delle aule rimane invariata.
     * @note Le modifiche strutturali alla lista restituita
     * non alterano la lista interna.
     * @note Gli oggetti Aula contenuti nella lista
     * sono riferimenti alle istanze originali.
     */
    public List<Aula> getAule() {
        return new ArrayList<>(aule);
    }

    /**
     * @brief Restituisce una copia della lista dei docenti salvati.
     *
     * @return nuova lista contenente i docenti dell'archivio,
     * eventualmente vuota ma mai nulla
     * @post La collezione interna dei docenti rimane invariata.
     * @note Le modifiche strutturali alla lista restituita
     * non alterano la lista interna.
     * @note Gli oggetti Docente contenuti nella lista
     * sono riferimenti alle istanze originali.
     */
    public List<Docente> getDocenti() {
        return new ArrayList<>(docenti);
    }

    /**
     * @brief Restituisce una copia della lista delle prenotazioni salvate.
     *
     * @return nuova lista contenente le prenotazioni dell'archivio,
     * eventualmente vuota ma mai nulla
     * @post La collezione interna delle prenotazioni rimane invariata.
     * @note Le modifiche strutturali alla lista restituita
     * non alterano la lista interna.
     * @note Gli oggetti Prenotazione contenuti nella lista
     * sono riferimenti alle istanze originali.
     */
    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }
}
