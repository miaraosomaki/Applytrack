package fr.applytrack.service;

import fr.applytrack.exception.CandidatureIntrouvableException;
import fr.applytrack.model.Candidature;
import fr.applytrack.model.Statistiques;
import fr.applytrack.model.Statut;
import fr.applytrack.repository.CandidatureRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * La couche "service" : c'est ici qu'il y a la logique métier.
 * Le contrôleur ne fait que recevoir les requêtes et appeler ce service,
 * et le repository ne fait que parler à la base. Chacun son rôle !
 */
@Service
public class CandidatureService {

    // Au bout de combien de jours on conseille de relancer
    public static final int JOURS_AVANT_RELANCE = 7;

    private final CandidatureRepository repository;

    // Injection par constructeur (plus propre que @Autowired, et facile à tester avec Mockito)
    public CandidatureService(CandidatureRepository repository) {
        this.repository = repository;
    }

    public List<Candidature> listerToutes() {
        return repository.findAll();
    }

    public Candidature trouverParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CandidatureIntrouvableException(id));
    }

    public Candidature creer(Candidature candidature) {
        candidature.setId(null); // on force un nouvel id, sinon ça ferait un "update"
        candidature.setDateDernierChangement(LocalDate.now());
        // Si je crée directement une candidature "envoyée" sans date, je mets aujourd'hui
        if (candidature.getDateCandidature() == null && candidature.getStatut() != Statut.A_POSTULER) {
            candidature.setDateCandidature(LocalDate.now());
        }
        return repository.save(candidature);
    }

    public Candidature modifier(Long id, Candidature nouvelle) {
        Candidature existante = trouverParId(id);

        existante.setEntreprise(nouvelle.getEntreprise());
        existante.setPoste(nouvelle.getPoste());
        existante.setLienOffre(nouvelle.getLienOffre());
        existante.setContact(nouvelle.getContact());
        existante.setNotes(nouvelle.getNotes());
        existante.setDateCandidature(nouvelle.getDateCandidature());

        // Si le statut change, on passe par la méthode dédiée pour mettre à jour la date
        if (nouvelle.getStatut() != existante.getStatut()) {
            existante.setStatut(nouvelle.getStatut());
            existante.setDateDernierChangement(LocalDate.now());
        }
        return repository.save(existante);
    }

    /**
     * Change juste le statut (utilisé quand on fait avancer une carte dans le tableau).
     */
    public Candidature changerStatut(Long id, Statut nouveauStatut) {
        Candidature c = trouverParId(id);
        c.setStatut(nouveauStatut);
        c.setDateDernierChangement(LocalDate.now());

        // Première fois qu'on l'envoie -> on note la date
        if (nouveauStatut == Statut.ENVOYEE && c.getDateCandidature() == null) {
            c.setDateCandidature(LocalDate.now());
        }
        return repository.save(c);
    }

    public void supprimer(Long id) {
        // On vérifie d'abord que ça existe pour renvoyer une 404 propre
        trouverParId(id);
        repository.deleteById(id);
    }

    public List<Candidature> rechercherParEntreprise(String texte) {
        return repository.findByEntrepriseContainingIgnoreCase(texte);
    }

    /**
     * Les candidatures "envoyées" depuis plus de 7 jours sans nouvelle : faut relancer !
     */
    public List<Candidature> listerARelancer() {
        LocalDate limite = LocalDate.now().minusDays(JOURS_AVANT_RELANCE);
        return repository.findByStatutAndDateDernierChangementBefore(Statut.ENVOYEE, limite);
    }

    /**
     * Calcule les stats du tableau de bord.
     */
    public Statistiques calculerStatistiques() {
        // EnumMap = une Map dont les clés sont un enum (plus efficace qu'une HashMap)
        Map<Statut, Long> parStatut = new EnumMap<>(Statut.class);
        long total = 0;
        long reponses = 0;
        long envoyees = 0; // toutes celles qui ont vraiment été envoyées (donc pas "à postuler")

        for (Statut s : Statut.values()) {
            long nb = repository.countByStatut(s);
            parStatut.put(s, nb);
            total += nb;

            if (s != Statut.A_POSTULER) {
                envoyees += nb;
            }
            if (s.estUneReponse()) {
                reponses += nb;
            }
        }

        // Attention à la division par zéro !
        double taux = envoyees == 0 ? 0.0 : Math.round(reponses * 1000.0 / envoyees) / 10.0;

        return new Statistiques(total, parStatut, taux, listerARelancer().size());
    }
}
