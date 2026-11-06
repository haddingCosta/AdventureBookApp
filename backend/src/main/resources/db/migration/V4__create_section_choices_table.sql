-- =====================================================================
-- Flyway Migration: V4
-- Description: Create choices table linking sections for navigation
-- =====================================================================

CREATE TABLE section_choices (
                                 id BIGSERIAL PRIMARY KEY,
                                 source_section_id BIGINT NOT NULL,
                                 target_section_id BIGINT NOT NULL,
                                 choice_text VARCHAR(255) NOT NULL,
                                 sequence_order INT NOT NULL DEFAULT 1,
                                 CONSTRAINT fk_choice_source FOREIGN KEY (source_section_id) REFERENCES book_sections(id) ON DELETE CASCADE,
                                 CONSTRAINT fk_choice_target FOREIGN KEY (target_section_id) REFERENCES book_sections(id) ON DELETE CASCADE
);

-- Add index for quick retrieval of choices per section
CREATE INDEX idx_choices_source_section ON section_choices(source_section_id);