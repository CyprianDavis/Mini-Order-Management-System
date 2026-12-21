package com.davis.inventory.domain;

/**
 * Defines the types of stock movements recorded in the inventory system.
 *
 * <p>Each movement represents a change to on-hand stock, reserved stock,
 * or both.</p>
 */
public enum MovementType {

    /**
     * Records newly received stock.
     */
    RECEIPT,

    /**
     * Records stock reserved for an order.
     */
    RESERVE,

    /**
     * Records stock released from an order reservation.
     */
    RELEASE,

    /**
     * Records stock deducted after an order is confirmed.
     */
    COMMIT,

    /**
     * Records a manual stock correction.
     */
    ADJUSTMENT,

    /**
     * Records stock returned to inventory.
     */
    RETURN
}