package com.davis.inventory.application;

import com.davis.inventory.api.dto.request.CreateReservationRequest;
import com.davis.inventory.api.dto.response.ReservationItemResponse;
import com.davis.inventory.api.dto.response.ReservationResponse;
import com.davis.inventory.api.exception.DuplicateReservationException;
import com.davis.inventory.api.exception.StockItemNotFoundException;
import com.davis.inventory.domain.InventoryMovement;
import com.davis.inventory.domain.InventoryMovementType;
import com.davis.inventory.domain.Reservation;
import com.davis.inventory.domain.ReservationItem;
import com.davis.inventory.domain.ReservationStatus;
import com.davis.inventory.domain.StockItem;
import com.davis.inventory.infrastructure.client.ProductCatalogClient;
import com.davis.inventory.infrastructure.persistence.InventoryMovementRepository;
import com.davis.inventory.infrastructure.persistence.ReservationRepository;
import com.davis.inventory.infrastructure.persistence.StockItemRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import com.davis.inventory.infrastructure.config.ReservationProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {


    private final ReservationRepository reservationRepository;
    private final StockItemRepository stockItemRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProductCatalogClient productCatalogClient;
    private final ReservationProperties reservationProperties;

    /**
     * Reserves stock for an order.
     */
    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {

        // An order should only have one reservation.
        if (reservationRepository.existsByOrderId(request.orderId())) {
            throw new DuplicateReservationException(
                    "A reservation already exists for order: " + request.orderId()
            );
        }

        // Prevent duplicate products in the same reservation.
        Set<UUID> productIds = new HashSet<>();

        request.items().forEach(item -> {
            if (!productIds.add(item.productId())) {
                throw new IllegalArgumentException(
                        "Duplicate product in reservation: " + item.productId()
                );
            }
        });

        // Sort product IDs to reduce the likelihood of deadlocks
        // when multiple reservations update the same stock records.
        var sortedItems = request.items().stream()
                .sorted((a, b) -> a.productId().compareTo(b.productId()))
                .toList();

        Reservation reservation = new Reservation();
        reservation.setOrderId(request.orderId());
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.setExpiresAt(
                OffsetDateTime.now().plusDays(reservationProperties.getExpiryDays())
        );



        // Persist first so the generated reservation ID is available
        // when constructing ReservationItem IDs.
        reservation = reservationRepository.saveAndFlush(reservation);

        List<InventoryMovement> movements = new ArrayList<>();

        for (var item : sortedItems) {

            // Validate that the product exists in Product Catalog.
            productCatalogClient.validateProductExists(item.productId());

            // Find the corresponding stock record.
            StockItem stockItem = stockItemRepository.findById(item.productId())
                    .orElseThrow(() -> new StockItemNotFoundException(
                            "Stock record not found for product: " + item.productId()
                    ));

            // Atomically reserve the requested quantity.
            int updatedRows = stockItemRepository.reserveStock(
                    item.productId(),
                    item.quantity()
            );

            if (updatedRows == 0) {
                throw new IllegalStateException(
                        "Insufficient available stock for product: " + item.productId()
                );
            }

            // Create reservation item.
            ReservationItem reservationItem = new ReservationItem(
                    reservation,
                    stockItem,
                    item.quantity()
            );

            reservation.addItem(reservationItem);

            // Record the stock movement.
            InventoryMovement movement = InventoryMovement.builder()
                    .eventId(UUID.randomUUID())
                    .stockItem(stockItem)
                    .reservation(reservation)
                    .movementType(InventoryMovementType.RESERVE)
                    .onHandDelta(0)
                    .reservedDelta(item.quantity())
                    .reason("Stock reserved for order " + reservation.getOrderId())
                    .build();

            movements.add(movement);
        }

        reservationRepository.save(reservation);
        inventoryMovementRepository.saveAll(movements);

        return mapToResponse(reservation);
    }

    /**
     * Releases an active reservation.
     */
    @Transactional
    public ReservationResponse releaseReservation(UUID reservationId) {

        Reservation reservation = reservationRepository
                .findByIdForUpdate(reservationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reservation not found: " + reservationId
                ));
        validateActiveReservation(reservation);

        List<InventoryMovement> movements = new ArrayList<>();

        for (ReservationItem item : reservation.getItems()) {

            UUID productId = item.getStockItem().getProductId();
            int quantity = item.getQuantity();

            int updatedRows = stockItemRepository.releaseReservedStock(
                    productId,
                    quantity
            );

            if (updatedRows == 0) {
                throw new IllegalStateException(
                        "Unable to release reserved stock for product: " + productId
                );
            }

            InventoryMovement movement = InventoryMovement.builder()
                    .eventId(UUID.randomUUID())
                    .stockItem(item.getStockItem())
                    .reservation(reservation)
                    .movementType(InventoryMovementType.RELEASE)
                    .onHandDelta(0)
                    .reservedDelta(-quantity)
                    .reason("Reservation released for order " + reservation.getOrderId())
                    .build();

            movements.add(movement);
        }

        reservation.setStatus(ReservationStatus.RELEASED);

        inventoryMovementRepository.saveAll(movements);
        reservationRepository.save(reservation);

        return mapToResponse(reservation);
    }

    /**
     * Commits an active reservation.
     */
    @Transactional
    public ReservationResponse commitReservation(UUID reservationId) {

        Reservation reservation = reservationRepository
                .findByIdForUpdate(reservationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reservation not found: " + reservationId
                ));


        validateActiveReservation(reservation);

        List<InventoryMovement> movements = new ArrayList<>();

        for (ReservationItem item : reservation.getItems()) {

            UUID productId = item.getStockItem().getProductId();
            int quantity = item.getQuantity();

            int updatedRows = stockItemRepository.commitReservedStock(
                    productId,
                    quantity
            );

            if (updatedRows == 0) {
                throw new IllegalStateException(
                        "Unable to commit reserved stock for product: " + productId
                );
            }

            InventoryMovement movement = InventoryMovement.builder()
                    .eventId(UUID.randomUUID())
                    .stockItem(item.getStockItem())
                    .reservation(reservation)
                    .movementType(InventoryMovementType.COMMIT)
                    .onHandDelta(-quantity)
                    .reservedDelta(-quantity)
                    .reason("Reservation committed for order " + reservation.getOrderId())
                    .build();

            movements.add(movement);
        }

        reservation.setStatus(ReservationStatus.COMMITTED);

        inventoryMovementRepository.saveAll(movements);
        reservationRepository.save(reservation);

        return mapToResponse(reservation);
    }


    @Transactional
    public void expireReservation(UUID reservationId) {

        // Obtain a database lock before processing the reservation.
        Reservation reservation = reservationRepository
                .findByIdForUpdate(reservationId)
                .orElse(null);

        // Reservation may have been deleted or may no longer exist.
        if (reservation == null) {
            return;
        }

        // Only active reservations can expire.
        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            return;
        }

        OffsetDateTime now = OffsetDateTime.now();

        // Ensure the reservation's expiry time has actually passed.
        if (reservation.getExpiresAt() == null ||
                reservation.getExpiresAt().isAfter(now)) {
            return;
        }

        List<InventoryMovement> movements = new ArrayList<>();

        // Release the reserved stock for every item in the reservation.
        for (ReservationItem item : reservation.getItems()) {

            int updatedRows = stockItemRepository.releaseReservedStock(
                    item.getStockItem().getProductId(),
                    item.getQuantity()
            );

            // Abort the transaction if stock could not be released.
            if (updatedRows == 0) {
                throw new IllegalStateException(
                        "Unable to release reserved stock for product: "
                                + item.getStockItem().getProductId()
                );
            }

            // Record the stock release in the inventory movement history.
            InventoryMovement movement = InventoryMovement.builder()
                    .eventId(UUID.randomUUID())
                    .stockItem(item.getStockItem())
                    .reservation(reservation)
                    .movementType(InventoryMovementType.RELEASE)
                    .onHandDelta(0)
                    .reservedDelta(-item.getQuantity())
                    .reason("Stock released automatically because reservation expired")
                    .build();

            movements.add(movement);
        }

        // Update the reservation's status after processing all items.
        reservation.setStatus(ReservationStatus.EXPIRED);

        // Persist all inventory movement records.
        inventoryMovementRepository.saveAll(movements);

        // Persist the updated reservation status.
        reservationRepository.save(reservation);
    }







    private Reservation findReservation(UUID reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reservation not found: " + reservationId
                ));
    }

    private void validateActiveReservation(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Reservation is not active. Current status: "
                            + reservation.getStatus()
            );
        }
    }

    private ReservationResponse mapToResponse(Reservation reservation) {

        List<ReservationItemResponse> items = reservation.getItems()
                .stream()
                .map(item -> new ReservationItemResponse(
                        item.getStockItem().getProductId(),
                        item.getQuantity()
                ))
                .toList();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getStatus(),
                reservation.getFailureReason(),
                reservation.getExpiresAt(),
                reservation.getVersion(),
                items,
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );



    }
}