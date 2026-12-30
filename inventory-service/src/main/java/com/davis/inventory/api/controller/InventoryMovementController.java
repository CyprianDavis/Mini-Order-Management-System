package com.davis.inventory.api.controller;




import com.davis.common.web.ApiResponse;
import com.davis.inventory.api.dto.response.InventoryMovementResponse;
import com.davis.inventory.application.InventoryMovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory/movements")
@RequiredArgsConstructor
@Tag(name = "Inventory Movements", description = "Inventory movement history and audit records")
public class InventoryMovementController {

    private final InventoryMovementService inventoryMovementService;

    /**
     * Retrieves all inventory movements with optional text search.
     */
    @GetMapping
    @Operation(
            summary = "Retrieve inventory movements",
            description = "Retrieves paginated inventory movements with optional text search."
    )
    public ResponseEntity<ApiResponse<Page<InventoryMovementResponse>>> findAll(

            @Parameter(description = "Search by reason, movement type, or event ID")
            @RequestParam(required = false) String search,

            @PageableDefault(size = 10, sort = "createdAt")
            Pageable pageable

    ) {

        Page<InventoryMovementResponse> movements =
                inventoryMovementService.findAll(search, pageable);

        return ResponseEntity.ok(
                ApiResponse.success(movements)
        );
    }

    /**
     * Retrieves an inventory movement by its ID.
     */
    @GetMapping("/{movementId}")
    @Operation(
            summary = "Retrieve inventory movement by ID",
            description = "Retrieves a specific inventory movement using its unique identifier."
    )
    public ResponseEntity<ApiResponse<InventoryMovementResponse>> findById(
            @PathVariable UUID movementId
    ) {

        InventoryMovementResponse movement =
                inventoryMovementService.findById(movementId);

        return ResponseEntity.ok(
                ApiResponse.success(movement)
        );
    }
}

