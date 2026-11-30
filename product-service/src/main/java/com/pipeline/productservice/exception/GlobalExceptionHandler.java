package com.pipeline.productservice.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Point unique de gestion des erreurs de l'API, au format standard RFC 9457 (Problem Details) :
 * <pre>{ "status": 404, "title": "Ressource introuvable", "detail": "Produit introuvable : 9", "timestamp": "..." }</pre>
 * Le frontend affiche le champ {@code detail}.
 * <p>
 * Hériter de {@link ResponseEntityExceptionHandler} fait gérer automatiquement par Spring
 * les erreurs techniques standard (JSON illisible, méthode HTTP non supportée, 404 de route...).
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Ressource introuvable", ex.getMessage());
    }

    /** Ex. GET /api/products/abc : l'id n'est pas un nombre. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Paramètre invalide",
                "Valeur invalide pour '" + ex.getName() + "' : " + ex.getValue());
    }

    /** Deux modifications concurrentes du même produit (@Version). */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(ObjectOptimisticLockingFailureException ex) {
        return problem(HttpStatus.CONFLICT, "Conflit de modification",
                "Le produit a été modifié entre-temps, rechargez la page et réessayez");
    }

    /** Filet de sécurité : toute erreur imprévue devient un 500 sans exposer de détail interne. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Erreur inattendue", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne", "Une erreur inattendue est survenue");
    }

    /** Erreurs de @Valid : on liste chaque champ invalide dans "detail" et dans "errors". */
    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        String detail = errors.entrySet().stream()
                .map(entry -> entry.getKey() + " : " + entry.getValue())
                .reduce((a, b) -> a + ", " + b)
                .orElse("Requête invalide");

        ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "Données invalides", detail);
        body.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
