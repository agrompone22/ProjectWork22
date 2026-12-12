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
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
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

/**
 * @class DocentiController
 * @brief Gestisce anagrafica docenti, ricerca per nome/cognome/e-mail e dettaglio interattivo delle prenotazioni effettuate (RF2.0-RF2.7).
 *
 * @details Coordina i controlli definiti nella vista FXML della gestione docenti.
 * Delega al gestore le operazioni sull'archivio e al controller principale
 * l'aggiornamento delle viste, le notifiche e la navigazione.
 * @note I controlli annotati con @c FXML vengono iniettati dal FXMLLoader;
 * il controller principale viene associato separatamente tramite setMainController().
 *
 * @author Gruppo 22
 */
public class DocentiController implements Initializable {

    /**
     * @brief Criterio di ordinamento per cognome e, a parità, nome.
     */
    private static final String ORDINE_COGNOME = "Cognome e Nome";
    /**
     * @brief Criterio di ordinamento per nome e, a parità, cognome.
     */
    private static final String ORDINE_NOME = "Nome e Cognome";
    /**
     * @brief Criterio di ordinamento per e-mail istituzionale.
     */
    private static final String ORDINE_EMAIL = "E-mail istituzionale";
    /**
     * @brief Criterio per numero decrescente di prenotazioni, con cognome come criterio secondario.
     */
    private static final String ORDINE_PRENOTAZIONI = "Numero prenotazioni";

    /**
     * @brief Controller principale, utilizzato per accedere al gestore e coordinare le viste; può essere inizialmente nullo.
     */
    private MainViewController mainController;

    /**
     * @brief Campo del filtro di ricerca per nome.
     */
    @FXML private TextField txtFiltroNomeDocente;
    /**
     * @brief Campo del filtro di ricerca per cognome.
     */
    @FXML private TextField txtFiltroCognomeDocente;
    /**
     * @brief Campo del filtro di ricerca per e-mail.
     */
    @FXML private TextField txtFiltroEmailDocente;
    /**
     * @brief Selettore del criterio di ordinamento dei docenti.
     */
    @FXML private ComboBox<String> cmbOrdineDocenti;

    /**
     * @brief Campo di inserimento o modifica dell’e-mail istituzionale.
     */
    @FXML private TextField txtEmailDocente;
    /**
     * @brief Campo di inserimento o modifica del nome.
     */
    @FXML private TextField txtNomeDocente;
    /**
     * @brief Campo di inserimento o modifica del cognome.
     */
    @FXML private TextField txtCognomeDocente;

    /**
     * @brief Tabella JavaFX dei docenti attualmente visualizzati.
     */
    @FXML private TableView<Docente> tabellaDocenti;
    /**
     * @brief Colonna del cognome.
     */
    @FXML private TableColumn<Docente, String> colCognomeDocente;
    /**
     * @brief Colonna del nome.
     */
    @FXML private TableColumn<Docente, String> colNomeDocente;
    /**
     * @brief Colonna dell’e-mail istituzionale.
     */
    @FXML private TableColumn<Docente, String> colEmailDocente;
    /**
     * @brief Colonna interattiva del numero di prenotazioni associate al docente.
     */
    @FXML private TableColumn<Docente, String> colPrenotazioniDocente;

    /**
     * @brief Inizializza la vista di gestione docenti dopo il caricamento FXML.
     * @param url posizione della risorsa FXML, se disponibile
     * @param rb risorse di localizzazione, se disponibili
     * @pre La tabella e le colonne FXML necessarie sono state iniettate.
     * @post La tabella è configurata; se presente, il selettore contiene i criteri di ordinamento e ha come valore iniziale Cognome e Nome.
     * @note I parametri sono previsti da Initializable e non vengono utilizzati direttamente.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configuraTabellaDocenti();
        configuraOrdinamentoDocenti();
    }

    /**
     * @brief Collega questo sotto-controller al controller principale.
     *
     * @param mainController riferimento al controller principale; può essere nullo
     * @post Il riferimento interno al controller principale coincide con quello ricevuto.
     * @note L'associazione non aggiorna automaticamente la tabella.
     */
    public void setMainController(MainViewController mainController) {
        this.mainController = mainController;
    }

