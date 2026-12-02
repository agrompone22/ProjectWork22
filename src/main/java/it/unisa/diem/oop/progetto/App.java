/**
 * @file App.java
 * @brief Classe principale (entry point) dell'applicazione JavaFX.
 */
package it.unisa.diem.oop.progetto;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * @class App
 * @brief Punto di avvio dell'applicazione JavaFX per la gestione delle prenotazioni aule.
 */
public class App extends Application {

    /**
     * @brief Inizializza e visualizza la finestra principale dell'applicazione.
     *
     * @param stage finestra principale fornita dal runtime JavaFX
     */
    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new StackPane(new Label("Gestione Prenotazioni Aule")), 600, 400);
        stage.setTitle("Gestione Prenotazioni Aule - UNISA DIEM");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * @brief Punto di ingresso standard dell'applicazione Java.
     *
     * @param args argomenti passati da riga di comando
     */
    public static void main(String[] args) {
        launch(args);
    }
}