package com.davis.inventory.infrastructure.persistence;


import com.davis.inventory.domain.Reservation;
import com.davis.inventory.domain.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository
        extends JpaRepository<Reservation, UUID> {

    Optional<Reservation> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);

    Optional<Reservation> findByIdAndStatus(
            UUID reservationId,
            ReservationStatus status
    );
}