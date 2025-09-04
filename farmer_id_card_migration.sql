-- Migration script for Farmer ID Card feature
-- This script creates the necessary table structure for storing farmer ID card information

-- Create the farmer_id_cards table
CREATE TABLE IF NOT EXISTS farmer_id_cards (
    id BIGSERIAL PRIMARY KEY,
    farmer_id BIGINT NOT NULL,
    farmer_id_code VARCHAR(50) NOT NULL UNIQUE,
    pdf_file_name VARCHAR(255) NOT NULL,
    png_file_name VARCHAR(255) NOT NULL,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    generated_by VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    expires_at TIMESTAMP NULL,
    remarks TEXT,
    
    -- Add foreign key constraint
    CONSTRAINT fk_farmer_id_card_farmer 
        FOREIGN KEY (farmer_id) REFERENCES farmers(id) 
        ON DELETE CASCADE,
    
    -- Add unique constraint on farmer_id to ensure one card per farmer
    CONSTRAINT uk_farmer_id_card_farmer 
        UNIQUE (farmer_id)
);

-- Create indexes for better performance
CREATE INDEX idx_farmer_id_cards_farmer_id ON farmer_id_cards(farmer_id);
CREATE INDEX idx_farmer_id_cards_farmer_id_code ON farmer_id_cards(farmer_id_code);
CREATE INDEX idx_farmer_id_cards_status ON farmer_id_cards(status);
CREATE INDEX idx_farmer_id_cards_generated_by ON farmer_id_cards(generated_by);
CREATE INDEX idx_farmer_id_cards_generated_at ON farmer_id_cards(generated_at);

-- Insert sample data (optional - for testing)
-- INSERT INTO farmer_id_cards (farmer_id, farmer_id_code, pdf_file_name, png_file_name, generated_by, status) 
-- VALUES (1, 'FARMER-MH-MU-ABC12345', 'ID_CARD_FARMER-MH-MU-ABC12345_1234567890.pdf', 'ID_CARD_FARMER-MH-MU-ABC12345_1234567890.png', 'admin@example.com', 'ACTIVE');

-- Add comments for documentation
COMMENT ON TABLE farmer_id_cards IS 'Stores information about generated farmer ID cards';
COMMENT ON COLUMN farmer_id_cards.id IS 'Primary key for the ID card record';
COMMENT ON COLUMN farmer_id_cards.farmer_id IS 'Reference to the farmer who owns this ID card';
COMMENT ON COLUMN farmer_id_cards.farmer_id_code IS 'Unique auto-generated ID code for the farmer';
COMMENT ON COLUMN farmer_id_cards.pdf_file_name IS 'Name of the stored PDF file';
COMMENT ON COLUMN farmer_id_cards.png_file_name IS 'Name of the stored PNG preview file';
COMMENT ON COLUMN farmer_id_cards.generated_at IS 'Timestamp when the ID card was generated';
COMMENT ON COLUMN farmer_id_cards.generated_by IS 'Email/ID of the admin/employee who generated the card';
COMMENT ON COLUMN farmer_id_cards.status IS 'Current status of the ID card (ACTIVE, EXPIRED, REPLACED)';
COMMENT ON COLUMN farmer_id_cards.expires_at IS 'Optional expiry date for the ID card';
COMMENT ON COLUMN farmer_id_cards.remarks IS 'Additional notes or remarks about the ID card';
