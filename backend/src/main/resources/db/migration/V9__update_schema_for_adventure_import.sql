-- =====================================================================
-- Flyway Migration: V9
-- Description: Update schema to support adventure import metadata and string consequences
-- =====================================================================

-- 1. Add optional 'type' and 'difficulty' columns to adventure_books table if needed
ALTER TABLE adventure_books
    ADD COLUMN IF NOT EXISTS type VARCHAR(50);

ALTER TABLE adventure_books
    ADD COLUMN IF NOT EXISTS difficulty VARCHAR(50);

-- 2. Add consequence support to section_choices table (using correct table name: section_choices)
ALTER TABLE section_choices
    ADD COLUMN IF NOT EXISTS consequence_type VARCHAR(50),
    ADD COLUMN IF NOT EXISTS consequence_value VARCHAR(50),
    ADD COLUMN IF NOT EXISTS consequence_text TEXT;

-- 3. Ensure book_sections supports type if not already added in V7
ALTER TABLE book_sections
    ADD COLUMN IF NOT EXISTS type VARCHAR(20) NOT NULL DEFAULT 'NODE';