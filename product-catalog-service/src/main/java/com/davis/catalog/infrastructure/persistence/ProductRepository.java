package com.davis.catalog.infrastructure.persistence;

import com.davis.catalog.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCase(String sku);
    default Page<Product> findAllProducts(Pageable pageable) {
        return findAll(pageable);
    }

    @Query("""
    SELECT p FROM Product p
    WHERE (:active IS NULL OR p.active = :active)
      AND (
          LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
          OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))
          OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
      )
    """)
    Page<Product> searchProducts(
            @Param("active") Boolean active,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, UUID id);
}
