
/**
 * @file ArchivioController.java
 * @brief Controller JavaFX dedicato alla barra superiore,
 * ai contatori sintetici e alla persistenza dell'archivio.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.App;
import it.unisa.diem.oop.progetto.service.GestorePrenotazioni;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.util.Duration;

/**
 * @class ArchivioController
 * @brief Gestisce il riepilogo dell'archivio, lo stato delle modifiche
 * e i comandi di salvataggio e caricamento (RF3.10, NF8).
 *
 * @details Il controller gestisce la barra superiore dell'applicazione,
 * visualizzando la data e l'ora correnti, il numero di aule,
 * docenti e prenotazioni e lo stato di salvataggio dell'archivio.
 *
 * Le operazioni di persistenza vengono delegate al servizio
 * applicativo GestorePrenotazioni attraverso il MainViewController.
 *
 * @invariant STILE_SALVATO != null
 * @invariant STILE_NON_SALVATO != null
 * @invariant FORMATO_OROLOGIO != null
 *
 * @note Il controller e' associato alla vista ArchivioView.fxml.
 * @note Durante l'inizializzazione, il controller principale
 * e il servizio applicativo possono non essere ancora disponibili.
 *
 * @author Gruppo 22
 */
public class ArchivioController implements Initializable {

    /** @brief Classe CSS utilizzata quando l'archivio risulta salvato. */
    private static final String STILE_SALVATO = "badge-salvato";

    /** @brief Classe CSS utilizzata in presenza di modifiche non salvate. */
    private static final String STILE_NON_SALVATO = "badge-non-salvato";

    /** @brief Formato italiano utilizzato per visualizzare data e ora. */
    private static final DateTimeFormatter FORMATO_OROLOGIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** @brief Riferimento al controller principale dell'applicazione. */
    private MainViewController mainController;

    /** @brief Etichetta contenente la data e l'ora correnti. */
    @FXML private Label lblOrologioLive;

    /** @brief Etichetta indicante lo stato di salvataggio dell'archivio. */
    @FXML private Label lblStatoArchivio;

    /** @brief Contatore del numero di aule registrate. */
    @FXML private Label lblKpiAule;

    /** @brief Contatore del numero di docenti registrati. */
    @FXML private Label lblKpiDocenti;

    /** @brief Contatore del numero di prenotazioni registrate. */
    @FXML private Label lblKpiPrenotazioni;

    /**
     * @brief Inizializza il controller dopo il caricamento della vista FXML.
     *
     * @details Avvia l'orologio della barra superiore e richiede
     * l'aggiornamento iniziale dei contatori e dello stato dell'archivio.
     *
     * @param url percorso utilizzato per risolvere i riferimenti
     * relativi della radice FXML, eventualmente nullo
     * @param rb risorse utilizzate per la localizzazione
     * della vista, eventualmente nulle
     *
     * @post Se lblOrologioLive non e' nulla, viene avviato
     * l'aggiornamento periodico dell'orologio.
     * @post Viene invocato il metodo aggiornaStatoArchivio().
     *
     * @note Il metodo viene invocato automaticamente dal FXMLLoader.
     * @note Il servizio applicativo potrebbe non essere
     * ancora associato al controller principale.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        avviaOrologioLive();
        aggiornaStatoArchivio();
    }

    /**
     * @brief Avvia l'aggiornamento periodico della data e dell'ora.
     *
     * @details Imposta inizialmente la data e l'ora correnti
     * nell'apposita etichetta e crea una Timeline JavaFX
     * con aggiornamento ogni 15 secondi.
     *
     * @post Se lblOrologioLive non e' nulla, l'etichetta
     * visualizza la data e l'ora nel formato dd/MM/yyyy HH:mm.
     * @post L'aggiornamento periodico viene avviato
     * con un numero indefinito di cicli.
     *
     * @note Se l'etichetta non e' disponibile,
     * il metodo termina senza effettuare operazioni.
     */
    private void avviaOrologioLive() {
        if (lblOrologioLive == null) {
            return;
        }
        lblOrologioLive.setText(LocalDateTime.now().format(FORMATO_OROLOGIO));
        Timeline orologio = new Timeline(new KeyFrame(Duration.seconds(15), e -> {
            lblOrologioLive.setText(LocalDateTime.now().format(FORMATO_OROLOGIO));
        }));
        orologio.setCycleCount(Animation.INDEFINITE);
        orologio.play();
    }

    /**
     * @brief Collega questo sotto-controller al controller principale.
     *
     * @details Memorizza il riferimento ricevuto e richiede
     * l'aggiornamento dello stato dell'archivio.
     *
     * @param mainController istanza di MainViewController
     * che coordina l'applicazione, eventualmente nulla
     *
     * @post this.mainController == mainController
     * @post Viene invocato il metodo aggiornaStatoArchivio().
     * @post Se il gestore e' disponibile, vengono aggiornati
     * i contatori presenti nella vista.
     *
     * @note Le operazioni di salvataggio e caricamento
     * richiedono un controller principale e un gestore disponibili.
     */
    public void setMainController(MainViewController mainController) {
        this.mainController = mainController;
        aggiornaStatoArchivio();
    }

