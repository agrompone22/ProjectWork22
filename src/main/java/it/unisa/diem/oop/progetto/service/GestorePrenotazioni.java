/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.progetto.service;

import it.unisa.diem.oop.progetto.model.Aula;
import it.unisa.diem.oop.progetto.model.Docente;
import it.unisa.diem.oop.progetto.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author gromp
 */
public class GestorePrenotazioni {
    /**
 * @brief Gestore centrale della logica applicativa per le prenotazioni delle aule.
 *
 * Coordina le collezioni di aule, docenti e prenotazioni, applicando i vincoli
 * di integrità, unicità e non sovrapposizione temporale.
 */
    private final Map<String, Aula> aule;
    private final Map<String, Docente> docenti;
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Costruisce un nuovo gestore delle prenotazioni con collezioni vuote.
     */
    public GestorePrenotazioni() {
        this.aule = new HashMap<>();
        this.docenti = new HashMap<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Registra una nuova aula nel sistema.
     *
     * @param aula l'aula da aggiungere
     */
    public void aggiungiAula(Aula aula) {
    }

    /**
     * @brief Aggiorna i dati di un'aula esistente identificata dal codice.
     *
     * @param codice   codice univoco dell'aula da modificare
     * @param nome     nuovo nome dell'aula
     * @param edificio nuovo edificio
     * @param piano    nuovo piano
     * @param capienza nuova capienza massima
     */
    public void modificaAula(String codice, String nome, String edificio, String piano, int capienza) {
    }

    /**
     * @brief Rimuove un'aula dal sistema dato il suo codice identificativo.
     *
     * @param codice codice univoco dell'aula da rimuovere
     */
    public void rimuoviAula(String codice) {
    }

    /**
     * @brief Restituisce l'elenco completo delle aule registrate.
     *
     * @return lista delle aule presenti nel sistema
     */
    public List<Aula> getElencoAule() {
        return null;
    }

    /**
     * @brief Cerca le aule che soddisfano i criteri di filtro specificati.
     *
     * @param nome        filtro sul nome dell'aula (null o vuoto se non applicato)
     * @param codice      filtro sul codice dell'aula (null o vuoto se non applicato)
     * @param capienzaMin capienza minima richiesta
     * @return lista delle aule corrispondenti ai criteri
     */
    public List<Aula> cercaAule(String nome, String codice, int capienzaMin) {
        return null;
    }

    /**
     * @brief Registra un nuovo docente nel sistema.
     *
     * @param docente il docente da aggiungere
     */
    public void aggiungiDocente(Docente docente) {
    }

    /**
     * @brief Aggiorna i dati anagrafici di un docente esistente.
     *
     * @param email   e-mail istituzionale univoca del docente da modificare
     * @param nome    nuovo nome del docente
     * @param cognome nuovo cognome del docente
     */
    public void modificaDocente(String email, String nome, String cognome) {
    }

    /**
     * @brief Rimuove un docente dal sistema data la sua e-mail istituzionale.
     *
     * @param email e-mail univoca del docente da rimuovere
     */
    public void rimuoviDocente(String email) {
    }

    /**
     * @brief Restituisce l'elenco completo dei docenti registrati.
     *
     * @return lista dei docenti presenti nel sistema
     */
    public List<Docente> getElencoDocenti() {
        return null;
    }

    /**
     * @brief Cerca i docenti che soddisfano i criteri di filtro specificati.
     *
     * @param cognome filtro sul cognome del docente (null o vuoto se non applicato)
     * @param email   filtro sull'e-mail del docente (null o vuoto se non applicato)
     * @return lista dei docenti corrispondenti ai criteri
     */
    public List<Docente> cercaDocenti(String cognome, String email) {
        return null;
    }

    /**
     * @brief Individua tutte le aule libere in una specifica data e fascia oraria.
     *
     * @param data   data richiesta
     * @param inizio ora di inizio della fascia richiesta
     * @param fine   ora di fine della fascia richiesta
     * @return lista delle aule disponibili nell'intervallo indicato
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine) {
        return null;
    }

    /**
     * @brief Registra una nuova prenotazione (singola o serie ricorrente) previa verifica di disponibilità.
     *
     * @param prenotazione la prenotazione da inserire
     */
    public void aggiungiPrenotazione(Prenotazione prenotazione) {
    }

    /**
     * @brief Rimuove una singola prenotazione dal sistema.
     *
     * @param prenotazione la prenotazione da rimuovere
     */
    public void rimuoviPrenotazione(Prenotazione prenotazione) {
    }

    /**
     * @brief Rimuove l'intera serie ricorrente a cui appartiene la prenotazione indicata.
     *
     * @param prenotazione una prenotazione appartenente alla serie da eliminare
     */
    public void rimuoviSerieRicorrente(Prenotazione prenotazione) {
    }

    /**
     * @brief Restituisce l'elenco completo delle prenotazioni registrate.
     *
     * @return lista delle prenotazioni presenti nel sistema
     */
    public List<Prenotazione> getElencoPrenotazioni() {
        return null;
    }

    /**
     * @brief Filtra le prenotazioni per aula e/o per docente.
     *
     * @param aula    aula su cui filtrare (null per tutte le aule)
     * @param docente docente su cui filtrare (null per tutti i docenti)
     * @return lista delle prenotazioni corrispondenti ai filtri
     */
    public List<Prenotazione> filtraPrenotazioni(Aula aula, Docente docente) {
        return null;
    }
}
}
