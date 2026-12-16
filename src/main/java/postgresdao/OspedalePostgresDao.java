package postgresdao;

import dao.OspedaleDAO;
import database.ConnessioneDatabase;
import model.*;
import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Operazioni PostgreSQL sui dati dell'ospedale. */
public class OspedalePostgresDao implements OspedaleDAO {
    @Override
    public Ospedale carica() throws SQLException {
        try (Connection connessione = ConnessioneDatabase.getConnessione()) {
            try {
                Ospedale dati = caricaDati(connessione);
                connessione.commit();
                return dati;
            } catch (SQLException | RuntimeException e) {
                connessione.rollback();
                throw e;
            }
        }
    }

    @Override
    public Ospedale aggiungiPaziente(String codiceFiscale, String nome, String cognome) throws SQLException {
        try (Connection connessione = ConnessioneDatabase.getConnessione()) {
            try {
                Ospedale dati = caricaDati(connessione);
                Paziente paziente = new Paziente(codiceFiscale, nome, cognome);
                dati.aggiungiPaziente(paziente);
                String sql = "INSERT INTO paziente (codice_fiscale, nome, cognome) VALUES (?, ?, ?)";
                try (PreparedStatement comando = connessione.prepareStatement(sql)) {
                    comando.setString(1, paziente.getCodiceFiscale());
                    comando.setString(2, paziente.getNome());
                    comando.setString(3, paziente.getCognome());
                    comando.executeUpdate();
                }
                connessione.commit();
                return dati;
            } catch (SQLException | RuntimeException e) {
                connessione.rollback();
                throw e;
            }
        }
    }

    @Override
    public Ospedale modificaPaziente(String codiceFiscale, String nome, String cognome) throws SQLException {
        try (Connection connessione = ConnessioneDatabase.getConnessione()) {
            try {
                Ospedale dati = caricaDati(connessione);
                Paziente paziente = cercaPaziente(dati, codiceFiscale);
                paziente.modificaAnagrafica(nome, cognome);
                String sql = "UPDATE paziente SET nome = ?, cognome = ? WHERE codice_fiscale = ?";
                try (PreparedStatement comando = connessione.prepareStatement(sql)) {
                    comando.setString(1, paziente.getNome());
                    comando.setString(2, paziente.getCognome());
                    comando.setString(3, paziente.getCodiceFiscale());
                    controllaAggiornamento(comando.executeUpdate());
                }
                connessione.commit();
                return dati;
            } catch (SQLException | RuntimeException e) {
                connessione.rollback();
                throw e;
            }
        }
    }

    @Override
    public Ospedale registraRicovero(String codiceFiscale, String codiceLetto,
                                     LocalDateTime inizio, LocalDateTime prevista) throws SQLException {
        try (Connection connessione = ConnessioneDatabase.getConnessione()) {
            try {
                Ospedale dati = caricaDati(connessione);
                Paziente paziente = cercaPaziente(dati, codiceFiscale);
                Letto letto = cercaLetto(dati, codiceLetto);
                Ricovero ricovero = new Ricovero(paziente, letto, inizio, prevista);
                dati.registraRicovero(ricovero);
                String sql = "INSERT INTO ricovero (paziente, letto, inizio, dimissione_prevista) VALUES (?, ?, ?, ?)";
                try (PreparedStatement comando = connessione.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    comando.setString(1, paziente.getCodiceFiscale());
                    comando.setString(2, letto.getCodiceLetto());
                    comando.setTimestamp(3, Timestamp.valueOf(inizio));
                    comando.setTimestamp(4, Timestamp.valueOf(prevista));
                    ricovero.assegnaId(inserisciConId(comando));
                }
                connessione.commit();
                return dati;
            } catch (SQLException | RuntimeException e) {
                connessione.rollback();
                throw e;
            }
        }
    }

