/**
 * @file DocentiController.java
 * @brief Controller JavaFX per la sezione Gestione docenti.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.model.Docente;
import it.unisa.diem.oop.progetto.model.Docente;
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
 * @class DocentiController
 * @brief Gestisce anagrafica docenti, ricerca per nome/cognome/e-mail e dettaglio interattivo delle prenotazioni effettuate.
 */
public class DocentiController implements Initializable {

    private static final String ORDINE_COGNOME = "Cognome e Nome";
    private static final String ORDINE_NOME = "Nome e Cognome";
    private static final String ORDINE_EMAIL = "E-mail istituzionale";
    private static final String ORDINE_PRENOTAZIONI = "Numero prenotazioni";

    private MainViewController mainController;

    @FXML private TextField txtFiltroNomeDocente;
    @FXML private TextField txtFiltroCognomeDocente;
    @FXML private TextField txtFiltroEmailDocente;
    @FXML private ComboBox<String> cmbOrdineDocenti;

    @FXML private TextField txtEmailDocente;
    @FXML private TextField txtNomeDocente;
    @FXML private TextField txtCognomeDocente;

    @FXML private TableView<Docente> tabellaDocenti;
    @FXML private TableColumn<Docente, String> colCognomeDocente;
    @FXML private TableColumn<Docente, String> colNomeDocente;
    @FXML private TableColumn<Docente, String> colEmailDocente;
    @FXML private TableColumn<Docente, String> colPrenotazioniDocente;

    /**
     * @brief Inizializza la tabella dei docenti e i criteri di ordinamento.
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
     * @brief Aggiorna la tabella dei docenti e i relativi contatori di prenotazioni preservando la selezione.
     *
     * @param docenti elenco aggiornato dei docenti
     */
    public void aggiornaTabellaDocenti(List<Docente> docenti) {
    }
}