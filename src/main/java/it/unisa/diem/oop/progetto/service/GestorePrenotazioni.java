
/**
 * @file GestorePrenotazioni.java
 * @brief Gestore centrale della logica applicativa per le prenotazioni delle aule.
 */
package it.unisa.diem.oop.progetto.service;

import it.unisa.diem.oop.progetto.model.Aula;
import it.unisa.diem.oop.progetto.model.Docente;
import it.unisa.diem.oop.progetto.model.Prenotazione;
import it.unisa.diem.oop.progetto.persistenza.ArchivioFile;
import it.unisa.diem.oop.progetto.persistenza.DatiArchivio;
import it.unisa.diem.oop.progetto.persistenza.InterfacciaArchivio;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @class GestorePrenotazioni
 * @brief Gestore centrale della logica applicativa per le prenotazioni delle aule.
 *
 * @details Coordina le collezioni di aule, docenti e prenotazioni, applicando
 * i vincoli di integrita', unicita' e non sovrapposizione temporale durante
 * le operazioni di gestione.
 *
 * Si occupa inoltre della ricerca, dell'ordinamento e del filtraggio dei dati,
 * della gestione delle prenotazioni ricorrenti e della comunicazione con
 * lo strato di persistenza.
 *
 * @invariant aule != null && docenti != null && prenotazioni != null && archivio != null
 *
 * @author Gruppo 22
 */
public class GestorePrenotazioni {

    /** @brief Mappa delle aule indicizzate per codice identificativo in minuscolo. */
    private final Map<String, Aula> aule;

    /** @brief Mappa dei docenti indicizzati per e-mail istituzionale in minuscolo. */
    private final Map<String, Docente> docenti;

    /** @brief Collezione delle prenotazioni registrate nel sistema. */
    private final List<Prenotazione> prenotazioni;

    /** @brief Interfaccia utilizzata per le operazioni di persistenza. */
    private final InterfacciaArchivio archivio;

    /** @brief Indica la presenza di modifiche non ancora salvate. */
    private boolean modificato;

    /**
     * @brief Costruisce un nuovo gestore delle prenotazioni con collezioni vuote.
     *
     * @param archivio implementazione dello strato di persistenza
     * @pre archivio != null
     * @post Le collezioni sono vuote e isModificato() == false.
     * @throws IllegalArgumentException se l'interfaccia di persistenza e' nulla
     */
    public GestorePrenotazioni(InterfacciaArchivio archivio) {
        if (archivio == null) {
            throw new IllegalArgumentException("L'interfaccia di persistenza non può essere nulla.");
        }
        this.archivio = archivio;
        this.aule = new HashMap<>();
        this.docenti = new HashMap<>();
        this.prenotazioni = new ArrayList<>();
        this.modificato = false;
    }

    /**
     * @brief Indica se sono presenti modifiche non ancora salvate su file.
     *
     * @return true se ci sono modifiche non salvate, false altrimenti
     * @post Lo stato del gestore rimane invariato.
     */
    public boolean isModificato() {
        return modificato;
    }

    /**
     * @brief Salva lo stato corrente dell'archivio sul supporto persistente predefinito.
     *
     * @details Racchiude le collezioni correnti in un oggetto DatiArchivio
     * e delega il salvataggio allo strato di persistenza.
     *
     * @post In caso di successo, i dati sono salvati e isModificato() == false.
     * @throws IOException in caso di errore durante la scrittura su file
     */
    public void salvaArchivio() throws IOException {
        DatiArchivio dati = new DatiArchivio(
                new ArrayList<>(aule.values()),
                new ArrayList<>(docenti.values()),
                new ArrayList<>(prenotazioni)
        );
        archivio.salva(dati);
        this.modificato = false;
    }

    /**
     * @brief Carica lo stato dell'archivio dal supporto persistente predefinito nelle collezioni in memoria.
     *
     * @details Sostituisce i dati della sessione corrente con quelli
     * restituiti dallo strato di persistenza.
     *
     * @post In caso di successo, le collezioni contengono i dati caricati.
     * @post isModificato() == false.
     * @throws IOException in caso di errore durante la lettura da file
     * @throws ClassNotFoundException se una classe necessaria alla deserializzazione non viene trovata
     */
    public void caricaArchivio() throws IOException, ClassNotFoundException {
        DatiArchivio dati = archivio.carica();
        sostituisciArchivio(dati, false);
    }

    /**
     * @brief Carica lo stato dell'archivio da un file esterno nelle collezioni in memoria.
     *
     * @details Delega la lettura allo strato di persistenza e riallinea,
     * quando disponibili, i riferimenti canonici di aule e docenti
     * sulle prenotazioni caricate, contrassegnando l'archivio come modificato.
     *
     * @param file file esistente da cui leggere l'archivio
     * @pre Il file deve rappresentare un archivio leggibile e compatibile.
     * @post In caso di successo, i dati precedenti sono sostituiti.
     * @post isModificato() == true.
     * @throws IOException in caso di errore durante la lettura da file
     * @throws ClassNotFoundException se una classe necessaria alla deserializzazione non viene trovata
     */
    public void caricaArchivioDaFile(File file) throws IOException, ClassNotFoundException {
        caricaArchivioDaFile(file, true);
    }

    /**
     * @brief Carica lo stato dell'archivio da un file specificando se contrassegnarlo come modificato.
     *
     * @param file file esistente da cui leggere l'archivio
     * @param segnaModificato valore da assegnare al flag delle modifiche
     * @pre Il file deve rappresentare un archivio leggibile e compatibile.
     * @post In caso di successo, i dati precedenti sono sostituiti.
     * @post isModificato() == segnaModificato.
     * @throws IOException in caso di errore durante la lettura da file
     * @throws ClassNotFoundException se una classe necessaria alla deserializzazione non viene trovata
     */
    public void caricaArchivioDaFile(File file, boolean segnaModificato) throws IOException, ClassNotFoundException {
        DatiArchivio dati = ArchivioFile.leggiDaFileEsistente(file);
        sostituisciArchivio(dati, segnaModificato);
    }

