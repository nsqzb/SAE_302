package SAE302;

import javax.swing.*; // outils graphiques Swing boutons
import java.awt.*; // couleur
import java.awt.event.WindowAdapter; // gere les actions sur la fenetre
import java.awt.event.WindowEvent; // detecte les actions sur la fenetre
import java.sql.*; // requete sql
import java.util.HashSet; // stockage d'elt sans ordre particulier
import java.util.Map; //dico clé valeur
import java.util.Set; //liste d'element unique

public class Conversation extends JFrame { // classe Conversation herite de JFrame pour la fenetre
    private JTextArea chatArea; // zone de texte pour afficher les messages du chat
    private JTextField messageField; // champ de texte pour saisir les messages a envoyer
    private ClientMessagerie client; // instance du client de messagerie pour gerer la communication
    private String recipient; // destinataire  des messages
    private volatile boolean running; // flag pour controler le thread de reception des messages
    private Thread messageListener; // thread qui ecoute les messages entrants
    private DefaultListModel<String> listModel; // la liste des conversations
    private JList<String> conversationsList; // composant graphique pour afficher la liste des conversations

    public Conversation(ClientMessagerie client, String recipient) {
        this.client = client; // assigne l'objet client à l'attribut client
        this.recipient = recipient; //  le destinataire = recipient
        this.running = true; // définit running à true donc thread est en cours
        client.setRecipient(recipient); // configure le client pour qu'il envoie des messages au destinataire spécifié
        setTitle(recipient + (client.isEphemeral() ? " (Mode éphémère)" : "")); // définit le titre de la fenêtre et si c'est en mode éphémère
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //  action par défaut lors de la fermeture de la fenêtre
        setSize(800, 600); // définit la taille de la fenêtre


        addWindowListener(new WindowAdapter() { // ajoute un écouteur d'événements de fenêtre en utilisant une classe anonyme WindowAdapter
            @Override
            public void windowClosing(WindowEvent e) { // Ovveride  la méthode windowClosing, appelée lorsque la fenêtre est en train de se fermer
                running = false; // définit le booleen  à false pour indiquer que le thread doit s'arrêter
                if (messageListener != null) { // vérifie si le thread  existe
                    messageListener.interrupt(); // interrompt le thread
                }
            }
        });

        initUI(); //initialise l'interface
        if (!client.isEphemeral()) { //si le client n'est pas ephémère on charge
            chargerHistorique(); // l'historique
            chargerConversations(); //conversation
        }

        messageListener = new Thread(this::ecouterMsgs); //on défini le thread :: opérateur de référence
        messageListener.start(); // on lance le thread
    }

    private void initUI() {
        Color solarizedBase = new Color(253, 246, 227); // couleur de fond
        Color solarizedAccent = new Color(238, 232, 213); // couleur accent
        Color solarizedText = new Color(101, 123, 131); // couleur de texte

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT); //divise la fenetre en deux
        splitPane.setDividerLocation(250); // endroit ou la division ce fait 250 à partir de la gauche


        JPanel leftPanel = new JPanel(new BorderLayout());  // crée un panel et
        leftPanel.setBackground(solarizedBase); // met la couleur de fond au panel de gauche

        JPanel headerLeftPanel = new JPanel(new BorderLayout()); // crée le header
        headerLeftPanel.setBackground(solarizedBase); // défini la couleur

        JLabel conversationsLabel = new JLabel("Conversations"); // titre
        conversationsLabel.setHorizontalAlignment(SwingConstants.CENTER); // titre aligné au centre
        conversationsLabel.setFont(new Font("Arial", Font.BOLD, 14)); // police

