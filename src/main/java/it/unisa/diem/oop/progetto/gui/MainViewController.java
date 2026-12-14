/**
 * @file MainViewController.java
 * @brief Controller JavaFX principale che coordina i sotto-controller della vista, tema visivo e notifiche toast.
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
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * @class MainViewController
 * @brief Coordina i controller di archivio, aule, docenti e prenotazioni con il servizio applicativo.
 *
 * @author Gruppo 22
 */
public class MainViewController implements Initializable {

    private static final String PERCORSO_CSS = "/it/unisa/diem/oop/progetto/gui/style.css";
    private static final String CLASSE_TEMA_SCURO = "theme-dark";

    private GestorePrenotazioni gestore;
    private Stage stage;
    private boolean temaScuro = false;
    private SequentialTransition toastAnimazione;

    @FXML private StackPane rootPane;
    @FXML private TabPane tabPanePrincipale;
    @FXML private Tab tabPrenotazioni;
    @FXML private Tab tabAule;
    @FXML private Tab tabDocenti;

    @FXML private HBox toastBox;
    @FXML private Label lblToastMessaggio;

    @FXML private ArchivioController archivioController;
    @FXML private AuleController auleController;
    @FXML private DocentiController docentiController;
    @FXML private PrenotazioniController prenotazioniController;

    /**
     * @brief Collega i sotto-controller caricati tramite fx:include e configura le transizioni delle schede.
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
        configuraCambioSchede();
        impostaTemaScuro(false);
        aggiornaStatoArchivio();
    }

    /**
     * @brief Configura animazione di ingresso e sincronizzazione KPI al cambio scheda.
     */
    private void configuraCambioSchede() {
        if (tabPanePrincipale == null) {
            return;
        }
        tabPanePrincipale.getSelectionModel().selectedItemProperty().addListener((obs, vecchiaTab, nuovaTab) -> {
            sincronizzaEvidenziazioneTab(nuovaTab);
            if (nuovaTab != null && nuovaTab.getContent() != null) {
                Node contenuto = nuovaTab.getContent();
                contenuto.setOpacity(0.78);
                FadeTransition fade = new FadeTransition(Duration.millis(140), contenuto);
                fade.setFromValue(0.78);
                fade.setToValue(1.0);
                fade.play();
            }
        });
        sincronizzaEvidenziazioneTab(tabPanePrincipale.getSelectionModel().getSelectedItem());
    }

