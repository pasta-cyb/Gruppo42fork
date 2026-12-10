package controller;

import dao.OspedaleDAO;
import dao.UtenteDAO;
import postgresdao.OspedalePostgresDao;
import postgresdao.UtentePostgresDao;
import java.sql.SQLException;

import model.Amministratore;
import model.Letto;
import model.Medico;
import model.Ospedale;
import model.Paziente;
import model.Prestazione;
import model.Reparto;
import model.Ricovero;
import model.Stanza;
import model.Turno;
import model.Utente;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

/** Gestisce le operazioni richieste dalle finestre. */
public class Controller {
    private static final DateTimeFormatter FORMATO_DATA_ORA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final String[] GIORNI = {"Lunedì", "Martedì", "Mercoledì", "Giovedì",
        "Venerdì", "Sabato", "Domenica"};

    private Ospedale ospedale;
    private Utente utenteCorrente;
    private OspedaleDAO ospedaleDAO;
    private UtenteDAO utenteDAO;

    public Controller() {
        this(true);
    }

    /** Con false usa i dati in memoria, senza salvataggi. */
    public Controller(boolean usaDatabase) {
        if (usaDatabase) {
            ospedaleDAO = new OspedalePostgresDao();
            utenteDAO = new UtentePostgresDao();
            try {
                ospedale = ospedaleDAO.carica();
            } catch (SQLException e) {
                throw new IllegalStateException("Impossibile aprire il database. Verificare database.properties "
                        + "e l'esecuzione degli script SQL.", e);
            }
        } else {
            ospedale = new Ospedale("Ospedale universitario");
            caricaDatiIniziali();
        }
    }

    public boolean login(String login, String password) {
        utenteCorrente = null;
        if (utenteDAO != null) {
            try {
                if (!utenteDAO.verificaCredenziali(login, password)) {
                    return false;
                }
                ospedale = ospedaleDAO.carica();
            } catch (SQLException e) {
                throw erroreDatabase(e);
            }
        }
        utenteCorrente = ospedale.autentica(login, password);
        return utenteCorrente != null;
    }

    public void logout() {
        utenteCorrente = null;
    }

    public boolean isAmministratore() {
        return utenteCorrente instanceof Amministratore;
    }

    public boolean isMedico() {
        return utenteCorrente instanceof Medico;
    }

    public String getLoginUtenteCorrente() {
        if (utenteCorrente == null) {
            return "";
        }
        return utenteCorrente.getLogin();
    }

    public List<String> getReparti() {
        controllaAccesso();
        List<String> risultato = new ArrayList<>();
        for (Reparto reparto : ospedale.getReparti()) {
            risultato.add(reparto.getNome());
        }
        return risultato;
    }

    public List<String> getLetti() {
        controllaAccesso();
        List<String> risultato = new ArrayList<>();
        for (Reparto reparto : ospedale.getReparti()) {
            for (Stanza stanza : reparto.getStanze()) {
                for (Letto letto : stanza.getLetti()) {
                    risultato.add(letto.getCodiceLetto());
                }
            }
        }
        return risultato;
    }

    public List<String> getPazienti() {
        controllaAmministratore();
        List<String> risultato = new ArrayList<>();
        for (Paziente paziente : ospedale.getPazienti()) {
            risultato.add(descriviPaziente(paziente));
        }
        return risultato;
    }

    public void aggiungiPaziente(String codiceFiscale, String nome, String cognome) {
        controllaAmministratore();
        if (ospedaleDAO == null) {
            ospedale.aggiungiPaziente(new Paziente(codiceFiscale, nome, cognome));
        } else {
            try {
                aggiornaDati(ospedaleDAO.aggiungiPaziente(codiceFiscale, nome, cognome));
            } catch (SQLException e) {
                throw erroreDatabase(e);
            }
        }
    }

    public void modificaPaziente(int indicePaziente, String nome, String cognome) {
        controllaAmministratore();
        List<Paziente> pazienti = ospedale.getPazienti();
        controllaIndice(indicePaziente, pazienti.size());
        Paziente paziente = pazienti.get(indicePaziente);
        if (ospedaleDAO == null) {
            paziente.modificaAnagrafica(nome, cognome);
        } else {
            try {
                aggiornaDati(ospedaleDAO.modificaPaziente(paziente.getCodiceFiscale(), nome, cognome));
            } catch (SQLException e) {
                throw erroreDatabase(e);
            }
        }
    }

