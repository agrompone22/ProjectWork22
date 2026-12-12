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
 * @brief Gestisce l'interfaccia grafica relativa alle prenotazioni (RF3.0-RF3.9).
 *
 * @details Consente all'operatore di inserire prenotazioni singole
 * o ricorrenti, ricercare le aule disponibili, visualizzare e filtrare
 * le prenotazioni registrate ed eliminare singole occorrenze o serie future.
 *
 * Il controller delega la logica applicativa al servizio GestorePrenotazioni
 * attraverso il MainViewController, mantenendo separata la gestione
 * dell'interfaccia grafica dalla logica di dominio.
 *
 * @note I componenti grafici sono associati alla vista PrenotazioniView.fxml.
 * @note Le operazioni applicative richiedono un gestore disponibile.
 *
 * @author Gruppo 22
 */
public class PrenotazioniController implements Initializable {

    /** @brief Formato alternativo per l'inserimento delle date senza zeri iniziali. */
    private static final DateTimeFormatter FORMATO_INPUT_FLESSIBILE = DateTimeFormatter.ofPattern("d/M/yyyy");

    /** @brief Riferimento al controller principale dell'applicazione. */
    private MainViewController mainController;

    /** @brief Selettore dell'aula utilizzata per filtrare le prenotazioni. */
    @FXML private ComboBox<Aula> cmbFiltroAula;

    /** @brief Selettore del docente utilizzato per filtrare le prenotazioni. */
    @FXML private ComboBox<Docente> cmbFiltroDocente;

    /** @brief Selettore dell'aula da associare alla nuova prenotazione. */
    @FXML private ComboBox<Aula> cmbAulaPren;

    /** @brief Selettore del docente responsabile della nuova prenotazione. */
    @FXML private ComboBox<Docente> cmbDocentePren;

    /** @brief Selettore della tipologia di attivita'. */
    @FXML private ComboBox<TipoAttivita> cmbTipoAttivita;

    /** @brief Campo contenente la denominazione dell'attivita'. */
    @FXML private TextField txtDenominazionePren;

    /** @brief Selettore della data di inizio della prenotazione. */
    @FXML private DatePicker dpDataPren;

    /** @brief Campo contenente l'ora di inizio della prenotazione. */
    @FXML private TextField txtOraInizio;

    /** @brief Campo contenente l'ora di fine della prenotazione. */
    @FXML private TextField txtOraFine;

    /** @brief Casella di selezione per abilitare la ricorrenza settimanale. */
    @FXML private CheckBox chkRicorrente;

    /** @brief Selettore della data di termine della ricorrenza. */
    @FXML private DatePicker dpFineRicorrenza;

    /** @brief Etichetta riepilogativa della prenotazione selezionata. */
    @FXML private Label lblSelezionePren;

    /** @brief Data di partenza per l'eliminazione delle occorrenze future. */
    @FXML private DatePicker dpDataEliminaSerie;

    /** @brief Tabella contenente le prenotazioni visualizzate. */
    @FXML private TableView<Prenotazione> tabellaPrenotazioni;

    /** @brief Colonna relativa alla data della prenotazione. */
    @FXML private TableColumn<Prenotazione, String> colDataPren;

    /** @brief Colonna relativa alla fascia oraria della prenotazione. */
    @FXML private TableColumn<Prenotazione, String> colOraPren;

    /** @brief Colonna relativa al codice dell'aula prenotata. */
    @FXML private TableColumn<Prenotazione, String> colAulaPren;

    /** @brief Colonna relativa al docente responsabile. */
    @FXML private TableColumn<Prenotazione, String> colDocentePren;

    /** @brief Colonna relativa alla tipologia di attivita'. */
    @FXML private TableColumn<Prenotazione, String> colTipoPren;

    /** @brief Colonna relativa alla denominazione dell'attivita'. */
    @FXML private TableColumn<Prenotazione, String> colDenomPren;

    /** @brief Colonna relativa alla data di fine ricorrenza. */
    @FXML private TableColumn<Prenotazione, String> colRicPren;

