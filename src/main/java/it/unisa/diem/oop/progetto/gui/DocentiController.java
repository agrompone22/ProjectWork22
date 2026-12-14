/**
 * @file DocentiController.java
 * @brief Controller JavaFX per la sezione Gestione docenti.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.model.Docente;
import it.unisa.diem.oop.progetto.model.Prenotazione;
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
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @class DocentiController
 * @brief Gestisce anagrafica docenti, ricerca per nome/cognome/e-mail e dettaglio interattivo delle prenotazioni effettuate (RF2.0-RF2.7).
 *
 * @author Gruppo 22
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
    @FXML private Label lblConteggioDocenti;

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
        configuraTabellaDocenti();
        configuraOrdinamentoDocenti();
        configuraRicercaLiveDocenti();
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
     * @brief Configura colonne, badge interattivo prenotazioni e listener di selezione della tabella docenti.
     */
    private void configuraTabellaDocenti() {
        tabellaDocenti.setPlaceholder(UiIcons.creaEmptyState(
                "icon-users",
                "Nessun docente trovato",
                "Compila i campi a sinistra per registrare un docente o ripristina i filtri."
        ));

        tabellaDocenti.setRowFactory(tv -> {
            TableRow<Docente> row = new TableRow<>();
            ContextMenu menu = new ContextMenu();

            MenuItem itemDettaglio = new MenuItem("Mostra dettaglio prenotazioni");
            itemDettaglio.setOnAction(e -> {
                if (!row.isEmpty()) {
                    mostraFinestraPrenotazioniDocente(row.getItem());
                }
            });

            MenuItem itemFiltra = new MenuItem("Filtra in Gestione prenotazioni");
            itemFiltra.setOnAction(e -> {
                if (!row.isEmpty() && mainController != null) {
                    mainController.apriPrenotazioniFiltratePerDocente(row.getItem());
                }
            });

            MenuItem itemPrenota = new MenuItem("Prenota per questo docente");
            itemPrenota.setOnAction(e -> {
                if (!row.isEmpty() && mainController != null) {
                    mainController.preparaNuovaPrenotazionePerDocente(row.getItem());
                }
            });

            MenuItem itemElimina = new MenuItem("Elimina docente selezionato");
            itemElimina.setOnAction(e -> {
                if (!row.isEmpty()) {
                    tabellaDocenti.getSelectionModel().select(row.getItem());
                    handleEliminaDocente();
                }
            });

            menu.getItems().addAll(
                    itemDettaglio,
                    itemFiltra,
                    itemPrenota,
                    new SeparatorMenuItem(),
                    itemElimina
            );
            row.contextMenuProperty().bind(
                    Bindings.when(row.emptyProperty()).then((ContextMenu) null).otherwise(menu)
            );
            return row;
        });

        colCognomeDocente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getCognome() != null ? c.getValue().getCognome() : ""));
        colCognomeDocente.setCellFactory(col -> new TableCell<Docente, String>() {
            @Override
            protected void updateItem(String cognome, boolean empty) {
                super.updateItem(cognome, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Docente doc = getTableView().getItems().get(getIndex());
                setAlignment(Pos.CENTER_LEFT);
                setGraphic(UiIcons.creaCellaDocenteConAvatar(doc, cognome));
                setText(null);
            }
        });

        colNomeDocente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getNome() != null ? c.getValue().getNome() : ""));
        colEmailDocente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getEmail() != null ? c.getValue().getEmail() : ""));
        colEmailDocente.setCellFactory(col -> new TableCell<Docente, String>() {
            private final Label lblEmail = new Label();

            {
                lblEmail.getStyleClass().add("cell-muted-text");
            }

            @Override
            protected void updateItem(String email, boolean empty) {
                super.updateItem(email, empty);
                if (empty || email == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                lblEmail.setText(email);
                setAlignment(Pos.CENTER_LEFT);
                setGraphic(lblEmail);
                setText(null);
            }
        });

        colPrenotazioniDocente.setCellValueFactory(c -> {
            int n = contaPrenotazioni(c.getValue());
            return new SimpleStringProperty(String.valueOf(n));
        });

        colPrenotazioniDocente.setCellFactory(colonna -> new TableCell<Docente, String>() {
            private final Button btnContatore = new Button();

            {
                btnContatore.setOnAction(evento -> {
                    if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                        Docente doc = getTableView().getItems().get(getIndex());
                        mostraFinestraPrenotazioniDocente(doc);
                    }
                });
            }

            @Override
            protected void updateItem(String valore, boolean empty) {
                super.updateItem(valore, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Docente doc = getTableView().getItems().get(getIndex());
                int conteggio = contaPrenotazioni(doc);
                String etichetta = (conteggio == 1)
                        ? "1 prenotazione"
                        : conteggio + " prenotazioni";
                btnContatore.setText(etichetta);
                btnContatore.getStyleClass().removeAll("btn-badge-count", "btn-badge-zero");
                btnContatore.getStyleClass().add(conteggio > 0 ? "btn-badge-count" : "btn-badge-zero");
                setAlignment(Pos.CENTER_LEFT);
                setGraphic(btnContatore);
                setText(null);
            }
        });

        tabellaDocenti.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, sel) -> popolaCampiDocente(sel));
    }

    /**
     * @brief Restituisce il numero di prenotazioni associate al docente indicato.
     *
     * @param docente docente da verificare
     * @return numero di prenotazioni registrate per il docente
     */
    private int contaPrenotazioni(Docente docente) {
        if (docente == null || mainController == null || mainController.getGestore() == null) {
            return 0;
        }
        return mainController.getGestore().contaPrenotazioniDocente(docente);
    }

    /**
     * @brief Apre una finestra con l'elenco dettagliato delle prenotazioni del docente selezionato.
     *
     * @param docente docente di cui mostrare le prenotazioni
     */
    private void mostraFinestraPrenotazioniDocente(Docente docente) {
        if (docente == null || mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }

        List<Prenotazione> lista = mainController.getGestore().filtraPrenotazioni(null, docente);

        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        if (mainController.getStage() != null) {
            popup.initOwner(mainController.getStage());
        }
        popup.setTitle("Prenotazioni di " + docente.getCognome() + " " + docente.getNome());
        popup.setMinWidth(660.0);
        popup.setMinHeight(380.0);

        Label lblTitolo = new Label("Prenotazioni di " + docente.getCognome() + " " + docente.getNome());
        lblTitolo.getStyleClass().add("header-title");

        Label lblSub = new Label(docente.getEmail());
        lblSub.getStyleClass().add("header-subtitle");

        VBox boxTitolo = new VBox(2.0, lblTitolo, lblSub);

        Label lblTotale = new Label("Totale: " + lista.size());
        lblTotale.getStyleClass().add(lista.isEmpty() ? "badge-non-salvato" : "badge-salvato");

        Region spacerHeader = new Region();
        HBox.setHgrow(spacerHeader, Priority.ALWAYS);

        HBox header = new HBox(12.0, boxTitolo, spacerHeader, lblTotale);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header-bar");

        TableView<Prenotazione> tabellaDettaglio = new TableView<>();
        tabellaDettaglio.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        Label emptyLabel = new Label("Nessuna prenotazione registrata per questo docente.");
        emptyLabel.getStyleClass().add("placeholder-label");
        tabellaDettaglio.setPlaceholder(emptyLabel);

        TableColumn<Prenotazione, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getData() != null ? c.getValue().getData().format(Prenotazione.FORMATO_DATA_IT) : ""));

        TableColumn<Prenotazione, String> colOrario = new TableColumn<>("Orario");
        colOrario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getOraInizio() + " - " + c.getValue().getOraFine()));

        TableColumn<Prenotazione, String> colAula = new TableColumn<>("Aula");
        colAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAula().getCodice() + " - " + c.getValue().getAula().getNome()
                + " (" + c.getValue().getAula().getEdificio() + ")"));

        TableColumn<Prenotazione, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoAttivita().name()));

        TableColumn<Prenotazione, String> colAttivita = new TableColumn<>("Denominazione");
        colAttivita.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDenominazione()));

        TableColumn<Prenotazione, String> colSerie = new TableColumn<>("Fine ricorrenza");
        colSerie.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isRicorrente() && c.getValue().getDataFineRicorrenza() != null
                        ? c.getValue().getDataFineRicorrenza().format(Prenotazione.FORMATO_DATA_IT)
                        : "-"));

        tabellaDettaglio.getColumns().add(colData);
        tabellaDettaglio.getColumns().add(colOrario);
        tabellaDettaglio.getColumns().add(colAula);
        tabellaDettaglio.getColumns().add(colTipo);
        tabellaDettaglio.getColumns().add(colAttivita);
        tabellaDettaglio.getColumns().add(colSerie);
        tabellaDettaglio.setItems(FXCollections.observableArrayList(lista));
        VBox.setVgrow(tabellaDettaglio, Priority.ALWAYS);

        Button btnVaiScheda = new Button("Filtra in Gestione prenotazioni");
        btnVaiScheda.getStyleClass().add("btn-secondary");
        btnVaiScheda.setDisable(lista.isEmpty());
        btnVaiScheda.setOnAction(e -> {
            popup.close();
            mainController.apriPrenotazioniFiltratePerDocente(docente);
        });

        Button btnChiudi = new Button("Chiudi");
        btnChiudi.getStyleClass().add("btn-primary");
        btnChiudi.setOnAction(e -> popup.close());

        Region spacerFooter = new Region();
        HBox.setHgrow(spacerFooter, Priority.ALWAYS);

        HBox footer = new HBox(10.0, btnVaiScheda, spacerFooter, btnChiudi);
        footer.setAlignment(Pos.CENTER_RIGHT);

        VBox centro = new VBox(12.0, tabellaDettaglio, footer);
        centro.setPadding(new Insets(14.0));
        centro.getStyleClass().add("section-pane");

        BorderPane root = new BorderPane();
        if (mainController.isTemaScuro()) {
            root.getStyleClass().add("theme-dark");
        }
        root.setTop(header);
        root.setCenter(centro);

        Scene scenaPopup = new Scene(root, 760.0, 430.0);
        URL cssUrl = getClass().getResource("/it/unisa/diem/oop/progetto/gui/style.css");
        if (cssUrl != null) {
            scenaPopup.getStylesheets().add(cssUrl.toExternalForm());
        }
        popup.setScene(scenaPopup);
        popup.showAndWait();
    }

    /**
     * @brief Inizializza il selettore dei criteri di ordinamento dei docenti.
     */
    private void configuraOrdinamentoDocenti() {
        if (cmbOrdineDocenti != null) {
            cmbOrdineDocenti.setItems(FXCollections.observableArrayList(
                    ORDINE_COGNOME,
                    ORDINE_NOME,
                    ORDINE_EMAIL,
                    ORDINE_PRENOTAZIONI
            ));
            cmbOrdineDocenti.setValue(ORDINE_COGNOME);
        }
    }

    /**
     * @brief Restituisce il comparatore di ordinamento corrispondente al criterio selezionato.
     *
     * @return comparatore per oggetti Docente
     */
    private Comparator<Docente> getComparatoreCorrente() {
        String criterio = (cmbOrdineDocenti != null && cmbOrdineDocenti.getValue() != null)
                ? cmbOrdineDocenti.getValue()
                : ORDINE_COGNOME;
        switch (criterio) {
            case ORDINE_NOME:
                return Comparator.comparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER);
            case ORDINE_EMAIL:
                return Comparator.comparing(Docente::getEmail, String.CASE_INSENSITIVE_ORDER);
            case ORDINE_PRENOTAZIONI:
                return Comparator.<Docente>comparingInt(this::contaPrenotazioni).reversed()
                        .thenComparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER);
            case ORDINE_COGNOME:
            default:
                return Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER);
        }
    }

    /**
     * @brief Popola i campi del modulo con i dati del docente selezionato in tabella.
     *
     * @param sel docente selezionato
     */
    private void popolaCampiDocente(Docente sel) {
        if (sel != null) {
            txtEmailDocente.setText(sel.getEmail() != null ? sel.getEmail() : "");
            txtNomeDocente.setText(sel.getNome() != null ? sel.getNome() : "");
            txtCognomeDocente.setText(sel.getCognome() != null ? sel.getCognome() : "");
        }
    }

    /**
     * @brief Svuota tutti i campi di input del modulo docente.
     */
    private void pulisciCampiInput() {
        txtEmailDocente.clear();
        txtNomeDocente.clear();
        txtCognomeDocente.clear();
    }

    /**
     * @brief Aggiorna la tabella dei docenti e i relativi contatori di prenotazioni preservando la selezione.
     *
     * @param docenti elenco aggiornato dei docenti
     */
    public void aggiornaTabellaDocenti(List<Docente> docenti) {
        Docente docenteSelezionatoTabella = tabellaDocenti.getSelectionModel().getSelectedItem();
        String emailSelezionata = docenteSelezionatoTabella != null ? docenteSelezionatoTabella.getEmail() : null;

        List<Docente> ordinati = new ArrayList<>(docenti);
        ordinati.sort(getComparatoreCorrente());

        tabellaDocenti.setItems(FXCollections.observableArrayList(ordinati));
        tabellaDocenti.refresh();
        aggiornaConteggioDocenti(ordinati.size());

        if (emailSelezionata != null) {
            for (Docente d : ordinati) {
                if (d.getEmail() != null && emailSelezionata.equalsIgnoreCase(d.getEmail())) {
                    tabellaDocenti.getSelectionModel().select(d);
                    popolaCampiDocente(d);
                    break;
                }
            }
        }
    }

    /**
     * @brief Riordina i docenti visualizzati in tabella al cambio del criterio di ordinamento.
     */
    @FXML
    private void handleCambiaOrdineDocenti() {
        if (tabellaDocenti == null || tabellaDocenti.getItems() == null) {
            return;
        }
        List<Docente> correnti = new ArrayList<>(tabellaDocenti.getItems());
        correnti.sort(getComparatoreCorrente());
        tabellaDocenti.setItems(FXCollections.observableArrayList(correnti));
        tabellaDocenti.refresh();
    }

    /**
     * @brief Gestisce l'inserimento di un nuovo docente nell'archivio.
     */
    @FXML
    private void handleAggiungiDocente() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        try {
            Docente docente = new Docente(
                    txtEmailDocente.getText(),
                    txtNomeDocente.getText(),
                    txtCognomeDocente.getText()
            );
            mainController.getGestore().aggiungiDocente(docente);
            pulisciCampiInput();
            mainController.aggiornaTutto();
            mainController.mostraInfo("Inserimento completato", "Nuovo docente registrato con successo nell'archivio.");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore inserimento docente", e.getMessage());
        }
    }

    /**
     * @brief Gestisce la modifica dei dati anagrafici ed e-mail del docente selezionato.
     */
    @FXML
    private void handleModificaDocente() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        Docente selezionato = tabellaDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mainController.mostraErrore("Nessuna selezione", "Seleziona dalla tabella il docente da modificare.");
            return;
        }
        try {
            String nuovaEmail = txtEmailDocente.getText();
            mainController.getGestore().modificaDocente(
                    selezionato.getEmail(),
                    nuovaEmail,
                    txtNomeDocente.getText(),
                    txtCognomeDocente.getText()
            );
            mainController.aggiornaTutto();
            for (Docente d : tabellaDocenti.getItems()) {
                if (d.getEmail().equalsIgnoreCase(nuovaEmail.trim())) {
                    tabellaDocenti.getSelectionModel().select(d);
                    break;
                }
            }
            mainController.mostraInfo("Modifica completata", "I dati del docente sono stati aggiornati correttamente.");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore modifica docente", e.getMessage());
        }
    }

    /**
     * @brief Gestisce l'eliminazione del docente selezionato e delle relative prenotazioni previa conferma.
     */
    @FXML
    private void handleEliminaDocente() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        Docente selezionato = tabellaDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mainController.mostraErrore("Nessuna selezione", "Seleziona dalla tabella il docente da eliminare.");
            return;
        }

        int numPrenotazioni = contaPrenotazioni(selezionato);
        String avvisoCascata = (numPrenotazioni > 0)
                ? "\n\nATTENZIONE: verranno eliminate automaticamente anche le " + numPrenotazioni
                  + " prenotazioni associate a questo docente."
                : "\n\n(Verranno eliminate anche eventuali prenotazioni associate.)";

        boolean confermato = mainController.chiediConferma(
                "Conferma cancellazione docente",
                "Vuoi confermare l'eliminazione del docente:\n"
                + selezionato.getCognome() + " " + selezionato.getNome() + " (" + selezionato.getEmail() + ")?"
                + avvisoCascata
        );
        if (!confermato) {
            return;
        }

        try {
            mainController.getGestore().rimuoviDocente(selezionato.getEmail());
            tabellaDocenti.getSelectionModel().clearSelection();
            pulisciCampiInput();
            mainController.aggiornaTutto();
            mainController.mostraInfo("Cancellazione completata", "Il docente e le relative prenotazioni sono stati rimossi dall'archivio.");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore eliminazione docente", e.getMessage());
        }
    }

    /**
     * @brief Collega il filtro istantaneo durante la digitazione nei campi di ricerca dei docenti.
     */
    private void configuraRicercaLiveDocenti() {
        if (txtFiltroNomeDocente != null) {
            txtFiltroNomeDocente.textProperty().addListener((obs, oldVal, newVal) -> eseguiRicercaDocenti(false));
        }
        if (txtFiltroCognomeDocente != null) {
            txtFiltroCognomeDocente.textProperty().addListener((obs, oldVal, newVal) -> eseguiRicercaDocenti(false));
        }
        if (txtFiltroEmailDocente != null) {
            txtFiltroEmailDocente.textProperty().addListener((obs, oldVal, newVal) -> eseguiRicercaDocenti(false));
        }
    }

    /**
     * @brief Applica i filtri correnti ai docenti in archivio, mostrando facoltativamente un avviso se vuoto.
     *
     * @param mostraAvvisoSeVuoto {@code true} per mostrare un dialogo informativo quando nessun docente corrisponde
     */
    private void eseguiRicercaDocenti(boolean mostraAvvisoSeVuoto) {
        if (mainController == null || mainController.getGestore() == null) {
            return;
        }
        List<Docente> filtrati = mainController.getGestore().cercaDocenti(
                txtFiltroNomeDocente.getText(),
                txtFiltroCognomeDocente.getText(),
                txtFiltroEmailDocente.getText()
        );
        filtrati.sort(getComparatoreCorrente());
        tabellaDocenti.setItems(FXCollections.observableArrayList(filtrati));
        tabellaDocenti.refresh();
        aggiornaConteggioDocenti(filtrati.size());
        if (mostraAvvisoSeVuoto && filtrati.isEmpty()) {
            mainController.mostraInfo("Ricerca docenti", "Non sono stati trovati docenti corrispondenti ai criteri specificati.");
        }
    }

    /**
     * @brief Aggiorna il contatore dei docenti visualizzati nella toolbar.
     *
     * @param totale numero di docenti attualmente mostrati in tabella
     */
    private void aggiornaConteggioDocenti(int totale) {
        if (lblConteggioDocenti != null) {
            lblConteggioDocenti.setText(totale == 1 ? "1 docente" : totale + " docenti");
        }
    }

    /**
     * @brief Esegue la ricerca filtrata dei docenti per nome, cognome ed e-mail.
     */
    @FXML
    private void handleCercaDocenti() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        eseguiRicercaDocenti(true);
    }

    /**
     * @brief Ripristina i filtri di ricerca dei docenti mostrando l'elenco completo.
     */
    @FXML
    private void handleResetFiltroDocenti() {
        txtFiltroNomeDocente.clear();
        txtFiltroCognomeDocente.clear();
        txtFiltroEmailDocente.clear();
        if (mainController != null) {
            mainController.aggiornaTutto();
        }
    }

    /**
     * @brief Deseleziona la riga corrente e svuota i campi del modulo docente.
     */
    @FXML
    private void handlePulisciCampiDocente() {
        tabellaDocenti.getSelectionModel().clearSelection();
        pulisciCampiInput();
    }
}
