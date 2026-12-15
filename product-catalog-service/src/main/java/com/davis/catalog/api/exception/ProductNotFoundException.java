package com.davis.catalog.api.exception;

import com.davis.catalog.domain.Product;

public class ProductNotFoundException extends RuntimeException{
    public ProductNotFoundException(String message) {
        super(message);
    }
}
