
/**
 * @file MainViewController.java
 * @brief Controller JavaFX principale che coordina i sotto-controller della vista.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.model.Aula;
import it.unisa.diem.oop.progetto.model.Docente;
import it.unisa.diem.oop.progetto.service.GestorePrenotazioni;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * @class MainViewController
 * @brief Coordina i controller di archivio, aule, docenti
 * e prenotazioni con il servizio applicativo.
 *
 * @details Rappresenta il punto di coordinamento dell'interfaccia
 * grafica dell'applicazione.
 *
 * Gestisce la comunicazione tra i sotto-controller e il servizio
 * GestorePrenotazioni, sincronizza la visualizzazione dei dati
 * e centralizza la gestione delle finestre di dialogo.
 *
 * Si occupa inoltre della gestione delle modifiche non salvate,
 * richiedendo una conferma all'operatore prima di proseguire
 * con operazioni potenzialmente distruttive.
 *
 * @note Il controller e' associato alla vista MainView.fxml.
 * @note La logica applicativa e' delegata al GestorePrenotazioni.
 * @note Il gestore e lo Stage vengono associati dopo
 * il caricamento della vista.
 *
 * @author Gruppo 22
 */
public class MainViewController implements Initializable {

    /** @brief Percorso del foglio di stile CSS dell'applicazione. */
    private static final String PERCORSO_CSS = "/it/unisa/diem/oop/progetto/gui/style.css";

    /** @brief Riferimento al servizio che gestisce la logica applicativa. */
    private GestorePrenotazioni gestore;

    /** @brief Riferimento alla finestra principale dell'applicazione. */
    private Stage stage;

    /** @brief Contenitore delle schede principali dell'interfaccia. */
    @FXML private TabPane tabPanePrincipale;

    /** @brief Scheda dedicata alla gestione delle prenotazioni. */
    @FXML private Tab tabPrenotazioni;

    /** @brief Controller della sezione relativa all'archivio. */
    @FXML private ArchivioController archivioController;

    /** @brief Controller della sezione relativa alla gestione delle aule. */
    @FXML private AuleController auleController;

    /** @brief Controller della sezione relativa alla gestione dei docenti. */
    @FXML private DocentiController docentiController;

    /** @brief Controller della sezione relativa alle prenotazioni. */
    @FXML private PrenotazioniController prenotazioniController;

    /**
     * @brief Collega i sotto-controller al controller principale.
     *
     * @details Associa a ciascun sotto-controller disponibile,
     * caricato mediante fx:include, il riferimento a questa istanza.
     *
     * Richiede inoltre l'aggiornamento iniziale dello stato dell'archivio.
     *
     * @param url percorso utilizzato per risolvere i percorsi
     * relativi dell'oggetto radice
     * @param rb risorse utilizzate per localizzare l'oggetto radice
     * @post Tutti i sotto-controller presenti sono collegati
     * al controller principale.
     * @post Viene richiesto l'aggiornamento dello stato dell'archivio.
     * @note Il metodo viene invocato automaticamente dal FXMLLoader.
     * @note Eventuali sotto-controller nulli vengono ignorati.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (archivioController != null) {
            archivioController.setMainController(this);
        }
        if (auleController != null) {
            auleController.setMainController(this);
        }
        if (docentiController != null) {
            docentiController.setMainController(this);
        }
        if (prenotazioniController != null) {
            prenotazioniController.setMainController(this);
        }
        aggiornaStatoArchivio();
    }

    /**
     * @brief Imposta il riferimento alla finestra principale.
     *
     * @details Lo Stage viene utilizzato come proprietario
     * delle finestre di dialogo e dei selettori di file.
     *
     * @param stage finestra principale JavaFX, eventualmente nulla
     * @post getStage() == stage
     */
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    /**
     * @brief Restituisce lo Stage principale associato alla vista.
     *
     * @return riferimento alla finestra principale JavaFX,
     * oppure null se non ancora associata
     * @post Lo stato del controller rimane invariato.
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * @brief Collega il controller al servizio applicativo.
     *
     * @details Memorizza il riferimento al GestorePrenotazioni
     * e richiede l'aggiornamento delle sezioni dell'interfaccia.
     *
     * @param gestore istanza di GestorePrenotazioni da associare,
     * eventualmente nulla
     * @post getGestore() == gestore
     * @post Se il gestore non e' nullo, vengono aggiornate
     * le sezioni dell'interfaccia disponibili.
     * @note Il metodo non carica direttamente i dati da file.
     */
    public void setGestore(GestorePrenotazioni gestore) {
        this.gestore = gestore;
        aggiornaTutto();
    }

