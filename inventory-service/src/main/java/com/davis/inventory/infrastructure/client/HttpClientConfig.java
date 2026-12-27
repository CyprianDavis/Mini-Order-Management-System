package com.davis.inventory.infrastructure.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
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
     * Provides a regular RestClient.Builder.
     *
     * @Primary makes this the default builder when a dependency
     * is requested by type without a specific qualifier.
     *
     * Eureka uses this builder for communication with its
     * registry server, without load-balancing interception.
     */
    @Bean
    @Primary
    @Scope("prototype")
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    /**
     * Provides a load-balanced RestClient.Builder.
     *
     * Spring Cloud LoadBalancer intercepts requests made
     * using this builder and resolves service names through Eureka.
     */
    @Bean
    @LoadBalanced
    @Scope("prototype")
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    /**
     * Creates the HTTP client proxy for Product Catalog Service.
     *
     * @LoadBalanced explicitly selects the load-balanced builder,
     * rather than the @Primary regular builder.
     */
    @Bean
    public ProductCatalogHttpClient productCatalogHttpClient(
            @LoadBalanced RestClient.Builder builder) {

        RestClient restClient = builder
                .baseUrl("http://product-catalog-service")
                .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);

        HttpServiceProxyFactory factory =
                HttpServiceProxyFactory
                        .builderFor(adapter)
                        .build();

        return factory.createClient(ProductCatalogHttpClient.class);
    }
}