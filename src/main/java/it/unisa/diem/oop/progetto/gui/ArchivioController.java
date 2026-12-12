/**
 * @file ArchivioController.java
 * @brief Controller JavaFX dedicato alla barra superiore, contatori sintetici e persistenza dell'archivio.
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
 * @brief Gestisce la barra superiore con riepilogo archivio, stato modifiche e comandi Salva / Carica (RF3.10, NF8).
 *
 * @invariant STILE_SALVATO != null && STILE_NON_SALVATO != null && FORMATO_OROLOGIO != null
 * @invariant mainController == null || mainController.getGestore() != null
 * @author Gruppo 22
 */
public class ArchivioController implements Initializable {

    private static final String STILE_SALVATO = "badge-salvato";
    private static final String STILE_NON_SALVATO = "badge-non-salvato";
    private static final DateTimeFormatter FORMATO_OROLOGIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private MainViewController mainController;

    @FXML private Label lblOrologioLive;
    @FXML private Label lblStatoArchivio;
    @FXML private Label lblKpiAule;
    @FXML private Label lblKpiDocenti;
    @FXML private Label lblKpiPrenotazioni;

    /**
     * @brief Inizializza il controller dopo il caricamento della vista FXML.
     *
     * Avvia l'orologio live della barra superiore e imposta lo stato iniziale
     * dei contatori e del badge di salvataggio.
     *
     * @param url percorso usato per risolvere i riferimenti relativi della radice FXML (può essere null)
     * @param rb  risorse per la localizzazione della vista (può essere null)
     * @post L'orologio periodico è avviato (se lblOrologioLive != null) e le etichette di stato sono inizializzate.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        avviaOrologioLive();
        aggiornaStatoArchivio();
    }

    /**
     * @brief Avvia l'aggiornamento periodico dell'etichetta con data e ora correnti.
     *
     * @post Se lblOrologioLive != null, mostra data e ora nel formato dd/MM/yyyy HH:mm con aggiornamento ogni 15 secondi.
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
     * @pre mainController != null
     * @param mainController istanza di MainViewController che coordina l'applicazione
     * @post this.mainController == mainController e i contatori/stato archivio sono sincronizzati con il gestore.
     */
    public void setMainController(MainViewController mainController) {
        this.mainController = mainController;
        aggiornaStatoArchivio();
    }

    /**
     * @brief Aggiorna i contatori sintetici (KPI) e l'indicatore visivo di stato salvataggio.
     *
     * @post Se mainController != null e getGestore() != null, le label KPI riflettono le dimensioni correnti
     *       di aule, docenti e prenotazioni e lblStatoArchivio mostra lo stile coerente con isModificato().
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
     * @brief Gestisce la richiesta esplicita di salvataggio dell'archivio su file locale (RF3.10).
     *
     * @pre mainController != null && mainController.verificaGestoreDisponibile()
     * @post Se il salvataggio riesce, l'archivio è persistito su disco, gestore.isModificato() == false,
     *       il badge di stato è aggiornato a "Salvato" e viene mostrato un messaggio di conferma;
     *       in caso di errore viene mostrato un alert di errore.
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
     * @brief Gestisce il caricamento dell'archivio da un file selezionato dall'utente tramite FileChooser (RF3.10).
     *
     * Chiede conferma in presenza di modifiche non salvate, delega la lettura allo strato service
     * e aggiorna tutte le viste del controller principale.
     *
     * @pre mainController != null && mainController.verificaGestoreDisponibile()
     * @post Se l'utente seleziona un file valido e conferma, i dati in memoria sono sostituiti con quelli
     *       del file selezionato, l'intera interfaccia grafica è aggiornata e viene mostrato un messaggio informativo;
     *       in caso di file corrotto o non valido viene mostrato un alert di errore senza alterare i dati correnti.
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