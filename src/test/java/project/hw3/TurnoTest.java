package project.hw3;

import model.Medico;
import model.Turno;
import org.junit.Test;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class TurnoTest {
    private Medico medico = new Medico("medico", "password", "M01");

    @Test
    public void turniDiurni() {
        Turno primo = turno(DayOfWeek.MONDAY, "08:00", "14:00");
        assertTrue(primo.siSovrappone(turno(DayOfWeek.MONDAY, "13:00", "18:00")));
        assertFalse(primo.siSovrappone(turno(DayOfWeek.MONDAY, "14:00", "18:00")));
        assertFalse(primo.siSovrappone(turno(DayOfWeek.TUESDAY, "08:00", "14:00")));
    }

    @Test
    public void notturnoNelloStessoGiorno() {
        Turno notte = turno(DayOfWeek.MONDAY, "22:00", "06:00");
        Turno mattina = turno(DayOfWeek.MONDAY, "08:00", "14:00");
        Turno sera = turno(DayOfWeek.MONDAY, "21:00", "23:00");
        assertFalse(notte.siSovrappone(mattina));
        assertFalse(mattina.siSovrappone(notte));
        assertTrue(notte.siSovrappone(sera));
        assertTrue(sera.siSovrappone(notte));
    }

    @Test
    public void notturnoNelGiornoSuccessivo() {
        Turno notte = turno(DayOfWeek.MONDAY, "22:00", "06:00");
        Turno mattina = turno(DayOfWeek.TUESDAY, "05:00", "07:00");
        Turno successivo = turno(DayOfWeek.TUESDAY, "06:00", "14:00");
        assertTrue(notte.siSovrappone(mattina));
        assertTrue(mattina.siSovrappone(notte));
        assertFalse(notte.siSovrappone(successivo));
        assertFalse(successivo.siSovrappone(notte));
    }

    @Test
    public void domenicaELunedi() {
        Turno domenica = turno(DayOfWeek.SUNDAY, "22:00", "06:00");
        Turno lunedi = turno(DayOfWeek.MONDAY, "05:00", "07:00");
        assertTrue(domenica.siSovrappone(lunedi));
        assertTrue(lunedi.siSovrappone(domenica));
        assertFalse(domenica.siSovrappone(turno(DayOfWeek.MONDAY, "06:00", "14:00")));
        assertFalse(domenica.siSovrappone(turno(DayOfWeek.SATURDAY, "05:00", "07:00")));
    }

    @Test
    public void dueTurniNotturni() {
        Turno notte = turno(DayOfWeek.MONDAY, "22:00", "06:00");
        assertTrue(notte.siSovrappone(turno(DayOfWeek.MONDAY, "23:00", "07:00")));
        assertTrue(notte.siSovrappone(turno(DayOfWeek.TUESDAY, "04:00", "03:00")));
        assertFalse(notte.siSovrappone(turno(DayOfWeek.TUESDAY, "08:00", "07:00")));
    }

    @Test
    public void precisioneDelleFrazioniDiSecondo() {
        LocalTime fine = LocalTime.of(6, 0).plusNanos(1);
        Turno notte = new Turno(DayOfWeek.SUNDAY, LocalTime.of(22, 0), fine, medico);
        assertTrue(notte.siSovrappone(turno(DayOfWeek.MONDAY, "06:00", "08:00")));
        assertFalse(notte.siSovrappone(new Turno(DayOfWeek.MONDAY, fine, LocalTime.of(8, 0), medico)));
    }

    @Test
    public void contenimentoNotturno() {
        Turno notte = turno(DayOfWeek.SUNDAY, "22:00", "06:00");
        LocalDateTime inizio = LocalDateTime.of(2026, 1, 11, 22, 0);
        LocalDateTime fine = LocalDateTime.of(2026, 1, 12, 6, 0);
        assertTrue(notte.contiene(inizio, fine));
        assertTrue(notte.contiene(fine.minusHours(1), fine));
        assertFalse(notte.contiene(inizio.minusNanos(1), fine));
        assertFalse(notte.contiene(inizio, fine.plusNanos(1)));
    }

    @Test
    public void contenimentoDiurnoENonValido() {
        Turno giorno = turno(DayOfWeek.MONDAY, "08:00", "14:00");
        LocalDateTime inizio = LocalDateTime.of(2026, 1, 12, 8, 0);
        assertTrue(giorno.contiene(inizio, inizio.plusHours(6)));
        assertFalse(giorno.contiene(inizio.plusDays(1), inizio.plusDays(1).plusHours(1)));
        assertFalse(giorno.contiene(inizio, inizio));
        assertFalse(giorno.contiene(inizio.plusHours(1), inizio));
        assertFalse(giorno.contiene(null, inizio));
    }

    private Turno turno(DayOfWeek giorno, String inizio, String fine) {
        return new Turno(giorno, LocalTime.parse(inizio), LocalTime.parse(fine), medico);
    }
}
