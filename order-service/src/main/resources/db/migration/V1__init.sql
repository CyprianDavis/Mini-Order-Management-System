CREATE TABLE customer_order (
  id                  UUID PRIMARY KEY,
  customer_reference  VARCHAR(64)   NOT NULL,
  status              VARCHAR(16)   NOT NULL CHECK (status IN ('PENDING','CONFIRMED','REJECTED','CANCELLED')),
  rejection_reason    VARCHAR(32),
  total_amount        NUMERIC(19,2) NOT NULL,
  currency            CHAR(3)       NOT NULL,
  reservation_id      UUID UNIQUE,
  idempotency_key     VARCHAR(100)  NOT NULL UNIQUE,
  request_hash        CHAR(64)      NOT NULL,
  processing_attempts INTEGER       NOT NULL DEFAULT 0,
  version             BIGINT        NOT NULL DEFAULT 0,
  created_at          TIMESTAMPTZ   NOT NULL,
  updated_at          TIMESTAMPTZ   NOT NULL,
  CONSTRAINT ck_confirmed_has_reservation CHECK (status <> 'CONFIRMED' OR reservation_id IS NOT NULL)
);
CREATE INDEX ix_order_pending ON customer_order (updated_at) WHERE status = 'PENDING';
CREATE TABLE order_item (
  id                  UUID PRIMARY KEY,
  order_id            UUID NOT NULL REFERENCES customer_order(id),
  product_id          UUID NOT NULL,
  sku_snapshot        VARCHAR(64)   NOT NULL,
  name_snapshot       VARCHAR(200)  NOT NULL,
  unit_price_snapshot NUMERIC(19,2) NOT NULL,
  quantity            INTEGER       NOT NULL CHECK (quantity > 0),
  line_total          NUMERIC(19,2) NOT NULL,
  UNIQUE (order_id, product_id)
);
CREATE TABLE outbox_event (
  id           UUID PRIMARY KEY,
  aggregate_id UUID NOT NULL,
  event_type   VARCHAR(40) NOT NULL,
  routing_key  VARCHAR(60) NOT NULL,
  payload      JSONB NOT NULL,
  traceparent  VARCHAR(55),
  attempts     INTEGER NOT NULL DEFAULT 0,
  created_at   TIMESTAMPTZ NOT NULL,
  published_at TIMESTAMPTZ
);
CREATE INDEX ix_outbox_unpublished ON outbox_event (created_at) WHERE published_at IS NULL;
