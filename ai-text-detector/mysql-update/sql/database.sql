-- Optional: the Java app creates this automatically. Use it to show your teacher the structure.
CREATE DATABASE IF NOT EXISTS ai_detector;
USE ai_detector;

CREATE TABLE IF NOT EXISTS history (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    text       LONGTEXT    NOT NULL,
    label      VARCHAR(10) NOT NULL,
    prob_ai    DOUBLE      NOT NULL,
    created_at TIMESTAMP   DEFAULT CURRENT_TIMESTAMP
);

SELECT * FROM history ORDER BY id DESC;
