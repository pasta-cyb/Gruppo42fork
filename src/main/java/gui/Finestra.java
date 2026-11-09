package gui;

import controller.Controller;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Parte comune alle finestre dell'amministratore e del medico:
 * una colonna di pulsanti a sinistra e un'area di testo per i risultati.
 */
public abstract class Finestra {
    protected JFrame frame;
    protected Controller controller;
    private Home home;
    private JPanel pannelloPulsanti;
    private JTextArea areaRisultati;

    protected Finestra(String titolo, Controller controller, Home home) {
        this.controller = controller;
        this.home = home;

        frame = new JFrame(titolo + " - " + controller.getLoginUtenteCorrente());
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        pannelloPulsanti = new JPanel(new GridLayout(0, 1, 5, 5));
        areaRisultati = new JTextArea(20, 70);
        areaRisultati.setEditable(false);

        JPanel contenitore = new JPanel(new BorderLayout());
        contenitore.add(pannelloPulsanti, BorderLayout.NORTH);

        frame.getContentPane().add(contenitore, BorderLayout.WEST);
        frame.getContentPane().add(new JScrollPane(areaRisultati), BorderLayout.CENTER);
    }

    public void mostra() {
        aggiungiPulsante("Logout", this::logout);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    protected void aggiungiPulsante(String testo, Runnable azione) {
        JButton bottone = new JButton(testo);
        bottone.addActionListener(e -> {
            try {
                azione.run();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
            }
        });
        pannelloPulsanti.add(bottone);
    }

    protected void mostraElenco(String titolo, List<String> righe) {
        StringBuilder testo = new StringBuilder(titolo).append("\n\n");
        if (righe.isEmpty()) {
            testo.append("Nessun risultato.");
        }
        for (String riga : righe) {
            testo.append(riga).append("\n");
        }
        areaRisultati.setText(testo.toString());
    }

    protected void messaggio(String testo) {
        JOptionPane.showMessageDialog(frame, testo);
    }

    /**
     * Mostra un piccolo modulo con etichette e campi.
     * Restituisce true se l'utente preme OK.
     */
    protected boolean chiediDati(String titolo, String[] etichette, JComponent[] campi) {
        JPanel pannello = new JPanel(new GridLayout(etichette.length, 2, 5, 5));
        for (int i = 0; i < etichette.length; i++) {
            pannello.add(new JLabel(etichette[i]));
            pannello.add(campi[i]);
        }
        int scelta = JOptionPane.showConfirmDialog(frame, pannello, titolo, JOptionPane.OK_CANCEL_OPTION);
        return scelta == JOptionPane.OK_OPTION;
    }

    protected JComboBox<String> creaMenu(List<String> voci) {
        return new JComboBox<>(voci.toArray(new String[0]));
    }

    private void logout() {
        controller.logout();
        frame.dispose();
        home.mostra();
    }
}