    @Override
    public Ospedale modificaRicovero(int id, String codiceLetto, LocalDateTime inizio,
                                     LocalDateTime prevista, LocalDateTime effettiva) throws SQLException {
        try (Connection connessione = ConnessioneDatabase.getConnessione()) {
            try {
                Ospedale dati = caricaDati(connessione);
                Ricovero ricovero = cercaRicovero(dati, id);
                Letto letto = cercaLetto(dati, codiceLetto);
                dati.modificaRicovero(ricovero, letto, inizio, prevista, effettiva);
                String sql = "UPDATE ricovero SET letto = ?, inizio = ?, dimissione_prevista = ?, "
                        + "dimissione_effettiva = ? WHERE id = ?";
                try (PreparedStatement comando = connessione.prepareStatement(sql)) {
                    comando.setString(1, letto.getCodiceLetto());
                    comando.setTimestamp(2, Timestamp.valueOf(inizio));
                    comando.setTimestamp(3, Timestamp.valueOf(prevista));
                    if (effettiva == null) {
                        comando.setNull(4, Types.TIMESTAMP);
                    } else {
                        comando.setTimestamp(4, Timestamp.valueOf(effettiva));
                    }
                    comando.setInt(5, id);
                    controllaAggiornamento(comando.executeUpdate());
                }
                connessione.commit();
                return dati;
            } catch (SQLException | RuntimeException e) {
                connessione.rollback();
                throw e;
            }
        }
    }

    @Override
    public Ospedale aggiungiTurno(String loginMedico, DayOfWeek giorno, LocalTime inizio, LocalTime fine) throws SQLException {
        try (Connection connessione = ConnessioneDatabase.getConnessione()) {
            try {
                Ospedale dati = caricaDati(connessione);
                Medico medico = cercaMedico(dati, loginMedico);
                dati.aggiungiTurno(new Turno(giorno, inizio, fine, medico));
                String sql = "INSERT INTO turno (medico, giorno, ora_inizio, ora_fine) VALUES (?, ?, ?, ?)";
                try (PreparedStatement comando = connessione.prepareStatement(sql)) {
                    comando.setString(1, medico.getLogin());
                    comando.setInt(2, giorno.getValue());
                    comando.setTime(3, Time.valueOf(inizio));
                    comando.setTime(4, Time.valueOf(fine));
                    comando.executeUpdate();
                }
                connessione.commit();
                return dati;
            } catch (SQLException | RuntimeException e) {
                connessione.rollback();
                throw e;
            }
        }
    }