    /**
     * @brief Configura le colonne, il ridimensionamento e la gestione della selezione della tabella dei docenti.
     * @details Imposta il ridimensionamento vincolato delle colonne, il messaggio per la tabella vuota e le factory delle celle. La colonna delle prenotazioni usa un pulsante che apre il dettaglio del docente della riga corrente.
     * @pre La tabella e le quattro colonne sono state iniettate tramite FXML.
     * @post Le colonne mostrano cognome, nome, e-mail e conteggio; un cambiamento di selezione richiama popolaCampiDocente().
     */
    private void configuraTabellaDocenti() {
        tabellaDocenti.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Label placeholder = new Label("Nessun docente registrato nell'archivio.");
        placeholder.getStyleClass().add("placeholder-label");
        tabellaDocenti.setPlaceholder(placeholder);

        colCognomeDocente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getCognome() != null ? c.getValue().getCognome() : ""));
        colNomeDocente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getNome() != null ? c.getValue().getNome() : ""));
        colEmailDocente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getEmail() != null ? c.getValue().getEmail() : ""));

        colPrenotazioniDocente.setCellValueFactory(c -> {
            int n = contaPrenotazioni(c.getValue());
            return new SimpleStringProperty(String.valueOf(n));
        });

        colPrenotazioniDocente.setCellFactory(colonna -> new TableCell<Docente, String>() {
            /**
             * @brief Pulsante riutilizzato dalla cella per visualizzare il conteggio e aprire il dettaglio.
             */
            private final Button btnContatore = new Button();

            {
                btnContatore.setOnAction(evento -> {
                    if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                        Docente doc = getTableView().getItems().get(getIndex());
                        mostraFinestraPrenotazioniDocente(doc);
                    }
                });
            }

            /**
             * @brief Aggiorna il contenuto grafico della cella delle prenotazioni.
             * @param valore valore testuale associato alla cella da JavaFX
             * @param empty true se la cella non rappresenta una riga di dati
             * @post Se la cella è vuota o l’indice non è valido, testo e grafica vengono rimossi; altrimenti viene mostrato il pulsante con il conteggio corrente e lo stile corrispondente.
             * @note Il conteggio viene ricalcolato usando il docente della riga corrente, non il parametro valore.
             */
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
                setAlignment(Pos.CENTER);
                setGraphic(btnContatore);
                setText(null);
            }
        });

        tabellaDocenti.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, sel) -> popolaCampiDocente(sel));
    }

    /**
     * @brief Calcola il numero di prenotazioni associate a un docente.
     * @param docente docente da cercare; può essere nullo
     * @return numero restituito dal gestore, oppure zero se il docente, il controller principale o il gestore non sono disponibili
     * @note Il valore zero può indicare sia l’assenza di prenotazioni sia l’indisponibilità dei riferimenti necessari.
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
     * @param docente docente di cui mostrare le prenotazioni; può essere nullo
     * @details La finestra modale mostra data, orario, aula, tipo, denominazione e fine ricorrenza. Consente anche di aprire la scheda prenotazioni filtrata per docente, se l'elenco non è vuoto.
     * @pre Per aprire la finestra, il metodo deve essere eseguito sul thread JavaFX.
     * @post Se i riferimenti e il gestore sono disponibili, viene mostrata la finestra modale fino alla sua chiusura.
     * @note Se il docente o il controller sono nulli, oppure il gestore non è disponibile, il metodo termina senza aprire la finestra. Il foglio di stile viene applicato solo se reperibile.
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
     * @brief Inizializza il selettore dei criteri di ordinamento.
     * @post Se il selettore è disponibile, contiene i quattro criteri previsti e il valore iniziale è Cognome e Nome.
     * @note Se il selettore è nullo, non viene eseguita alcuna operazione.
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
     * @brief Costruisce il comparatore corrispondente al criterio di ordinamento selezionato.
     * @return comparatore per cognome e nome, nome e cognome, e-mail o numero decrescente di prenotazioni con cognome come criterio secondario
     * @note Se il criterio non è disponibile o non è riconosciuto, viene usato l’ordinamento per cognome e nome. I confronti testuali ignorano le differenze tra maiuscole e minuscole.
     * @pre Per applicare il comparatore, i docenti e i campi confrontati devono essere non nulli.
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
     * @brief Riporta nei campi di input i dati del docente selezionato.
     * @param sel docente selezionato; può essere nullo
     * @pre Se sel non è nullo, i tre campi di input sono disponibili.
     * @post Se sel non è nullo, i campi mostrano i relativi dati (stringa vuota per valori nulli); altrimenti rimangono invariati.
     */
    private void popolaCampiDocente(Docente sel) {
        if (sel != null) {
            txtEmailDocente.setText(sel.getEmail() != null ? sel.getEmail() : "");
            txtNomeDocente.setText(sel.getNome() != null ? sel.getNome() : "");
            txtCognomeDocente.setText(sel.getCognome() != null ? sel.getCognome() : "");
        }
    }

    /**
     * @brief Svuota i campi di inserimento e modifica del docente.
     * @pre I tre campi di input sono stati iniettati tramite FXML.
     * @post I campi e-mail, nome e cognome sono vuoti.
     * @note Non modifica i filtri di ricerca, la selezione o l’archivio.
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
     * @pre docenti != null; la tabella è inizializzata e gli elementi sono compatibili con il comparatore corrente.
     * @post La tabella contiene una copia ordinata degli elementi ricevuti; la selezione precedente viene ripristinata se esiste un docente con la stessa e-mail, ignorando maiuscole e minuscole.
     * @note L'elenco ricevuto non viene riordinato direttamente. Il conteggio viene aggiornato tramite le factory delle celle.
     */
    public void aggiornaTabellaDocenti(List<Docente> docenti) {
        Docente docenteSelezionatoTabella = tabellaDocenti.getSelectionModel().getSelectedItem();
        String emailSelezionata = docenteSelezionatoTabella != null ? docenteSelezionatoTabella.getEmail() : null;

        List<Docente> ordinati = new ArrayList<>(docenti);
        ordinati.sort(getComparatoreCorrente());

        tabellaDocenti.setItems(FXCollections.observableArrayList(ordinati));
        tabellaDocenti.refresh();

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
     * @brief Gestisce la variazione del criterio di ordinamento.
     * @post Se la tabella e i suoi elementi sono disponibili, le righe correnti sono riordinate e la tabella viene aggiornata.
     * @note Non esegue una nuova ricerca nell’archivio; se la tabella o gli elementi non sono disponibili, termina senza operare.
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
     * @brief Gestisce l’inserimento di un nuovo docente.
     * @pre Per effettuare l’operazione, i campi FXML devono essere disponibili e il gestore deve risultare accessibile.
     * @post In caso di successo il gestore registra il docente, i campi vengono svuotati, le viste aggiornate e viene mostrata una conferma.
     * @note Se il controller o il gestore non sono disponibili, l’operazione non viene eseguita. Le RuntimeException intercettate sono comunicate tramite un messaggio di errore.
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
     * @brief Gestisce la modifica dei dati del docente selezionato, inclusa l’e-mail.
     * @pre Per procedere, il gestore deve essere disponibile e deve essere selezionato un docente nella tabella.
     * @post In caso di successo il gestore aggiorna i dati, le viste vengono aggiornate e il controller tenta di selezionare il docente tramite la nuova e-mail; viene mostrata una conferma.
     * @note L’identificazione iniziale usa la vecchia e-mail. La validazione e l’aggiornamento dell’archivio sono delegati al gestore; le RuntimeException intercettate sono mostrate all’utente. Se manca la selezione viene mostrato un errore.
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
     * @brief Gestisce la richiesta di eliminazione del docente selezionato.
     * @details Richiede conferma esplicita, informando l’utente dell’eliminazione prevista delle prenotazioni associate e indicandone il numero quando positivo.
     * @pre Per procedere, il gestore deve essere disponibile, un docente deve essere selezionato e l’utente deve confermare.
     * @post In caso di successo della rimozione delegata al gestore, la selezione e i campi vengono svuotati, le viste aggiornate e viene mostrata una conferma.
     * @note La rimozione a cascata è responsabilità del gestore. Se l’utente annulla non viene richiesta alcuna rimozione. Le RuntimeException intercettate durante la rimozione e l’aggiornamento sono mostrate all’utente.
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
     * @brief Esegue la ricerca dei docenti secondo i filtri inseriti.
     * @pre Per procedere, il gestore deve essere disponibile e i tre campi filtro devono essere inizializzati.
     * @post In caso di completamento, la tabella mostra i docenti restituiti dal gestore, ordinati secondo il criterio corrente; se non ci sono risultati viene mostrato un messaggio informativo.
     * @note I filtri sono passati al gestore nell’ordine nome, cognome, e-mail. Il metodo non intercetta localmente eventuali eccezioni della ricerca.
     */
    @FXML
    private void handleCercaDocenti() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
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
        if (filtrati.isEmpty()) {
            mainController.mostraInfo("Ricerca docenti", "Non sono stati trovati docenti corrispondenti ai criteri specificati.");
        }
    }

    /**
     * @brief Azzera i filtri di ricerca dei docenti.
     * @pre I tre campi filtro sono inizializzati.
     * @post I campi nome, cognome ed e-mail dei filtri sono vuoti; se il controller principale è disponibile, viene richiesto l’aggiornamento delle viste.
     * @note Non reimposta esplicitamente il criterio di ordinamento.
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
     * @brief Deseleziona il docente corrente e svuota i campi di input.
     * @pre La tabella e i tre campi di input sono inizializzati.
     * @post La tabella non ha una selezione e i campi di inserimento/modifica sono vuoti.
     * @note Non elimina docenti, non modifica i filtri di ricerca e non altera l’archivio.
     */
    @FXML
    private void handlePulisciCampiDocente() {
        tabellaDocenti.getSelectionModel().clearSelection();
        pulisciCampiInput();
    }
}