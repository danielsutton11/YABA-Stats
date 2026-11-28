-- Static-ish details of every territory in Torn (from /torn/territory), refreshed about once a day
CREATE TABLE territory_info (
    code       TEXT PRIMARY KEY,
    sector     INTEGER,
    size       INTEGER,
    density    INTEGER,
    slots      INTEGER,
    respect    INTEGER,
    neighbors  TEXT,          -- comma-separated territory codes
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
