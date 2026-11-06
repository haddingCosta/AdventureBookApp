-- =====================================================================
-- Flyway Migration: V3
-- Description: Create book sections (story nodes/pages) table
-- =====================================================================

CREATE TABLE book_sections (
                               id BIGSERIAL PRIMARY KEY,
                               book_id BIGINT NOT NULL,
                               section_number INT NOT NULL,
                               content TEXT NOT NULL,
                               is_ending BOOLEAN NOT NULL DEFAULT FALSE,
                               created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT fk_section_book FOREIGN KEY (book_id) REFERENCES adventure_books(id) ON DELETE CASCADE,
                               CONSTRAINT uk_book_section_number UNIQUE (book_id, section_number)
);

-- Add index for fast section lookups by book
CREATE INDEX idx_book_sections_book_id ON book_sections(book_id);