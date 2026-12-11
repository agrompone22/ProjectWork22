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
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * @class App
 * @brief Inizializza la persistenza su file (.obj), il servizio applicativo e la finestra JavaFX principale.
 */
public class App extends Application {

    public static final String PERCORSO_ARCHIVIO = "archivio.obj";
    private static final String PERCORSO_FXML = "/it/unisa/diem/oop/progetto/gui/MainView.fxml";
    private static final String PERCORSO_CSS = "/it/unisa/diem/oop/progetto/gui/style.css";
    private static final String PERCORSO_LOGO = "/it/unisa/diem/oop/progetto/gui/UNISALOGO.png";
    private static final String TITOLO_FINESTRA = "Gestione Prenotazioni Aule - UNISA DIEM";

    private GestorePrenotazioni gestore;

    /**
     * @brief Avvia la scena principale e carica l'archivio se gia presente su disco.
     *
     * @param stage finestra principale fornita dal runtime JavaFX
     * @throws IOException se il caricamento del file FXML fallisce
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

    private void mostraAvvisoErrore(String titolo, String intestazione, String dettaglio) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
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