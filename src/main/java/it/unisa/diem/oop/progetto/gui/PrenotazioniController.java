/**
 * @file PrenotazioniController.java
 * @brief Controller JavaFX per la sezione Gestione prenotazioni.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.model.Aula;
import it.unisa.diem.oop.progetto.model.Docente;
import it.unisa.diem.oop.progetto.model.Prenotazione;
import it.unisa.diem.oop.progetto.model.TipoAttivita;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @class PrenotazioniController
 * @brief Gestisce inserimento singolo/periodico, ricerca aule libere, filtro ed eliminazione delle prenotazioni.
 */
public class PrenotazioniController implements Initializable {

    private static final DateTimeFormatter FORMATO_INPUT_FLESSIBILE = DateTimeFormatter.ofPattern("d/M/yyyy");

    private MainViewController mainController;

    @FXML private ComboBox<Aula> cmbFiltroAula;
    @FXML private ComboBox<Docente> cmbFiltroDocente;

    @FXML private ComboBox<Aula> cmbAulaPren;
    @FXML private ComboBox<Docente> cmbDocentePren;
    @FXML private ComboBox<TipoAttivita> cmbTipoAttivita;
    @FXML private TextField txtDenominazionePren;
    @FXML private DatePicker dpDataPren;
    @FXML private TextField txtOraInizio;
    @FXML private TextField txtOraFine;
    @FXML private CheckBox chkRicorrente;
    @FXML private DatePicker dpFineRicorrenza;

    @FXML private Label lblSelezionePren;
    @FXML private DatePicker dpDataEliminaSerie;

    @FXML private TableView<Prenotazione> tabellaPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colDataPren;
    @FXML private TableColumn<Prenotazione, String> colOraPren;
    @FXML private TableColumn<Prenotazione, String> colAulaPren;
    @FXML private TableColumn<Prenotazione, String> colDocentePren;
    @FXML private TableColumn<Prenotazione, String> colTipoPren;
    @FXML private TableColumn<Prenotazione, String> colDenomPren;
    @FXML private TableColumn<Prenotazione, String> colRicPren;

    /**
     * @brief Inizializza la vista prenotazioni configurando formato date, tabella, ricorrenza e ComboBox.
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
     * @brief Aggiorna tabella prenotazioni e selettori preservando le selezioni correnti nei ComboBox.
     *
     * @param aule         elenco aggiornato delle aule
     * @param docenti      elenco aggiornato dei docenti
     * @param prenotazioni elenco aggiornato delle prenotazioni
     */
    public void aggiornaPrenotazioni(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
    }

    /**
     * @brief Imposta ed esegue direttamente il filtro della tabella prenotazioni per uno specifico docente.
     *
     * @param docente docente su cui filtrare le prenotazioni
     */
    public void applicaFiltroDocente(Docente docente) {
    }
}