    @Override
    public Ospedale registraPrestazione(int idRicovero, String loginMedico, String tipo,
                                        LocalDateTime inizio, LocalDateTime fine) throws SQLException {
        try (Connection connessione = ConnessioneDatabase.getConnessione()) {
            try {
                Ospedale dati = caricaDati(connessione);
                Medico medico = cercaMedico(dati, loginMedico);
                Ricovero ricovero = cercaRicovero(dati, idRicovero);
                Prestazione prestazione = new Prestazione(tipo, inizio, fine, medico, ricovero);
                dati.registraPrestazione(prestazione);
                String sql = "INSERT INTO prestazione (ricovero, medico, tipo, inizio, fine, esito) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement comando = connessione.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    comando.setInt(1, idRicovero);
                    comando.setString(2, medico.getLogin());
                    comando.setString(3, prestazione.getTipo());
                    comando.setTimestamp(4, Timestamp.valueOf(inizio));
                    comando.setTimestamp(5, Timestamp.valueOf(fine));
                    comando.setString(6, prestazione.getEsito());
                    prestazione.assegnaId(inserisciConId(comando));
                }
                connessione.commit();
                return dati;
            } catch (SQLException | RuntimeException e) {
                connessione.rollback();
                throw e;
            }
        }
    }

    @Override
    public Ospedale modificaEsito(int idPrestazione, String loginMedico, String esito) throws SQLException {
        try (Connection connessione = ConnessioneDatabase.getConnessione()) {
            try {
                Ospedale dati = caricaDati(connessione);
                Prestazione prestazione = cercaPrestazione(dati, idPrestazione);
                Medico medico = cercaMedico(dati, loginMedico);
                dati.modificaEsito(medico, prestazione, esito);
                String sql = "UPDATE prestazione SET esito = ? WHERE id = ?";
                try (PreparedStatement comando = connessione.prepareStatement(sql)) {
                    comando.setString(1, prestazione.getEsito());
                    comando.setInt(2, idPrestazione);
                    controllaAggiornamento(comando.executeUpdate());
                }
                connessione.commit();
                return dati;
            } catch (SQLException | RuntimeException e) {
                connessione.rollback();
                throw e;
            }
        }
    }

    private Ospedale caricaDati(Connection connessione) throws SQLException {
        connessione.setAutoCommit(false);
        // Un'operazione alla volta, fino al commit o al rollback.
        try (Statement comando = connessione.createStatement()) {
            comando.execute("LOCK TABLE paziente, ricovero, turno, prestazione IN EXCLUSIVE MODE");
        }
        Ospedale dati = new Ospedale("Ospedale universitario");
        caricaReparti(connessione, dati);
        caricaStanze(connessione, dati);
        caricaLetti(connessione, dati);
        caricaUtenti(connessione, dati);
        caricaPazienti(connessione, dati);
        caricaRicoveri(connessione, dati);
        caricaTurni(connessione, dati);
        caricaPrestazioni(connessione, dati);
        return dati;
    }

    private int inserisciConId(PreparedStatement comando) throws SQLException {
        comando.executeUpdate();
        try (ResultSet chiavi = comando.getGeneratedKeys()) {
            if (!chiavi.next()) {
                throw new SQLException("ID del nuovo elemento non disponibile.");
            }
            return chiavi.getInt(1);
        }
    }

    private void controllaAggiornamento(int righe) throws SQLException {
        if (righe != 1) {
            throw new SQLException("L'elemento da aggiornare non e' stato trovato.");
        }
    }

    private void caricaReparti(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT nome FROM reparto ORDER BY nome");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                dati.aggiungiReparto(new Reparto(righe.getString("nome")));
            }
        }
    }

    private void caricaStanze(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT reparto, numero FROM stanza ORDER BY reparto, numero");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                Reparto reparto = cercaReparto(dati, righe.getString("reparto"));
                dati.aggiungiStanza(reparto, new Stanza(righe.getInt("numero")));
            }
        }
    }

    private void caricaLetti(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT codice, reparto, numero_stanza FROM letto ORDER BY codice");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                Reparto reparto = cercaReparto(dati, righe.getString("reparto"));
                int numero = righe.getInt("numero_stanza");
                Stanza stanza = cercaStanza(reparto, numero);
                dati.aggiungiLetto(new Letto(righe.getString("codice"), stanza));
            }
        }
    }

    private void caricaUtenti(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT login, password, ruolo, matricola, reparto FROM utente ORDER BY login");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                String login = righe.getString("login");
                String password = righe.getString("password");
                if ("MEDICO".equals(righe.getString("ruolo"))) {
                    Medico medico = new Medico(login, password, righe.getString("matricola"));
                    dati.aggiungiMedico(cercaReparto(dati, righe.getString("reparto")), medico);
                } else {
                    dati.aggiungiAmministratore(new Amministratore(login, password));
                }
            }
        }
    }

    private void caricaPazienti(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT codice_fiscale, nome, cognome FROM paziente ORDER BY codice_fiscale");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                dati.aggiungiPaziente(new Paziente(righe.getString("codice_fiscale"), righe.getString("nome"), righe.getString("cognome")));
            }
        }
    }

    private void caricaRicoveri(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT id, paziente, letto, inizio, dimissione_prevista, dimissione_effettiva FROM ricovero ORDER BY id");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                Paziente paziente = cercaPaziente(dati, righe.getString("paziente"));
                Letto letto = cercaLetto(dati, righe.getString("letto"));
                LocalDateTime inizio = righe.getTimestamp("inizio").toLocalDateTime();
                LocalDateTime prevista = righe.getTimestamp("dimissione_prevista").toLocalDateTime();
                Timestamp uscita = righe.getTimestamp("dimissione_effettiva");
                LocalDateTime effettiva = null;
                if (uscita != null) {
                    effettiva = uscita.toLocalDateTime();
                }
                Ricovero ricovero = new Ricovero(righe.getInt("id"), paziente, letto, inizio, prevista, effettiva);
                dati.registraRicovero(ricovero);
            }
        }
    }

    private void caricaTurni(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT medico, giorno, ora_inizio, ora_fine FROM turno ORDER BY id");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                Medico medico = cercaMedico(dati, righe.getString("medico"));
                DayOfWeek giorno = DayOfWeek.of(righe.getInt("giorno"));
                LocalTime inizio = righe.getTime("ora_inizio").toLocalTime();
                LocalTime fine = righe.getTime("ora_fine").toLocalTime();
                dati.aggiungiTurno(new Turno(giorno, inizio, fine, medico));
            }
        }
    }

    private void caricaPrestazioni(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT id, ricovero, medico, tipo, inizio, fine, esito FROM prestazione ORDER BY id");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                Medico medico = cercaMedico(dati, righe.getString("medico"));
                Ricovero ricovero = cercaRicovero(dati, righe.getInt("ricovero"));
                LocalDateTime inizio = righe.getTimestamp("inizio").toLocalDateTime();
                LocalDateTime fine = righe.getTimestamp("fine").toLocalDateTime();
                Prestazione prestazione = new Prestazione(righe.getInt("id"), righe.getString("tipo"),
                        inizio, fine, medico, ricovero, righe.getString("esito"));
                dati.registraPrestazione(prestazione);
            }
        }
    }

    private Stanza cercaStanza(Reparto reparto, int numero) {
        for (Stanza stanza : reparto.getStanze()) {
            if (stanza.getNumeroStanza() == numero) {
                return stanza;
            }
        }
        throw new IllegalArgumentException("Stanza non trovata nel database.");
    }

    private Reparto cercaReparto(Ospedale dati, String nome) {
        for (Reparto reparto : dati.getReparti()) {
            if (reparto.getNome().equalsIgnoreCase(nome)) {
                return reparto;
            }
        }
        throw new IllegalArgumentException("Reparto non trovato nel database.");
    }

    private Paziente cercaPaziente(Ospedale dati, String codiceFiscale) {
        for (Paziente paziente : dati.getPazienti()) {
            if (paziente.getCodiceFiscale().equalsIgnoreCase(codiceFiscale)) {
                return paziente;
            }
        }
        throw new IllegalArgumentException("Paziente non trovato nel database.");
    }

    private Ricovero cercaRicovero(Ospedale dati, int id) {
        for (Ricovero ricovero : dati.getRicoveri()) {
            if (ricovero.getId() == id) {
                return ricovero;
            }
        }
        throw new IllegalArgumentException("Ricovero non trovato nel database.");
    }

    private Letto cercaLetto(Ospedale dati, String codice) {
        for (Reparto reparto : dati.getReparti()) {
            for (Stanza stanza : reparto.getStanze()) {
                for (Letto letto : stanza.getLetti()) {
                    if (letto.getCodiceLetto().equalsIgnoreCase(codice)) {
                        return letto;
                    }
                }
            }
        }
        throw new IllegalArgumentException("Letto non trovato nel database.");
    }

    private Medico cercaMedico(Ospedale dati, String login) {
        for (Utente utente : dati.getUtenti()) {
            if (utente instanceof Medico && utente.getLogin().equals(login)) {
                return (Medico) utente;
            }
        }
        throw new IllegalArgumentException("Medico non trovato nel database.");
    }

    private Prestazione cercaPrestazione(Ospedale dati, int id) {
        for (Ricovero ricovero : dati.getRicoveri()) {
            for (Prestazione prestazione : ricovero.getPrestazioni()) {
                if (prestazione.getId() == id) {
                    return prestazione;
                }
            }
        }
        throw new IllegalArgumentException("Prestazione non trovata nel database.");
    }
}
