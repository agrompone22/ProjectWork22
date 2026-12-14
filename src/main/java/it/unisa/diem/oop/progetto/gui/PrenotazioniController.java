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
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DatePicker;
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
import javafx.util.StringConverter;

/**
 * @class PrenotazioniController
 * @brief Gestisce inserimento singolo/periodico, ricerca aule libere, filtro ed eliminazione delle prenotazioni (RF3.0-RF3.9).
 *
 * @author Gruppo 22
 */
public class PrenotazioniController implements Initializable {

    private enum FiltroRapido {
        TUTTE,
        OGGI,
        RICORRENTI
    }

    private static final String STILE_SEG_ATTIVO = "seg-btn-active";
    private static final String STILE_SLOT_IDLE = "slot-status-idle";
    private static final String STILE_SLOT_FREE = "slot-status-free";
    private static final String STILE_SLOT_BUSY = "slot-status-busy";
    private static final String STILE_SLOT_WARN = "slot-status-warn";
    private static final DateTimeFormatter FORMATO_INPUT_FLESSIBILE = DateTimeFormatter.ofPattern("d/M/yyyy");

    private MainViewController mainController;
    private FiltroRapido filtroRapidoCorrente = FiltroRapido.TUTTE;

    @FXML private Button btnQuickTutte;
    @FXML private Button btnQuickOggi;
    @FXML private Button btnQuickRicorrenti;
    @FXML private TextField txtCercaPrenotazione;
    @FXML private Label lblRiepilogoOre;
    @FXML private Label lblConteggioTabella;

    @FXML private ComboBox<Aula> cmbFiltroAula;
    @FXML private ComboBox<Docente> cmbFiltroDocente;