    /**
     * @brief Aggiorna l'indicatore KPI attivo nell'header in base alla scheda corrente.
     *
     * @param tabSelezionata scheda attualmente visibile
     */
    private void sincronizzaEvidenziazioneTab(Tab tabSelezionata) {
        if (archivioController == null) {
            return;
        }
        int indice = 0;
        if (tabSelezionata == tabAule) {
            indice = 1;
        } else if (tabSelezionata == tabDocenti) {
            indice = 2;
        }
        archivioController.evidenziaTabAttiva(indice);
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
     * @brief Indica se è attualmente attivo il tema scuro lineare.
     *
     * @return {@code true} se il tema scuro è attivo, {@code false} per il tema chiaro
     */
    public boolean isTemaScuro() {
        return temaScuro;
    }

    /**
     * @brief Alterna istantaneamente tra tema chiaro predefinito e tema scuro.
     */
    public void alternaTema() {
        impostaTemaScuro(!this.temaScuro);
        mostraToast(this.temaScuro ? "Tema scuro attivato" : "Tema chiaro attivato");
    }

    /**
     * @brief Applica il tema chiaro o scuro al nodo radice dell'applicazione.
     *
     * @param scuro {@code true} per il tema scuro, {@code false} per il tema chiaro
     */
    public void impostaTemaScuro(boolean scuro) {
        this.temaScuro = scuro;
        if (rootPane != null) {
            rootPane.getStyleClass().remove(CLASSE_TEMA_SCURO);
            if (scuro) {
                rootPane.getStyleClass().add(CLASSE_TEMA_SCURO);
            }
        }
        if (archivioController != null) {
            archivioController.aggiornaStatoTema(scuro);
        }
    }

    /**
     * @brief Mostra un messaggio toast non bloccante nell'angolo inferiore destro.
     *
     * @param messaggio testo breve della notifica
     */
    public void mostraToast(String messaggio) {
        if (toastBox == null || lblToastMessaggio == null || messaggio == null || messaggio.trim().isEmpty()) {
            return;
        }
        if (toastAnimazione != null) {
            toastAnimazione.stop();
        }
        lblToastMessaggio.setText(messaggio);
        toastBox.setManaged(true);
        toastBox.setVisible(true);
        toastBox.setOpacity(0.0);
        toastBox.setTranslateY(10.0);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(160), toastBox);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        TranslateTransition slideIn = new TranslateTransition(Duration.millis(160), toastBox);
        slideIn.setFromY(10.0);
        slideIn.setToY(0.0);

        ParallelTransition entra = new ParallelTransition(fadeIn, slideIn);
        PauseTransition pausa = new PauseTransition(Duration.millis(2400));

        FadeTransition fadeOut = new FadeTransition(Duration.millis(240), toastBox);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        toastAnimazione = new SequentialTransition(entra, pausa, fadeOut);
        toastAnimazione.setOnFinished(e -> {
            toastBox.setVisible(false);
            toastBox.setManaged(false);
        });
        toastAnimazione.play();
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
     * @brief Passa alla scheda Gestione prenotazioni.
     */
    public void selezionaTabPrenotazioni() {
        if (tabPanePrincipale != null && tabPrenotazioni != null) {
            tabPanePrincipale.getSelectionModel().select(tabPrenotazioni);
        }
    }

    /**
     * @brief Passa alla scheda Gestione aule.
     */
    public void selezionaTabAule() {
        if (tabPanePrincipale != null && tabAule != null) {
            tabPanePrincipale.getSelectionModel().select(tabAule);
        }
    }

    /**
     * @brief Passa alla scheda Gestione docenti.
     */
    public void selezionaTabDocenti() {
        if (tabPanePrincipale != null && tabDocenti != null) {
            tabPanePrincipale.getSelectionModel().select(tabDocenti);
        }
    }

    /**
     * @brief Esegue il salvataggio dell'archivio tramite scorciatoia da tastiera delegando ad ArchivioController.
     */
    public void salvaArchivioRapido() {
        if (archivioController != null) {
            archivioController.eseguiSalvataggioRapido();
        }
    }

    /**
     * @brief Passa alla scheda Prenotazioni filtrando direttamente per il docente indicato.
     *
     * @param docente docente di cui visualizzare le prenotazioni
     */
    public void apriPrenotazioniFiltratePerDocente(Docente docente) {
        selezionaTabPrenotazioni();
        if (prenotazioniController != null) {
            prenotazioniController.applicaFiltroDocente(docente);
        }
    }

    /**
     * @brief Passa alla scheda Prenotazioni filtrando direttamente per l'aula indicata.
     *
     * @param aula aula di cui visualizzare le prenotazioni
     */
    public void apriPrenotazioniFiltratePerAula(Aula aula) {
        selezionaTabPrenotazioni();
        if (prenotazioniController != null) {
            prenotazioniController.applicaFiltroAula(aula);
        }
    }

    /**
     * @brief Apre la scheda Prenotazioni preselezionando l'aula indicata nel modulo di inserimento.
     *
     * @param aula aula da preselezionare nel modulo
     */
    public void preparaNuovaPrenotazionePerAula(Aula aula) {
        selezionaTabPrenotazioni();
        if (prenotazioniController != null) {
            prenotazioniController.preselezionaAulaPerNuova(aula);
        }
    }

    /**
     * @brief Apre la scheda Prenotazioni preselezionando il docente indicato nel modulo di inserimento.
     *
     * @param docente docente da preselezionare nel modulo
     */
    public void preparaNuovaPrenotazionePerDocente(Docente docente) {
        selezionaTabPrenotazioni();
        if (prenotazioniController != null) {
            prenotazioniController.preselezionaDocentePerNuova(docente);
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

    /**
     * @brief Applica lo stile CSS applicativo, il tema corrente e la finestra proprietaria a un dialogo JavaFX.
     *
     * @param alert finestra di dialogo a cui applicare lo stile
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
        pane.getStyleClass().remove(CLASSE_TEMA_SCURO);
        if (temaScuro) {
            pane.getStyleClass().add(CLASSE_TEMA_SCURO);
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

        ButtonType btnSalva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnScarta = new ButtonType("Scarta", ButtonBar.ButtonData.OTHER);
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.OTHER);

        Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION);
        applicaStileDialogo(dialogo);
        dialogo.setTitle("Modifiche non salvate");
        dialogo.setHeaderText("Sono presenti modifiche all'archivio non ancora salvate su file.");
        dialogo.setContentText("Vuoi salvare le modifiche prima di proseguire?");
        dialogo.getButtonTypes().setAll(btnSalva, btnScarta, btnAnnulla);

        ButtonBar buttonBar = (ButtonBar) dialogo.getDialogPane().lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE);
        }

        Node nodeSalva = dialogo.getDialogPane().lookupButton(btnSalva);
        if (nodeSalva != null) {
            nodeSalva.getStyleClass().add("btn-dialog-blu");
        }
        Node nodeScarta = dialogo.getDialogPane().lookupButton(btnScarta);
        if (nodeScarta != null) {
            nodeScarta.getStyleClass().add("btn-dialog-rosso");
        }
        Node nodeAnnulla = dialogo.getDialogPane().lookupButton(btnAnnulla);
        if (nodeAnnulla != null) {
            nodeAnnulla.getStyleClass().add("btn-dialog-giallo");
        }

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