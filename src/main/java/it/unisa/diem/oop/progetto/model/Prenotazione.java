/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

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
 */

/**
 *
 * @author gromp
 */
public class Prenotazione implements Serializable{

    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private String denominazione;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private LocalDate dataFineRicorrenza;

    /**
     * Costruisce una nuova prenotazione singola.
     *
     * @param aula          aula prenotata
     * @param docente       docente responsabile
     * @param tipoAttivita  tipologia dell'attivita
     * @param denominazione nome o descrizione dell'attivita
     * @param data          data della prenotazione
     * @param oraInizio     ora di inizio
     * @param oraFine       ora di fine
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita,
                        String denominazione, LocalDate data,
                        LocalTime oraInizio, LocalTime oraFine) {
    }

    /**
     * Costruisce una nuova prenotazione con ricorrenza settimanale.
     *
     * @param aula               aula prenotata
     * @param docente            docente responsabile
     * @param tipoAttivita       tipologia dell'attivita
     * @param denominazione      nome o descrizione dell'attivita
     * @param data               data della prima occorrenza
     * @param oraInizio          ora di inizio
     * @param oraFine            ora di fine
     * @param dataFineRicorrenza data di termine della ricorrenza (null se singola)
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita,
                        String denominazione, LocalDate data,
                        LocalTime oraInizio, LocalTime oraFine,
                        LocalDate dataFineRicorrenza) {
    }

    /**
     * Indica se la prenotazione appartiene a una serie ricorrente.
     *
     * @return true se ricorrente, false se singola
     */
    public boolean isRicorrente() {
        return false;
    }
/**
     * Verifica se la fascia oraria di questa prenotazione si sovrappone a un intervallo dato.
     *
     * @param altraData   data da confrontare
     * @param altroInizio ora di inizio da confrontare
     * @param altraFine   ora di fine da confrontare
     * @return true se vi e' sovrapposizione temporale, false altrimenti
     */
    public boolean siSovrapponeA(LocalDate altraData, LocalTime altroInizio, LocalTime altraFine) {
        return false;
    }

    /**
     * Verifica se questa prenotazione appartiene alla stessa serie ricorrente di un'altra.
     *
     * @param altra prenotazione da confrontare
     * @return true se appartengono alla stessa serie, false altrimenti
     */
    public boolean stessaSerieDi(Prenotazione altra) {
        return false;
    }

    /**
     * Restituisce l'aula prenotata.
     *
     * @return aula della prenotazione
     */
    public Aula getAula() {
        return null;
    }

    /**
     * Aggiorna l'aula prenotata.
     *
     * @param aula nuova aula
     */
    public void setAula(Aula aula) {
    }

    /**
     * Restituisce il docente responsabile della prenotazione.
     *
     * @return docente responsabile
     */
    public Docente getDocente() {
        return null;
    }

    /**
     * Aggiorna il docente responsabile della prenotazione.
     *
     * @param docente nuovo docente
     */
    public void setDocente(Docente docente) {
    }

    /**
     * Restituisce la tipologia di attivita.
     *
     * @return tipo di attivita
     */
    public TipoAttivita getTipoAttivita() {
        return null;
    }

    /**
     * Aggiorna la tipologia di attivita.
     *
     * @param tipoAttivita nuovo tipo di attivita
     */
    public void setTipoAttivita(TipoAttivita tipoAttivita) {
    }

    /**
     * Restituisce la denominazione dell'attivita.
     *
     * @return denominazione dell'attivita
     */
    public String getDenominazione() {
        return null;
    }

    /**
     * Aggiorna la denominazione dell'attivita.
     *
     * @param denominazione nuova denominazione
     */
    public void setDenominazione(String denominazione) {
    }

    /**
     * Restituisce la data della prenotazione.
     *
     * @return data della prenotazione
     */
    public LocalDate getData() {
        return null;
    }

    /**
     * Aggiorna la data della prenotazione.
     *
     * @param data nuova data
     */
    public void setData(LocalDate data) {
    }

    /**
     * Restituisce l'ora di inizio della prenotazione.
     *
     * @return ora di inizio
     */
    public LocalTime getOraInizio() {
        return null;
    }

    /**
     * Aggiorna l'ora di inizio della prenotazione.
     *
     * @param oraInizio nuova ora di inizio
     */
    public void setOraInizio(LocalTime oraInizio) {
    }

    /**
     * Restituisce l'ora di fine della prenotazione.
     *
     * @return ora di fine
     */
    public LocalTime getOraFine() {
        return null;
    }

    /**
     * Aggiorna l'ora di fine della prenotazione.
     *
     * @param oraFine nuova ora di fine
     */
    public void setOraFine(LocalTime oraFine) {
    }

    /**
     * Restituisce la data di fine ricorrenza.
     *
     * @return data di termine della ricorrenza, oppure null se singola
     */
    public LocalDate getDataFineRicorrenza() {
        return null;
    }

    /**
     * Aggiorna la data di fine ricorrenza.
     *
     * @param dataFineRicorrenza nuova data di fine ricorrenza
     */
    public void setDataFineRicorrenza(LocalDate dataFineRicorrenza) {
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public String toString() {
        return null;
    }
}