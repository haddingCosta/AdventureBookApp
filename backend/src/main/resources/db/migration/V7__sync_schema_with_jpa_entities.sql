-- =====================================================================
-- Flyway Migration: Sync schema with current JPA entities
-- =====================================================================

-- 1. Sync 'adventure_books'
ALTER TABLE adventure_books ADD COLUMN IF NOT EXISTS author_id BIGINT;
ALTER TABLE adventure_books ALTER COLUMN description SET NOT NULL;

-- 2. Sync 'book_sections'
ALTER TABLE book_sections ADD COLUMN IF NOT EXISTS type VARCHAR(20) NOT NULL DEFAULT 'NODE';

-- 3. Sync 'section_choices'
ALTER TABLE section_choices ADD COLUMN IF NOT EXISTS section_id BIGINT;
ALTER TABLE section_choices ADD COLUMN IF NOT EXISTS next_section_number INT;
ALTER TABLE section_choices ADD COLUMN IF NOT EXISTS consequence_type VARCHAR(50);
ALTER TABLE section_choices ADD COLUMN IF NOT EXISTS consequence_value INT;

-- Update foreign keys for section_choices if needed
DO $$
    BEGIN
        IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='section_choices' AND column_name='source_section_id') THEN
            UPDATE section_choices SET section_id = source_section_id WHERE section_id IS NULL;
            ALTER TABLE section_choices ALTER COLUMN section_id SET NOT NULL;
            ALTER TABLE section_choices ADD CONSTRAINT fk_choice_section FOREIGN KEY (section_id) REFERENCES book_sections(id) ON DELETE CASCADE;
        END IF;
    END $$;

-- 4. Sync 'user_progress'
ALTER TABLE user_progress ADD COLUMN IF NOT EXISTS health_points INT NOT NULL DEFAULT 10;
ALTER TABLE user_progress ALTER COLUMN current_section_id DROP NOT NULL;