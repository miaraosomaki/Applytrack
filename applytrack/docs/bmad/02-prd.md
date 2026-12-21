# 📄 PRD — Product Requirements Document

> Rôle BMAD : **Product Manager** (transformer le brief en exigences)

## Exigences fonctionnelles

| ID  | Exigence |
|-----|----------|
| FR1 | Ajouter une candidature (entreprise, poste, statut, contact, lien, date, notes) |
| FR2 | Modifier et supprimer une candidature |
| FR3 | Afficher les candidatures dans un tableau à 6 colonnes (statuts) |
| FR4 | Faire avancer / reculer une candidature d'une colonne |
| FR5 | Rechercher par nom d'entreprise |
| FR6 | Signaler les candidatures « envoyées » depuis plus de 7 jours (à relancer) |
| FR7 | Afficher des stats : total, taux de réponse, nombre à relancer |

## Exigences non fonctionnelles

| ID   | Exigence |
|------|----------|
| NFR1 | Les données sont stockées dans PostgreSQL |
| NFR2 | L'API respecte les codes HTTP (201, 204, 400, 404) |
| NFR3 | La logique métier est couverte par des tests JUnit |
| NFR4 | Le code est lisible et commenté |

## Epics et User Stories

### Epic 1 — Gérer mes candidatures
- **US1** : En tant qu'étudiant, je veux ajouter une candidature pour ne pas l'oublier.
- **US2** : En tant qu'étudiant, je veux modifier une candidature pour corriger une info.
- **US3** : En tant qu'étudiant, je veux supprimer une candidature ajoutée par erreur.

### Epic 2 — Suivre l'avancement
- **US4** : En tant qu'étudiant, je veux voir mes candidatures par statut pour savoir où j'en suis.
- **US5** : En tant qu'étudiant, je veux changer le statut d'une candidature en un clic.
- **US6** : En tant qu'étudiant, je veux chercher une entreprise rapidement.

### Epic 3 — Rester motivé et organisé
- **US7** : En tant qu'étudiant, je veux être alerté des candidatures à relancer.
- **US8** : En tant qu'étudiant, je veux voir mon taux de réponse.

## Critères d'acceptation (exemple US7)
- Une candidature au statut « Envoyée » depuis plus de 7 jours affiche un badge « À relancer »
- Le compteur « à relancer » du bandeau de stats correspond au nombre de badges
