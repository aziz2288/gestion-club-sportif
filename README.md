# 🏋️ Club Sportif — Application de gestion

Une application de bureau construite en Java pour gérer un club sportif de bout en bout : des membres aux séances, en passant par les inscriptions et les notifications.

---

## Pourquoi ce projet ?

Gérer un club sportif à la main, c'est chronophage. Qui est inscrit à quoi ? Reste-t-il des places dans la séance de yoga de mardi ? L'inscription de Paul expire dans trois jours et personne ne l'a prévenu.

Cette application centralise tout ça dans une interface simple, sans connexion internet, sans serveur, sans configuration compliquée — elle tourne sur n'importe quel ordinateur avec Java installé.

---

## Ce qu'elle fait concrètement

### Côté membre
- S'inscrire à une activité pour une durée choisie (1 à 12 mois)
- Voir les séances disponibles et leur nombre de places restantes
- S'inscrire à une séance spécifique (pas forcément toutes)
- Renouveler son inscription avant qu'elle n'expire
- Générer sa carte de membre au format PDF (avec photo)
- Recevoir des notifications : inscription acceptée, rappel 24h avant une séance, expiration proche, etc.

### Côté administrateur
- Gérer les membres, les activités et les séances
- Valider ou refuser les demandes d'inscription
- Voir les places restantes en temps réel pour chaque séance
- Être notifié quand une séance est complète, une inscription expire, ou qu'un renouvellement est en attente
- Accéder à des statistiques : activités les plus populaires, membres les plus actifs

---

## Architecture

L'application suit un pattern **MVC strict** :

```
model/         → entités métier (Membre, Seance, Inscription, Participation, Notification...)
DAO/           → accès base de données (un DAO par entité)
controller/    → logique métier et règles (un contrôleur par domaine)
view/          → interface Swing (une vue par écran)
util/          → outils transversaux (connexion BDD, session, scheduler...)
application/   → point d'entrée Main.java
```

La base de données est un fichier SQLite local (`club_sportif.db`), ce qui signifie qu'aucune installation de serveur n'est nécessaire.

---

## Ce qui rend ce projet un peu particulier

**La logique des places restantes** est calculée séance par séance depuis la table `participations`, et non depuis les inscriptions à l'activité. Un membre peut être inscrit à une activité mais ne participer qu'à certaines séances — c'est exactement comme ça que ça fonctionne dans un vrai club.

**Les inscriptions ont une durée de vie.** Par défaut 1 mois, jusqu'à 12 mois maximum. Une inscription expirée bloque l'accès aux séances. Le système notifie le membre 7 jours avant l'expiration, et notifie l'admin quand elle est effectivement expirée.

**Un scheduler tourne en arrière-plan** toutes les 5 minutes pour vérifier les rappels de séances (24h avant), les expirations proches, et les séances complètes. Il s'arrête proprement quand l'application est fermée.

**La carte membre** est générée en PDF au format A6 paysage via iText 5. Elle contient la photo importée par le membre, son nom, son email, et la date de validité de son inscription.

---

## Stack technique

| Composant | Choix |
|-----------|-------|
| Langage | Java 8+ |
| Interface | Java Swing |
| Base de données | SQLite (fichier local) |
| Pilote JDBC | sqlite-jdbc-3.36.0.3 |
| Génération PDF | iText 5.5.13 |
| Concurrence | ScheduledExecutorService (thread daemon) |
| Sécurité MDP | SHA-256 + sel aléatoire |

---

## Lancer l'application

1. Cloner ou télécharger le projet
2. Ajouter les deux JARs dans le build path :
   - `sqlite-jdbc-3.36.0.3.jar`
   - `itextpdf-5.5.13.3.jar`
3. Exécuter `application/Main.java`
4. La base de données `club_sportif.db` est créée automatiquement au premier lancement

> Au premier lancement, un compte administrateur par défaut est créé. Il vous sera demandé de changer le mot de passe à la première connexion.

---

## Structure de la base de données

Six tables, toutes créées automatiquement :

```
membres         → comptes et profils
activites       → disciplines proposées par le club
seances         → créneaux horaires par activité et par salle
inscriptions    → adhésions d'un membre à une activité (avec durée)
participations  → présence d'un membre à une séance spécifique
notifications   → messages système pour membres et admins
```

---

## Ce qui n'est pas encore là

- Export des données (CSV, Excel)
- Application mobile
- Mode multi-utilisateurs simultanés (la base SQLite n'est pas conçue pour ça)
- Paiement en ligne des inscriptions

---

*Projet réalisé en Java dans le cadre d'un apprentissage du développement logiciel orienté objet.*