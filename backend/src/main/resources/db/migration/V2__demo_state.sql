-- Single row; only used when the application runs in demo mode.
CREATE TABLE demo_state (
    id            INTEGER PRIMARY KEY CHECK (id = 1),
    last_reset_at TIMESTAMPTZ
);
INSERT INTO demo_state (id) VALUES (1);
