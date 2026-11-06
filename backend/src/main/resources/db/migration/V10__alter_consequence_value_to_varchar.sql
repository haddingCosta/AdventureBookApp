-- =====================================================================
-- Flyway Migration: V10
-- Description: Convert consequence_value to VARCHAR to support string values
-- =====================================================================

ALTER TABLE section_choices
    ALTER COLUMN consequence_value TYPE VARCHAR(50)
        USING consequence_value::VARCHAR;