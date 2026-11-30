package com.pipeline.orderservice.exception;

/** Commande ou produit inexistant. Traduite en HTTP 404 par {@link GlobalExceptionHandler}. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Object id) {
        super(resourceName + " introuvable : " + id);
    }
}
