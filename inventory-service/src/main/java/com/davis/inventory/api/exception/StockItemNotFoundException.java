package com.davis.inventory.api.exception;

public class StockItemNotFoundException extends RuntimeException {

    public StockItemNotFoundException(String message) {
        super(message);
    }
}