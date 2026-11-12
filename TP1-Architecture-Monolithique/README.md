# TP1 — Application e-commerce monolithique avec Spring Boot

## Objectifs

Développer une API REST e-commerce monolithique, comprendre la séparation des responsabilités en couches et persister des documents dans MongoDB. Le code disponible implémente la gestion des produits (`Product`). Les modules `Client` et `Order` constituent le travail prévu dans la partie 3 du TP1 ; ils ne sont pas encore implémentés dans ce projet.

Les consignes détaillées sont à consulter dans les PDF fournis par l’enseignant : « TP1 - Partie 1 - Architectures Microservices », « TP_01_Partie_02 », « TP1 – Partie 3 architecture_micro_service » et « Chapitre 1 Architecture Monolithique en Spring ». Ces supports ne sont pas inclus dans le dépôt.

## Organisation du projet

Le projet Maven est imbriqué dans **`ecommerce/`** : son fichier de construction est [`ecommerce/pom.xml`](ecommerce/pom.xml). Exécutez les commandes Maven depuis ce sous-dossier.

```text
TP1-Architecture-Monolithique/
└── ecommerce/
    ├── pom.xml
    ├── mvnw et mvnw.cmd
    ├── .mvn/wrapper/maven-wrapper.properties
    └── src/main/
        ├── java/com/example/ecommerce/
        │   ├── EcommerceApplication.java
        │   ├── controller/ProductController.java
        │   ├── service/ProductService.java
        │   ├── repository/ProductRepository.java
        │   └── models/Product.java
        └── resources/application.properties
```

L’architecture confirmée par le code est **Controller → Service → Repository → MongoDB** :

- `ProductController` expose les routes HTTP et appelle le service ; la mise à jour des champs est actuellement réalisée dans le contrôleur.
- `ProductService` fournit les opérations sur les produits et délègue la persistance au repository.
- `ProductRepository` étend `MongoRepository<Product, String>`.
- `Product` est un document de la collection MongoDB `products`, avec les champs `id`, `name`, `price`, `description` et `category`.

Ces couches appartiennent à une seule application Spring Boot, démarrée par `EcommerceApplication`.

## Fonctionnalités disponibles

| Méthode | Route | Fonction |
| --- | --- | --- |
| POST | `/api/products/add` | Ajouter un produit |
| GET | `/api/products/all` | Lister les produits |
| GET | `/api/products/{id}` | Rechercher un produit par identifiant |
| PUT | `/api/products/update/{id}` | Modifier le nom, le prix, la description et la catégorie |
| DELETE | `/api/products/delete/{id}` | Supprimer un produit |

Pour la lecture ou la mise à jour d’un identifiant absent, le code renvoie `null` ; il ne définit pas de réponse HTTP 404 explicite.

## Partie 3 — Comprendre et développer les modules Client et Order

Les explications ci-dessous proposent une organisation pour compléter l’application. Les classes, méthodes et règles proposées restent à implémenter et à confronter aux consignes détaillées de la partie 3. À ce stade, aucune route Client ou Order n’est présente dans le code.

Dans ce TP monolithique, `ClientService` et `OrderService` sont des classes de la couche métier, annotées `@Service`, au sein de la même application que `ProductService`. Elles partagent le démarrage et la configuration de l’application. Leurs échanges se font par appels de méthodes Java ; ils ne nécessitent pas d’appels HTTP entre services.

### Client : gérer les clients

Le module `Client` représente les personnes qui passent des commandes. Une organisation cohérente avec le module Product serait :

| Classe à créer | Responsabilité |
| --- | --- |
| `models/Client.java` | Décrire un client et son identifiant MongoDB ; les champs métier sont à définir selon l’énoncé. |
| `repository/ClientRepository.java` | Fournir l’accès aux clients avec `MongoRepository<Client, String>`. |
| `service/ClientService.java` | Gérer les opérations métier sur les clients et utiliser le repository. |
| `controller/ClientController.java` | Recevoir les requêtes HTTP, appeler le service et construire les réponses. |

`ClientService` peut proposer les opérations `addClient`, `getAllClients`, `getClientById`, `updateClient` et `deleteClient`. Le service centralise les vérifications avant l’enregistrement : par exemple, vérifier les champs obligatoires et l’existence du client à modifier. Une règle d’unicité d’adresse e-mail ne doit être ajoutée que si elle fait partie des exigences retenues.

Exemple de parcours : une requête de création arrive dans `ClientController`, le contrôleur transmet les données à `ClientService`, puis le service les vérifie et appelle `ClientRepository.save(...)`. Le client enregistré est retourné au contrôleur.

### Order : gérer les commandes

Le module `Order` représente les commandes passées par les clients. Une commande relie un client à des produits achetés. Pour la conception, on peut prévoir un identifiant de client et des lignes de commande contenant chacune un identifiant de produit et une quantité. Le modèle exact reste à adapter à l’énoncé.

| Classe à créer | Responsabilité |
| --- | --- |
| `models/Order.java` | Décrire une commande, son client et ses lignes de produits. |
| `repository/OrderRepository.java` | Fournir l’accès aux commandes avec `MongoRepository<Order, String>`. |
| `service/OrderService.java` | Vérifier et préparer la commande avant sa sauvegarde. |
| `controller/OrderController.java` | Exposer les opérations HTTP définies pour les commandes. |

