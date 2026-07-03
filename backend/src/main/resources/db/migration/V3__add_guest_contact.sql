-- Guest contact info, needed to address notifications (email / SMS).
ALTER TABLE guests ADD COLUMN email VARCHAR(255);
ALTER TABLE guests ADD COLUMN phone VARCHAR(30);
