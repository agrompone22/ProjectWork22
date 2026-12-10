/**
 * @file AuleController.java
 * @brief Controller JavaFX per la sezione Gestione aule.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.model.Aula;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @class AuleController
 * @brief Gestisce inserimento, modifica (incluso codice), eliminazione, ricerca e ordinamento delle aule (RF1.0-RF1.7).
 *
 * @author Gruppo 22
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

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configuraTabellaAule();
        configuraOrdinamentoAule();
        tabellaAule.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    /**
     * @brief Collega questo sotto-controller al controller principale.
     *
     * @param mainController istanza di MainViewController
     */
    public void setMainController(MainViewController mainController) {
        this.mainController = mainController;
    }

    private void configuraTabellaAule() {
        Label placeholder = new Label("Nessuna aula presente nell'archivio.");
        placeholder.getStyleClass().add("placeholder-label");
        tabellaAule.setPlaceholder(placeholder);

        colCodiceAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getCodice() != null ? c.getValue().getCodice() : ""));
        colCodiceAula.setCellFactory(col -> new TableCell<Aula, String>() {
            private final Label tag = new Label();

            @Override
            protected void updateItem(String cod, boolean empty) {
                super.updateItem(cod, empty);
                if (empty || cod == null || cod.isEmpty()) {
                    setGraphic(null);
                    setText(null);
                } else {
                    tag.setText(cod);
                    if (!tag.getStyleClass().contains("cell-room-tag")) {
                        tag.getStyleClass().add("cell-room-tag");
                    }
                    setAlignment(Pos.CENTER);
                    setGraphic(tag);
                    setText(null);
                }
            }
        });

        colNomeAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getNome() != null ? c.getValue().getNome() : ""));
        colEdificioAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getEdificio() != null ? c.getValue().getEdificio() : ""));

        colPianoAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null ? String.valueOf(c.getValue().getPiano()) : ""));

        colCapienzaAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null ? c.getValue().getCapienza() + " posti" : ""));

        tabellaAule.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, sel) -> popolaCampiAula(sel));
    }

    private void configuraOrdinamentoAule() {
        if (cmbOrdineAule != null) {
            cmbOrdineAule.setItems(FXCollections.observableArrayList(
                    ORDINE_CODICE,
                    ORDINE_NOME,
                    ORDINE_EDIFICIO,
                    ORDINE_CAPIENZA_CRESC,
                    ORDINE_CAPIENZA_DECR
            ));
            cmbOrdineAule.setValue(ORDINE_CODICE);
        }
    }

    private Comparator<Aula> getComparatoreCorrente() {
        String criterio = (cmbOrdineAule != null && cmbOrdineAule.getValue() != null)
                ? cmbOrdineAule.getValue()
                : ORDINE_CODICE;
        switch (criterio) {
            case ORDINE_NOME:
                return Comparator.comparing(Aula::getNome, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER);
            case ORDINE_EDIFICIO:
                return Comparator.comparing(Aula::getEdificio, String.CASE_INSENSITIVE_ORDER)
                        .thenComparingInt(Aula::getPiano)
                        .thenComparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER);
            case ORDINE_CAPIENZA_CRESC:
                return Comparator.<Aula>comparingInt(Aula::getCapienza)
                        .thenComparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER);
            case ORDINE_CAPIENZA_DECR:
                return Comparator.<Aula>comparingInt(Aula::getCapienza).reversed()
                        .thenComparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER);
            case ORDINE_CODICE:
            default:
                return Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER);
        }
    }

    private void popolaCampiAula(Aula sel) {
        if (sel != null) {
            txtCodiceAula.setText(sel.getCodice() != null ? sel.getCodice() : "");
            txtNomeAula.setText(sel.getNome() != null ? sel.getNome() : "");
            txtEdificioAula.setText(sel.getEdificio() != null ? sel.getEdificio() : "");
            txtPianoAula.setText(String.valueOf(sel.getPiano()));
            txtCapienzaAula.setText(String.valueOf(sel.getCapienza()));
        }
    }

    private void pulisciCampiInput() {
        txtCodiceAula.clear();
        txtNomeAula.clear();
        txtEdificioAula.clear();
        txtPianoAula.clear();
        txtCapienzaAula.clear();
    }

    /**
     * @brief Aggiorna la tabella delle aule applicando il criterio di ordinamento corrente e preservando la selezione.
     *
     * @param aule elenco aggiornato delle aule
     */
    public void aggiornaTabellaAule(List<Aula> aule) {
        Aula aulaSelezionataTabella = tabellaAule.getSelectionModel().getSelectedItem();
        String codiceSelezionato = aulaSelezionataTabella != null ? aulaSelezionataTabella.getCodice() : null;

        List<Aula> ordinate = new ArrayList<>(aule);
        ordinate.sort(getComparatoreCorrente());

        tabellaAule.setItems(FXCollections.observableArrayList(ordinate));
        tabellaAule.refresh();

        if (codiceSelezionato != null) {
            for (Aula a : ordinate) {
                if (a.getCodice() != null && codiceSelezionato.equalsIgnoreCase(a.getCodice())) {
                    tabellaAule.getSelectionModel().select(a);
                    popolaCampiAula(a);
                    break;
                }
            }
        }
    }

    @FXML
    private void handleCambiaOrdineAule() {
        if (tabellaAule == null || tabellaAule.getItems() == null) {
            return;
        }
        List<Aula> correnti = new ArrayList<>(tabellaAule.getItems());
        correnti.sort(getComparatoreCorrente());
        tabellaAule.setItems(FXCollections.observableArrayList(correnti));
        tabellaAule.refresh();
    }

    @FXML
    private void handleAggiungiAula() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        try {
            if (txtPianoAula.getText().trim().isEmpty() || txtCapienzaAula.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Tutti i campi dell'aula sono obbligatori.");
            }
            int piano = Integer.parseInt(txtPianoAula.getText().trim());
            int capienza = Integer.parseInt(txtCapienzaAula.getText().trim());
            Aula aula = new Aula(
                    txtCodiceAula.getText(),
                    txtNomeAula.getText(),
                    txtEdificioAula.getText(),
                    piano,
                    capienza
            );
            mainController.getGestore().aggiungiAula(aula);
            pulisciCampiInput();
            mainController.aggiornaTutto();
            mainController.mostraInfo("Inserimento completato", "Nuova aula registrata con successo nell'archivio.");
        } catch (NumberFormatException e) {
            mainController.mostraErrore("Formato numerico non valido", "Piano e capienza devono essere numeri interi validi.");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore inserimento aula", e.getMessage());
        }
    }

    @FXML
    private void handleModificaAula() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mainController.mostraErrore("Nessuna selezione", "Seleziona dalla tabella l'aula che desideri modificare.");
            return;
        }
        try {
            if (txtPianoAula.getText().trim().isEmpty() || txtCapienzaAula.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Tutti i campi dell'aula sono obbligatori.");
            }
            int piano = Integer.parseInt(txtPianoAula.getText().trim());
            int capienza = Integer.parseInt(txtCapienzaAula.getText().trim());
            String nuovoCodice = txtCodiceAula.getText();

            mainController.getGestore().modificaAula(
                    selezionata.getCodice(),
                    nuovoCodice,
                    txtNomeAula.getText(),
                    txtEdificioAula.getText(),
                    piano,
                    capienza
            );
            mainController.aggiornaTutto();
            for (Aula a : tabellaAule.getItems()) {
                if (a.getCodice().equalsIgnoreCase(nuovoCodice.trim())) {
                    tabellaAule.getSelectionModel().select(a);
                    break;
                }
            }
            mainController.mostraInfo("Modifica completata", "I dati dell'aula sono stati aggiornati correttamente.");
        } catch (NumberFormatException e) {
            mainController.mostraErrore("Formato numerico non valido", "Piano e capienza devono essere numeri interi validi.");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore modifica aula", e.getMessage());
        }
    }

    @FXML
    private void handleEliminaAula() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mainController.mostraErrore("Nessuna selezione", "Seleziona dalla tabella l'aula da eliminare.");
            return;
        }

        boolean confermato = mainController.chiediConferma(
                "Conferma cancellazione aula",
                "Vuoi davvero eliminare l'aula \"" + selezionata.getCodice() + " - " + selezionata.getNome()
                + "\" (" + selezionata.getEdificio() + ")?"
        );
        if (!confermato) {
            return;
        }

        try {
            mainController.getGestore().rimuoviAula(selezionata.getCodice());
            tabellaAule.getSelectionModel().clearSelection();
            pulisciCampiInput();
            mainController.aggiornaTutto();
            mainController.mostraInfo("Cancellazione completata", "L'aula selezionata è stata rimossa dall'archivio.");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore eliminazione aula", e.getMessage());
        }
    }

    @FXML
    private void handleCercaAule() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        try {
            String capTesto = txtFiltroCapienzaAula.getText().trim();
            int capMin = capTesto.isEmpty() ? 0 : Integer.parseInt(capTesto);
            List<Aula> filtrate = mainController.getGestore().cercaAule(
                    txtFiltroNomeAula.getText(),
                    txtFiltroCodiceAula.getText(),
                    txtFiltroEdificioAula.getText(),
                    capMin
            );
            filtrate.sort(getComparatoreCorrente());
            tabellaAule.setItems(FXCollections.observableArrayList(filtrate));
            tabellaAule.refresh();
            if (filtrate.isEmpty()) {
                mainController.mostraInfo("Ricerca aule", "Non sono state trovate aule corrispondenti ai criteri specificati.");
            }
        } catch (NumberFormatException e) {
            mainController.mostraErrore("Valore di ricerca non valido", "La capienza minima deve essere un numero intero.");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Valore di ricerca non valido", e.getMessage());
        }
    }

    @FXML
    private void handleResetFiltroAule() {
        txtFiltroCodiceAula.clear();
        txtFiltroNomeAula.clear();
        txtFiltroEdificioAula.clear();
        txtFiltroCapienzaAula.clear();
        if (mainController != null) {
            mainController.aggiornaTutto();
        }
    }

    @FXML
    private void handlePulisciCampiAula() {
        tabellaAule.getSelectionModel().clearSelection();
        pulisciCampiInput();
    }
}