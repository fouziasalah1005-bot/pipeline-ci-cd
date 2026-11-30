package com.pipeline.orderservice.exception;

/** Le product-service est injoignable (arrêté, timeout, erreur 5xx). Traduite en HTTP 503. */
public class ProductServiceUnavailableException extends RuntimeException {

    public ProductServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
