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
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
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
    @FXML private Label lblConteggioAule;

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
        configuraTabellaAule();
        configuraOrdinamentoAule();
        configuraRicercaLiveAule();
    }

    /**
     * @brief Collega questo sotto-controller al controller principale.
     *
     * @param mainController istanza di MainViewController
     */
    public void setMainController(MainViewController mainController) {
        this.mainController = mainController;
    }

    /**
     * @brief Configura colonne, rendering delle celle e listener di selezione della tabella aule.
     */
    private void configuraTabellaAule() {
        tabellaAule.setPlaceholder(UiIcons.creaEmptyState(
                "icon-building",
                "Nessuna aula trovata",
                "Compila i campi a sinistra per aggiungere un'aula o ripristina i filtri."
        ));

        tabellaAule.setRowFactory(tv -> {
            TableRow<Aula> row = new TableRow<>();
            ContextMenu menu = new ContextMenu();

            MenuItem itemVediPren = new MenuItem("Vedi prenotazioni di questa aula");
            itemVediPren.setOnAction(e -> {
                if (!row.isEmpty() && mainController != null) {
                    mainController.apriPrenotazioniFiltratePerAula(row.getItem());
                }
            });

            MenuItem itemPrenota = new MenuItem("Prenota questa aula");
            itemPrenota.setOnAction(e -> {
                if (!row.isEmpty() && mainController != null) {
                    mainController.preparaNuovaPrenotazionePerAula(row.getItem());
                }
            });

            MenuItem itemElimina = new MenuItem("Elimina aula selezionata");
            itemElimina.setOnAction(e -> {
                if (!row.isEmpty()) {
                    tabellaAule.getSelectionModel().select(row.getItem());
                    handleEliminaAula();
                }
            });

            menu.getItems().addAll(itemVediPren, itemPrenota, new SeparatorMenuItem(), itemElimina);
            row.contextMenuProperty().bind(
                    Bindings.when(row.emptyProperty()).then((ContextMenu) null).otherwise(menu)
            );
            return row;
        });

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
                    setAlignment(Pos.CENTER_LEFT);
                    setGraphic(tag);
                    setText(null);
                }
            }
        });

        colNomeAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getNome() != null ? c.getValue().getNome() : ""));
        colNomeAula.setCellFactory(col -> new TableCell<Aula, String>() {
            private final Label lblNome = new Label();

            {
                lblNome.getStyleClass().add("cell-primary-text");
            }

            @Override
            protected void updateItem(String nome, boolean empty) {
                super.updateItem(nome, empty);
                if (empty || nome == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                lblNome.setText(nome);
                setAlignment(Pos.CENTER_LEFT);
                setGraphic(lblNome);
                setText(null);
            }
        });

        colEdificioAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getEdificio() != null ? c.getValue().getEdificio() : ""));

        colPianoAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null ? String.valueOf(c.getValue().getPiano()) : ""));

        colCapienzaAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null ? c.getValue().getCapienza() + " posti" : ""));
        colCapienzaAula.setCellFactory(col -> new TableCell<Aula, String>() {
            private final Label badgeCap = new Label();

            {
                badgeCap.getStyleClass().add("capacity-pill");
            }

            @Override
            protected void updateItem(String testoCapienza, boolean empty) {
                super.updateItem(testoCapienza, empty);
                if (empty || testoCapienza == null || testoCapienza.isEmpty()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                badgeCap.setText(testoCapienza);
                setAlignment(Pos.CENTER_LEFT);
                setGraphic(badgeCap);
                setText(null);
            }
        });

        tabellaAule.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, sel) -> popolaCampiAula(sel));
    }

    /**
     * @brief Inizializza il selettore dei criteri di ordinamento delle aule.
     */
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

    /**
     * @brief Restituisce il comparatore di ordinamento corrispondente al criterio selezionato.
     *
     * @return comparatore per oggetti Aula
     */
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

    /**
     * @brief Popola i campi del modulo con i dati dell'aula selezionata in tabella.
     *
     * @param sel aula selezionata
     */
    private void popolaCampiAula(Aula sel) {
        if (sel != null) {
            txtCodiceAula.setText(sel.getCodice() != null ? sel.getCodice() : "");
            txtNomeAula.setText(sel.getNome() != null ? sel.getNome() : "");
            txtEdificioAula.setText(sel.getEdificio() != null ? sel.getEdificio() : "");
            txtPianoAula.setText(String.valueOf(sel.getPiano()));
            txtCapienzaAula.setText(String.valueOf(sel.getCapienza()));
        }
    }

    /**
     * @brief Svuota tutti i campi di input del modulo aula.
     */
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
        aggiornaConteggioAule(ordinate);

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

    /**
     * @brief Riordina le aule visualizzate in tabella al cambio del criterio di ordinamento.
     */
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

    /**
     * @brief Gestisce l'inserimento di una nuova aula nell'archivio.
     */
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

    /**
     * @brief Gestisce la modifica dei dati dell'aula selezionata in tabella.
     */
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

    /**
     * @brief Gestisce l'eliminazione dell'aula selezionata previa conferma dell'operatore.
     */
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

    /**
     * @brief Collega il filtro istantaneo durante la digitazione nei campi di ricerca delle aule.
     */
    private void configuraRicercaLiveAule() {
        if (txtFiltroCodiceAula != null) {
            txtFiltroCodiceAula.textProperty().addListener((obs, oldVal, newVal) -> eseguiRicercaAule(false));
        }
        if (txtFiltroNomeAula != null) {
            txtFiltroNomeAula.textProperty().addListener((obs, oldVal, newVal) -> eseguiRicercaAule(false));
        }
        if (txtFiltroEdificioAula != null) {
            txtFiltroEdificioAula.textProperty().addListener((obs, oldVal, newVal) -> eseguiRicercaAule(false));
        }
        if (txtFiltroCapienzaAula != null) {
            txtFiltroCapienzaAula.textProperty().addListener((obs, oldVal, newVal) -> eseguiRicercaAule(false));
        }
    }

    /**
     * @brief Applica i filtri alle aule in archivio, gestendo avvisi utente solo su richiesta esplicita.
     *
     * @param interattiva {@code true} se invocata dal pulsante Cerca (mostra errori/avvisi), {@code false} per filtro live
     */
    private void eseguiRicercaAule(boolean interattiva) {
        if (mainController == null || mainController.getGestore() == null) {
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
            aggiornaConteggioAule(filtrate);
            if (interattiva && filtrate.isEmpty()) {
                mainController.mostraInfo("Ricerca aule", "Non sono state trovate aule corrispondenti ai criteri specificati.");
            }
        } catch (NumberFormatException e) {
            if (interattiva) {
                mainController.mostraErrore("Valore di ricerca non valido", "La capienza minima deve essere un numero intero.");
            }
        } catch (RuntimeException e) {
            if (interattiva) {
                mainController.mostraErrore("Valore di ricerca non valido", e.getMessage());
            }
        }
    }

    /**
     * @brief Aggiorna il contatore delle aule e dei posti complessivi nella toolbar.
     *
     * @param elenco elenco delle aule attualmente mostrate in tabella
     */
    private void aggiornaConteggioAule(List<Aula> elenco) {
        if (lblConteggioAule == null) {
            return;
        }
        int totale = elenco != null ? elenco.size() : 0;
        int postiTotali = 0;
        if (elenco != null) {
            for (Aula a : elenco) {
                if (a != null) {
                    postiTotali += a.getCapienza();
                }
            }
        }
        String etichettaAule = (totale == 1) ? "1 aula" : totale + " aule";
        lblConteggioAule.setText(etichettaAule + " \u00B7 " + postiTotali + " posti");
    }

    /**
     * @brief Esegue la ricerca filtrata delle aule in base ai campi di filtro compilati.
     */
    @FXML
    private void handleCercaAule() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        eseguiRicercaAule(true);
    }

    /**
     * @brief Ripristina i filtri di ricerca delle aule mostrando l'elenco completo.
     */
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

    /**
     * @brief Deseleziona la riga corrente e svuota i campi del modulo aula.
     */
    @FXML
    private void handlePulisciCampiAula() {
        tabellaAule.getSelectionModel().clearSelection();
        pulisciCampiInput();
    }
}
