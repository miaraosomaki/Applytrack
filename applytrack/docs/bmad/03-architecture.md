# 🏗️ Architecture

> Rôle BMAD : **Architect** (choisir comment on construit)

## Vue d'ensemble

```
┌───────────────┐    HTTP / JSON    ┌──────────────────┐     JPA      ┌──────────────┐
│  Angular 17   │ ────────────────▶ │  Spring Boot 3   │ ───────────▶ │ PostgreSQL   │
│  (port 4200)  │ ◀──────────────── │  API REST (8080) │ ◀─────────── │  (port 5432) │
└───────────────┘                   └──────────────────┘              └──────────────┘
```

## Backend : architecture en couches

| Couche | Classe | Rôle |
|--------|--------|------|
| Controller | `CandidatureController` | Reçoit les requêtes HTTP, renvoie les bons codes |
| Service | `CandidatureService` | Logique métier (dates, stats, relances) |
| Repository | `CandidatureRepository` | Accès à la base via Spring Data JPA |
| Model | `Candidature`, `Statut`, `Statistiques` | Entité, enum et objet de stats |
| Exception | `GlobalExceptionHandler` | Transforme les erreurs en réponses HTTP propres |

## Frontend : composants Angular

| Élément | Rôle |
|---------|------|
| `AppComponent` | Page principale : charge les données, gère le tableau |
| `CarteCandidatureComponent` | Affiche une candidature |
| `FormulaireCandidatureComponent` | Formulaire d'ajout / modification |
| `CandidatureService` | Tous les appels HTTP vers l'API |

## Modèle de données

Table `candidature` : `id`, `entreprise`, `poste`, `statut`, `lien_offre`, `contact`, `notes`, `date_candidature`, `date_dernier_changement`

## Endpoints

| Méthode | URL | Description |
|---------|-----|-------------|
| GET | `/api/candidatures` | Lister (option `?recherche=`) |
| GET | `/api/candidatures/{id}` | Détail |
| POST | `/api/candidatures` | Créer |
| PUT | `/api/candidatures/{id}` | Modifier |
| PATCH | `/api/candidatures/{id}/statut` | Changer le statut |
| DELETE | `/api/candidatures/{id}` | Supprimer |
| GET | `/api/candidatures/a-relancer` | Candidatures à relancer |
| GET | `/api/candidatures/stats` | Statistiques |

## Décisions
- **Spring Data JPA** : pas de SQL à écrire pour le CRUD
- **Standalone components Angular** : moins de boilerplate qu'avec les NgModules
- **`ddl-auto=update`** : pratique en projet perso (en production → Flyway/Liquibase)
- **Pas d'auth en v1** : on se concentre sur le cœur du produit
