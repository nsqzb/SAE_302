package SAE302;

import javax.swing.*;
import java.awt.*;

public class Application extends JFrame {
    public Application() {
        setTitle("ECHO - Lancer des Clients"); // titre fenetre
        setSize(400, 300); //taille fenetre
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //ferme appli completement
        setLocationRelativeTo(null); //mettre au milieu

        try {
            setIconImage(new ImageIcon(getClass().getResource("/logo.png")).getImage()); //logo appli
        } catch (Exception e) {
            System.err.println("Logo non trouvé"); // erreur logo
        }

        JPanel panel = new JPanel(); // nv panel
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50)); // border de 50
        panel.setLayout(new GridLayout(3, 1, 10, 10)); // 3 lignes 1 collone 10/10 de gap
        panel.setBackground(new Color(253, 246, 227)); // couleur solaried

        JButton client1Button = creerBouton("Lancer les clients"); // bouton lancer client
        client1Button.addActionListener(e -> launchClient("Client")); // detecteur de clic ecriture 1

        JButton createButton = creerBouton("Creer un compte"); // crée un compte bouton
        createButton.addActionListener(e -> { // detecteur de clic ecriture 2
            CreateUser creerUtilisateur = new CreateUser();
            creerUtilisateur.setVisible(true); // afiche fenetre
        });

        panel.add(client1Button); //ajt au panel
        panel.add(createButton); // ajt au panel
        add(panel); // ajt panel a la fenetre
    }

    private JButton creerBouton(String texte) {//personaliser  bouton
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("Arial", Font.BOLD, 14)); // taille txt
        bouton.setFocusPainted(false);
        bouton.setBorderPainted(false);
        bouton.setOpaque(true);
        bouton.setBackground(new Color(139, 69, 19)); // couleur bouton
        bouton.setForeground(Color.WHITE);
        return bouton;
    }

    private void launchClient(String clientName) { // pop up pour ip du serveur
        SwingUtilities.invokeLater(() -> {
            String serverAddress = JOptionPane.showInputDialog( //pop up
                    null,
                    "Entrez l'adresse du serveur (ex : 192.168.1.1) :", // addresse du serveur pour remplacer le relais
                    "Adresse du serveur",
                    JOptionPane.QUESTION_MESSAGE // pop up
            );

            if (serverAddress == null || serverAddress.trim().isEmpty()) { //si nul alors on met localhost
                serverAddress = "localhost";
                System.out.println("Adresse IP saisie incorrecte  : " );
            }

            System.out.println("Adresse IP saisie : " + serverAddress); // affiche ip tapé dans la console

            Connexion connexion = new Connexion(); // si connexion ok on affiche fenetre de connexion
            connexion.setVisible(true);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Application app = new Application();
            app.setVisible(true);
        });
    }
}
