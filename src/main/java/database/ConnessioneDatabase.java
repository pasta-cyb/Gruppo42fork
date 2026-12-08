package database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Connessione con i parametri letti da database.properties. */
public class ConnessioneDatabase {
    private ConnessioneDatabase() {
    }

    /** Il chiamante deve chiudere la connessione dopo l'operazione. */
    public static Connection getConnessione() throws SQLException {
        Properties dati = new Properties();
        String percorso = System.getProperty("ospedale.config", "database.properties");
        try (FileInputStream file = new FileInputStream(percorso)) {
            dati.load(file);
        } catch (IOException e) {
            throw new SQLException("Configurare database.properties nella cartella del progetto.", e);
        }
        String url = dati.getProperty("url");
        String utente = dati.getProperty("utente");
        String password = dati.getProperty("password");
        if (url == null || utente == null || password == null) {
            throw new SQLException("Specificare url, utente e password in database.properties.");
        }
        DriverManager.setLoginTimeout(5);
        return DriverManager.getConnection(url, utente, password);
    }
}
