# 🏃 Planification des sprints

> Rôles BMAD : **Scrum Master** (découper en sprints) puis **Dev** et **QA** (réaliser et tester)
> Méthode inspirée de Scrum : sprints d'une semaine, backlog priorisé, rétro à la fin.

## Sprint 1 — Le socle (US1, US2, US3)
**Objectif :** pouvoir créer, modifier et supprimer une candidature via l'API.
- [x] Initialiser le dépôt Git + structure du projet
- [x] Entité `Candidature` + repository
- [x] CRUD dans le service et le contrôleur
- [x] Validation des champs + gestion des erreurs (400 / 404)
- [x] Tests JUnit du service

## Sprint 2 — Le tableau (US4, US5, US6)
**Objectif :** voir et déplacer les candidatures dans l'interface.
- [x] Projet Angular + `CandidatureService`
- [x] Tableau à colonnes + cartes
- [x] Formulaire d'ajout / modification
- [x] Boutons avancer / reculer (endpoint PATCH)
- [x] Recherche par entreprise

## Sprint 3 — Le plus (US7, US8)
**Objectif :** aider à relancer et mesurer l'avancement.
- [x] Règle « à relancer » (> 7 jours)
- [x] Endpoint et bandeau de statistiques
- [x] Tests JUnit sur les stats et les relances
- [x] Tests MockMvc du contrôleur
- [x] README + CI GitHub Actions

## Définition of Done
Une story est terminée quand : le code est commenté, les tests passent, c'est commité sur Git avec un message clair.

## Workflow Git
- `main` : version stable
- `develop` : intégration
- `feature/xxx` : une branche par user story, fusionnée via Pull Request

Exemples de commits : `feat: ajout du endpoint a-relancer`, `test: stats taux de reponse`, `docs: readme`

## Rétrospective (à compléter)
- Ce qui a bien marché :
- Ce qui a été difficile :
- À améliorer au prochain sprint :

## Idées pour la suite (backlog)
- Authentification (Spring Security + JWT)
- Rappels par e-mail
- Drag & drop des cartes
- Import / export CSV
