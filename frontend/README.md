# Frontend BXL Traffic

Interface React (Vite) pour interroger l’API et afficher le total trafic, la liste des capteurs et le détail d’un capteur.

## Prérequis

- Node.js (v18 ou plus)
- L’API Spring Boot doit tourner sur `http://localhost:8080`

## Installation

```bash
cd frontend
npm install
```

## Lancer en dev

1. Démarrer l’API : à la racine du projet, `mvn spring-boot:run`
2. Démarrer le frontend :

```bash
cd frontend
npm run dev
```

3. Ouvrir http://localhost:5173 dans le navigateur.

Les appels vers `/api/*` sont redirigés vers le backend (proxy Vite).

## Build

```bash
npm run build
```

Les fichiers sont générés dans `dist/`. Pour prévisualiser : `npm run preview`.
