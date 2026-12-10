/**
 * @file Prenotazione.java
 * @brief Rappresenta una prenotazione universitaria di un'aula.
 */
package it.unisa.diem.oop.progetto.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * @class Prenotazione
 * @brief Modella una prenotazione (singola o parte di una serie ricorrente settimanale) di un'aula.
 *
 * @invariant aula != null && docente != null && tipoAttivita != null
 * @invariant denominazione != null && !denominazione.trim().isEmpty()
 * @invariant data != null && oraInizio != null && oraFine != null
 * @invariant oraFine.isAfter(oraInizio)
 * @invariant dataFineRicorrenza == null || !dataFineRicorrenza.isBefore(data)
 *
 * @author Gruppo 22
 */
public class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Formato italiano giorno/mese/anno utilizzato per la visualizzazione delle date. */
    public static final DateTimeFormatter FORMATO_DATA_IT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private String denominazione;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private LocalDate dataFineRicorrenza;

    /**
     * @brief Costruisce una nuova prenotazione singola.
     *
     * @param aula          aula prenotata
     * @param docente       docente responsabile
     * @param tipoAttivita  tipologia dell'attività
     * @param denominazione nome o descrizione dell'attività
     * @param data          data della prenotazione
     * @param oraInizio     ora di inizio
     * @param oraFine       ora di fine
     * @throws IllegalArgumentException se uno dei parametri obbligatori non è valido
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita,
                        String denominazione, LocalDate data,
                        LocalTime oraInizio, LocalTime oraFine) {
        this(aula, docente, tipoAttivita, denominazione, data, oraInizio, oraFine, null);
    }

    /**
     * @brief Costruisce una nuova prenotazione con eventuale ricorrenza settimanale.
     *
     * @param aula               aula prenotata
     * @param docente            docente responsabile
     * @param tipoAttivita       tipologia dell'attività
     * @param denominazione      nome o descrizione dell'attività
     * @param data               data della prima occorrenza
     * @param oraInizio          ora di inizio
     * @param oraFine            ora di fine
     * @param dataFineRicorrenza data di termine della ricorrenza (null se singola)
     * @pre aula != null && docente != null && tipoAttivita != null
     * @pre denominazione != null && !denominazione.trim().isEmpty()
     * @pre data != null && oraInizio != null && oraFine != null && oraFine.isAfter(oraInizio)
     * @pre dataFineRicorrenza == null || !dataFineRicorrenza.isBefore(data)
     * @post La prenotazione è inizializzata con tutti i vincoli temporali soddisfatti.
     * @throws IllegalArgumentException se uno dei parametri obbligatori o l'intervallo temporale non è valido
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita,
                        String denominazione, LocalDate data,
                        LocalTime oraInizio, LocalTime oraFine,
                        LocalDate dataFineRicorrenza) {
        if (aula == null) {
            throw new IllegalArgumentException("L'aula della prenotazione non può essere nulla.");
        }
        if (docente == null) {
            throw new IllegalArgumentException("Il docente responsabile non può essere nullo.");
        }
        if (tipoAttivita == null) {
            throw new IllegalArgumentException("Il tipo di attività non può essere nullo.");
        }
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new IllegalArgumentException("La denominazione della prenotazione non può essere vuota.");
        }
        if (data == null) {
            throw new IllegalArgumentException("La data della prenotazione non può essere nulla.");
        }
        if (oraInizio == null || oraFine == null) {
            throw new IllegalArgumentException("L'ora di inizio e l'ora di fine non possono essere nulle.");
        }
        if (!oraFine.isAfter(oraInizio)) {
            throw new IllegalArgumentException("L'ora di fine deve essere strettamente successiva all'ora di inizio.");
        }
        if (dataFineRicorrenza != null && dataFineRicorrenza.isBefore(data)) {
            throw new IllegalArgumentException("La data di fine ricorrenza non può precedere la data iniziale.");
        }

        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione.trim();
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.dataFineRicorrenza = dataFineRicorrenza;
    }

    /**
     * @brief Indica se la prenotazione appartiene a una serie ricorrente.
     *
     * @return true se ricorrente, false se singola
     */
    public boolean isRicorrente() {
        return dataFineRicorrenza != null;
    }

    /**
     * @brief Verifica se la fascia oraria di questa prenotazione si sovrappone a un intervallo dato.
     *
     * Due fasce adiacenti (es. 08:30-10:30 e 10:30-12:30) sono compatibili e non producono conflitto.
     *
     * @param altraData   data da confrontare
     * @param altroInizio ora di inizio da confrontare
     * @param altraFine   ora di fine da confrontare
     * @pre altraData != null && altroInizio != null && altraFine != null && altraFine.isAfter(altroInizio)
     * @post Lo stato dell'oggetto rimane invariato.
     * @return true se vi è sovrapposizione temporale, false altrimenti
     * @throws IllegalArgumentException se i parametri temporali sono nulli o non validi
     */
    public boolean siSovrapponeA(LocalDate altraData, LocalTime altroInizio, LocalTime altraFine) {
        if (altraData == null || altroInizio == null || altraFine == null) {
            throw new IllegalArgumentException("Data, ora di inizio e ora di fine non possono essere nulli.");
        }
        if (!altraFine.isAfter(altroInizio)) {
            throw new IllegalArgumentException("L'ora di fine dell'intervallo deve essere successiva all'ora di inizio.");
        }
        if (!this.data.equals(altraData)) {
            return false;
        }
        return this.oraInizio.isBefore(altraFine) && altroInizio.isBefore(this.oraFine);
    }

    /**
     * @brief Verifica se questa prenotazione appartiene alla stessa serie ricorrente di un'altra.
     *
     * @param altra prenotazione da confrontare
     * @return true se appartengono alla stessa serie, false altrimenti
     */
    public boolean stessaSerieDi(Prenotazione altra) {
        if (altra == null || !this.isRicorrente() || !altra.isRicorrente()) {
            return false;
        }
        return Objects.equals(this.aula, altra.aula)
                && Objects.equals(this.docente, altra.docente)
                && this.tipoAttivita == altra.tipoAttivita
                && Objects.equals(this.denominazione, altra.denominazione)
                && Objects.equals(this.oraInizio, altra.oraInizio)
                && Objects.equals(this.oraFine, altra.oraFine)
                && Objects.equals(this.dataFineRicorrenza, altra.dataFineRicorrenza)
                && this.data.getDayOfWeek() == altra.data.getDayOfWeek();
    }

    /**
     * @brief Restituisce l'aula prenotata.
     *
     * @return aula della prenotazione
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Aggiorna l'aula prenotata.
     *
     * @param aula nuova aula
     * @throws IllegalArgumentException se l'aula è nulla
     */
    public void setAula(Aula aula) {
        if (aula == null) {
            throw new IllegalArgumentException("L'aula della prenotazione non può essere nulla.");
        }
        this.aula = aula;
    }

    /**
     * @brief Restituisce il docente responsabile della prenotazione.
     *
     * @return docente responsabile
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Aggiorna il docente responsabile della prenotazione.
     *
     * @param docente nuovo docente
     * @throws IllegalArgumentException se il docente è nullo
     */
    public void setDocente(Docente docente) {
        if (docente == null) {
            throw new IllegalArgumentException("Il docente responsabile non può essere nullo.");
        }
        this.docente = docente;
    }

    /**
     * @brief Restituisce la tipologia di attività.
     *
     * @return tipo di attività
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Aggiorna la tipologia di attività.
     *
     * @param tipoAttivita nuovo tipo di attività
     * @throws IllegalArgumentException se il tipo di attività è nullo
     */
    public void setTipoAttivita(TipoAttivita tipoAttivita) {
        if (tipoAttivita == null) {
            throw new IllegalArgumentException("Il tipo di attività non può essere nullo.");
        }
        this.tipoAttivita = tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     *
     * @return denominazione dell'attività
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Aggiorna la denominazione dell'attività.
     *
     * @param denominazione nuova denominazione
     * @throws IllegalArgumentException se la denominazione è nulla o vuota
     */
    public void setDenominazione(String denominazione) {
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new IllegalArgumentException("La denominazione della prenotazione non può essere vuota.");
        }
        this.denominazione = denominazione.trim();
    }

    /**
     * @brief Restituisce la data della prenotazione.
     *
     * @return data della prenotazione
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Aggiorna la data della prenotazione.
     *
     * @param data nuova data
     * @throws IllegalArgumentException se la data è nulla o successiva alla fine ricorrenza
     */
    public void setData(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("La data della prenotazione non può essere nulla.");
        }
        if (this.dataFineRicorrenza != null && this.dataFineRicorrenza.isBefore(data)) {
            throw new IllegalArgumentException("La data di fine ricorrenza non può precedere la nuova data.");
        }
        this.data = data;
    }

    /**
     * @brief Restituisce l'ora di inizio della prenotazione.
     *
     * @return ora di inizio
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Aggiorna l'ora di inizio della prenotazione.
     *
     * @param oraInizio nuova ora di inizio
     * @throws IllegalArgumentException se l'ora è nulla o non precede l'ora di fine
     */
    public void setOraInizio(LocalTime oraInizio) {
        if (oraInizio == null) {
            throw new IllegalArgumentException("L'ora di inizio non può essere nulla.");
        }
        if (this.oraFine != null && !this.oraFine.isAfter(oraInizio)) {
            throw new IllegalArgumentException("L'ora di fine deve essere successiva all'ora di inizio.");
        }
        this.oraInizio = oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine della prenotazione.
     *
     * @return ora di fine
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Aggiorna l'ora di fine della prenotazione.
     *
     * @param oraFine nuova ora di fine
     * @throws IllegalArgumentException se l'ora è nulla o non segue l'ora di inizio
     */
    public void setOraFine(LocalTime oraFine) {
        if (oraFine == null) {
            throw new IllegalArgumentException("L'ora di fine non può essere nulla.");
        }
        if (this.oraInizio != null && !oraFine.isAfter(this.oraInizio)) {
            throw new IllegalArgumentException("L'ora di fine deve essere successiva all'ora di inizio.");
        }
        this.oraFine = oraFine;
    }

    /**
     * @brief Restituisce la data di fine ricorrenza.
     *
     * @return data di termine della ricorrenza, oppure null se singola
     */
    public LocalDate getDataFineRicorrenza() {
        return dataFineRicorrenza;
    }

    /**
     * @brief Aggiorna la data di fine ricorrenza.
     *
     * @param dataFineRicorrenza nuova data di fine ricorrenza
     * @throws IllegalArgumentException se precede la data della prenotazione
     */
    public void setDataFineRicorrenza(LocalDate dataFineRicorrenza) {
        if (dataFineRicorrenza != null && this.data != null && dataFineRicorrenza.isBefore(this.data)) {
            throw new IllegalArgumentException("La data di fine ricorrenza non può precedere la data della prenotazione.");
        }
        this.dataFineRicorrenza = dataFineRicorrenza;
    }

    /**
     * @brief Confronta due prenotazioni in base ad aula, data e ora di inizio.
     *
     * @param o oggetto da confrontare
     * @return true se rappresentano lo stesso slot prenotato nella stessa aula, false altrimenti
     */
    @Override
    public boolean equals(Object o) {if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Prenotazione that = (Prenotazione) o;
        return Objects.equals(aula, that.aula)
                && Objects.equals(data, that.data)
                && Objects.equals(oraInizio, that.oraInizio);
    }

    /**
     * @brief Restituisce l'hash code calcolato su aula, data e ora di inizio.
     *
     * @return valore hash coerente con equals
     */
    @Override
    public int hashCode() {
        return Objects.hash(aula, data, oraInizio);
    }

    /**
     * @brief Restituisce una descrizione testuale sintetica della prenotazione.
     *
     * @return stringa contenente data, fascia oraria, aula, attivita e docente
     */
    @Override
    public String toString() {
        String dataFormattata = data != null ? data.format(FORMATO_DATA_IT) : "";
        return dataFormattata + " [" + oraInizio + "-" + oraFine + "] "
                + aula.getCodice() + " - " + denominazione
                + " (" + tipoAttivita + ") - " + docente.getCognome();
    }
}