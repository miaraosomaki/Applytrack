package fr.applytrack.service;

import fr.applytrack.exception.CandidatureIntrouvableException;
import fr.applytrack.model.Candidature;
import fr.applytrack.model.Statistiques;
import fr.applytrack.model.Statut;
import fr.applytrack.repository.CandidatureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du service.
 * On "mocke" le repository avec Mockito : on fait semblant d'avoir une base de données,
 * comme ça on teste UNIQUEMENT la logique du service (c'est ça un test unitaire).
 */
@ExtendWith(MockitoExtension.class)
class CandidatureServiceTest {

    @Mock
    private CandidatureRepository repository; // le faux repository

    private CandidatureService service; // le vrai service qu'on teste

    @BeforeEach
    void preparer() {
        // Avant chaque test on recrée un service tout propre
        service = new CandidatureService(repository);
    }

    // ---------- trouverParId ----------

    @Test
    void trouverParId_renvoieLaCandidatureQuandElleExiste() {
        Candidature c = new Candidature("Atos", "Dev Java", Statut.ENVOYEE);
        when(repository.findById(1L)).thenReturn(Optional.of(c));

        Candidature resultat = service.trouverParId(1L);

        assertEquals("Atos", resultat.getEntreprise());
    }

    @Test
    void trouverParId_lanceUneExceptionQuandElleNExistePas() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // assertThrows vérifie que l'exception attendue est bien lancée
        assertThrows(CandidatureIntrouvableException.class, () -> service.trouverParId(99L));
    }

    // ---------- creer ----------

    @Test
    void creer_metLaDateDuJourSiLaCandidatureEstDejaEnvoyee() {
        Candidature c = new Candidature("Capgemini", "Alternance", Statut.ENVOYEE);
        // thenAnswer : le faux save() renvoie ce qu'on lui donne
        when(repository.save(any(Candidature.class))).thenAnswer(inv -> inv.getArgument(0));

        Candidature resultat = service.creer(c);

        assertEquals(LocalDate.now(), resultat.getDateCandidature());
    }

    @Test
    void creer_neMetPasDeDateSiAPostuler() {
        Candidature c = new Candidature("Startup", "Stage", Statut.A_POSTULER);
        when(repository.save(any(Candidature.class))).thenAnswer(inv -> inv.getArgument(0));

        Candidature resultat = service.creer(c);

        assertNull(resultat.getDateCandidature());
    }

    @Test
    void creer_ignoreLIdEnvoyeParLeClient() {
        Candidature c = new Candidature("Atos", "Dev", Statut.A_POSTULER);
        c.setId(42L); // un client malin qui essaie d'imposer son id
        when(repository.save(any(Candidature.class))).thenAnswer(inv -> inv.getArgument(0));

        Candidature resultat = service.creer(c);

        assertNull(resultat.getId());
    }

    // ---------- changerStatut ----------

    @Test
    void changerStatut_modifieLeStatutEtLaDateDeChangement() {
        Candidature c = new Candidature("Sopra", "Stage", Statut.A_POSTULER);
        c.setDateDernierChangement(LocalDate.now().minusDays(30));
        when(repository.findById(1L)).thenReturn(Optional.of(c));
        when(repository.save(any(Candidature.class))).thenAnswer(inv -> inv.getArgument(0));

        Candidature resultat = service.changerStatut(1L, Statut.ENTRETIEN);

        assertEquals(Statut.ENTRETIEN, resultat.getStatut());
        assertEquals(LocalDate.now(), resultat.getDateDernierChangement());
    }

    @Test
    void changerStatut_versEnvoyeeRemplitLaDateDeCandidature() {
        Candidature c = new Candidature("Sopra", "Stage", Statut.A_POSTULER);
        when(repository.findById(1L)).thenReturn(Optional.of(c));
        when(repository.save(any(Candidature.class))).thenAnswer(inv -> inv.getArgument(0));

        Candidature resultat = service.changerStatut(1L, Statut.ENVOYEE);

        assertEquals(LocalDate.now(), resultat.getDateCandidature());
    }

    // ---------- supprimer ----------

    @Test
    void supprimer_appelleLeRepositoryQuandLaCandidatureExiste() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Candidature()));

        service.supprimer(1L);

        verify(repository).deleteById(1L); // on vérifie que deleteById a bien été appelé
    }

    @Test
    void supprimer_lanceUneExceptionEtNeSupprimeRienSiInexistante() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(CandidatureIntrouvableException.class, () -> service.supprimer(5L));
        verify(repository, never()).deleteById(any());
    }

    // ---------- à relancer ----------

    @Test
    void listerARelancer_demandeLesCandidaturesEnvoyeesDepuisPlusDe7Jours() {
        Candidature vieille = new Candidature("Atos", "Dev", Statut.ENVOYEE);
        LocalDate limiteAttendue = LocalDate.now().minusDays(CandidatureService.JOURS_AVANT_RELANCE);
        when(repository.findByStatutAndDateDernierChangementBefore(Statut.ENVOYEE, limiteAttendue))
                .thenReturn(List.of(vieille));

        List<Candidature> resultat = service.listerARelancer();

        assertEquals(1, resultat.size());
    }

    // ---------- statistiques ----------

    @Test
    void stats_calculeLeTauxDeReponseCorrectement() {
        // 4 envoyées, 1 entretien, 1 refusée, 1 à postuler (qui ne compte pas dans les envoyées)
        when(repository.countByStatut(Statut.A_POSTULER)).thenReturn(1L);
        when(repository.countByStatut(Statut.ENVOYEE)).thenReturn(4L);
        when(repository.countByStatut(Statut.RELANCEE)).thenReturn(0L);
        when(repository.countByStatut(Statut.ENTRETIEN)).thenReturn(1L);
        when(repository.countByStatut(Statut.OFFRE)).thenReturn(0L);
        when(repository.countByStatut(Statut.REFUSEE)).thenReturn(1L);
        when(repository.findByStatutAndDateDernierChangementBefore(any(), any())).thenReturn(List.of());

        Statistiques stats = service.calculerStatistiques();

        assertEquals(7, stats.total());
        // candidatures réellement envoyées = 4 + 0 + 1 + 0 + 1 = 6 ; réponses = 1 + 0 + 1 = 2 -> 33.3 %
        assertEquals(33.3, stats.tauxReponse(), 0.01);
    }

    @Test
    void stats_pasDeDivisionParZeroQuandIlNYARien() {
        when(repository.countByStatut(any())).thenReturn(0L);
        when(repository.findByStatutAndDateDernierChangementBefore(any(), any())).thenReturn(List.of());

        Statistiques stats = service.calculerStatistiques();

        assertEquals(0, stats.total());
        assertEquals(0.0, stats.tauxReponse());
    }
}
