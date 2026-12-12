
/**
 * @file App.java
 * @brief Classe principale (entry point) dell'applicazione
 * JavaFX di gestione delle prenotazioni.
 */
package it.unisa.diem.oop.progetto;

import it.unisa.diem.oop.progetto.gui.MainViewController;
import it.unisa.diem.oop.progetto.persistenza.ArchivioFile;
import it.unisa.diem.oop.progetto.persistenza.InterfacciaArchivio;
import it.unisa.diem.oop.progetto.service.GestorePrenotazioni;
import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * @class App
 * @brief Classe responsabile dell'avvio dell'applicazione
 * per la gestione delle prenotazioni delle aule universitarie.
 *
 * @details Inizializza lo strato di persistenza, il servizio
 * applicativo e l'interfaccia grafica JavaFX.
 *
 * Si occupa del caricamento dell'archivio iniziale,
 * della configurazione della finestra principale e
 * dell'associazione tra il servizio applicativo
 * e il controller principale.
 *
 * Gestisce inoltre la richiesta di conferma alla chiusura
 * dell'applicazione in presenza di modifiche non salvate.
 *
 * @note Estende la classe Application di JavaFX.
 * @note La logica applicativa e' delegata al GestorePrenotazioni,
 * mentre la persistenza e' affidata ad ArchivioFile.
 *
 * @author Gruppo 22
 */
public class App extends Application {

    /** @brief Percorso del file utilizzato per la persistenza dell'archivio. */
    public static final String PERCORSO_ARCHIVIO = "archivio.obj";

    /** @brief Percorso della risorsa FXML relativa alla vista principale. */
    private static final String PERCORSO_FXML = "/it/unisa/diem/oop/progetto/gui/MainView.fxml";

    /** @brief Percorso del foglio di stile CSS dell'applicazione. */
    private static final String PERCORSO_CSS = "/it/unisa/diem/oop/progetto/gui/style.css";

    /** @brief Percorso dell'immagine utilizzata come icona dell'applicazione. */
    private static final String PERCORSO_LOGO = "/it/unisa/diem/oop/progetto/gui/UNISALOGO.png";

    /** @brief Titolo visualizzato nella finestra principale. */
    private static final String TITOLO_FINESTRA = "Gestione Prenotazioni Aule - UNISA DIEM";

    /** @brief Istanza del servizio responsabile della logica applicativa. */
    private GestorePrenotazioni gestore;

    /**
     * @brief Inizializza e avvia l'interfaccia grafica dell'applicazione.
     *
     * @details Esegue le seguenti operazioni:
     *
     * - Inizializza lo strato di persistenza su file.
     * - Crea il servizio applicativo GestorePrenotazioni.
     * - Tenta il caricamento dell'archivio esistente.
     * - Carica la vista principale mediante FXMLLoader.
     * - Collega il controller principale al servizio applicativo.
     * - Configura le dimensioni, lo stile e l'icona della finestra.
     * - Registra il gestore dell'evento di chiusura.
     * - Visualizza la finestra principale.
     *
     * @param stage finestra principale fornita dal runtime JavaFX
     *
     * @pre stage != null
     * @pre Il runtime JavaFX deve essere inizializzato.
     *
     * @post In caso di successo, il servizio applicativo e'
     * inizializzato e la finestra principale viene visualizzata.
     * @post Se il controller principale e' disponibile,
     * gli vengono associati lo Stage e il GestorePrenotazioni.
     * @post Viene configurata la richiesta di conferma
     * alla chiusura in presenza di modifiche non salvate.
     *
     * @throws IOException se la risorsa FXML non viene trovata
     * oppure il suo caricamento fallisce
     *
     * @note Gli errori durante il caricamento dell'archivio
     * vengono comunicati all'operatore mediante un dialogo
     * di avviso, senza interrompere direttamente l'avvio.
     * @note Il foglio di stile e il logo vengono applicati
     * soltanto se le rispettive risorse sono disponibili.
     * @note La chiusura dell'applicazione non comporta
     * il salvataggio automatico delle modifiche.
     */
    @Override
    public void start(Stage stage) throws IOException {
        InterfacciaArchivio archivio = new ArchivioFile(PERCORSO_ARCHIVIO);
        this.gestore = new GestorePrenotazioni(archivio);

        try {
            this.gestore.caricaArchivio();
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            mostraAvvisoErrore(
                    "Avviso archivio",
                    "Impossibile caricare l'archivio esistente; verra avviato un archivio vuoto.",
                    e.getMessage()
            );
        }

        URL fxmlUrl = getClass().getResource(PERCORSO_FXML);
        if (fxmlUrl == null) {
            throw new IOException("Impossibile trovare la risorsa FXML: " + PERCORSO_FXML);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        MainViewController controller = loader.getController();
        if (controller != null) {
            controller.setStage(stage);
            controller.setGestore(this.gestore);
        }

        Rectangle2D areaVisibile = Screen.getPrimary().getVisualBounds();
        double larghezza = Math.min(1360, areaVisibile.getWidth() * 0.94);
        double altezza = Math.min(820, areaVisibile.getHeight() * 0.92);

        Scene scene = new Scene(root, larghezza, altezza);
        URL cssUrl = getClass().getResource(PERCORSO_CSS);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        URL logoUrl = getClass().getResource(PERCORSO_LOGO);
        if (logoUrl != null) {
            stage.getIcons().add(new Image(logoUrl.toExternalForm()));
        }

        stage.setTitle(TITOLO_FINESTRA);
        stage.setMinWidth(1020);
        stage.setMinHeight(640);
        stage.setScene(scene);

        // Impedisce la chiusura accidentale in presenza di modifiche non salvate.
        stage.setOnCloseRequest(event -> {
            if (this.gestore != null && this.gestore.isModificato()) {
                Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
                conferma.setTitle("Modifiche non salvate");
                conferma.setHeaderText(null);
                conferma.setContentText("Ci sono modifiche non salvate su file. Vuoi uscire comunque?");
                if (conferma.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                    event.consume();
                }
            }
        });

        stage.show();
    }

    /**
     * @brief Mostra una finestra di avviso relativa a un errore.
     *
     * @details Utilizza un dialogo JavaFX di tipo WARNING
     * per comunicare all'operatore eventuali problemi
     * riscontrati durante l'inizializzazione dell'applicazione.
     *
     * @param titolo titolo della finestra di avviso
     * @param intestazione descrizione sintetica del problema
     * @param dettaglio informazioni aggiuntive sull'errore,
     * eventualmente nulle
     *
     * @pre Il runtime JavaFX deve essere inizializzato.
     * @post Viene visualizzata una finestra di avviso
     * e viene attesa la sua chiusura.
     *
     * @note Se il parametro dettaglio e' nullo,
     * viene utilizzata una stringa vuota.
     * @note Il metodo non modifica direttamente
     * i dati dell'archivio.
     */
    private void mostraAvvisoErrore(String titolo, String intestazione, String dettaglio) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titolo);
        alert.setHeaderText(intestazione);
        alert.setContentText(dettaglio != null ? dettaglio : "");
        alert.showAndWait();
    }

    /**
     * @brief Punto di ingresso standard dell'applicazione Java.
     *
     * @details Delega al runtime JavaFX l'avvio
     * dell'applicazione e la gestione del relativo ciclo di vita.
     *
     * @param args argomenti ricevuti dalla riga di comando
     *
     * @note Il metodo launch() avvia il runtime JavaFX,
     * che provvede successivamente a invocare start().
     * @see start(Stage)
     */
    public static void main(String[] args) {
        launch(args);
    }
}