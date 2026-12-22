package com.davis.inventory.api.exception;

public class DuplicateInventoryEventException extends RuntimeException {

    public DuplicateInventoryEventException(String message) {
        super(message);
    }
}