    /**
     * @brief Inizializza la vista relativa alle prenotazioni.
     *
     * @details Configura il formato delle date, le colonne della tabella,
     * i controlli della ricorrenza e i selettori delle entita'.
     *
     * @param url percorso utilizzato per risolvere i percorsi relativi dell'oggetto radice
     * @param rb risorse utilizzate per localizzare l'oggetto radice
     * @pre I componenti FXML necessari devono essere stati inizializzati.
     * @post La vista e' configurata per la gestione delle prenotazioni.
     * @note Il metodo viene invocato automaticamente dal FXMLLoader.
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
     * @param mainController istanza di MainViewController da associare
     * @post Il riferimento al controller principale viene aggiornato.
     * @note Il riferimento deve essere disponibile per eseguire
     * le operazioni applicative.
     */
    public void setMainController(MainViewController mainController) {
        this.mainController = mainController;
    }

    /**
     * @brief Applica il formato data italiano ai DatePicker della vista.
     *
     * @details Configura il selettore della data di prenotazione,
     * della fine ricorrenza e della cancellazione delle serie.
     *
     * @post I DatePicker presenti utilizzano il convertitore italiano.
     */
    private void configuraFormatoDateItaliano() {
        applicaConvertitoreItaliano(dpDataPren);
        applicaConvertitoreItaliano(dpFineRicorrenza);
        applicaConvertitoreItaliano(dpDataEliminaSerie);
    }

