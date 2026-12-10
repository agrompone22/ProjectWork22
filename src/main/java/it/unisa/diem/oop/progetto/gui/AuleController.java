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
 * @details Coordina i controlli grafici della gestione aule e delega le
 * operazioni sull'archivio al gestore accessibile tramite MainViewController.
 * Non gestisce direttamente la persistenza dei dati.
 *
 * @invariant Dopo il caricamento FXML, i controlli necessari alle operazioni
 * della vista sono disponibili.
 * @note Le operazioni sulla GUI devono essere eseguite nel JavaFX Application Thread.
 * @author Gruppo 22
 */
public class AuleController implements Initializable {

    /** @brief Criterio di ordinamento per codice. */
    private static final String ORDINE_CODICE = "Codice";
    /** @brief Criterio di ordinamento per nome. */
    private static final String ORDINE_NOME = "Nome";
    /** @brief Criterio di ordinamento per edificio, piano e codice. */
    private static final String ORDINE_EDIFICIO = "Edificio";
    /** @brief Criterio di ordinamento per capienza crescente. */
    private static final String ORDINE_CAPIENZA_CRESC = "Capienza crescente";
    /** @brief Criterio di ordinamento per capienza decrescente. */
    private static final String ORDINE_CAPIENZA_DECR = "Capienza decrescente";

    /** @brief Riferimento al controller principale, eventualmente null. */
    private MainViewController mainController;

    /** @brief Campo del filtro per codice aula. */
    @FXML private TextField txtFiltroCodiceAula;
    /** @brief Campo del filtro per nome aula. */
    @FXML private TextField txtFiltroNomeAula;
    /** @brief Campo del filtro per edificio. */
    @FXML private TextField txtFiltroEdificioAula;
    /** @brief Campo del filtro per capienza minima. */
    @FXML private TextField txtFiltroCapienzaAula;
    /** @brief Combo box per la selezione del criterio di ordinamento. */
    @FXML private ComboBox<String> cmbOrdineAule;

    /** @brief Campo di inserimento o modifica del codice aula. */
    @FXML private TextField txtCodiceAula;
    /** @brief Campo di inserimento o modifica del nome aula. */
    @FXML private TextField txtNomeAula;
    /** @brief Campo di inserimento o modifica dell'edificio. */
    @FXML private TextField txtEdificioAula;
    /** @brief Campo di inserimento o modifica del piano. */
    @FXML private TextField txtPianoAula;
    /** @brief Campo di inserimento o modifica della capienza. */
    @FXML private TextField txtCapienzaAula;

    /** @brief Tabella delle aule visualizzate. */
    @FXML private TableView<Aula> tabellaAule;
    /** @brief Colonna relativa al codice aula. */
    @FXML private TableColumn<Aula, String> colCodiceAula;
    /** @brief Colonna relativa al nome aula. */
    @FXML private TableColumn<Aula, String> colNomeAula;
    /** @brief Colonna relativa all'edificio. */
    @FXML private TableColumn<Aula, String> colEdificioAula;
    /** @brief Colonna relativa al piano. */
    @FXML private TableColumn<Aula, String> colPianoAula;
    /** @brief Colonna relativa alla capienza. */
    @FXML private TableColumn<Aula, String> colCapienzaAula;

    /**
     * @brief Inizializza i componenti grafici della sezione Gestione aule.
     * @details Configura le colonne della tabella, il listener di selezione, i criteri
     * di ordinamento e il ridimensionamento delle colonne.
     * @param url posizione della risorsa FXML, eventualmente null
     * @param rb risorse di localizzazione, eventualmente null
     * @pre I controlli FXML necessari alla tabella sono stati iniettati.
     * @post La tabella è configurata e, se presente, la combo di ordinamento è impostata su Codice.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configuraTabellaAule();
        configuraOrdinamentoAule();
        tabellaAule.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    /**
     * @brief Collega questo sotto-controller al controller principale.
     * @param mainController istanza di MainViewController da utilizzare; può essere null
     * @post this.mainController == mainController
     * @note Gli handler che richiedono il gestore non procedono se il controller principale è assente.
     */
    public void setMainController(MainViewController mainController) {
        this.mainController = mainController;
    }

