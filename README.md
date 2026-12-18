# ProxiBanqueSi

Socle Spring Boot basé sur le [diagramme de classes](docs/ProxiBanqueSI_diagramme_classes.drawio).

## Structure

- `entity` : entités JPA du diagramme et règles métier (débit, crédit, découvert, limites).
- `repository` : interfaces Spring Data JPA.
- `service` : `BanqueService` (consultation d'un compte et virement transactionnel).
- `controller` : `BanqueController` (endpoints REST), objets de requête et de réponse.

## Cas métier : virement de compte à compte

Au premier démarrage, deux comptes de démonstration sont créés : `C001` (courant, 2 000 €, découvert autorisé de 1 000 €) et `C002` (épargne, 5 000 €, sans découvert).

```http
POST http://localhost:8080/api/virements
Content-Type: application/json

{"numeroSource": "C001", "numeroDestination": "C002", "montant": 500.00}
```

Réponse : `Virement effectué`

Pour vérifier un solde : `GET http://localhost:8080/api/comptes/C001`.

En cas de refus (solde insuffisant, montant invalide, compte introuvable), l'API renvoie une erreur 500 et aucun solde n'est modifié.

## H2

Hibernate génère le schéma à partir des entités (`ddl-auto=update`). La base est stockée dans `data/`, dossier ignoré par Git. Pour repartir des données de démonstration, arrêter l'application et supprimer ce dossier.

## Lancer le projet

Avec un JDK 17 ou plus récent :

- Windows : `mvnw.cmd spring-boot:run`, tests avec `mvnw.cmd test`
- Linux / macOS : `sh mvnw spring-boot:run`, tests avec `sh mvnw test`
