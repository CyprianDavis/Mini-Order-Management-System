package com.davis.inventory.infrastructure.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * Configures HTTP clients used by the Inventory Service
 * to communicate with other microservices.
 */
@Configuration
public class HttpClientConfig {

    /**
     * Creates a load-balanced RestClient.Builder.
     *
     * @LoadBalanced enables Spring Cloud LoadBalancer to resolve
     * service names through service discovery (Eureka).
     *
     * @Scope("prototype") ensures a new builder instance is created
     * whenever this bean is requested. This avoids sharing a mutable
     * RestClient.Builder across different clients.
     */
    @Bean
    @LoadBalanced
    @Scope("prototype")
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    /**
     * Creates the HTTP client proxy for the Product Catalog Service.
     *
     * The service name "product-catalog-service" is resolved through
     * Eureka and Spring Cloud LoadBalancer instead of using a fixed IP.
     *
     * HttpServiceProxyFactory generates an implementation of
     * ProductCatalogHttpClient from its HTTP exchange annotations.
     *
     * @param builder load-balanced RestClient builder
     * @return configured ProductCatalogHttpClient proxy
     */
    @Bean
    public ProductCatalogHttpClient productCatalogHttpClient(
            @LoadBalanced RestClient.Builder builder) {

        // Configure the base URL using the Product Catalog service name.
        RestClient restClient = builder
                .baseUrl("http://product-catalog-service")
                .build();

        // Adapt RestClient so it can be used by Spring HTTP Service Clients.
        RestClientAdapter adapter = RestClientAdapter.create(restClient);

        // Build a factory that generates HTTP client implementations.
        HttpServiceProxyFactory factory =
                HttpServiceProxyFactory
                        .builderFor(adapter)
                        .build();

        // Generate and return the implementation of the HTTP interface.
        return factory.createClient(ProductCatalogHttpClient.class);
    }
}