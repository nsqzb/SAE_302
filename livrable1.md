# SAE302 - Développer des applications communicantes
# Livrable 1 : Spécifications fonctionnelles

## Etudiants
* Anasse Boutahri
* Damien Cognet

## Liste des spécifications

Nous avons développé une application de messagerie en temps réel. Elle permet une communication entre deux personnes authentifiées au maximum. L’authentification fonctionne grâce au principe de vérification des identifiants et mots de passe à l’aide d’une base de données. Le fonctionnement de cette manière d’authentification est expliqué à la section ## Authentification.
Les utilisateurs peuvent également gérer plusieurs conversations en parallèle à l’aide de l’interface graphique.

## Authentification 
le processus d’authentification d’un utilisateur dans l’application : 
	1.	L’Utilisateur initie une demande d’authentification en envoyant ses identifiants (ID et mot de passe) au Code de l’application.
	2.	Le Code transmet ensuite ces données à la Base de Données pour vérifier leur validité.
	3.	La BDD renvoie une réponse :
	•	Si les identifiants sont valides, le Code retourne un message d’authentification réussie à l’Utilisateur (connexion acceptée).
	•	Si les identifiants sont incorrects, le Code retourne un message d’authentification échouée (connexion refusée).

![](./img/schema.png)

## Création de compte 
![](./img/creacompte1.png)

## Bases de données

Listes des tables créées et leur utilité : 

| Utilisateur | Message | 
|-----------|-----------|
| IDU (Clé primaire) | IDM (Clé primaire) | 
| Nom d'utilisateur | ID de l'émetteur (Clé étrangère vers IDU) | 
| MDP | ID du destinataire (Clé étrangère vers IDU destinataire) |
| |Contenu du message | 
| |Date  | 



## MLD 

Dans ce schéma, nous modélisons la relation entre les entités Utilisateur et Message avec leurs cardinalités :
	•	Un Utilisateur peut envoyer plusieurs messages en tant qu’émetteur. Chaque message  est envoyé par un seul utilisateur.
	•	Un Utilisateur peut recevoir plusieurs messages chaque message étant destiné à un seul utilisateur.

![](./img/MLD.png)



## Associations des Tables

### Utilisateur <-> Message (Émetteur)
- Un utilisateur peut envoyer plusieurs messages.
- Un message est envoyé par un seul utilisateur.

### Utilisateur <-> Message (Destinataire)
- Un utilisateur peut recevoir plusieurs messages.
- Un message est destiné à un seul utilisateur.
