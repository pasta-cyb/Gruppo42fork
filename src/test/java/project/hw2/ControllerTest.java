package project.hw2;

import controller.Controller;
import org.junit.Before;
import org.junit.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import static org.junit.Assert.*;

public class ControllerTest {
    private Controller controller;
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter DATA_ORA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    @Before
    public void prepara() {
        controller = new Controller(false);
    }

    @Test
    public void loginLogoutERuoli() {
        assertTrue(controller.login("admin", "admin"));
        assertTrue(controller.isAmministratore());
        assertFalse(controller.isMedico());
        controller.logout();
        assertEquals("", controller.getLoginUtenteCorrente());
        assertTrue(controller.login("rossi", "rossi"));
        assertTrue(controller.isMedico());
        assertFalse(controller.login("rossi", "errata"));
        assertFalse(controller.isMedico());
    }

    @Test(expected = IllegalArgumentException.class)
    public void anagraficaNonAccessibileSenzaLogin() {
        controller.getPazienti();
    }

    @Test(expected = IllegalArgumentException.class)
    public void lettiNonAccessibiliSenzaLogin() {
        controller.getSituazioneLetti("Cardiologia");
    }

    @Test(expected = IllegalArgumentException.class)
    public void medicoNonModificaAnagrafica() {
        controller.login("rossi", "rossi");
        controller.aggiungiPaziente("TEST001", "Ada", "Neri");
    }

    @Test(expected = IllegalArgumentException.class)
    public void medicoNonLeggeElencoAmministrativo() {
        controller.login("rossi", "rossi");
        controller.getPazienti();
    }

    @Test(expected = IllegalArgumentException.class)
    public void amministratoreNonUsaAgendaPersonaleMedico() {
        controller.login("admin", "admin");
        controller.getAgendaGiornaliera(LocalDate.now().format(DATA));
    }

    @Test
    public void anagraficaModificabileEPersistenteDuranteLogout() {
        controller.login("admin", "admin");
        controller.aggiungiPaziente("TEST001", "Ada", "Neri");
        controller.modificaPaziente(2, "Adele", "Verdi");
        String[] dati = controller.getDatiPaziente(2);
        assertEquals("Adele", dati[1]);
        dati[1] = "Modifica esterna";
        assertEquals("Adele", controller.getDatiPaziente(2)[1]);
        controller.logout();
        controller.login("admin", "admin");
        assertEquals(3, controller.getPazienti().size());
        Controller nuovaSessione = new Controller(false);
        nuovaSessione.login("admin", "admin");
        assertEquals(2, nuovaSessione.getPazienti().size());
    }

    @Test
    public void codiceFiscaleDuplicatoNonAggiungePazienti() {
        controller.login("admin", "admin");
        try {
            controller.aggiungiPaziente("vrdnna80a41f839x", "Ada", "Neri");
            fail("Il codice fiscale duplicato deve essere rifiutato.");
        } catch (IllegalArgumentException e) {
            assertEquals(2, controller.getPazienti().size());
        }
    }