    /**
     * @brief Aggiorna i contatori sintetici e l'indicatore
     * visivo dello stato di salvataggio.
     *
     * @details Recupera dal servizio applicativo il numero
     * di aule, docenti e prenotazioni registrati.
     *
     * Aggiorna inoltre il testo e lo stile CSS dell'indicatore
     * di salvataggio in funzione del valore di isModificato().
     *
     * @post Se il gestore e' disponibile, i contatori presenti
     * riflettono le dimensioni correnti delle collezioni.
     * @post Se sono presenti modifiche non salvate,
     * l'indicatore mostra il relativo messaggio e stile CSS.
     * @post In assenza di modifiche non salvate o del gestore,
     * l'indicatore visualizza "Salvato", se presente.
     *
     * @note I componenti grafici non disponibili vengono ignorati.
     * @note In assenza del gestore, i contatori non vengono aggiornati.
     * @note Il metodo non modifica i dati dell'archivio.
     */
    public void aggiornaStatoArchivio() {
        GestorePrenotazioni gestore = mainController != null ? mainController.getGestore() : null;
        if (gestore != null) {
            if (lblKpiAule != null) {
                lblKpiAule.setText("Aule: " + gestore.getElencoAule().size());
            }
            if (lblKpiDocenti != null) {
                lblKpiDocenti.setText("Docenti: " + gestore.getElencoDocenti().size());
            }
            if (lblKpiPrenotazioni != null) {
                lblKpiPrenotazioni.setText("Prenotazioni: " + gestore.getElencoPrenotazioni().size());
            }
        }
        if (lblStatoArchivio == null) {
            return;
        }
        boolean nonSalvato = gestore != null && gestore.isModificato();
        lblStatoArchivio.setText(nonSalvato ? "Modifiche non salvate" : "Salvato");
        lblStatoArchivio.getStyleClass().removeAll(STILE_SALVATO, STILE_NON_SALVATO);
        lblStatoArchivio.getStyleClass().add(nonSalvato ? STILE_NON_SALVATO : STILE_SALVATO);
    }

    /**
     * @brief Gestisce la richiesta esplicita di salvataggio
     * dell'archivio su file locale (RF3.10).
     *
     * @details Verifica la disponibilita' del servizio applicativo
     * e delega al GestorePrenotazioni il salvataggio dei dati.
     *
     * In caso di successo aggiorna lo stato dell'archivio
     * e mostra un messaggio di conferma all'operatore.
     *
     * @post Se il salvataggio riesce, l'archivio viene
     * scritto sul supporto persistente predefinito.
     * @post In caso di salvataggio riuscito,
     * isModificato() == false.
     * @post In caso di successo, viene aggiornato
     * l'indicatore di salvataggio.
     *
     * @note Se il controller principale o il gestore
     * non sono disponibili, l'operazione non viene eseguita.
     * @note Gli errori di salvataggio vengono intercettati
     * e comunicati mediante una finestra di dialogo.
     */
    @FXML
    private void handleSalvaArchivio() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        try {
            mainController.getGestore().salvaArchivio();
            aggiornaStatoArchivio();
            mainController.mostraInfo("Salvataggio completato", "L'archivio è stato salvato correttamente su file locale.");
        } catch (IOException | RuntimeException e) {
            mainController.mostraErrore("Errore salvataggio", e.getMessage());
        }
    }

    /**
     * @brief Gestisce il caricamento dell'archivio da un file
     * selezionato dall'operatore (RF3.10).
     *
     * @details Mostra un FileChooser per consentire
     * la selezione del file da caricare.
     *
     * Prima di sostituire i dati correnti, richiede
     * la conferma in presenza di modifiche non salvate (NF8).
     *
     * Confronta il percorso canonico del file selezionato
     * con quello dell'archivio predefinito per determinare
     * il valore del flag delle modifiche dopo il caricamento.
     *
     * @post Se il caricamento riesce, i dati in memoria
     * vengono sostituiti con quelli del file selezionato.
     * @post Se viene caricato l'archivio predefinito,
     * isModificato() == false.
     * @post Se viene caricato un archivio esterno,
     * isModificato() == true.
     * @post In caso di successo, viene richiesto
     * l'aggiornamento complessivo dell'interfaccia grafica
     * e viene mostrato un messaggio informativo.
     *
     * @note Se l'operatore annulla la selezione del file
     * o non conferma l'operazione, il caricamento non viene eseguito.
     * @note I formati proposti dal FileChooser sono .obj e .dat,
     * ma e' consentita anche la selezione di altri file.
     * @note Gli errori di lettura, deserializzazione e caricamento
     * vengono comunicati all'operatore mediante un dialogo.
     * @note Il caricamento di un archivio esterno non comporta
     * il salvataggio automatico nel file predefinito.
     */
    @FXML
    private void handleCaricaArchivio() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleziona file archivio da caricare");
        File dirCorrente = new File(".");
        if (dirCorrente.exists() && dirCorrente.isDirectory()) {
            fileChooser.setInitialDirectory(dirCorrente);
        }
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("File Archivio (*.obj, *.dat)", "*.obj", "*.dat"),
                new FileChooser.ExtensionFilter("Tutti i file (*.*)", "*.*")
        );

        File fileSelezionato = fileChooser.showOpenDialog(mainController.getStage());
        if (fileSelezionato == null) {
            return;
        }

        if (!mainController.chiediConfermaModificheNonSalvate()) {
            return;
        }

        try {
            File filePredefinito = new File(App.PERCORSO_ARCHIVIO);
            boolean stessoFileApp = fileSelezionato.getCanonicalFile().equals(filePredefinito.getCanonicalFile());

            mainController.getGestore().caricaArchivioDaFile(fileSelezionato, !stessoFileApp);
            mainController.aggiornaTutto();
            mainController.mostraInfo(
                    "Caricamento completato",
                    "Archivio caricato con successo dal file \"" + fileSelezionato.getName() + "\"."
            );
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            mainController.mostraErrore(
                    "Errore caricamento archivio",
                    "Il file selezionato non è valido, è danneggiato o non è leggibile.\nDettaglio: " + e.getMessage()
            );
        }
    }
}