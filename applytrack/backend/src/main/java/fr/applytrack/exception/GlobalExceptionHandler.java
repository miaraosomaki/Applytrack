package fr.applytrack.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Ici on transforme les exceptions Java en vraies réponses HTTP propres.
 * Sinon l'utilisateur verrait une grosse stacktrace moche.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Candidature pas trouvée -> 404
    @ExceptionHandler(CandidatureIntrouvableException.class)
    public ResponseEntity<Map<String, String>> gererIntrouvable(CandidatureIntrouvableException e) {
        Map<String, String> corps = new HashMap<>();
        corps.put("erreur", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(corps);
    }

    // Données invalides (@NotBlank etc.) -> 400 avec la liste des champs fautifs
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> gererValidation(MethodArgumentNotValidException e) {
        Map<String, String> erreurs = new HashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(err -> erreurs.put(err.getField(), err.getDefaultMessage()));
        return ResponseEntity.badRequest().body(erreurs);
    }
}
