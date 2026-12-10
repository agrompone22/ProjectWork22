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
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 * @class PrenotazioniController
 * @brief Gestisce inserimento singolo/periodico, ricerca aule libere, filtro ed eliminazione delle prenotazioni (RF3.0-RF3.9).
 *
 * @author Gruppo 22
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
        configuraFormatoDateItaliano();
        configuraTabellaPrenotazioni();
        configuraControlliDataERicorrenza();
        configuraComboBox();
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
     * @brief Applica il formato data italiano (gg/mm/aaaa) a tutti i DatePicker della vista.
     */
    private void configuraFormatoDateItaliano() {
        applicaConvertitoreItaliano(dpDataPren);
        applicaConvertitoreItaliano(dpFineRicorrenza);
        applicaConvertitoreItaliano(dpDataEliminaSerie);
    }

    /**
     * @brief Configura un singolo DatePicker per accettare e formattare date in formato italiano.
     *
     * @param datePicker controllo DatePicker da configurare
     */
    private void applicaConvertitoreItaliano(DatePicker datePicker) {
        if (datePicker == null) {
            return;
        }
        datePicker.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return (date != null) ? date.format(Prenotazione.FORMATO_DATA_IT) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                if (string == null || string.trim().isEmpty()) {
                    return null;
                }
                String pulita = string.trim();
                try {
                    return LocalDate.parse(pulita, Prenotazione.FORMATO_DATA_IT);
                } catch (DateTimeParseException ex) {
                    return LocalDate.parse(pulita, FORMATO_INPUT_FLESSIBILE);
                }
            }
        });
    }

    /**
     * @brief Formatta una data secondo lo standard italiano gg/mm/aaaa.
     *
     * @param data data da formattare
     * @return data formattata oppure "-" se nulla
     */
    private String formattaData(LocalDate data) {
        return data != null ? data.format(Prenotazione.FORMATO_DATA_IT) : "-";
    }

    /**
     * @brief Inizializza i valori predefiniti dei DatePicker e il vincolo di attivazione della fine ricorrenza.
     */
    private void configuraControlliDataERicorrenza() {
        if (dpDataPren != null && dpDataPren.getValue() == null) {
            dpDataPren.setValue(LocalDate.now());
        }
        if (dpDataEliminaSerie != null) {
            dpDataEliminaSerie.setValue(LocalDate.now());
        }
        if (dpFineRicorrenza != null && chkRicorrente != null) {
            dpFineRicorrenza.setDisable(!chkRicorrente.isSelected());
            chkRicorrente.selectedProperty().addListener((obs, oldVal, selezionato) -> {
                dpFineRicorrenza.setDisable(!selezionato);
                if (!selezionato) {
                    dpFineRicorrenza.setValue(null);
                }
            });
        }
    }

    /**
     * @brief Configura colonne, badge stilizzati e listener di selezione della tabella prenotazioni.
     */
    private void configuraTabellaPrenotazioni() {
        Label placeholder = new Label("Nessuna prenotazione presente nell'archivio.");
        placeholder.getStyleClass().add("placeholder-label");
        tabellaPrenotazioni.setPlaceholder(placeholder);

        colDataPren.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getData() != null
                        ? c.getValue().getData().format(Prenotazione.FORMATO_DATA_IT) : ""));

        colOraPren.setCellValueFactory(c -> {
            Prenotazione p = c.getValue();
            if (p == null || p.getOraInizio() == null || p.getOraFine() == null) {
                return new SimpleStringProperty("");
            }
            return new SimpleStringProperty(p.getOraInizio() + " - " + p.getOraFine());
        });

        colAulaPren.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getAula() != null ? c.getValue().getAula().getCodice() : ""));
        colAulaPren.setCellFactory(col -> creaCellaBadge("cell-room-tag", Pos.CENTER));

        colTipoPren.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getTipoAttivita() != null
                        ? c.getValue().getTipoAttivita().name() : ""));
        colTipoPren.setCellFactory(col -> new TableCell<Prenotazione, String>() {
            private final Label chip = new Label();

            @Override
            protected void updateItem(String tipo, boolean empty) {
                super.updateItem(tipo, empty);
                if (empty || tipo == null || tipo.isEmpty()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                chip.setText(tipo);
                chip.getStyleClass().removeAll("chip-lezione", "chip-esame", "chip-seminario", "chip-altro");
                chip.getStyleClass().add(classeStilePerTipo(tipo));
                setAlignment(Pos.CENTER);
                setGraphic(chip);
                setText(null);
            }
        });

        colDenomPren.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getDenominazione() != null
                        ? c.getValue().getDenominazione() : ""));

        colDocentePren.setCellValueFactory(c -> {
            Prenotazione p = c.getValue();
            if (p == null || p.getDocente() == null) {
                return new SimpleStringProperty("");
            }
            return new SimpleStringProperty(
                    p.getDocente().getCognome() + " " + p.getDocente().getNome()
            );
        });

        colRicPren.setCellValueFactory(c -> {
            Prenotazione p = c.getValue();
            if (p == null || !p.isRicorrente() || p.getDataFineRicorrenza() == null) {
                return new SimpleStringProperty("-");
            }
            return new SimpleStringProperty(p.getDataFineRicorrenza().format(Prenotazione.FORMATO_DATA_IT));
        });

        tabellaPrenotazioni.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, sel) -> {
            if (sel != null) {
                if (lblSelezionePren != null) {
                    lblSelezionePren.setText("Selezionata: " + sel.getAula().getCodice()
                            + " • " + formattaData(sel.getData()) + " (" + sel.getOraInizio() + "-" + sel.getOraFine() + ")");
                }
                if (sel.isRicorrente() && dpDataEliminaSerie != null) {
                    LocalDate oggi = LocalDate.now();
                    dpDataEliminaSerie.setValue(sel.getData().isBefore(oggi) ? oggi : sel.getData());
                }
            } else if (lblSelezionePren != null) {
                lblSelezionePren.setText("Nessuna prenotazione selezionata");
            }
        });
    }

    /**
     * @brief Crea una cella personalizzata con etichetta badge CSS per la tabella prenotazioni.
     *
     * @param styleClass   classe CSS da applicare al badge
     * @param allineamento allineamento della cella
     * @return istanza di TableCell configurata
     */
    private TableCell<Prenotazione, String> creaCellaBadge(final String styleClass, final Pos allineamento) {
        return new TableCell<Prenotazione, String>() {
            private final Label lbl = new Label();

            @Override
            protected void updateItem(String valore, boolean empty) {
                super.updateItem(valore, empty);
                if (empty || valore == null || valore.isEmpty()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                lbl.setText(valore);
                if (!lbl.getStyleClass().contains(styleClass)) {
                    lbl.getStyleClass().add(styleClass);
                }
                setAlignment(allineamento);
                setGraphic(lbl);
                setText(null);
            }
        };
    }

    /**
     * @brief Restituisce la classe CSS associata alla tipologia di attività.
     *
     * @param tipo nome della tipologia di attività
     * @return nome della classe CSS del chip
     */
    static String classeStilePerTipo(String tipo) {
        if ("ESAME".equalsIgnoreCase(tipo)) {
            return "chip-esame";
        }
        if ("SEMINARIO".equalsIgnoreCase(tipo)) {
            return "chip-seminario";
        }
        if ("ALTRO".equalsIgnoreCase(tipo)) {
            return "chip-altro";
        }
        return "chip-lezione";
    }

    /**
     * @brief Configura i convertitori testuali e i valori iniziali dei ComboBox di aula, docente e attività.
     */
    private void configuraComboBox() {
        cmbTipoAttivita.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        cmbTipoAttivita.setValue(TipoAttivita.LEZIONE);

        StringConverter<Aula> aulaConverter = new StringConverter<Aula>() {
            @Override
            public String toString(Aula a) {
                return a == null ? "" : a.getCodice() + " - " + a.getNome() + " (" + a.getCapienza() + " posti)";
            }

            @Override
            public Aula fromString(String s) {
                return null;
            }
        };
        cmbAulaPren.setConverter(aulaConverter);
        cmbFiltroAula.setConverter(aulaConverter);

        StringConverter<Docente> docenteConverter = new StringConverter<Docente>() {
            @Override
            public String toString(Docente d) {
                return d == null ? "" : d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")";
            }

            @Override
            public Docente fromString(String s) {
                return null;
            }
        };
        cmbDocentePren.setConverter(docenteConverter);
        cmbFiltroDocente.setConverter(docenteConverter);
    }

    /**
     * @brief Aggiorna tabella prenotazioni e selettori preservando le selezioni correnti nei ComboBox.
     *
     * @param aule         elenco aggiornato delle aule
     * @param docenti      elenco aggiornato dei docenti
     * @param prenotazioni elenco aggiornato delle prenotazioni
     */
    public void aggiornaPrenotazioni(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
        Aula aulaSelezionataPren = cmbAulaPren.getValue();
        Aula aulaSelezionataFiltro = cmbFiltroAula.getValue();
        Docente docenteSelezionatoPren = cmbDocentePren.getValue();
        Docente docenteSelezionatoFiltro = cmbFiltroDocente.getValue();

        tabellaPrenotazioni.setItems(FXCollections.observableArrayList(prenotazioni));
        tabellaPrenotazioni.refresh();

        cmbAulaPren.setItems(FXCollections.observableArrayList(aule));
        cmbFiltroAula.setItems(FXCollections.observableArrayList(aule));
        cmbDocentePren.setItems(FXCollections.observableArrayList(docenti));
        cmbFiltroDocente.setItems(FXCollections.observableArrayList(docenti));

        cmbAulaPren.setValue(aule.contains(aulaSelezionataPren) ? aulaSelezionataPren : null);
        cmbFiltroAula.setValue(aule.contains(aulaSelezionataFiltro) ? aulaSelezionataFiltro : null);
        cmbDocentePren.setValue(docenti.contains(docenteSelezionatoPren) ? docenteSelezionatoPren : null);
        cmbFiltroDocente.setValue(docenti.contains(docenteSelezionatoFiltro) ? docenteSelezionatoFiltro : null);
    }

    /**
     * @brief Imposta ed esegue direttamente il filtro della tabella prenotazioni per uno specifico docente.
     *
     * @param docente docente su cui filtrare le prenotazioni
     */
    public void applicaFiltroDocente(Docente docente) {
        cmbFiltroAula.setValue(null);
        cmbFiltroDocente.setValue(docente);
        if (mainController != null && mainController.getGestore() != null) {
            List<Prenotazione> filtrate = mainController.getGestore().filtraPrenotazioni(null, docente);
            tabellaPrenotazioni.setItems(FXCollections.observableArrayList(filtrate));
            tabellaPrenotazioni.refresh();
        }
    }

    /**
     * @brief Legge e converte la data inserita o selezionata in un controllo DatePicker.
     *
     * @param picker    controllo DatePicker da leggere
     * @param nomeCampo nome descrittivo del campo per eventuali messaggi d'errore
     * @return oggetto LocalDate letto, oppure null se vuoto
     * @throws IllegalArgumentException se il testo digitato non rispetta il formato gg/mm/aaaa
     */
    private LocalDate leggiDataDaPicker(DatePicker picker, String nomeCampo) {
        if (picker == null) {
            return null;
        }
        if (picker.getEditor() != null) {
            String testoEditor = picker.getEditor().getText();
            if (testoEditor == null || testoEditor.trim().isEmpty()) {
                picker.setValue(null);
                return null;
            }
            try {
                LocalDate convertita = picker.getConverter().fromString(testoEditor);
                picker.setValue(convertita);
                return convertita;
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(
                        "Formato data non valido per \"" + nomeCampo + "\": usa gg/mm/aaaa (es. 15/12/2026)."
                );
            }
        }
        return picker.getValue();
    }

    /**
     * @brief Verifica e mostra in una finestra modale le aule libere per data e fascia oraria indicate.
     */
    @FXML
    private void handleCercaAuleDisponibili() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        try {
            LocalDate data = leggiDataDaPicker(dpDataPren, "Data");
            String testoInizio = txtOraInizio.getText().trim();
            String testoFine = txtOraFine.getText().trim();
            if (data == null || testoInizio.isEmpty() || testoFine.isEmpty()) {
                throw new IllegalArgumentException(
                        "Inserisci data (gg/mm/aaaa), ora di inizio e ora di fine per verificare la disponibilità."
                );
            }
            LocalTime inizio = LocalTime.parse(testoInizio);
            LocalTime fine = LocalTime.parse(testoFine);
            List<Aula> libere = mainController.getGestore().cercaAuleDisponibili(data, inizio, fine);

            mostraFinestraAuleLibere(data, inizio, fine, libere);
        } catch (DateTimeParseException e) {
            mainController.mostraErrore("Formato orario non valido", "Usa il formato HH:mm (es. 09:00 o 11:30).");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore ricerca disponibilità", e.getMessage());
        }
    }

    /**
     * @brief Visualizza una finestra modale con la tabella delle aule disponibili e pulsante di selezione rapida.
     *
     * @param data   data richiesta
     * @param inizio ora di inizio richiesta
     * @param fine   ora di fine richiesta
     * @param libere elenco delle aule disponibili
     */
    private void mostraFinestraAuleLibere(LocalDate data, LocalTime inizio, LocalTime fine, List<Aula> libere) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL);
        if (mainController.getStage() != null) {
            modal.initOwner(mainController.getStage());
        }
        modal.setTitle("Aule disponibili il " + formattaData(data));
        modal.setMinWidth(620.0);
        modal.setMinHeight(360.0);

        Label lblTitolo = new Label("Aule libere il " + formattaData(data) + " (" + inizio + " - " + fine + ")");
        lblTitolo.getStyleClass().add("header-title");

        Label lblCount = new Label(libere.size() + " disponibili");
        lblCount.getStyleClass().add(libere.isEmpty() ? "badge-non-salvato" : "badge-salvato");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(12.0, lblTitolo, spacer, lblCount);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header-bar");

        TableView<Aula> tabLibere = new TableView<>();
        tabLibere.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        Label empty = new Label("Nessuna aula disponibile per la data e la fascia oraria indicate.");
        empty.getStyleClass().add("placeholder-label");
        tabLibere.setPlaceholder(empty);

        TableColumn<Aula, String> cCod = new TableColumn<>("Codice");
        cCod.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));

        TableColumn<Aula, String> cNome = new TableColumn<>("Nome");
        cNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));

        TableColumn<Aula, String> cEdif = new TableColumn<>("Edificio");
        cEdif.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEdificio()));

        TableColumn<Aula, String> cPiano = new TableColumn<>("Piano");
        cPiano.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getPiano())));

        TableColumn<Aula, String> cCap = new TableColumn<>("Capienza");
        cCap.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCapienza() + " posti"));

        TableColumn<Aula, String> cUsa = new TableColumn<>("Azione");
        cUsa.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        cUsa.setCellFactory(col -> new TableCell<Aula, String>() {
            private final Button btnScegli = new Button("Seleziona");

            {
                btnScegli.getStyleClass().add("btn-badge-count");
                btnScegli.setOnAction(e -> {
                    if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                        Aula scelta = getTableView().getItems().get(getIndex());
                        cmbAulaPren.setValue(scelta);
                        modal.close();
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setAlignment(Pos.CENTER);
                    setGraphic(btnScegli);
                }
            }
        });

        tabLibere.getColumns().add(cCod);
        tabLibere.getColumns().add(cNome);
        tabLibere.getColumns().add(cEdif);
        tabLibere.getColumns().add(cPiano);
        tabLibere.getColumns().add(cCap);
        tabLibere.getColumns().add(cUsa);
        tabLibere.setItems(FXCollections.observableArrayList(libere));
        VBox.setVgrow(tabLibere, Priority.ALWAYS);

        Button btnChiudi = new Button("Chiudi");
        btnChiudi.getStyleClass().add("btn-primary");
        btnChiudi.setOnAction(e -> modal.close());

        HBox footer = new HBox(btnChiudi);
        footer.setAlignment(Pos.CENTER_RIGHT);

        VBox content = new VBox(12.0, tabLibere, footer);
        content.setPadding(new Insets(14.0));
        content.getStyleClass().add("section-pane");

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(content);

        Scene scene = new Scene(root, 700.0, 410.0);
        URL cssUrl = getClass().getResource("/it/unisa/diem/oop/progetto/gui/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        modal.setScene(scene);
        modal.showAndWait();
    }

    /**
     * @brief Gestisce la registrazione di una nuova prenotazione singola o periodica settimanale.
     */
    @FXML
    private void handleAggiungiPrenotazione() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        try {
            Aula aula = cmbAulaPren.getValue();
            Docente docente = cmbDocentePren.getValue();
            TipoAttivita tipo = cmbTipoAttivita.getValue();
            LocalDate data = leggiDataDaPicker(dpDataPren, "Data");
            String testoInizio = txtOraInizio.getText().trim();
            String testoFine = txtOraFine.getText().trim();

            if (testoInizio.isEmpty() || testoFine.isEmpty()) {
                throw new IllegalArgumentException("Specifica sia l'ora di inizio sia l'ora di fine (formato HH:mm).");
            }
            LocalTime inizio = LocalTime.parse(testoInizio);
            LocalTime fine = LocalTime.parse(testoFine);

            Prenotazione p;
            boolean ricorrente = chkRicorrente != null && chkRicorrente.isSelected();
            if (ricorrente) {
                LocalDate fineRic = leggiDataDaPicker(dpFineRicorrenza, "Data fine ricorrenza");
                if (fineRic == null) {
                    throw new IllegalArgumentException(
                            "Specifica la data di fine ricorrenza (gg/mm/aaaa) per la prenotazione settimanale."
                    );
                }
                p = new Prenotazione(
                        aula, docente, tipo, txtDenominazionePren.getText(),
                        data, inizio, fine, fineRic
                );
            } else {
                p = new Prenotazione(
                        aula, docente, tipo, txtDenominazionePren.getText(),
                        data, inizio, fine
                );
            }

            mainController.getGestore().aggiungiPrenotazione(p);
            txtDenominazionePren.clear();
            mainController.aggiornaTutto();
            mainController.mostraInfo(
                    "Prenotazione registrata",
                    ricorrente
                            ? "La serie di prenotazioni periodiche è stata registrata correttamente."
                            : "La prenotazione singola è stata registrata correttamente."
            );
        } catch (DateTimeParseException e) {
            mainController.mostraErrore("Formato orario non valido", "Usa il formato HH:mm (es. 08:30 o 10:30).");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore inserimento prenotazione", e.getMessage());
        }
    }

    /**
     * @brief Gestisce l'eliminazione della singola prenotazione selezionata in tabella previa conferma.
     */
    @FXML
    private void handleEliminaPrenotazioneSingola() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        Prenotazione sel = tabellaPrenotazioni.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mainController.mostraErrore("Nessuna selezione", "Seleziona dalla tabella la prenotazione da eliminare.");
            return;
        }

        String dettagli = "Aula: " + sel.getAula().getCodice()
                + "\nDocente: " + sel.getDocente().getCognome() + " " + sel.getDocente().getNome()
                + "\nAttività: " + sel.getDenominazione() + " (" + sel.getTipoAttivita() + ")"
                + "\nData e orario: " + formattaData(sel.getData()) + " [" + sel.getOraInizio() + " - " + sel.getOraFine() + "]";

        boolean confermato = mainController.chiediConferma(
                "Conferma cancellazione prenotazione",
                "Vuoi eliminare questa singola prenotazione?\n\n" + dettagli
        );
        if (!confermato) {
            return;
        }

        try {
            mainController.getGestore().rimuoviPrenotazione(sel);
            mainController.aggiornaTutto();
            mainController.mostraInfo("Cancellazione completata", "La prenotazione selezionata è stata eliminata.");
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore eliminazione", e.getMessage());
        }
    }

    /**
     * @brief Gestisce la cancellazione delle occorrenze future di una serie ricorrente a partire da una data selezionata.
     */
    @FXML
    private void handleEliminaSerieRicorrente() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        Prenotazione sel = tabellaPrenotazioni.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mainController.mostraErrore(
                    "Nessuna selezione",
                    "Seleziona dalla tabella un'occorrenza appartenente alla serie ricorrente."
            );
            return;
        }
        if (!sel.isRicorrente()) {
            mainController.mostraErrore(
                    "Prenotazione non ricorrente",
                    "La prenotazione selezionata è singola. Usa «Elimina selezionata»."
            );
            return;
        }

        try {
            LocalDate daData = leggiDataDaPicker(dpDataEliminaSerie, "Data cancellazione serie");
            if (daData == null) {
                mainController.mostraErrore(
                        "Data mancante",
                        "Specifica la data (gg/mm/aaaa) a partire dalla quale cancellare le prenotazioni future."
                );
                return;
            }

            List<Prenotazione> future = mainController.getGestore().individuaOccorrenzeFutureSerie(sel, daData);
            if (future.isEmpty()) {
                mainController.mostraInfo(
                        "Nessuna prenotazione da cancellare",
                        "Non esistono occorrenze future appartenenti alla serie selezionata a partire dal " + formattaData(daData) + "."
                );
                return;
            }

            StringBuilder riepilogo = new StringBuilder();
            riepilogo.append("Verranno eliminate ").append(future.size())
                     .append(" occorrenze future della serie \"").append(sel.getDenominazione()).append("\"\n")
                     .append("Aula: ").append(sel.getAula().getCodice())
                     .append(" | Fascia: ").append(sel.getOraInizio()).append("-").append(sel.getOraFine())
                     .append("\n\nDate interessate:\n");
            for (Prenotazione p : future) {
                riepilogo.append("- ").append(formattaData(p.getData())).append("\n");
            }
            riepilogo.append("\nConfermi la cancellazione?");

            if (!mainController.chiediConferma("Riepilogo cancellazione serie futura", riepilogo.toString())) {
                return;
            }

            int rimosse = mainController.getGestore().rimuoviSerieRicorrenteDaData(sel, daData);
            mainController.aggiornaTutto();
            mainController.mostraInfo(
                    "Cancellazione serie completata",
                    "Sono state eliminate con successo " + rimosse + " prenotazioni future della serie."
            );
        } catch (RuntimeException e) {
            mainController.mostraErrore("Errore eliminazione serie", e.getMessage());
        }
    }

    /**
     * @brief Filtra la tabella delle prenotazioni in base all'aula e/o al docente selezionati.
     */
    @FXML
    private void handleFiltraPrenotazioni() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        List<Prenotazione> filtrate = mainController.getGestore().filtraPrenotazioni(
                cmbFiltroAula.getValue(),
                cmbFiltroDocente.getValue()
        );
        tabellaPrenotazioni.setItems(FXCollections.observableArrayList(filtrate));
        tabellaPrenotazioni.refresh();
        if (filtrate.isEmpty()) {
            mainController.mostraInfo(
                    "Filtro prenotazioni",
                    "Non sono state trovate prenotazioni corrispondenti al filtro selezionato."
            );
        }
    }

    /**
     * @brief Ripristina i filtri di aula e docente mostrando tutte le prenotazioni registrate.
     */
    @FXML
    private void handleResetFiltroPrenotazioni() {
        cmbFiltroAula.setValue(null);
        cmbFiltroDocente.setValue(null);
        if (mainController != null) {
            mainController.aggiornaTutto();
        }
    }
}