    @FXML private ComboBox<Aula> cmbAulaPren;
    @FXML private ComboBox<Docente> cmbDocentePren;
    @FXML private ComboBox<TipoAttivita> cmbTipoAttivita;
    @FXML private TextField txtDenominazionePren;
    @FXML private DatePicker dpDataPren;
    @FXML private TextField txtOraInizio;
    @FXML private TextField txtOraFine;
    @FXML private HBox boxStatoSlot;
    @FXML private Label lblStatoSlot;
    @FXML private CheckBox chkRicorrente;
    @FXML private VBox boxDataFineRicorrenza;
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
        configuraRicercaERadarLive();
    }

    /**
     * @brief Collega questo sotto-controller al controller principale.
     *
     * @param mainController istanza di MainViewController
     */
    public void setMainController(MainViewController mainController) {
        this.mainController = mainController;
        aggiornaStatoDisponibilitaLive();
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
            boolean attiva = chkRicorrente.isSelected();
            dpFineRicorrenza.setDisable(!attiva);
            if (boxDataFineRicorrenza != null) {
                boxDataFineRicorrenza.setVisible(attiva);
                boxDataFineRicorrenza.setManaged(attiva);
            }
            chkRicorrente.selectedProperty().addListener((obs, oldVal, selezionato) -> {
                dpFineRicorrenza.setDisable(!selezionato);
                if (boxDataFineRicorrenza != null) {
                    boxDataFineRicorrenza.setVisible(selezionato);
                    boxDataFineRicorrenza.setManaged(selezionato);
                }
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
        tabellaPrenotazioni.setPlaceholder(UiIcons.creaEmptyState(
                "icon-calendar",
                "Nessuna prenotazione trovata",
                "Compila il modulo a sinistra per inserire una prenotazione o modifica i filtri."
        ));

        tabellaPrenotazioni.setRowFactory(tv -> {
            TableRow<Prenotazione> row = new TableRow<>();
            ContextMenu menu = new ContextMenu();

            MenuItem itemUsaModello = new MenuItem("Usa come modello nel modulo");
            itemUsaModello.setOnAction(e -> {
                if (!row.isEmpty()) {
                    compilaModuloDaPrenotazione(row.getItem());
                }
            });

            MenuItem itemFiltraAula = new MenuItem("Filtra per questa aula");
            itemFiltraAula.setOnAction(e -> {
                if (!row.isEmpty() && row.getItem() != null) {
                    applicaFiltroAula(row.getItem().getAula());
                }
            });

            MenuItem itemFiltraDocente = new MenuItem("Filtra per questo docente");
            itemFiltraDocente.setOnAction(e -> {
                if (!row.isEmpty() && row.getItem() != null) {
                    applicaFiltroDocente(row.getItem().getDocente());
                }
            });

            MenuItem itemElimina = new MenuItem("Elimina prenotazione selezionata");
            itemElimina.setOnAction(e -> {
                if (!row.isEmpty()) {
                    tabellaPrenotazioni.getSelectionModel().select(row.getItem());
                    handleEliminaPrenotazioneSingola();
                }
            });

            menu.getItems().addAll(
                    itemUsaModello,
                    itemFiltraAula,
                    itemFiltraDocente,
                    new SeparatorMenuItem(),
                    itemElimina
            );
            row.contextMenuProperty().bind(
                    Bindings.when(row.emptyProperty()).then((ContextMenu) null).otherwise(menu)
            );
            row.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !row.isEmpty()) {
                    compilaModuloDaPrenotazione(row.getItem());
                }
            });
            return row;
        });

        colDataPren.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getData() != null
                        ? c.getValue().getData().format(Prenotazione.FORMATO_DATA_IT) : ""));
        colDataPren.setCellFactory(col -> creaCellaBadge("cell-mono", Pos.CENTER_LEFT));

        colOraPren.setCellValueFactory(c -> {
            Prenotazione p = c.getValue();
            if (p == null || p.getOraInizio() == null || p.getOraFine() == null) {
                return new SimpleStringProperty("");
            }
            return new SimpleStringProperty(p.getOraInizio() + " - " + p.getOraFine());
        });
        colOraPren.setCellFactory(col -> creaCellaBadge("cell-mono", Pos.CENTER_LEFT));

        colAulaPren.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getAula() != null ? c.getValue().getAula().getCodice() : ""));
        colAulaPren.setCellFactory(col -> creaCellaBadge("cell-room-tag", Pos.CENTER_LEFT));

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
                setAlignment(Pos.CENTER_LEFT);
                setGraphic(chip);
                setText(null);
            }
        });

        colDenomPren.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getDenominazione() != null
                        ? c.getValue().getDenominazione() : ""));
        colDenomPren.setCellFactory(col -> creaCellaBadge("cell-primary-text", Pos.CENTER_LEFT));

        colDocentePren.setCellValueFactory(c -> {
            Prenotazione p = c.getValue();
            if (p == null || p.getDocente() == null) {
                return new SimpleStringProperty("");
            }
            return new SimpleStringProperty(
                    p.getDocente().getCognome() + " " + p.getDocente().getNome()
            );
        });
        colDocentePren.setCellFactory(col -> new TableCell<Prenotazione, String>() {
            @Override
            protected void updateItem(String nomeDocente, boolean empty) {
                super.updateItem(nomeDocente, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Prenotazione p = getTableView().getItems().get(getIndex());
                setAlignment(Pos.CENTER_LEFT);
                setGraphic(UiIcons.creaCellaDocenteConAvatar(p != null ? p.getDocente() : null, nomeDocente));
                setText(null);
            }
        });

        colRicPren.setCellValueFactory(c -> {
            Prenotazione p = c.getValue();
            if (p == null || !p.isRicorrente() || p.getDataFineRicorrenza() == null) {
                return new SimpleStringProperty("");
            }
            return new SimpleStringProperty(p.getDataFineRicorrenza().format(Prenotazione.FORMATO_DATA_IT));
        });
        colRicPren.setCellFactory(col -> new TableCell<Prenotazione, String>() {
            @Override
            protected void updateItem(String dataRic, boolean empty) {
                super.updateItem(dataRic, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                setAlignment(Pos.CENTER_LEFT);
                if (dataRic == null || dataRic.isEmpty()) {
                    Label dash = new Label("\u2014");
                    dash.getStyleClass().add("cell-muted-text");
                    setGraphic(dash);
                } else {
                    setGraphic(UiIcons.creaBadgeRicorrenza(dataRic));
                }
                setText(null);
            }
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

        cmbAulaPren.setItems(FXCollections.observableArrayList(aule));
        cmbFiltroAula.setItems(FXCollections.observableArrayList(aule));
        cmbDocentePren.setItems(FXCollections.observableArrayList(docenti));
        cmbFiltroDocente.setItems(FXCollections.observableArrayList(docenti));

        cmbAulaPren.setValue(aule.contains(aulaSelezionataPren) ? aulaSelezionataPren : null);
        cmbFiltroAula.setValue(aule.contains(aulaSelezionataFiltro) ? aulaSelezionataFiltro : null);
        cmbDocentePren.setValue(docenti.contains(docenteSelezionatoPren) ? docenteSelezionatoPren : null);
        cmbFiltroDocente.setValue(docenti.contains(docenteSelezionatoFiltro) ? docenteSelezionatoFiltro : null);

        List<Prenotazione> filtrate = filtraListaLocale(prenotazioni);
        tabellaPrenotazioni.setItems(FXCollections.observableArrayList(filtrate));
        tabellaPrenotazioni.refresh();
        aggiornaConteggioTabella(filtrate);
        aggiornaStatoDisponibilitaLive();
    }

    /**
     * @brief Imposta ed esegue direttamente il filtro della tabella prenotazioni per uno specifico docente.
     *
     * @param docente docente su cui filtrare le prenotazioni
     */
    public void applicaFiltroDocente(Docente docente) {
        cmbFiltroAula.setValue(null);
        cmbFiltroDocente.setValue(docente);
        impostaFiltroRapido(FiltroRapido.TUTTE, false);
        applicaFiltriCombinati(false);
    }

    /**
     * @brief Imposta ed esegue direttamente il filtro della tabella prenotazioni per una specifica aula.
     *
     * @param aula aula su cui filtrare le prenotazioni
     */
    public void applicaFiltroAula(Aula aula) {
        cmbFiltroAula.setValue(aula);
        cmbFiltroDocente.setValue(null);
        impostaFiltroRapido(FiltroRapido.TUTTE, false);
        applicaFiltriCombinati(false);
    }

    /**
     * @brief Preseleziona l'aula indicata nel modulo di nuova prenotazione e verifica subito gli slot.
     *
     * @param aula aula da preselezionare
     */
    public void preselezionaAulaPerNuova(Aula aula) {
        if (cmbAulaPren != null) {
            cmbAulaPren.setValue(aula);
        }
        aggiornaStatoDisponibilitaLive();
        if (mainController != null && aula != null) {
            mainController.mostraToast("Aula " + aula.getCodice() + " selezionata nel modulo");
        }
    }

    /**
     * @brief Preseleziona il docente indicato nel modulo di nuova prenotazione.
     *
     * @param docente docente da preselezionare
     */
    public void preselezionaDocentePerNuova(Docente docente) {
        if (cmbDocentePren != null) {
            cmbDocentePren.setValue(docente);
        }
        if (mainController != null && docente != null) {
            mainController.mostraToast("Docente " + docente.getCognome() + " selezionato nel modulo");
        }
    }

    /**
     * @brief Copia i dati di una prenotazione esistente nel modulo sinistro per velocizzarne la duplicazione.
     *
     * @param p prenotazione sorgente da usare come modello
     */
    private void compilaModuloDaPrenotazione(Prenotazione p) {
        if (p == null) {
            return;
        }
        if (cmbAulaPren != null) {
            cmbAulaPren.setValue(p.getAula());
        }
        if (cmbDocentePren != null) {
            cmbDocentePren.setValue(p.getDocente());
        }
        if (cmbTipoAttivita != null) {
            cmbTipoAttivita.setValue(p.getTipoAttivita());
        }
        if (txtDenominazionePren != null && p.getDenominazione() != null) {
            txtDenominazionePren.setText(p.getDenominazione());
        }
        if (txtOraInizio != null && p.getOraInizio() != null) {
            txtOraInizio.setText(p.getOraInizio().toString());
        }
        if (txtOraFine != null && p.getOraFine() != null) {
            txtOraFine.setText(p.getOraFine().toString());
        }
        aggiornaStatoDisponibilitaLive();
        if (mainController != null) {
            mainController.mostraToast("Dati copiati nel modulo di inserimento");
        }
    }

    /**
     * @brief Aggiorna i contatori delle righe visualizzate e il riepilogo delle ore nella toolbar.
     *
     * @param visualizzate elenco delle prenotazioni attualmente filtrate in tabella
     */
    private void aggiornaConteggioTabella(List<Prenotazione> visualizzate) {
        int totale = visualizzate != null ? visualizzate.size() : 0;
        if (lblConteggioTabella != null) {
            lblConteggioTabella.setText(totale == 1 ? "1 risultato" : totale + " risultati");
        }
        if (lblRiepilogoOre != null) {
            long minuti = 0L;
            if (visualizzate != null) {
                for (Prenotazione p : visualizzate) {
                    if (p != null && p.getOraInizio() != null && p.getOraFine() != null) {
                        long diff = ChronoUnit.MINUTES.between(p.getOraInizio(), p.getOraFine());
                        if (diff > 0L) {
                            minuti += diff;
                        }
                    }
                }
            }
            lblRiepilogoOre.setText(String.format(Locale.ITALIAN, "%.1f h", minuti / 60.0));
        }
    }

    /**
     * @brief Collega i listener live su campo ricerca testuale e controlli del modulo prenotazione.
     */
    private void configuraRicercaERadarLive() {
        if (txtCercaPrenotazione != null) {
            txtCercaPrenotazione.textProperty().addListener((obs, o, n) -> applicaFiltriCombinati(false));
        }
        if (cmbAulaPren != null) {
            cmbAulaPren.valueProperty().addListener((obs, o, n) -> aggiornaStatoDisponibilitaLive());
        }
        if (dpDataPren != null) {
            dpDataPren.valueProperty().addListener((obs, o, n) -> aggiornaStatoDisponibilitaLive());
            if (dpDataPren.getEditor() != null) {
                dpDataPren.getEditor().textProperty().addListener((obs, o, n) -> aggiornaStatoDisponibilitaLive());
            }
        }
        if (txtOraInizio != null) {
            txtOraInizio.textProperty().addListener((obs, o, n) -> aggiornaStatoDisponibilitaLive());
        }
        if (txtOraFine != null) {
            txtOraFine.textProperty().addListener((obs, o, n) -> aggiornaStatoDisponibilitaLive());
        }
        if (chkRicorrente != null) {
            chkRicorrente.selectedProperty().addListener((obs, o, n) -> aggiornaStatoDisponibilitaLive());
        }
        if (dpFineRicorrenza != null) {
            dpFineRicorrenza.valueProperty().addListener((obs, o, n) -> aggiornaStatoDisponibilitaLive());
            if (dpFineRicorrenza.getEditor() != null) {
                dpFineRicorrenza.getEditor().textProperty().addListener((obs, o, n) -> aggiornaStatoDisponibilitaLive());
            }
        }
    }

    /**
     * @brief Verifica in tempo reale la disponibilità dello slot scelto nel modulo e aggiorna il banner di stato.
     */
    private void aggiornaStatoDisponibilitaLive() {
        if (boxStatoSlot == null || lblStatoSlot == null) {
            return;
        }
        Aula aula = cmbAulaPren != null ? cmbAulaPren.getValue() : null;
        String testoInizio = (txtOraInizio != null && txtOraInizio.getText() != null) ? txtOraInizio.getText().trim() : "";
        String testoFine = (txtOraFine != null && txtOraFine.getText() != null) ? txtOraFine.getText().trim() : "";

        if (aula == null || testoInizio.isEmpty() || testoFine.isEmpty()) {
            impostaBannerStatoSlot(STILE_SLOT_IDLE, "Compila aula, data e orario per verifica live");
            return;
        }

        LocalDate data;
        try {
            data = leggiDataSilenziosa(dpDataPren);
        } catch (DateTimeParseException ex) {
            impostaBannerStatoSlot(STILE_SLOT_WARN, "Data non valida: usa il formato gg/mm/aaaa");
            return;
        }
        if (data == null) {
            impostaBannerStatoSlot(STILE_SLOT_IDLE, "Compila aula, data e orario per verifica live");
            return;
        }

        LocalTime inizio;
        LocalTime fine;
        try {
            inizio = LocalTime.parse(testoInizio);
            fine = LocalTime.parse(testoFine);
        } catch (DateTimeParseException ex) {
            impostaBannerStatoSlot(STILE_SLOT_WARN, "Orario non valido: usa il formato HH:mm (es. 08:30)");
            return;
        }
        if (!fine.isAfter(inizio)) {
            impostaBannerStatoSlot(STILE_SLOT_WARN, "L'ora di fine deve essere successiva all'inizio");
            return;
        }
        if (LocalDateTime.of(data, inizio).isBefore(LocalDateTime.now())) {
            impostaBannerStatoSlot(STILE_SLOT_WARN, "Attenzione: data e ora risultano nel passato");
            return;
        }

        boolean ricorrente = chkRicorrente != null && chkRicorrente.isSelected();
        LocalDate fineRic = null;
        if (ricorrente) {
            try {
                fineRic = leggiDataSilenziosa(dpFineRicorrenza);
            } catch (DateTimeParseException ex) {
                impostaBannerStatoSlot(STILE_SLOT_WARN, "Data fine ricorrenza non valida (gg/mm/aaaa)");
                return;
            }
            if (fineRic == null) {
                impostaBannerStatoSlot(STILE_SLOT_WARN, "Inserisci la data di fine ricorrenza");
                return;
            }
            if (fineRic.isBefore(data)) {
                impostaBannerStatoSlot(STILE_SLOT_WARN, "La fine ricorrenza precede la data iniziale");
                return;
            }
        }

        if (mainController == null || mainController.getGestore() == null) {
            impostaBannerStatoSlot(STILE_SLOT_IDLE, "Verifica disponibilità in attesa dell'archivio");
            return;
        }

        List<Prenotazione> esistenti = mainController.getGestore().filtraPrenotazioni(aula, null);
        LocalDate dataLimite = ricorrente ? fineRic : data;
        LocalDate corrente = data;
        int settimane = 0;

        while (!corrente.isAfter(dataLimite)) {
            settimane++;
            for (Prenotazione p : esistenti) {
                if (p != null && corrente.equals(p.getData())
                        && p.getOraInizio() != null && p.getOraFine() != null
                        && inizio.isBefore(p.getOraFine()) && fine.isAfter(p.getOraInizio())) {
                    String dettaglioData = ricorrente ? " il " + formattaData(corrente) : "";
                    impostaBannerStatoSlot(
                            STILE_SLOT_BUSY,
                            "\u25CF Occupata" + dettaglioData + ": \u00AB" + p.getDenominazione()
                            + "\u00BB (" + p.getOraInizio() + "-" + p.getOraFine() + ")"
                    );
                    return;
                }
            }
            corrente = corrente.plusWeeks(1);
        }

        double oreSlot = ChronoUnit.MINUTES.between(inizio, fine) / 60.0;
        String oreTesto = String.format(Locale.ITALIAN, "%.1f h", oreSlot);
        if (ricorrente) {
            impostaBannerStatoSlot(
                    STILE_SLOT_FREE,
                    "\u25CF Libera per tutte le " + settimane + " settimane (" + oreTesto + "/slot)"
            );
        } else {
            impostaBannerStatoSlot(
                    STILE_SLOT_FREE,
                    "\u25CF Aula " + aula.getCodice() + " disponibile (" + oreTesto + ")"
            );
        }
    }

    /**
     * @brief Aggiorna classe cromatica e testo del banner di disponibilità nel modulo.
     *
     * @param classeStato classe CSS di stato
     * @param messaggio   messaggio descrittivo da mostrare
     */
    private void impostaBannerStatoSlot(String classeStato, String messaggio) {
        boxStatoSlot.getStyleClass().removeAll(STILE_SLOT_IDLE, STILE_SLOT_FREE, STILE_SLOT_BUSY, STILE_SLOT_WARN);
        boxStatoSlot.getStyleClass().add(classeStato);
        lblStatoSlot.setText(messaggio);
    }

    /**
     * @brief Legge la data corrente di un DatePicker senza alterare il valore durante la digitazione.
     *
     * @param picker controllo DatePicker da ispezionare
     * @return data convertita oppure {@code null} se vuota
     * @throws DateTimeParseException se il testo digitato non è completo o valido
     */
    private LocalDate leggiDataSilenziosa(DatePicker picker) {
        if (picker == null) {
            return null;
        }
        if (picker.getEditor() != null) {
            String testo = picker.getEditor().getText();
            if (testo == null || testo.trim().isEmpty()) {
                return null;
            }
            return picker.getConverter().fromString(testo);
        }
        return picker.getValue();
    }

    /**
     * @brief Imposta il filtro rapido attivo e aggiorna lo stile del controllo segmentato.
     *
     * @param filtro        nuovo filtro rapido da attivare
     * @param applicaSubito {@code true} per aggiornare immediatamente la tabella
     */
    private void impostaFiltroRapido(FiltroRapido filtro, boolean applicaSubito) {
        this.filtroRapidoCorrente = filtro;
        aggiornaStilePulsanteSegmentato(btnQuickTutte, filtro == FiltroRapido.TUTTE);
        aggiornaStilePulsanteSegmentato(btnQuickOggi, filtro == FiltroRapido.OGGI);
        aggiornaStilePulsanteSegmentato(btnQuickRicorrenti, filtro == FiltroRapido.RICORRENTI);
        if (applicaSubito) {
            applicaFiltriCombinati(false);
        }
    }

    /**
     * @brief Applica o rimuove la classe CSS attiva su un pulsante del selettore segmentato.
     *
     * @param btn    pulsante da aggiornare
     * @param attivo {@code true} se selezionato
     */
    private void aggiornaStilePulsanteSegmentato(Button btn, boolean attivo) {
        if (btn == null) {
            return;
        }
        btn.getStyleClass().remove(STILE_SEG_ATTIVO);
        if (attivo) {
            btn.getStyleClass().add(STILE_SEG_ATTIVO);
        }
    }

    /**
     * @brief Applica i criteri di aula, docente e filtro rapido corrente sull'archivio.
     *
     * @param mostraAvvisoSeVuoto {@code true} per mostrare un avviso informativo quando il filtro non produce risultati
     */
    private void applicaFiltriCombinati(boolean mostraAvvisoSeVuoto) {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        List<Prenotazione> base = mainController.getGestore().filtraPrenotazioni(
                cmbFiltroAula.getValue(),
                cmbFiltroDocente.getValue()
        );
        List<Prenotazione> filtrate = applicaFiltriSecondari(base);
        tabellaPrenotazioni.setItems(FXCollections.observableArrayList(filtrate));
        tabellaPrenotazioni.refresh();
        aggiornaConteggioTabella(filtrate);
        if (mostraAvvisoSeVuoto && filtrate.isEmpty()) {
            mainController.mostraInfo(
                    "Filtro prenotazioni",
                    "Non sono state trovate prenotazioni corrispondenti al filtro selezionato."
            );
        }
    }

    /**
     * @brief Applica i filtri di ComboBox, selettore rapido e ricerca testuale a una lista già caricata.
     *
     * @param sorgente lista completa di prenotazioni
     * @return lista filtrata secondo le impostazioni correnti della vista
     */
    private List<Prenotazione> filtraListaLocale(List<Prenotazione> sorgente) {
        if (mainController != null && mainController.getGestore() != null
                && (cmbFiltroAula.getValue() != null || cmbFiltroDocente.getValue() != null)) {
            return applicaFiltriSecondari(mainController.getGestore().filtraPrenotazioni(
                    cmbFiltroAula.getValue(),
                    cmbFiltroDocente.getValue()
            ));
        }
        return applicaFiltriSecondari(sorgente);
    }

    /**
     * @brief Restringe l'elenco fornito in base al filtro rapido (Tutte, Oggi, Ricorrenti) e alla ricerca testuale live.
     *
     * @param lista lista di ingresso
     * @return sottolista filtrata
     */
    private List<Prenotazione> applicaFiltriSecondari(List<Prenotazione> lista) {
        if (lista == null) {
            return new ArrayList<>();
        }
        String query = (txtCercaPrenotazione != null && txtCercaPrenotazione.getText() != null)
                ? txtCercaPrenotazione.getText().trim().toLowerCase()
                : "";
        if (filtroRapidoCorrente == FiltroRapido.TUTTE && query.isEmpty()) {
            return lista;
        }

        LocalDate oggi = LocalDate.now();
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : lista) {
            if (p == null) {
                continue;
            }
            if (filtroRapidoCorrente == FiltroRapido.OGGI && !oggi.equals(p.getData())) {
                continue;
            }
            if (filtroRapidoCorrente == FiltroRapido.RICORRENTI && !p.isRicorrente()) {
                continue;
            }
            if (!query.isEmpty() && !corrispondeRicerca(p, query)) {
                continue;
            }
            risultato.add(p);
        }
        return risultato;
    }

    /**
     * @brief Verifica se denominazione, aula, docente o tipologia contengono la chiave cercata.
     *
     * @param p     prenotazione da verificare
     * @param query testo minuscolo cercato
     * @return {@code true} se corrisponde
     */
    private boolean corrispondeRicerca(Prenotazione p, String query) {
        if (p.getDenominazione() != null && p.getDenominazione().toLowerCase().contains(query)) {
            return true;
        }
        if (p.getTipoAttivita() != null && p.getTipoAttivita().name().toLowerCase().contains(query)) {
            return true;
        }
        if (p.getAula() != null) {
            String cod = p.getAula().getCodice() != null ? p.getAula().getCodice().toLowerCase() : "";
            String nom = p.getAula().getNome() != null ? p.getAula().getNome().toLowerCase() : "";
            if (cod.contains(query) || nom.contains(query)) {
                return true;
            }
        }
        if (p.getDocente() != null) {
            String full = (p.getDocente().getCognome() + " " + p.getDocente().getNome() + " " + p.getDocente().getEmail())
                    .toLowerCase();
            if (full.contains(query)) {
                return true;
            }
        }
        return false;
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
                    setAlignment(Pos.CENTER_LEFT);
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
        if (mainController != null && mainController.isTemaScuro()) {
            root.getStyleClass().add("theme-dark");
        }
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
     * @brief Attiva il filtro rapido su tutte le prenotazioni.
     */
    @FXML
    private void handleQuickFiltroTutte() {
        impostaFiltroRapido(FiltroRapido.TUTTE, true);
    }

    /**
     * @brief Attiva il filtro rapido sulle prenotazioni della data odierna.
     */
    @FXML
    private void handleQuickFiltroOggi() {
        impostaFiltroRapido(FiltroRapido.OGGI, true);
    }

    /**
     * @brief Attiva il filtro rapido sulle sole prenotazioni appartenenti a serie ricorrenti.
     */
    @FXML
    private void handleQuickFiltroRicorrenti() {
        impostaFiltroRapido(FiltroRapido.RICORRENTI, true);
    }

    /**
     * @brief Compila rapidamente la fascia oraria 08:30 - 10:30 nel modulo di inserimento.
     */
    @FXML
    private void handlePresetMattina1() {
        txtOraInizio.setText("08:30");
        txtOraFine.setText("10:30");
        if (mainController != null) {
            mainController.mostraToast("Fascia 08:30 - 10:30 applicata");
        }
    }

    /**
     * @brief Compila rapidamente la fascia oraria 10:30 - 12:30 nel modulo di inserimento.
     */
    @FXML
    private void handlePresetMattina2() {
        txtOraInizio.setText("10:30");
        txtOraFine.setText("12:30");
        if (mainController != null) {
            mainController.mostraToast("Fascia 10:30 - 12:30 applicata");
        }
    }

    /**
     * @brief Compila rapidamente la fascia oraria 14:30 - 16:30 nel modulo di inserimento.
     */
    @FXML
    private void handlePresetPomeriggio() {
        txtOraInizio.setText("14:30");
        txtOraFine.setText("16:30");
        if (mainController != null) {
            mainController.mostraToast("Fascia 14:30 - 16:30 applicata");
        }
    }

    /**
     * @brief Filtra la tabella delle prenotazioni in base all'aula e/o al docente selezionati.
     */
    @FXML
    private void handleFiltraPrenotazioni() {
        applicaFiltriCombinati(true);
    }

    /**
     * @brief Ripristina tutti i filtri mostrando tutte le prenotazioni registrate.
     */
    @FXML
    private void handleResetFiltroPrenotazioni() {
        cmbFiltroAula.setValue(null);
        cmbFiltroDocente.setValue(null);
        if (txtCercaPrenotazione != null) {
            txtCercaPrenotazione.clear();
        }
        impostaFiltroRapido(FiltroRapido.TUTTE, false);
        if (mainController != null) {
            mainController.aggiornaTutto();
            mainController.mostraToast("Filtri ripristinati");
        }
    }
}
