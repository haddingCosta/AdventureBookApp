-- Remove redundant option type column since all section choices are options.
ALTER TABLE section_options
    DROP COLUMN IF EXISTS type;