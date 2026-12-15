package com.davis.catalog.application;

import com.davis.catalog.api.dto.CreateProductRequest;
import com.davis.catalog.api.dto.ProductResponse;
import com.davis.catalog.api.dto.UpdateProductRequest;
import com.davis.catalog.api.exception.ProductNotFoundException;
import com.davis.catalog.domain.Product;
import com.davis.catalog.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
  private final   ProductRepository productRepository;

  @Transactional
  public Product saveProduct(CreateProductRequest request){
      Product product = Product.builder()
              .name(request.name())
              .sku(request.sku())
              .description(request.description())
              .unitPrice(request.unitPrice())
              .currency(request.currency())
              .build();
      return productRepository.save(product);
  }

public Page<ProductResponse> findAll(Pageable pageable){
      return productRepository.findAll(pageable).map(this::mapToResponse);
}

public Optional<Product> findBySku(String sku){
      return productRepository.findBySkuIgnoreCase(sku);
}

public Product updateProduct(UpdateProductRequest request){
    Product product = productRepository.findBySkuIgnoreCase(request.sku())
            .orElseThrow(() -> new ProductNotFoundException("Product Not Found"+ request.sku()));

    product.update(
            request.name(),
            request.sku(),
            request.description(),
            request.unitPrice(),
            request.currency(),
            request.active()
    );

    return productRepository.save(product);
}
@Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(
            boolean active,
            String keyword,
            Pageable pageable) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search keyword must not be blank");
        }

        return productRepository
                .searchByActiveAndKeyword(active, keyword.trim(), pageable)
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
