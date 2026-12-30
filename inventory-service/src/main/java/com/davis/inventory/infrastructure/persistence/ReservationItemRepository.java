package com.davis.inventory.infrastructure.persistence;

import com.davis.inventory.domain.ReservationItem;
import com.davis.inventory.domain.ReservationItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReservationItemRepository
        extends JpaRepository<ReservationItem, ReservationItemId> {

    List<ReservationItem> findByReservationId(UUID reservationId);

}