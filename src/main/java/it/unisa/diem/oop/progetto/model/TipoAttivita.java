
/**
 * @file TipoAttivita.java
 * @brief Definisce le tipologie di attivita' ammesse
 * per una prenotazione universitaria.
 */
package it.unisa.diem.oop.progetto.model;

/**
 * @brief Rappresenta le categorie di attivita'
 * prenotabili presso il dipartimento.
 *
 * @author Gruppo 22
 */
public enum TipoAttivita {

    /** @brief Attivita' didattica ordinaria. */
    LEZIONE,

    /** @brief Prova d'esame scritta, orale o pratica. */
    ESAME,

    /** @brief Incontro scientifico o conferenza. */
    SEMINARIO,

    /** @brief Altra tipologia di evento istituzionale. */
    ALTRO
}
