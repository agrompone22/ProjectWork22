/**
 * @file App.java
 * @brief Classe principale (entry point) dell'applicazione JavaFX di gestione prenotazioni.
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
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * @class App
 * @brief Inizializza la persistenza su file (.obj), il servizio applicativo e la finestra JavaFX responsiva.
 *
 * @author Gruppo 22
 */
public class App extends Application {

    /** Percorso predefinito del file locale dell'archivio. */
    public static final String PERCORSO_ARCHIVIO = "archivio.obj";

    private static final String PERCORSO_FXML = "/it/unisa/diem/oop/progetto/gui/MainView.fxml";
    private static final String PERCORSO_CSS = "/it/unisa/diem/oop/progetto/gui/style.css";
    private static final String PERCORSO_LOGO = "/it/unisa/diem/oop/progetto/gui/UNISALOGO.png";
    private static final String TITOLO_FINESTRA = "Gestione Prenotazioni Aule - UNISA";
    private static final double LARGHEZZA_PREFERITA = 1140.0;
    private static final double ALTEZZA_PREFERITA = 690.0;
    private static final double LARGHEZZA_MINIMA = 760.0;
    private static final double ALTEZZA_MINIMA = 500.0;

    private GestorePrenotazioni gestore;

    /**
     * @brief Avvia la scena principale adattandola alla risoluzione dello schermo e carica l'archivio locale.
     *
     * @param stage finestra principale fornita dal runtime JavaFX
     * @throws IOException se il caricamento del file FXML fallisce
     */
    @Override
    public void start(Stage stage) throws IOException {
        InterfacciaArchivio archivio = new ArchivioFile(PERCORSO_ARCHIVIO);
        this.gestore = new GestorePrenotazioni(archivio);

        String erroreAvvioArchivio = null;
        try {
            this.gestore.caricaArchivio();
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            erroreAvvioArchivio = (e.getMessage() != null && !e.getMessage().isEmpty())
                    ? e.getMessage()
                    : "Il file di archivio risulta danneggiato o incompatibile.";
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

        Rectangle2D areaSchermo = Screen.getPrimary().getVisualBounds();
        double larghezzaIniziale = Math.max(LARGHEZZA_MINIMA, Math.min(LARGHEZZA_PREFERITA, areaSchermo.getWidth() * 0.90));
        double altezzaIniziale = Math.max(ALTEZZA_MINIMA, Math.min(ALTEZZA_PREFERITA, areaSchermo.getHeight() * 0.88));

        Scene scene = new Scene(root, larghezzaIniziale, altezzaIniziale);
        URL cssUrl = getClass().getResource(PERCORSO_CSS);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.S, KeyCombination.SHORTCUT_DOWN),
                () -> {
                    if (controller != null) {
                        controller.salvaArchivioRapido();
                    }
                }
        );

        URL logoUrl = getClass().getResource(PERCORSO_LOGO);
        if (logoUrl != null) {
            stage.getIcons().add(new Image(logoUrl.toExternalForm()));
        }

        stage.setTitle(TITOLO_FINESTRA);
        stage.setMinWidth(LARGHEZZA_MINIMA);
        stage.setMinHeight(ALTEZZA_MINIMA);
        stage.setScene(scene);
        stage.centerOnScreen();

        stage.setOnCloseRequest(event -> {
            if (controller != null && !controller.chiediConfermaModificheNonSalvate()) {
                event.consume();
            }
        });

        stage.show();

        if (erroreAvvioArchivio != null) {
            mostraAvvisoErrore(
                    stage,
                    cssUrl,
                    "Archivio non valido o illeggibile",
                    "Impossibile leggere l'archivio salvato; è stato aperto un archivio vuoto.\n"
                    + "Puoi selezionare un altro file tramite il comando «Carica Archivio».",
                    erroreAvvioArchivio
            );
        }
    }

    /**
     * @brief Mostra una finestra di avviso in caso di errore di lettura dell'archivio all'avvio.
     *
     * @param owner        finestra principale proprietaria del dialogo
     * @param cssUrl       URL del foglio di stile CSS applicativo (opzionale)
     * @param titolo       titolo della finestra di avviso
     * @param intestazione testo di intestazione del messaggio
     * @param dettaglio    dettaglio tecnico dell'errore riscontrato
     */
    private void mostraAvvisoErrore(Stage owner, URL cssUrl, String titolo, String intestazione, String dettaglio) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.initOwner(owner);
        if (cssUrl != null) {
            alert.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
        }
        alert.setTitle(titolo);
        alert.setHeaderText(intestazione);
        alert.setContentText(dettaglio != null ? dettaglio : "");
        alert.showAndWait();
    }

    /**
     * @brief Punto di ingresso standard per l'avvio dell'applicazione JavaFX.
     *
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args) {
        launch(args);
    }
}
