
package com.davis.catalog.api.controller;

import com.davis.catalog.api.dto.CreateProductRequest;
import com.davis.catalog.api.dto.ProductResponse;
import com.davis.catalog.api.dto.UpdateProductRequest;
import com.davis.catalog.api.exception.ProductNotFoundException;
import com.davis.catalog.application.ProductService;
import com.davis.common.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(
        name = "Product Catalog",
        description = "APIs for creating, retrieving, searching and updating products"
)
public class ProductCatalog {

    private final ProductService productService;

    @GetMapping
    @Operation(
            summary = "List and search products",
            description = """
                    Retrieves a paginated list of products.
                    Supports optional keyword search, active status filtering,
                    pagination and sorting.
                    """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Products retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid pagination or sorting parameters",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> listProducts(

            @Parameter(description = "Search by product name, SKU or description")
            @RequestParam(value = "query", required = false) String q,

            @Parameter(description = "Filter by active status")
            @RequestParam(required = false) Boolean active,

            @Parameter(description = "Page number (zero-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of products per page", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Sort field and direction. Example: name,asc")
            @RequestParam(defaultValue = "name,asc") String sort
    ) {
        Pageable pageable = PageRequest.of(page, size, parseSort(sort));

        Page<ProductResponse> products = (q == null || q.isBlank())
                ? productService.findAll(pageable)
                : productService.searchProducts(active, q, pageable);

        return ResponseEntity.ok(ApiResponse.success(products));
    }

    @GetMapping("/{identifier}")
    @Operation(
            summary = "Get product by ID",
            description = "Retrieves a product using its unique UUID."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Product retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Product not found",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(

            @Parameter(
                    description = "Unique product UUID",
                    required = true,
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            @PathVariable UUID identifier
    ) {
        ProductResponse product = productService.findById(identifier)
                .orElseThrow(() -> new ProductNotFoundException(identifier.toString()));

        return ResponseEntity.ok(
                ApiResponse.success("Product retrieved successfully",product)

        );
    }

    @GetMapping("/sku/{sku}")
    @Operation(
            summary = "Get product by SKU",
            description = "Retrieves a product using its Stock Keeping Unit (SKU)."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Product retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Product not found",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponse<ProductResponse>> getBySku(

            @Parameter(
                    description = "Product SKU",
                    required = true,
                    example = "LAPTOP-001"
            )
            @PathVariable String sku
    ) {
        ProductResponse product = productService.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));

        return ResponseEntity.ok(
                ApiResponse.success("Product retrieved successfully",product)
        );
    }

    @PostMapping
    @Operation(
            summary = "Create a product",
            description = "Creates a new product in the catalog."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Product created successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid product details",
                    content = @Content
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Product SKU already exists",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Product details to create",
                    required = true
            )
            @Valid @RequestBody CreateProductRequest request
    ) {
        ProductResponse product = productService.saveProduct(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully",product));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a product",
            description = "Updates an existing product using its UUID."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Product updated successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid product details",
                    content = @Content
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Product not found",
                    content = @Content
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Product SKU already exists",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(

            @Parameter(
                    description = "UUID of the product to update",
                    required = true
            )
            @PathVariable UUID id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated product details",
                    required = true
            )
            @Valid @RequestBody UpdateProductRequest request
    ) {
        ProductResponse product = productService.updateProduct(id, request);

        return ResponseEntity.ok(
                ApiResponse.success("Product updated successfully",product)
        );
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");

        String property = parts[0].trim();
        Sort.Direction direction = parts.length > 1
                ? Sort.Direction.fromString(parts[1].trim())
                : Sort.Direction.ASC;

        return Sort.by(direction, property);
    }
}
