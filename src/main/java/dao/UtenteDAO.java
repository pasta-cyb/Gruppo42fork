package dao;

import java.sql.SQLException;

/** Controllo delle credenziali degli utenti. */
public interface UtenteDAO {
    /** Restituisce true se login e password corrispondono. */
    boolean verificaCredenziali(String login, String password) throws SQLException;
}
