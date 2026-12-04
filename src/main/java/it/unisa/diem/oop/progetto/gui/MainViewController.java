/**
 * @file MainViewController.java
 * @brief Controller principale dell'interfaccia grafica JavaFX.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.service.GestorePrenotazioni;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;

/**
 * @class MainViewController
 * @brief Gestisce la finestra principale e coordina le operazioni con GestorePrenotazioni.
 */
public class MainViewController implements Initializable {

    private GestorePrenotazioni gestore;

    /**
     * @brief Inizializza il controller dopo il caricamento del file FXML.
     *
     * @param url percorso utilizzato per risolvere i percorsi relativi dell'oggetto radice
     * @param rb  risorse utilizzate per localizzare l'oggetto radice
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    /**
     * @brief Collega il controller al servizio centrale della logica applicativa.
     *
     * @param gestore istanza di GestorePrenotazioni
     */
    public void setGestore(GestorePrenotazioni gestore) {
    }

    /**
     * @brief Restituisce il gestore delle prenotazioni associato al controller.
     *
     * @return istanza di GestorePrenotazioni
     */
    public GestorePrenotazioni getGestore() {
        return null;
    }

    /**
     * @brief Aggiorna i dati visualizzati in tutte le sezioni dell'interfaccia.
     */
    public void aggiornaTutto() {
    }
}