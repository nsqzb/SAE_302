package SAE302;

import java.io.*; // permet de gerer les flux d'entree sortie
import java.net.*; // les sockets
import java.util.*; // fournit  List, Map
import java.util.concurrent.ConcurrentHashMap; // Map pour threads

public class ServerAppli {
    private ServerSocket serverSocket; // socket serveur pour ecouter les co
    private final Map<String, ClientHandler> connectedClients = new ConcurrentHashMap<>(); // liste des clients co

    public ServerAppli(int port) { // constructeur  un port en arg
        try {
            serverSocket = new ServerSocket(port, 50, InetAddress.getByName("0.0.0.0"));            // creation du serveur sur 0.0.0.0 pour ecouter toutes les cartes
            System.out.println("Serveur: en attente sur le port " + port); // affiche un message pour dire qu'on attend une connexion
            System.out.println("Adresse IP : " + InetAddress.getLocalHost().getHostAddress());// affiche l'adresse IP de la machine

            listenForClients(); // lance la methode qui va accepter les clients
        } catch (IOException e) {

            e.printStackTrace();// affiche la pile d'erreur
        }
    }

    private void listenForClients() { // methode qui tourne en boucle
        while (true) { // boucle infinie pour accepter tous les clients
            try {
                Socket clientSocket = serverSocket.accept(); // attend qu'un client se connecte

                ClientHandler handler = new ClientHandler(clientSocket); // cree un handler pour gerer ce client
                handler.start();// demarre un thread pour gerer les messages de ce client
            } catch (IOException e) {
                e.printStackTrace(); // si la connexion echoue affiche l'erreur
            }
        }
    }

    private void broadcastConnectedUsers() { // envoie la liste de tous les users co

        StringBuilder userList = new StringBuilder("USERS:");  // on construit un string qui commence par USERS: strinbuilder c comme une liste mais sur un string
        connectedClients.forEach((username, handler) -> { // on parcours chaque user avec classe anonyme Au lieu de definir “new Interface() { … }” pour chaque action,
            //on peut utiliser “(param) -> { … }
            // classe anonyme sert a utiliser une classe sans la définir utiliser dans les listener
            String status = handler.isEphemeral ? "EPHEMERAL" : "CONNECTED"; // on met EPHEMERAL si ephemeral, sinon CONNECTED
            userList.append(username).append(":").append(status).append(","); // on ajoute tout a la liste
        });


        String users = userList.toString();// on convertit le StringBuilder en vrai string

        connectedClients.values().forEach(handler -> handler.envoyerMsg(users));// on envoie ce texte a tous les clients avec classe anonyme
    }

    class ClientHandler extends Thread { // classe interne qui herite de Thread
        private final Socket socket; // socket pour communiquer avec ce client
        private BufferedReader in; // entree pour lire ce que le client envoie
        private PrintWriter out; // sortie pour repondre au client
        private String username; // stocke le nom du client
        private boolean isEphemeral = false; // indique si le mode ephemeral est actif

        public ClientHandler(Socket socket) { // constructeur qui recupere le  socket
            this.socket = socket; // on assigne la socket recu
        }

        @Override
        public void run() { // methode lance quand on fait start()
            try {
                // on prepare a lire (in) et ecrire (out)
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                authentifier();// on verifie et recupere le pseudo du client
                broadcastConnectedUsers();// on envoie la liste des utilisateurs apres co

                String message;  // on attend ses messages en boucle
                while ((message = in.readLine()) != null) {

                    System.out.println("Message recu de " + username + ": " + message);  // on affiche le message dans la console

                    traiterMsg(message);
                }

            } catch (IOException e) { // si une erreur arrive en lecture ecriture
                // on affiche l'erreur
                e.printStackTrace();
            } finally { // ce bloc est execute meme si on quitte le try
                // si on a un username valide, on le retire de la map
                if (username != null) {
                    connectedClients.remove(username);
                    // on envoie la nouvelle liste des utilisateurs
                    broadcastConnectedUsers();
                    // message de deco dans la console
                    System.out.println("Client deconnecte: " + username);
                }
                // on ferme la socket
                try {
                    if (!socket.isClosed()) {
                        socket.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        private void authentifier() throws IOException { // recupere le nom d'utilisateur
            // on lit la premiere ligne du flux
            username = in.readLine();

            // si c'est vide ou null on deconnecte
            if (username == null || username.trim().isEmpty()) {
                out.println("SYSTEM: Nom d'utilisateur invalide. Deconnexion.");
                socket.close();
                return;
            }

            // on stocke ce handler dans la map
            connectedClients.put(username, this);

            out.println("SYSTEM: Bienvenue, " + username + " !"); // message pour confirmer l'auth
        }

        private void traiterMsg(String message) { // gere le contenu recu du client
            // si on voit EPHEMERAL: au debut
            if (message.startsWith("EPHEMERAL:")) {
                // on active le mode ephemeral
                isEphemeral = true;
                // on supprime le prefixe
                message = message.substring("EPHEMERAL:".length()).trim();
            }

            // on separe ce qui est avant/apres le premier donc dest  et contenu
            String[] parts = message.split(":", 2);
            // si on ne trouve pas deux parties
            if (parts.length != 2) {
                // on envoie un message d'erreur au client
                envoyerMsg("SYSTEM: Format du message incorrect. Utilisez 'destinataire: message'.");
                return;
            }
            String recipient = parts[0].trim(); // le premier element c'est le destinataire

            String content = parts[1].trim(); // le second c'est le texte


            ClientHandler recipientHandler = connectedClients.get(recipient); // on recupere le handler du destinataire

            if (recipientHandler != null) { // si ephemeral est actif pour ce client
                String finalMessage;
                if (isEphemeral) { // on rajoute EPHEMERAL au message
                    finalMessage = "EPHEMERAL:" + username + ": " + content;
                } else { // sinon on envoie juste username: message
                    finalMessage = username + ": " + content;
                }


                recipientHandler.envoyerMsg(finalMessage);// on envoie au destinataire
            } else { // si le destinataire n'est pas co on envoie un msg d'erreur
                envoyerMsg("SYSTEM: Utilisateur " + recipient + " non connecte.");
            }
        }

        public void envoyerMsg(String msg) { // envoie un message texte a ce client
            out.println(msg); // on ecrit la chaine dans le flux
        }
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 10000; // on recupere le port dans les arguments ou on met 10000

        new ServerAppli(port); // on lance le serveur
    }
}