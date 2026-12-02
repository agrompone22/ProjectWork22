/**
 * @file TipoAttivita.java
 * @brief Definisce le tipologie di attivita ammesse per una prenotazione universitaria.
 */
package it.unisa.diem.oop.progetto.model;

/**
 * @enum TipoAttivita
 * @brief Rappresenta le categorie di attivita prenotabili presso il dipartimento.
 */
public enum TipoAttivita {
    /** Attivita didattica ordinaria. */
    LEZIONE,
    /** Prova d'esame scritta, orale o pratica. */
    ESAME,
    /** Incontro scientifico o conferenza. */
    SEMINARIO,
    /** Altra tipologia di evento istituzionale. */
    ALTRO
}