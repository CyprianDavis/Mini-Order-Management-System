CREATE TABLE notification (
  id                  UUID PRIMARY KEY,
  event_id            UUID NOT NULL UNIQUE,
  order_id            UUID NOT NULL,
  type                VARCHAR(32) NOT NULL,
  recipient_reference VARCHAR(64) NOT NULL,
  status              VARCHAR(16) NOT NULL,
  created_at          TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_notification_order ON notification (order_id, created_at);
