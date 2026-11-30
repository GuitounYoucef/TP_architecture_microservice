# TP2 — Architecture orientée services (SOA)

## Partie 1 — Services Spring Boot indépendants

Cette partie consiste à transformer les modules **Client**, **Product** et **Order** de l’application monolithique du TP1 en trois applications Spring Boot indépendantes.

Chaque application possède son propre `pom.xml`, sa classe principale, sa configuration et ses couches **Controller → Service → Repository → MongoDB**.

Les API sont testées directement avec Postman sur les ports de chaque service. **L’intégration avec un ESB Apache Camel sera réalisée dans la partie 2 du TP2.**

Les consignes détaillées figurent dans l’énoncé « TP2 — Partie 1 » fourni par l’enseignant.

## Objectifs

- Séparer les modules du monolithe en applications exécutables indépendamment.
- Conserver une architecture en couches dans chaque application.
- Configurer les ports et la connexion à MongoDB.
- Exposer les API REST de gestion des clients, des produits et des commandes.
- Tester les opérations et vérifier les documents enregistrés dans MongoDB.

## Organisation du dossier

Ce fichier est à placer dans `TP2-Architecture-SOA/README.md`.

| Dossier | Application | Port | Collection MongoDB |
| --- | --- | --- | --- |
| [`client-service/`](client-service/) | Gestion des clients | `8081` | `clients` |
| [`product-service/`](product-service/) | Gestion des produits | `8082` | `products` |
| [`order-service/`](order-service/) | Gestion des commandes | `8083` | `orders` |

Les trois projets sont séparés : ils ne constituent pas un projet Maven multi-module. Les commandes Maven s’exécutent depuis le dossier du service concerné.

Dans chaque projet :

| Élément | Responsabilité |
| --- | --- |
| Classe principale | Démarrer l’application Spring Boot |
| `controller/` | Recevoir les requêtes HTTP et construire les réponses |
| `service/` | Réaliser les traitements de l’application |
| `repository/` | Accéder aux documents avec Spring Data MongoDB |
| `models/` | Définir les documents `Client`, `Product` ou `Order` |
| `src/main/resources/application.properties` | Configurer le nom, le port et la connexion MongoDB |
| `pom.xml` | Définir les dépendances et la construction du service |

## Fonctionnement avant l’intégration

Postman appelle directement le service correspondant à l’opération demandée :

| Service | Adresse de base |
| --- | --- |
| Client | `http://localhost:8081` |
| Product | `http://localhost:8082` |
| Order | `http://localhost:8083` |

Les appels de méthodes entre les modules du monolithe ne peuvent plus être conservés entre applications. Dans cette partie, retirer de `OrderService` l’injection de `ClientService` et de `ProductService`.

Le service Order enregistre et permet de consulter les commandes reçues. Pour ses tests, **fournir `totalAmount` dans le JSON**. La vérification de l’existence du client et des produits ainsi que le calcul automatique du total seront complétés dans la partie 2.

Une commande utilise le modèle suivant :

| Champ | Type | Rôle |
| --- | --- | --- |
| `id` | `String` | Identifiant de la commande |
| `clientId` | `String` | Identifiant du client |
| `productIds` | `List<String>` | Identifiants des produits |
| `totalAmount` | `double` | Montant fourni pour les tests de cette partie |

## Prérequis

- **JDK 21** avec `JAVA_HOME` et le `PATH` configurés.
- **MongoDB Community Server** démarré sur `localhost:27017`.
- **Maven**, ou le **Maven Wrapper** généré dans chaque projet.
- **Postman** pour tester les API.
- **MongoDB Compass** pour consulter les documents enregistrés.
- Un environnement de développement Java, par exemple Visual Studio Code avec les extensions Java et Spring Boot.

Reprendre les dépendances Spring Web et Spring Data MongoDB de l’énoncé. Les versions utilisées sont celles déclarées dans le `pom.xml` de chaque service.

## Configuration

Pour ce TP, les trois applications utilisent la base **`ecommerce_soa`**. Chaque service accède à sa propre collection, par l’intermédiaire de son repository.

Configurer `src/main/resources/application.properties` dans chaque projet.

### Client — port 8081

```properties
spring.application.name=client-service
server.port=8081
spring.mongodb.uri=mongodb://localhost:27017/ecommerce_soa
```

### Product — port 8082

```properties
spring.application.name=product-service
server.port=8082
spring.mongodb.uri=mongodb://localhost:27017/ecommerce_soa
```

### Order — port 8083

```properties
spring.application.name=order-service
server.port=8083
spring.mongodb.uri=mongodb://localhost:27017/ecommerce_soa
```

Ces exemples utilisent la propriété MongoDB de **Spring Boot 4**. Si vos projets utilisent **Spring Boot 3**, remplacer uniquement cette propriété par :

```properties
spring.data.mongodb.uri=mongodb://localhost:27017/ecommerce_soa
```