    /**
     * @brief Sostituisce l'archivio della sessione corrente con i dati forniti.
     *
     * @details Ricollega le prenotazioni alle istanze canoniche di Aula
     * e Docente presenti nelle mappe, quando viene trovato un identificativo
     * corrispondente, affinche' successive modifiche si riflettano sui riferimenti.
     *
     * Gli elementi nulli delle collezioni vengono ignorati.
     *
     * @param dati contenitore dei dati caricati
     * @param segnaModificato valore da assegnare al flag delle modifiche
     * @pre dati != null
     * @post Le collezioni precedenti sono sostituite con i dati forniti.
     * @post isModificato() == segnaModificato.
     * @throws IllegalArgumentException se dati e' nullo
     * @note Il metodo non esegue una nuova verifica completa dei conflitti
     * temporali delle prenotazioni importate.
     */
    public void sostituisciArchivio(DatiArchivio dati, boolean segnaModificato) {
        if (dati == null) {
            throw new IllegalArgumentException("I dati dell'archivio non possono essere nulli.");
        }
        this.aule.clear();
        this.docenti.clear();
        this.prenotazioni.clear();

        if (dati.getAule() != null) {
            for (Aula a : dati.getAule()) {
                if (a != null && a.getCodice() != null) {
                    this.aule.put(a.getCodice().trim().toLowerCase(), a);
                }
            }
        }
        if (dati.getDocenti() != null) {
            for (Docente d : dati.getDocenti()) {
                if (d != null && d.getEmail() != null) {
                    this.docenti.put(d.getEmail().trim().toLowerCase(), d);
                }
            }
        }
        if (dati.getPrenotazioni() != null) {
            for (Prenotazione p : dati.getPrenotazioni()) {
                if (p != null) {
                    if (p.getAula() != null && p.getAula().getCodice() != null) {
                        Aula canonica = this.aule.get(p.getAula().getCodice().trim().toLowerCase());
                        if (canonica != null) {
                            p.setAula(canonica);
                        }
                    }
                    if (p.getDocente() != null && p.getDocente().getEmail() != null) {
                        Docente canonico = this.docenti.get(p.getDocente().getEmail().trim().toLowerCase());
                        if (canonico != null) {
                            p.setDocente(canonico);
                        }
                    }
                    this.prenotazioni.add(p);
                }
            }
        }
        this.modificato = segnaModificato;
    }

    /**
     * @brief Registra una nuova aula nel sistema verificando l'univocita' del codice.
     *
     * @param aula l'aula da aggiungere
     * @pre aula != null && !aule.containsKey(aula.getCodice().toLowerCase())
     * @post L'aula e' registrata in archivio e isModificato() == true.
     * @throws IllegalArgumentException se l'aula e' nulla o il codice e' gia' in uso
     */
    public void aggiungiAula(Aula aula) {
        if (aula == null) {
            throw new IllegalArgumentException("L'aula da aggiungere non può essere nulla.");
        }
        String chiave = aula.getCodice().toLowerCase();
        if (aule.containsKey(chiave)) {
            throw new IllegalArgumentException("Esiste già un'aula con codice: " + aula.getCodice());
        }
        aule.put(chiave, aula);
        modificato = true;
    }

    /**
     * @brief Aggiorna i dati di un'aula esistente mantenendo invariato il codice identificativo.
     *
     * @param codice codice univoco dell'aula da modificare
     * @param nome nuovo nome dell'aula
     * @param edificio nuovo edificio
     * @param piano nuovo piano
     * @param capienza nuova capienza massima
     * @pre L'aula identificata dal codice deve esistere.
     * @pre I nuovi dati devono rispettare le invarianti della classe Aula.
     * @post I dati dell'aula sono aggiornati.
     * @post Le prenotazioni associate mantengono il riferimento all'aula.
     * @post isModificato() == true.
     * @throws IllegalArgumentException se l'aula non esiste o i dati non sono validi
     */
    public void modificaAula(String codice, String nome, String edificio, int piano, int capienza) {
        modificaAula(codice, codice, nome, edificio, piano, capienza);
    }

    /**
     * @brief Aggiorna i dati, incluso eventualmente il codice, di un'aula esistente.
     *
     * @details Tutte le prenotazioni gia' associate all'aula continuano
     * a riferirsi alla stessa istanza e riportano automaticamente il codice
     * aggiornato (RF1.2).
     *
     * @param codiceOriginale codice attuale dell'aula selezionata
     * @param nuovoCodice nuovo codice identificativo, o uguale al precedente
     * @param nome nuovo nome dell'aula
     * @param edificio nuovo edificio
     * @param piano nuovo piano
     * @param capienza nuova capienza massima
     * @pre L'aula identificata da codiceOriginale deve esistere.
     * @pre I nuovi dati devono rispettare le invarianti della classe Aula.
     * @pre Il nuovo codice non deve appartenere a un'altra aula.
     * @post I dati dell'aula sono aggiornati.
     * @post Le prenotazioni associate mantengono il riferimento all'aula.
     * @post La mappa delle aule utilizza il codice aggiornato.
     * @post isModificato() == true.
     * @throws IllegalArgumentException se l'aula non esiste, i dati non sono validi o il nuovo codice e' duplicato
     */
    public void modificaAula(String codiceOriginale, String nuovoCodice, String nome,
                             String edificio, int piano, int capienza) {
        if (codiceOriginale == null || codiceOriginale.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice dell'aula da modificare non può essere vuoto.");
        }
        String vecchiaChiave = codiceOriginale.trim().toLowerCase();
        Aula esistente = aule.get(vecchiaChiave);
        if (esistente == null) {
            throw new IllegalArgumentException("Nessuna aula trovata con codice: " + codiceOriginale);
        }

        Aula validata = new Aula(nuovoCodice, nome, edificio, piano, capienza);
        String nuovaChiave = validata.getCodice().toLowerCase();
        if (!nuovaChiave.equals(vecchiaChiave) && aule.containsKey(nuovaChiave)) {
            throw new IllegalArgumentException("Esiste già un'altra aula con codice: " + validata.getCodice());
        }

        esistente.setCodice(validata.getCodice());
        esistente.setNome(validata.getNome());
        esistente.setEdificio(validata.getEdificio());
        esistente.setPiano(validata.getPiano());
        esistente.setCapienza(validata.getCapienza());

        if (!nuovaChiave.equals(vecchiaChiave)) {
            aule.remove(vecchiaChiave);
            aule.put(nuovaChiave, esistente);
        }
        modificato = true;
    }

