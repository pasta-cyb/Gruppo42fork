package controller;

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

    public Controller() {
        ospedale = new Ospedale("Ospedale universitario");
        caricaDatiIniziali();
    }

    public boolean login(String login, String password) {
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
        ospedale.aggiungiPaziente(new Paziente(codiceFiscale, nome, cognome));
    }

    public void modificaPaziente(int indicePaziente, String nome, String cognome) {
        controllaAmministratore();
        getElemento(ospedale.getPazienti(), indicePaziente).modificaAnagrafica(nome, cognome);
    }

    public String[] getDatiPaziente(int indicePaziente) {
        controllaAmministratore();
        Paziente paziente = getElemento(ospedale.getPazienti(), indicePaziente);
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
        Paziente paziente = getElemento(ospedale.getPazienti(), indicePaziente);
        Ricovero ricovero = new Ricovero(paziente, cercaLetto(codiceLetto),
                leggiDataOra(inizio), leggiDataOra(prevista));
        ospedale.registraRicovero(ricovero);
    }

    public void modificaRicovero(int indiceRicovero, String codiceLetto, String inizio, String prevista) {
        controllaAmministratore();
        Ricovero ricovero = getElemento(ospedale.getRicoveri(), indiceRicovero);
        ospedale.modificaRicovero(ricovero, cercaLetto(codiceLetto), leggiDataOra(inizio),
                leggiDataOra(prevista), ricovero.getDataOraDimissioneEffettiva());
    }

    public void modificaRicovero(int indiceRicovero, String codiceLetto, String inizio,
                                String prevista, String effettiva) {
        controllaAmministratore();
        Ricovero ricovero = getElemento(ospedale.getRicoveri(), indiceRicovero);
        LocalDateTime dimissione = null;
        if (effettiva != null && !effettiva.trim().isEmpty()) {
            dimissione = leggiDataOra(effettiva);
        }
        ospedale.modificaRicovero(ricovero, cercaLetto(codiceLetto), leggiDataOra(inizio),
                leggiDataOra(prevista), dimissione);
    }

    public String[] getDatiRicovero(int indiceRicovero) {
        controllaAmministratore();
        Ricovero ricovero = getElemento(ospedale.getRicoveri(), indiceRicovero);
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
        Ricovero ricovero = getElemento(ospedale.getRicoveri(), indiceRicovero);
        ospedale.dimettiPaziente(ricovero, leggiDataOra(dimissione));
    }

    public List<String> getLettiDisponibili(String nomeReparto, String istante) {
        controllaAccesso();
        List<String> risultato = new ArrayList<>();
        for (Letto letto : ospedale.getLettiDisponibili(cercaReparto(nomeReparto), leggiDataOra(istante))) {
            risultato.add(letto.getCodiceLetto() + " (stanza " + letto.getStanza().getNumeroStanza() + ")");
        }
        return risultato;
    }

    public List<String> getPazientiInDimissione(String data) {
        controllaAmministratore();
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
        Medico medico = getElemento(getElencoMedici(), indiceMedico);
        ospedale.aggiungiTurno(new Turno(leggiGiorno(giorno), leggiOra(oraInizio), leggiOra(oraFine), medico));
    }

    public List<String[]> getSituazioneLetti(String nomeReparto) {
        controllaAccesso();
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
        Ricovero ricovero = getElemento(getRicoveriAperti(), indiceRicovero);
        ospedale.registraPrestazione(new Prestazione(tipo, leggiDataOra(inizio), leggiDataOra(fine),
                medico, ricovero));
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
        Prestazione prestazione = getElemento(medico.getPrestazioni(), indicePrestazione);
        ospedale.modificaEsito(medico, prestazione, esito);
    }

    public String getEsitoPrestazione(int indicePrestazione) {
        Medico medico = getMedicoCorrente();
        return getElemento(medico.getPrestazioni(), indicePrestazione).getEsito();
    }

    public List<String> getAgendaGiornaliera(String data) {
        return descriviPrestazioni(ospedale.getAgendaGiornaliera(getMedicoCorrente(), leggiData(data)));
    }

    public List<String> getAgendaSettimanale(String data) {
        return descriviPrestazioni(ospedale.getAgendaSettimanale(getMedicoCorrente(), leggiData(data)));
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

    private <T> T getElemento(List<T> lista, int indice) {
        if (indice < 0 || indice >= lista.size()) {
            throw new IllegalArgumentException("Selezionare un elemento dall'elenco.");
        }
        return lista.get(indice);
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