    public String[] getDatiPaziente(int indicePaziente) {
        controllaAmministratore();
        List<Paziente> pazienti = ospedale.getPazienti();
        controllaIndice(indicePaziente, pazienti.size());
        Paziente paziente = pazienti.get(indicePaziente);
        return new String[]{paziente.getCodiceFiscale(), paziente.getNome(), paziente.getCognome()};
    }

    public List<String> getRicoveri() {
        controllaAmministratore();
        List<String> risultato = new ArrayList<>();
        for (Ricovero ricovero : ospedale.getRicoveri()) {
            risultato.add(descriviRicovero(ricovero));
        }
        return risultato;
    }

    public void registraRicovero(int indicePaziente, String codiceLetto, String inizio, String prevista) {
        controllaAmministratore();
        List<Paziente> pazienti = ospedale.getPazienti();
        controllaIndice(indicePaziente, pazienti.size());
        Paziente paziente = pazienti.get(indicePaziente);
        Ricovero ricovero = new Ricovero(paziente, cercaLetto(codiceLetto),
                leggiDataOra(inizio), leggiDataOra(prevista));
        if (ospedaleDAO == null) {
            ospedale.registraRicovero(ricovero);
        } else {
            try {
                aggiornaDati(ospedaleDAO.registraRicovero(paziente.getCodiceFiscale(), codiceLetto,
                        ricovero.getDataOraInizio(), ricovero.getDataOraDimissionePrevista()));
            } catch (SQLException e) {
                throw erroreDatabase(e);
            }
        }
    }

    public void modificaRicovero(int indiceRicovero, String codiceLetto, String inizio, String prevista) {
        controllaAmministratore();
        List<Ricovero> ricoveri = ospedale.getRicoveri();
        controllaIndice(indiceRicovero, ricoveri.size());
        Ricovero ricovero = ricoveri.get(indiceRicovero);
        String effettiva = "";
        if (ricovero.getDataOraDimissioneEffettiva() != null) {
            effettiva = ricovero.getDataOraDimissioneEffettiva().format(FORMATO_DATA_ORA);
        }
        modificaRicovero(indiceRicovero, codiceLetto, inizio, prevista, effettiva);
    }

    public void modificaRicovero(int indiceRicovero, String codiceLetto, String inizio,
                                String prevista, String effettiva) {
        controllaAmministratore();
        List<Ricovero> ricoveri = ospedale.getRicoveri();
        controllaIndice(indiceRicovero, ricoveri.size());
        Ricovero ricovero = ricoveri.get(indiceRicovero);
        LocalDateTime dimissione = null;
        if (effettiva != null && !effettiva.trim().isEmpty()) {
            dimissione = leggiDataOra(effettiva);
        }
        LocalDateTime ingresso = leggiDataOra(inizio);
        LocalDateTime uscita = leggiDataOra(prevista);
        if (ospedaleDAO == null) {
            ospedale.modificaRicovero(ricovero, cercaLetto(codiceLetto), ingresso, uscita, dimissione);
        } else {
            try {
                aggiornaDati(ospedaleDAO.modificaRicovero(ricovero.getId(), codiceLetto, ingresso, uscita, dimissione));
            } catch (SQLException e) {
                throw erroreDatabase(e);
            }
        }
    }

    public String[] getDatiRicovero(int indiceRicovero) {
        controllaAmministratore();
        List<Ricovero> ricoveri = ospedale.getRicoveri();
        controllaIndice(indiceRicovero, ricoveri.size());
        Ricovero ricovero = ricoveri.get(indiceRicovero);
        String effettiva = "";
        if (ricovero.getDataOraDimissioneEffettiva() != null) {
            effettiva = ricovero.getDataOraDimissioneEffettiva().format(FORMATO_DATA_ORA);
        }
        return new String[]{ricovero.getLetto().getCodiceLetto(),
                ricovero.getDataOraInizio().format(FORMATO_DATA_ORA),
                ricovero.getDataOraDimissionePrevista().format(FORMATO_DATA_ORA), effettiva};
    }

    public void dimettiPaziente(int indiceRicovero, String dimissione) {
        controllaAmministratore();
        List<Ricovero> ricoveri = ospedale.getRicoveri();
        controllaIndice(indiceRicovero, ricoveri.size());
        Ricovero ricovero = ricoveri.get(indiceRicovero);
        LocalDateTime effettiva = leggiDataOra(dimissione);
        if (ospedaleDAO == null) {
            ospedale.dimettiPaziente(ricovero, effettiva);
        } else {
            try {
                aggiornaDati(ospedaleDAO.modificaRicovero(ricovero.getId(), ricovero.getLetto().getCodiceLetto(),
                        ricovero.getDataOraInizio(), ricovero.getDataOraDimissionePrevista(), effettiva));
            } catch (SQLException e) {
                throw erroreDatabase(e);
            }
        }
    }

