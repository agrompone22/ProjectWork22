/**
 * @file ArchivioController.java
 * @brief Controller JavaFX dedicato alla barra superiore, contatori sintetici e persistenza dell'archivio.
 */
package it.unisa.diem.oop.progetto.gui;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

/**
 * @class ArchivioController
 * @brief Gestisce la barra superiore con riepilogo archivio, stato modifiche e comandi Salva / Carica.
 */
public class ArchivioController implements Initializable {

    private static final String STILE_SALVATO = "badge-salvato";
    private static final String STILE_NON_SALVATO = "badge-non-salvato";
    private static final DateTimeFormatter FORMATO_OROLOGIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private MainViewController mainController;

    @FXML private Label lblOrologioLive;
    @FXML private Label lblStatoArchivio;
    @FXML private Label lblKpiAule;
    @FXML private Label lblKpiDocenti;
    @FXML private Label lblKpiPrenotazioni;

    /**
     * @brief Inizializza la barra superiore avviando l'orologio live e aggiornando lo stato dell'archivio.
     *
     * @param url percorso utilizzato per risolvere i percorsi relativi dell'oggetto radice
     * @param rb  risorse utilizzate per localizzare l'oggetto radice
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    /**
     * @brief Collega questo sotto-controller al controller principale.
     *
     * @param mainController istanza di MainViewController
     */
    public void setMainController(MainViewController mainController) {
    }

    /**
     * @brief Aggiorna i contatori sintetici e l'indicatore di stato salvataggio.
     */
    public void aggiornaStatoArchivio() {
    }
}