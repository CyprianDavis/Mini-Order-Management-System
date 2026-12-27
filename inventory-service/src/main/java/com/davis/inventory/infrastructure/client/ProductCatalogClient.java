package com.davis.inventory.infrastructure.client;

import com.davis.inventory.api.exception.ProductCatalogUnavailableException;
import com.davis.inventory.api.exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

/**
 * Handles communication between the Inventory Service
 * and the Product Catalog Service.
 *
 * Provides methods for validating product information
 * through the Product Catalog HTTP client.
 */
@Component
@RequiredArgsConstructor
public class ProductCatalogClient {

    // HTTP client used to send requests to the Product Catalog Service.
    private final ProductCatalogHttpClient productCatalogHttpClient;

    /**
     * Checks whether a product exists in the Product Catalog Service.
     *
     * Sends an HTTP GET request using the product ID.
     *
     * @param productId unique identifier of the product to validate
     *
     * @throws ProductNotFoundException if the Product Catalog Service
     *                                  returns HTTP 404
     * @throws ProductCatalogUnavailableException if communication
     *                                            with the service fails
     */
    public void validateProductExists(UUID productId) {

        try {
            // Request the product from the Product Catalog Service.
            // A successful response means the product exists.
            productCatalogHttpClient.getProductById(productId);

        } catch (HttpClientErrorException.NotFound exception) {

            // Convert the remote HTTP 404 response into a
            // domain-specific exception handled by Inventory Service.
            throw new ProductNotFoundException(productId);

        } catch (RestClientException exception) {

            // Handle communication failures, such as connection errors
            // or service unavailability.
            throw new ProductCatalogUnavailableException(
                    "Unable to communicate with Product Catalog Service."
            );
        }
    }
}