package project.hw3;

import controller.Controller;
import dao.OspedaleDAO;
import model.*;
import postgresdao.OspedalePostgresDao;
import postgresdao.UtentePostgresDao;
import org.junit.Assume;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import static org.junit.Assert.*;

/** Prove su un database PostgreSQL separato, inizializzato con i due script SQL. */
public class PostgresIT {
    private OspedaleDAO dao;

    @BeforeClass
    public static void configura() {
        String file = System.getProperty("ospedale.test.config");
        Assume.assumeTrue("Specificare un file di configurazione per il database di test.", file != null);
        System.setProperty("ospedale.config", file);
    }

    @Before
    public void prepara() {
        dao = new OspedalePostgresDao();
    }

    @Test
    public void loginDaDatabase() throws Exception {
        verificaCredenziali();
        Controller controller = new Controller();
        assertTrue(controller.login("admin", "admin"));
        assertTrue(controller.isAmministratore());
        assertTrue(controller.login("rossi", "rossi"));
        assertTrue(controller.isMedico());
    }

    private void verificaCredenziali() throws Exception {
        UtentePostgresDao utenti = new UtentePostgresDao();
        assertTrue(utenti.verificaCredenziali("admin", "admin"));
        assertFalse(utenti.verificaCredenziali("admin", "errata"));
        assertFalse(utenti.verificaCredenziali("admin' OR '1'='1", "admin"));
    }

    @Test
    public void pazienteRimaneDopoNuovoCaricamento() throws Exception {
        String cf = nuovoPaziente();
        dao.modificaPaziente(cf, "Ada", "Verdi");
        Paziente trovato = cercaPaziente(new OspedalePostgresDao().carica(), cf);
        assertEquals("Ada", trovato.getNome());
        assertEquals("Verdi", trovato.getCognome());
    }

    @Test
    public void ricoveroModificatoEDimessoRimaneSalvato() throws Exception {
        Ricovero ricovero = nuovoRicovero();
        assertTrue(ricovero.getId() > 0);
        LocalDateTime fine = ricovero.getDataOraInizio().plusHours(4);
        dao.modificaRicovero(ricovero.getId(), "C2", ricovero.getDataOraInizio(),
                ricovero.getDataOraDimissionePrevista(), fine);
        Ricovero riletto = cercaRicovero(dao.carica(), ricovero.getId());
        assertEquals(fine, riletto.getDataOraDimissioneEffettiva());
    }

    @Test
    public void conflittoRicoveroNonSalvaModifiche() throws Exception {
        Ricovero ricovero = nuovoRicovero();
        String altro = nuovoPaziente();
        int prima = dao.carica().getRicoveri().size();
        try {
            dao.registraRicovero(altro, "C2", ricovero.getDataOraInizio(), ricovero.getDataOraDimissionePrevista());
            fail("Il letto e' gia' occupato.");
        } catch (IllegalArgumentException e) {
            assertEquals(prima, dao.carica().getRicoveri().size());
        }
    }

    @Test
    public void prestazioneEdEsitoRimangonoDopoRiavvio() throws Exception {
        String cf = nuovoPaziente();
        LocalDateTime inizio = LocalDate.now().minusDays(30).atTime(9, 0);
        for (Ricovero precedente : dao.carica().getRicoveri()) {
            if (precedente.getLetto().getCodiceLetto().equals("C2")
                    && !precedente.getDataOraInizio().isAfter(inizio)) {
                inizio = precedente.getDataOraInizio().minusDays(2).withHour(9);
            }
        }
        Ospedale dati = dao.registraRicovero(cf, "C2", inizio, inizio.plusHours(4));
        int idRicovero = 0;
        for (Ricovero ricovero : dati.getRicoveri()) {
            if (ricovero.getPaziente().getCodiceFiscale().equals(cf)) {
                idRicovero = ricovero.getId();
            }
        }
        Ospedale salvato = dao.registraPrestazione(idRicovero, "rossi", "visita", inizio, inizio.plusMinutes(30));
        int id = cercaRicovero(salvato, idRicovero).getPrestazioni().get(0).getId();
        dao.modificaEsito(id, "rossi", "Paziente stabile");
        Prestazione riletta = cercaRicovero(dao.carica(), idRicovero).getPrestazioni().get(0);
        assertEquals("Paziente stabile", riletta.getEsito());
        try {
            dao.modificaEsito(id, "bianchi", "Esito non autorizzato");
            fail("La prestazione appartiene a un altro medico.");
        } catch (IllegalArgumentException e) {
            assertEquals("Paziente stabile", cercaRicovero(dao.carica(), idRicovero).getPrestazioni().get(0).getEsito());
        }
    }

