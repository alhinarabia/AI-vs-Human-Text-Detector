-- SQLite structure (the Java app creates this automatically in detector.db)
CREATE TABLE IF NOT EXISTS history (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    text       TEXT NOT NULL,
    label      TEXT NOT NULL,
    prob_ai    REAL NOT NULL,
    created_at TEXT DEFAULT (datetime('now','localtime'))
);

SELECT * FROM history ORDER BY id DESC;