        JButton addButton = creerBouton("+"); //bouton ajout conversatiin
        addButton.setPreferredSize(new Dimension(40, 30)); // taille bouton
        addButton.addActionListener(e -> { //si bouton cliqué alors
            String newRecipient = JOptionPane.showInputDialog(this, //pop up
                    "Avec qui voulez-vous discuter ?",
                    "Nouvelle conversation",
                    JOptionPane.QUESTION_MESSAGE); // apparence pop up  plusiseurs choix dipso

            if (newRecipient != null && !newRecipient.trim().isEmpty()) { //si on a pas de destinaitaire donc premiere connexion
                changerConversation(newRecipient.trim()); // ajoute destinaitaire
                if (!listModel.contains(newRecipient.trim())) { // si on a deja un destinataire donc on été déja en conv
                    listModel.addElement(newRecipient.trim()); // change de destinataire
                }
            }
        });

        headerLeftPanel.add(conversationsLabel, BorderLayout.CENTER); // positionne le conversation au milieu
        headerLeftPanel.add(addButton, BorderLayout.EAST); // ajoute le bouton a droite du header
        leftPanel.add(headerLeftPanel, BorderLayout.SOUTH); // place le header au nord donc en haut du panel gauche

        listModel = new DefaultListModel<>(); // crée un modèle de liste
        conversationsList = new JList<>(listModel); // crée une JList avec le modèle
        conversationsList.setBackground(solarizedAccent); // définit la couleur de fond de la liste des conversations
        conversationsList.setForeground(solarizedText); // définit la couleur du texte de la liste des conversations
        conversationsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // selectionner une conversation à la fois
        conversationsList.addListSelectionListener(e -> { // ajoute un listener  pour les changements de conv
            if (!e.getValueIsAdjusting()) { // vérifie si sélection est terminé
                String selectedUser = conversationsList.getSelectedValue(); //obtient l'utilisateur
                if (selectedUser != null) { // vérifie qu'un utilisateur sélectionné
                    String cleanUsername = selectedUser.split(" ")[0]; // extrait le nom d'utilisateur
                    changerConversation(cleanUsername); // change la conversation vers l'utilisateur sélectionné
                }
            }
        });

        JScrollPane listScrollPane = new JScrollPane(conversationsList); //defini la liste dans l'interface
        leftPanel.add(listScrollPane, BorderLayout.CENTER); //on met cette liste sur le panel de gauche

        JPanel rightPanel = new JPanel(new BorderLayout()); // définition du panel de conv a droite
        rightPanel.setBackground(solarizedBase); // on applique le theme

