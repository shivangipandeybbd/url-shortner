CREATE TABLE IF NOT EXISTS click_events (
    id          BIGSERIAL PRIMARY KEY,
    short_code  VARCHAR(10)  NOT NULL,
    clicked_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    country     VARCHAR(2),
    device_type VARCHAR(20),
    browser     VARCHAR(50),
    referer     TEXT,
    event_uuid  UUID         NOT NULL UNIQUE
);

CREATE INDEX idx_click_events_short_code ON click_events(short_code);
CREATE INDEX idx_click_events_clicked_at ON click_events(clicked_at);
