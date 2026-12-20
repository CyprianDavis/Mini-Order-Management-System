CREATE TABLE stock_item (
  product_id        UUID PRIMARY KEY,
  on_hand_quantity  INTEGER NOT NULL CHECK (on_hand_quantity >= 0),
  reserved_quantity INTEGER NOT NULL DEFAULT 0 CHECK (reserved_quantity >= 0),
  updated_at        TIMESTAMPTZ NOT NULL,
  CONSTRAINT ck_reserved_le_on_hand CHECK (reserved_quantity <= on_hand_quantity)
);
CREATE TABLE reservation (
  id          UUID PRIMARY KEY,
  order_id    UUID NOT NULL UNIQUE,
  status      VARCHAR(16) NOT NULL CHECK (status IN ('ACTIVE','COMMITTED','RELEASED','REJECTED')),
  created_at  TIMESTAMPTZ NOT NULL,
  expires_at  TIMESTAMPTZ NOT NULL,
  updated_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_reservation_active_expiry ON reservation (expires_at) WHERE status = 'ACTIVE';
CREATE TABLE reservation_item (
  reservation_id UUID NOT NULL REFERENCES reservation(id),
  product_id     UUID NOT NULL,
  quantity       INTEGER NOT NULL CHECK (quantity > 0),
  PRIMARY KEY (reservation_id, product_id)
);

