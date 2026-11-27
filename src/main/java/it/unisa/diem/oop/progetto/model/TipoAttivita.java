/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file TipoAttivita.java
 * @brief Definisce le tipologie di attivita ammesse per una prenotazione universitaria.
 */


package it.unisa.diem.oop.progetto.model;

/**
 *
 * @author gromp
 */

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
