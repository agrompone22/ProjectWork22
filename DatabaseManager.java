package applicazioneprogetto;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    // Crea il file prenotazioni.db nella root del progetto se non esiste
    private static final String URL = "jdbc:sqlite:prenotazioni.db";

    public static Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        // Attiva i vincoli di chiave esterna ad ogni connessione
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    // Metodo da chiamare all'avvio dell'app (es. nel main) per creare le tabelle se mancano
    public static void initDatabase() {
        String sqlAule = """
            CREATE TABLE IF NOT EXISTS aule (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL UNIQUE,
                capienza INTEGER NOT NULL
            );
        """;

        String sqlPrenotazioni = """
            CREATE TABLE IF NOT EXISTS prenotazioni (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                aula_id INTEGER NOT NULL,
                docente TEXT NOT NULL,
                data TEXT NOT NULL,
                ora_inizio TEXT NOT NULL,
                ora_fine TEXT NOT NULL,
                FOREIGN KEY (aula_id) REFERENCES aule(id) ON DELETE CASCADE
            );
        """;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlAule);
            stmt.execute(sqlPrenotazioni);
        } catch (SQLException e) {
            System.err.println("Errore inizializzazione DB: " + e.getMessage());
        }
    }
}