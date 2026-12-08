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
                Ospedale dati = inizia(connessione, false);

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
                Ospedale dati = inizia(connessione, true);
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
                Ospedale dati = inizia(connessione, true);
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
                Ospedale dati = inizia(connessione, true);
                Ricovero ricovero = new Ricovero(cercaPaziente(dati, codiceFiscale), cercaLetto(dati, codiceLetto),
                        inizio, prevista);
                dati.registraRicovero(ricovero);
                String sql = "INSERT INTO ricovero (paziente, letto, inizio, dimissione_prevista) VALUES (?, ?, ?, ?)";
                try (PreparedStatement comando = connessione.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    comando.setString(1, ricovero.getPaziente().getCodiceFiscale());
                    comando.setString(2, ricovero.getLetto().getCodiceLetto());
                    comando.setTimestamp(3, Timestamp.valueOf(inizio));
                    comando.setTimestamp(4, Timestamp.valueOf(prevista));
                    comando.executeUpdate();
                    ricovero.assegnaId(leggiId(comando));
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
                Ospedale dati = inizia(connessione, true);
                Ricovero ricovero = cercaRicovero(dati, id);
                dati.modificaRicovero(ricovero, cercaLetto(dati, codiceLetto), inizio, prevista, effettiva);
                String sql = "UPDATE ricovero SET letto = ?, inizio = ?, dimissione_prevista = ?, "
                        + "dimissione_effettiva = ? WHERE id = ?";
                try (PreparedStatement comando = connessione.prepareStatement(sql)) {
                    comando.setString(1, ricovero.getLetto().getCodiceLetto());
                    comando.setTimestamp(2, Timestamp.valueOf(inizio));
                    comando.setTimestamp(3, Timestamp.valueOf(prevista));
                    comando.setTimestamp(4, effettiva == null ? null : Timestamp.valueOf(effettiva));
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
                Ospedale dati = inizia(connessione, true);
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
                Ospedale dati = inizia(connessione, true);
                Prestazione prestazione = new Prestazione(tipo, inizio, fine, cercaMedico(dati, loginMedico),
                        cercaRicovero(dati, idRicovero));
                dati.registraPrestazione(prestazione);
                String sql = "INSERT INTO prestazione (ricovero, medico, tipo, inizio, fine, esito) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement comando = connessione.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    comando.setInt(1, idRicovero);
                    comando.setString(2, prestazione.getMedico().getLogin());
                    comando.setString(3, prestazione.getTipo());
                    comando.setTimestamp(4, Timestamp.valueOf(inizio));
                    comando.setTimestamp(5, Timestamp.valueOf(fine));
                    comando.setString(6, prestazione.getEsito());
                    comando.executeUpdate();
                    prestazione.assegnaId(leggiId(comando));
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
                Ospedale dati = inizia(connessione, true);
                Prestazione prestazione = cercaPrestazione(dati, idPrestazione);
                dati.modificaEsito(cercaMedico(dati, loginMedico), prestazione, esito);
                try (PreparedStatement comando = connessione.prepareStatement("UPDATE prestazione SET esito = ? WHERE id = ?")) {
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

    private Ospedale inizia(Connection connessione, boolean scrittura) throws SQLException {
        connessione.setAutoCommit(false);
        String modo = "SHARE";
        if (scrittura) {
            modo = "EXCLUSIVE";
        }
        // Evita che due istanze occupino lo stesso letto.
        try (Statement comando = connessione.createStatement()) {
            comando.execute("LOCK TABLE paziente, ricovero, turno, prestazione IN " + modo + " MODE");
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

    private int leggiId(PreparedStatement comando) throws SQLException {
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
                dati.aggiungiStanza(cercaReparto(dati, righe.getString("reparto")), new Stanza(righe.getInt("numero")));
            }
        }
    }

    private void caricaLetti(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT codice, reparto, numero_stanza FROM letto ORDER BY codice");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                Reparto reparto = cercaReparto(dati, righe.getString("reparto"));
                Stanza stanza = null;
                for (Stanza candidata : reparto.getStanze()) {
                    if (candidata.getNumeroStanza() == righe.getInt("numero_stanza")) {
                        stanza = candidata;
                    }
                }
                dati.aggiungiLetto(new Letto(righe.getString("codice"), stanza));
            }
        }
    }

    private void caricaUtenti(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT login, password, ruolo, matricola, reparto FROM utente ORDER BY login");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                if ("MEDICO".equals(righe.getString("ruolo"))) {
                    Medico medico = new Medico(righe.getString("login"), righe.getString("password"), righe.getString("matricola"));
                    dati.aggiungiMedico(cercaReparto(dati, righe.getString("reparto")), medico);
                } else {
                    dati.aggiungiAmministratore(new Amministratore(righe.getString("login"), righe.getString("password")));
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
                Timestamp effettiva = righe.getTimestamp("dimissione_effettiva");
                Ricovero ricovero = new Ricovero(righe.getInt("id"), cercaPaziente(dati, righe.getString("paziente")),
                        cercaLetto(dati, righe.getString("letto")), righe.getTimestamp("inizio").toLocalDateTime(),
                        righe.getTimestamp("dimissione_prevista").toLocalDateTime(),
                        effettiva == null ? null : effettiva.toLocalDateTime());
                dati.registraRicovero(ricovero);
            }
        }
    }

    private void caricaTurni(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT medico, giorno, ora_inizio, ora_fine FROM turno ORDER BY id");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                Medico medico = cercaMedico(dati, righe.getString("medico"));
                dati.aggiungiTurno(new Turno(DayOfWeek.of(righe.getInt("giorno")),
                        righe.getTime("ora_inizio").toLocalTime(), righe.getTime("ora_fine").toLocalTime(), medico));
            }
        }
    }

    private void caricaPrestazioni(Connection connessione, Ospedale dati) throws SQLException {
        try (PreparedStatement comando = connessione.prepareStatement("SELECT id, ricovero, medico, tipo, inizio, fine, esito FROM prestazione ORDER BY id");
             ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                Prestazione prestazione = new Prestazione(righe.getInt("id"), righe.getString("tipo"),
                        righe.getTimestamp("inizio").toLocalDateTime(), righe.getTimestamp("fine").toLocalDateTime(),
                        cercaMedico(dati, righe.getString("medico")), cercaRicovero(dati, righe.getInt("ricovero")),
                        righe.getString("esito"));
                dati.registraPrestazione(prestazione);
            }
        }
    }

    private Reparto cercaReparto(Ospedale dati, String nome) {
        for (Reparto elemento : dati.getReparti()) {
            if (elemento.getNome().equalsIgnoreCase(nome)) {
                return elemento;
            }
        }
        throw new IllegalArgumentException("Reparto non trovato nel database.");
    }

    private Paziente cercaPaziente(Ospedale dati, String codiceFiscale) {
        for (Paziente elemento : dati.getPazienti()) {
            if (elemento.getCodiceFiscale().equalsIgnoreCase(codiceFiscale)) {
                return elemento;
            }
        }
        throw new IllegalArgumentException("Paziente non trovato nel database.");
    }

    private Ricovero cercaRicovero(Ospedale dati, int id) {
        for (Ricovero elemento : dati.getRicoveri()) {
            if (elemento.getId() == id) {
                return elemento;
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