    /**
     * @brief Restituisce il gestore delle prenotazioni associato.
     *
     * @return riferimento al GestorePrenotazioni,
     * oppure null se il servizio non e' ancora associato
     * @post Lo stato del controller rimane invariato.
     */
    public GestorePrenotazioni getGestore() {
        return gestore;
    }

    /**
     * @brief Verifica la disponibilita' del servizio applicativo.
     *
     * @details Se il gestore non e' associato al controller,
     * mostra un messaggio di errore all'operatore.
     *
     * @return true se il gestore non e' nullo, false altrimenti
     * @post In assenza del gestore viene mostrata
     * una finestra di dialogo di errore.
     * @note Il metodo non modifica direttamente i dati dell'archivio.
     */
    public boolean verificaGestoreDisponibile() {
        if (gestore == null) {
            mostraErrore("Servizio non inizializzato", "Il gestore delle prenotazioni non è collegato.");
            return false;
        }
        return true;
    }

    /**
     * @brief Aggiorna tutte le sezioni dell'interfaccia grafica.
     *
     * @details Recupera dal servizio applicativo gli elenchi aggiornati
     * delle aule, dei docenti e delle prenotazioni.
     *
     * Trasmette tali informazioni ai sotto-controller disponibili
     * e aggiorna gli indicatori relativi allo stato dell'archivio.
     *
     * @post Se il gestore e' disponibile, le tabelle e i selettori
     * delle sezioni presenti vengono aggiornati con i dati correnti.
     * @post Viene aggiornato lo stato dell'archivio,
     * se il gestore e il relativo controller sono disponibili.
     * @note Se il gestore e' nullo, il metodo termina
     * senza aggiornare l'interfaccia.
     * @note Eventuali sotto-controller nulli vengono ignorati.
     * @note Il metodo non modifica direttamente i dati registrati.
     */
    public void aggiornaTutto() {
        if (gestore == null) {
            return;
        }
        List<Aula> aule = gestore.getElencoAule();
        List<Docente> docenti = gestore.getElencoDocenti();

        if (auleController != null) {
            auleController.aggiornaTabellaAule(aule);
        }
        if (docentiController != null) {
            docentiController.aggiornaTabellaDocenti(docenti);
        }
        if (prenotazioniController != null) {
            prenotazioniController.aggiornaPrenotazioni(aule, docenti, gestore.getElencoPrenotazioni());
        }
        aggiornaStatoArchivio();
    }

    /**
     * @brief Apre la sezione delle prenotazioni applicando
     * il filtro relativo a uno specifico docente.
     *
     * @details Seleziona la scheda delle prenotazioni e delega
     * al PrenotazioniController l'applicazione del filtro.
     *
     * @param docente docente di cui visualizzare le prenotazioni,
     * oppure null per non applicare il filtro sul docente
     * @post Se i componenti di navigazione sono disponibili,
     * viene selezionata la scheda delle prenotazioni.
     * @post Se il PrenotazioniController e' disponibile,
     * viene invocato il metodo di applicazione del filtro.
     * @note Il metodo non modifica le prenotazioni registrate.
     */
    public void apriPrenotazioniFiltratePerDocente(Docente docente) {
        if (tabPanePrincipale != null && tabPrenotazioni != null) {
            tabPanePrincipale.getSelectionModel().select(tabPrenotazioni);
        }
        if (prenotazioniController != null) {
            prenotazioniController.applicaFiltroDocente(docente);
        }
    }

    /**
     * @brief Aggiorna gli indicatori relativi allo stato dell'archivio.
     *
     * @details Delega all'ArchivioController l'aggiornamento
     * dello stato di salvataggio e dei contatori delle entita'.
     *
     * @post Se ArchivioController e' disponibile,
     * viene invocato il relativo metodo di aggiornamento.
     * @note Se il sotto-controller e' nullo,
     * non viene eseguita alcuna operazione.
     */
    public void aggiornaStatoArchivio() {
        if (archivioController != null) {
            archivioController.aggiornaStatoArchivio();
        }
    }