Utiliser la clé correspondant à la version du projet. Références officielles : [propriétés Spring Boot 4](https://docs.spring.io/spring-boot/4.0/appendix/application-properties/index.html) et [propriétés Spring Boot 3.5](https://docs.spring.io/spring-boot/3.5/appendix/application-properties/index.html).

## Démarrer les services

1. Démarrer MongoDB.
2. Ouvrir trois terminaux depuis la racine du dépôt `TP_architecture_microservice`.
3. Lancer un service dans chaque terminal.
4. Vérifier les ports dans les journaux de démarrage.

### Windows — PowerShell

Terminal 1 :

```powershell
cd TP2-Architecture-SOA/client-service
.\mvnw.cmd spring-boot:run
```

Terminal 2 :

```powershell
cd TP2-Architecture-SOA/product-service
.\mvnw.cmd spring-boot:run
```

Terminal 3 :

```powershell
cd TP2-Architecture-SOA/order-service
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

Dans trois terminaux distincts ouverts à la racine du dépôt :

```sh
# Terminal 1
cd TP2-Architecture-SOA/client-service
sh ./mvnw spring-boot:run
```

```sh
# Terminal 2
cd TP2-Architecture-SOA/product-service
sh ./mvnw spring-boot:run
```

```sh
# Terminal 3
cd TP2-Architecture-SOA/order-service
sh ./mvnw spring-boot:run
```

Si Maven est installé séparément, la commande `mvn spring-boot:run` peut être utilisée depuis le dossier de chaque service.

Pour compiler un service, exécuter `mvn clean package`, ou la commande équivalente avec son Wrapper, depuis le dossier contenant son `pom.xml`.

## API REST de la partie 1

Les tableaux suivants reprennent le contrat demandé dans l’énoncé. Les mappings de vos contrôleurs doivent correspondre à ces chemins. Remplacer `{id}` par un identifiant réel lors des tests.

### Client — `http://localhost:8081`

| Méthode | Chemin | Opération |
| --- | --- | --- |
| POST | `/api/v1/clients` | Ajouter un client |
| GET | `/api/v1/clients` | Lister les clients |
| GET | `/api/v1/clients/{id}` | Rechercher un client |
| PUT | `/api/v1/clients/{id}` | Modifier un client |
| DELETE | `/api/v1/clients/{id}` | Supprimer un client |

### Product — `http://localhost:8082`

| Méthode | Chemin | Opération |
| --- | --- | --- |
| POST | `/api/v1/products` | Ajouter un produit |
| GET | `/api/v1/products` | Lister les produits |
| GET | `/api/v1/products/{id}` | Rechercher un produit |
| PUT | `/api/v1/products/{id}` | Modifier un produit |
| DELETE | `/api/v1/products/{id}` | Supprimer un produit |

### Order — `http://localhost:8083`

| Méthode | Chemin | Opération |
| --- | --- | --- |
| POST | `/api/v1/orders` | Créer une commande |
| GET | `/api/v1/orders` | Lister les commandes |
| GET | `/api/v1/orders/{id}` | Rechercher une commande |

Les chemins du TP1 comportant `/add`, `/all`, `/update` ou `/delete` doivent être adaptés au contrat ci-dessus lors de la migration.

## Scénario de test avec Postman

Pour les requêtes POST et PUT, sélectionner **Body → raw → JSON** et utiliser l’en-tête `Content-Type: application/json`.

### 1. Ajouter un client

**POST** `http://localhost:8081/api/v1/clients`

```json
{
  "name": "Ahmed Benali",
  "email": "ahmed.benali@example.com",
  "phone": "0550123456",
  "address": "Alger"
}
```

Conserver l’`id` retourné, puis vérifier le client avec les requêtes de consultation.

### 2. Ajouter deux produits

**POST** `http://localhost:8082/api/v1/products`

Exemple reprenant les champs du modèle Product du TP1 :

```json
{
  "name": "Clavier",
  "price": 3500.0,
  "description": "Clavier USB",
  "category": "Informatique"
}
```

Ajouter ensuite un second produit, par exemple une souris à `4500.0`. Conserver les deux identifiants et vérifier les produits avec les requêtes de consultation.

### 3. Créer une commande

**POST** `http://localhost:8083/api/v1/orders`

Remplacer les identifiants ci-dessous par ceux des documents créés :

```json
{
  "clientId": "identifiant-client",
  "productIds": [
    "identifiant-produit-1",
    "identifiant-produit-2"
  ],
  "totalAmount": 8000.0
}
```

Le total fourni correspond ici à `3500.0 + 4500.0`. Dans cette partie, il est saisi dans Postman ; son enregistrement ne prouve pas que le service l’a recalculé ou a vérifié les références.

Conserver l’identifiant de la commande, puis tester :

- **GET** `http://localhost:8083/api/v1/orders`
- **GET** `http://localhost:8083/api/v1/orders/{id}`

### 4. Vérifications à réaliser

- [ ] Créations : réponse `201 Created` et identifiant retourné.
- [ ] Consultations : réponse `200 OK` et données attendues.
- [ ] Recherche d’un identifiant inexistant : réponse `404 Not Found`.
- [ ] Modification d’un client et du prix d’un produit, suivie d’une consultation.
- [ ] Suppression d’un client et d’un produit créés spécialement pour ce test.
- [ ] Présence des documents dans les collections `clients`, `products` et `orders` de `ecommerce_soa`.
- [ ] Après l’arrêt de Product, consultation des clients et des commandes toujours accessible.

Si un contrôleur retourne simplement `null` pour un identifiant absent, adapter sa réponse HTTP pour satisfaire le contrat attendu.

## Travail à remettre

- Les trois projets Spring Boot indépendants.
- Une collection Postman regroupant les requêtes dans les dossiers **Clients**, **Products** et **Orders**.
- Ce README avec les informations nécessaires au lancement.
- Un tableau des tests indiquant la requête, le résultat attendu et le résultat obtenu.

## Suite du TP

La partie 2 ajoutera l’application **`esb-service`** avec Apache Camel pour intégrer les trois fournisseurs. Le présent README documente uniquement la partie 1 et les tests directs des services.
