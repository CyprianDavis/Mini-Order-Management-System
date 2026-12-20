package com.davis.catalog.application;

import com.davis.catalog.api.dto.CreateProductRequest;
import com.davis.catalog.api.dto.ProductResponse;
import com.davis.catalog.api.dto.UpdateProductRequest;
import com.davis.catalog.api.exception.DuplicateProductException;
import com.davis.catalog.api.exception.ProductNotFoundException;
import com.davis.catalog.domain.Product;
import com.davis.catalog.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
  private final   ProductRepository productRepository;

    @Transactional
    public ProductResponse saveProduct(CreateProductRequest request) {

        if (productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new DuplicateProductException(
                    "Product with SKU " + request.sku() + " already exists"
            );
        }

        Product product = Product.builder()
                .name(request.name())
                .sku(request.sku())
                .description(request.description())
                .unitPrice(request.unitPrice())
                .currency(request.currency())
                .build();

        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }

public Page<ProductResponse> findAll(Pageable pageable){
      return productRepository.findAll(pageable).map(this::mapToResponse);
}


    public Optional<ProductResponse> findById(UUID identifier) {
        return productRepository.findById(identifier)
                .map(this::mapToResponse);
    }


public Optional<ProductResponse> findBySku(String sku){
      return productRepository.findBySkuIgnoreCase(sku).map(this::mapToResponse);
}
    @Transactional
    public ProductResponse updateProduct(UUID id, UpdateProductRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id.toString()));

        if (request.sku() != null) {
            String sku = request.sku().trim();
            if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
                throw new DuplicateProductException(
                        "Product with SKU " + sku + " already exists");
            }
            product.setSku(sku);
        }

        if (request.name() != null) product.setName(request.name().trim());
        if (request.description() != null) product.setDescription(request.description());
        if (request.unitPrice() != null) product.setUnitPrice(request.unitPrice());
        if (request.currency() != null) product.setCurrency(request.currency());
        if (request.active() != null) product.setActive(request.active());

        return mapToResponse(productRepository.saveAndFlush(product));
    }


    public Page<ProductResponse> searchProducts(
            Boolean active,
            String keyword,
            Pageable pageable) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search keyword must not be blank");
        }

        return productRepository
                .searchProducts(active, keyword.trim(), pageable)
                .map(this::mapToResponse);
    }


    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .unitPrice(product.getUnitPrice())
                .currency(product.getCurrency())
                .active(product.isActive())
                .version(product.getVersion())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

}
