package com.davis.inventory.application;




import com.davis.inventory.api.dto.request.StockAdjustmentRequest;
import com.davis.inventory.api.dto.request.StockReceiptRequest;
import com.davis.inventory.api.dto.response.StockItemResponse;
import com.davis.inventory.api.exception.DuplicateInventoryEventException;
import com.davis.inventory.api.exception.InsufficientStockException;
import com.davis.inventory.api.exception.ProductStockNotFoundException;
import com.davis.inventory.domain.InventoryMovement;
import com.davis.inventory.domain.InventoryMovementType;
import com.davis.inventory.domain.StockItem;
import com.davis.inventory.infrastructure.client.ProductCatalogClient;
import com.davis.inventory.infrastructure.persistence.InventoryMovementRepository;
import com.davis.inventory.infrastructure.persistence.StockItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {

    private final StockItemRepository stockItemRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProductCatalogClient productCatalogClient;

    /**
     * Receives stock for a product.
     * Creates a stock record if one does not already exist.
     */
    @Transactional
    public StockItemResponse receiveStock(StockReceiptRequest request) {

        // 1. Check for an existing event.
        Optional<InventoryMovement> existingMovement =
                inventoryMovementRepository.findByEventId(request.eventId());

        if (existingMovement.isPresent()) {
            validateDuplicateEvent(
                    existingMovement.get(),
                    request.productId(),
                    InventoryMovementType.RECEIPT,
                    request.quantity(),
                    request.reason()
            );

            return mapToResponse(existingMovement.get().getStockItem());
        }

        // 2. Validate product existence in Product Catalog.
        productCatalogClient.validateProductExists(request.productId());

        // 3. Find existing stock or create a new stock record.
        StockItem stockItem = stockItemRepository
                .findById(request.productId())
                .orElseGet(() -> {
                    StockItem newStockItem = new StockItem();
                    newStockItem.setProductId(request.productId());
                    newStockItem.setOnHandQuantity(0);
                    newStockItem.setReservedQuantity(0);
                    return newStockItem;
                });

        // 4. Update on-hand quantity.
        stockItem.setOnHandQuantity(
                Math.addExact(
                        stockItem.getOnHandQuantity(),
                        request.quantity()
                )
        );

        stockItemRepository.saveAndFlush(stockItem);

        // 5. Record inventory movement.
        InventoryMovement movement = InventoryMovement.builder()
                .eventId(request.eventId())
                .stockItem(stockItem)
                .movementType(InventoryMovementType.RECEIPT)
                .onHandDelta(request.quantity())
                .reservedDelta(0)
                .reason(request.reason())
                .build();

        inventoryMovementRepository.saveAndFlush(movement);

        // 6. Return updated stock.
        return mapToResponse(stockItem);
    }
    /**
     * Adjusts the physical stock quantity.
     *
     * Positive quantityDelta increases stock.
     * Negative quantityDelta decreases stock.
     */
    @Transactional
    public StockItemResponse adjustStock(StockAdjustmentRequest request) {

        Optional<InventoryMovement> existingMovement =
                inventoryMovementRepository.findByEventId(request.eventId());

        if (existingMovement.isPresent()) {
            InventoryMovement movement = existingMovement.get();

            validateDuplicateEvent(
                    movement,
                    request.productId(),
                    InventoryMovementType.ADJUSTMENT,
                    request.quantityDelta(),
                    request.reason()
            );

            return stockItemRepository.findById(request.productId())
                    .map(this::mapToResponse)
                    .orElseThrow(() ->
                            new ProductStockNotFoundException(request.productId()));
        }

        StockItem stockItem = stockItemRepository.findById(request.productId())
                .orElseThrow(() ->
                        new ProductStockNotFoundException(request.productId()));

        long updatedQuantity =
                (long) stockItem.getOnHandQuantity()
                        + request.quantityDelta();

        if (updatedQuantity < stockItem.getReservedQuantity()
                || updatedQuantity > Integer.MAX_VALUE) {

            throw new InsufficientStockException(request.productId());
        }

        stockItem.setOnHandQuantity((int) updatedQuantity);

        stockItem = stockItemRepository.saveAndFlush(stockItem);

        InventoryMovement movement = new InventoryMovement();
        movement.setEventId(request.eventId());
        movement.setStockItem(stockItem);
        movement.setMovementType(InventoryMovementType.ADJUSTMENT);
        movement.setOnHandDelta(request.quantityDelta());
        movement.setReservedDelta(0);
        movement.setReason(request.reason());

        inventoryMovementRepository.saveAndFlush(movement);

        return mapToResponse(stockItem);
    }

    /**
     * Retrieves all stock records using pagination.
     */
    public Page<StockItemResponse> findAll(Pageable pageable) {

        return stockItemRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    /**
     * Retrieves stock information for a specific product.
     */
    public Optional<StockItemResponse> findByProductId(UUID productId) {

        return stockItemRepository.findById(productId)
                .map(this::mapToResponse);
    }

    /**
     * Validates whether an existing event ID belongs to the same operation.
     */
    private void validateDuplicateEvent(
            InventoryMovement movement,
            UUID productId,
            InventoryMovementType movementType,
            int quantityDelta,
            String reason) {

        boolean sameEvent =
                movement.getStockItem().getProductId().equals(productId)
                        && movement.getMovementType() == movementType
                        && movement.getOnHandDelta() == quantityDelta
                        && Objects.equals(movement.getReason(), reason);

        if (!sameEvent) {
            throw new DuplicateInventoryEventException(
                    "Event ID has already been used for a different inventory operation: "
                            + movement.getEventId()
            );
        }
    }

    /**
     * Converts a StockItem entity into a StockItemResponse DTO.
     */
    private StockItemResponse mapToResponse(StockItem stockItem) {

        return new StockItemResponse(
                stockItem.getProductId(),
                stockItem.getOnHandQuantity(),
                stockItem.getReservedQuantity(),
                stockItem.getOnHandQuantity()
                        - stockItem.getReservedQuantity(),
                stockItem.getVersion(),
                stockItem.getCreatedAt(),
                stockItem.getUpdatedAt()
        );
    }
}

