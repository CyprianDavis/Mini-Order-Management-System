CREATE TABLE product (
  id          UUID PRIMARY KEY,
  sku         VARCHAR(64)   NOT NULL,
  name        VARCHAR(200)  NOT NULL,
  description TEXT,
  unit_price  NUMERIC(19,2) NOT NULL CHECK (unit_price >= 0),
  currency    CHAR(3)       NOT NULL,
  active      BOOLEAN       NOT NULL DEFAULT TRUE,
  version     BIGINT        NOT NULL DEFAULT 0,
  created_at  TIMESTAMPTZ   NOT NULL,
  updated_at  TIMESTAMPTZ   NOT NULL
);
CREATE UNIQUE INDEX ux_product_sku ON product (upper(sku));
CREATE INDEX ix_product_created ON product (created_at DESC, id);
