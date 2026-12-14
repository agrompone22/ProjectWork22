/**
 * @file ArchivioController.java
 * @brief Controller JavaFX dedicato alla barra superiore, contatori sintetici interattivi, tema e persistenza dell'archivio.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.App;
import it.unisa.diem.oop.progetto.persistenza.ArchivioFile;
import it.unisa.diem.oop.progetto.persistenza.DatiArchivio;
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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;
import javafx.util.Duration;

/**
 * @class ArchivioController
 * @brief Gestisce la barra superiore con riepilogo archivio, switch tema e comandi Salva / Carica (RF3.10, NF8).
 *
 * @author Gruppo 22
 */
public class ArchivioController implements Initializable {

    private static final String STILE_SALVATO = "badge-salvato";
    private static final String STILE_NON_SALVATO = "badge-non-salvato";
    private static final String STILE_KPI_ATTIVO = "kpi-chip-active";
    private static final String ICONA_LUNA = "icon-moon";
    private static final String ICONA_SOLE = "icon-sun";
    private static final DateTimeFormatter FORMATO_OROLOGIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private MainViewController mainController;

    @FXML private Label lblOrologioLive;
    @FXML private Label lblStatoArchivio;
    @FXML private HBox chipKpiPrenotazioni;
    @FXML private HBox chipKpiAule;
    @FXML private HBox chipKpiDocenti;
    @FXML private Label lblKpiPrenotazioni;
    @FXML private Label lblKpiAule;
    @FXML private Label lblKpiDocenti;
    @FXML private Button btnCambiaTema;
    @FXML private Region iconaTema;

    /**
     * @brief Inizializza la barra superiore avviando l'orologio live e aggiornando lo stato dell'archivio.
     *
     * @param url percorso utilizzato per risolvere i percorsi relativi dell'oggetto radice
     * @param rb  risorse utilizzate per localizzare l'oggetto radice
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        avviaOrologioLive();
        aggiornaStatoArchivio();
    }

    /**
     * @brief Avvia l'aggiornamento periodico dell'etichetta con data e ora correnti nella barra superiore.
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
     * @param mainController istanza di MainViewController
     */
    public void setMainController(MainViewController mainController) {
        this.mainController = mainController;
        aggiornaStatoArchivio();
    }

    /**
     * @brief Evidenzia il chip KPI corrispondente alla scheda attualmente attiva nel TabPane.
     *
     * @param indiceTab indice della scheda (0=Prenotazioni, 1=Aule, 2=Docenti)
     */
    public void evidenziaTabAttiva(int indiceTab) {
        impostaClasseKpi(chipKpiPrenotazioni, indiceTab == 0);
        impostaClasseKpi(chipKpiAule, indiceTab == 1);
        impostaClasseKpi(chipKpiDocenti, indiceTab == 2);
    }

    private void impostaClasseKpi(HBox chip, boolean attivo) {
        if (chip == null) {
            return;
        }
        chip.getStyleClass().remove(STILE_KPI_ATTIVO);
        if (attivo) {
            chip.getStyleClass().add(STILE_KPI_ATTIVO);
        }
    }

    /**
     * @brief Aggiorna l'icona del pulsante tema in base allo stato Chiaro/Scuro corrente.
     *
     * @param scuro {@code true} se è attivo il tema scuro
     */
    public void aggiornaStatoTema(boolean scuro) {
        if (iconaTema != null) {
            iconaTema.getStyleClass().removeAll(ICONA_LUNA, ICONA_SOLE);
            iconaTema.getStyleClass().add(scuro ? ICONA_SOLE : ICONA_LUNA);
        }
    }

