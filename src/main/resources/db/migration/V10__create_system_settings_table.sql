-- ==============================================================================
-- V10: CREATE SYSTEM SETTINGS TABLE
-- ==============================================================================

CREATE TABLE IF NOT EXISTS system_settings (
    key          VARCHAR(100) PRIMARY KEY,
    value        TEXT NOT NULL,
    group_name   VARCHAR(50) NOT NULL,
    description  VARCHAR(255),
    is_public    BOOLEAN NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_system_settings_group ON system_settings (group_name);
CREATE INDEX IF NOT EXISTS idx_system_settings_public ON system_settings (is_public);

-- ==============================================================================
-- INITIAL PRICING SEED DATA
-- ==============================================================================
INSERT INTO system_settings (key, value, group_name, description, is_public) VALUES
    ('VAT_RATE', '0.07', 'PRICING', 'Value Added Tax rate (e.g. 0.07 for 7%)', TRUE),
    ('FREE_SHIPPING_THRESHOLD', '2000000', 'PRICING', 'Minimum subtotal in VND for free shipping eligibility', TRUE),
    ('DISCOUNTED_SHIPPING_THRESHOLD', '1000000', 'PRICING', 'Minimum subtotal in VND for 50% shipping discount', TRUE),
    ('BASE_SHIPPING_FEE', '30000', 'PRICING', 'Standard shipping fee in VND', TRUE),
    ('DISCOUNTED_SHIPPING_FEE', '15000', 'PRICING', 'Discounted shipping fee in VND', TRUE)
ON CONFLICT (key) DO NOTHING;
