package com.pipeline.orderservice.exception;

/** Règle métier violée : quantité demandée > stock. Traduite en HTTP 409 Conflict. */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String productName, int available, int requested) {
        super("Stock insuffisant pour « " + productName + " » : "
                + available + " disponible(s), " + requested + " demandé(s)");
    }
}
