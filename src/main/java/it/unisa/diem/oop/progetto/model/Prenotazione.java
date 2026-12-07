/**
 * @file Prenotazione.java
 * @brief Rappresenta una prenotazione universitaria di un'aula.
 */
package it.unisa.diem.oop.progetto.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @class Prenotazione
 * @brief Modella una prenotazione (singola o parte di una serie ricorrente settimanale) di un'aula.
 *
 * @invariant aula != null && docente != null && tipoAttivita != null
 * @invariant denominazione != null && !denominazione.isBlank()
 * @invariant data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
 * @invariant dataFineRicorrenza == null || !dataFineRicorrenza.isBefore(data)
 */
public class Prenotazione implements Serializable {

    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private String denominazione;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private LocalDate dataFineRicorrenza;

    /**
     * @brief Costruisce una nuova prenotazione singola (non ricorrente).
     *
     * @pre aula, docente, tipoAttivita, data, oraInizio e oraFine non null;
     *      denominazione non nulla/vuota; oraFine successiva a oraInizio.
     * @post !isRicorrente() && getDataFineRicorrenza() == null
     * @param aula          aula prenotata
     * @param docente       docente responsabile
     * @param tipoAttivita  tipologia dell'attivita
     * @param denominazione nome o descrizione dell'attivita
     * @param data          data della prenotazione
     * @param oraInizio     ora di inizio
     * @param oraFine       ora di fine
     * @throws IllegalArgumentException se un parametro obbligatorio e' nullo/vuoto
     *                                  o se oraFine non e' successiva a oraInizio
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita,
                        String denominazione, LocalDate data,
                        LocalTime oraInizio, LocalTime oraFine) {
    }

    /**
     * @brief Costruisce una nuova prenotazione con eventuale ricorrenza settimanale.
     *
     * @pre aula, docente, tipoAttivita, data, oraInizio e oraFine non null;
     *      denominazione non nulla/vuota; oraFine successiva a oraInizio;
     *      se dataFineRicorrenza != null, non deve precedere data.
     * @post isRicorrente() == (dataFineRicorrenza != null)
     * @param aula               aula prenotata
     * @param docente            docente responsabile
     * @param tipoAttivita       tipologia dell'attivita
     * @param denominazione      nome o descrizione dell'attivita
     * @param data               data della prima occorrenza
     * @param oraInizio          ora di inizio
     * @param oraFine            ora di fine
     * @param dataFineRicorrenza data di termine della ricorrenza (null se singola)
     * @throws IllegalArgumentException se i vincoli sui parametri o sull'intervallo temporale sono violati
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita,
                        String denominazione, LocalDate data,
                        LocalTime oraInizio, LocalTime oraFine,
                        LocalDate dataFineRicorrenza) {
    }

    /**
     * @brief Indica se la prenotazione appartiene a una serie ricorrente.
     *
     * @return true se dataFineRicorrenza != null, false se singola
     */
    public boolean isRicorrente() {
        return false;
    }

    /**
     * @brief Verifica se la fascia oraria di questa prenotazione si sovrappone a un intervallo dato.
     *
     * Due fasce orarie adiacenti (es. 10:00-11:00 e 11:00-12:00) non sono considerate sovrapposte.
     *
     * @pre altraData != null, altroInizio != null, altraFine != null
     * @param altraData   data da confrontare
     * @param altroInizio ora di inizio da confrontare
     * @param altraFine   ora di fine da confrontare
     * @return true se la data coincide e gli intervalli orari si intersecano, false altrimenti
     */
    public boolean siSovrapponeA(LocalDate altraData, LocalTime altroInizio, LocalTime altraFine) {
        return false;
    }

