package fr.applytrack.config;

import fr.applytrack.model.Candidature;
import fr.applytrack.model.Statut;
import fr.applytrack.repository.CandidatureRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

/**
 * Au premier lancement, si la base est vide, j'ajoute quelques candidatures d'exemple
 * pour que le tableau ne soit pas tout vide quand on ouvre l'appli.
 * Un CommandLineRunner s'exécute une fois au démarrage de Spring.
 */
@Configuration
public class DonneesDemo {

    @Bean
    CommandLineRunner chargerDemo(CandidatureRepository repo) {
        return args -> {
            if (repo.count() > 0) {
                return; // déjà des données, on touche à rien
            }

            repo.save(creer("Capgemini", "Alternance Développeur Java", Statut.ENVOYEE, 10));
            repo.save(creer("Sopra Steria", "Stage Analyste Programmeur", Statut.ENVOYEE, 3));
            repo.save(creer("Atos", "Alternance Chef de projet junior", Statut.ENTRETIEN, 12));
            repo.save(creer("Startup Grenobloise", "Développeur Full Stack Angular", Statut.A_POSTULER, 0));
            repo.save(creer("Schneider Electric", "Alternance Data Analyst", Statut.REFUSEE, 20));
        };
    }

    // Petite méthode pour éviter de répéter 5 fois les mêmes lignes
    private Candidature creer(String entreprise, String poste, Statut statut, int joursDepuisEnvoi) {
        Candidature c = new Candidature(entreprise, poste, statut);
        if (statut != Statut.A_POSTULER) {
            c.setDateCandidature(LocalDate.now().minusDays(joursDepuisEnvoi));
            c.setDateDernierChangement(LocalDate.now().minusDays(joursDepuisEnvoi));
        }
        return c;
    }
}