    /**
     * @brief Rimuove un'aula dal sistema dato il suo codice identificativo, se priva di prenotazioni.
     *
     * @param codice codice univoco dell'aula da rimuovere
     * @pre codice != null && !codice.trim().isEmpty()
     * @pre L'aula deve esistere e non avere prenotazioni associate.
     * @post L'aula e' rimossa dall'archivio e isModificato() == true.
     * @throws IllegalArgumentException se il codice e' vuoto o l'aula non esiste
     * @throws IllegalStateException se esistono prenotazioni associate all'aula
     */
    public void rimuoviAula(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice dell'aula non può essere vuoto.");
        }
        String chiave = codice.trim().toLowerCase();
        Aula daRimuovere = aule.get(chiave);
        if (daRimuovere == null) {
            throw new IllegalArgumentException("Nessuna aula trovata con codice: " + codice);
        }
        for (Prenotazione p : prenotazioni) {
            if (p.getAula() == daRimuovere || p.getAula().equals(daRimuovere)) {
                throw new IllegalStateException("Impossibile eliminare l'aula " + daRimuovere.getCodice()
                        + ": esistono prenotazioni associate.");
            }
        }
        aule.remove(chiave);
        modificato = true;
    }

    /**
     * @brief Restituisce l'elenco completo delle aule registrate ordinate per codice.
     *
     * @return nuova lista delle aule presenti nel sistema, ordinata per codice
     * @post Le collezioni interne rimangono invariate.
     * @note L'ordinamento non distingue tra maiuscole e minuscole.
     * @note Gli elementi della lista sono riferimenti alle istanze registrate.
     */
    public List<Aula> getElencoAule() {
        return getElencoAuleOrdinate(Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER));
    }

    /**
     * @brief Restituisce l'elenco delle aule ordinato secondo il comparatore specificato.
     *
     * @param comparatore criterio di ordinamento, se nullo usa l'ordine per codice
     * @return nuova lista ordinata delle aule
     * @post La struttura delle collezioni interne rimane invariata.
     * @note La lista restituita non costituisce una copia profonda delle aule.
     */
    public List<Aula> getElencoAuleOrdinate(Comparator<Aula> comparatore) {
        List<Aula> risultato = new ArrayList<>(aule.values());
        Comparator<Aula> criterio = (comparatore != null)
                ? comparatore
                : Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER);
        risultato.sort(criterio);
        return risultato;
    }

    /**
     * @brief Cerca le aule per nome, codice e capienza minima.
     *
     * @param nome filtro sul nome dell'aula, null o vuoto se non applicato
     * @param codice filtro sul codice dell'aula, null o vuoto se non applicato
     * @param capienzaMin capienza minima richiesta, 0 se non applicata
     * @pre capienzaMin >= 0
     * @return lista delle aule corrispondenti ai criteri
     * @post Le collezioni interne rimangono invariate.
     * @throws IllegalArgumentException se capienzaMin e' negativa
     */
    public List<Aula> cercaAule(String nome, String codice, int capienzaMin) {
        return cercaAule(nome, codice, null, capienzaMin);
    }

    /**
     * @brief Cerca le aule che soddisfano i criteri di filtro specificati (RF1.6, UC05).
     *
     * @details I filtri testuali utilizzano corrispondenze parziali senza
     * distinzione tra maiuscole e minuscole. I criteri attivi vengono
     * combinati mediante una congiunzione logica.
     *
     * @param nome filtro sul nome dell'aula, null o vuoto se non applicato
     * @param codice filtro sul codice dell'aula, null o vuoto se non applicato
     * @param edificio filtro sull'edificio dell'aula, null o vuoto se non applicato
     * @param capienzaMin capienza minima richiesta, 0 se non applicata
     * @pre capienzaMin >= 0
     * @return lista delle aule corrispondenti ai criteri, ordinata per codice
     * @post Le collezioni interne rimangono invariate.
     * @throws IllegalArgumentException se capienzaMin e' negativa
     */
    public List<Aula> cercaAule(String nome, String codice, String edificio, int capienzaMin) {
        if (capienzaMin < 0) {
            throw new IllegalArgumentException("La capienza minima richiesta non può essere negativa.");
        }
        String filtroNome = (nome == null) ? "" : nome.trim().toLowerCase();
        String filtroCodice = (codice == null) ? "" : codice.trim().toLowerCase();
        String filtroEdificio = (edificio == null) ? "" : edificio.trim().toLowerCase();

        List<Aula> risultato = new ArrayList<>();
        for (Aula a : getElencoAule()) {
            boolean matchNome = filtroNome.isEmpty()
                    || (a.getNome() != null && a.getNome().toLowerCase().contains(filtroNome));
            boolean matchCodice = filtroCodice.isEmpty()
                    || a.getCodice().toLowerCase().contains(filtroCodice);
            boolean matchEdificio = filtroEdificio.isEmpty()
                    || (a.getEdificio() != null && a.getEdificio().toLowerCase().contains(filtroEdificio));
            boolean matchCapienza = capienzaMin == 0 || a.getCapienza() >= capienzaMin;
            if (matchNome && matchCodice && matchEdificio && matchCapienza) {
                risultato.add(a);
            }
        }
        return risultato;
    }

    /**
     * @brief Registra un nuovo docente nel sistema verificando l'univocita' dell'e-mail istituzionale.
     *
     * @param docente il docente da aggiungere
     * @pre docente != null && !docenti.containsKey(docente.getEmail().toLowerCase())
     * @post Il docente e' registrato in archivio e isModificato() == true.
     * @throws IllegalArgumentException se il docente e' nullo o l'e-mail e' gia' registrata
     */
    public void aggiungiDocente(Docente docente) {
        if (docente == null) {
            throw new IllegalArgumentException("Il docente da aggiungere non può essere nullo.");
        }
        String chiave = docente.getEmail().toLowerCase();
        if (docenti.containsKey(chiave)) {
            throw new IllegalArgumentException("Esiste già un docente con e-mail: " + docente.getEmail());
        }
        docenti.put(chiave, docente);
        modificato = true;
    }

    /**
     * @brief Aggiorna nome e cognome di un docente esistente mantenendo invariata l'e-mail identificativa.
     *
     * @param email e-mail istituzionale univoca del docente da modificare
     * @param nome nuovo nome del docente
     * @param cognome nuovo cognome del docente
     * @pre Il docente identificato dall'e-mail deve esistere.
     * @pre I nuovi dati devono rispettare le invarianti della classe Docente.
     * @post I dati anagrafici del docente sono aggiornati.
     * @post Le prenotazioni associate mantengono il riferimento al docente.
     * @post isModificato() == true.
     * @throws IllegalArgumentException se il docente non esiste o i dati non sono validi
     */
    public void modificaDocente(String email, String nome, String cognome) {
        modificaDocente(email, email, nome, cognome);
    }

    /**
     * @brief Aggiorna i dati anagrafici e/o l'e-mail istituzionale di un docente esistente.
     *
     * @details Tutte le prenotazioni gia' associate al docente continuano
     * a riferirsi alla stessa istanza e riportano automaticamente
     * l'e-mail aggiornata (RF2.2).
     *
     * @param emailOriginale e-mail attuale del docente selezionato
     * @param nuovaEmail nuova e-mail istituzionale con dominio unisa.it
     * @param nome nuovo nome del docente
     * @param cognome nuovo cognome del docente
     * @pre Il docente identificato da emailOriginale deve esistere.
     * @pre I nuovi dati devono rispettare le invarianti della classe Docente.
     * @pre La nuova e-mail non deve appartenere a un altro docente.
     * @post I dati anagrafici e l'e-mail del docente sono aggiornati.
     * @post Le prenotazioni associate mantengono il riferimento al docente.
     * @post La mappa dei docenti utilizza l'e-mail aggiornata.
     * @post isModificato() == true.
     * @throws IllegalArgumentException se il docente non esiste, i dati non sono validi o la nuova e-mail e' duplicata
     */
    public void modificaDocente(String emailOriginale, String nuovaEmail, String nome, String cognome) {
        if (emailOriginale == null || emailOriginale.trim().isEmpty()) {
            throw new IllegalArgumentException("L'e-mail del docente da modificare non può essere vuota.");
        }
        String vecchiaChiave = emailOriginale.trim().toLowerCase();
        Docente esistente = docenti.get(vecchiaChiave);
        if (esistente == null) {
            throw new IllegalArgumentException("Nessun docente trovato con e-mail: " + emailOriginale);
        }

        Docente validato = new Docente(nuovaEmail, nome, cognome);
        String nuovaChiave = validato.getEmail().toLowerCase();
        if (!nuovaChiave.equals(vecchiaChiave) && docenti.containsKey(nuovaChiave)) {
            throw new IllegalArgumentException("Esiste già un altro docente con e-mail: " + validato.getEmail());
        }

        esistente.setEmail(validato.getEmail());
        esistente.setNome(validato.getNome());
        esistente.setCognome(validato.getCognome());

        if (!nuovaChiave.equals(vecchiaChiave)) {
            docenti.remove(vecchiaChiave);
            docenti.put(nuovaChiave, esistente);
        }
        modificato = true;
    }

    /**
     * @brief Conta quante prenotazioni sono attualmente associate a un dato docente.
     *
     * @param docente docente da verificare, eventualmente nullo
     * @return numero di prenotazioni associate, oppure 0 se il docente e' nullo
     * @post Le collezioni interne rimangono invariate.
     * @note Ogni occorrenza di una serie ricorrente viene conteggiata singolarmente.
     */
    public int contaPrenotazioniDocente(Docente docente) {
        if (docente == null) {
            return 0;
        }
        int conteggio = 0;
        for (Prenotazione p : prenotazioni) {
            if (p.getDocente() == docente || p.getDocente().equals(docente)) {
                conteggio++;
            }
        }
        return conteggio;
    }

    /**
     * @brief Rimuove un docente dal sistema eliminando a cascata tutte le sue prenotazioni (RF2.3, RF2.4).
     *
     * @param email e-mail univoca del docente da rimuovere
     * @pre email != null && !email.trim().isEmpty()
     * @pre Il docente identificato dall'e-mail deve esistere.
     * @post Il docente e tutte le sue prenotazioni sono rimossi dall'archivio.
     * @post isModificato() == true.
     * @throws IllegalArgumentException se l'e-mail e' vuota o il docente non esiste
     */
    public void rimuoviDocente(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'e-mail del docente non può essere vuota.");
        }
        String chiave = email.trim().toLowerCase();
        Docente daRimuovere = docenti.get(chiave);
        if (daRimuovere == null) {
            throw new IllegalArgumentException("Nessun docente trovato con e-mail: " + email);
        }
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione p = it.next();
            if (p.getDocente() == daRimuovere || p.getDocente().equals(daRimuovere)) {
                it.remove();
            }
        }
        docenti.remove(chiave);
        modificato = true;
    }

    /**
     * @brief Restituisce l'elenco completo dei docenti registrati ordinato per cognome e nome.
     *
     * @return nuova lista dei docenti presenti nel sistema
     * @post Le collezioni interne rimangono invariate.
     * @note L'ordinamento non distingue tra maiuscole e minuscole.
     * @note Gli elementi della lista sono riferimenti alle istanze registrate.
     */
    public List<Docente> getElencoDocenti() {
        return getElencoDocentiOrdinati(
                Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER)
        );
    }

    /**
     * @brief Restituisce l'elenco dei docenti ordinato secondo il comparatore specificato.
     *
     * @param comparatore criterio di ordinamento, se nullo usa cognome e nome
     * @return nuova lista ordinata dei docenti
     * @post La struttura delle collezioni interne rimane invariata.
     * @note La lista restituita non costituisce una copia profonda dei docenti.
     */
    public List<Docente> getElencoDocentiOrdinati(Comparator<Docente> comparatore) {
        List<Docente> risultato = new ArrayList<>(docenti.values());
        Comparator<Docente> criterio = (comparatore != null)
                ? comparatore
                : Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER);
        risultato.sort(criterio);
        return risultato;
    }

    /**
     * @brief Cerca i docenti che soddisfano i filtri per cognome e/o e-mail istituzionale.
     *
     * @param cognome filtro sul cognome del docente, null o vuoto se non applicato
     * @param email filtro sull'e-mail del docente, null o vuoto se non applicato
     * @return lista dei docenti corrispondenti ai criteri
     * @post Le collezioni interne rimangono invariate.
     */
    public List<Docente> cercaDocenti(String cognome, String email) {
        return cercaDocenti(null, cognome, email);
    }

    /**
     * @brief Cerca i docenti che soddisfano i filtri per nome, cognome e/o e-mail istituzionale (RF2.6, UC10).
     *
     * @details La ricerca utilizza corrispondenze testuali parziali senza
     * distinzione tra maiuscole e minuscole.
     * Tutti i criteri attivi devono essere contemporaneamente soddisfatti.
     *
     * @param nome filtro sul nome del docente, null o vuoto se non applicato
     * @param cognome filtro sul cognome del docente, null o vuoto se non applicato
     * @param email filtro sull'e-mail del docente, null o vuoto se non applicato
     * @return lista dei docenti corrispondenti ai criteri, ordinata per cognome e nome
     * @post Le collezioni interne rimangono invariate.
     */
    public List<Docente> cercaDocenti(String nome, String cognome, String email) {
        String filtroNome = (nome == null) ? "" : nome.trim().toLowerCase();
        String filtroCognome = (cognome == null) ? "" : cognome.trim().toLowerCase();
        String filtroEmail = (email == null) ? "" : email.trim().toLowerCase();

        List<Docente> risultato = new ArrayList<>();
        for (Docente d : getElencoDocenti()) {
            boolean matchNome = filtroNome.isEmpty() || d.getNome().toLowerCase().contains(filtroNome);
            boolean matchCognome = filtroCognome.isEmpty() || d.getCognome().toLowerCase().contains(filtroCognome);
            boolean matchEmail = filtroEmail.isEmpty() || d.getEmail().toLowerCase().contains(filtroEmail);
            if (matchNome && matchCognome && matchEmail) {
                risultato.add(d);
            }
        }
        return risultato;
    }

    /**
     * @brief Individua tutte le aule libere in una specifica data e fascia oraria (RF3.0).
     *
     * @details Verifica per ogni aula l'assenza di prenotazioni
     * sovrapposte all'intervallo temporale richiesto.
     *
     * @param data data richiesta
     * @param inizio ora di inizio della fascia richiesta
     * @param fine ora di fine della fascia richiesta
     * @pre data != null && inizio != null && fine != null
     * @pre fine.isAfter(inizio)
     * @return lista delle aule disponibili nell'intervallo indicato
     * @post Le collezioni interne rimangono invariate.
     * @throws IllegalArgumentException se i parametri sono nulli o l'intervallo orario non e' valido
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine) {
        if (data == null || inizio == null || fine == null) {
            throw new IllegalArgumentException("Data, ora di inizio e ora di fine sono obbligatorie.");
        }
        if (!fine.isAfter(inizio)) {
            throw new IllegalArgumentException("L'ora di fine deve essere strettamente successiva all'ora di inizio.");
        }

        List<Aula> disponibili = new ArrayList<>();
        for (Aula aula : getElencoAule()) {
            boolean occupata = false;
            for (Prenotazione p : prenotazioni) {
                if (p.getAula().equals(aula) && p.siSovrapponeA(data, inizio, fine)) {
                    occupata = true;
                    break;
                }
            }
            if (!occupata) {
                disponibili.add(aula);
            }
        }
        return disponibili;
    }

    /**
     * @brief Registra una nuova prenotazione singola o ricorrente previa validazione temporale e verifica dei conflitti.
     *
     * @details Verifica che la prima occorrenza non sia nel passato rispetto
     * alla data e all'ora correnti, troncate al minuto (RF3.5), e che non
     * vi siano sovrapposizioni per aula o docente (RF3.3, RF3.4).
     *
     * @param prenotazione la prenotazione da inserire
     * @pre prenotazione != null
     * @pre L'aula e il docente devono essere registrati nel sistema.
     * @pre La prima occorrenza non deve precedere l'istante corrente troncato al minuto.
     * @pre Assenza di conflitti temporali per aula e docente.
     * @post Tutte le occorrenze generate sono aggiunte in archivio.
     * @post isModificato() == true.
     * @throws IllegalArgumentException se la prenotazione, i riferimenti o l'istante di inizio non sono validi
     * @throws IllegalStateException in caso di conflitto di prenotazione per aula o docente
     */
    public void aggiungiPrenotazione(Prenotazione prenotazione) {
        aggiungiPrenotazione(prenotazione, LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
    }

    /**
     * @brief Registra una nuova prenotazione confrontando la prima occorrenza con l'istante di riferimento fornito.
     *
     * @details Associa la prenotazione alle istanze di Aula e Docente
     * registrate nel sistema, genera le eventuali occorrenze ricorrenti
     * e verifica l'assenza di conflitti prima dell'inserimento.
     *
     * @param prenotazione la prenotazione da inserire
     * @param istanteRiferimento data e ora di riferimento per la verifica RF3.5,
     * oppure null per omettere il controllo temporale rispetto a tale istante
     * @pre prenotazione != null
     * @pre L'aula e il docente devono essere registrati nel sistema.
     * @pre Se istanteRiferimento non e' nullo, la prima occorrenza non deve precederlo.
     * @pre Assenza di conflitti temporali per aula e docente.
     * @post Tutte le occorrenze generate sono aggiunte all'archivio.
     * @post isModificato() == true.
     * @throws IllegalArgumentException se la prenotazione, i riferimenti o la data di inizio non sono validi
     * @throws IllegalStateException in presenza di conflitti temporali
     * @note I riferimenti dell'oggetto prenotazione possono essere aggiornati
     * prima della verifica dei conflitti.
     */
    public void aggiungiPrenotazione(Prenotazione prenotazione, LocalDateTime istanteRiferimento) {
        if (prenotazione == null) {
            throw new IllegalArgumentException("La prenotazione non può essere nulla.");
        }
        Aula aulaSistema = aule.get(prenotazione.getAula().getCodice().toLowerCase());
        if (aulaSistema == null) {
            throw new IllegalArgumentException("L'aula selezionata non è registrata nel sistema.");
        }
        Docente docenteSistema = docenti.get(prenotazione.getDocente().getEmail().toLowerCase());
        if (docenteSistema == null) {
            throw new IllegalArgumentException("Il docente selezionato non è registrato nel sistema.");
        }

        if (istanteRiferimento != null) {
            LocalDateTime inizioPrimaOccorrenza = LocalDateTime.of(
                    prenotazione.getData(),
                    prenotazione.getOraInizio()
            );
            if (inizioPrimaOccorrenza.isBefore(istanteRiferimento)) {
                throw new IllegalArgumentException(
                        "La data e l'ora di inizio della prenotazione devono essere uguali o successive alla data e all'ora correnti."
                );
            }
        }

        prenotazione.setAula(aulaSistema);
        prenotazione.setDocente(docenteSistema);

        List<Prenotazione> occorrenze = generaOccorrenze(prenotazione);
        verificaAssenzaConflittiSerie(occorrenze);

        prenotazioni.addAll(occorrenze);
        modificato = true;
    }

    /**
     * @brief Genera le singole occorrenze di una prenotazione.
     *
     * @details Per una prenotazione non ricorrente restituisce
     * una lista contenente la prenotazione originale.
     * Per una prenotazione ricorrente genera un'occorrenza
     * ogni settimana fino alla data di fine ricorrenza inclusa.
     *
     * @param base prenotazione dalla quale generare le occorrenze
     * @pre base != null
     * @return lista delle occorrenze generate in ordine cronologico
     * @post L'archivio delle prenotazioni rimane invariato.
     */
    private List<Prenotazione> generaOccorrenze(Prenotazione base) {
        List<Prenotazione> lista = new ArrayList<>();
        if (!base.isRicorrente()) {
            lista.add(base);
            return lista;
        }

        LocalDate corrente = base.getData();
        LocalDate termine = base.getDataFineRicorrenza();
        while (!corrente.isAfter(termine)) {
            lista.add(new Prenotazione(
                    base.getAula(),
                    base.getDocente(),
                    base.getTipoAttivita(),
                    base.getDenominazione(),
                    corrente,
                    base.getOraInizio(),
                    base.getOraFine(),
                    termine
            ));
            corrente = corrente.plusWeeks(1);
        }
        return lista;
    }

    /**
     * @brief Verifica l'assenza di conflitti tra le occorrenze da inserire e le prenotazioni gia' registrate.
     *
     * @details Controlla le sovrapposizioni temporali relative alla stessa
     * aula o allo stesso docente.
     * In presenza di conflitti sulle aule, questi vengono segnalati
     * prioritariamente rispetto ai conflitti sui docenti.
     *
     * @param occorrenze lista delle prenotazioni da verificare
     * @pre occorrenze != null
     * @pre Gli elementi della lista devono essere prenotazioni valide.
     * @post Se il metodo termina normalmente, nessuna occorrenza
     * presenta conflitti con le prenotazioni registrate.
     * @post L'archivio delle prenotazioni rimane invariato.
     * @throws IllegalStateException se viene rilevato un conflitto relativo a un'aula o a un docente
     */
    private void verificaAssenzaConflittiSerie(List<Prenotazione> occorrenze) {
        List<LocalDate> dateConflittoAula = new ArrayList<>();
        List<LocalDate> dateConflittoDocente = new ArrayList<>();

        for (Prenotazione candidata : occorrenze) {
            for (Prenotazione esistente : prenotazioni) {
                if (esistente.siSovrapponeA(candidata.getData(), candidata.getOraInizio(), candidata.getOraFine())) {
                    if (esistente.getAula().equals(candidata.getAula())
                            && !dateConflittoAula.contains(candidata.getData())) {
                        dateConflittoAula.add(candidata.getData());
                    }
                    if (esistente.getDocente().equals(candidata.getDocente())
                            && !dateConflittoDocente.contains(candidata.getData())) {
                        dateConflittoDocente.add(candidata.getData());
                    }
                }
            }
        }

        if (!dateConflittoAula.isEmpty()) {
            Prenotazione rif = occorrenze.get(0);
            throw new IllegalStateException("Conflitto aula: l'aula " + rif.getAula().getCodice()
                    + " è già occupata nelle date: " + formattaElencoDate(dateConflittoAula) + ".");
        }
        if (!dateConflittoDocente.isEmpty()) {
            Prenotazione rif = occorrenze.get(0);
            throw new IllegalStateException("Conflitto docente: il docente " + rif.getDocente().getCognome()
                    + " è già impegnato nelle date: " + formattaElencoDate(dateConflittoDocente) + ".");
        }
    }

    /**
     * @brief Converte un elenco di date in una stringa formattata.
     *
     * @details Le date vengono rappresentate nel formato italiano
     * dd/MM/yyyy e separate da una virgola e uno spazio.
     * Gli eventuali elementi nulli vengono ignorati.
     *
     * @param date elenco delle date da formattare
     * @pre date != null
     * @return stringa contenente le date formattate, oppure una stringa vuota
     * se non sono presenti date valide
     * @post La lista ricevuta come parametro rimane invariata.
     */
    private String formattaElencoDate(List<LocalDate> date) {
        List<String> formattate = new ArrayList<>();
        for (LocalDate d : date) {
            if (d != null) {
                formattate.add(d.format(Prenotazione.FORMATO_DATA_IT));
            }
        }
        return String.join(", ", formattate);
    }

    /**
     * @brief Rimuove una singola prenotazione, autonoma o singola occorrenza di una serie, dal sistema (RF3.8).
     *
     * @param prenotazione la prenotazione da rimuovere
     * @pre prenotazione != null
     * @post La prenotazione e' rimossa dall'archivio se presente.
     * @post Se viene rimossa una prenotazione, isModificato() == true.
     * @note Se la prenotazione non e' presente, l'archivio rimane invariato.
     * @throws IllegalArgumentException se la prenotazione e' nulla
     */
    public void rimuoviPrenotazione(Prenotazione prenotazione) {
        if (prenotazione == null) {
            throw new IllegalArgumentException("La prenotazione da rimuovere non può essere nulla.");
        }
        if (prenotazioni.remove(prenotazione)) {
            modificato = true;
        }
    }

    /**
     * @brief Individua tutte le occorrenze future di una serie ricorrente a partire da una data selezionata (RF3.9, UC16).
     *
     * @details La data selezionata deve essere uguale o successiva alla
     * data odierna. Vengono selezionate solo le occorrenze con data
     * uguale o successiva a quella indicata e inizio strettamente futuro.
     *
     * @param riferimento prenotazione appartenente alla serie ricorrente
     * @param daData data selezionata a partire dalla quale individuare le occorrenze
     * @pre riferimento != null && riferimento.isRicorrente()
     * @pre daData != null && !daData.isBefore(LocalDate.now())
     * @return lista ordinata delle occorrenze future da eliminare
     * @post Le collezioni interne rimangono invariate.
     * @throws IllegalArgumentException se riferimento e' nullo o non ricorrente,
     * oppure se daData e' nulla o precede la data corrente
     */
    public List<Prenotazione> individuaOccorrenzeFutureSerie(Prenotazione riferimento, LocalDate daData) {
        return individuaOccorrenzeFutureSerie(riferimento, daData, LocalDateTime.now());
    }

    /**
     * @brief Individua le occorrenze future di una serie ricorrente rispetto all'istante di conferma fornito.
     *
     * @param riferimento prenotazione appartenente alla serie
     * @param daData data selezionata dall'operatore
     * @param istanteConferma data e ora del momento della conferma,
     * oppure null per omettere il confronto con l'istante di inizio
     * @pre riferimento != null && riferimento.isRicorrente()
     * @pre daData != null
     * @pre daData non deve precedere la data dell'istante di conferma,
     * oppure la data odierna se istanteConferma e' nullo.
     * @return lista delle occorrenze individuate, ordinate per data e ora di inizio
     * @post Le collezioni interne rimangono invariate.
     * @throws IllegalArgumentException se il riferimento non e' valido
     * oppure se la data selezionata e' nulla o precedente alla data consentita
     * @note Se istanteConferma e' nullo, non viene verificato che
     * l'ora di inizio delle occorrenze sia strettamente futura.
     */
    public List<Prenotazione> individuaOccorrenzeFutureSerie(Prenotazione riferimento, LocalDate daData,
                                                             LocalDateTime istanteConferma) {
        if (riferimento == null) {
            throw new IllegalArgumentException("La prenotazione di riferimento non può essere nulla.");
        }
        if (!riferimento.isRicorrente()) {
            throw new IllegalArgumentException("La prenotazione selezionata non appartiene a una serie ricorrente.");
        }
        if (daData == null) {
            throw new IllegalArgumentException("La data di partenza per la cancellazione non può essere nulla.");
        }
        LocalDate oggi = (istanteConferma != null) ? istanteConferma.toLocalDate() : LocalDate.now();
        if (daData.isBefore(oggi)) {
            throw new IllegalArgumentException("La data selezionata deve essere uguale o successiva alla data corrente.");
        }

        List<Prenotazione> trovate = new ArrayList<>();
        for (Prenotazione corrente : prenotazioni) {
            if (corrente.stessaSerieDi(riferimento) && !corrente.getData().isBefore(daData)) {
                boolean futura = (istanteConferma == null)
                        || LocalDateTime.of(corrente.getData(), corrente.getOraInizio()).isAfter(istanteConferma);
                if (futura) {
                    trovate.add(corrente);
                }
            }
        }
        trovate.sort(Comparator.comparing(Prenotazione::getData).thenComparing(Prenotazione::getOraInizio));
        return trovate;
    }

    /**
     * @brief Rimuove in un'unica operazione le occorrenze future di una serie ricorrente a partire da una data (RF3.9).
     *
     * @param riferimento prenotazione appartenente alla serie ricorrente
     * @param daData data selezionata, uguale o successiva alla data corrente
     * @pre riferimento != null && riferimento.isRicorrente()
     * @pre daData != null && !daData.isBefore(LocalDate.now())
     * @return numero di occorrenze effettivamente rimosse
     * @post Le occorrenze individuate sono rimosse dall'archivio.
     * @post Se viene rimossa almeno un'occorrenza, isModificato() == true.
     * @throws IllegalArgumentException se il riferimento o la data selezionata non sono validi
     */
    public int rimuoviSerieRicorrenteDaData(Prenotazione riferimento, LocalDate daData) {
        return rimuoviSerieRicorrenteDaData(riferimento, daData, LocalDateTime.now());
    }

    /**
     * @brief Rimuove le occorrenze future di una serie ricorrente rispetto all'istante di conferma specificato.
     *
     * @param riferimento prenotazione appartenente alla serie
     * @param daData data selezionata
     * @param istanteConferma istante della conferma, eventualmente nullo
     * @pre riferimento != null && riferimento.isRicorrente()
     * @pre daData != null
     * @pre daData non deve precedere la data dell'istante di conferma,
     * oppure la data odierna se istanteConferma e' nullo.
     * @return numero di occorrenze rimosse
     * @post Le occorrenze individuate sono rimosse dall'archivio.
     * @post Se viene rimossa almeno un'occorrenza, isModificato() == true.
     * @throws IllegalArgumentException se il riferimento o la data selezionata non sono validi
     * @see individuaOccorrenzeFutureSerie
     */
    public int rimuoviSerieRicorrenteDaData(Prenotazione riferimento, LocalDate daData,
                                            LocalDateTime istanteConferma) {
        List<Prenotazione> daEliminare = individuaOccorrenzeFutureSerie(riferimento, daData, istanteConferma);
        if (!daEliminare.isEmpty()) {
            prenotazioni.removeAll(daEliminare);
            modificato = true;
        }
        return daEliminare.size();
    }

    /**
     * @brief Rimuove le occorrenze future della serie ricorrente a partire dalla data della prenotazione o da oggi.
     *
     * @details Se la data della prenotazione precede la data odierna,
     * viene utilizzata la data corrente come punto di partenza.
     * Altrimenti viene utilizzata la data della prenotazione.
     *
     * @param prenotazione una prenotazione appartenente alla serie da eliminare
     * @pre prenotazione != null && prenotazione.isRicorrente()
     * @post Le occorrenze future individuate sono rimosse dall'archivio.
     * @post Se viene rimossa almeno un'occorrenza, isModificato() == true.
     * @throws IllegalArgumentException se la prenotazione e' nulla o non appartiene a una serie ricorrente
     */
    public void rimuoviSerieRicorrente(Prenotazione prenotazione) {
        if (prenotazione == null) {
            throw new IllegalArgumentException("La prenotazione di riferimento non può essere nulla.");
        }
        LocalDate oggi = LocalDate.now();
        LocalDate partenza = prenotazione.getData().isBefore(oggi) ? oggi : prenotazione.getData();
        rimuoviSerieRicorrenteDaData(prenotazione, partenza);
    }

    /**
     * @brief Restituisce l'elenco completo delle prenotazioni registrate in ordine cronologico (RF3.6).
     *
     * @return nuova lista delle prenotazioni ordinate per data e ora di inizio
     * @post L'ordine della collezione interna rimane invariato.
     * @note La lista restituita non costituisce una copia profonda
     * degli oggetti Prenotazione.
     */
    public List<Prenotazione> getElencoPrenotazioni() {
        List<Prenotazione> risultato = new ArrayList<>(prenotazioni);
        risultato.sort(Comparator.comparing(Prenotazione::getData)
                .thenComparing(Prenotazione::getOraInizio));
        return risultato;
    }

    /**
     * @brief Filtra le prenotazioni per aula e/o per docente mantenendo l'ordine cronologico (RF3.7).
     *
     * @details Se entrambi i filtri sono attivi, vengono restituite
     * solamente le prenotazioni che soddisfano entrambi i criteri.
     * Se entrambi i parametri sono nulli, viene restituito l'elenco completo.
     *
     * @param aula aula su cui filtrare, null per tutte le aule
     * @param docente docente su cui filtrare, null per tutti i docenti
     * @return lista delle prenotazioni corrispondenti ai filtri
     * @post Le collezioni interne rimangono invariate.
     */
    public List<Prenotazione> filtraPrenotazioni(Aula aula, Docente docente) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : getElencoPrenotazioni()) {
            boolean matchAula = (aula == null) || p.getAula().equals(aula);
            boolean matchDocente = (docente == null) || p.getDocente().equals(docente);
            if (matchAula && matchDocente) {
                risultato.add(p);
            }
        }
        return risultato;
    }
}
