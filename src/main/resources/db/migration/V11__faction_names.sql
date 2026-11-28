-- Names of non-YABA factions (looked up on demand for the map script's enemy pockets), kept about a week
CREATE TABLE faction_name (
    id         BIGINT PRIMARY KEY,
    name       TEXT,
    tag        TEXT,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