    public List<String> getLettiDisponibili(String nomeReparto, String istante) {
        controllaAccesso();
        ricaricaDati();
        List<String> risultato = new ArrayList<>();
        for (Letto letto : ospedale.getLettiDisponibili(cercaReparto(nomeReparto), leggiDataOra(istante))) {
            risultato.add(letto.getCodiceLetto() + " (stanza " + letto.getStanza().getNumeroStanza() + ")");
        }
        return risultato;
    }

    public List<String> getPazientiInDimissione(String data) {
        controllaAmministratore();
        ricaricaDati();
        List<String> risultato = new ArrayList<>();
        for (Paziente paziente : ospedale.getPazientiInDimissione(leggiData(data))) {
            risultato.add(descriviPaziente(paziente));
        }
        return risultato;
    }

    public List<String> getMedici() {
        controllaAmministratore();
        List<String> risultato = new ArrayList<>();
        for (Medico medico : getElencoMedici()) {
            risultato.add(medico.getMatricola() + " - " + medico.getLogin()
                    + " (" + medico.getReparto().getNome() + ")");
        }
        return risultato;
    }

    public void aggiungiTurno(int indiceMedico, String giorno, String oraInizio, String oraFine) {
        controllaAmministratore();
        List<Medico> medici = getElencoMedici();
        controllaIndice(indiceMedico, medici.size());
        Medico medico = medici.get(indiceMedico);
        DayOfWeek giornoTurno = leggiGiorno(giorno);
        LocalTime inizio = leggiOra(oraInizio);
        LocalTime fine = leggiOra(oraFine);
        if (ospedaleDAO == null) {
            ospedale.aggiungiTurno(new Turno(giornoTurno, inizio, fine, medico));
        } else {
            try {
                aggiornaDati(ospedaleDAO.aggiungiTurno(medico.getLogin(), giornoTurno, inizio, fine));
            } catch (SQLException e) {
                throw erroreDatabase(e);
            }
        }
    }

    public List<String[]> getSituazioneLetti(String nomeReparto) {
        controllaAccesso();
        ricaricaDati();
        List<String[]> risultato = new ArrayList<>();
        LocalDateTime istante = LocalDateTime.now();
        for (Stanza stanza : cercaReparto(nomeReparto).getStanze()) {
            for (Letto letto : stanza.getLetti()) {
                String stato = "Disponibile";
                if (ospedale.lettoOccupato(letto, istante)) {
                    stato = "Occupato";
                }
                risultato.add(new String[]{letto.getCodiceLetto(),
                        String.valueOf(stanza.getNumeroStanza()), stato});
            }
        }
        return risultato;
    }

    public List<String> getTurniMedicoCorrente() {
        getMedicoCorrente();
        ricaricaDati();
        List<String> risultato = new ArrayList<>();
        for (Turno turno : getMedicoCorrente().getTurni()) {
            risultato.add(GIORNI[turno.getGiornoSettimana().getValue() - 1] + " "
                    + turno.getOraInizio().format(FORMATO_ORA)
                    + " - " + turno.getOraFine().format(FORMATO_ORA));
        }
        return risultato;
    }

    public List<String> getRicoveriInCorso() {
        getMedicoCorrente();
        List<String> risultato = new ArrayList<>();
        for (Ricovero ricovero : getRicoveriAperti()) {
            risultato.add(descriviRicovero(ricovero));
        }
        return risultato;
    }

    public void registraPrestazione(int indiceRicovero, String tipo, String inizio, String fine) {
        Medico medico = getMedicoCorrente();
        List<Ricovero> ricoveri = getRicoveriAperti();
        controllaIndice(indiceRicovero, ricoveri.size());
        Ricovero ricovero = ricoveri.get(indiceRicovero);
        LocalDateTime inizioPrestazione = leggiDataOra(inizio);
        LocalDateTime finePrestazione = leggiDataOra(fine);
        if (ospedaleDAO == null) {
            ospedale.registraPrestazione(new Prestazione(tipo, inizioPrestazione, finePrestazione, medico, ricovero));
        } else {
            try {
                aggiornaDati(ospedaleDAO.registraPrestazione(ricovero.getId(), medico.getLogin(), tipo,
                        inizioPrestazione, finePrestazione));
            } catch (SQLException e) {
                throw erroreDatabase(e);
            }
        }
    }

    public List<String> getPrestazioniMedicoCorrente() {
        List<String> risultato = new ArrayList<>();
        for (Prestazione prestazione : getMedicoCorrente().getPrestazioni()) {
            risultato.add(descriviPrestazione(prestazione));
        }
        return risultato;
    }

