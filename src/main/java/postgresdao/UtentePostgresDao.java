package postgresdao;

import dao.UtenteDAO;
import database.ConnessioneDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Accesso agli utenti registrati in PostgreSQL. */
public class UtentePostgresDao implements UtenteDAO {
    @Override
    public boolean verificaCredenziali(String login, String password) throws SQLException {
        String sql = "SELECT login FROM utente WHERE login = ? AND password = ?";
        try (Connection connessione = ConnessioneDatabase.getConnessione();
             PreparedStatement comando = connessione.prepareStatement(sql)) {
            comando.setString(1, login);
            comando.setString(2, password);
            try (ResultSet risultato = comando.executeQuery()) {
                return risultato.next();
            }
        }
    }
}
