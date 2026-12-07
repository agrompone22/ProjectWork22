/**
 * @file Docente.java
 * @brief Rappresenta un docente universitario del dipartimento.
 */
package it.unisa.diem.oop.progetto.model;

import java.io.Serializable;

/**
 * @class Docente
 * @brief Modella un docente del dipartimento, identificato univocamente dalla propria e-mail istituzionale.
 *
 * @invariant email != null && !email.isBlank()
 * @invariant nome != null && !nome.isBlank()
 * @invariant cognome != null && !cognome.isBlank()
 */
public class Docente implements Serializable {

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Costruisce una nuova istanza di Docente.
     *
     * @pre email, nome e cognome non devono essere null o vuoti.
     * @post getEmail().equals(email) && getNome().equals(nome) && getCognome().equals(cognome)
     * @param email   e-mail istituzionale univoca del docente
     * @param nome    nome del docente
     * @param cognome cognome del docente
     * @throws IllegalArgumentException se email, nome o cognome sono nulli o vuoti
     */
    public Docente(String email, String nome, String cognome) {
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }

    /**
     * @brief Restituisce l'e-mail istituzionale univoca del docente.
     *
     * @return e-mail del docente
     */
    public String getEmail() {
        return null;
    }

    /**
     * @brief Restituisce il nome del docente.
     *
     * @return nome del docente
     */
    public String getNome() {
        return null;
    }

    /**
     * @brief Aggiorna il nome del docente.
     *
     * @pre nome != null e non composto da soli spazi.
     * @post getNome().equals(nome)
     * @param nome nuovo nome del docente
     * @throws IllegalArgumentException se nome e' nullo o vuoto
     */
    public void setNome(String nome) {
    }

    /**
     * @brief Restituisce il cognome del docente.
     *
     * @return cognome del docente
     */
    public String getCognome() {
        return null;
    }

    /**
     * @brief Aggiorna il cognome del docente.
     *
     * @pre cognome != null e non composto da soli spazi.
     * @post getCognome().equals(cognome)
     * @param cognome nuovo cognome del docente
     * @throws IllegalArgumentException se cognome e' nullo o vuoto
     */
    public void setCognome(String cognome) {
    }

    /**
     * @brief Confronta due docenti in base alla loro e-mail istituzionale (case-insensitive).
     *
     * @param o oggetto da confrontare
     * @return true se o e' un'istanza di Docente con la stessa e-mail, false altrimenti
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Restituisce l'hash code calcolato sull'e-mail del docente.
     *
     * @return valore hash coerente con equals
     */
    @Override
    public int hashCode() {
        return 0;
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     *
     * @return stringa contenente cognome, nome ed e-mail del docente
     */
    @Override
    public String toString() {
        return null;
    }
}