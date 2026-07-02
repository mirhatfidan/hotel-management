-- Soft delete: rows are marked as deleted (deleted_at) instead of being physically removed.
-- Every query for these entities filters "deleted_at IS NULL" (Hibernate @SQLRestriction),
-- so the guest filter/sort indexes are recreated as PARTIAL indexes to stay effective
-- under that extra predicate.

ALTER TABLE hotels ADD COLUMN deleted_at TIMESTAMP;
ALTER TABLE guests ADD COLUMN deleted_at TIMESTAMP;

DROP INDEX idx_guests_hotel_id;
DROP INDEX idx_guests_voucher_number;
DROP INDEX idx_guests_last_name;
DROP INDEX idx_guests_check_in_date;
DROP INDEX idx_guests_check_out_date;

CREATE INDEX idx_guests_hotel_id       ON guests (hotel_id)         WHERE deleted_at IS NULL;
CREATE INDEX idx_guests_voucher_number ON guests (voucher_number)   WHERE deleted_at IS NULL;
CREATE INDEX idx_guests_last_name      ON guests (lower(last_name)) WHERE deleted_at IS NULL;
CREATE INDEX idx_guests_check_in_date  ON guests (check_in_date)    WHERE deleted_at IS NULL;
CREATE INDEX idx_guests_check_out_date ON guests (check_out_date)   WHERE deleted_at IS NULL;
