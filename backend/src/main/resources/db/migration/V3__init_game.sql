CREATE TABLE progress (
                          id UUID PRIMARY KEY,
                          health INTEGER NOT NULL,
                          created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          user_id UUID NOT NULL,
                          book_id UUID NOT NULL,
                          section_id UUID NOT NULL,
                          CONSTRAINT fk_progress_user
                              FOREIGN KEY (user_id)
                                  REFERENCES users (id)
                                  ON DELETE CASCADE,
                          CONSTRAINT fk_progress_book
                              FOREIGN KEY (book_id)
                                  REFERENCES books (id)
                                  ON DELETE CASCADE,
                          CONSTRAINT fk_progress_section
                              FOREIGN KEY (section_id)
                                  REFERENCES sections (id)
                                  ON DELETE RESTRICT
);

CREATE TABLE scores (
                        id UUID PRIMARY KEY,
                        user_id UUID NOT NULL UNIQUE,
                        books_played INTEGER NOT NULL DEFAULT 0,
                        victories INTEGER NOT NULL DEFAULT 0,
                        deaths INTEGER NOT NULL DEFAULT 0,
                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_scores_user
                            FOREIGN KEY (user_id)
                                REFERENCES users (id)
                                ON DELETE CASCADE
);

CREATE INDEX idx_progress_user_id ON progress (user_id);
CREATE INDEX idx_progress_book_id ON progress (book_id);
CREATE INDEX idx_progress_section_id ON progress (section_id);
CREATE INDEX idx_progress_user_book ON progress (user_id, book_id);
