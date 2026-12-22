package com.davis.inventory.infrastructure.client;





import com.davis.inventory.api.exception.ProductCatalogUnavailableException;
import com.davis.inventory.api.exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProductCatalogClient {

    private final ProductCatalogHttpClient productCatalogHttpClient;

    public void validateProductExists(UUID productId) {

        try {
            productCatalogHttpClient.getProductById(productId);

        } catch (HttpClientErrorException.NotFound exception) {

            throw new ProductNotFoundException(productId);

        } catch (RestClientException exception) {

            throw new ProductCatalogUnavailableException(
                    "Unable to communicate with Product Catalog Service."
            );
        }
    }
}

