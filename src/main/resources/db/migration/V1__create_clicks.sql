-- One row per click. event_id comes from the Kafka message, so a message delivered twice is stored once.
CREATE TABLE clicks (
    event_id   UUID         PRIMARY KEY,
    code       VARCHAR(10)  NOT NULL,
    clicked_at TIMESTAMPTZ  NOT NULL,
    referrer   VARCHAR(255)
);

-- The stats queries always filter by code and look at a time range
CREATE INDEX idx_clicks_code_clicked_at ON clicks (code, clicked_at);
