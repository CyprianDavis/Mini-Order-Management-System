package com.davis.inventory.api.exception;



import java.util.UUID;

public class InventoryMovementNotFoundException extends RuntimeException {

    public InventoryMovementNotFoundException(UUID movementId) {
        super("Inventory movement not found with ID: " + movementId);
    }
}