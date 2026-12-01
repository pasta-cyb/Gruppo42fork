package gui;

import controller.Controller;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FinestraMedico extends Finestra {

    public FinestraMedico(Controller controller, Home home) {
        super("Medico", controller, home);

        aggiungiPulsante("I miei turni", "turni");
        aggiungiPulsante("Agenda giornaliera", "agendaGiornaliera");
        aggiungiPulsante("Agenda settimanale", "agendaSettimanale");
        aggiungiPulsante("Le mie prestazioni", "prestazioni");
        aggiungiPulsante("Nuova prestazione", "nuovaPrestazione");
        aggiungiPulsante("Inserisci / modifica esito", "inserisciEsito");
        mostraElenco("I miei turni", controller.getTurniMedicoCorrente());
    }

    @Override
    protected void eseguiComando(String comando) {
        if ("turni".equals(comando)) {
            mostraElenco("Turni", controller.getTurniMedicoCorrente());
        } else if ("agendaGiornaliera".equals(comando)) {
            agendaGiornaliera();
        } else if ("agendaSettimanale".equals(comando)) {
            agendaSettimanale();
        } else if ("prestazioni".equals(comando)) {
            mostraElenco("Prestazioni", controller.getPrestazioniMedicoCorrente());
        } else if ("nuovaPrestazione".equals(comando)) {
            nuovaPrestazione();
        } else if ("inserisciEsito".equals(comando)) {
            inserisciEsito();
        }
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
        if (chiediDati("Nuova prestazione", new String[]{"Ricovero aperto o programmato:", "Tipo:",
            "Inizio (gg/mm/aaaa hh:mm):", "Fine (gg/mm/aaaa hh:mm):"},
                new JComponent[]{ricovero, tipo, inizio, fine})) {
            controller.registraPrestazione(ricovero.getSelectedIndex(), (String) tipo.getSelectedItem(),
                    inizio.getText(), fine.getText());
            mostraElenco("Prestazioni", controller.getPrestazioniMedicoCorrente());
        }
    }

    private void inserisciEsito() {
        final JComboBox<String> prestazione = creaMenu(controller.getPrestazioniMedicoCorrente());
        final JTextField esito = new JTextField(controller.getEsitoPrestazione(0), 35);
        prestazione.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                esito.setText(controller.getEsitoPrestazione(prestazione.getSelectedIndex()));
            }
        });
        if (chiediDati("Inserisci / modifica esito", new String[]{"Prestazione:", "Esito:"},
                new JComponent[]{prestazione, esito})) {
            controller.modificaEsito(prestazione.getSelectedIndex(), esito.getText());
            mostraElenco("Prestazioni", controller.getPrestazioniMedicoCorrente());
        }
    }

    private String oggi() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