    /**
     * @brief Aggiorna i contatori sintetici e l'indicatore di stato salvataggio.
     */
    public void aggiornaStatoArchivio() {
        GestorePrenotazioni gestore = mainController != null ? mainController.getGestore() : null;
        if (gestore != null) {
            if (lblKpiAule != null) {
                lblKpiAule.setText(String.valueOf(gestore.getElencoAule().size()));
            }
            if (lblKpiDocenti != null) {
                lblKpiDocenti.setText(String.valueOf(gestore.getElencoDocenti().size()));
            }
            if (lblKpiPrenotazioni != null) {
                lblKpiPrenotazioni.setText(String.valueOf(gestore.getElencoPrenotazioni().size()));
            }
        }
        if (lblStatoArchivio == null) {
            return;
        }
        boolean nonSalvato = gestore != null && gestore.isModificato();
        lblStatoArchivio.setText(nonSalvato ? "\u25CF Non salvato" : "\u25CF Salvato");
        lblStatoArchivio.setTooltip(new Tooltip(
                nonSalvato
                        ? "Ci sono modifiche non ancora salvate su file"
                        : "Tutte le modifiche sono salvate su file"
        ));
        lblStatoArchivio.getStyleClass().removeAll(STILE_SALVATO, STILE_NON_SALVATO);
        lblStatoArchivio.getStyleClass().add(nonSalvato ? STILE_NON_SALVATO : STILE_SALVATO);
    }

    /**
     * @brief Esegue il salvataggio immediato dell'archivio su file locale mostrando un toast di conferma.
     */
    public void eseguiSalvataggioRapido() {
        if (mainController == null || !mainController.verificaGestoreDisponibile()) {
            return;
        }
        try {
            mainController.getGestore().salvaArchivio();
            aggiornaStatoArchivio();
            mainController.mostraToast("Archivio salvato su file locale (Ctrl+S)");
        } catch (IOException | RuntimeException e) {
            mainController.mostraErrore("Errore salvataggio", e.getMessage());
        }
    }

    /**
     * @brief Seleziona la scheda Gestione aule al clic sul relativo indicatore nell'header.
     */
    @FXML
    private void handleApriTabAule() {
        if (mainController != null) {
            mainController.selezionaTabAule();
        }
    }

    /**
     * @brief Seleziona la scheda Gestione docenti al clic sul relativo indicatore nell'header.
     */
    @FXML
    private void handleApriTabDocenti() {
        if (mainController != null) {
            mainController.selezionaTabDocenti();
        }
    }

    /**
     * @brief Seleziona la scheda Gestione prenotazioni al clic sul relativo indicatore nell'header.
     */
    @FXML
    private void handleApriTabPrenotazioni() {
        if (mainController != null) {
            mainController.selezionaTabPrenotazioni();
        }
    }

    /**
     * @brief Alterna tra il tema chiaro e il tema scuro lineare.
     */
    @FXML
    private void handleCambiaTema() {
        if (mainController != null) {
            mainController.alternaTema();
        }
    }

    /**
     * @brief Gestisce il comando di salvataggio dell'archivio corrente su file locale.
     */
    @FXML
    private void handleSalvaArchivio() {
        eseguiSalvataggioRapido();
    }

    /**
     * @brief Gestisce il comando di caricamento di un file archivio selezionato tramite FileChooser.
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

        try {
            DatiArchivio nuoviDati = ArchivioFile.leggiDaFileEsistente(fileSelezionato);

            if (!mainController.chiediConfermaModificheNonSalvate()) {
                return;
            }

            File filePredefinito = new File(App.PERCORSO_ARCHIVIO);
            boolean stessoFileApp = fileSelezionato.getCanonicalFile().equals(filePredefinito.getCanonicalFile());

            mainController.getGestore().sostituisciArchivio(nuoviDati, !stessoFileApp);
            mainController.aggiornaTutto();
            mainController.mostraToast("Archivio caricato: \"" + fileSelezionato.getName() + "\"");
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            mainController.mostraErrore(
                    "Errore caricamento archivio",
                    "Il file selezionato non è valido, è danneggiato o non è leggibile.\nDettaglio: " + e.getMessage()
            );
        }
    }
}