    /**
     * @brief Verifica se questa prenotazione appartiene alla stessa serie ricorrente di un'altra.
     *
     * @param altra prenotazione da confrontare
     * @return true se entrambe sono ricorrenti e condividono aula, docente, attivita,
     *         fascia oraria, giorno della settimana e data di fine ricorrenza; false altrimenti
     */
    public boolean stessaSerieDi(Prenotazione altra) {
        return false;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     *
     * @return aula della prenotazione
     */
    public Aula getAula() {
        return null;
    }

    /**
     * @brief Aggiorna l'aula prenotata.
     *
     * @pre aula != null
     * @post getAula().equals(aula)
     * @param aula nuova aula
     * @throws IllegalArgumentException se aula e' null
     */
    public void setAula(Aula aula) {
    }

    /**
     * @brief Restituisce il docente responsabile della prenotazione.
     *
     * @return docente responsabile
     */
    public Docente getDocente() {
        return null;
    }

    /**
     * @brief Aggiorna il docente responsabile della prenotazione.
     *
     * @pre docente != null
     * @post getDocente().equals(docente)
     * @param docente nuovo docente
     * @throws IllegalArgumentException se docente e' null
     */
    public void setDocente(Docente docente) {
    }

    /**
     * @brief Restituisce la tipologia di attivita.
     *
     * @return tipo di attivita
     */
    public TipoAttivita getTipoAttivita() {
        return null;
    }

    /**
     * @brief Aggiorna la tipologia di attivita.
     *
     * @pre tipoAttivita != null
     * @post getTipoAttivita() == tipoAttivita
     * @param tipoAttivita nuovo tipo di attivita
     * @throws IllegalArgumentException se tipoAttivita e' null
     */
    public void setTipoAttivita(TipoAttivita tipoAttivita) {
    }

    /**
     * @brief Restituisce la denominazione dell'attivita.
     *
     * @return denominazione dell'attivita
     */
    public String getDenominazione() {
        return null;
    }

    /**
     * @brief Aggiorna la denominazione dell'attivita.
     *
     * @pre denominazione != null e non composta da soli spazi.
     * @post getDenominazione().equals(denominazione)
     * @param denominazione nuova denominazione
     * @throws IllegalArgumentException se denominazione e' nulla o vuota
     */
    public void setDenominazione(String denominazione) {
    }

    /**
     * @brief Restituisce la data della prenotazione.
     *
     * @return data della prenotazione
     */
    public LocalDate getData() {
        return null;
    }

    /**
     * @brief Aggiorna la data della prenotazione.
     *
     * @pre data != null e, se dataFineRicorrenza != null, data non successiva a dataFineRicorrenza.
     * @post getData().equals(data)
     * @param data nuova data
     * @throws IllegalArgumentException se data e' null o successiva a dataFineRicorrenza
     */
    public void setData(LocalDate data) {
    }

    /**
     * @brief Restituisce l'ora di inizio della prenotazione.
     *
     * @return ora di inizio
     */
    public LocalTime getOraInizio() {
        return null;
    }

    /**
     * @brief Aggiorna l'ora di inizio della prenotazione.
     *
     * @pre oraInizio != null e precedente a oraFine.
     * @post getOraInizio().equals(oraInizio)
     * @param oraInizio nuova ora di inizio
     * @throws IllegalArgumentException se oraInizio e' null o non precede oraFine
     */
    public void setOraInizio(LocalTime oraInizio) {
    }

    /**
     * @brief Restituisce l'ora di fine della prenotazione.
     *
     * @return ora di fine
     */
    public LocalTime getOraFine() {
        return null;
    }

    /**
     * @brief Aggiorna l'ora di fine della prenotazione.
     *
     * @pre oraFine != null e successiva a oraInizio.
     * @post getOraFine().equals(oraFine)
     * @param oraFine nuova ora di fine
     * @throws IllegalArgumentException se oraFine e' null o non e' successiva a oraInizio
     */
    public void setOraFine(LocalTime oraFine) {
    }

    /**
     * @brief Restituisce la data di fine ricorrenza.
     *
     * @return data di termine della ricorrenza, oppure null se singola
     */
    public LocalDate getDataFineRicorrenza() {
        return null;
    }

    /**
     * @brief Aggiorna la data di fine ricorrenza.
     *
     * @pre se dataFineRicorrenza != null, non deve precedere data.
     * @post isRicorrente() == (dataFineRicorrenza != null)
     * @param dataFineRicorrenza nuova data di fine ricorrenza
     * @throws IllegalArgumentException se dataFineRicorrenza precede data
     */
    public void setDataFineRicorrenza(LocalDate dataFineRicorrenza) {
    }

    /**
     * @brief Confronta due prenotazioni in base ad aula, data e ora di inizio.
     *
     * @param o oggetto da confrontare
     * @return true se rappresentano lo stesso slot prenotato nella stessa aula, false altrimenti
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Restituisce l'hash code calcolato su aula, data e ora di inizio.
     *
     * @return valore hash coerente con equals
     */
    @Override
    public int hashCode() {
        return 0;
    }

    /**
     * @brief Restituisce una descrizione testuale sintetica della prenotazione.
     *
     * @return stringa contenente data, fascia oraria, aula, attivita e docente
     */
    @Override
    public String toString() {
        return null;
    }
}