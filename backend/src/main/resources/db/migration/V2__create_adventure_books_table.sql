-- =====================================================================
-- Flyway Migration: V2
-- Description: Create adventure books table
-- =====================================================================

CREATE TABLE adventure_books (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    author VARCHAR(100) NOT NULL,
    cover_image_url VARCHAR(255),
    is_published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Add index for search optimization on published books
CREATE INDEX idx_adventure_books_published ON adventure_books(is_published);