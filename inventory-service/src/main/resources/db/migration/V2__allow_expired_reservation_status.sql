ALTER TABLE reservation
    DROP CONSTRAINT IF EXISTS ck_reservation_status;

ALTER TABLE reservation
    ADD CONSTRAINT ck_reservation_status
    CHECK (
        status IN (
            'ACTIVE',
            'COMMITTED',
            'RELEASED',
            'REJECTED',
            'EXPIRED'
        )
    );