    public void modificaEsito(int indicePrestazione, String esito) {
        Medico medico = getMedicoCorrente();
        List<Prestazione> prestazioni = medico.getPrestazioni();
        controllaIndice(indicePrestazione, prestazioni.size());
        Prestazione prestazione = prestazioni.get(indicePrestazione);
        if (ospedaleDAO == null) {
            ospedale.modificaEsito(medico, prestazione, esito);
        } else {
            try {
                aggiornaDati(ospedaleDAO.modificaEsito(prestazione.getId(), medico.getLogin(), esito));
            } catch (SQLException e) {
                throw erroreDatabase(e);
            }
        }
    }

    public String getEsitoPrestazione(int indicePrestazione) {
        Medico medico = getMedicoCorrente();
        List<Prestazione> prestazioni = medico.getPrestazioni();
        controllaIndice(indicePrestazione, prestazioni.size());
        return prestazioni.get(indicePrestazione).getEsito();
    }

    public List<String> getAgendaGiornaliera(String data) {
        getMedicoCorrente();
        ricaricaDati();
        return descriviPrestazioni(ospedale.getAgendaGiornaliera(getMedicoCorrente(), leggiData(data)));
    }

    public List<String> getAgendaSettimanale(String data) {
        getMedicoCorrente();
        ricaricaDati();
        return descriviPrestazioni(ospedale.getAgendaSettimanale(getMedicoCorrente(), leggiData(data)));
    }

    private void ricaricaDati() {
        if (ospedaleDAO != null) {
            try {
                aggiornaDati(ospedaleDAO.carica());
            } catch (SQLException e) {
                throw new IllegalArgumentException("Impossibile aggiornare i dati. Verificare la connessione al database.", e);
            }
        }
    }

    private void aggiornaDati(Ospedale aggiornato) {
        String login = getLoginUtenteCorrente();
        ospedale = aggiornato;
        utenteCorrente = null;
        for (Utente utente : ospedale.getUtenti()) {
            if (utente.getLogin().equals(login)) {
                utenteCorrente = utente;
            }
        }
    }

    private IllegalArgumentException erroreDatabase(SQLException errore) {
        return new IllegalArgumentException("Operazione non salvata. Verificare la connessione "
                + "e i dati inseriti.", errore);
    }

    private void controllaAccesso() {
        if (utenteCorrente == null) {
            throw new IllegalArgumentException("Effettuare prima l'accesso.");
        }
    }
    private void controllaAmministratore() {
        if (!isAmministratore()) {
            throw new IllegalArgumentException("Operazione riservata all'amministratore.");
        }
    }

    private Medico getMedicoCorrente() {
        if (!isMedico()) {
            throw new IllegalArgumentException("Operazione riservata al medico.");
        }
        return (Medico) utenteCorrente;
    }

    private List<Medico> getElencoMedici() {
        List<Medico> medici = new ArrayList<>();
        for (Utente utente : ospedale.getUtenti()) {
            if (utente instanceof Medico) {
                medici.add((Medico) utente);
            }
        }
        return medici;
    }

    private List<Ricovero> getRicoveriAperti() {
        List<Ricovero> risultato = new ArrayList<>();
        for (Ricovero ricovero : ospedale.getRicoveri()) {
            if (ricovero.getDataOraDimissioneEffettiva() == null) {
                risultato.add(ricovero);
            }
        }
        return risultato;
    }

    private void controllaIndice(int indice, int dimensione) {
        if (indice < 0 || indice >= dimensione) {
            throw new IllegalArgumentException("Selezionare un elemento dall'elenco.");
        }
    }

    private Reparto cercaReparto(String nome) {
        for (Reparto reparto : ospedale.getReparti()) {
            if (reparto.getNome().equalsIgnoreCase(nome)) {
                return reparto;
            }
        }
        throw new IllegalArgumentException("Reparto non trovato.");
    }

    private Letto cercaLetto(String codice) {
        for (Reparto reparto : ospedale.getReparti()) {
            for (Stanza stanza : reparto.getStanze()) {
                for (Letto letto : stanza.getLetti()) {
                    if (letto.getCodiceLetto().equalsIgnoreCase(codice)) {
                        return letto;
                    }
                }
            }
        }
        throw new IllegalArgumentException("Letto non trovato.");
    }

    private LocalDateTime leggiDataOra(String testo) {
        try {
            return LocalDateTime.parse(testo.trim(), FORMATO_DATA_ORA);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Data e ora non valide, usare il formato gg/mm/aaaa hh:mm.");
        }
    }

