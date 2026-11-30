package com.pipeline.productservice.exception;

/**
 * Exception métier : la ressource demandée n'existe pas.
 * Traduite en HTTP 404 par {@link GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Object id) {
        super(resourceName + " introuvable : " + id);
    }
}