        JPanel headerPanel = new JPanel(new BorderLayout()); // on crée un header
        headerPanel.setBackground(solarizedAccent); // on y met le theme accentuer
        JLabel headerLabel = new JLabel("Conversation avec " + recipient); // on met du texte pour indiquer a qui on parle
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16)); // mise en page du texte
        headerLabel.setForeground(solarizedText); // couleur du texte
        headerLabel.setHorizontalAlignment(SwingConstants.CENTER); // on met ce texte au milieu du header
        headerPanel.add(headerLabel, BorderLayout.CENTER); // et on centre le header

        chatArea = new JTextArea(); // crée une zone de texte pour afficher les messages
        chatArea.setEditable(false); // rend la zone de chat non modifiable
        chatArea.setLineWrap(true); // active le retour à la ligne
        chatArea.setWrapStyleWord(true); // retourne à la ligne au niveau des mots
        chatArea.setBackground(solarizedAccent);  //couleur de fond
        chatArea.setForeground(solarizedText); // la couleur du texte
        chatArea.setFont(new Font("Arial", Font.PLAIN, 14)); // police du texte
        chatArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // ajoute une bordure vide
        JScrollPane chatScrollPane = new JScrollPane(chatArea); // crée un panneau défilant

        JPanel bottomPanel = new JPanel(new BorderLayout()); //panel du bas
        bottomPanel.setBackground(solarizedBase); // theme
        messageField = new JTextField(); // emplacement poour ecrire le texte
        messageField.setFont(new Font("Arial", Font.PLAIN, 14)); //police d'écriture
        JButton sendButton = creerBouton("Envoyer"); // bouton envoyer
        sendButton.addActionListener(e -> envoyerMsg()); // on ecoute quand il est clique r
        bottomPanel.add(messageField, BorderLayout.CENTER); //on ajoute au panel du bas notre champ
        bottomPanel.add(sendButton, BorderLayout.EAST); // et on met le bouton a droite

        rightPanel.add(headerPanel, BorderLayout.NORTH); // on ajoute  le header en haut
        rightPanel.add(chatScrollPane, BorderLayout.CENTER); // on ajoute les messages au centre
        rightPanel.add(bottomPanel, BorderLayout.SOUTH); // on ajoute la barre pour taper le texte

        splitPane.setLeftComponent(leftPanel); // on sépare la fenetre et on place le left panel a gauche
        splitPane.setRightComponent(rightPanel); // pareil a droite

        add(splitPane); // on ajoute ça a la fenetre
    }

    private JButton creerBouton(String texte) { // redéfinition des boutons
        JButton bouton = new JButton(texte); // crée un nouveau bouton avec le texte
        bouton.setFont(new Font("Arial", Font.BOLD, 14)); // police du texte dans le bouton
        bouton.setFocusPainted(false); // désactive le surlignage a cause du  focus sur le bouton
        bouton.setBackground(new Color(139, 69, 19)); //  la couleur de fond du bouton (marron)
        bouton.setForeground(Color.WHITE); //  couleur du texte du bouton (blanc)
        bouton.setOpaque(true); // rend le bouton opaque pour que la couleur de fond soit visible
        bouton.setBorderPainted(false); // désactive la couleur  de la bordure du bouton
        return bouton; // retourne le bouton configuré

    }

    private void chargerHistorique() {
        if (client.isEphemeral()) return; // si le client est éphémère, ne charge pas l'historique

        chatArea.setText(""); // vide la zone de chat avant de charger l'historique
        try {
            DbManager dbManager = new DbManager(); // crée une instance de DbManager
            Connection conn = dbManager.obtenirConnexion(); // obtient une connexion à la DB
            String sql = "SELECT Expediteur, Message, DateEnvoi FROM Messages " +
                    "WHERE (Expediteur = ? AND Destinataire = ?) OR " +
                    "(Expediteur = ? AND Destinataire = ?) " +
                    "ORDER BY DateEnvoi ASC"; // requête SQL pour sélectionner les messages échangés entre le client et le destinataire triés par date d'envoi

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) { // prépare la requête SQL
                pstmt.setString(1, client.getUsername()); // Expéditeur avec le nom d'utilisateur du client
                pstmt.setString(2, recipient); //  le destinataire
                pstmt.setString(3, recipient); // Expéditeur avec le destinataire
                pstmt.setString(4, client.getUsername()); //  Destinataire avec le nom d'utilisateur du client

                ResultSet rs = pstmt.executeQuery(); // exécute la requête et obtient le résultat
                while (rs.next()) { // parcourt chaque ligne du résultat
                    String expediteur = rs.getString("Expediteur"); // récupère le nom de l'expéditeur
                    String message = rs.getString("Message"); // récupère le contenu du message
                    String dateEnvoi = rs.getString("DateEnvoi"); // récupère la date d'envoi du message
                    chatArea.append(expediteur + " [" + dateEnvoi + "]: " + message + "\n"); // ajoute le message formaté à la zone de chat
                }
            }
            conn.close(); // ferme la connexion à la BDD
        } catch (SQLException e) { // catch  les exceptions SQL
            e.printStackTrace(); // affiche les erreurs
        }
    }

    private void chargerConversations() { // méthode pour charger les conversations
        listModel.clear(); // vide le modèle de liste avant de charger de nouvelles conversations

        // Ajouter les utilisateurs connectés
        Map<String, String> connectedUsers = client.getConnectedUsers(); // récupère les utilisateurs connectés avec leur statut
        for (Map.Entry<String, String> entry : connectedUsers.entrySet()) { // parcourt chaque utilisateur connecté
            String user = entry.getKey(); // obtient le nom d'utilisateur
            if (!user.equals(client.getUsername())) { // n'ajoure pas lui meme  lui-même
                String status = entry.getValue(); // obtient le statut de l'utilisateur"
                String displayText = user + (status.equals("EPHEMERAL") ? "( mode éphémère)" : " (en ligne)"); // ajoute status
                listModel.addElement(displayText); // ajoute l'utilisateur à la liste
            }
        }


        try { // avec qui user a déja parler
            DbManager dbManager = new DbManager(); // crée une  connexion a la BDD
            Connection conn = dbManager.obtenirConnexion(); // obtient une connexion à la base de données
            Set<String> conversations = new HashSet<>(); // crée un dico pour stocker les interlocuteur s

            String sql = "SELECT DISTINCT " +
                    "CASE " +
                    "    WHEN Expediteur = ? THEN Destinataire " +
                    "    ELSE Expediteur " +
                    "END as Interlocuteur " +
                    "FROM Messages " +
                    "WHERE Expediteur = ? OR Destinataire = ?"; // requête SQL pour obtenir les interlocuteurs distincts

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) { // prépare la requête SQL
                pstmt.setString(1, client.getUsername()); // définit  1 Expediteur du case
                pstmt.setString(2, client.getUsername()); // définit 2eme Expediteur du case
                pstmt.setString(3, client.getUsername()); // définit  le Destinataire
                ResultSet rs = pstmt.executeQuery(); // exécute la requête et obtient les résultats

                while (rs.next()) { // parcourt les résultats de la requête
                    String interlocuteur = rs.getString("Interlocuteur"); // récupère l'interlocuteur
                    if (!connectedUsers.containsKey(interlocuteur)) { // vérifie si l'interlocuteur n'est pas déjà connecté
                        listModel.addElement(interlocuteur + " " +"hors ligne"); // ajoute l'interlocuteur avec une icône indiquant qu'il est déconnecté
                    }
                }
            }
            conn.close(); // ferme la connexion à la base de données
        } catch (SQLException e) { // capture les exceptions SQL
            e.printStackTrace(); // affiche la pile d'erreurs en cas d'exception
        }
    }

    private void changerConversation(String newRecipient) {
        this.recipient = newRecipient;
        client.setRecipient(newRecipient);
        setTitle("Conversation avec " + newRecipient);
        chargerHistorique();
    }

    private void envoyerMsg() { // méthode pour envoyer un message
        String message = messageField.getText().trim(); // récupère le texte saisi dans le champ de message et supprime les espaces en début et fin
        if (!message.isEmpty()) { // vérifie si le message n'est pas vide
            client.envoyerMsg(message); // envoie le message via l'objet client
            chatArea.append(client.getUsername() + ": " + message + "\n"); // ajoute le message envoyé à la zone de chat avec le nom de l'utilisateur
            messageField.setText(""); // vide le champ de saisie
        }
    }

    private void ecouterMsgs() { // les messages entrants
        while (running) { // tant que l'application est en cours d'exécution
            String message = client.readMessage(); // lit un message entrant via client
            if (message != null) { //  si un message a été reçu
                if (message.startsWith("USERS:")) { // si le message commence par "USERS:"
                    SwingUtilities.invokeLater(this::chargerConversations); // met à jour la liste des conversations sur l'interface
                } else if (message.startsWith("EPHEMERAL:")) { // si le message commence par "EPHEMERAL:"
                    message = message.substring(10); // supprime le préfixe "EPHEMERAL:"
                    final String finalMessage = message; // crée une variable  pour utilisation dans la classe anonyme
                    SwingUtilities.invokeLater(() ->
                            chatArea.append(finalMessage + "\n") // ajoute le message à la zone de chat de  l'interface
                    );
                } else { // pour tous les autres messages
                    final String finalMessage = message; // crée une variable  pour utilisation dans la classe anonyme
                    SwingUtilities.invokeLater(() ->
                            chatArea.append(finalMessage + "\n") // ajoute le message à la zone de chat de  l'interface
                    );
                }
            }
        }
    }
}
