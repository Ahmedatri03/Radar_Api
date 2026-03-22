# Ce qui a été fait, étape par étape

Ce fichier décrit simplement ce qu’on a mis en place au fur et à mesure du projet. Rien de technique à outrance : l’idée est de comprendre ce qui existe et pourquoi.

---

## Étape 1 : Le projet Maven et Spring Boot

**Objectif**  
Avoir un vrai projet Maven qui peut être compilé et lancé, avec Spring Boot et toutes les bibliothèques nécessaires.

**Ce qu’on a fait**

- Création du fichier **`pom.xml`** à la racine du projet.
- Ce fichier définit :
  - le **nom du projet** : `org.example` / `bxl-traffic-api` (comme demandé dans le sujet),
  - la **version de Java** : 17,
  - l’utilisation de **Spring Boot** comme base du projet.
- Les **dépendances** ajoutées :
  - **spring-boot-starter-web** : pour exposer une API REST et faire tourner une application web.
  - **spring-boot-starter-json** : pour lire et écrire du JSON (Jackson).
  - **spring-boot-starter-validation** : pour la validation des données (optionnel mais utile plus tard).
  - **httpclient5** : utilisé par le client existant (`TrafficCountsClient`) pour appeler l’API Bruxelles Mobility.

**Résultat**  
On peut lancer `mvn compile` (et plus tard `mvn spring-boot:run`) une fois la structure des dossiers et la classe principale Spring Boot en place. La suite du projet (service, controller) pourra s’appuyer sur ce socle.

---

## Étape 2 : La couche service et la structure des dossiers

**Objectif**  
Avoir un endroit central (le service) qui récupère les données Bruxelles Mobility, les transforme en objets Java, et calcule ce dont l’API REST aura besoin : total trafic, liste des capteurs, comptage pour un capteur donné.

**Ce qu’on a fait**

- **Structure Maven**  
  Tout le code Java a été placé dans `src/main/java`, avec les packages demandés dans le sujet :
  - `org.example.model` : les classes qui représentent le JSON (Lane, TimeWindow, Results, SensorData, TrafficSnapshot),
  - `org.example.client` : le client HTTP qui appelle l’API Bruxelles (`TrafficCountsClient`),
  - `org.example.service` : le nouveau `TrafficService`.

- **Classe de démarrage**  
  Une classe `BxlTrafficApiApplication` dans `org.example` avec `@SpringBootApplication` et un `main`, pour pouvoir lancer l’application Spring Boot plus tard.

- **TrafficService**  
  Une seule classe de service qui :
  - appelle `TrafficCountsClient.queryApi()` pour récupérer le JSON (on garde cette méthode telle quelle pour l’instant),
  - parse le JSON en `TrafficSnapshot` avec Jackson,
  - expose trois “calculs” :
    - **getTotalCount()** : somme des véhicules sur tous les capteurs (fenêtre 1 minute, voie t1),
    - **getSensorNames()** : liste des identifiants des capteurs (les clés du snapshot),
    - **getCountForSensor(id)** : comptage pour un capteur donné par son id ; retourne un `Optional` (vide si capteur inconnu ou données manquantes).

  Les cas où des champs sont absents ou nuls sont gérés (pas de crash, on renvoie 0 ou une liste vide).

**Résultat**  
Le projet compile avec Maven, la logique métier est dans le service. Dès qu’on aura le controller (étape suivante) et que `queryApi()` retournera tout le JSON, les trois opérations seront utilisables via l’API REST.

---

## Étape 3 : Le controller REST (les trois endpoints)

**Objectif**  
Exposer les trois requêtes du sujet via des URLs REST, comme demandé : total trafic, liste des capteurs, comptage pour un capteur.

**Ce qu’on a fait**

- Création du **TrafficController** dans le package `org.example.controller`, avec l’URL de base `/api/traffic`.
- Trois endpoints :
  - **GET /api/traffic/total** : renvoie le total du trafic (ex. `{"total": 1234}`).
  - **GET /api/traffic/sensors** : renvoie la liste des identifiants des capteurs (ex. `["MON_TD1", "STE_TD3", ...]`).
  - **GET /api/traffic/sensor/{id}** : renvoie le comptage pour le capteur dont l’id est dans l’URL (ex. `{"sensorId": "MON_TD1", "count": 8}`). Si le capteur n’existe pas ou n’a pas de donnée, l’API renvoie **404 Not Found**.

Le controller appelle le `TrafficService` (injecté par Spring) ; il ne fait que traduire les appels HTTP en appels au service et les réponses en JSON.

**Résultat**  
Une fois l’application lancée avec `mvn spring-boot:run`, on peut tester les trois endpoints avec un navigateur, Postman ou curl. Tant que `queryApi()` ne renvoie pas tout le JSON, les réponses peuvent être vides ou incorrectes ; dès que le client sera corrigé, l’API fonctionnera correctement.

---

*Récapitulatif : projet Maven + service + controller en place. Il reste à corriger `queryApi()` pour que l’API renvoie de vraies données.*
