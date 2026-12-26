# TP3 — Architecture microservices

Ce projet utilise **Spring Boot et Spring Cloud** pour gérer les clients, les commandes et les produits. Chaque microservice métier expose une API REST et possède sa propre base MongoDB. Les composants techniques sont ajoutés progressivement, de la configuration centralisée au traçage des requêtes.

## Étapes d’implémentation

**1. Services métier**

Développer trois applications Spring Boot indépendantes et tester leurs API directement avec Postman.

| Service | Port | Base MongoDB | Rôle |
|---|---:|---|---|
| `client-service` | 8081 | `client_db` | Gérer les clients |
| `order-service` | 8082 | `order_db` | Valider et enregistrer les commandes |
| `product-service` | 8083 | `product_db` | Gérer les produits et le stock |

Avant d’enregistrer une commande, `order-service` effectue deux types d’appels HTTP synchrones avec **Spring Cloud OpenFeign**.

- `order-service` → `client-service` pour vérifier l’existence du client.
- `order-service` → `product-service` pour consulter les produits demandés et vérifier les quantités disponibles.

Ces appels sont directs, sans passer par la passerelle. Les adresses des deux services sont d’abord définies dans la configuration locale de `order-service`.

**2. Configuration centralisée — `config-service` (8888)**

Centraliser les paramètres communs et ceux de chaque service dans `C:/config-repo/`. Au démarrage, chaque service récupère sa configuration auprès de **Spring Cloud Config Server**.

**3. Découverte des services — `discovery-service` (8761)**

Enregistrer les instances des services métier auprès de **Netflix Eureka**. Dans `order-service`, remplacer les deux URL fixes par les noms logiques `client-service` et `product-service`. **Spring Cloud LoadBalancer** sélectionne une instance disponible.

**4. Routage — `gateway-service` (8080)**

Configurer **Spring Cloud Gateway** comme point d’entrée commun pour Postman. La passerelle achemine les requêtes selon leur chemin.

| Chemin | Destination |
|---|---|
| `/api/clients/**` | `lb://client-service` |
| `/api/orders/**` | `lb://order-service` |
| `/api/products/**` | `lb://product-service` |

## Vérification du traçage avec Zipkin

Activer le traçage sur la passerelle et les trois services métier. Ajouter `feign-micrometer` à `order-service` pour propager le contexte de traçage lors de chaque appel OpenFeign.

1. Avec Postman, créer un client et un produit en stock. Conserver leurs identifiants.
2. Envoyer une commande valide avec ces identifiants à `POST http://localhost:8080/api/orders/add`.
3. Dans [Zipkin](http://localhost:9411), vérifier que la passerelle et les trois services métier partagent le même **Trace ID**.
4. Repérer les deux appels OpenFeign émis par `order-service` vers `client-service` et `product-service`, puis comparer leurs durées.