    @Test
    public void prestazioneFuoriTurnoNonVieneSalvata() throws Exception {
        Ricovero ricovero = nuovoRicovero();
        try {
            dao.registraPrestazione(ricovero.getId(), "rossi", "visita",
                    ricovero.getDataOraInizio().withHour(21), ricovero.getDataOraInizio().withHour(22));
            fail("Il medico non e' in turno.");
        } catch (IllegalArgumentException e) {
            assertTrue(cercaRicovero(dao.carica(), ricovero.getId()).getPrestazioni().isEmpty());
        }
    }

    @Test
    public void turnoNotturnoRimaneSalvato() throws Exception {
        Ospedale dati = dao.carica();
        boolean presente = false;
        for (Turno turno : cercaMedico(dati, "bianchi").getTurni()) {
            if (turno.getGiornoSettimana() == DayOfWeek.SUNDAY && turno.getOraInizio().equals(LocalTime.of(22, 0))) {
                presente = true;
            }
        }
        if (!presente) {
            dati = dao.aggiungiTurno("bianchi", DayOfWeek.SUNDAY, LocalTime.of(22, 0), LocalTime.of(6, 0));
        }
        int turni = cercaMedico(dati, "bianchi").getTurni().size();
        assertEquals(turni, cercaMedico(dao.carica(), "bianchi").getTurni().size());
        try {
            dao.aggiungiTurno("bianchi", DayOfWeek.MONDAY, LocalTime.of(5, 0), LocalTime.of(7, 0));
            fail("Il turno si sovrappone alla domenica notte.");
        } catch (IllegalArgumentException e) {
            assertEquals(turni, cercaMedico(dao.carica(), "bianchi").getTurni().size());
        }
    }

    @Test
    public void erroreSqlNonAggiornaIlModelloDelController() {
        Controller controller = new Controller();
        controller.login("admin", "admin");
        int prima = controller.getPazienti().size();
        String nome = "";
        for (int i = 0; i < 101; i++) {
            nome += "a";
        }
        try {
            controller.aggiungiPaziente("ERRORE" + System.nanoTime(), nome, "Neri");
            fail("Il nome supera la dimensione della colonna SQL.");
        } catch (IllegalArgumentException e) {
            assertEquals(prima, controller.getPazienti().size());
            assertTrue(controller.isAmministratore());
        }
    }

    @Test
    public void dueControllerNonPossonoPrenotareLoStessoLetto() throws Exception {
        String primoCf = nuovoPaziente();
        String secondoCf = nuovoPaziente();
        Controller primo = new Controller();
        Controller secondo = new Controller();
        primo.login("admin", "admin");
        secondo.login("admin", "admin");
        int indicePrimo = indicePaziente(primo, primoCf);
        int indiceSecondo = indicePaziente(secondo, secondoCf);
        LocalDateTime inizio = prossimoInizio();
        java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
        primo.registraRicovero(indicePrimo, "C2", inizio.format(formato), inizio.plusHours(4).format(formato));
        int ricoveriSalvati = dao.carica().getRicoveri().size();
        try {
            secondo.registraRicovero(indiceSecondo, "C2", inizio.format(formato), inizio.plusHours(4).format(formato));
            fail("Il secondo Controller ha una disponibilita' non piu' aggiornata.");
        } catch (IllegalArgumentException e) {
            assertEquals(ricoveriSalvati, dao.carica().getRicoveri().size());
        }
    }

