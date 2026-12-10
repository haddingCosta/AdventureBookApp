-- Adds the persisted published flag to the books table so publication state
-- survives restarts and can be queried or indexed efficiently.
ALTER TABLE books
    ADD COLUMN published BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX idx_books_published ON books (published);