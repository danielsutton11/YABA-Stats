-- Every racket on the map (from /torn/?selections=rackets) and item market prices (for racket values)
CREATE TABLE racket (
    code       TEXT PRIMARY KEY,      -- territory code
    name       TEXT,
    level      INTEGER,
    reward     TEXT,                  -- as Torn words it, e.g. "10x Xanax"
    faction_id BIGINT,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE item_price (
    id           BIGINT PRIMARY KEY,
    name         TEXT,
    market_value BIGINT,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
