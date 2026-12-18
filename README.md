# ProxiBanqueSi

Socle Spring Boot basé sur le [diagramme de classes](docs/ProxiBanqueSI_diagramme_classes.drawio).

## Structure

- `entity` : entités JPA du diagramme et règles métier (débit, crédit, découvert, limites).
- `repository` : interfaces Spring Data JPA.
- `service` : `BanqueService` (consultation d'un compte et virement transactionnel).
- `controller` : `BanqueController` (endpoints REST), objets de requête et de réponse.

## Cas métier : virement de compte à compte

Au premier démarrage, deux comptes de démonstration sont créés pour le premier
client : `C001` (courant, 2 000 €, découvert autorisé de 1 000 €) et `C002`
(épargne, 5 000 €, sans découvert). Un second client sans compte permet de
tester la création d'un compte.

```http
POST http://localhost:8080/api/virements
Content-Type: application/json

{"numeroSource": "C001", "numeroDestination": "C002", "montant": 500.00}
```

Réponse : `Virement effectué`

Pour vérifier un solde : `GET http://localhost:8080/api/comptes/C001`.

## Gestion des comptes

L'API expose le CRUD des comptes et le virement entre comptes :

| Opération | Route |
| --- | --- |
| Lister les comptes | `GET /api/comptes` |
| Consulter un compte | `GET /api/comptes/{numero}` |
| Créer un compte | `POST /api/comptes` |
| Modifier un compte | `PUT /api/comptes/{numero}` |
| Supprimer un compte | `DELETE /api/comptes/{numero}` |
| Virer entre deux comptes | `POST /api/virements` |

Une création renvoie `201` avec l'en-tête `Location`, une suppression réussie
`204`, une ressource absente `404` et un conflit métier `409`. Les valeurs
manquantes ou invalides renvoient `400`.

Exemple de création d'un compte courant pour le second client de démonstration
(`clientId` vaut 2 sur une base neuve) :

```http
POST /api/comptes
Content-Type: application/json

{"numero":"C003","type":"COURANT","clientId":2,"solde":100.00,"dateOuverture":"2026-12-18"}
```

Pour modifier un compte, `PUT /api/comptes/{numero}` accepte `solde` et
`dateOuverture`. Le type, le numéro et le titulaire ne changent pas après
création. Un client ne peut avoir qu'un compte courant et un compte épargne.

En cas de refus, l'API renvoie `409` pour un solde insuffisant, `400` pour un
montant invalide ou `404` pour un compte introuvable. Aucun solde n'est modifié.

## H2

Hibernate génère le schéma à partir des entités (`ddl-auto=update`). La base est stockée dans `data/`, dossier ignoré par Git. Pour repartir des données de démonstration, arrêter l'application et supprimer ce dossier.

## Lancer le projet

Avec un JDK 17 ou plus récent :

- Windows : `mvnw.cmd spring-boot:run`, tests avec `mvnw.cmd test`
- Linux / macOS : `sh mvnw spring-boot:run`, tests avec `sh mvnw test`