    /**
     * @brief Configura la visualizzazione delle informazioni delle aule.
     * @details Imposta il placeholder, associa le colonne agli attributi del modello
     * Aula, personalizza la cella del codice e registra il listener di selezione.
     * @pre La tabella, le sue colonne e i campi di input necessari sono stati iniettati.
     * @post Le colonne visualizzano i dati delle aule e la selezione di un'aula ne popola i campi di input.
     */
    private void configuraTabellaAule() {
        Label placeholder = new Label("Nessuna aula presente nell'archivio.");
        placeholder.getStyleClass().add("placeholder-label");
        tabellaAule.setPlaceholder(placeholder);

        colCodiceAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() != null && c.getValue().getCodice() != null ? c.getValue().getCodice() : ""));
        colCodiceAula.setCellFactory(col -> new TableCell<Aula, String>() {
            /** @brief Etichetta grafica riutilizzata per rappresentare il codice aula. */
            private final Label tag = new Label();

            /**
             * @brief Aggiorna la rappresentazione grafica della cella del codice aula.
             * @param cod codice da visualizzare, eventualmente null
             * @param empty true se la cella è vuota, false altrimenti
             * @post La cella non mostra contenuto se vuota o priva di codice; altrimenti mostra il codice in un'etichetta centrata.
             */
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

    /**
     * @brief Imposta i criteri di ordinamento disponibili nella combo box.
     * @post Se la combo box è presente, contiene i cinque criteri previsti e il criterio predefinito è Codice.
     * @note Se la combo box non è presente, il metodo non esegue operazioni.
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
     * @brief Determina il comparatore corrispondente al criterio di ordinamento corrente.
     * @details Il confronto testuale ignora maiuscole e minuscole. A parità di nome
     * o capienza si usa il codice; per l'edificio si confrontano anche piano e codice.
     * @return comparatore delle aule relativo al criterio selezionato, oppure al codice se il criterio è assente o non riconosciuto
     * @note Per applicare il comparatore, le aule e gli attributi testuali coinvolti devono essere non nulli.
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
     * @brief Riporta nei campi di input i dati dell'aula selezionata.
     * @param sel aula selezionata, oppure null se non vi è selezione
     * @pre I campi di input dell'aula sono stati iniettati.
     * @post Se sel non è null, i campi mostrano i relativi dati; se sel è null, restano invariati.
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
     * @brief Svuota tutti i campi del modulo di inserimento e modifica delle aule.
     * @pre I cinque campi di input sono stati iniettati.
     * @post I campi codice, nome, edificio, piano e capienza sono vuoti.
     * @note Non modifica i filtri di ricerca né i dati dell'archivio.
     */
    private void pulisciCampiInput() {
        txtCodiceAula.clear();
        txtNomeAula.clear();
        txtEdificioAula.clear();
        txtPianoAula.clear();
        txtCapienzaAula.clear();
    }

    /**
     * @brief Aggiorna la tabella delle aule applicando il criterio di ordinamento corrente.
     * @details Crea una copia dell'elenco ricevuto, la ordina e aggiorna la tabella.
     * Tenta di ripristinare la selezione precedente confrontando il codice senza
     * distinguere maiuscole e minuscole.
     * @param aule elenco aggiornato delle aule da visualizzare
     * @pre aule != null; gli elementi e gli attributi utilizzati nel confronto non sono nulli.
     * @pre La tabella e i campi di input necessari sono stati iniettati.
     * @post La tabella contiene gli elementi di aule ordinati secondo il criterio corrente.
     * @post Se il codice precedentemente selezionato è ancora presente, la relativa aula viene selezionata e i suoi dati visualizzati nei campi.
     * @note L'ordine dell'elenco ricevuto come parametro non viene modificato.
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

    /**
     * @brief Gestisce la modifica del criterio di ordinamento delle aule.
     * @details Riordina gli elementi già presenti nella tabella senza richiedere
     * un nuovo elenco al gestore, mantenendo quindi l'eventuale insieme filtrato.
     * @post Se la tabella e il suo elenco sono disponibili, gli elementi visualizzati sono ordinati secondo il criterio corrente.
     * @note Se la tabella o il suo elenco non sono disponibili, non esegue operazioni.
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
     * @brief Gestisce la richiesta di inserimento di una nuova aula.
     * @details Legge i campi di input, converte piano e capienza in interi e delega
     * la creazione nell'archivio al gestore delle prenotazioni.
     * @pre I controlli FXML necessari sono stati iniettati.
     * @post In caso di successo, l'aula è registrata tramite il gestore, i campi sono svuotati e la vista viene aggiornata.
     * @note Se il gestore non è disponibile, l'operazione non viene eseguita.
     * @note Gli errori di formato numerico e le RuntimeException sono gestiti mostrando un messaggio all'utente.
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
     * @brief Gestisce la modifica dei dati dell'aula selezionata, incluso il codice.
     * @details Usa il codice dell'aula selezionata per identificarla e passa i nuovi
     * valori al gestore; dopo l'aggiornamento ricerca l'aula tramite il nuovo codice.
     * @pre I controlli FXML necessari sono stati iniettati.
     * @post In caso di successo, il gestore aggiorna l'aula, la vista viene aggiornata e l'aula modificata viene riselezionata se presente.
     * @note In assenza del gestore o di un'aula selezionata, non viene richiesta alcuna modifica.
     * @note Gli errori di formato numerico e le RuntimeException sono gestiti mostrando un messaggio all'utente.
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
     * @brief Gestisce la cancellazione dell'aula selezionata.
     * @details Richiede conferma all'utente prima di delegare la rimozione al gestore.
     * @pre I controlli FXML necessari sono stati iniettati.
     * @post In caso di successo, l'aula è rimossa tramite il gestore, la selezione e i campi vengono svuotati e la vista è aggiornata.
     * @note L'assenza del gestore, l'assenza di selezione o il rifiuto della conferma impediscono la richiesta di rimozione.
     * @note Le RuntimeException durante la rimozione e l'aggiornamento sono segnalate all'utente.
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
     * @brief Gestisce la ricerca delle aule secondo i filtri impostati dall'utente.
     * @details Passa al gestore i filtri su nome, codice, edificio e capienza minima.
     * Un campo capienza vuoto viene convertito in zero. I risultati sono ordinati
     * secondo il criterio corrente e visualizzati nella tabella.
     * @pre I controlli FXML necessari sono stati iniettati.
     * @post In caso di successo, la tabella mostra le aule restituite dal gestore, ordinate secondo il criterio corrente.
     * @note Se non vengono trovate aule, viene mostrato un messaggio informativo.
     * @note Se il gestore non è disponibile, la ricerca non viene eseguita.
     * @note Gli errori di formato numerico e le RuntimeException sono segnalati all'utente.
     */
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

    /**
     * @brief Azzera tutti i filtri di ricerca delle aule.
     * @pre I quattro campi dei filtri sono stati iniettati.
     * @post I campi dei filtri codice, nome, edificio e capienza minima sono vuoti.
     * @post Se il controller principale è presente, viene richiesto l'aggiornamento della vista.
     * @note Il criterio di ordinamento e i campi di inserimento non vengono modificati direttamente.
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
     * @brief Annulla la selezione corrente e svuota il modulo dei dati dell'aula.
     * @pre La tabella e i campi di input dell'aula sono stati iniettati.
     * @post Nessuna aula è selezionata e tutti i campi del modulo sono vuoti.
     * @note Non rimuove aule dall'archivio e non azzera i filtri di ricerca.
     */
    @FXML
    private void handlePulisciCampiAula() {
        tabellaAule.getSelectionModel().clearSelection();
        pulisciCampiInput();
    }
}