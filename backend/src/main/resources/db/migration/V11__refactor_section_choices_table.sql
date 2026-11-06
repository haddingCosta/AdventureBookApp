-- Migration: V11__refactor_section_choices_table.sql
-- Description: Clean up redundant foreign keys and enforce minimalist structure for section choices.

-- 1. Drop existing choices table to cleanly recreate constraints and columns
DROP TABLE IF EXISTS section_choices;

-- 2. Create minimalist section_choices table
CREATE TABLE section_choices (
                                 id BIGSERIAL PRIMARY KEY,
                                 source_section_id BIGINT NOT NULL,
                                 choice_text TEXT NOT NULL,
                                 next_section_number INT NOT NULL,
                                 consequence_type VARCHAR(255),
                                 consequence_value VARCHAR(255),

                                 CONSTRAINT fk_section_choices_source_section
                                     FOREIGN KEY (source_section_id)
                                         REFERENCES book_sections(id)
                                         ON DELETE CASCADE
);

-- Index to optimize querying choices by source section
CREATE INDEX idx_section_choices_source_section ON section_choices(source_section_id);