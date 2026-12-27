package com.davis.inventory.infrastructure.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.UUID;

/**
 * HTTP interface for communicating with the Product Catalog Service.
 * Uses Spring HTTP Service Clients to declare REST endpoints as Java methods.
 * The base URL is configured when creating the HTTP client bean.
 */
@HttpExchange("/api/v1/products")
public interface ProductCatalogHttpClient {

    /**
     * Retrieves a product from the Product Catalog Service using its ID.
     *
     * @param productId unique identifier of the product to retrieve
     *
     * @throws org.springframework.web.client.HttpClientErrorException.NotFound
     *         if the product does not exist (HTTP 404)
     * @throws org.springframework.web.client.RestClientException
     *         if an HTTP communication error occurs
     */
    @GetExchange("/{productId}")
    void getProductById(@PathVariable UUID productId);
}