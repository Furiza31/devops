package fr.devops.calculator.web;

import fr.devops.calculator.exception.CalculationException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Gestionnaire centralise des erreurs exposees par l'API REST.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Cree le gestionnaire global des exceptions REST.
     */
    public ApiExceptionHandler() {}

    /**
     * Transforme une erreur metier de calcul en reponse HTTP 400.
     *
     * @param exception exception metier levee pendant le calcul
     * @param request requete HTTP source
     * @return reponse d'erreur standardisee
     */
    @ExceptionHandler(CalculationException.class)
    public ResponseEntity<ErrorResponse> handleCalculationException(
        CalculationException exception,
        HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            exception.getMessage(),
            request.getRequestURI(),
            Map.of()
        );
    }

    /**
     * Transforme les erreurs de validation Bean Validation en reponse HTTP 400.
     *
     * @param exception exception Spring contenant les erreurs de validation
     * @param request requete HTTP source
     * @return reponse d'erreur standardisee avec le detail des champs invalides
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
        MethodArgumentNotValidException exception,
        HttpServletRequest request
    ) {
        Map<String, String> validationErrors = new LinkedHashMap<>();
        exception
            .getBindingResult()
            .getFieldErrors()
            .forEach(error ->
                validationErrors.put(
                    error.getField(),
                    error.getDefaultMessage()
                )
            );

        return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            "La requete est invalide.",
            request.getRequestURI(),
            validationErrors
        );
    }

    /**
     * Construit une reponse d'erreur HTTP standardisee.
     *
     * @param status statut HTTP a retourner
     * @param message message fonctionnel de l'erreur
     * @param path chemin HTTP appele
     * @param validationErrors erreurs de validation indexees par champ
     * @return reponse HTTP contenant le corps d'erreur
     */
    private ResponseEntity<ErrorResponse> buildErrorResponse(
        HttpStatus status,
        String message,
        String path,
        Map<String, String> validationErrors
    ) {
        return ResponseEntity.status(status).body(
            new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                validationErrors
            )
        );
    }
}
