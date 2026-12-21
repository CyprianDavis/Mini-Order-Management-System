-- =========================================================
-- STOCK ITEM
-- Stores the current stock quantities for each product.
-- One record exists per product in the inventory service.
-- =========================================================

CREATE TABLE stock_item (
    -- References the product whose stock is being tracked.
    product_id         UUID PRIMARY KEY,

    -- Total physical quantity currently held in inventory.
    on_hand_quantity   INTEGER NOT NULL DEFAULT 0,

    -- Quantity reserved for orders but not yet committed.
    reserved_quantity  INTEGER NOT NULL DEFAULT 0,

    -- Automatically calculated stock available for new reservations.
    -- This value is calculated as physical stock minus reserved stock.
    available_quantity INTEGER
        GENERATED ALWAYS AS (
            on_hand_quantity - reserved_quantity
        ) STORED,

    -- Optimistic locking version used to detect concurrent updates.
    version            BIGINT NOT NULL DEFAULT 0,

    -- Timestamp when the stock record was created.
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Timestamp of the most recent stock record update.
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Prevents physical stock from becoming negative.
    CONSTRAINT ck_stock_on_hand_nonnegative
        CHECK (on_hand_quantity >= 0),

    -- Prevents reserved stock from becoming negative.
    CONSTRAINT ck_stock_reserved_nonnegative
        CHECK (reserved_quantity >= 0),

    -- Ensures reserved stock never exceeds physical stock.
    CONSTRAINT ck_stock_reserved_le_on_hand
        CHECK (reserved_quantity <= on_hand_quantity)
);


-- =========================================================
-- RESERVATION
-- Tracks stock reservation requests associated with orders.
-- Each order can have only one reservation record.
-- =========================================================

CREATE TABLE reservation (
    -- Unique identifier for the reservation.
    id              UUID PRIMARY KEY,

    -- Identifies the order requesting stock reservation.
    -- UNIQUE ensures one reservation lifecycle per order.
    order_id        UUID NOT NULL UNIQUE,

    -- Current reservation lifecycle state:
    -- ACTIVE, COMMITTED, RELEASED, or REJECTED.
    status          VARCHAR(16) NOT NULL,

    -- Expiration timestamp for an active reservation.
    -- NULL is allowed for terminal reservation states.
    expires_at      TIMESTAMPTZ,

    -- Explains why a reservation was rejected or failed.
    failure_reason  TEXT,

    -- Optimistic locking version for concurrent reservation updates.
    version         BIGINT NOT NULL DEFAULT 0,

    -- Timestamp when the reservation was created.
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Timestamp of the most recent reservation update.
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Restricts reservation status to supported lifecycle states.
    CONSTRAINT ck_reservation_status
        CHECK (status IN (
            'ACTIVE',
            'COMMITTED',
            'RELEASED',
            'REJECTED'
        )),

    -- Every active reservation must have an expiration timestamp.
    CONSTRAINT ck_active_reservation_expiry
        CHECK (status <> 'ACTIVE' OR expires_at IS NOT NULL)
);


-- Supports efficient lookup of active reservations that have expired.
-- Used by background workers responsible for releasing expired stock.
CREATE INDEX ix_reservation_active_expiry
    ON reservation (expires_at)
    WHERE status = 'ACTIVE';


-- =========================================================
-- RESERVATION ITEM
-- Stores individual products and quantities included in a reservation.
-- A reservation can contain multiple products.
-- =========================================================

CREATE TABLE reservation_item (
    -- Identifies the parent reservation.
    reservation_id UUID NOT NULL,

    -- Identifies the product being reserved.
    product_id     UUID NOT NULL,

    -- Number of units of this product requested by the reservation.
    quantity       INTEGER NOT NULL,

    -- A product can appear only once within a reservation.
    PRIMARY KEY (reservation_id, product_id),

    -- Ensures every reservation item belongs to an existing reservation.
    CONSTRAINT fk_reservation_item_reservation
        FOREIGN KEY (reservation_id)
        REFERENCES reservation(id),

    -- Ensures stock is tracked for every reserved product.
    CONSTRAINT fk_reservation_item_stock
        FOREIGN KEY (product_id)
        REFERENCES stock_item(product_id),

    -- Prevents zero or negative reservation quantities.
    CONSTRAINT ck_reservation_item_quantity
        CHECK (quantity > 0)
);


-- Supports queries that find reservations containing a particular product.
CREATE INDEX ix_reservation_item_product
    ON reservation_item (product_id);


-- =========================================================
-- INVENTORY MOVEMENT
-- Maintains an audit trail of all stock quantity changes.
-- Records receipts, reservations, releases, commits,
-- adjustments, and returns.
-- =========================================================

CREATE TABLE inventory_movement (
    -- Unique identifier for the inventory movement record.
    id              UUID PRIMARY KEY,

    -- Unique event identifier used for idempotency.
    -- Prevents the same event from being recorded more than once.
    event_id        UUID NOT NULL UNIQUE,

    -- Product whose inventory is affected by this movement.
    product_id      UUID NOT NULL,

    -- Associated reservation, if the movement relates to one.
    -- NULL is allowed for movements such as stock receipts.
    reservation_id  UUID,

    -- Describes the type of inventory movement.
    movement_type   VARCHAR(16) NOT NULL,

    -- Change in physical stock caused by this movement.
    -- Positive values increase stock; negative values decrease it.
    on_hand_delta   INTEGER NOT NULL DEFAULT 0,

    -- Change in reserved stock caused by this movement.
    -- Positive values reserve stock; negative values release it.
    reserved_delta  INTEGER NOT NULL DEFAULT 0,

    -- Optional explanation or reference for the movement.
    reason          TEXT,

    -- Timestamp when the movement was recorded.
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Ensures the movement references an existing stock record.
    CONSTRAINT fk_movement_stock
        FOREIGN KEY (product_id)
        REFERENCES stock_item(product_id),

    -- Links the movement to its reservation when applicable.
    CONSTRAINT fk_movement_reservation
        FOREIGN KEY (reservation_id)
        REFERENCES reservation(id),

    -- Restricts movement types to supported inventory operations.
    CONSTRAINT ck_movement_type
        CHECK (movement_type IN (
            'RECEIPT',
            'RESERVE',
            'RELEASE',
            'COMMIT',
            'ADJUSTMENT',
            'RETURN'
        )),

    -- Every movement must change at least one stock quantity.
    CONSTRAINT ck_movement_nonzero
        CHECK (on_hand_delta <> 0 OR reserved_delta <> 0)
);


-- Supports inventory movement history queries for a particular product.
-- Newest movements are returned first.
CREATE INDEX ix_inventory_movement_product_date
    ON inventory_movement (product_id, created_at DESC);


-- Supports retrieving all inventory movements associated with a reservation.
CREATE INDEX ix_inventory_movement_reservation
    ON inventory_movement (reservation_id);