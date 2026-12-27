package com.davis.inventory.infrastructure.persistence;

import com.davis.inventory.domain.InventoryMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing inventory movement records.
 */
public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovement, UUID>{

    /**
     * Finds a movement using its unique event identifier.
     */
    Optional<InventoryMovement> findByEventId(UUID eventId);

    /**
     * Checks whether a movement with the given event ID exists.
     */
    boolean existsByEventId(UUID eventId);

    @Query("""
            SELECT m FROM InventoryMovement m
            WHERE
                LOWER(COALESCE(m.reason, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(CAST(m.movementType AS string)) LIKE LOWER(CONCAT('%', :search, '%'))
                OR CAST(m.eventId AS string) LIKE CONCAT('%', :search, '%')
            """)
    Page<InventoryMovement> search(
            @Param("search") String search,
            Pageable pageable);
}