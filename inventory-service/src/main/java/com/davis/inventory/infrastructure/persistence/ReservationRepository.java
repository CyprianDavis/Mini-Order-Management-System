
package com.davis.inventory.infrastructure.persistence;

import com.davis.inventory.domain.Reservation;
import com.davis.inventory.domain.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository
        extends JpaRepository<Reservation, UUID> {

    // Find a reservation using its associated order ID.
    Optional<Reservation> findByOrderId(UUID orderId);

    // Check whether a reservation already exists for an order.
    boolean existsByOrderId(UUID orderId);

    // Find a reservation only if it has the specified status.
    Optional<Reservation> findByIdAndStatus(
            UUID reservationId,
            ReservationStatus status
    );

    /**
     * Retrieves IDs of reservations that are still ACTIVE
     * but whose expiry timestamps have passed.
     *
     * Results are ordered by expiry time, oldest first,
     * so reservations that expired earliest are processed first.
     */
    @Query("""
        SELECT r.id
        FROM Reservation r
        WHERE r.status = :status
          AND r.expiresAt <= :now
        ORDER BY r.expiresAt ASC
        """)
    List<UUID> findExpiredReservationIds(
            @Param("status") ReservationStatus status,
            @Param("now") OffsetDateTime now
    );

    /**
     * Retrieves and locks a reservation for exclusive processing.
     *
     * PESSIMISTIC_WRITE prevents other transactions from
     * acquiring a conflicting write lock on this reservation
     * until the current transaction completes.
     *
     * Must be called inside a transactional operation.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM Reservation r
        WHERE r.id = :reservationId
        """)
    Optional<Reservation> findByIdForUpdate(
            @Param("reservationId") UUID reservationId
    );
}
