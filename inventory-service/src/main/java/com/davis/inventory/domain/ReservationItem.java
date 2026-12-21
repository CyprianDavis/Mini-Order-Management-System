
package com.davis.inventory.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "reservation_item")
public class ReservationItem {

    @EmbeddedId
    private ReservationItemId id;

    // Maps reservation_id from the composite primary key.
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("reservationId")
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    // Maps product_id from the composite primary key.
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productId")
    @JoinColumn(name = "product_id", nullable = false)
    private StockItem stockItem;

    @Column(name = "quantity", nullable = false)
    private int quantity;



    public ReservationItem(Reservation reservation,
                           StockItem stockItem,
                           int quantity) {

        this.id = new ReservationItemId(
                reservation.getId(),
                stockItem.getProductId()
        );

        this.reservation = reservation;
        this.stockItem = stockItem;
        this.quantity = quantity;
    }
}
