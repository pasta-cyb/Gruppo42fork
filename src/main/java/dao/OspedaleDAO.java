package dao;

import model.Ospedale;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Operazioni sui dati salvati. I metodi restituiscono l'ospedale aggiornato. */
public interface OspedaleDAO {
    /** Carica i dati salvati. */
    Ospedale carica() throws SQLException;

    /** Inserisce un paziente. */
    Ospedale aggiungiPaziente(String codiceFiscale, String nome, String cognome) throws SQLException;

    /** Aggiorna nome e cognome del paziente. */
    Ospedale modificaPaziente(String codiceFiscale, String nome, String cognome) throws SQLException;

    /** Registra un ricovero dopo i controlli sulla disponibilita'. */
    Ospedale registraRicovero(String codiceFiscale, String codiceLetto,
                            LocalDateTime inizio, LocalDateTime prevista) throws SQLException;

    /** Modifica il ricovero con l'ID indicato. */
    Ospedale modificaRicovero(int id, String codiceLetto, LocalDateTime inizio,
                            LocalDateTime prevista, LocalDateTime effettiva) throws SQLException;

    /** Assegna un turno settimanale a un medico. */
    Ospedale aggiungiTurno(String loginMedico, DayOfWeek giorno, LocalTime inizio,
                         LocalTime fine) throws SQLException;

    /** Registra una prestazione di un medico durante un ricovero. */
    Ospedale registraPrestazione(int idRicovero, String loginMedico, String tipo,
                               LocalDateTime inizio, LocalDateTime fine) throws SQLException;

    /** Aggiorna l'esito di una prestazione del medico indicato. */
    Ospedale modificaEsito(int idPrestazione, String loginMedico, String esito) throws SQLException;
}