    @Test
    public void conflittoRicoveroLasciaInvariatiIDati() {
        controller.login("admin", "admin");
        controller.aggiungiPaziente("TEST001", "Ada", "Neri");
        controller.aggiungiPaziente("TEST002", "Leo", "Verdi");
        LocalDate domani = LocalDate.now().plusDays(1);
        controller.registraRicovero(2, "C2", data(domani, "09:00"), data(domani, "12:00"));
        controller.registraRicovero(3, "C2", data(domani, "12:00"), data(domani, "14:00"));
        try {
            controller.modificaRicovero(3, "C2", data(domani, "11:00"), data(domani, "14:00"), "");
            fail("Il cambio di orario in conflitto deve essere rifiutato.");
        } catch (IllegalArgumentException e) {
            assertEquals(data(domani, "12:00"), controller.getDatiRicovero(3)[1]);
            assertEquals(4, controller.getRicoveri().size());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void giornoInesistenteNonVieneCorrettoAutomaticamente() {
        controller.login("admin", "admin");
        controller.registraRicovero(0, "C2", "31/02/2028 09:00", "02/03/2028 12:00");
    }

    @Test(expected = IllegalArgumentException.class)
    public void febbraioNonBisestileRifiutato() {
        controller.login("admin", "admin");
        controller.getPazientiInDimissione("29/02/2027");
    }

    @Test
    public void febbraioBisestileAccettato() {
        controller.login("admin", "admin");
        assertNotNull(controller.getPazientiInDimissione("29/02/2028"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void oraVentiquattroNonVieneTrasformataInMezzanotte() {
        controller.login("admin", "admin");
        controller.getLettiDisponibili("Cardiologia", "01/12/2026 24:00");
    }

    @Test
    public void statoLettoAggiornatoDopoDimissione() {
        controller.login("admin", "admin");
        assertEquals("Occupato", controller.getSituazioneLetti("Neurologia").get(0)[2]);
        controller.dimettiPaziente(1, LocalDateTime.now().format(DATA_ORA));
        assertEquals("Disponibile", controller.getSituazioneLetti("Neurologia").get(0)[2]);
        assertFalse(controller.getDatiRicovero(1)[3].isEmpty());
    }

    @Test
    public void correzioneDimissioneEffettiva() {
        controller.login("admin", "admin");
        String[] dati = controller.getDatiRicovero(1);
        controller.modificaRicovero(1, dati[0], dati[1], dati[2], LocalDateTime.now().format(DATA_ORA));
        assertFalse(controller.getDatiRicovero(1)[3].isEmpty());
        controller.modificaRicovero(1, dati[0], dati[1], dati[2], "");
        assertEquals("", controller.getDatiRicovero(1)[3]);
    }

    @Test
    public void turniNotturniConGiorniItaliani() {
        controller.login("admin", "admin");
        controller.aggiungiTurno(0, "Domenica", "22:00", "06:00");
        try {
            controller.aggiungiTurno(0, "Lunedì", "05:00", "07:00");
            fail("Il turno si sovrappone alla domenica notte.");
        } catch (IllegalArgumentException e) {
            controller.login("rossi", "rossi");
            assertEquals(8, controller.getTurniMedicoCorrente().size());
        }
    }

    @Test
    public void prestazioniAgendaEdEsitoDelMedico() {
        controller.login("rossi", "rossi");
        LocalDate ieri = LocalDate.now().minusDays(1);
        controller.registraPrestazione(1, "visita", data(ieri, "12:00"), data(ieri, "13:00"));
        controller.registraPrestazione(1, "intervento", data(ieri, "10:00"), data(ieri, "11:00"));
        List<String> agenda = controller.getAgendaGiornaliera(ieri.format(DATA));
        assertEquals(2, agenda.size());
        assertTrue(agenda.get(0).startsWith(data(ieri, "10:00")));
        assertEquals(2, controller.getAgendaSettimanale(ieri.format(DATA)).size());
        controller.modificaEsito(0, "Paziente stabile");
        assertEquals("Paziente stabile", controller.getEsitoPrestazione(0));
        controller.modificaEsito(0, "Paziente in miglioramento");
        assertEquals("Paziente in miglioramento", controller.getEsitoPrestazione(0));
        controller.login("bianchi", "bianchi");
        assertTrue(controller.getPrestazioniMedicoCorrente().isEmpty());
    }

    @Test
    public void prestazioniSovrapposteRifiutate() {
        controller.login("rossi", "rossi");
        LocalDate ieri = LocalDate.now().minusDays(1);
        controller.registraPrestazione(1, "visita", data(ieri, "11:00"), data(ieri, "12:00"));
        try {
            controller.registraPrestazione(1, "visita", data(ieri, "11:30"), data(ieri, "12:30"));
            fail("Il medico e' gia' occupato.");
        } catch (IllegalArgumentException e) {
            assertEquals(1, controller.getPrestazioniMedicoCorrente().size());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void prestazioneFuoriTurnoRifiutata() {
        controller.login("rossi", "rossi");
        LocalDate domani = LocalDate.now().plusDays(1);
        controller.registraPrestazione(1, "visita", data(domani, "20:30"), data(domani, "21:00"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void esitoDiPrestazioneFuturaRifiutato() {
        controller.login("rossi", "rossi");
        LocalDate domani = LocalDate.now().plusDays(1);
        controller.registraPrestazione(1, "visita", data(domani, "11:00"), data(domani, "12:00"));
        controller.modificaEsito(0, "Non ancora eseguita");
    }

    @Test(expected = IllegalArgumentException.class)
    public void sceltaVuotaGestitaConErroreLeggibile() {
        controller.login("rossi", "rossi");
        controller.getEsitoPrestazione(-1);
    }

    private String data(LocalDate giorno, String ora) {
        return giorno.format(DATA) + " " + ora;
    }
}
