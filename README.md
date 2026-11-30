# Module Architectures microservices

Ce dépôt accompagne les étudiants du module **Architectures microservices**. Il est prévu pour quatre travaux pratiques : trois TP de développement d’applications et un TP de déploiement. L’objectif est de pratiquer la conception et le développement d’applications, puis leur déploiement.

Le **TP1** constitue le point de départ : il porte sur une application e-commerce **monolithique avec Spring Boot**, organisée en couches et utilisant MongoDB.

Le **TP2** fait évoluer cette application vers une **architecture orientée services (SOA)** :

- **Partie 1 :** séparer les modules Client, Product et Order en trois applications Spring Boot indépendantes et tester leurs API avec Postman.
- **Partie 2 :** intégrer ces services avec un ESB utilisant Apache Camel.

## Travaux pratiques

| TP | Contenu | Statut | Documentation |
| --- | --- | --- | --- |
| TP1 | Application e-commerce monolithique avec Spring Boot et MongoDB | Disponible — module Product implémenté ; suite à réaliser | [README du TP1](TP1-Architecture-Monolithique/README.md) |
| TP2 | Architecture SOA : services Client, Product et Order, puis intégration avec Apache Camel | Partie 1 disponible — intégration ESB à réaliser en partie 2 | [README du TP2](TP2-Architecture-SOA/README.md) |
| TP3 | Développement d’application | À venir | À venir |
| TP4 | Déploiement | À venir | À venir |

## Organisation du dépôt

| Dossier | Contenu |
| --- | --- |
| `TP1-Architecture-Monolithique/` | Application monolithique dans le sous-dossier `ecommerce/` et documentation du TP1 |
| `TP2-Architecture-SOA/` | Projets indépendants `client-service/`, `product-service/`, `order-service/` et documentation du TP2 |

Dans la partie 1 du TP2, les services sont appelés directement sur les ports **8081** (Client), **8082** (Product) et **8083** (Order). Chaque projet possède son propre fichier `pom.xml` et se lance séparément.

## Où trouver les consignes ?

Commencez par le **README du TP concerné** pour consulter son objectif, sa configuration, ses commandes de lancement et les tests à effectuer.

Les consignes pédagogiques détaillées figurent dans les supports transmis par l’enseignant :

- **TP1 :** énoncés des parties 1, 2 et 3 et chapitre sur l’architecture monolithique avec Spring.
- **TP2 :** énoncés correspondants et chapitre 2 sur l’architecture SOA et Apache Camel.

Ces supports sont transmis séparément. Pour les TP à venir, les consignes et la documentation seront ajoutées lorsque leur contenu sera disponible.
