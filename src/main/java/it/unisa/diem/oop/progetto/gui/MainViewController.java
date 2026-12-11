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
 * @brief Coordina i controller di archivio, aule, docenti e prenotazioni con il servizio applicativo.
 *
 * @author Gruppo 22
 */
public class MainViewController implements Initializable {

    private static final String PERCORSO_CSS = "/it/unisa/diem/oop/progetto/gui/style.css";

    private GestorePrenotazioni gestore;
    private Stage stage;

    @FXML private TabPane tabPanePrincipale;
    @FXML private Tab tabPrenotazioni;

    @FXML private ArchivioController archivioController;
    @FXML private AuleController auleController;
    @FXML private DocentiController docentiController;
    @FXML private PrenotazioniController prenotazioniController;

    /**
     * @brief Collega i sotto-controller caricati tramite fx:include al controller principale.
     *
     * @param url percorso utilizzato per risolvere i percorsi relativi dell'oggetto radice
     * @param rb  risorse utilizzate per localizzare l'oggetto radice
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
     * @brief Imposta il riferimento allo Stage principale per i dialoghi e il FileChooser.
     *
     * @param stage finestra principale JavaFX
     */
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    /**
     * @brief Restituisce lo Stage principale associato alla vista.
     *
     * @return finestra principale JavaFX
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * @brief Collega il controller al servizio applicativo e carica i dati iniziali.
     *
     * @param gestore istanza di GestorePrenotazioni
     */
    public void setGestore(GestorePrenotazioni gestore) {
        this.gestore = gestore;
        aggiornaTutto();
    }

    /**
     * @brief Restituisce il gestore delle prenotazioni associato al controller.
     *
     * @return istanza di GestorePrenotazioni
     */
    public GestorePrenotazioni getGestore() {
        return gestore;
    }

    /**
     * @brief Verifica che il gestore sia collegato, mostrando un errore in caso contrario.
     *
     * @return true se il gestore è disponibile, false altrimenti
     */
    public boolean verificaGestoreDisponibile() {
        if (gestore == null) {
            mostraErrore("Servizio non inizializzato", "Il gestore delle prenotazioni non è collegato.");
            return false;
        }
        return true;
    }

    /**
     * @brief Aggiorna tutte le tabelle, i selettori e i contatori nei sotto-controller.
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
     * @brief Passa alla scheda Prenotazioni filtrando direttamente per il docente indicato.
     *
     * @param docente docente di cui visualizzare le prenotazioni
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
     * @brief Aggiorna l'indicatore di stato e i KPI dell'archivio tramite ArchivioController.
     */
    public void aggiornaStatoArchivio() {
        if (archivioController != null) {
            archivioController.aggiornaStatoArchivio();
        }
    }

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
     * @brief Gestisce la conferma in presenza di modifiche non salvate con le opzioni Salva, Scarta e Annulla (NF8).
     *
     * @return true se l'operazione richiesta può proseguire, false se va annullata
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
     * @brief Mostra una finestra di conferma con pulsanti Conferma e Annulla.
     *
     * @param titolo    titolo del dialogo
     * @param messaggio testo descrittivo dell'operazione da confermare
     * @return true se l'operatore conferma, false se annulla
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
     * @param titolo    titolo della finestra
     * @param messaggio contenuto del messaggio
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
     * @param titolo    titolo della finestra
     * @param messaggio contenuto del messaggio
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
