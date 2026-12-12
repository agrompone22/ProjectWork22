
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
 * @brief Modella una prenotazione singola o appartenente a una serie
 * ricorrente settimanale di un'aula universitaria.
 *
 * @details Una prenotazione associa un'aula e un docente responsabile
 * a una determinata attivita', data e fascia oraria.
 *
 * La presenza di una data di fine ricorrenza identifica una
 * prenotazione appartenente a una serie ricorrente.
 *
 * La classe garantisce la validita' dei propri attributi e dei
 * vincoli temporali. La verifica dei conflitti con altre prenotazioni
 * e' delegata al servizio applicativo GestorePrenotazioni.
 *
 * @invariant aula != null && docente != null && tipoAttivita != null
 * @invariant denominazione != null && !denominazione.trim().isEmpty()
 * @invariant data != null && oraInizio != null && oraFine != null
 * @invariant oraFine.isAfter(oraInizio)
 * @invariant dataFineRicorrenza == null || !dataFineRicorrenza.isBefore(data)
 *
 * @note Implementa Serializable per consentire la persistenza su file.
 *
 * @author Gruppo 22
 */
public class Prenotazione implements Serializable {

    /** @brief Identificativo della versione utilizzato per la serializzazione. */
    private static final long serialVersionUID = 1L;

    /** @brief Formato italiano giorno/mese/anno per la visualizzazione delle date. */
    public static final DateTimeFormatter FORMATO_DATA_IT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** @brief Aula associata alla prenotazione. */
    private Aula aula;

    /** @brief Docente responsabile dell'attivita' prenotata. */
    private Docente docente;

    /** @brief Tipologia dell'attivita' prenotata. */
    private TipoAttivita tipoAttivita;

    /** @brief Denominazione o descrizione dell'attivita'. */
    private String denominazione;

    /** @brief Data di svolgimento della prenotazione. */
    private LocalDate data;

    /** @brief Ora di inizio della prenotazione. */
    private LocalTime oraInizio;

    /** @brief Ora di fine della prenotazione. */
    private LocalTime oraFine;

    /**
     * @brief Data di termine della ricorrenza settimanale.
     *
     * @note Il valore null identifica una prenotazione singola.
     */
    private LocalDate dataFineRicorrenza;

    /**
     * @brief Costruisce una nuova prenotazione singola.
     *
     * @details Delega l'inizializzazione al costruttore completo,
     * impostando a null la data di fine ricorrenza.
     *
     * @param aula aula prenotata
     * @param docente docente responsabile
     * @param tipoAttivita tipologia dell'attivita'
     * @param denominazione nome o descrizione dell'attivita'
     * @param data data della prenotazione
     * @param oraInizio ora di inizio
     * @param oraFine ora di fine
     * @pre aula != null && docente != null && tipoAttivita != null
     * @pre denominazione != null && !denominazione.trim().isEmpty()
     * @pre data != null && oraInizio != null && oraFine != null
     * @pre oraFine.isAfter(oraInizio)
     * @post La prenotazione e' inizializzata con i dati forniti.
     * @post getDenominazione().equals(denominazione.trim())
     * @post getDataFineRicorrenza() == null
     * @post isRicorrente() == false
     * @throws IllegalArgumentException se uno dei parametri obbligatori
     * non e' valido o l'intervallo temporale non e' valido
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita,
                        String denominazione, LocalDate data,
                        LocalTime oraInizio, LocalTime oraFine) {
        this(aula, docente, tipoAttivita, denominazione, data, oraInizio, oraFine, null);
    }

    /**
     * @brief Costruisce una nuova prenotazione con eventuale
     * ricorrenza settimanale.
     *
     * @details Verifica la validita' dei parametri obbligatori,
     * dell'intervallo orario e della data di fine ricorrenza.
     * Elimina inoltre gli spazi iniziali e finali dalla denominazione.
     *
     * @param aula aula prenotata
     * @param docente docente responsabile
     * @param tipoAttivita tipologia dell'attivita'
     * @param denominazione nome o descrizione dell'attivita'
     * @param data data della prenotazione o della prima occorrenza
     * @param oraInizio ora di inizio
     * @param oraFine ora di fine
     * @param dataFineRicorrenza data di termine della ricorrenza,
     * oppure null per una prenotazione singola
     * @pre aula != null && docente != null && tipoAttivita != null
     * @pre denominazione != null && !denominazione.trim().isEmpty()
     * @pre data != null && oraInizio != null && oraFine != null
     * @pre oraFine.isAfter(oraInizio)
     * @pre dataFineRicorrenza == null || !dataFineRicorrenza.isBefore(data)
     * @post La prenotazione e' inizializzata con tutti i vincoli soddisfatti.
     * @post getDenominazione().equals(denominazione.trim())
     * @post isRicorrente() == (dataFineRicorrenza != null)
     * @throws IllegalArgumentException se uno dei parametri obbligatori
     * non e' valido o i vincoli temporali non sono rispettati
     * @note Il costruttore non verifica la presenza di conflitti
     * con altre prenotazioni registrate nel sistema.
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
     * @return true se la data di fine ricorrenza non e' nulla,
     * false se la prenotazione e' singola
     * @post Lo stato dell'oggetto rimane invariato.
     */
    public boolean isRicorrente() {
        return dataFineRicorrenza != null;
    }

