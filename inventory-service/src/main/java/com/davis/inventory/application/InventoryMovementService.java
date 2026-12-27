
package com.davis.inventory.application;

import com.davis.inventory.api.dto.response.InventoryMovementResponse;
import com.davis.inventory.api.exception.InventoryMovementNotFoundException;
import com.davis.inventory.domain.InventoryMovement;
import com.davis.inventory.infrastructure.persistence.InventoryMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryMovementService {

    private final InventoryMovementRepository inventoryMovementRepository;

    /**
     * Retrieves all inventory movements with optional text search.
     */
    public Page<InventoryMovementResponse> findAll(
            String search,
            Pageable pageable
    ) {

        Page<InventoryMovement> movements;

        if (search == null || search.isBlank()) {
            movements = inventoryMovementRepository.findAll(pageable);
        } else {
            movements = inventoryMovementRepository.search(
                    search.trim(),
                    pageable
            );
        }

        return movements.map(this::mapToResponse);
    }

    /**
     * Retrieves an inventory movement by its ID.
     */
    public InventoryMovementResponse findById(UUID movementId) {

        InventoryMovement movement = inventoryMovementRepository
                .findById(movementId)
                .orElseThrow(() ->
                        new InventoryMovementNotFoundException(movementId)
                );

        return mapToResponse(movement);
    }

    /**
     * Maps an InventoryMovement entity to its response DTO.
     */
    private InventoryMovementResponse mapToResponse(
            InventoryMovement movement
    ) {

        return new InventoryMovementResponse(
                movement.getId(),
                movement.getEventId(),
                movement.getStockItem().getProductId(),
                movement.getReservation() != null
                        ? movement.getReservation().getId()
                        : null,
                movement.getMovementType(),
                movement.getOnHandDelta(),
                movement.getReservedDelta(),
                movement.getReason(),
                movement.getCreatedAt()
        );
    }
}
