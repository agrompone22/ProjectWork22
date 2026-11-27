/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file Docente.java
 * @brief Rappresenta un docente universitario del dipartimento.
 */
package it.unisa.diem.oop.progetto.model;

import java.io.Serializable;

/**
 *
 * @author gromp
 */

/**
 * @class Docente
 * @brief Modella un docente del dipartimento, identificato univocamente dalla propria e-mail istituzionale.
 */

public class Docente implements Serializable {
    private final String email;
    private String nome;
    private String cognome;

    /**
     * Costruisce una nuova istanza di Docente.
     *
     * @param email   e-mail istituzionale univoca del docente
     * @param nome    nome del docente
     * @param cognome cognome del docente
     */
    public Docente(String email, String nome, String cognome) {
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }

    /**
     * Restituisce l'e-mail istituzionale univoca del docente.
     *
     * @return e-mail del docente
     */
    public String getEmail() {
        return null;
    }

    /**
     * Restituisce il nome del docente.
     *
     * @return nome del docente
     */
    public String getNome() {
        return null;
    }

    /**
     * Aggiorna il nome del docente.
     *
     * @param nome nuovo nome del docente
     */
    public void setNome(String nome) {
    }

    /**
     * Restituisce il cognome del docente.
     *
     * @return cognome del docente
     */
    public String getCognome() {
        return null;
    }

    /**
     * Aggiorna il cognome del docente.
     *
     * @param cognome nuovo cognome del docente
     */
    public void setCognome(String cognome) {
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public String toString() {
        return null;
    }
}