`OrderService` peut recevoir `OrderRepository`, `ClientService` et `ProductService` par injection dans son constructeur. Le repository sauvegarde les commandes ; les deux autres services permettent de retrouver les informations du client et des produits.

Pour une création de commande, le traitement proposé est le suivant :

1. Vérifier que le client existe avec `ClientService`.
2. Vérifier que la commande contient au moins une ligne et que chaque quantité est strictement positive.
3. Retrouver chaque produit avec `ProductService` et refuser la commande si un produit est absent.
4. Si le modèle prévoit un total, le calculer côté serveur à partir des prix des produits et des quantités : `total = somme(prixUnitaire × quantité)`.
5. Enregistrer la commande avec `OrderRepository.save(...)`, puis retourner le résultat.

Pour conserver l’historique des achats malgré une modification ultérieure du prix d’un produit, une solution de conception consiste à enregistrer le prix unitaire appliqué dans chaque ligne de commande. Cette règle est une proposition pédagogique à valider avec l’énoncé.

### Relations entre les services et vérifications

Le parcours principal devient `OrderController → OrderService → OrderRepository → MongoDB`. Pendant la préparation d’une commande, `OrderService` appelle aussi `ClientService` et `ProductService`, qui consultent leurs repositories respectifs. Les règles métier restent ainsi dans les services et la persistance dans les repositories.

La suppression d’un client ou d’un produit déjà référencé par une commande demande une règle explicite : faut-il la refuser ou conserver les informations historiques dans la commande ? MongoDB et les repositories ne définissent pas automatiquement cette règle métier pour l’application.

Une fois ces modules développés, vérifiez notamment la création puis la consultation d’un client, la création d’une commande valide, ainsi que le refus d’une commande avec un client absent, un produit absent ou une quantité invalide. Définissez les routes dans les nouveaux contrôleurs avant de préparer leurs requêtes Postman : les routes Product documentées plus haut sont actuellement les seules disponibles.

## Prérequis et configuration

- **JDK 21**, conformément à `java.version` dans le POM ; configurez `JAVA_HOME` vers le JDK et rendez Java accessible dans le `PATH`.
- **MongoDB** en cours d’exécution sur `localhost:27017`. La configuration ne fixe pas de version de MongoDB.
- **Maven Wrapper** fourni : version du wrapper **3.3.4**, distribution Maven configurée **3.10.0**. Une installation séparée de Maven n’est pas nécessaire. Prévoyez un accès réseau pour le téléchargement initial de Maven et des dépendances.
- Sous Windows, utilisez PowerShell et `mvnw.cmd` ; sous Linux/macOS, un shell compatible avec `sh` et le script `mvnw`.
- **Postman** pour tester l’API.

Le POM déclare **Spring Boot 4.1.2**, Spring Web MVC, Spring Data MongoDB et le plugin Maven Spring Boot.

La configuration active de [`application.properties`](ecommerce/src/main/resources/application.properties) est :

```properties
spring.application.name=ecommerce
server.port=8080
spring.mongodb.uri=mongodb://localhost:27017/ecommerce_db
```

L’API est donc configurée sur `http://localhost:8080`, avec la base MongoDB `ecommerce_db`. La ligne `spring.data.mongodb.uri` présente en commentaire n’est pas active.

## Lancer l’application

Démarrez d’abord MongoDB, puis, depuis la racine du dépôt, utilisez l’une des séquences suivantes.

Sous Windows / PowerShell :

```powershell
cd TP1-Architecture-Monolithique/ecommerce
.\mvnw.cmd spring-boot:run
```

Sous Linux/macOS :

```sh
cd TP1-Architecture-Monolithique/ecommerce
sh ./mvnw spring-boot:run
```

Pour construire le JAR puis le lancer, depuis `ecommerce/` :

```powershell
.\mvnw.cmd clean package
java -jar target/ecommerce-0.0.1-SNAPSHOT.jar
```

Sous Linux/macOS, remplacez la première commande par `sh ./mvnw clean package`.

Ces commandes sont établies à partir du POM, des scripts Wrapper et de la configuration. Leur exécution, le téléchargement des versions déclarées et la connexion à MongoDB n’ont pas été vérifiés lors de la rédaction.

## Exemple de test avec Postman

Après le démarrage de l’application et de MongoDB :

1. Créez une requête **POST** vers `http://localhost:8080/api/products/add`.
2. Dans **Body → raw → JSON**, saisissez le contenu ci-dessous et utilisez l’en-tête `Content-Type: application/json`.
3. Envoyez la requête. Le contrôleur doit retourner le produit enregistré, avec son identifiant `id`.

```json
{
  "name": "Clavier",
  "price": 3500.0,
  "description": "Clavier USB",
  "category": "Informatique"
}
```

Envoyez ensuite **GET** `http://localhost:8080/api/products/all` pour retrouver le produit dans la liste. Vous pouvez aussi utiliser l’identifiant retourné dans **GET** `http://localhost:8080/api/products/{id}`, en remplaçant `{id}` par sa valeur réelle. Ce scénario est proposé à partir des routes du contrôleur ; il n’a pas été exécuté lors de la rédaction.
