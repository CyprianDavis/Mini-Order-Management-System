package com.davis.inventory.api.controller;




import com.davis.inventory.api.dto.request.StockAdjustmentRequest;
import com.davis.inventory.api.dto.request.StockReceiptRequest;
import com.davis.inventory.api.dto.response.StockItemResponse;
import com.davis.inventory.api.exception.ProductStockNotFoundException;
import com.davis.inventory.application.InventoryService;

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
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Tag(
        name = "Inventory Management",
        description = "APIs for receiving, adjusting and retrieving inventory stock"
)
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    @Operation(
            summary = "List inventory stock",
            description = """
                    Retrieves a paginated list of inventory stock records.
                    Supports pagination and sorting.
                    """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Inventory records retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid pagination or sorting parameters",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponse<Page<StockItemResponse>>> listInventory(

            @Parameter(description = "Page number (zero-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of records per page", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(
                    description = "Sort field and direction. Example: updatedAt,desc"
            )
            @RequestParam(defaultValue = "updatedAt,desc") String sort
    ) {
        Pageable pageable = PageRequest.of(page, size, parseSort(sort));

        Page<StockItemResponse> inventory =
                inventoryService.findAll(pageable);

        return ResponseEntity.ok(
                ApiResponse.success(inventory)
        );
    }

    @GetMapping("/{productId}")
    @Operation(
            summary = "Get stock by product ID",
            description = "Retrieves inventory stock information for a specific product."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Stock retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Stock record not found",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponse<StockItemResponse>> getStockByProductId(

            @Parameter(
                    description = "Unique product UUID",
                    required = true,
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            @PathVariable UUID productId
    ) {
        StockItemResponse stockItem = inventoryService
                .findByProductId(productId)
                .orElseThrow(() ->
                        new ProductStockNotFoundException(productId));

        return ResponseEntity.ok(
                ApiResponse.success("Stock retrieved successfully", stockItem)
        );
    }

    @PostMapping("/receipts")
    @Operation(
            summary = "Receive stock",
            description = """
                    Records a stock receipt for a product.
                    Creates a stock record if one does not already exist.
                    Uses the event ID to identify duplicate receipt operations.
                    """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Stock received successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid stock receipt details",
                    content = @Content
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Conflicting inventory event",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponse<StockItemResponse>> receiveStock(

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Stock receipt details",
                    required = true
            )
            @Valid @RequestBody StockReceiptRequest request
    ) {
        StockItemResponse stockItem =
                inventoryService.receiveStock(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Stock received successfully",
                        stockItem
                ));
    }

    @PostMapping("/adjustments")
    @Operation(
            summary = "Adjust stock quantity",
            description = """
                    Adjusts the physical stock quantity of a product.
                    Positive quantityDelta increases stock.
                    Negative quantityDelta decreases stock.
                    The adjustment cannot reduce on-hand stock below reserved stock.
                    """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Stock adjusted successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid stock adjustment details",
                    content = @Content
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Stock record not found",
                    content = @Content
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Stock adjustment cannot be applied",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponse<StockItemResponse>> adjustStock(

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Stock adjustment details",
                    required = true
            )
            @Valid @RequestBody StockAdjustmentRequest request
    ) {
        StockItemResponse stockItem =
                inventoryService.adjustStock(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Stock adjusted successfully",
                        stockItem
                )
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

