CREATE TABLE stock_item (
    product_id         UUID PRIMARY KEY,

    on_hand_quantity   INTEGER NOT NULL DEFAULT 0,
    reserved_quantity  INTEGER NOT NULL DEFAULT 0,

    available_quantity INTEGER
        GENERATED ALWAYS AS (
            on_hand_quantity - reserved_quantity
        ) STORED,

    version            BIGINT NOT NULL DEFAULT 0,

    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_stock_on_hand_nonnegative
        CHECK (on_hand_quantity >= 0),

    CONSTRAINT ck_stock_reserved_nonnegative
        CHECK (reserved_quantity >= 0),

    CONSTRAINT ck_stock_reserved_le_on_hand
        CHECK (reserved_quantity <= on_hand_quantity)
);

CREATE TABLE reservation (
    id              UUID PRIMARY KEY,

    order_id        UUID NOT NULL UNIQUE,

    status          VARCHAR(16) NOT NULL,

    expires_at      TIMESTAMPTZ,

    failure_reason  TEXT,

    version         BIGINT NOT NULL DEFAULT 0,

    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_reservation_status
        CHECK (status IN (
            'ACTIVE',
            'COMMITTED',
            'RELEASED',
            'REJECTED'
        )),

    CONSTRAINT ck_active_reservation_expiry
        CHECK (status <> 'ACTIVE' OR expires_at IS NOT NULL)
);

CREATE INDEX ix_reservation_active_expiry ON reservation (expires_at) WHERE status = 'ACTIVE';
CREATE TABLE reservation_item (
  reservation_id UUID NOT NULL REFERENCES reservation(id),
  product_id     UUID NOT NULL,
  quantity       INTEGER NOT NULL CHECK (quantity > 0),
  PRIMARY KEY (reservation_id, product_id)
);

CREATE TABLE reservation_item (
    reservation_id UUID NOT NULL,
    product_id     UUID NOT NULL,
    quantity       INTEGER NOT NULL,

    PRIMARY KEY (reservation_id, product_id),

    CONSTRAINT fk_reservation_item_reservation
        FOREIGN KEY (reservation_id)
        REFERENCES reservation(id),

    CONSTRAINT fk_reservation_item_stock
        FOREIGN KEY (product_id)
        REFERENCES stock_item(product_id),

    CONSTRAINT ck_reservation_item_quantity
        CHECK (quantity > 0)
);

CREATE INDEX ix_reservation_item_product
    ON reservation_item (product_id);

CREATE TABLE inventory_movement (
    id              UUID PRIMARY KEY,

    event_id        UUID NOT NULL UNIQUE,

    product_id      UUID NOT NULL,

    reservation_id  UUID,

    movement_type   VARCHAR(16) NOT NULL,

    on_hand_delta   INTEGER NOT NULL DEFAULT 0,
    reserved_delta  INTEGER NOT NULL DEFAULT 0,

    reason          TEXT,

    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_movement_stock
        FOREIGN KEY (product_id)
        REFERENCES stock_item(product_id),

    CONSTRAINT fk_movement_reservation
        FOREIGN KEY (reservation_id)
        REFERENCES reservation(id),

    CONSTRAINT ck_movement_type
        CHECK (movement_type IN (
            'RECEIPT',
            'RESERVE',
            'RELEASE',
            'COMMIT',
            'ADJUSTMENT',
            'RETURN'
        )),

    CONSTRAINT ck_movement_nonzero
        CHECK (on_hand_delta <> 0 OR reserved_delta <> 0)
);

CREATE INDEX ix_inventory_movement_product_date
    ON inventory_movement (product_id, created_at DESC);

CREATE INDEX ix_inventory_movement_reservation
    ON inventory_movement (reservation_id);


