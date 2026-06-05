CREATE TABLE IF NOT EXISTS urls (
    id            BIGSERIAL PRIMARY KEY,
    short_code    VARCHAR(10)  NOT NULL UNIQUE,
    original_url  TEXT         NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    user_agent    TEXT,
    ip_hash       VARCHAR(64)
);

CREATE INDEX idx_urls_short_code ON urls(short_code);
