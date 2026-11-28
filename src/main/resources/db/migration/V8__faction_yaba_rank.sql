-- YABA ranking as worked out by the sheet (pushed after each report redraw), for the public territory map
ALTER TABLE faction ADD COLUMN yaba_rank INTEGER;
ALTER TABLE faction ADD COLUMN yaba_rank_of INTEGER;
ALTER TABLE faction ADD COLUMN yaba_score DOUBLE PRECISION;
ALTER TABLE faction ADD COLUMN ranks_at TIMESTAMPTZ;
