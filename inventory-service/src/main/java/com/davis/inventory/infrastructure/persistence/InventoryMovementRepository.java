package com.davis.inventory.infrastructure.persistence;

import com.davis.inventory.domain.InventoryMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovement, UUID> {

    Optional<InventoryMovement> findByEventId(UUID eventId);

    boolean existsByEventId(UUID eventId);
}