    /**
     * @brief Verifica se la fascia oraria della prenotazione
     * si sovrappone a un intervallo temporale specificato.
     *
     * @details La sovrapposizione puo' verificarsi soltanto
     * se le due fasce appartengono alla stessa data.
     *
     * Due fasce adiacenti, ad esempio 08:30-10:30 e 10:30-12:30,
     * sono compatibili e non producono conflitto.
     *
     * @param altraData data da confrontare
     * @param altroInizio ora di inizio da confrontare
     * @param altraFine ora di fine da confrontare
     * @pre altraData != null && altroInizio != null && altraFine != null
     * @pre altraFine.isAfter(altroInizio)
     * @return true se vi e' sovrapposizione temporale, false altrimenti
     * @post Lo stato dell'oggetto rimane invariato.
     * @throws IllegalArgumentException se i parametri temporali
     * sono nulli o l'intervallo non e' valido
     * @note Il metodo verifica esclusivamente la sovrapposizione temporale,
     * indipendentemente dall'aula e dal docente.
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
     * @brief Verifica se questa prenotazione appartiene
     * alla stessa serie ricorrente di un'altra.
     *
     * @details Due prenotazioni sono considerate appartenenti
     * alla stessa serie se entrambe sono ricorrenti e coincidono
     * per aula, docente, tipologia, denominazione, fascia oraria,
     * data di fine ricorrenza e giorno della settimana.
     *
     * @param altra prenotazione da confrontare, eventualmente nulla
     * @return true se le prenotazioni soddisfano i criteri di appartenenza
     * alla stessa serie, false altrimenti
     * @post Lo stato delle prenotazioni rimane invariato.
     * @note Se il parametro e' nullo o almeno una delle prenotazioni
     * non e' ricorrente, viene restituito false.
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
     * @return riferimento all'aula associata alla prenotazione
     * @post Lo stato dell'oggetto rimane invariato.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Aggiorna l'aula associata alla prenotazione.
     *
     * @param aula nuova aula
     * @pre aula != null
     * @post getAula() == aula
     * @throws IllegalArgumentException se l'aula e' nulla
     * @note La disponibilita' dell'aula non viene verificata dal setter.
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
     * @return riferimento al docente responsabile
     * @post Lo stato dell'oggetto rimane invariato.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Aggiorna il docente responsabile della prenotazione.
     *
     * @param docente nuovo docente
     * @pre docente != null
     * @post getDocente() == docente
     * @throws IllegalArgumentException se il docente e' nullo
     * @note La disponibilita' del docente non viene verificata dal setter.
     */
    public void setDocente(Docente docente) {
        if (docente == null) {
            throw new IllegalArgumentException("Il docente responsabile non può essere nullo.");
        }
        this.docente = docente;
    }

