package fr.applytrack.repository;

import fr.applytrack.model.Candidature;
import fr.applytrack.model.Statut;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Le repository = l'accès à la base.
 * En étendant JpaRepository on a gratuitement save(), findAll(), findById(), deleteById()...
 * Pas besoin d'écrire de SQL, c'est magique (mais j'ai quand même regardé ce que ça génère).
 */
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    // Spring devine la requête à partir du nom de la méthode !
    // -> SELECT * FROM candidature WHERE statut = ?
    List<Candidature> findByStatut(Statut statut);

    // Recherche par entreprise, sans tenir compte des majuscules
    List<Candidature> findByEntrepriseContainingIgnoreCase(String texte);

    // Candidatures dans un statut donné dont le dernier changement est AVANT une date
    // (utilisé pour trouver celles à relancer)
    List<Candidature> findByStatutAndDateDernierChangementBefore(Statut statut, LocalDate date);

    long countByStatut(Statut statut);
}
