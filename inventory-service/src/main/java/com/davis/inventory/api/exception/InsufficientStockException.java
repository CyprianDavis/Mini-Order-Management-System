package com.davis.inventory.api.exception;


import java.util.UUID;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(UUID productId) {
        super("Stock adjustment would reduce available stock below zero for product: "
                + productId);
    }
}