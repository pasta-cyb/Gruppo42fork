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
        pannello = new JPanel();
        pannello.setLayout(new GridBagLayout());
        pannello.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        final JLabel componente2 = new JLabel();
        componente2.setText("Gestione Ospedale");
        componente2.setFont(new Font("Dialog", 1, 18));
        GridBagConstraints posizione2 = new GridBagConstraints();
        posizione2.gridx = 0;
        posizione2.gridy = 0;
        posizione2.gridwidth = 2;
        posizione2.gridheight = 1;
        posizione2.weightx = 1.0;
        posizione2.weighty = 0.0;
        posizione2.fill = 1;
        posizione2.anchor = GridBagConstraints.WEST;
        posizione2.insets = new Insets(5, 5, 5, 5);
        pannello.add(componente2, posizione2);
        final JLabel componente3 = new JLabel();
        componente3.setText("Login:");
        GridBagConstraints posizione3 = new GridBagConstraints();
        posizione3.gridx = 0;
        posizione3.gridy = 1;
        posizione3.gridwidth = 1;
        posizione3.gridheight = 1;
        posizione3.weightx = 0.0;
        posizione3.weighty = 0.0;
        posizione3.fill = 0;
        posizione3.anchor = GridBagConstraints.WEST;
        posizione3.insets = new Insets(5, 5, 5, 5);
        pannello.add(componente3, posizione3);
        campoLogin = new JTextField();
        campoLogin.setColumns(22);
        GridBagConstraints posizione4 = new GridBagConstraints();
        posizione4.gridx = 1;
        posizione4.gridy = 1;
        posizione4.gridwidth = 1;
        posizione4.gridheight = 1;
        posizione4.weightx = 1.0;
        posizione4.weighty = 0.0;
        posizione4.fill = 1;
        posizione4.anchor = GridBagConstraints.WEST;
        posizione4.insets = new Insets(5, 5, 5, 5);
        pannello.add(campoLogin, posizione4);
        final JLabel componente5 = new JLabel();
        componente5.setText("Password:");
        GridBagConstraints posizione5 = new GridBagConstraints();
        posizione5.gridx = 0;
        posizione5.gridy = 2;
        posizione5.gridwidth = 1;
        posizione5.gridheight = 1;
        posizione5.weightx = 0.0;
        posizione5.weighty = 0.0;
        posizione5.fill = 0;
        posizione5.anchor = GridBagConstraints.WEST;
        posizione5.insets = new Insets(5, 5, 5, 5);
        pannello.add(componente5, posizione5);
        campoPassword = new JPasswordField();
        campoPassword.setColumns(22);
        GridBagConstraints posizione6 = new GridBagConstraints();
        posizione6.gridx = 1;
        posizione6.gridy = 2;
        posizione6.gridwidth = 1;
        posizione6.gridheight = 1;
        posizione6.weightx = 1.0;
        posizione6.weighty = 0.0;
        posizione6.fill = 1;
        posizione6.anchor = GridBagConstraints.WEST;
        posizione6.insets = new Insets(5, 5, 5, 5);
        pannello.add(campoPassword, posizione6);
        bottoneAccedi = new JButton();
        bottoneAccedi.setText("Accedi");
        GridBagConstraints posizione7 = new GridBagConstraints();
        posizione7.gridx = 1;
        posizione7.gridy = 3;
        posizione7.gridwidth = 1;
        posizione7.gridheight = 1;
        posizione7.weightx = 1.0;
        posizione7.weighty = 0.0;
        posizione7.fill = 1;
        posizione7.anchor = GridBagConstraints.WEST;
        posizione7.insets = new Insets(5, 5, 5, 5);
        pannello.add(bottoneAccedi, posizione7);
    }

    public JComponent $$$getRootComponent$$$() {
        return pannello;
    }
}
