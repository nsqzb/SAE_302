# SAE302 - Echo 



## README

### A propos de ce projet

Ce projet est une application client-serveur de messagerie en temps réel, 
conçue pour permettre à plusieurs utilisateurs de communiquer via une interface graphique simple
Elle prend en charge des fonctionnalités comme l'authentification, les messages éphémères et la gestion des historiques.

## Fonctionnalités
un site web crée par nos soins avec l'ensemble des fonctionalités est disponible ici: [SAE302](https://absorbed-beef-5e2.notion.site/186554ca1cbe80dcb5bac71573297cc5?v=186554ca1cbe80bd9f5c000cff2afcdf)
![](./img/site.png)

Ce projet a été réalisé par :
* BOUTAHRI ANASSE
* COGNET Damien 


## Prérequis
- **Java** : Version 8 ou supérieure.
- **VPN ou connexion au réseau local de l'université** : Pour accéder à la base de données où sont stockés les utilisateurs et les messages.
- **Bibliothèques externes** : Assurez-vous d'ajouter le driver *mariadb-java-client-3.0.8.jar* dans le build-path 

### Comment lancer l'application ?

* Lancer le serveur permettant les communications dans l'interface graphique 
* lancer l'application et se connecter 

### Fonctionalité  caractéristiques
- **Création et gestion des comptes utilisateurs** : Les utilisateurs peuvent créer un compte et se connecter en toute simplicité grâce à une base de données.
- **Messagerie en temps réel** : Échange de messages instantanés entre utilisateurs connectés.
- **Historique des messages** : Les messages sont enregistrés dans la base de données pour permettre un accès aux conversations passées.
- **Mode éphémère** : Option d'envoyer des messages temporaires qui ne sont pas enregistrés dans la base de données.
- **Serveur multi-threads** : Le serveur peut gérer plusieurs utilisateurs connectés simultanément.



### Comment utiliser l'application ?
    
Assurez-vous que le serveur est actif en executant la classe `ServerAppli` avant de lancer l'application client.
1. **Créer un compte utilisateur** :
    - Lancez l'application client en exécutant la classe `Application`.
    - Cliquez sur **Créer un compte** pour accéder à l'interface de création d'utilisateur.
    - Remplissez les champs requis et validez.

2. **Se connecter** :
    - Utilisez vos identifiants pour vous connecter.
    - Une fois connecté, vous pouvez voir les utilisateurs en ligne et démarrer une conversation.
3. **Mode de conversation** 
   - Choissiez votre mode de conversation. Deux possibilités s'offre à vous : 
     - Conversation 
     - Mode ephémère 

4. **Consulter l'historique des messages** :
    - L'historique des conversations est disponible (sauf en mode éphémère).

5. **Fermer l'application** :
    - Fermez simplement la fenêtre 
                                   
### Troubleshooting 
1. **Connexion au serveur** :
   - **Problème** : Certains clients ne parviennent pas à se connecter au serveur.
   - **Cause possible** : Mauvaise configuration du fichier `configuration.properties` ou port déjà utilisé.
   - **Solution temporaire** : Vérifiez que le serveur est bien lancé et que le port configuré est libre.
   
2. **Interface utilisateur** :
   - **Problème** : Les boutons ou champs ne répondent pas dans certaines fenêtres.                 
   - **Cause possible** : Problème de  thread bloqué.
   - **Solution temporaire** : Relancez l'application.
 

Si vous rencontrez d'autres problèmes, merci de les signaler pour les corriger dans les versions futures.

# Version Livrable 2 

Cette version est encore expérimentale et ne constitue pas une version finale, des améliorations sont prévues  
### Bugs connus
- **Mode éphémère** : Cette fonctionnalité ne fonctionne pas correctement. Les messages éphémères ne sont pas gérés comme prévu et peuvent faire apparaître l'historique.
- **Messages non affichés** : Bien que les messages soient bien reçus par le serveur dans le mode ephémères ils ne sont pas affichés dans l'interface 
- **Fermeture imprévue de l'application** : Lorsqu'un utilisateur ferme une fenêtre, il arrive que toute l'application se ferme de manière inattendue. Cela pourrait être lié à une mauvaise gestion des événements de fermeture de fenêtre (`WindowEvent`).
- **Logo non affiché correctement** : Le logo de l'application ne s'affiche pas comme prévu dans certaines fenêtres ou ne s'affiche pas du tout. Cela pourrait être dû à un problème de chemin ou de chargement de ressource.


# Version Livrable 3 

Cette version est une version finale de notre projet 


### Bugs connus
- **Mode Conversation** : Cette fonctionalité peut présenter un bug ou on reçoit les messages de tout le monde sur la conversation d'arrivée
-  - **Solution** : Cliquez sur le volet latéral des conversation pour re-charger la conversation 
- **Statut** : Les status fonctionne correctement sur Mac. Pour une compatibilité entre les plateformes ils ont été retirer pour faire place à des status textuel au lieu des couleurs. 
- **Logo non affiché correctement** : Le logo de l'application ne s'affiche pas comme prévu sur MacOs sur windows il fonctionne correctement 
- **Problème de thème** : Le thème peut changer si on crée un compte avant de se connecter. les interfaces qui vont changer seront les interfaces de connexion et les pop-up. la différence reste minime 


