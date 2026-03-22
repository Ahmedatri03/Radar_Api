# Rapport — BXL Traffic API

## Présentation

L’idée du projet, c’est une API REST qui récupère les données de trafic de Bruxelles Mobility et les expose de manière simple. Trois opérations principales : le total de véhicules sur tous les capteurs, la liste des capteurs disponibles, et le comptage pour un capteur précis. On a aussi ajouté un petit frontend en React pour tester l’API visuellement, mais c’est optionnel par rapport au sujet.

## Architecture

On a suivi la structure en couches demandée. Le **client** (`TrafficCountsClient`) s’occupe uniquement d’appeler l’API Bruxelles Mobility. Les classes du **modèle** (Lane, TimeWindow, Results, SensorData, TrafficSnapshot) représentent la structure du JSON. Le **service** (`TrafficService`) fait le lien : il récupère le JSON via le client, le parse, et calcule ce dont on a besoin. Le **controller** expose tout ça en REST. En plus, une config CORS permet au frontend de communiquer avec l’API sans blocage du navigateur.

En gros : requête HTTP → controller → service → client (appel externe) → parsing → calculs → réponse JSON.

## Données externes : récupération et traitement

L’API Bruxelles Mobility est disponible à `http://data.mobility.brussels/traffic/api/counts/?request=live`. On fait un simple GET et la réponse est un gros JSON.

Le client utilise Apache HttpClient 5 pour envoyer la requête. Ensuite, Jackson parse le JSON en objets Java. Comme les clés des fenêtres temporelles ("1m", "5m", etc.) sont dynamiques, on s’appuie sur `@JsonAnySetter` dans la classe Results pour les récupérer. Pour le count, on a pris la fenêtre "1m" et la voie "t1", comme dans l’exemple du sujet — le reste des données (5m, 15m, 60m, t2) est disponible mais on ne l’utilise pas pour l’instant. Le total, c’est la somme des counts de tous les capteurs ; la liste des capteurs, ce sont les clés de l’objet `data`.

## Choix d’implémentation

Spring Boot 3.2 et Java 17, parce que c’est pratique pour monter une API rapidement. Pour le client HTTP, on a gardé Apache HttpClient qui était déjà dans le code de base, plutôt que de tout refaire avec RestTemplate.

Pour les erreurs : si un capteur n’existe pas ou n’a pas de donnée, on renvoie un 404. Sinon, on renvoie 0 ou une liste vide quand le snapshot est invalide, pour éviter les crashs.

Pas de cache — chaque appel va chercher les données fraîches chez Bruxelles Mobility. Pour un usage plus intensif, on pourrait ajouter un cache avec un TTL court.

Le frontend React (Vite) tourne en dev avec un proxy qui redirige `/api` vers le backend, donc pas de souci de CORS en local.

## Difficultés rencontrées

La première difficulté vient du client HTTP. Le code initial lisait la réponse ligne par ligne, comme du CSV, alors que l’API renvoie du JSON. Du coup on ne récupérait que la première ligne au lieu du JSON complet. La solution, c’est de lire tout le corps de la réponse (par ex. avec `EntityUtils.toString()`) avant de le parser. À corriger quand on aura le temps.

Ensuite, Maven. Sur ma machine, la commande `mvn` n’était pas reconnue — soit pas installé, soit pas dans le PATH. Et à un moment, j’ai eu des erreurs d’accès au dossier `.m2/repository`. Il a fallu installer Maven correctement et bien configurer MAVEN_HOME et le Path.

Enfin, le JSON de Bruxelles Mobility peut varier un peu par rapport aux exemples (clés manquantes, structure différente). Quand le parsing plante, ça vaut le coup de regarder le JSON brut pour adapter les modèles.