    /**
     * @brief Configura un DatePicker per accettare e formattare date italiane.
     *
     * @details Supporta il formato dd/MM/yyyy e, in alternativa,
     * il formato d/M/yyyy per l'inserimento senza zeri iniziali.
     *
     * @param datePicker controllo DatePicker da configurare
     * @post Se il controllo non e' nullo, gli viene associato
     * un convertitore di date.
     * @note Se il parametro e' nullo, non viene eseguita alcuna operazione.
     */
    private void applicaConvertitoreItaliano(DatePicker datePicker) {
        if (datePicker == null) {
            return;
        }
        datePicker.setConverter(new StringConverter<LocalDate>() {

            /**
             * @brief Converte una data nella sua rappresentazione testuale.
             *
             * @param date data da convertire
             * @return data nel formato dd/MM/yyyy oppure stringa vuota
             * se il parametro e' nullo
             */
            @Override
            public String toString(LocalDate date) {
                return (date != null) ? date.format(Prenotazione.FORMATO_DATA_IT) : "";
            }

            /**
             * @brief Converte una stringa in un oggetto LocalDate.
             *
             * @param string rappresentazione testuale della data
             * @return data convertita oppure null se il testo e' nullo o vuoto
             * @throws DateTimeParseException se il testo non puo' essere
             * interpretato secondo i formati supportati
             */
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
     * @brief Formatta una data secondo lo standard italiano dd/MM/yyyy.
     *
     * @param data data da formattare, eventualmente nulla
     * @return data formattata oppure "-" se nulla
     */
    private String formattaData(LocalDate data) {
        return data != null ? data.format(Prenotazione.FORMATO_DATA_IT) : "-";
    }

    /**
     * @brief Configura le date iniziali e i controlli della ricorrenza.
     *
     * @details Imposta la data corrente nei selettori previsti.
     * Associa inoltre un listener alla casella della ricorrenza
     * per abilitare o disabilitare il relativo DatePicker.
     *
     * @post La data della prenotazione, se non impostata, coincide con oggi.
     * @post La data iniziale di cancellazione delle serie coincide con oggi.
     * @post Il campo di fine ricorrenza e' abilitato soltanto quando
     * la ricorrenza e' selezionata, se entrambi i controlli sono presenti.
     * @note Deselezionando la ricorrenza viene cancellata la data di fine.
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
     * @brief Configura le colonne, il ridimensionamento e la selezione della tabella prenotazioni.
     *
     * @details Imposta il ridimensionamento vincolato delle colonne,
     * associa le proprieta' delle prenotazioni alle colonne della tabella,
     * configura le celle personalizzate e registra un listener per
     * aggiornare il riepilogo della selezione.
     *
     * @pre La tabella e le relative colonne devono essere inizializzate.
     * @post Le colonne visualizzano i dati delle prenotazioni.
     * @post La selezione di una riga aggiorna il relativo riepilogo,
     * se il componente grafico e' presente.
     * @note Per una prenotazione ricorrente viene proposta una data
     * di cancellazione non precedente alla data odierna.
     */
    private void configuraTabellaPrenotazioni() {
        tabellaPrenotazioni.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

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

            /** @brief Etichetta grafica associata alla tipologia di attivita'. */
            private final Label chip = new Label();

            /**
             * @brief Aggiorna la rappresentazione grafica della tipologia.
             *
             * @param tipo nome della tipologia di attivita'
             * @param empty indica se la cella e' vuota
             * @post La cella mostra il badge corrispondente alla tipologia,
             * oppure viene svuotata se il contenuto non e' disponibile.
             * @note Gli stili precedenti vengono rimossi per evitare
             * incoerenze dovute al riutilizzo delle celle JavaFX.
             */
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
     * @brief Crea una cella personalizzata contenente un badge CSS.
     *
     * @param styleClass classe CSS da applicare al badge
     * @param allineamento allineamento della cella
     * @pre styleClass != null
     * @pre allineamento != null
     * @return nuova istanza di TableCell configurata
     * @note La cella viene utilizzata per rappresentare graficamente
     * un valore testuale nella tabella delle prenotazioni.
     */
    private TableCell<Prenotazione, String> creaCellaBadge(final String styleClass, final Pos allineamento) {
        return new TableCell<Prenotazione, String>() {

            /** @brief Etichetta contenente il valore visualizzato nel badge. */
            private final Label lbl = new Label();

            /**
             * @brief Aggiorna il contenuto grafico del badge.
             *
             * @param valore valore testuale da visualizzare
             * @param empty indica se la cella e' vuota
             * @post La cella mostra il valore con lo stile e l'allineamento
             * specificati, oppure viene svuotata.
             */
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
     * @brief Restituisce la classe CSS associata alla tipologia di attivita'.
     *
     * @details Il confronto non distingue tra maiuscole e minuscole.
     * Per ESAME, SEMINARIO e ALTRO vengono restituiti gli stili specifici.
     *
     * @param tipo nome della tipologia di attivita'
     * @return nome della classe CSS da applicare al badge
     * @note Per LEZIONE, valori nulli o non riconosciuti viene restituito
     * lo stile predefinito chip-lezione.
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
     * @brief Configura i ComboBox delle aule, dei docenti e delle attivita'.
     *
     * @details Associa convertitori testuali agli oggetti Aula e Docente
     * affinche' siano visualizzati in forma leggibile dall'operatore.
     *
     * @pre I ComboBox devono essere stati inizializzati.
     * @post Il selettore delle attivita' contiene tutti i valori di TipoAttivita.
     * @post La tipologia inizialmente selezionata e' LEZIONE.
     * @post I selettori delle aule e dei docenti utilizzano
     * i rispettivi convertitori testuali.
     */
    private void configuraComboBox() {
        cmbTipoAttivita.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        cmbTipoAttivita.setValue(TipoAttivita.LEZIONE);

        StringConverter<Aula> aulaConverter = new StringConverter<Aula>() {

            /**
             * @brief Produce la rappresentazione testuale di un'aula.
             *
             * @param a aula da rappresentare
             * @return stringa contenente codice, nome e capienza,
             * oppure stringa vuota se l'aula e' nulla
             */
            @Override
            public String toString(Aula a) {
                return a == null ? "" : a.getCodice() + " - " + a.getNome() + " (" + a.getCapienza() + " posti)";
            }

            /**
             * @brief Definisce la conversione inversa da testo ad Aula.
             *
             * @param s rappresentazione testuale dell'aula
             * @return sempre null
             * @note La conversione inversa non e' implementata:
             * le aule vengono selezionate tra gli oggetti disponibili.
             */
            @Override
            public Aula fromString(String s) {
                return null;
            }
        };
        cmbAulaPren.setConverter(aulaConverter);
        cmbFiltroAula.setConverter(aulaConverter);

        StringConverter<Docente> docenteConverter = new StringConverter<Docente>() {

            /**
             * @brief Produce la rappresentazione testuale di un docente.
             *
             * @param d docente da rappresentare
             * @return stringa contenente cognome, nome ed e-mail,
             * oppure stringa vuota se il docente e' nullo
             */
            @Override
            public String toString(Docente d) {
                return d == null ? "" : d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")";
            }

            /**
             * @brief Definisce la conversione inversa da testo a Docente.
             *
             * @param s rappresentazione testuale del docente
             * @return sempre null
             * @note La conversione inversa non e' implementata:
             * i docenti vengono selezionati tra gli oggetti disponibili.
             */
            @Override
            public Docente fromString(String s) {
                return null;
            }
        };
        cmbDocentePren.setConverter(docenteConverter);
        cmbFiltroDocente.setConverter(docenteConverter);
    }

    /**
     * @brief Aggiorna la tabella delle prenotazioni e i selettori.
     *
     * @details Sostituisce i contenuti della tabella e dei ComboBox
     * con gli elenchi aggiornati, tentando di preservare le selezioni
     * precedentemente effettuate dall'operatore.
     *
     * @param aule elenco aggiornato delle aule
     * @param docenti elenco aggiornato dei docenti
     * @param prenotazioni elenco aggiornato delle prenotazioni
     * @pre aule != null
     * @pre docenti != null
     * @pre prenotazioni != null
     * @pre I componenti grafici devono essere inizializzati.
     * @post La tabella visualizza le prenotazioni ricevute.
     * @post I ComboBox contengono gli elenchi aggiornati.
     * @post Le selezioni precedenti sono mantenute se ancora presenti
     * nei rispettivi elenchi, altrimenti vengono annullate.
     * @note Le liste ricevute non vengono modificate dal metodo.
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
     * @brief Applica direttamente il filtro delle prenotazioni per docente.
     *
     * @details Azzera il filtro relativo all'aula e imposta
     * il docente ricevuto come criterio di ricerca.
     *
     * @param docente docente su cui filtrare, oppure null per tutti i docenti
     * @pre I selettori devono essere stati inizializzati.
     * @post Il filtro dell'aula viene azzerato.
     * @post Il filtro del docente assume il valore ricevuto.
     * @post Se il gestore e' disponibile, la tabella visualizza
     * le prenotazioni corrispondenti al filtro.
     * @note Il metodo non modifica le prenotazioni registrate.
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
     * @brief Legge e converte la data contenuta in un DatePicker.
     *
     * @details Legge il testo inserito direttamente dall'operatore
     * e lo converte mediante il convertitore associato al controllo.
     *
     * @param picker controllo DatePicker da leggere
     * @param nomeCampo nome descrittivo del campo utilizzato nei messaggi di errore
     * @return oggetto LocalDate letto, oppure null se il controllo
     * e' nullo o il campo e' vuoto
     * @post Se la conversione ha successo, il valore del DatePicker
     * viene sincronizzato con la data inserita.
     * @post Se il testo e' vuoto, il valore del DatePicker viene azzerato.
     * @throws IllegalArgumentException se il testo digitato non puo'
     * essere interpretato dal convertitore delle date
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
     * @brief Gestisce la ricerca delle aule disponibili (RF3.0).
     *
     * @details Acquisisce la data e la fascia oraria dai campi della vista,
     * delega la ricerca al GestorePrenotazioni e mostra i risultati
     * in una finestra modale.
     *
     * @pre I componenti grafici necessari devono essere inizializzati.
     * @post Se i dati sono validi e il gestore e' disponibile,
     * viene mostrata la finestra contenente le aule disponibili.
     * @note Se il controller principale o il gestore non sono disponibili,
     * l'operazione non viene eseguita.
     * @note Gli errori di validazione e di formato vengono comunicati
     * all'operatore attraverso finestre di dialogo.
     * @note La ricerca non modifica l'archivio delle prenotazioni.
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
     * @brief Mostra una finestra modale contenente le aule disponibili.
     *
     * @details Visualizza una tabella con le informazioni delle aule
     * disponibili nella data e nella fascia oraria richieste.
     * Consente di selezionare direttamente un'aula per la prenotazione.
     *
     * @param data data richiesta
     * @param inizio ora di inizio richiesta
     * @param fine ora di fine richiesta
     * @param libere elenco delle aule disponibili
     * @pre data != null
     * @pre inizio != null && fine != null
     * @pre fine.isAfter(inizio)
     * @pre libere != null
     * @pre mainController != null
     * @post La finestra viene visualizzata in modalita' applicativa.
     * @post Se l'operatore seleziona un'aula, il ComboBox
     * della nuova prenotazione viene aggiornato.
     * @note La selezione non comporta la registrazione automatica
     * di una prenotazione.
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

            /** @brief Pulsante per selezionare l'aula associata alla riga. */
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

            /**
             * @brief Aggiorna la visibilita' del pulsante di selezione.
             *
             * @param item valore associato alla cella
             * @param empty indica se la cella e' vuota
             * @post Il pulsante viene mostrato per le celle non vuote
             * e rimosso dalle celle vuote.
             */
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
     * @brief Gestisce l'inserimento di una nuova prenotazione.
     *
     * @details Acquisisce i dati inseriti dall'operatore e costruisce
     * una prenotazione singola oppure una prenotazione con ricorrenza
     * settimanale, delegandone la registrazione al GestorePrenotazioni.
     *
     * @pre I componenti grafici necessari devono essere inizializzati.
     * @post Se la registrazione ha successo, la prenotazione o le
     * relative occorrenze vengono aggiunte all'archivio.
     * @post In caso di successo, il campo denominazione viene svuotato.
     * @post In caso di successo, viene richiesto l'aggiornamento della vista
     * e viene mostrato un messaggio informativo.
     * @note La validazione dei vincoli applicativi e dei conflitti
     * temporali e' delegata al modello e al servizio applicativo.
     * @note Gli errori vengono comunicati all'operatore mediante dialoghi.
     * @note L'operazione non comporta il salvataggio automatico su file.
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
     * @brief Gestisce l'eliminazione di una singola prenotazione (RF3.8).
     *
     * @details Recupera la prenotazione selezionata nella tabella,
     * mostra un riepilogo dei suoi dati e richiede conferma
     * prima di delegare la cancellazione al servizio applicativo.
     *
     * @pre La tabella delle prenotazioni deve essere inizializzata.
     * @post Se l'operazione viene confermata e completata con successo,
     * la prenotazione selezionata viene rimossa se presente nell'archivio.
     * @post In caso di successo, viene richiesto l'aggiornamento della vista.
     * @note In assenza di una selezione viene mostrato un messaggio di errore.
     * @note Se l'operatore annulla la conferma, l'archivio rimane invariato.
     * @note L'eliminazione di una singola occorrenza non comporta
     * la cancellazione dell'intera serie ricorrente.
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
     * @brief Gestisce la cancellazione delle occorrenze future
     * di una serie ricorrente (RF3.9, UC16).
     *
     * @details Verifica che la prenotazione selezionata appartenga
     * a una serie ricorrente, acquisisce la data di partenza
     * e individua le occorrenze future interessate.
     *
     * Prima della cancellazione viene mostrato un riepilogo
     * delle occorrenze individuate e richiesta conferma all'operatore.
     *
     * @pre I componenti grafici necessari devono essere inizializzati.
     * @post Se la cancellazione viene confermata e completata con successo,
     * vengono rimosse le occorrenze future individuate dal servizio
     * applicativo al momento dell'eliminazione.
     * @post Le occorrenze non interessate dalla cancellazione
     * rimangono registrate.
     * @post In caso di successo, viene richiesto l'aggiornamento della vista.
     * @note Se non esistono occorrenze future da eliminare,
     * viene mostrato un messaggio informativo.
     * @note In assenza di conferma non viene eseguita alcuna cancellazione.
     * @note La verifica temporale e' delegata al GestorePrenotazioni.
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
     * @brief Applica i filtri di ricerca delle prenotazioni (RF3.7).
     *
     * @details Acquisisce l'aula e il docente selezionati
     * e delega il filtraggio al servizio applicativo.
     *
     * @pre I selettori e la tabella devono essere inizializzati.
     * @post Se il gestore e' disponibile, la tabella mostra
     * le prenotazioni corrispondenti ai filtri selezionati.
     * @post Se non vengono trovate prenotazioni, viene mostrato
     * un messaggio informativo.
     * @note I criteri non selezionati non vengono applicati.
     * @note L'archivio delle prenotazioni rimane invariato.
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
     * @brief Ripristina i filtri della tabella delle prenotazioni.
     *
     * @details Azzera i selettori relativi all'aula e al docente
     * e richiede l'aggiornamento complessivo della vista.
     *
     * @pre I selettori dei filtri devono essere inizializzati.
     * @post Il filtro relativo all'aula viene azzerato.
     * @post Il filtro relativo al docente viene azzerato.
     * @post Se il controller principale e' disponibile,
     * viene richiesto l'aggiornamento complessivo della vista.
     * @note L'archivio delle prenotazioni rimane invariato.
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