    /**
     * @brief Restituisce la tipologia dell'attivita' prenotata.
     *
     * @return tipo di attivita'
     * @post Lo stato dell'oggetto rimane invariato.
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Aggiorna la tipologia dell'attivita' prenotata.
     *
     * @param tipoAttivita nuovo tipo di attivita'
     * @pre tipoAttivita != null
     * @post getTipoAttivita() == tipoAttivita
     * @throws IllegalArgumentException se il tipo di attivita' e' nullo
     */
    public void setTipoAttivita(TipoAttivita tipoAttivita) {
        if (tipoAttivita == null) {
            throw new IllegalArgumentException("Il tipo di attività non può essere nullo.");
        }
        this.tipoAttivita = tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attivita'.
     *
     * @return denominazione dell'attivita'
     * @post Lo stato dell'oggetto rimane invariato.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Aggiorna la denominazione dell'attivita'.
     *
     * @details Rimuove gli eventuali spazi iniziali e finali
     * prima di assegnare il nuovo valore.
     *
     * @param denominazione nuova denominazione
     * @pre denominazione != null
     * @pre !denominazione.trim().isEmpty()
     * @post getDenominazione().equals(denominazione.trim())
     * @throws IllegalArgumentException se la denominazione
     * e' nulla o vuota dopo la rimozione degli spazi esterni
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
     * @post Lo stato dell'oggetto rimane invariato.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Aggiorna la data della prenotazione.
     *
     * @details Verifica che la nuova data non sia successiva
     * all'eventuale data di fine ricorrenza.
     *
     * @param data nuova data della prenotazione
     * @pre data != null
     * @pre getDataFineRicorrenza() == null ||
     * !getDataFineRicorrenza().isBefore(data)
     * @post getData().equals(data)
     * @post I vincoli relativi alla ricorrenza rimangono soddisfatti.
     * @throws IllegalArgumentException se la data e' nulla
     * o successiva alla data di fine ricorrenza
     * @note Il setter non verifica se la nuova data appartenga al passato
     * ne' se produca conflitti con altre prenotazioni.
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
     * @post Lo stato dell'oggetto rimane invariato.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Aggiorna l'ora di inizio della prenotazione.
     *
     * @details La nuova ora di inizio deve precedere
     * strettamente l'ora di fine gia' impostata.
     *
     * @param oraInizio nuova ora di inizio
     * @pre oraInizio != null
     * @pre getOraFine().isAfter(oraInizio)
     * @post getOraInizio().equals(oraInizio)
     * @post getOraFine().isAfter(getOraInizio())
     * @throws IllegalArgumentException se l'ora e' nulla
     * o non precede strettamente l'ora di fine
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
     * @post Lo stato dell'oggetto rimane invariato.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Aggiorna l'ora di fine della prenotazione.
     *
     * @details La nuova ora di fine deve essere strettamente
     * successiva all'ora di inizio gia' impostata.
     *
     * @param oraFine nuova ora di fine
     * @pre oraFine != null
     * @pre oraFine.isAfter(getOraInizio())
     * @post getOraFine().equals(oraFine)
     * @post getOraFine().isAfter(getOraInizio())
     * @throws IllegalArgumentException se l'ora e' nulla
     * o non segue strettamente l'ora di inizio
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
     * @return data di termine della ricorrenza,
     * oppure null se la prenotazione e' singola
     * @post Lo stato dell'oggetto rimane invariato.
     */
    public LocalDate getDataFineRicorrenza() {
        return dataFineRicorrenza;
    }

    /**
     * @brief Aggiorna la data di fine ricorrenza.
     *
     * @details Una data non nulla identifica la prenotazione
     * come ricorrente. Impostando il valore a null,
     * la prenotazione viene considerata singola.
     *
     * @param dataFineRicorrenza nuova data di fine ricorrenza,
     * oppure null per una prenotazione singola
     * @pre dataFineRicorrenza == null ||
     * !dataFineRicorrenza.isBefore(getData())
     * @post Objects.equals(getDataFineRicorrenza(), dataFineRicorrenza)
     * @post isRicorrente() == (dataFineRicorrenza != null)
     * @throws IllegalArgumentException se la data di fine ricorrenza
     * precede la data della prenotazione
     * @note Il metodo modifica soltanto lo stato dell'oggetto corrente.
     * Non genera e non elimina automaticamente altre occorrenze.
     */
    public void setDataFineRicorrenza(LocalDate dataFineRicorrenza) {
        if (dataFineRicorrenza != null && this.data != null && dataFineRicorrenza.isBefore(this.data)) {
            throw new IllegalArgumentException("La data di fine ricorrenza non può precedere la data della prenotazione.");
        }
        this.dataFineRicorrenza = dataFineRicorrenza;
    }

    /**
     * @brief Confronta due prenotazioni in base ad aula,
     * data e ora di inizio.
     *
     * @details Due prenotazioni della stessa classe sono considerate
     * equivalenti quando coincidono l'aula, la data e l'ora di inizio.
     *
     * @param o oggetto da confrontare, eventualmente nullo
     * @return true se rappresentano lo stesso slot prenotato
     * nella stessa aula, false altrimenti
     * @post Lo stato degli oggetti rimane invariato.
     * @note Gli altri attributi non partecipano al confronto.
     * @note Il criterio di uguaglianza e' coerente con hashCode().
     * @see hashCode()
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
     * @brief Restituisce l'hash code della prenotazione.
     *
     * @details Il valore viene calcolato utilizzando gli stessi
     * attributi considerati dal metodo equals: aula, data e ora di inizio.
     *
     * @return valore hash coerente con equals()
     * @post Lo stato dell'oggetto rimane invariato.
     * @note Il valore puo' variare in seguito alla modifica
     * degli attributi utilizzati nel calcolo.
     * @see equals(Object)
     */
    @Override
    public int hashCode() {
        return Objects.hash(aula, data, oraInizio);
    }

    /**
     * @brief Restituisce una descrizione testuale sintetica
     * della prenotazione.
     *
     * @details La rappresentazione comprende la data in formato italiano,
     * la fascia oraria, il codice dell'aula, la denominazione,
     * il tipo di attivita' e il cognome del docente responsabile.
     *
     * @return stringa rappresentativa della prenotazione
     * @post Lo stato dell'oggetto rimane invariato.
     */
    @Override
    public String toString() {
        String dataFormattata = data != null ? data.format(FORMATO_DATA_IT) : "";
        return dataFormattata + " [" + oraInizio + "-" + oraFine + "] "
                + aula.getCodice() + " - " + denominazione
                + " (" + tipoAttivita + ") - " + docente.getCognome();
    }
}
