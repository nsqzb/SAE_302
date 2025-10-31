package SAE302;

import java.io.FileInputStream; //lire les fichier
import java.io.IOException;
import java.sql.*;
import java.util.Properties;

public class DbManager {
    private String dbUrl; // URL de la BDD
    private String dbUser; // user
    private String dbPassword; // mdp

    public DbManager() {
        chargerProprietes(); // charge les infos de config
    }

    private void chargerProprietes() {
        Properties properties = new Properties();
        try (FileInputStream file = new FileInputStream("src/properties/configuration.properties")) { //importe le fichier
            properties.load(file); // charge les infos depuis le fichier
            dbUser = properties.getProperty("db_user"); // recupere l'user
            dbPassword = properties.getProperty("db_pwd"); // recupere le mdp
            String dbHost = properties.getProperty("db_host"); // recupere ip
            String dbName = properties.getProperty("db_name"); // recupere nom de la base
            dbUrl = "jdbc:mariadb://" + dbHost + "/" + dbName; // construit l'URL
        } catch (IOException e) {
            e.printStackTrace(); // affiche une erreur si probleme
            System.err.println("Erreur lors du chargement du fichier configuration.properties");
        }
    }

    public Connection obtenirConnexion() throws SQLException {

        if (dbUrl == null || dbUser == null || dbPassword == null) { // verifie si les infos de connexion  ne sont pas nulle et existe
            throw new SQLException("Les infos de connexion a la base de donnees sont pas chargees."); // renvoie erreur
        }
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword); //sinon retourne la connexion
    }


}
