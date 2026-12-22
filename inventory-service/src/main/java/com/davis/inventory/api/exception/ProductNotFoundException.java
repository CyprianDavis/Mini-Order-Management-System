package com.davis.inventory.api.exception;



import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(UUID productId) {
        super("Product not found in Product Catalog: " + productId);
    }
}