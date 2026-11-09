package gui;

import controller.Controller;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FinestraAmministratore extends Finestra {
    private static final String[] GIORNI = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY",
        "FRIDAY", "SATURDAY", "SUNDAY"};

    public FinestraAmministratore(Controller controller, Home home) {
        super("Amministratore", controller, home);

        aggiungiPulsante("Elenco pazienti", () -> mostraElenco("Pazienti", controller.getPazienti()));
        aggiungiPulsante("Nuovo paziente", this::nuovoPaziente);
        aggiungiPulsante("Modifica paziente", this::modificaPaziente);
        aggiungiPulsante("Elenco ricoveri", () -> mostraElenco("Ricoveri", controller.getRicoveri()));
        aggiungiPulsante("Nuovo ricovero", this::nuovoRicovero);
        aggiungiPulsante("Modifica ricovero", this::modificaRicovero);
        aggiungiPulsante("Dimetti paziente", this::dimettiPaziente);
        aggiungiPulsante("Letti disponibili", this::lettiDisponibili);
        aggiungiPulsante("Dimissioni previste", this::dimissioniPreviste);
        aggiungiPulsante("Elenco medici", () -> mostraElenco("Medici", controller.getMedici()));
        aggiungiPulsante("Assegna turno", this::assegnaTurno);
    }

    private void nuovoPaziente() {
        JTextField cf = new JTextField(16);
        JTextField nome = new JTextField(16);
        JTextField cognome = new JTextField(16);
        if (chiediDati("Nuovo paziente", new String[]{"Codice fiscale:", "Nome:", "Cognome:"},
                new JComponent[]{cf, nome, cognome})) {
            controller.aggiungiPaziente(cf.getText(), nome.getText(), cognome.getText());
            mostraElenco("Pazienti", controller.getPazienti());
        }
    }

    private void modificaPaziente() {
        JComboBox<String> paziente = creaMenu(controller.getPazienti());
        JTextField nome = new JTextField(16);
        JTextField cognome = new JTextField(16);
        if (chiediDati("Modifica paziente", new String[]{"Paziente:", "Nuovo nome:", "Nuovo cognome:"},
                new JComponent[]{paziente, nome, cognome})) {
            controller.modificaPaziente(paziente.getSelectedIndex(), nome.getText(), cognome.getText());
            mostraElenco("Pazienti", controller.getPazienti());
        }
    }

    private void nuovoRicovero() {
        JComboBox<String> paziente = creaMenu(controller.getPazienti());
        JComboBox<String> letto = creaMenu(controller.getLetti());
        JTextField inizio = new JTextField(adesso(), 16);
        JTextField prevista = new JTextField(16);
        if (chiediDati("Nuovo ricovero", new String[]{"Paziente:", "Letto:",
            "Ingresso (gg/mm/aaaa hh:mm):", "Dimissione prevista:"},
                new JComponent[]{paziente, letto, inizio, prevista})) {
            controller.registraRicovero(paziente.getSelectedIndex(), (String) letto.getSelectedItem(),
                    inizio.getText(), prevista.getText());
            mostraElenco("Ricoveri", controller.getRicoveri());
        }
    }

    private void modificaRicovero() {
        JComboBox<String> ricovero = creaMenu(controller.getRicoveri());
        JComboBox<String> letto = creaMenu(controller.getLetti());
        JTextField inizio = new JTextField(16);
        JTextField prevista = new JTextField(16);
        if (chiediDati("Modifica ricovero", new String[]{"Ricovero:", "Letto:",
            "Ingresso (gg/mm/aaaa hh:mm):", "Dimissione prevista:"},
                new JComponent[]{ricovero, letto, inizio, prevista})) {
            controller.modificaRicovero(ricovero.getSelectedIndex(), (String) letto.getSelectedItem(),
                    inizio.getText(), prevista.getText());
            mostraElenco("Ricoveri", controller.getRicoveri());
        }
    }

    private void dimettiPaziente() {
        JComboBox<String> ricovero = creaMenu(controller.getRicoveri());
        JTextField dimissione = new JTextField(adesso(), 16);
        if (chiediDati("Dimetti paziente", new String[]{"Ricovero:", "Dimissione (gg/mm/aaaa hh:mm):"},
                new JComponent[]{ricovero, dimissione})) {
            controller.dimettiPaziente(ricovero.getSelectedIndex(), dimissione.getText());
            mostraElenco("Ricoveri", controller.getRicoveri());
        }
    }

    private void lettiDisponibili() {
        JComboBox<String> reparto = creaMenu(controller.getReparti());
        JTextField istante = new JTextField(adesso(), 16);
        if (chiediDati("Letti disponibili", new String[]{"Reparto:", "Data e ora:"},
                new JComponent[]{reparto, istante})) {
            mostraElenco("Letti liberi in " + reparto.getSelectedItem() + " il " + istante.getText(),
                    controller.getLettiDisponibili((String) reparto.getSelectedItem(), istante.getText()));
        }
    }

    private void dimissioniPreviste() {
        JTextField data = new JTextField(oggi(), 10);
        if (chiediDati("Dimissioni previste", new String[]{"Data (gg/mm/aaaa):"},
                new JComponent[]{data})) {
            mostraElenco("Pazienti in dimissione il " + data.getText(),
                    controller.getPazientiInDimissione(data.getText()));
        }
    }

    private void assegnaTurno() {
        JComboBox<String> medico = creaMenu(controller.getMedici());
        JComboBox<String> giorno = new JComboBox<>(GIORNI);
        JTextField inizio = new JTextField("08:00", 5);
        JTextField fine = new JTextField("14:00", 5);
        if (chiediDati("Assegna turno", new String[]{"Medico:", "Giorno:", "Ora inizio:", "Ora fine:"},
                new JComponent[]{medico, giorno, inizio, fine})) {
            controller.aggiungiTurno(medico.getSelectedIndex(), (String) giorno.getSelectedItem(),
                    inizio.getText(), fine.getText());
            messaggio("Turno assegnato.");
        }
    }

    private String adesso() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    private String oggi() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
