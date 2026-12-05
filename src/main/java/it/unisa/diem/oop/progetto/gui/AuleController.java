/**
 * @file AuleController.java
 * @brief Controller JavaFX per la sezione Gestione aule.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.model.Aula;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @class AuleController
 * @brief Gestisce inserimento, modifica (incluso codice), eliminazione, ricerca e ordinamento delle aule.
 */
public class AuleController implements Initializable {

    private static final String ORDINE_CODICE = "Codice";
    private static final String ORDINE_NOME = "Nome";
    private static final String ORDINE_EDIFICIO = "Edificio";
    private static final String ORDINE_CAPIENZA_CRESC = "Capienza crescente";
    private static final String ORDINE_CAPIENZA_DECR = "Capienza decrescente";

    private MainViewController mainController;

    @FXML private TextField txtFiltroCodiceAula;
    @FXML private TextField txtFiltroNomeAula;
    @FXML private TextField txtFiltroEdificioAula;
    @FXML private TextField txtFiltroCapienzaAula;
    @FXML private ComboBox<String> cmbOrdineAule;

    @FXML private TextField txtCodiceAula;
    @FXML private TextField txtNomeAula;
    @FXML private TextField txtEdificioAula;
    @FXML private TextField txtPianoAula;
    @FXML private TextField txtCapienzaAula;

    @FXML private TableView<Aula> tabellaAule;
    @FXML private TableColumn<Aula, String> colCodiceAula;
    @FXML private TableColumn<Aula, String> colNomeAula;
    @FXML private TableColumn<Aula, String> colEdificioAula;
    @FXML private TableColumn<Aula, String> colPianoAula;
    @FXML private TableColumn<Aula, String> colCapienzaAula;

    /**
     * @brief Inizializza la tabella delle aule e i criteri di ordinamento.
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
     * @brief Aggiorna la tabella delle aule applicando il criterio di ordinamento corrente e preservando la selezione.
     *
     * @param aule elenco aggiornato delle aule
     */
    public void aggiornaTabellaAule(List<Aula> aule) {
    }
}