    private LocalDate leggiData(String testo) {
        try {
            return LocalDate.parse(testo.trim(), FORMATO_DATA);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Data non valida, usare il formato gg/mm/aaaa.");
        }
    }

    private LocalTime leggiOra(String testo) {
        try {
            return LocalTime.parse(testo.trim(), FORMATO_ORA);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Ora non valida, usare il formato hh:mm.");
        }
    }

    private DayOfWeek leggiGiorno(String testo) {
        for (int i = 0; i < GIORNI.length; i++) {
            if (GIORNI[i].equalsIgnoreCase(testo)) {
                return DayOfWeek.of(i + 1);
            }
        }
        try {
            return DayOfWeek.valueOf(testo.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Giorno della settimana non valido.");
        }
    }

    private String descriviPaziente(Paziente paziente) {
        return paziente.getCodiceFiscale() + " - " + paziente.getNome() + " " + paziente.getCognome();
    }

    private String descriviRicovero(Ricovero ricovero) {
        String testo = ricovero.getPaziente().getCognome() + " " + ricovero.getPaziente().getNome()
                + " | letto " + ricovero.getLetto().getCodiceLetto()
                + " | dal " + ricovero.getDataOraInizio().format(FORMATO_DATA_ORA)
                + " | prevista " + ricovero.getDataOraDimissionePrevista().format(FORMATO_DATA_ORA);
        if (ricovero.getDataOraDimissioneEffettiva() != null) {
            testo += " | dimesso " + ricovero.getDataOraDimissioneEffettiva().format(FORMATO_DATA_ORA);
        }
        return testo;
    }

    private String descriviPrestazione(Prestazione prestazione) {
        Paziente paziente = prestazione.getRicovero().getPaziente();
        return prestazione.getDataOraInizio().format(FORMATO_DATA_ORA) + " - "
                + prestazione.getDataOraFine().format(FORMATO_DATA_ORA) + " | " + prestazione.getTipo()
                + " | " + paziente.getCognome() + " " + paziente.getNome()
                + " | esito: " + prestazione.getEsito();
    }

    private List<String> descriviPrestazioni(List<Prestazione> prestazioni) {
        List<String> risultato = new ArrayList<>();
        for (Prestazione prestazione : prestazioni) {
            risultato.add(descriviPrestazione(prestazione));
        }
        return risultato;
    }

    private void caricaDatiIniziali() {
        Reparto cardiologia = new Reparto("Cardiologia");
        Reparto neurologia = new Reparto("Neurologia");
        ospedale.aggiungiReparto(cardiologia);
        ospedale.aggiungiReparto(neurologia);

        Stanza stanzaC = new Stanza(1);
        Stanza stanzaN = new Stanza(1);
        ospedale.aggiungiStanza(cardiologia, stanzaC);
        ospedale.aggiungiStanza(neurologia, stanzaN);
        ospedale.aggiungiLetto(new Letto("C1", stanzaC));
        ospedale.aggiungiLetto(new Letto("C2", stanzaC));
        ospedale.aggiungiLetto(new Letto("N1", stanzaN));
        ospedale.aggiungiLetto(new Letto("N2", stanzaN));

        ospedale.aggiungiAmministratore(new Amministratore("admin", "admin"));
        Medico rossi = new Medico("rossi", "rossi", "M01");
        Medico bianchi = new Medico("bianchi", "bianchi", "M02");
        ospedale.aggiungiMedico(cardiologia, rossi);
        ospedale.aggiungiMedico(neurologia, bianchi);

        for (DayOfWeek giorno : DayOfWeek.values()) {
            ospedale.aggiungiTurno(new Turno(giorno, LocalTime.of(8, 0), LocalTime.of(20, 0), rossi));
        }
        ospedale.aggiungiTurno(new Turno(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(14, 0), bianchi));

        Paziente anna = new Paziente("VRDNNA80A41F839X", "Anna", "Verdi");
        Paziente luca = new Paziente("NRELCU75B12F839Y", "Luca", "Neri");
        ospedale.aggiungiPaziente(anna);
        ospedale.aggiungiPaziente(luca);

        LocalDate oggi = LocalDate.now();
        ospedale.registraRicovero(new Ricovero(anna, cercaLetto("C1"),
                oggi.minusDays(2).atTime(9, 0), oggi.atTime(12, 0)));
        ospedale.registraRicovero(new Ricovero(luca, cercaLetto("N1"),
                oggi.minusDays(1).atTime(10, 0), oggi.plusDays(3).atTime(12, 0)));
    }
}
