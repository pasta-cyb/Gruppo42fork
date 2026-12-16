package gui;

import controller.Controller;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Home {
    private JFrame frame;
    private JPanel pannello;
    private JTextField campoLogin;
    private JPasswordField campoPassword;
    private JButton bottoneAccedi;
    private Controller controller;

    {
        $$$setupUI$$$();
    }

    public Home(Controller controller) {
        this.controller = controller;
        frame = new JFrame("Gestione Ospedale - Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(pannello);
        bottoneAccedi.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accedi();
            }
        });
        frame.getRootPane().setDefaultButton(bottoneAccedi);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
    }

    public void mostra() {
        campoLogin.setText("");
        campoPassword.setText("");
        frame.setVisible(true);
        campoLogin.requestFocusInWindow();
    }

    private void accedi() {
        String login = campoLogin.getText().trim();
        String password = new String(campoPassword.getPassword());
        campoPassword.setText("");
        boolean riconosciuto;
        try {
            riconosciuto = controller.login(login, password);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(frame, e.getMessage(), "Errore database", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!riconosciuto) {
            JOptionPane.showMessageDialog(frame, "Login o password errati.", "Errore",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        Finestra finestra;
        if (controller.isAmministratore()) {
            finestra = new FinestraAmministratore(controller, this);
        } else {
            finestra = new FinestraMedico(controller, this);
        }
        frame.setVisible(false);
        finestra.mostra();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    boolean demo = args.length == 1 && "--demo".equals(args[0]);
                    new Home(new Controller(!demo)).mostra();
                } catch (RuntimeException e) {
                    JOptionPane.showMessageDialog(null, e.getMessage(), "Avvio non riuscito", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private void $$$setupUI$$$() {
        pannello = new JPanel(new GridBagLayout());
        pannello.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel titolo = new JLabel("Gestione Ospedale");
        titolo.setFont(new Font("Dialog", Font.BOLD, 18));
        campoLogin = new JTextField(22);
        campoPassword = new JPasswordField(22);
        bottoneAccedi = new JButton("Accedi");

        GridBagConstraints posizione = new GridBagConstraints();
        posizione.insets = new Insets(5, 5, 5, 5);
        posizione.anchor = GridBagConstraints.WEST;
        posizione.gridx = 0;
        posizione.gridy = 0;
        posizione.gridwidth = 2;
        posizione.fill = GridBagConstraints.HORIZONTAL;
        posizione.weightx = 1;
        pannello.add(titolo, posizione);

        posizione.gridwidth = 1;
        posizione.fill = GridBagConstraints.NONE;
        posizione.weightx = 0;
        posizione.gridy = 1;
        pannello.add(new JLabel("Login:"), posizione);
        posizione.gridy = 2;
        pannello.add(new JLabel("Password:"), posizione);

        posizione.gridx = 1;
        posizione.weightx = 1;
        posizione.fill = GridBagConstraints.HORIZONTAL;
        posizione.gridy = 1;
        pannello.add(campoLogin, posizione);
        posizione.gridy = 2;
        pannello.add(campoPassword, posizione);
        posizione.gridy = 3;
        pannello.add(bottoneAccedi, posizione);
    }

    public JComponent $$$getRootComponent$$$() {
        return pannello;
    }
}
