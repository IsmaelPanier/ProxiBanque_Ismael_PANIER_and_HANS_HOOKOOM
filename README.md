# ProxiBanqueSi

Socle Spring Boot basé sur le [diagramme de classes](docs/ProxiBanqueSI_diagramme_classes.drawio).

## Structure

- `entity` : classes, attributs, héritages et associations du diagramme.
- `repository` : interfaces vides pour la future couche d'accès aux données.
- `service` : classe d'accueil de la future logique métier.
- `controller` : contrôleur REST préparé sous `/api`, sans endpoint.

Les méthodes présentes dans le diagramme (`ajouterClient`, `crediter`, `debiter`, `desactiver`) sont seulement des signatures. Elles lèvent `UnsupportedOperationException` tant qu'elles ne sont pas développées.

## H2

La connexion H2 locale est configurée dans `src/main/resources/application.properties`. La base est stockée dans `data/`, dossier ignoré par Git. Aucun schéma de tables ni accès aux données n'est encore créé.

Sous Windows, avec un JDK installé : `mvnw.cmd spring-boot:run`.
Pour vérifier le démarrage et la connexion H2 : `mvnw.cmd test`.
