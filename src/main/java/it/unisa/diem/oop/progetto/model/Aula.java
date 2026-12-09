/**
 * @file Aula.java
 * @brief Rappresenta un'aula universitaria del dipartimento.
 */
package it.unisa.diem.oop.progetto.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * @class Aula
 * @brief Modella un'aula fisica prenotabile, identificata univocamente dal proprio codice.
 *
 * @author Gruppo 22
 * @invariant codice != null && !codice.isBlank()
 * @invariant nome != null && !nome.isBlank()
 * @invariant edificio != null && !edificio.isBlank()
 * @invariant capienza > 0
 */
public class Aula implements Serializable {

    private static final long serialVersionUID = 1L;

    private String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    /**
     * @brief Costruisce una nuova istanza di Aula validando tutti i campi obbligatori.
     *
     * @pre codice, nome ed edificio non devono essere null o vuoti; capienza > 0.
     * @post getCodice().equals(codice.trim()) && getNome().equals(nome.trim()) && getEdificio().equals(edificio.trim())
     *       && getPiano() == piano && getCapienza() == capienza
     * @param codice   codice identificativo univoco dell'aula
     * @param nome     nome descrittivo dell'aula
     * @param edificio edificio in cui si trova l'aula
     * @param piano    numero del piano (-1 seminterrato, 0 terra, 1 primo, ecc.)
     * @param capienza numero massimo di posti disponibili (strettamente maggiore di 0)
     * @throws IllegalArgumentException se uno dei campi obbligatori non è valido
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        setCodice(codice);
        setNome(nome);
        setEdificio(edificio);
        setPiano(piano);
        setCapienza(capienza);
    }

    /**
     * @brief Restituisce il codice univoco dell'aula.
     *
     * @return codice dell'aula
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Aggiorna il codice identificativo univoco dell'aula.
     *
     * @pre codice != null e non composto da soli spazi.
     * @post getCodice().equals(codice.trim())
     * @param codice nuovo codice identificativo
     * @throws IllegalArgumentException se il codice è nullo o vuoto
     */
    public void setCodice(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice dell'aula non può essere vuoto o nullo.");
        }
        this.codice = codice.trim();
    }

    /**
     * @brief Restituisce il nome descrittivo dell'aula.
     *
     * @return nome dell'aula
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     *
     * @pre nome != null e non composto da soli spazi.
     * @post getNome().equals(nome.trim())
     * @param nome nuovo nome dell'aula
     * @throws IllegalArgumentException se il nome è nullo o vuoto
     */
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere vuoto o nullo.");
        }
        this.nome = nome.trim();
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     *
     * @return edificio dell'aula
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Aggiorna l'edificio dell'aula.
     *
     * @pre edificio != null e non composto da soli spazi.
     * @post getEdificio().equals(edificio.trim())
     * @param edificio nuovo edificio
     * @throws IllegalArgumentException se l'edificio è nullo o vuoto
     */
    public void setEdificio(String edificio) {
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio dell'aula non può essere vuoto o nullo.");
        }
        this.edificio = edificio.trim();
    }

    /**
     * @brief Restituisce il numero del piano dell'aula.
     *
     * @return piano dell'aula
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Aggiorna il piano dell'aula.
     *
     * @post getPiano() == piano
     * @param piano nuovo numero di piano
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     *
     * @return numero massimo di posti
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna la capienza massima dell'aula.
     *
     * @pre capienza > 0
     * @post getCapienza() == capienza
     * @param capienza nuova capienza (strettamente maggiore di 0)
     * @throws IllegalArgumentException se la capienza è minore o uguale a zero
     */
    public void setCapienza(int capienza) {
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'aula deve essere un numero intero strettamente maggiore di 0.");
        }
        this.capienza = capienza;
    }

    /**
     * @brief Confronta due aule in base al loro codice identificativo (case-insensitive).
     *
     * @param o oggetto da confrontare
     * @return true se o è un'istanza di Aula con lo stesso codice, false altrimenti
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Aula)) {
            return false;
        }
        Aula aula = (Aula) o;
        return codice.equalsIgnoreCase(aula.codice);
    }

    /**
     * @brief Restituisce l'hash code calcolato sul codice identificativo dell'aula.
     *
     * @return valore hash coerente con equals
     */
    @Override
    public int hashCode() {
        return Objects.hash(codice.toLowerCase());
    }

    /**
     * @brief Restituisce una rappresentazione testuale sintetica dell'aula.
     *
     * @return stringa contenente codice, nome, collocazione e capienza dell'aula
     */
    @Override
    public String toString() {
        return codice + " - " + nome + " (" + edificio + ", piano " + piano + ", capienza " + capienza + ")";
    }
}