    /**
     * @brief Applica lo stile grafico comune a una finestra di dialogo.
     *
     * @details Associa, quando disponibile, la finestra principale
     * come proprietaria del dialogo e carica il foglio di stile CSS.
     *
     * @param alert finestra di dialogo da configurare
     * @pre alert != null
     * @pre La finestra di dialogo non deve essere gia' visualizzata
     * quando viene impostato il proprietario.
     * @post Se lo Stage principale e' disponibile,
     * viene impostato come proprietario del dialogo.
     * @post Se il foglio di stile viene trovato,
     * viene aggiunto agli stili del DialogPane.
     * @note L'assenza del file CSS non impedisce
     * la configurazione del dialogo.
     */
    private void applicaStileDialogo(Alert alert) {
        if (stage != null) {
            alert.initOwner(stage);
        }
        DialogPane pane = alert.getDialogPane();
        URL cssUrl = getClass().getResource(PERCORSO_CSS);
        if (cssUrl != null) {
            pane.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    /**
     * @brief Gestisce la conferma in presenza di modifiche
     * non ancora salvate (NF8).
     *
     * @details Se sono presenti modifiche non salvate,
     * propone all'operatore tre possibili scelte:
     *
     * - Salva: salva l'archivio e consente di proseguire
     *   soltanto se il salvataggio ha successo.
     * - Scarta: consente di proseguire senza salvare.
     * - Annulla: interrompe l'operazione richiesta.
     *
     * @return true se l'operazione richiesta puo' proseguire,
     * false se deve essere annullata
     * @post Se il salvataggio viene completato con successo,
     * il gestore non presenta modifiche non salvate.
     * @post In caso di salvataggio riuscito,
     * viene aggiornato lo stato dell'archivio.
     * @note Se non sono presenti modifiche, oppure il gestore
     * non e' associato, viene restituito direttamente true.
     * @note In caso di errore durante il salvataggio,
     * viene mostrato un messaggio di errore e restituito false.
     * @note La scelta Scarta autorizza l'operazione successiva,
     * ma non elimina direttamente le modifiche dalla memoria.
     */
    public boolean chiediConfermaModificheNonSalvate() {
        if (gestore == null || !gestore.isModificato()) {
            return true;
        }

        ButtonType btnSalva = new ButtonType("Salva");
        ButtonType btnScarta = new ButtonType("Scarta");
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION);
        applicaStileDialogo(dialogo);
        dialogo.setTitle("Modifiche non salvate");
        dialogo.setHeaderText("Sono presenti modifiche all'archivio non ancora salvate su file.");
        dialogo.setContentText("Vuoi salvare le modifiche prima di proseguire?");
        dialogo.getButtonTypes().setAll(btnSalva, btnScarta, btnAnnulla);

        Optional<ButtonType> scelta = dialogo.showAndWait();
        if (!scelta.isPresent() || scelta.get() == btnAnnulla) {
            return false;
        }
        if (scelta.get() == btnSalva) {
            try {
                gestore.salvaArchivio();
                aggiornaStatoArchivio();
                return true;
            } catch (IOException | RuntimeException e) {
                mostraErrore("Errore durante il salvataggio", e.getMessage());
                return false;
            }
        }
        return scelta.get() == btnScarta;
    }

    /**
     * @brief Mostra una finestra di conferma all'operatore.
     *
     * @details Visualizza un dialogo contenente il messaggio
     * ricevuto e i pulsanti Conferma e Annulla.
     *
     * @param titolo titolo del dialogo
     * @param messaggio testo descrittivo dell'operazione da confermare
     * @return true se l'operatore seleziona Conferma,
     * false in caso di annullamento o chiusura del dialogo
     * @post Il dialogo viene visualizzato e la risposta
     * dell'operatore viene acquisita prima del ritorno.
     * @note Il metodo non esegue direttamente
     * l'operazione per cui viene richiesta conferma.
     */
    public boolean chiediConferma(String titolo, String messaggio) {
        ButtonType btnConferma = new ButtonType("Conferma", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        applicaStileDialogo(alert);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.getButtonTypes().setAll(btnConferma, btnAnnulla);

        Optional<ButtonType> esito = alert.showAndWait();
        return esito.isPresent() && esito.get() == btnConferma;
    }

    /**
     * @brief Mostra una finestra di dialogo di errore (NF1).
     *
     * @details Centralizza la comunicazione degli errori
     * all'operatore mediante un dialogo JavaFX.
     *
     * @param titolo titolo della finestra
     * @param messaggio descrizione dell'errore, eventualmente nulla
     * @post Viene visualizzata una finestra di dialogo di errore
     * e viene attesa la sua chiusura.
     * @note Se il messaggio e' nullo,
     * viene visualizzato un messaggio di errore predefinito.
     * @note Il metodo non modifica direttamente i dati dell'archivio.
     */
    public void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        applicaStileDialogo(alert);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio != null ? messaggio : "Si è verificato un errore imprevisto.");
        alert.showAndWait();
    }

    /**
     * @brief Mostra una finestra di dialogo informativa.
     *
     * @details Comunica all'operatore informazioni,
     * risultati delle operazioni o notifiche applicative.
     *
     * @param titolo titolo della finestra
     * @param messaggio contenuto del messaggio informativo
     * @post Viene visualizzata una finestra di dialogo informativa
     * e viene attesa la sua chiusura.
     * @note Il metodo non modifica direttamente i dati dell'archivio.
     */
    public void mostraInfo(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        applicaStileDialogo(alert);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}