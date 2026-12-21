# 🎯 ApplyTrack

Application web de **suivi de candidatures** (alternance, stage, emploi) sous forme de tableau type Trello.
Projet personnel réalisé en L3 MIAGE pour arrêter de gérer mes candidatures dans un Excel 😅

**Stack :** Java 17 · Spring Boot 3 · Angular 17 · TypeScript · PostgreSQL · JUnit 5 · Git/GitHub · BMAD Method

---

## ✨ Fonctionnalités

- ➕ Ajouter / ✏️ modifier / 🗑️ supprimer une candidature
- 📋 Tableau à 6 colonnes : *À postuler → Envoyée → Relancée → Entretien → Offre reçue → Refusée*
- ➡️ Faire avancer ou reculer une carte d'un clic
- 🔍 Recherche en direct par entreprise
- ⏰ Badge **« À relancer »** quand une candidature est envoyée depuis plus de 7 jours
- 📊 Statistiques : nombre total, taux de réponse, nombre à relancer
- 🌱 Données d'exemple chargées au premier lancement

---

## 🗂️ Structure du projet

```
applytrack/
├── backend/                 # API Spring Boot
│   └── src/
│       ├── main/java/fr/applytrack/
│       │   ├── model/        # Candidature (entité), Statut (enum), Statistiques
│       │   ├── repository/   # Accès à la base (Spring Data JPA)
│       │   ├── service/      # Logique métier
│       │   ├── controller/   # Endpoints REST
│       │   ├── exception/    # Gestion des erreurs (404, 400)
│       │   └── config/       # CORS + données de démo
│       └── test/             # Tests JUnit
├── frontend/                # Application Angular
│   └── src/app/
│       ├── models/           # Interfaces TypeScript
│       ├── services/         # Appels HTTP vers l'API
│       └── components/       # Carte + formulaire
├── docs/bmad/               # Documents de la méthode BMAD
├── docker-compose.yml       # PostgreSQL en une commande
└── .github/workflows/ci.yml # Tests automatiques sur GitHub
```

---

## 🚀 Lancer le projet

### Prérequis
- Java 17+
- Maven 3.9+
- Node.js 18+ et npm
- Docker (pour PostgreSQL)

### 1. La base de données

```bash
docker compose up -d
```

Ça lance PostgreSQL sur le port 5432 (base `applytrack`, utilisateur `applytrack`, mot de passe `applytrack`).

> Pas de Docker ? Installe PostgreSQL à la main, crée une base `applytrack` et adapte `backend/src/main/resources/application.properties`.

### 2. Le backend

```bash
cd backend
mvn spring-boot:run
```

L'API tourne sur http://localhost:8080. Les tables sont créées automatiquement par Hibernate.

### 3. Le frontend

```bash
cd frontend
npm install
npm start
```

Ouvre http://localhost:4200 🎉

---

## 🧪 Lancer les tests

```bash
cd backend
mvn test
```

| Fichier de test | Ce qu'il vérifie |
|-----------------|------------------|
| `StatutTest` | Les méthodes de l'enum (`estFinal`, `estUneReponse`) |
| `CandidatureServiceTest` | La logique métier avec un repository mocké (Mockito) : création, changement de statut, suppression, relances, stats, division par zéro |
| `CandidatureControllerTest` | Les codes HTTP (200, 201, 400, 404) avec MockMvc |

Les tests n'ont pas besoin de PostgreSQL : le repository est simulé.

---

## 🔌 API REST

| Méthode | URL | Description |
|---------|-----|-------------|
| GET | `/api/candidatures` | Liste (option `?recherche=capgemini`) |
| GET | `/api/candidatures/{id}` | Détail d'une candidature |
| POST | `/api/candidatures` | Créer (201) |
| PUT | `/api/candidatures/{id}` | Modifier |
| PATCH | `/api/candidatures/{id}/statut` | Changer le statut `{ "statut": "ENTRETIEN" }` |
| DELETE | `/api/candidatures/{id}` | Supprimer (204) |
| GET | `/api/candidatures/a-relancer` | Candidatures à relancer |
| GET | `/api/candidatures/stats` | Statistiques |

Exemple :

```bash
curl -X POST http://localhost:8080/api/candidatures \
  -H "Content-Type: application/json" \
  -d '{"entreprise":"Capgemini","poste":"Alternance Dev Java","statut":"ENVOYEE"}'
```

---

## 🧭 Méthode de travail : Agile + BMAD

J'ai suivi une démarche inspirée de Scrum avec la **BMAD Method** (des « rôles » qui guident chaque étape) :

| Rôle BMAD | Document |
|-----------|----------|
| Analyst | [Project Brief](docs/bmad/01-project-brief.md) |
| Product Manager | [PRD et user stories](docs/bmad/02-prd.md) |
| Architect | [Architecture](docs/bmad/03-architecture.md) |
| Scrum Master / Dev / QA | [Sprints](docs/bmad/04-sprints.md) |

Le projet est découpé en **3 sprints** d'une semaine. Chaque fonctionnalité = une branche Git `feature/...` + Pull Request.

---

## 💡 Ce que j'ai appris

- Organiser une appli en **couches** (controller / service / repository)
- Faire des **tests unitaires** avec Mockito pour isoler la logique métier
- Faire communiquer un front Angular et une API Spring Boot (et comprendre **CORS** !)
- Utiliser les **composants standalone** et les `@Input` / `@Output` d'Angular

## 🔮 Pistes d'amélioration

- Authentification (Spring Security + JWT)
- Drag & drop des cartes
- Rappels par e-mail
- Import / export CSV
- Remplacer `ddl-auto=update` par Flyway
