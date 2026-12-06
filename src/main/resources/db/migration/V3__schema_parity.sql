ALTER TABLE sr_pickup_locations ADD COLUMN address_type VARCHAR(50) NULL;
ALTER TABLE sr_pickup_locations ADD COLUMN vendor_name VARCHAR(150) NULL;
ALTER TABLE sr_ndr_history ADD COLUMN proof_recording VARCHAR(500) NULL;
ALTER TABLE sr_ndr_history ADD COLUMN proof_image VARCHAR(500) NULL;
