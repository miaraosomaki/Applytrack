package fr.applytrack.controller;

import fr.applytrack.model.Candidature;
import fr.applytrack.model.Statistiques;
import fr.applytrack.model.Statut;
import fr.applytrack.service.CandidatureService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Le contrôleur REST : il expose les URL que le front Angular va appeler.
 *
 *   GET    /api/candidatures            -> toutes les candidatures (ou ?recherche=xxx)
 *   GET    /api/candidatures/{id}       -> une candidature
 *   POST   /api/candidatures            -> créer
 *   PUT    /api/candidatures/{id}       -> modifier
 *   PATCH  /api/candidatures/{id}/statut-> changer juste le statut
 *   DELETE /api/candidatures/{id}       -> supprimer
 *   GET    /api/candidatures/a-relancer -> celles à relancer
 *   GET    /api/candidatures/stats      -> statistiques
 */
@RestController
@RequestMapping("/api/candidatures")
public class CandidatureController {

    private final CandidatureService service;

    public CandidatureController(CandidatureService service) {
        this.service = service;
    }

    @GetMapping
    public List<Candidature> lister(@RequestParam(required = false) String recherche) {
        if (recherche != null && !recherche.isBlank()) {
            return service.rechercherParEntreprise(recherche);
        }
        return service.listerToutes();
    }

    // IMPORTANT : ces deux URL fixes doivent rester AVANT /{id}, sinon Spring croit que "stats" est un id
    @GetMapping("/a-relancer")
    public List<Candidature> aRelancer() {
        return service.listerARelancer();
    }

    @GetMapping("/stats")
    public Statistiques stats() {
        return service.calculerStatistiques();
    }

    @GetMapping("/{id}")
    public Candidature trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // 201 au lieu de 200
    public Candidature creer(@Valid @RequestBody Candidature candidature) {
        return service.creer(candidature);
    }

    @PutMapping("/{id}")
    public Candidature modifier(@PathVariable Long id, @Valid @RequestBody Candidature candidature) {
        return service.modifier(id, candidature);
    }

    // Body attendu : { "statut": "ENTRETIEN" }
    @PatchMapping("/{id}/statut")
    public Candidature changerStatut(@PathVariable Long id, @RequestBody Map<String, Statut> corps) {
        return service.changerStatut(id, corps.get("statut"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204 : ok mais rien à renvoyer
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
