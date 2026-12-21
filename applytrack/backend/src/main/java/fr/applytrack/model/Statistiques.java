package fr.applytrack.model;

import java.util.Map;

/**
 * Petit objet pour renvoyer les stats au front.
 * Un "record" = une classe immuable en une ligne (Java 16+), pratique pour ça !
 *
 * @param total          nombre total de candidatures
 * @param parStatut      combien de candidatures dans chaque statut
 * @param tauxReponse    pourcentage de candidatures envoyées qui ont eu une réponse
 * @param aRelancer      nombre de candidatures à relancer
 */
public record Statistiques(
        long total,
        Map<Statut, Long> parStatut,
        double tauxReponse,
        long aRelancer) {
}
