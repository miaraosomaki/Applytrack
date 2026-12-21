package fr.applytrack.controller;

import fr.applytrack.exception.CandidatureIntrouvableException;
import fr.applytrack.exception.GlobalExceptionHandler;
import fr.applytrack.model.Candidature;
import fr.applytrack.model.Statut;
import fr.applytrack.service.CandidatureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests du contrôleur avec MockMvc : on simule des requêtes HTTP sans lancer de vrai serveur.
 * Le service est mocké, donc on teste que le contrôleur renvoie les bons codes HTTP.
 */
@ExtendWith(MockitoExtension.class)
class CandidatureControllerTest {

    @Mock
    private CandidatureService service;

    private MockMvc mockMvc;

    @BeforeEach
    void preparer() {
        // standaloneSetup = version légère, sans démarrer tout Spring
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CandidatureController(service))
                .setControllerAdvice(new GlobalExceptionHandler()) // pour avoir les 404 / 400 propres
                .build();
    }

    @Test
    void getTout_renvoie200EtLaListe() throws Exception {
        when(service.listerToutes()).thenReturn(List.of(new Candidature("Atos", "Dev Java", Statut.ENVOYEE)));

        mockMvc.perform(get("/api/candidatures"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].entreprise").value("Atos"))
                .andExpect(jsonPath("$[0].statut").value("ENVOYEE"));
    }

    @Test
    void getParId_renvoie404SiInexistante() throws Exception {
        when(service.trouverParId(99L)).thenThrow(new CandidatureIntrouvableException(99L));

        mockMvc.perform(get("/api/candidatures/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").exists());
    }

    @Test
    void post_renvoie201QuandLesDonneesSontValides() throws Exception {
        Candidature creee = new Candidature("Sopra", "Stage", Statut.A_POSTULER);
        when(service.creer(any(Candidature.class))).thenReturn(creee);

        String json = "{\"entreprise\":\"Sopra\",\"poste\":\"Stage\",\"statut\":\"A_POSTULER\"}";

        mockMvc.perform(post("/api/candidatures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void post_renvoie400SiLEntrepriseEstVide() throws Exception {
        // entreprise vide -> doit déclencher @NotBlank
        String json = "{\"entreprise\":\"\",\"poste\":\"Stage\",\"statut\":\"A_POSTULER\"}";

        mockMvc.perform(post("/api/candidatures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.entreprise").exists());
    }
}
