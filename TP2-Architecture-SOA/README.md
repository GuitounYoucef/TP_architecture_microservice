# TP2 — Architecture orientée services (SOA)

**Partie 1 — Services indépendants.** Créer trois applications Spring Boot indépendantes pour gérer les clients, les produits et les commandes. Tester chaque API directement avec Postman. Le service Commande enregistre le montant `totalAmount` fourni dans le JSON.

**Partie 2 — Intégration avec Apache Camel.** Envoyer les requêtes à l’ESB sur le port **8080**. Les processeurs valident les données et les routes transmettent les requêtes aux services concernés. Le service Commande vérifie le client et les produits par HTTP, puis calcule le total avant l’enregistrement.

| Projet Maven | Port | Rôle |
|---|---:|---|
| `client-service` | 8081 | Gestion des clients |
| `product-service` | 8082 | Gestion des produits |
| `order-service` | 8083 | Gestion des commandes |
| `esb-service` | 8080 | Validation et routage avec Apache Camel |

## Lancement

Préparer le JDK 21, Maven ou Maven Wrapper et Postman. Démarrer MongoDB sur `localhost:27017`. Les trois services métier utilisent les collections `clients`, `products` et `orders` de la base `ecommerce_soa`.

Chaque projet possède son propre `pom.xml` et son fichier `src/main/resources/application.properties`. Dans celui de l’ESB, configurer les adresses des services.

```properties
server.port=8080
services.client.url=http://localhost:8081
services.product.url=http://localhost:8082
services.order.url=http://localhost:8083
```

Démarrer les quatre services du TP2 et vérifier que les routes Apache Camel sont actives avant de lancer les tests d’intégration.

## Tests avec Postman

L’énoncé utilise les chemins `/api/v1/clients`, `/api/v1/products` et `/api/v1/orders`. Les exemples Camel utilisent des chemins comme `POST /api/products/add` et `GET /api/products/all`. Adapter la collection Postman aux routes exposées et les destinations Camel aux contrôleurs.

1. Créer un client et deux produits, puis conserver leurs identifiants.
2. Tester la consultation, la modification et la suppression sur des données de test.
3. Créer une commande avec `clientId` et `productIds`. Vérifier le total et l’enregistrement dans MongoDB Compass.
4. Tester les données invalides (`400`) et les identifiants introuvables (`404`). Arrêter le service Produit et vérifier que les clients restent consultables.

**À remettre** — Les quatre projets, la collection Postman, ce README, un tableau des résultats et un diagramme de séquence du passage par l’ESB.
