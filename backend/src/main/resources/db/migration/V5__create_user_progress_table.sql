-- =====================================================================
-- Flyway Migration: V5
-- Description: Create user reading/game progress table
-- =====================================================================

CREATE TABLE user_progress (
                               id BIGSERIAL PRIMARY KEY,
                               user_id BIGINT NOT NULL,
                               book_id BIGINT NOT NULL,
                               current_section_id BIGINT NOT NULL,
                               is_completed BOOLEAN NOT NULL DEFAULT FALSE,
                               updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT fk_progress_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                               CONSTRAINT fk_progress_book FOREIGN KEY (book_id) REFERENCES adventure_books(id) ON DELETE CASCADE,
                               CONSTRAINT fk_progress_section FOREIGN KEY (current_section_id) REFERENCES book_sections(id) ON DELETE CASCADE,
                               CONSTRAINT uk_user_book_progress UNIQUE (user_id, book_id)
);

-- Add indexes for performance on user active adventures
CREATE INDEX idx_user_progress_user_id ON user_progress(user_id);