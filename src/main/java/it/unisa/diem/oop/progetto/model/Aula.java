/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file Aula.java
 * @brief Rappresenta un'aula universitaria del dipartimento.
 */

package it.unisa.diem.oop.progetto.model;
import java.io.Serializable;
/**
 *
 * @author gromp
 */

/**
 * @class Aula
 * @brief Modella un'aula fisica prenotabile, identificata univocamente dal proprio codice.
 */
public class Aula implements Serializable {
    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    
    
    /**
     * Costruisce una nuova istanza di Aula.
     *
     * @param codice   codice identificativo univoco dell'aula
     * @param nome     nome descrittivo dell'aula
     * @param edificio edificio in cui si trova l'aula
     * @param piano    numero del piano (-1 seminterrato, 0 terra, 1 primo, ecc.)
     * @param capienza numero massimo di posti disponibili
     */
    
    
    public Aula(String codice, String nome, String edificio, int piano, int capienza){
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }
    
    /**
     * Restituisce il codice univoco dell'aula.
     *
     * @return codice dell'aula
     */
    public String getCodice() {
        return null;
    }

    /**
     * Restituisce il nome dell'aula.
     *
     * @return nome dell'aula
     */
    public String getNome() {
        return null;
    }

    /**
     * Aggiorna il nome dell'aula.
     *
     * @param nome nuovo nome dell'aula
     */
    public void setNome(String nome) {
    }

    /**
     * Restituisce l'edificio in cui si trova l'aula.
     *
     * @return edificio dell'aula
     */
    public String getEdificio() {
        return null;
    }

    /**
     * Aggiorna l'edificio dell'aula.
     *
     * @param edificio nuovo edificio
     */
    public void setEdificio(String edificio) {
    }

    /**
     * Restituisce il numero del piano dell'aula.
     *
     * @return piano dell'aula
     */
    public int getPiano() {
        return 0;
    }

    /**
     * Aggiorna il piano dell'aula.
     *
     * @param piano nuovo numero di piano
     */
    public void setPiano(int piano) {
    }

    /**
     * Restituisce la capienza massima dell'aula.
     *
     * @return numero di posti
     */
    public int getCapienza() {
        return 0;
    }

    /**
     * Aggiorna la capienza massima dell'aula.
     *
     * @param capienza nuova capienza
     */
    public void setCapienza(int capienza) {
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



