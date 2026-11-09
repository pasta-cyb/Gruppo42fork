package gui;

import controller.Controller;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;

public class Home {
    private JFrame frame;
    private JTextField campoLogin;
    private JPasswordField campoPassword;
    private Controller controller;

    public Home(Controller controller) {
        this.controller = controller;

        frame = new JFrame("Gestione Ospedale - Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel pannello = new JPanel(new GridLayout(3, 2, 5, 5));
        campoLogin = new JTextField(15);
        campoPassword = new JPasswordField(15);
        JButton bottoneAccedi = new JButton("Accedi");

        pannello.add(new JLabel("Login:"));
        pannello.add(campoLogin);
        pannello.add(new JLabel("Password:"));
        pannello.add(campoPassword);
        pannello.add(new JLabel(""));
        pannello.add(bottoneAccedi);

        bottoneAccedi.addActionListener(e -> accedi());
        frame.getRootPane().setDefaultButton(bottoneAccedi);

        frame.setContentPane(pannello);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    public void mostra() {
        campoLogin.setText("");
        campoPassword.setText("");
        frame.setVisible(true);
    }

    private void accedi() {
        String login = campoLogin.getText();
        String password = new String(campoPassword.getPassword());
        if (!controller.login(login, password)) {
            JOptionPane.showMessageDialog(frame, "Login o password errati.", "Errore",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        frame.setVisible(false);
        if (controller.isAmministratore()) {
            new FinestraAmministratore(controller, this).mostra();
        } else {
            new FinestraMedico(controller, this).mostra();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Home(new Controller()).mostra());
    }
}
