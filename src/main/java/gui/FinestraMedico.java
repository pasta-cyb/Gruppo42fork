package gui;

import controller.Controller;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FinestraMedico extends Finestra {

    public FinestraMedico(Controller controller, Home home) {
        super("Medico", controller, home);

        aggiungiPulsante("I miei turni", () -> mostraElenco("Turni", controller.getTurniMedicoCorrente()));
        aggiungiPulsante("Agenda giornaliera", this::agendaGiornaliera);
        aggiungiPulsante("Agenda settimanale", this::agendaSettimanale);
        aggiungiPulsante("Le mie prestazioni", () -> mostraElenco("Prestazioni",
                controller.getPrestazioniMedicoCorrente()));
        aggiungiPulsante("Nuova prestazione", this::nuovaPrestazione);
        aggiungiPulsante("Inserisci esito", this::inserisciEsito);
    }

    private void agendaGiornaliera() {
        JTextField data = new JTextField(oggi(), 10);
        if (chiediDati("Agenda giornaliera", new String[]{"Giorno (gg/mm/aaaa):"}, new JComponent[]{data})) {
            mostraElenco("Agenda del " + data.getText(), controller.getAgendaGiornaliera(data.getText()));
        }
    }

    private void agendaSettimanale() {
        JTextField data = new JTextField(oggi(), 10);
        if (chiediDati("Agenda settimanale", new String[]{"Un giorno della settimana:"},
                new JComponent[]{data})) {
            mostraElenco("Agenda della settimana del " + data.getText(),
                    controller.getAgendaSettimanale(data.getText()));
        }
    }

    private void nuovaPrestazione() {
        JComboBox<String> ricovero = creaMenu(controller.getRicoveriInCorso());
        JComboBox<String> tipo = new JComboBox<>(new String[]{"visita", "intervento"});
        JTextField inizio = new JTextField(oggi() + " 09:00", 16);
        JTextField fine = new JTextField(oggi() + " 10:00", 16);
        if (chiediDati("Nuova prestazione", new String[]{"Ricovero:", "Tipo:",
            "Inizio (gg/mm/aaaa hh:mm):", "Fine (gg/mm/aaaa hh:mm):"},
                new JComponent[]{ricovero, tipo, inizio, fine})) {
            controller.registraPrestazione(ricovero.getSelectedIndex(), (String) tipo.getSelectedItem(),
                    inizio.getText(), fine.getText());
            mostraElenco("Prestazioni", controller.getPrestazioniMedicoCorrente());
        }
    }

    private void inserisciEsito() {
        JComboBox<String> prestazione = creaMenu(controller.getPrestazioniMedicoCorrente());
        JTextField esito = new JTextField(25);
        if (chiediDati("Inserisci esito", new String[]{"Prestazione:", "Esito:"},
                new JComponent[]{prestazione, esito})) {
            controller.modificaEsito(prestazione.getSelectedIndex(), esito.getText());
            mostraElenco("Prestazioni", controller.getPrestazioniMedicoCorrente());
        }
    }

    private String oggi() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
