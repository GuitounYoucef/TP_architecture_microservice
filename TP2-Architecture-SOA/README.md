# TP2 — Architecture orientée services (SOA)

## Partie 1 — Services indépendants

Transformer les modules **Client**, **Product** et **Order** du TP1 en trois applications Spring Boot indépendantes. Chaque projet possède son propre `pom.xml`, sa configuration et les couches **Controller → Service → Repository → MongoDB**.

Les services sont appelés directement avec Postman. **L’intégration avec Apache Camel sera réalisée dans la partie 2.** Consulter l’énoncé du TP2 pour les consignes détaillées.

## Organisation et API

| Projet | Port | Chemin de base | Collection |
| --- | --- | --- | --- |
| `client-service` | `8081` | `/api/v1/clients` | `clients` |
| `product-service` | `8082` | `/api/v1/products` | `products` |
| `order-service` | `8083` | `/api/v1/orders` | `orders` |

Les trois projets se trouvent dans `TP2-Architecture-SOA/` et se lancent séparément.

**Opérations attendues :**

- Clients et produits : POST et GET sur le chemin de base ; GET, PUT et DELETE sur `/{id}`.
- Commandes : POST et GET sur le chemin de base ; GET sur `/{id}`.

## Prérequis et configuration

- JDK 21, Maven ou Maven Wrapper, MongoDB et Postman.
- MongoDB démarré sur `localhost:27017`, base **`ecommerce_soa`**.
- Nom de l’application, port et connexion MongoDB définis dans le fichier `src/main/resources/application.properties` de chaque projet.

Exemple pour Client avec Spring Boot 4 :

```properties
spring.application.name=client-service
server.port=8081
spring.mongodb.uri=mongodb://localhost:27017/ecommerce_soa
```

Adapter le nom et le port pour Product et Order. Avec Spring Boot 3, utiliser `spring.data.mongodb.uri` pour la connexion MongoDB.

## Lancement

Démarrer MongoDB, puis ouvrir un terminal dans le dossier de chaque service et exécuter :

```sh
mvn spring-boot:run
```

Avec Maven Wrapper, utiliser `./mvnw.cmd spring-boot:run` sous Windows PowerShell ou `sh ./mvnw spring-boot:run` sous Linux/macOS.

## Tests avec Postman

Utiliser `http://localhost:8081`, `http://localhost:8082` ou `http://localhost:8083`, suivi du chemin de l’API concernée. Pour POST et PUT, choisir **Body → raw → JSON**.

1. Ajouter un client et deux produits, puis conserver leurs identifiants.
2. Tester les consultations, modifications et suppressions des clients et produits.
3. Créer une commande avec `clientId`, `productIds` et **`totalAmount` fourni dans le JSON**, puis la consulter.
4. Vérifier les réponses attendues : `201` pour les créations, `200` pour les consultations et `404` pour un identifiant absent.
5. Contrôler les documents dans MongoDB Compass.
6. Arrêter Product et vérifier que les consultations des clients et des commandes restent accessibles.

À cette étape, `OrderService` enregistre le montant reçu. La vérification de l’existence du client et des produits ainsi que le calcul automatique du total sont reportés à la partie 2. Retirer les injections locales de `ClientService` et de `ProductService` dans `OrderService`.

## Travail à remettre

- Les trois projets Spring Boot indépendants.
- Une collection Postman organisée en dossiers **Clients**, **Products** et **Orders**.
- Ce README et un tableau des résultats des tests.
