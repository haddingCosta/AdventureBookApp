CREATE TABLE books (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       title VARCHAR NOT NULL,
                       level VARCHAR NOT NULL,
                       author VARCHAR NOT NULL,
                       initial_health INTEGER NOT NULL DEFAULT 100
);

CREATE TABLE sections (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          book_id UUID NOT NULL,
                          number INTEGER NOT NULL,
                          text VARCHAR NOT NULL,
                          type VARCHAR NOT NULL,
                          CONSTRAINT fk_sections_book
                              FOREIGN KEY (book_id)
                                  REFERENCES books (id)
                                  ON DELETE CASCADE
);

CREATE TABLE section_options (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 section_id UUID NOT NULL,
                                 next_section_id UUID,
                                 description VARCHAR NOT NULL,
                                 type VARCHAR NOT NULL,
                                 CONSTRAINT fk_section_options_section
                                     FOREIGN KEY (section_id)
                                         REFERENCES sections (id)
                                         ON DELETE CASCADE,
                                 CONSTRAINT fk_section_options_next_section
                                     FOREIGN KEY (next_section_id)
                                         REFERENCES sections (id)
                                         ON DELETE SET NULL
);

CREATE TABLE consequences (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              option_id UUID NOT NULL,
                              text VARCHAR NOT NULL,
                              value VARCHAR NOT NULL,
                              type VARCHAR NOT NULL,
                              CONSTRAINT fk_consequences_option
                                  FOREIGN KEY (option_id)
                                      REFERENCES section_options (id)
                                      ON DELETE CASCADE
);

CREATE INDEX idx_sections_book_id ON sections (book_id);
CREATE INDEX idx_section_options_section_id ON section_options (section_id);
CREATE INDEX idx_section_options_next_section_id ON section_options (next_section_id);
CREATE INDEX idx_consequences_option_id ON consequences (option_id);