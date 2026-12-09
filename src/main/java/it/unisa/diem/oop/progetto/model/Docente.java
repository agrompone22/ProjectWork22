/**
 * @file Docente.java
 * @brief Rappresenta un docente universitario del dipartimento.
 */
package it.unisa.diem.oop.progetto.model;

import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @class Docente
 * @brief Modella un docente del dipartimento, identificato univocamente dalla propria e-mail istituzionale.
 *
 * @author Gruppo 22
 * @invariant email != null && !email.isBlank()
 * @invariant nome != null && !nome.isBlank()
 * @invariant cognome != null && !cognome.isBlank()
 * @invariant L'e-mail ha formato valido con dominio @unisa.it.
 */
public class Docente implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String DOMINIO_ISTITUZIONALE = "@unisa.it";
    private static final Pattern PATTERN_EMAIL_UNISA =
            Pattern.compile("^[A-Za-z0-9._%+-]+@unisa\\.it$", Pattern.CASE_INSENSITIVE);

    private String email;
    private String nome;
    private String cognome;

    /**
     * @brief Costruisce una nuova istanza di Docente.
     *
     * @pre email, nome e cognome non devono essere null o vuoti; l'e-mail deve avere formato istituzionale valido dopo trim().
     * @post getEmail().equals(email.trim()) && getNome().equals(nome.trim()) && getCognome().equals(cognome.trim())
     * @param email   e-mail istituzionale univoca del docente
     * @param nome    nome del docente
     * @param cognome cognome del docente
     * @throws IllegalArgumentException se email, nome o cognome sono nulli o vuoti oppure l'e-mail non è valida
     */
    public Docente(String email, String nome, String cognome) {
        setEmail(email);
        setNome(nome);
        setCognome(cognome);
    }

    /**
     * @brief Verifica e normalizza l'indirizzo e-mail istituzionale del docente.
     * @param email indirizzo e-mail da validare
     * @return e-mail ripulita dagli spazi esterni
     * @throws IllegalArgumentException se l'indirizzo è nullo, vuoto o non conforme al formato @unisa.it
     */
    private static String validaEmailUnisa(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'e-mail istituzionale non può essere vuota.");
        }
        String pulita = email.trim();
        if (!PATTERN_EMAIL_UNISA.matcher(pulita).matches()) {
            throw new IllegalArgumentException(
                    "L'e-mail del docente deve avere un formato valido e terminare con " + DOMINIO_ISTITUZIONALE + "."
            );
        }
        String parteLocale = pulita.substring(0, pulita.length() - DOMINIO_ISTITUZIONALE.length());
        if (parteLocale.startsWith(".") || parteLocale.endsWith(".") || parteLocale.contains("..")) {
            throw new IllegalArgumentException(
                    "L'e-mail del docente presenta punti non validi nella parte locale."
            );
        }
        return pulita;
    }

    /**
     * @brief Restituisce l'e-mail istituzionale univoca del docente.
     *
     * @return e-mail del docente
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Aggiorna l'e-mail istituzionale del docente previa validazione del dominio @unisa.it.
     *
     * @pre email non nulla e con formato istituzionale valido dopo trim().
     * @post getEmail().equals(email.trim())
     * @param email nuovo indirizzo e-mail istituzionale
     * @throws IllegalArgumentException se l'indirizzo è nullo, vuoto o non valido
     */
    public void setEmail(String email) {
        this.email = validaEmailUnisa(email);
    }

    /**
     * @brief Restituisce il nome del docente.
     *
     * @return nome del docente
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Aggiorna il nome del docente.
     *
     * @pre nome != null e non composto da soli spazi.
     * @post getNome().equals(nome.trim())
     * @param nome nuovo nome del docente
     * @throws IllegalArgumentException se nome e' nullo o vuoto
     */
    public void setNome(String nome) {
        if (nome == null || nome.trim().codePoints().allMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Il nome del docente non può essere vuoto.");
        }
        this.nome = nome.trim();
    }

    /**
     * @brief Restituisce il cognome del docente.
     *
     * @return cognome del docente
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Aggiorna il cognome del docente.
     *
     * @pre cognome != null e non composto da soli spazi.
     * @post getCognome().equals(cognome.trim())
     * @param cognome nuovo cognome del docente
     * @throws IllegalArgumentException se cognome e' nullo o vuoto
     */
    public void setCognome(String cognome) {
        if (cognome == null || cognome.trim().codePoints().allMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Il cognome del docente non può essere vuoto.");
        }
        this.cognome = cognome.trim();
    }

    /**
     * @brief Confronta due docenti in base alla loro e-mail istituzionale (case-insensitive).
     *
     * @param o oggetto da confrontare
     * @return true se o e' un'istanza di Docente con la stessa e-mail, false altrimenti
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Docente)) {
            return false;
        }
        Docente docente = (Docente) o;
        return email.equalsIgnoreCase(docente.email);
    }

    /**
     * @brief Restituisce l'hash code calcolato sull'e-mail del docente.
     *
     * @return valore hash coerente con equals
     */
    @Override
    public int hashCode() {
        return Objects.hash(email.toLowerCase(Locale.ROOT));
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     *
     * @return stringa contenente cognome, nome ed e-mail del docente
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }
}