    @Test
    public void lettiDisponibiliLeggonoLeModificheDiUnAltroAccesso() throws Exception {
        String cf = nuovoPaziente();
        Controller controller = new Controller();
        controller.login("admin", "admin");
        LocalDateTime inizio = prossimoInizio();
        java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
        assertTrue(controller.getLettiDisponibili("Cardiologia", inizio.format(formato)).contains("C2 (stanza 1)"));

        dao.registraRicovero(cf, "C2", inizio, inizio.plusHours(4));

        assertFalse(controller.getLettiDisponibili("Cardiologia", inizio.format(formato)).contains("C2 (stanza 1)"));
    }

    @Test
    public void dimissioniLeggonoLeModificheDiUnAltroAccesso() throws Exception {
        String cf = nuovoPaziente();
        Controller controller = new Controller();
        controller.login("admin", "admin");
        LocalDateTime inizio = prossimoInizio();
        String giorno = inizio.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu"));
        int prima = controller.getPazientiInDimissione(giorno).size();

        dao.registraRicovero(cf, "C2", inizio, inizio.plusHours(4));

        assertEquals(prima + 1, controller.getPazientiInDimissione(giorno).size());
    }

    @Test
    public void agendaLeggeLeModificheDiUnAltroAccesso() throws Exception {
        Ricovero ricovero = nuovoRicovero();
        Controller controller = new Controller();
        controller.login("rossi", "rossi");
        LocalDateTime inizio = ricovero.getDataOraInizio();
        String giorno = inizio.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu"));
        int giornaliere = controller.getAgendaGiornaliera(giorno).size();
        int settimanali = controller.getAgendaSettimanale(giorno).size();

        dao.registraPrestazione(ricovero.getId(), "rossi", "visita", inizio, inizio.plusMinutes(30));

        assertEquals(giornaliere + 1, controller.getAgendaGiornaliera(giorno).size());
        assertEquals(settimanali + 1, controller.getAgendaSettimanale(giorno).size());
    }

    private int indicePaziente(Controller controller, String cf) {
        for (int i = 0; i < controller.getPazienti().size(); i++) {
            if (controller.getPazienti().get(i).startsWith(cf + " - ")) {
                return i;
            }
        }
        throw new AssertionError("Paziente non trovato.");
    }

    private String nuovoPaziente() throws Exception {
        String cf = "T" + System.nanoTime();
        dao.aggiungiPaziente(cf, "Ada", "Neri");
        return cf;
    }

    private Ricovero nuovoRicovero() throws Exception {
        String cf = nuovoPaziente();
        LocalDateTime inizio = prossimoInizio();
        Ospedale dati = dao.registraRicovero(cf, "C2", inizio, inizio.plusHours(14));
        for (Ricovero ricovero : dati.getRicoveri()) {
            if (ricovero.getPaziente().getCodiceFiscale().equals(cf)) {
                return ricovero;
            }
        }
        throw new AssertionError("Ricovero non trovato.");
    }

    private LocalDateTime prossimoInizio() throws Exception {
        LocalDateTime inizio = LocalDate.now().plusDays(10).atTime(9, 0);
        for (Ricovero precedente : dao.carica().getRicoveri()) {
            if (precedente.getLetto().getCodiceLetto().equals("C2")
                    && !precedente.getDataOraFine().isBefore(inizio)) {
                inizio = precedente.getDataOraFine().plusDays(1).withHour(9);
            }
        }
        return inizio;
    }

    private Paziente cercaPaziente(Ospedale dati, String cf) {
        for (Paziente paziente : dati.getPazienti()) {
            if (paziente.getCodiceFiscale().equals(cf)) {
                return paziente;
            }
        }
        throw new AssertionError("Paziente non trovato.");
    }

    private Ricovero cercaRicovero(Ospedale dati, int id) {
        for (Ricovero ricovero : dati.getRicoveri()) {
            if (ricovero.getId() == id) {
                return ricovero;
            }
        }
        throw new AssertionError("Ricovero non trovato.");
    }

    private Medico cercaMedico(Ospedale dati, String login) {
        for (Utente utente : dati.getUtenti()) {
            if (utente instanceof Medico && utente.getLogin().equals(login)) {
                return (Medico) utente;
            }
        }
        throw new AssertionError("Medico non trovato.");
    }
}
