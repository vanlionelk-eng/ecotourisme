# Réservation de circuits d'écotourisme (Thème 20)

Projet Spring Boot – INPTIC Licence 2 Génie Informatique.
Stack : Java 17, Spring Boot 3.3, Spring Data JPA, Spring Security, Thymeleaf, MySQL (ou H2 pour tester).

## Lancer le projet

**Eclipse** : `File > Import > Maven > Existing Maven Projects`, choisir le dossier, puis clic droit sur
`EcotourismeApplication.java` > `Run As > Java Application` (ou `Spring Boot App` avec Spring Tools).

**Ligne de commande** : `mvn spring-boot:run`

Ouvrir ensuite http://localhost:8080

### Base de données
- **MySQL (par défaut)** : démarrer MySQL (XAMPP), la base `ecotourisme` est créée automatiquement.
  Utilisateur `root`, mot de passe vide par défaut. Autre mot de passe : variable d'environnement `DB_PASSWORD`
  (et `DB_USER` si besoin). Aucun mot de passe réel n'est écrit dans le dépôt.
- **Sans MySQL (test rapide)** : `mvn spring-boot:run -Dspring-boot.run.profiles=h2`
  (Eclipse : Run Configurations > Arguments > `--spring.profiles.active=h2`).

Au premier démarrage, des données de démonstration sont insérées (3 circuits, 6 départs, 2 guides, 1 réservation passée).

**Script SQL** : `database/script.sql` crée la base, les tables et les mêmes données de démonstration
(phpMyAdmin > SQL, ou `mysql -u root < database/script.sql`). Attention : il supprime puis recrée la base `ecotourisme`.
Si le script a été exécuté, l'application détecte les comptes existants et n'insère rien de plus.

## Comptes de test (démonstration uniquement)

| Rôle | Utilisateur | Mot de passe |
|---|---|---|
| Administrateur | admin | admin123 |
| Agent de l'agence | agent | agent123 |
| Guide | guide1 / guide2 | guide123 |
| Client / touriste | client1 / client2 | client123 |

`client1` a une réservation sur un départ déjà terminé : il peut tester le dépôt d'un avis (F7).

## Fonctionnalités et règles

| Réf. | Où dans le code |
|---|---|
| F1 Gestion des circuits | `AdminCircuitController`, `CircuitService` |
| F2 Planification / calendrier saisonnier | `DepartController` (filtre par mois, saison affichée), `DepartService` |
| F3 Réservation de groupe + participants | `ReservationController`, `ReservationService.creer` |
| F4 Tarifs résident / non résident | `Tarif`, prix appliqué par participant |
| F5 Acompte (30 %, paiement simulé) | `ReservationService.payerAcompte` |
| F6 Affectation et planning des guides | formulaire de départ, `GuidePlanningController` |
| F7 Avis après le circuit | `AvisController`, `AvisService` |
| R1 participants ≤ capacité du départ | `ReservationService.creer` |
| R2 un guide, pas deux départs simultanés | `DepartService.enregistrer` + `DepartRepository.countChevauchements` |
| R3 avis seulement après la date du circuit | `AvisService.verifierPossible` |
| E1 Présentation publique des circuits | `HomeController`, pages `/` et `/circuits/{id}` |
| E2 Statistiques par parc | `StatsController`, `/admin/stats` |

## Droits d'accès
- Public : accueil, détail des circuits, inscription (compte client).
- Client : ses réservations, acompte, avis.
- Agent : tous les départs et réservations (réserve pour un client).
- Guide : son planning.
- Administrateur : tout, plus circuits, tarifs, guides, statistiques.

## Structure (Annexe A)
`config` · `entity` · `repository` · `service` · `controller` · `dto` · `exception` ·
`resources/templates` (Thymeleaf) · `resources/static` (CSS) · `application.properties`

## Scénarios de test pour le rapport
1. Connexion avec chaque rôle, vérification des menus et des accès interdits.
2. R1 : réserver plus de places que celles restantes, le message d'erreur s'affiche.
3. R2 : affecter le même guide à deux départs aux dates qui se chevauchent, refus.
4. R3 : tenter un avis sur un départ futur (refus), puis avec `client1` sur le départ passé (accepté).
5. F4 : réserver avec un résident et un non résident, vérifier le total et l'acompte (30 %).
6. F5 : payer l'acompte, la réservation passe à « Confirmée ».
7. E2 : consulter les statistiques après quelques réservations.

## Images des parcs
Des illustrations par défaut sont fournies (`src/main/resources/static/images/parcs/*.svg`).
Pour mettre de vraies photos, déposez dans ce dossier `loango.jpg`, `lope.jpg` et `ivindo.jpg`
(formats `.jpeg`, `.png`, `.webp` acceptés) puis relancez l'application : elles remplacent automatiquement les illustrations.
Utilisez des photos libres de droits (Wikimedia Commons, Unsplash) ou vos propres photos, et citez la source dans le rapport.
