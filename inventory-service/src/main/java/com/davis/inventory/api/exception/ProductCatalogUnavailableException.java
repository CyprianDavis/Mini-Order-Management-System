package com.davis.inventory.api.exception;



public class ProductCatalogUnavailableException extends RuntimeException {

    public ProductCatalogUnavailableException(String message) {
        super(message);
    }
}