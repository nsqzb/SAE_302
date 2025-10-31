package SAE302;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Connexion extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField ipField;
    private ClientMessagerie clientMessagerie;

    public Connexion() {
        setTitle("Connexion");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Adresse IP du serveur:"));
        ipField = new JTextField("localhost");
        panel.add(ipField);

        panel.add(new JLabel("Nom d'utilisateur:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Mot de passe:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        JButton connectButton = new JButton("Se connecter");
        connectButton.addActionListener(e -> gererConnexion());
        panel.add(connectButton);

        add(panel);
    }

    private void gererConnexion() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String serverIP = ipField.getText();

        if (username.isEmpty() || password.isEmpty() || serverIP.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            DbManager dbManager = new DbManager();
            Connection conn = dbManager.obtenirConnexion();
            String sql = "SELECT * FROM Utilisateur WHERE NomUtilisateur = ? AND MDP = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Connexion réussie!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                ouvrirMenuPrincipal(username, password, serverIP);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Nom d'utilisateur ou mot de passe incorrect", "Erreur", JOptionPane.ERROR_MESSAGE);
            }

            rs.close();
            pstmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur de connexion à la base de données", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ouvrirMenuPrincipal(String username, String password, String serverIP) {
        JFrame mainMenu = new JFrame("Menu Principal");
        mainMenu.setSize(400, 300);
        mainMenu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainMenu.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton conversationButton = new JButton("Acceder aux Conversations");
        conversationButton.addActionListener(e -> {
            String recipient = JOptionPane.showInputDialog(mainMenu, "Entrez le nom de l'utilisateur avec qui discuter:");
            if (recipient != null && !recipient.isEmpty()) {
                new Conversation(new ClientMessagerie(username, password, false, serverIP), recipient).setVisible(true);
                mainMenu.dispose();
            }
        });

        JButton ephemeralModeButton = new JButton("Mode Ephemere");
        ephemeralModeButton.addActionListener(e -> ouvrirModeEphemere(username, password, serverIP, mainMenu));

        panel.add(conversationButton);
        panel.add(ephemeralModeButton);
        mainMenu.add(panel);
        mainMenu.setVisible(true);
    }

    private void ouvrirModeEphemere(String username, String password, String serverIP, JFrame mainMenu) {
        JFrame ephemeralFrame = new JFrame("Mode Ephemere");
        ephemeralFrame.setSize(400, 200);
        ephemeralFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ephemeralFrame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField recipientField = new JTextField();
        panel.add(new JLabel("Avec qui voulez discuter ?"));
        panel.add(recipientField);

        JButton startChatButton = new JButton("Commencer la discussion");
        startChatButton.addActionListener(e -> {
            String recipient = recipientField.getText();
            if (recipient.isEmpty()) {
                JOptionPane.showMessageDialog(ephemeralFrame, "Veuillez entrer un nom d'utilisateur valide.", "Erreur", JOptionPane.ERROR_MESSAGE);
            } else {
                new Conversation(new ClientMessagerie(username, password, true, serverIP), recipient).setVisible(true);
                ephemeralFrame.dispose();
                mainMenu.dispose();
            }
        });

        panel.add(startChatButton);
        ephemeralFrame.add(panel);
        ephemeralFrame.setVisible(true);
    }
}
