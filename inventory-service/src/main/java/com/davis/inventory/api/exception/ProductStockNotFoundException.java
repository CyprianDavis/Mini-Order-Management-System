package com.davis.inventory.api.exception;



import java.util.UUID;

public class ProductStockNotFoundException extends RuntimeException {

    public ProductStockNotFoundException(UUID productId) {
        super("Stock record not found for product: " + productId);
    }
}
