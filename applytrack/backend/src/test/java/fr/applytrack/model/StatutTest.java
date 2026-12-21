package fr.applytrack.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests tout simples sur l'enum Statut (pas besoin de Spring ni de base de données).
 * Ça fait un bon premier test pour se chauffer avec JUnit 5.
 */
class StatutTest {

    @Test
    void offreEtRefusSontDesStatutsFinaux() {
        assertTrue(Statut.OFFRE.estFinal());
        assertTrue(Statut.REFUSEE.estFinal());
    }

    @Test
    void lesAutresStatutsNeSontPasFinaux() {
        assertFalse(Statut.A_POSTULER.estFinal());
        assertFalse(Statut.ENVOYEE.estFinal());
        assertFalse(Statut.RELANCEE.estFinal());
        assertFalse(Statut.ENTRETIEN.estFinal());
    }

    @Test
    void entretienOffreEtRefusCompatentCommeReponse() {
        assertTrue(Statut.ENTRETIEN.estUneReponse());
        assertTrue(Statut.OFFRE.estUneReponse());
        assertTrue(Statut.REFUSEE.estUneReponse());
    }

    @Test
    void envoyeeEtRelanceeNeSontPasDesReponses() {
        assertFalse(Statut.ENVOYEE.estUneReponse());
        assertFalse(Statut.RELANCEE.estUneReponse());
    }

    @Test
    void chaqueStatutAUnLibelleEtUnEmoji() {
        for (Statut s : Statut.values()) {
            assertNotNull(s.getLibelle());
            assertFalse(s.getLibelle().isBlank());
            assertNotNull(s.getEmoji());
        }
    }
}
