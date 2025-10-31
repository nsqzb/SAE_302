package SAE302;

import java.io.*; // permet de gerer les flux d'entree sortie
import java.net.Socket; //outil pour les sockets
import java.sql.*;
import java.util.Map; // dico
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap; //hasmap
import java.util.Scanner;

public class ClientMessagerie {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private String recipient;
    private boolean ephemeral;
    private Map<String, String> connectedUsers;

    public ClientMessagerie(String username, String password, boolean ephemeral, String serverAddress) { //ClientMessagerie avec user mdp et boolenn pour mode éphémère
        this.username = username; // variable usernam  avec la valeur passée en paramètre
        this.ephemeral = ephemeral; //  variable ephemeral avec la valeur passée en paramètre
        this.connectedUsers = new ConcurrentHashMap<>(); //  ConcurrentHashMap pour stocker  users connectés  pour pas de soucis avec threads

        try {
            socket = new Socket(serverAddress, 10000); // connexion socket avec le serveur  sur le port 10000
            socket.setKeepAlive(true); //  Keep-Alive = true  pour maintenir la connexion active
            out = new PrintWriter(new BufferedWriter( // Initialise le flux  out pour envoyer des données au serveur
                    new OutputStreamWriter(socket.getOutputStream())), true); //  OutputStreamWriter pour convertir le flux de sortie en caractères  (envoie)
            in = new BufferedReader(new InputStreamReader(socket.getInputStream())); // flux in pour recevoir des données du serveur InputStreamReader et BufferedReader pour la lecture
            out.println(username); // Envoie  le user au serveur
            out.flush(); // flush = vider cache immédiatement
        } catch (IOException e) { // capture erreur
            e.printStackTrace(); // Affiche erreur
        }
    }

    public void envoyerMsg(String message) { //contenu du message en paramètre
        if (out != null && !socket.isClosed()) { // Vérifie que le flux out  pas nul et que le socket n'est pas fermé
            try {
                String formattedMessage; // variable pour stocker le message formaté avant envoi
                if (ephemeral) { // Vérifie si  mode éphémère = true
                    formattedMessage = "EPHEMERAL:" + recipient + ":" + message; // Formate  message pour le mode éphémère avec le préfixe
                } else { // Si  mode éphémère  off
                    formattedMessage = recipient + ":" + message; //message sans le préfixe
                }
                out.println(formattedMessage); // Envoie  message traité  au serveur via out
                out.flush(); // Vide cache du flux pour envoyer le message directement

                if (!ephemeral) { // Si le mode éphémère off alors sav dans bdd
                    DbManager dbManager = new DbManager(); // instance de DbManager
                    Connection conn = dbManager.obtenirConnexion(); // Obtient connexion
                    String sql = "INSERT INTO Messages (Expediteur, Destinataire, Message, DateEnvoi) VALUES (?, ?, ?, NOW())"; // Prépare la requête SQL
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) { // on prépare la requete
                        pstmt.setString(1, username); //remplace ? par username
                        pstmt.setString(2, recipient); //remplace ? par dest
                        pstmt.setString(3, message);  //remplace ? par le msg
                        pstmt.executeUpdate(); // Exécute la requête SQL
                    }
                    conn.close(); // Ferme la connexion a la bdd
                }
            } catch (Exception e) { // Capture erreur
                e.printStackTrace(); // Affiche les erreurs
            }
        }
    }

    public String readMessage() { // lit un message depuis le flux in et le retourne sous forme de chaîne de caractères
        try {
            if (in != null && socket.isConnected() && !socket.isClosed()) { //  si socket pas nul ET socket connecter ET socket pas fermé
                String message = in.readLine(); // Lit  ligne de texte depuis le flux in et la stocke dans la variable message
                if (message != null && message.startsWith("USERS:")) { // si message pas nul et que message commence par user
                    updateConnectedUsers(message.substring(6)); // si vrai alors on met a jour la liste de personnes connecté
                }
                return message; // Retourne le message lu
            }
        } catch (IOException e) { //capture erreur
            e.printStackTrace(); // affiche erreur
        }
        return null; // Retourne null si aucune lecture
    }

    private void updateConnectedUsers(String usersString) {
        connectedUsers.clear(); // Efface toutes les entrées  dans la map connectedUsers
        String[] users = usersString.split(","); // Divise la chaîne  en un tableau de chaînes séparer par des virgules
        for (String userInfo : users) { // Itère sur chaque elt  du tab user
            String[] parts = userInfo.split(":"); // Divise la chaîne userInfo  en un tableau de chaînes séparateur = :
            if (parts.length == 2) { // vérifie si tableau continent 2 elt
                connectedUsers.put(parts[0], parts[1]); // Ajoute  entrée dans la map avec la première partie la clé user et la deuxième partie  statut ou autre information
            }
        }
    }

    public String getUsername() {
        return username;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public boolean isEphemeral() {
        return ephemeral;
    }

    public Map<String, String> getConnectedUsers() {
        return connectedUsers;
    }
}