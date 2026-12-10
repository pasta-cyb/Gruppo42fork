package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Turno {
    private DayOfWeek giornoSettimana;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private Medico medico;

    public Turno(DayOfWeek giornoSettimana, LocalTime oraInizio, LocalTime oraFine, Medico medico) {
        if (giornoSettimana == null || oraInizio == null || oraFine == null || medico == null) {
            throw new IllegalArgumentException("Completare i dati del turno.");
        }
        if (oraInizio.equals(oraFine)) {
            throw new IllegalArgumentException("Il turno deve avere una durata tra zero e 24 ore, escluse.");
        }
        this.giornoSettimana = giornoSettimana;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.medico = medico;
    }

    public DayOfWeek getGiornoSettimana() {
        return giornoSettimana;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public Medico getMedico() {
        return medico;
    }

    public boolean contiene(LocalDateTime inizio, LocalDateTime fine) {
        if (inizio == null || fine == null || !fine.isAfter(inizio)) {
            return false;
        }

        LocalDate giorno = inizio.toLocalDate();
        if (giorno.getDayOfWeek() != giornoSettimana) {
            giorno = giorno.minusDays(1);
        }
        if (giorno.getDayOfWeek() != giornoSettimana) {
            return false;
        }
        LocalDateTime inizioTurno = giorno.atTime(oraInizio);
        LocalDateTime fineTurno = calcolaFine(giorno);
        return !inizio.isBefore(inizioTurno) && !fine.isAfter(fineTurno);
    }

    public boolean siSovrappone(Turno altro) {
        if (altro == null) {
            throw new IllegalArgumentException("Specificare il turno da confrontare.");
        }
        boolean notturno = oraFine.isBefore(oraInizio);
        boolean altroNotturno = altro.oraFine.isBefore(altro.oraInizio);

        if (giornoSettimana == altro.giornoSettimana) {
            if (notturno && altroNotturno) {
                return true;
            }
            if (notturno) {
                return altro.oraFine.isAfter(oraInizio);
            }
            if (altroNotturno) {
                return oraFine.isAfter(altro.oraInizio);
            }
            return oraInizio.isBefore(altro.oraFine) && altro.oraInizio.isBefore(oraFine);
        }

        // La parte dopo mezzanotte appartiene al giorno successivo.
        if (notturno && giornoSettimana.plus(1) == altro.giornoSettimana) {
            return altro.oraInizio.isBefore(oraFine);
        }
        if (altroNotturno && altro.giornoSettimana.plus(1) == giornoSettimana) {
            return oraInizio.isBefore(altro.oraFine);
        }
        return false;
    }

    private LocalDateTime calcolaFine(LocalDate giorno) {
        if (oraFine.isBefore(oraInizio)) {
            giorno = giorno.plusDays(1);
        }
        return giorno.atTime(oraFine);
    }
}
