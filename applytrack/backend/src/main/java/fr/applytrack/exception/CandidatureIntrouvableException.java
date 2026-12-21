package fr.applytrack.exception;

/**
 * Exception perso : lancée quand on cherche une candidature qui n'existe pas.
 * RuntimeException = pas besoin de l'attraper partout avec try/catch.
 */
public class CandidatureIntrouvableException extends RuntimeException {

    public CandidatureIntrouvableException(Long id) {
        super("Aucune candidature avec l'id " + id);
    }
}
