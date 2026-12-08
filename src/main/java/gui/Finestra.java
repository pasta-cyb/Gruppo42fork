package gui;

import controller.Controller;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public abstract class Finestra {
    protected JFrame frame;
    protected Controller controller;
    private Home home;
    private JPanel pannello;
    private JPanel pannelloPulsanti;
    private JLabel titoloRisultati;
    private JTextArea areaRisultati;
    private JScrollPane scorrimentoRisultati;
    private JTable tabellaLetti;
    private Timer timerLetti;
    private String repartoVisualizzato;
    private boolean pulsantiComuniAggiunti;

    {
        $$$setupUI$$$();
    }

    protected Finestra(String titolo, Controller controller, Home home) {
        this.controller = controller;
        this.home = home;
        frame = new JFrame(titolo + " - " + controller.getLoginUtenteCorrente());
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setContentPane(pannello);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logout();
            }
        });
        pannelloPulsanti.setLayout(new GridLayout(0, 1, 5, 5));
        areaRisultati.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        tabellaLetti = new JTable();
        tabellaLetti.setRowHeight(26);
        tabellaLetti.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selezionata, boolean focus, int riga, int colonna) {
                Component cella = super.getTableCellRendererComponent(table, value,
                        selezionata, focus, riga, colonna);
                if (colonna == 0 && "Occupato".equals(table.getValueAt(riga, 2))) {
                    cella.setForeground(Color.RED);
                } else if (selezionata) {
                    cella.setForeground(table.getSelectionForeground());
                } else {
                    cella.setForeground(table.getForeground());
                }
                return cella;
            }
        });
        timerLetti = new Timer(3000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (frame.isVisible() && repartoVisualizzato != null) {
                    try {
                        aggiornaLetti();
                    } catch (IllegalArgumentException errore) {
                        timerLetti.stop();
                        JOptionPane.showMessageDialog(frame, errore.getMessage(), "Errore database", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
    }

    public void mostra() {
        if (!pulsantiComuniAggiunti) {
            aggiungiPulsante("Situazione letti", "situazioneLetti");
            aggiungiPulsante("Logout", "logout");
            pulsantiComuniAggiunti = true;
        }
        frame.pack();
        frame.setMinimumSize(new Dimension(1000, 570));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    protected void aggiungiPulsante(String testo, String comando) {
        JButton bottone = new JButton(testo);
        bottone.setActionCommand(comando);
        bottone.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    if ("logout".equals(e.getActionCommand())) {
                        logout();
                    } else if ("situazioneLetti".equals(e.getActionCommand())) {
                        situazioneLetti();
                    } else {
                        eseguiComando(e.getActionCommand());
                    }
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(frame, ex.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        pannelloPulsanti.add(bottone);
    }

    protected abstract void eseguiComando(String comando);

    protected void mostraElenco(String titolo, List<String> righe) {
        timerLetti.stop();
        repartoVisualizzato = null;
        titoloRisultati.setText(titolo);
        String testo = "";
        if (righe.isEmpty()) {
            testo = "Nessun risultato.";
        }
        for (String riga : righe) {
            testo += riga + "\n\n";
        }
        areaRisultati.setText(testo);
        areaRisultati.setCaretPosition(0);
        scorrimentoRisultati.setViewportView(areaRisultati);
    }

    protected void messaggio(String testo) {
        JOptionPane.showMessageDialog(frame, testo);
    }

    protected boolean chiediDati(String titolo, String[] etichette, JComponent[] campi) {
        ModuloDati modulo = new ModuloDati(etichette, campi);
        boolean aggiornamentoAttivo = timerLetti.isRunning();
        timerLetti.stop();
        int scelta = JOptionPane.showConfirmDialog(frame, modulo.getPannello(), titolo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (aggiornamentoAttivo) {
            timerLetti.start();
        }
        return scelta == JOptionPane.OK_OPTION;
    }

    protected JComboBox<String> creaMenu(List<String> voci) {
        if (voci.isEmpty()) {
            throw new IllegalArgumentException("Nessun elemento disponibile nell'elenco.");
        }
        return new JComboBox<>(voci.toArray(new String[0]));
    }

    private void situazioneLetti() {
        JComboBox<String> reparto = creaMenu(controller.getReparti());
        if (chiediDati("Situazione attuale dei letti", new String[]{"Reparto:"},
                new JComponent[]{reparto})) {
            repartoVisualizzato = (String) reparto.getSelectedItem();
            aggiornaLetti();
            scorrimentoRisultati.setViewportView(tabellaLetti);
            timerLetti.start();
        }
    }

    private void aggiornaLetti() {
        DefaultTableModel dati = new DefaultTableModel(new String[]{"Letto", "Stanza", "Stato"}, 0) {
            @Override
            public boolean isCellEditable(int riga, int colonna) {
                return false;
            }
        };
        for (String[] riga : controller.getSituazioneLetti(repartoVisualizzato)) {
            dati.addRow(riga);
        }
        tabellaLetti.setModel(dati);
        titoloRisultati.setText("Letti di " + repartoVisualizzato
                + " - situazione attuale (codici rossi: letti occupati)");
    }

    private void logout() {
        timerLetti.stop();
        controller.logout();
        frame.dispose();
        home.mostra();
    }

    private void $$$setupUI$$$() {
        pannello = new JPanel();
        pannello.setLayout(new GridBagLayout());
        pannello.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        pannelloPulsanti = new JPanel();
        pannelloPulsanti.setLayout(new GridBagLayout());
        GridBagConstraints posizione2 = new GridBagConstraints();
        posizione2.gridx = 0;
        posizione2.gridy = 0;
        posizione2.gridwidth = 1;
        posizione2.gridheight = 2;
        posizione2.weightx = 0.0;
        posizione2.weighty = 0.0;
        posizione2.fill = 1;
        posizione2.anchor = GridBagConstraints.WEST;
        posizione2.insets = new Insets(5, 5, 5, 5);
        pannello.add(pannelloPulsanti, posizione2);
        titoloRisultati = new JLabel();
        titoloRisultati.setText("Gestione Ospedale");
        GridBagConstraints posizione3 = new GridBagConstraints();
        posizione3.gridx = 1;
        posizione3.gridy = 0;
        posizione3.gridwidth = 1;
        posizione3.gridheight = 1;
        posizione3.weightx = 1.0;
        posizione3.weighty = 0.0;
        posizione3.fill = 1;
        posizione3.anchor = GridBagConstraints.WEST;
        posizione3.insets = new Insets(5, 5, 5, 5);
        pannello.add(titoloRisultati, posizione3);
        scorrimentoRisultati = new JScrollPane();
        scorrimentoRisultati.setPreferredSize(new Dimension(860, 430));
        areaRisultati = new JTextArea();
        areaRisultati.setEditable(false);
        areaRisultati.setRows(20);
        areaRisultati.setColumns(70);
        scorrimentoRisultati.setViewportView(areaRisultati);
        GridBagConstraints posizione5 = new GridBagConstraints();
        posizione5.gridx = 1;
        posizione5.gridy = 1;
        posizione5.gridwidth = 1;
        posizione5.gridheight = 1;
        posizione5.weightx = 1.0;
        posizione5.weighty = 1.0;
        posizione5.fill = 3;
        posizione5.anchor = GridBagConstraints.WEST;
        posizione5.insets = new Insets(5, 5, 5, 5);
        pannello.add(scorrimentoRisultati, posizione5);
    }

    public JComponent $$$getRootComponent$$$() {
        return pannello;
    }
}
