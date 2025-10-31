package SAE302; // indique le package de la classe

import javax.swing.*; // outils graphiques Swing
import java.awt.*;
import java.sql.*; // pour manipuler la base de donnees

public class CreateUser extends JFrame { // classe qui herite d'une fenetre (JFrame)
    private JTextField usernameField; // champ pour le nom d'user
    private JPasswordField passwordField; // champ pour le mdp
    private JPasswordField confirmPasswordField; // champ confirmer
    private DbManager dbManager; // objet du fichier DBmanager pour gerer la connexion a la DB

    public CreateUser() {
        try {

            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); // on défini le theme
        } catch (Exception e) {
            e.printStackTrace(); // on affiche l'erreur si le theme n'est pas récuperer

        }

        dbManager = new DbManager();        // on cree une instance du gestionnaire de DB


        // parametres de la fenetre
        setTitle("Créer un compte");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //dispose on close = n'arrete pas l'appli ferme juste la fenetre
        setLocationRelativeTo(null); // met au milieu


        Color backgroundColor = new Color(0xFDF6E3);
        Color textColor = new Color(0x586E75);
        Color fieldBackground = new Color(0xEEE8D5);
        Color buttonColor = new Color(0x8B4513);
        Color buttonTextColor = Color.WHITE;


        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10)); // 4 ligne 2 collones 10h 10V horizontal et vertical entre les composant
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // padding de 20
        panel.setBackground(backgroundColor); // met le background

        JLabel usernameLabel = new JLabel("Nom d'utilisateur:");
        JLabel passwordLabel = new JLabel("Mot de passe:");
        JLabel confirmPasswordLabel = new JLabel("Confirmer le mot de passe:");
        usernameLabel.setForeground(textColor);
        passwordLabel.setForeground(textColor);
        confirmPasswordLabel.setForeground(textColor);

        // champs texte avec style
        usernameField = new JTextField(); // cree le champ user
        styleField(usernameField, fieldBackground, textColor); // applique le style au champ user

        passwordField = new JPasswordField(); // cree le champ mdp
        styleField(passwordField, fieldBackground, textColor); // applique le style au champ mdp

        confirmPasswordField = new JPasswordField(); // cree le champ confirmer mdp
        styleField(confirmPasswordField, fieldBackground, textColor); // applique le style au champ confirmer mdp


        JButton createButton = new JButton("Créer"); // cree le bouton creer
        styleButton(createButton, buttonColor, buttonTextColor); // applique le style au bouton creer
        createButton.addActionListener(e -> creerCompte()); // ajoute un event pr creer compte avec classe anonyme pour eviter de creer une classe séparée qui implémente ActionListener.

        JButton cancelButton = new JButton("Annuler"); // cree le bouton annuler
        styleButton(cancelButton, buttonColor, buttonTextColor); // applique le style au bouton annuler
        cancelButton.addActionListener(e -> dispose()); // ajoute un event pr fermer la fenetre

        // on assemble tout dans le panel
        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(confirmPasswordLabel);
        panel.add(confirmPasswordField);
        panel.add(createButton);
        panel.add(cancelButton);

        // ajoute le panel a la fenetre
        add(panel);

        getContentPane().setBackground(backgroundColor); // on applique la couleur de fond
    }


    private void styleField(JTextField field, Color backgroundColor, Color textColor) {
        field.setBackground(backgroundColor); // set fond du champ
        field.setForeground(textColor); // set couleur texte
        field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); // set bordure grise
    }

    private void styleButton(JButton button, Color backgroundColor, Color textColor) {
        button.setBackground(backgroundColor); // set fond bouton
        button.setForeground(textColor); // set couleur texte bouton
        button.setFocusPainted(false); // pas de contour focus
        button.setBorderPainted(false); // pas de bordure par defaut
        button.setContentAreaFilled(true); // remplissage contenu
        button.setOpaque(true); // rend opaque
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20)); // marge interne
        button.setFont(new Font("Arial", Font.BOLD, 14)); // set police
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // set curseur main

        // gere les effets visuels au survol / clic
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.darker()); // survol, plus fonce
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor); // sort survol, couleur normal
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.darker().darker()); // clic presse, encore plus fonce
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.darker()); // relache clic, retour a fonce
            }
        });
    }

    private void creerCompte() {
        // recupere les valeurs des champs
        String username = usernameField.getText(); // recup nom user
        String password = new String(passwordField.getPassword()); // recup mdp
        String confirmPassword = new String(confirmPasswordField.getPassword()); // recup confirm mdp

        // verif champs vides
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) { // || veut dire ou
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs", "Erreur", JOptionPane.ERROR_MESSAGE); // msg erreur champs vides
            return; // sort de la methode
        }

        // verif mots de passe identiques
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Les mots de passe ne correspondent pas", "Erreur", JOptionPane.ERROR_MESSAGE); // msg erreur mdp pas pareil
            return; // sort de la methode
        }

        // BDD
        try (Connection conn = dbManager.obtenirConnexion()) { // tente co a la BDD
            // requete SQL
            String sql = "INSERT INTO Utilisateur (NomUtilisateur, MDP) VALUES (?, ?)"; // req pour inserer user
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) { // prepare la req
                //psmt PreparedSteatment
                pstmt.setString(1, username); // remplace ? par nom user
                pstmt.setString(2, password); // remplace ? mdp
                pstmt.executeUpdate(); // execute la req

                // si ca marche, on affiche un message
                JOptionPane.showMessageDialog(this, "Compte créé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE); // msg succes
                // ferme la fenetre
                dispose(); // ferme la fenetre
            }
        } catch (SQLException e) { // si erreur SQL
            // si erreur SQL
            e.printStackTrace(); // affiche l'erreur
            JOptionPane.showMessageDialog(this, "Erreur lors de la création du compte", "Erreur", JOptionPane.ERROR_MESSAGE); // msg erreur creation
        }
    }
}