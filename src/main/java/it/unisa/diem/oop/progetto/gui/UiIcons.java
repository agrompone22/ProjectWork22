/**
 * @file UiIcons.java
 * @brief Componenti grafici helper per icone vettoriali CSS, avatar docenti e badge ricorrenza.
 */
package it.unisa.diem.oop.progetto.gui;

import it.unisa.diem.oop.progetto.model.Docente;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * @class UiIcons
 * @brief Fornisce factory statiche per icone vettoriali nitide e celle tabellari curate in JavaFX 8.
 *
 * @author Gruppo 22
 */
public final class UiIcons {

    private static final int NUM_VARIANTI_AVATAR = 6;

    /**
     * @brief Costruttore privato per impedire l'istanziazione della classe di utilità.
     */
    private UiIcons() {
    }

    /**
     * @brief Crea una regione vettoriale scalata tramite regola CSS {@code -fx-shape}.
     *
     * @param iconStyleClass classe CSS che definisce la forma vettoriale (es. {@code icon-calendar})
     * @param dimensione     larghezza e altezza fissa in pixel
     * @return nodo {@link Region} dimensionato e stilizzato
     */
    public static Region creaIcona(String iconStyleClass, double dimensione) {
        Region icona = new Region();
        icona.setMinSize(dimensione, dimensione);
        icona.setPrefSize(dimensione, dimensione);
        icona.setMaxSize(dimensione, dimensione);
        icona.getStyleClass().add("svg-icon");
        if (iconStyleClass != null && !iconStyleClass.trim().isEmpty()) {
            icona.getStyleClass().add(iconStyleClass);
        }
        return icona;
    }

    /**
     * @brief Costruisce una cella tabellare composta da avatar circolare con iniziali pastello e testo docente.
     *
     * @param docente       docente da rappresentare (può essere {@code null})
     * @param testoMostrato etichetta testuale da visualizzare accanto all'avatar
     * @return contenitore {@link HBox} allineato a sinistra pronto per l'uso in una {@code TableCell}
     */
    public static HBox creaCellaDocenteConAvatar(Docente docente, String testoMostrato) {
        String iniziali = estraiIniziali(docente);
        String chiaveColore = (docente != null && docente.getEmail() != null)
                ? docente.getEmail().trim().toLowerCase()
                : iniziali;
        int variante = (chiaveColore.hashCode() & 0x7fffffff) % NUM_VARIANTI_AVATAR;

        Label avatar = new Label(iniziali);
        avatar.setMinSize(20.0, 20.0);
        avatar.setPrefSize(20.0, 20.0);
        avatar.setMaxSize(20.0, 20.0);
        avatar.setAlignment(Pos.CENTER);
        avatar.getStyleClass().addAll("docente-avatar", "avatar-" + variante);

        Label lblTesto = new Label(testoMostrato != null ? testoMostrato : "");
        lblTesto.getStyleClass().add("cell-primary-text");

        HBox contenitore = new HBox(8.0, avatar, lblTesto);
        contenitore.setAlignment(Pos.CENTER_LEFT);
        return contenitore;
    }

    /**
     * @brief Costruisce un badge compatto con icona di ripetizione e data di fine ricorrenza.
     *
     * @param dataFormattata stringa della data in formato {@code gg/mm/aaaa}
     * @return contenitore {@link HBox} stilizzato per la colonna ricorrenza
     */
    public static HBox creaBadgeRicorrenza(String dataFormattata) {
        Region icona = creaIcona("icon-repeat", 11.0);
        icona.setMinSize(12.0, 10.0);
        icona.setPrefSize(12.0, 10.0);
        icona.setMaxSize(12.0, 10.0);
        Label lblData = new Label(dataFormattata != null ? dataFormattata : "");
        lblData.getStyleClass().add("recurrence-pill-text");

        HBox pill = new HBox(5.0, icona, lblData);
        pill.setAlignment(Pos.CENTER_LEFT);
        pill.setMaxWidth(Region.USE_PREF_SIZE);
        pill.getStyleClass().add("recurrence-pill");
        return pill;
    }

    /**
     * @brief Crea un segnaposto visivo curato per tabelle vuote o filtri senza risultati.
     *
     * @param iconStyleClass classe CSS dell'icona vettoriale da mostrare nel cerchio centrale
     * @param titolo         messaggio principale breve
     * @param sottotitolo    suggerimento secondario operativo
     * @return contenitore {@link VBox} centrato pronto per {@code TableView.setPlaceholder(...)}
     */
    public static VBox creaEmptyState(String iconStyleClass, String titolo, String sottotitolo) {
        Region icona = creaIcona(iconStyleClass, 20.0);
        icona.getStyleClass().add("empty-state-svg");

        StackPane cerchio = new StackPane(icona);
        cerchio.setMinSize(44.0, 44.0);
        cerchio.setPrefSize(44.0, 44.0);
        cerchio.setMaxSize(44.0, 44.0);
        cerchio.getStyleClass().add("empty-state-icon-wrap");

        Label lblTitolo = new Label(titolo != null ? titolo : "");
        lblTitolo.getStyleClass().add("empty-state-title");

        Label lblSub = new Label(sottotitolo != null ? sottotitolo : "");
        lblSub.getStyleClass().add("empty-state-sub");
        lblSub.setWrapText(true);

        VBox box = new VBox(6.0, cerchio, lblTitolo, lblSub);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("empty-state-box");
        return box;
    }

    /**
     * @brief Ricava fino a due lettere iniziali dal nome e cognome del docente.
     *
     * @param docente docente di riferimento
     * @return iniziali in maiuscolo oppure {@code "?"} se assenti
     */
    private static String estraiIniziali(Docente docente) {
        if (docente == null) {
            return "?";
        }
        String nome = docente.getNome() != null ? docente.getNome().trim() : "";
        String cognome = docente.getCognome() != null ? docente.getCognome().trim() : "";

        StringBuilder sb = new StringBuilder();
        if (!nome.isEmpty()) {
            sb.append(Character.toUpperCase(nome.charAt(0)));
        }
        if (!cognome.isEmpty()) {
            sb.append(Character.toUpperCase(cognome.charAt(0)));
        }
        return sb.length() > 0 ? sb.toString() : "?";
    }
}
