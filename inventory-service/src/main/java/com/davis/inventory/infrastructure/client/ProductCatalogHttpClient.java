package com.davis.inventory.infrastructure.client;



import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.UUID;

@HttpExchange("/api/v1/products")
public interface ProductCatalogHttpClient {

    @GetExchange("/{productId}")
    void getProductById(@PathVariable UUID productId);
}