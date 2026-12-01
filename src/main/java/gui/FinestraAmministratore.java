package gui;

import controller.Controller;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FinestraAmministratore extends Finestra {
    private static final String[] GIORNI = {"Lunedì", "Martedì", "Mercoledì", "Giovedì",
        "Venerdì", "Sabato", "Domenica"};

    public FinestraAmministratore(Controller controller, Home home) {
        super("Amministratore", controller, home);

        aggiungiPulsante("Elenco pazienti", "pazienti");
        aggiungiPulsante("Nuovo paziente", "nuovoPaziente");
        aggiungiPulsante("Modifica paziente", "modificaPaziente");
        aggiungiPulsante("Elenco ricoveri", "ricoveri");
        aggiungiPulsante("Nuovo ricovero", "nuovoRicovero");
        aggiungiPulsante("Modifica ricovero", "modificaRicovero");
        aggiungiPulsante("Dimetti paziente", "dimettiPaziente");
        aggiungiPulsante("Letti disponibili", "lettiDisponibili");
        aggiungiPulsante("Dimissioni previste", "dimissioniPreviste");
        aggiungiPulsante("Elenco medici", "medici");
        aggiungiPulsante("Assegna turno", "assegnaTurno");
        mostraElenco("Pazienti", controller.getPazienti());
    }

    @Override
    protected void eseguiComando(String comando) {
        if ("pazienti".equals(comando)) {
            mostraElenco("Pazienti", controller.getPazienti());
        } else if ("nuovoPaziente".equals(comando)) {
            nuovoPaziente();
        } else if ("modificaPaziente".equals(comando)) {
            modificaPaziente();
        } else if ("ricoveri".equals(comando)) {
            mostraElenco("Ricoveri", controller.getRicoveri());
        } else if ("nuovoRicovero".equals(comando)) {
            nuovoRicovero();
        } else if ("modificaRicovero".equals(comando)) {
            modificaRicovero();
        } else if ("dimettiPaziente".equals(comando)) {
            dimettiPaziente();
        } else if ("lettiDisponibili".equals(comando)) {
            lettiDisponibili();
        } else if ("dimissioniPreviste".equals(comando)) {
            dimissioniPreviste();
        } else if ("medici".equals(comando)) {
            mostraElenco("Medici", controller.getMedici());
        } else if ("assegnaTurno".equals(comando)) {
            assegnaTurno();
        }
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
        final JComboBox<String> paziente = creaMenu(controller.getPazienti());
        String[] dati = controller.getDatiPaziente(0);
        final JTextField nome = new JTextField(dati[1], 16);
        final JTextField cognome = new JTextField(dati[2], 16);
        paziente.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] selezionato = controller.getDatiPaziente(paziente.getSelectedIndex());
                nome.setText(selezionato[1]);
                cognome.setText(selezionato[2]);
            }
        });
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
        final JComboBox<String> ricovero = creaMenu(controller.getRicoveri());
        final JComboBox<String> letto = creaMenu(controller.getLetti());
        String[] dati = controller.getDatiRicovero(0);
        letto.setSelectedItem(dati[0]);
        final JTextField inizio = new JTextField(dati[1], 16);
        final JTextField prevista = new JTextField(dati[2], 16);
        final JTextField effettiva = new JTextField(dati[3], 16);
        ricovero.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] selezionato = controller.getDatiRicovero(ricovero.getSelectedIndex());
                letto.setSelectedItem(selezionato[0]);
                inizio.setText(selezionato[1]);
                prevista.setText(selezionato[2]);
                effettiva.setText(selezionato[3]);
            }
        });
        if (chiediDati("Modifica ricovero", new String[]{"Ricovero:", "Letto:",
            "Ingresso (gg/mm/aaaa hh:mm):", "Dimissione prevista:", "Dimissione effettiva (facoltativa):"},
                new JComponent[]{ricovero, letto, inizio, prevista, effettiva})) {
            controller.modificaRicovero(ricovero.getSelectedIndex(), (String) letto.getSelectedItem(),
                    inizio.getText(), prevista.getText(), effettiva.getText());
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
