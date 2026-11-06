-- Migration to add author_id column to adventure_books table
ALTER TABLE adventure_books
    ADD COLUMN author_id BIGINT;

-- Add foreign key constraint pointing to the users table
ALTER TABLE adventure_books
    ADD CONSTRAINT fk_adventure_books_author
        FOREIGN KEY (author_id) REFERENCES users(id);