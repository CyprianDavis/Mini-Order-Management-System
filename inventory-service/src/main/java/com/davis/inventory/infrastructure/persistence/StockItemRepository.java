package com.davis.inventory.infrastructure.persistence;


import com.davis.inventory.domain.StockItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for managing product stock records.
 *
 * <p>Provides operations for retrieving stock information,
 * recording stock receipts, and adjusting on-hand quantities.</p>
 */
@Repository
public interface StockItemRepository extends JpaRepository<StockItem, UUID> {

    /**
     * Retrieves stock records ordered by their most recent update.
     *
     * @param pageable pagination and sorting information
     * @return page of stock records
     */
    Page<StockItem> findAllByOrderByUpdatedAtDesc(Pageable pageable);

    /**
     * Increases the on-hand quantity for an existing product.
     *
     * @param productId product identifier
     * @param quantity  quantity received
     * @return number of rows updated
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            UPDATE stock_item
            SET on_hand_quantity = on_hand_quantity + :quantity,
                version = version + 1,
                updated_at = NOW()
            WHERE product_id = :productId
            """, nativeQuery = true)
    int increaseOnHandQuantity(
            @Param("productId") UUID productId,
            @Param("quantity") int quantity
    );

    /**
     * Adjusts the on-hand quantity while ensuring that it
     * does not fall below the reserved quantity.
     *
     * @param productId     product identifier
     * @param quantityDelta signed quantity adjustment
     * @return number of rows updated
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            UPDATE stock_item
            SET on_hand_quantity = on_hand_quantity + :quantityDelta,
                version = version + 1,
                updated_at = NOW()
            WHERE product_id = :productId
              AND on_hand_quantity + :quantityDelta >= reserved_quantity
              AND on_hand_quantity + :quantityDelta >= 0
            """, nativeQuery = true)
    int adjustOnHandQuantity(
            @Param("productId") UUID productId,
            @Param("quantityDelta") int quantityDelta
    );




    /**
     * Reserves stock only when sufficient available quantity exists.
     *
     * @param productId product identifier
     * @param quantity  quantity to reserve
     * @return number of rows updated
     */
    @Modifying(flushAutomatically = true)
    @Query(value = """
        UPDATE stock_item
        SET reserved_quantity = reserved_quantity + :quantity,
            version = version + 1,
            updated_at = NOW()
        WHERE product_id = :productId
          AND on_hand_quantity - reserved_quantity >= :quantity
        """, nativeQuery = true)
    int reserveStock(
            @Param("productId") UUID productId,
            @Param("quantity") int quantity
    );


    /**
     * Releases previously reserved stock.
     *
     * @param productId product identifier
     * @param quantity  quantity to release
     * @return number of rows updated
     */
    @Modifying(flushAutomatically = true)
    @Query(value = """
        UPDATE stock_item
        SET reserved_quantity = reserved_quantity - :quantity,
            version = version + 1,
            updated_at = NOW()
        WHERE product_id = :productId
          AND reserved_quantity >= :quantity
        """, nativeQuery = true)
    int releaseReservedStock(
            @Param("productId") UUID productId,
            @Param("quantity") int quantity
    );


    /**
     * Commits a reservation by reducing both on-hand
     * and reserved quantities.
     *
     * @param productId product identifier
     * @param quantity  quantity to commit
     * @return number of rows updated
     */
    @Modifying(flushAutomatically = true)
    @Query(value = """
        UPDATE stock_item
        SET on_hand_quantity = on_hand_quantity - :quantity,
            reserved_quantity = reserved_quantity - :quantity,
            version = version + 1,
            updated_at = NOW()
        WHERE product_id = :productId
          AND on_hand_quantity >= :quantity
          AND reserved_quantity >= :quantity
        """, nativeQuery = true)
    int commitReservedStock(
            @Param("productId") UUID productId,
            @Param("quantity") int quantity
    );
}